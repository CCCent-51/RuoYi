package com.ruoyi.system.service.impl;

import cn.hutool.core.util.ZipUtil;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.jcraft.jsch.ChannelExec;
import com.jcraft.jsch.ChannelSftp;
import com.jcraft.jsch.JSch;
import com.jcraft.jsch.Session;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.system.domain.DeployLog;
import com.ruoyi.system.domain.SourceMarket;
import com.ruoyi.system.domain.UserAsset;
import com.ruoyi.system.domain.dto.UserAssetDTO;
import com.ruoyi.system.mapper.DeployLogMapper;
import com.ruoyi.system.mapper.SourceMarketMapper;
import com.ruoyi.system.mapper.UserAssetMapper;
import com.ruoyi.system.service.DeployService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class DeployServiceImpl implements DeployService {

    private final UserAssetMapper userAssetsMapper;
    private final SourceMarketMapper sourceMarketMapper;
    private final DeployLogMapper deployLogMapper;

    @Override
    @Async
    public void asyncDeploy(Long assetId) {
        deploy(assetId);
    }

    /**
     * 核心部署逻辑
     * 注意：此处不建议开启 @Transactional，因为内部包含耗时的文件传输和解压操作
     */
    @Override
    public boolean deploy(Long assetId) {
        // 1. 获取资产信息 (使用原有逻辑的 selectAssetsById)
        UserAsset asset = userAssetsMapper.selectAssetsById(assetId);
        if (asset == null) throw new ServiceException("资产不存在");

        // 2. 更新部署状态为部署中 (使用原有 mapper 方法)
        userAssetsMapper.updateDeployStatus(assetId, 1, null, new Date(), null, "开始准备部署环境...");

        // 3. 记录部署日志
        DeployLog deployLog = new DeployLog();
        deployLog.setAssetId(assetId);
        deployLog.setStartTime(new Date());
        deployLog.setStatus("deploying");
        deployLog.setMessage("初始化部署任务...");
        deployLogMapper.insert(deployLog);

        try {
            // 4. 获取源码包信息
            SourceMarket market = sourceMarketMapper.selectById(asset.getMarketId());
            String localZipPath = asset.getSourceZipUrl() != null ? asset.getSourceZipUrl() : market.getBasePath();

            // 5. 确定部署路径 (逻辑：frontend_entry > 自动生成)
            String folderName = (asset.getFrontendEntry() != null && !asset.getFrontendEntry().isEmpty())
                    ? asset.getFrontendEntry() : generateDeployPath(asset);
            String targetDir = "/var/www/html/" + folderName;

            // 6. 区分 本地/远程 部署
            if (asset.getServerInfo() != null && !asset.getServerInfo().equals("{}")) {
                deployLog.setMessage("检测到服务器信息，开始跨服务器部署...");
                deployLogMapper.updateById(deployLog);
                remoteDeploy(asset.getServerInfo(), localZipPath, targetDir);
            } else {
                deployLog.setMessage("未检测到服务器配置，执行本地部署...");
                deployLogMapper.updateById(deployLog);
                realFileSystemDeploy(localZipPath, targetDir);
            }

            // 7. 部署成功更新状态
            // 同步更新 asset 对象的属性
            asset.setDeployStatus(2); // 已部署
            asset.setDeployPath(targetDir);
            asset.setLastDeployTime(new Date());
            asset.setVersion(market.getCurrentVersion()); // 同步市场当前版本
            userAssetsMapper.updateById(asset);

            // 额外调用原有 mapper 更新状态方法保证兼容性
            userAssetsMapper.updateDeployStatus(assetId, 2, targetDir, new Date(), market.getTitle(), "部署成功");

            // 更新日志
            deployLog.setEndTime(new Date());
            deployLog.setStatus("success");
            deployLog.setDeployPath(targetDir);
            deployLog.setMessage("部署圆满完成");
            deployLogMapper.updateById(deployLog);

            return true;

        } catch (Exception e) {
            log.error("部署失败:", e);
            // 失败更新
            userAssetsMapper.updateDeployStatus(assetId, 3, null, new Date(), null, "部署失败: " + e.getMessage());

            deployLog.setEndTime(new Date());
            deployLog.setStatus("failed");
            deployLog.setMessage("错误详情: " + e.getMessage());
            deployLogMapper.updateById(deployLog);

            return false;
        }
    }

    /**
     * 跨服务器 SSH 部署逻辑
     */
    private void remoteDeploy(String serverInfoJson, String localZipPath, String remoteTargetDir) throws Exception {
        Map<String, Object> srv = JSON.parseObject(serverInfoJson, Map.class);
        String host = (String) srv.get("ip");
        int port = srv.get("port") != null ? Integer.parseInt(srv.get("port").toString()) : 22;
        String user = (String) srv.get("user");
        String password = (String) srv.get("password");
        String privateKey = (String) srv.get("privateKey");

        JSch jsch = new JSch();
        if (privateKey != null && !privateKey.trim().isEmpty()) {
            jsch.addIdentity("remote-key", privateKey.getBytes(), null, null);
        }

        Session session = jsch.getSession(user, host, port);
        if (password != null && !password.isEmpty() && (privateKey == null || privateKey.isEmpty())) {
            session.setPassword(password);
        }

        session.setConfig("StrictHostKeyChecking", "no");
        session.connect(30000);

        try {
            // SFTP 上传
            ChannelSftp sftp = (ChannelSftp) session.openChannel("sftp");
            sftp.connect();
            String remoteTempZip = "/tmp/remote_deploy_" + System.currentTimeMillis() + ".zip";
            sftp.put(localZipPath, remoteTempZip);
            sftp.disconnect();

            // SSH 执行指令
            ChannelExec exec = (ChannelExec) session.openChannel("exec");
            // 核心修复：mkdir -p 确保目录存在
            String cmd = String.format("mkdir -p '%s' && unzip -o '%s' -d '%s' && rm -f '%s'",
                    remoteTargetDir, remoteTempZip, remoteTargetDir, remoteTempZip);

            exec.setCommand(cmd);
            exec.connect();

            java.io.InputStream errStream = exec.getErrStream();
            while (!exec.isClosed()) { Thread.sleep(200); }

            if (exec.getExitStatus() != 0) {
                byte[] tmp = new byte[1024];
                int i = errStream.read(tmp);
                throw new Exception("远程服务器执行失败: " + (i > 0 ? new String(tmp, 0, i) : "未知原因"));
            }
            exec.disconnect();
        } finally {
            if (session.isConnected()) session.disconnect();
        }
    }

    /**
     * 本地服务器文件系统处理
     */
    private void realFileSystemDeploy(String sourcePath, String targetPath) throws Exception {
        // 关键：检查父目录 /var/www/html 是否存在
        File baseDir = new File("/var/www/html");
        if (!baseDir.exists() && !baseDir.mkdirs()) {
            throw new Exception("基准路径 /var/www/html 无法访问或创建，请检查系统权限");
        }

        File targetDir = new File(targetPath);
        if (!targetDir.exists()) targetDir.mkdirs();

        if (sourcePath.startsWith("http")) {
            String tempZip = "/tmp/" + System.currentTimeMillis() + ".zip";
            HttpUtil.downloadFile(sourcePath, tempZip);
            ZipUtil.unzip(tempZip, targetPath);
        } else {
            File sourceFile = new File(sourcePath);
            if (!sourceFile.exists()) throw new Exception("本地源码包文件不存在: " + sourcePath);

            // 执行解压并捕获 ExitCode 2 的原因
            String cmd = String.format("unzip -o '%s' -d '%s'", sourcePath, targetPath);
            Process process = Runtime.getRuntime().exec(new String[]{"/bin/sh", "-c", cmd});

            java.io.BufferedReader reader = new java.io.BufferedReader(
                    new java.io.InputStreamReader(process.getErrorStream())
            );
            StringBuilder errorMsg = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                errorMsg.append(line);
            }

            int exitCode = process.waitFor();
            if (exitCode != 0) {
                throw new Exception("本地解压失败: " + errorMsg.toString());
            }
        }
    }

    // ================= 原有逻辑完整保留 =================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateSource(Long assetId) {
        UserAsset asset = userAssetsMapper.selectAssetsById(assetId);
        if (asset == null) throw new ServiceException("资产不存在");

        SourceMarket market = sourceMarketMapper.selectById(asset.getMarketId());
        if (market.getCurrentVersion().equals(asset.getVersion())) {
            throw new ServiceException("当前已是最新版本");
        }

        userAssetsMapper.updateDeployStatus(assetId, 1, null, new Date(), market.getTitle(), "开始更新代码...");

        try {
            // 模拟更新耗时 (此处后续可改为调用 deploy 逻辑实现真更新)
            Thread.sleep(2000);
            asset.setVersion(market.getCurrentVersion());
            userAssetsMapper.updateById(asset);
            userAssetsMapper.updateDeployStatus(assetId, 2, asset.getDeployPath(), new Date(), market.getTitle(), "代码更新成功");
            return true;
        } catch (Exception e) {
            userAssetsMapper.updateDeployStatus(assetId, 3, null, new Date(), market.getTitle(), "更新失败: " + e.getMessage());
            throw new ServiceException("更新失败: " + e.getMessage());
        }
    }

    @Override
    public Map<String, Object> getDeployStatus(Long assetId) {
        UserAssetDTO asset = userAssetsMapper.selectById(assetId);
        if (asset == null) throw new ServiceException("资产不存在");

        Map<String, Object> result = new HashMap<>();
        result.put("deployStatus", asset.getDeployStatus());
        result.put("deployPath", asset.getDeployPath());
        result.put("lastDeployTime", asset.getLastDeployTime());
        result.put("version", asset.getVersion());

        if (asset.getServerInfo() != null) {
            try {
                result.put("serverInfo", JSON.parseObject(asset.getServerInfo(), Map.class));
            } catch (Exception e) {
                result.put("serverInfo", new HashMap<>());
            }
        } else {
            result.put("serverInfo", new HashMap<>());
        }

        DeployLog lastLog = deployLogMapper.selectLatestByAssetId(assetId);
        if (lastLog != null) result.put("lastLog", lastLog);

        return result;
    }

    @Override
    public boolean updateSourceAll() {
        updateDeploySource();
        return true;
    }

    @Async
    public void updateDeploySource() {
        LambdaQueryWrapper<UserAsset> wr = new LambdaQueryWrapper<>();
        List<Long> collect = userAssetsMapper.selectList(wr).stream()
                .map(UserAsset::getId).collect(Collectors.toList());
        for (Long id : collect) {
            try {
                updateSource(id);
            } catch (Exception e) {
                log.error("批量更新失败 - assetId: " + id, e);
            }
        }
    }

    private String generateDeployPath(UserAsset asset) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
        return "asset_" + asset.getId() + "_" + sdf.format(new Date());
    }
}