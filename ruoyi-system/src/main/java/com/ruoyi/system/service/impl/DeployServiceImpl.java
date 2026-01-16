package com.ruoyi.system.service.impl;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.core.util.ZipUtil;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.jcraft.jsch.ChannelExec;
import com.jcraft.jsch.ChannelSftp;
import com.jcraft.jsch.JSch;
import com.jcraft.jsch.Session;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.system.domain.DeployLog;
import com.ruoyi.system.domain.SourceMarket;
import com.ruoyi.system.domain.UserAsset;
import com.ruoyi.system.mapper.DeployLogMapper;
import com.ruoyi.system.mapper.SourceMarketMapper;
import com.ruoyi.system.mapper.UserAssetMapper;
import com.ruoyi.system.service.DeployService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.io.*;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.ruoyi.common.constant.DeployConstants.*;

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

    @Override
    public boolean deploy(Long assetId) {
        // 1. 获取资产信息
        UserAsset asset = userAssetsMapper.selectAssetsById(assetId);
        if (asset == null) {
            throw new ServiceException(StrUtil.format("资产不存在 [assetId:{}]", assetId));
        }

        // 2. 校验并初始化 frontendEntry
        String frontendEntry = initFrontendEntry(asset);
        String actualDeployDir = buildActualDeployDir(frontendEntry);
        String accessUrl = buildAccessUrl(asset, frontendEntry);

        // 3. 更新部署状态
        userAssetsMapper.updateDeployStatus(assetId, 1, null, new Date(), null,
                StrUtil.format("开始部署，访问后缀：{}，目标目录：{}", frontendEntry, actualDeployDir));

        // 4. 记录部署日志
        DeployLog deployLog = new DeployLog();
        deployLog.setAssetId(assetId);
        deployLog.setStartTime(new Date());
        deployLog.setStatus("deploying");
        deployLog.setMessage(StrUtil.format("初始化部署任务 [entry:{}][dir:{}]", frontendEntry, actualDeployDir));
        deployLogMapper.insert(deployLog);

        try {
            // 5. 获取源码包信息
            SourceMarket market = sourceMarketMapper.selectById(asset.getMarketId());
            if (market == null) {
                throw new ServiceException(StrUtil.format("源码包不存在 [marketId:{}]", asset.getMarketId()));
            }
            String localZipPath = market.getBasePath();
            if (StrUtil.isBlank(localZipPath) || !FileUtil.exist(localZipPath)) {
                throw new ServiceException(StrUtil.format("源码包路径无效 [path:{}]", localZipPath));
            }

            // 6. 区分本地/远程部署
            if (isRemoteDeploy(asset)) {
                deployLog.setMessage(StrUtil.format("远程部署中 [host:{}][entry:{}]",
                        getRemoteHost(asset.getServerInfo()), frontendEntry));
                deployLogMapper.updateById(deployLog);
                remoteDeploy(asset.getServerInfo(), localZipPath, actualDeployDir, frontendEntry);
            } else {
                deployLog.setMessage(StrUtil.format("本地部署中 [entry:{}]", frontendEntry));
                deployLogMapper.updateById(deployLog);
                realFileSystemDeploy(localZipPath, actualDeployDir);
            }

            // 7. 部署成功更新状态
            updateAssetAfterDeploySuccess(asset, market, actualDeployDir, accessUrl);
            updateDeployLogAfterSuccess(deployLog, actualDeployDir, accessUrl);

            log.info("部署成功 [assetId:{}][entry:{}][url:{}]", assetId, frontendEntry, accessUrl);
            return true;

        } catch (Exception e) {
            String errMsg = StrUtil.format("部署失败 [assetId:{}][entry:{}]：{}", assetId, frontendEntry, e.getMessage());
            log.error(errMsg, e);
            // 失败状态更新
            userAssetsMapper.updateDeployStatus(assetId, 3, null, new Date(), null, errMsg);
            deployLog.setEndTime(new Date());
            deployLog.setStatus("failed");
            deployLog.setMessage(errMsg);
            deployLogMapper.updateById(deployLog);
            return false;
        }
    }

    @Override
    public boolean updateFrontendEntry(Long assetId, String newEntry) {
        // 1. 严格参数校验
        if (!ENTRY_PATTERN.matcher(newEntry).matches()) {
            throw new ServiceException("访问后缀格式错误，需为2-32位字母、数字、下划线、横线");
        }

        // 2. 获取资产信息
        UserAsset asset = userAssetsMapper.selectAssetsById(assetId);
        if (asset == null) {
            throw new ServiceException(StrUtil.format("资产不存在 [assetId:{}]", assetId));
        }
        String oldEntry = asset.getFrontendEntry();
        if (newEntry.equals(oldEntry)) {
            throw new ServiceException(StrUtil.format("新后缀与原后缀一致，无需修改 [entry:{}]", newEntry));
        }

        // 3. 构建新旧目录
        String oldDir = buildActualDeployDir(oldEntry);
        String newDir = buildActualDeployDir(newEntry);
        String accessUrl = buildAccessUrl(asset, newEntry);

        try {
            // 4. 前置校验：新目录是否已存在
            if (isRemoteDeploy(asset)) {
                checkRemoteDirExist(asset.getServerInfo(), newDir);
            } else {
                checkLocalDirExist(newDir);
            }

            // 5. 执行目录重命名
            if (isRemoteDeploy(asset)) {
                remoteRenameDir(asset.getServerInfo(), oldDir, newDir);
            } else {
                localRenameDir(oldDir, newDir);
            }

            // 6. 更新数据库
            UserAsset updateVo = new UserAsset();
            updateVo.setId(assetId);
            updateVo.setFrontendEntry(newEntry);
            updateVo.setDeployPath(newDir);
            userAssetsMapper.updateById(updateVo);

            // 7. 记录日志
            userAssetsMapper.updateDeployStatus(assetId, 2, newDir, new Date(), null,
                    StrUtil.format("访问后缀修改成功 [旧:{}→新:{}]，访问地址：{}", oldEntry, newEntry, accessUrl));
            log.info("后缀修改成功 [assetId:{}][旧:{}→新:{}]", assetId, oldEntry, newEntry);
            return true;

        } catch (Exception e) {
            String errMsg = StrUtil.format("后缀修改失败 [assetId:{}][旧:{}→新:{}]：{}", assetId, oldEntry, newEntry, e.getMessage());
            log.error(errMsg, e);
            userAssetsMapper.updateDeployStatus(assetId, 3, null, new Date(), null, errMsg);
            throw new ServiceException(errMsg);
        }
    }

    /**
     * 初始化访问后缀
     */
    private String initFrontendEntry(UserAsset asset) {
        String entry = StrUtil.trimToNull(asset.getFrontendEntry());
        if (entry == null) {
            // 生成默认后缀：asset_资产ID
            entry = StrUtil.format("asset{}", asset.getId());
            // 同步更新到数据库
            UserAsset updateVo = new UserAsset();
            updateVo.setId(asset.getId());
            updateVo.setFrontendEntry(entry);
            userAssetsMapper.updateById(updateVo);
            log.info("资产无访问后缀，自动生成 [assetId:{}][entry:{}]", asset.getId(), entry);
        } else if (!ENTRY_PATTERN.matcher(entry).matches()) {
            throw new ServiceException(StrUtil.format("访问后缀格式错误 [entry:{}]，需为2-32位字母、数字、下划线、横线", entry));
        }
        return entry;
    }


    /**
     * 构建实际部署目录
     */
    private String buildActualDeployDir(String frontendEntry) {
        return StrUtil.format("{}/{}", DEPLOY_ROOT, frontendEntry);
    }

    /**
     * 构建访问地址
     */
    private String buildAccessUrl(UserAsset asset, String frontendEntry) {
        if (isRemoteDeploy(asset)) {
            Map<String, Object> srv = JSON.parseObject(asset.getServerInfo(), Map.class);
            return StrUtil.format("http://{}/{}", srv.get("ip"), frontendEntry);
        } else {
            return StrUtil.format("http://localhost/{}", frontendEntry);
        }
    }

    /**
     * 判断是否为远程部署
     */
    private boolean isRemoteDeploy(UserAsset asset) {
        return asset.getServerInfo() != null && !"{}".equals(asset.getServerInfo()) && JSON.parseObject(asset.getServerInfo()).size() > 0;
    }

    /**
     * 获取远程服务器IP
     */
    private String getRemoteHost(String serverInfoJson) {
        Map<String, Object> srv = JSON.parseObject(serverInfoJson, Map.class);
        String ip = StrUtil.toString(srv.get("ip"));
        return StringUtils.isEmpty(ip) ? "未知IP" : ip;
    }

    /**
     * 本地部署
     */
    private void realFileSystemDeploy(String sourcePath, String targetDir) throws Exception {
        // 1. 清理旧目录（优化：使用 Hutool 工具类，更安全）
        if (FileUtil.exist(targetDir)) {
            FileUtil.del(targetDir);
            log.info("清理本地旧目录 [dir:{}]", targetDir);
        }
        FileUtil.mkdir(targetDir);

        // 2. 下载或使用本地 ZIP 包
        String zipFile = sourcePath;
        if (sourcePath.startsWith("http")) {
            zipFile = StrUtil.format("/tmp/deploy_{}.zip", System.currentTimeMillis());
            HttpUtil.downloadFile(sourcePath, zipFile);
            log.info("下载远程 ZIP 包 [source:{}→target:{}]", sourcePath, zipFile);
        }

        // 3. 解压（优化：异常捕获更细致）
        String tempUnzipPath = targetDir + "_temp";
        try {
            ZipUtil.unzip(zipFile, tempUnzipPath);
            // 移动解压内容到目标目录（修复空指针+空目录问题）
            File tempDir = new File(tempUnzipPath);
            File[] subFiles = tempDir.listFiles();
            if (subFiles == null || subFiles.length == 0) {
                throw new ServiceException(StrUtil.format("解压后的目录为空 [path:{}]，请检查源码包", tempUnzipPath));
            }
            File firstSubFile = subFiles[0];
            if (firstSubFile.isDirectory()) {
                FileUtil.moveContent(firstSubFile, new File(targetDir), true);
            } else {
                FileUtil.moveContent(tempDir, new File(targetDir), true);
            }
            log.info("本地解压完成 [source:{}→target:{}]", zipFile, targetDir);
        } finally {
            // 清理临时目录
            FileUtil.del(tempUnzipPath);
            if (sourcePath.startsWith("http")) {
                FileUtil.del(zipFile);
            }
        }

        // 4. 重载 Nginx（适配 macOS/Linux）
        String nginxCmd = isMacOS() ? NGINX_RELOAD_CMD : "sudo systemctl reload nginx";
        executeLocalCommand(nginxCmd);
    }

    // ========== 系统判断工具方法 ==========
    private boolean isMacOS() {
        String osName = System.getProperty("os.name").toLowerCase();
        return osName.contains("mac") || osName.contains("os x");
    }

    /**
     * 远程部署
     */
    private void remoteDeploy(String serverInfoJson, String localZipPath, String remoteTargetDir, String frontendEntry) throws Exception {
        Map<String, Object> srv = JSON.parseObject(serverInfoJson, Map.class);
        String host = StrUtil.toString(srv.get("ip"));

        // 修复端口转换异常+空指针
        int port = 22;
        Object portObj = srv.get("port");
        if (portObj != null) {
            try {
                port = Integer.parseInt(portObj.toString().trim());
                if (port < 1 || port > 65535) {
                    port = 22;
                    log.warn("远程端口超出范围 [port:{}]，使用默认端口22", portObj);
                }
            } catch (NumberFormatException e) {
                port = 22;
                log.warn("远程端口格式错误 [port:{}]，使用默认端口22", portObj);
            }
        }

        String user = StrUtil.toString(srv.get("user"));
        String password = StrUtil.toString(srv.get("password"));
        String privateKey = StrUtil.toString(srv.get("privateKey"));

        JSch jsch = new JSch();
        if (StrUtil.isNotBlank(privateKey)) {
            jsch.addIdentity("remote-key", privateKey.getBytes(), null, null);
        }

        // SSH 会话超时
        Session session = jsch.getSession(user, host, port);
        if (StrUtil.isNotBlank(password)) {
            session.setPassword(password);
        }
        session.setConfig("StrictHostKeyChecking", "no");
        session.connect(SSH_TIMEOUT);

        try {
            // 1. SFTP 上传 ZIP 包
            String remoteTempZip = StrUtil.format("/tmp/deploy_{}.zip", System.currentTimeMillis());
            ChannelSftp sftp = (ChannelSftp) session.openChannel("sftp");
            sftp.connect(SSH_TIMEOUT);
            sftp.put(localZipPath, remoteTempZip);
            sftp.disconnect();
            log.info("远程上传 ZIP 包完成 [host:{}][path:{}]", host, remoteTempZip);

            // 2. 执行解压命令（修复命令注入）
            String cmd = StrUtil.format(
                    "rm -rf {} && mkdir -p {} && " +
                            "TMP_DIR={} && mkdir -p $TMP_DIR && " +
                            "unzip -o {} -d $TMP_DIR && " +
                            "SUB_DIR=$(ls -1 $TMP_DIR | head -n 1) && " +
                            "if [ -d $TMP_DIR/$SUB_DIR ]; then mv $TMP_DIR/$SUB_DIR/* {}/; else mv $TMP_DIR/* {}/; fi && " +
                            "rm -rf $TMP_DIR {} && " +
                            "chmod -R 755 {}",
                    escapeShellArg(remoteTargetDir),
                    escapeShellArg(remoteTargetDir),
                    escapeShellArg("/tmp/unzip_" + System.currentTimeMillis()),
                    escapeShellArg(remoteTempZip),
                    escapeShellArg(remoteTargetDir),
                    escapeShellArg(remoteTargetDir),
                    escapeShellArg(remoteTempZip),
                    escapeShellArg(remoteTargetDir)
            );
            executeRemoteCommand(session, cmd);

            // 3. 重载 Nginx
            executeRemoteCommand(session, NGINX_RELOAD_CMD);
            log.info("远程部署完成 [host:{}][entry:{}]", host, frontendEntry);

        } finally {
            if (session.isConnected()) {
                session.disconnect();
            }
        }
    }

    /**
     * 本地目录重命名
     */
    private void localRenameDir(String oldDir, String newDir) throws Exception {
        if (!FileUtil.exist(oldDir)) {
            throw new ServiceException(StrUtil.format("本地旧目录不存在 [dir:{}]", oldDir));
        }
        if (FileUtil.exist(newDir)) {
            throw new ServiceException(StrUtil.format("本地新目录已存在 [dir:{}]，请更换后缀", newDir));
        }
        FileUtil.rename(new File(oldDir), newDir, true);
        executeLocalCommand(NGINX_RELOAD_CMD);
        log.info("本地目录重命名完成 [旧:{}→新:{}]", oldDir, newDir);
    }

    /**
     * 远程目录重命名（修复资源泄漏）
     */
    private void remoteRenameDir(String serverInfoJson, String oldDir, String newDir) throws Exception {
        Map<String, Object> srv = JSON.parseObject(serverInfoJson, Map.class);
        try (SshSessionWrapper sessionWrapper = new SshSessionWrapper(buildSshSession(srv))) {
            Session session = sessionWrapper.getSession();
            // 执行重命名命令（修复命令注入）
            String cmd = StrUtil.format(
                    "if [ -d {} ]; then echo '新目录已存在'; exit 1; fi && " +
                            "mv {} {} && {}",
                    escapeShellArg(newDir),
                    escapeShellArg(oldDir),
                    escapeShellArg(newDir),
                    NGINX_RELOAD_CMD
            );
            executeRemoteCommand(session, cmd);
            log.info("远程目录重命名完成 [host:{}][旧:{}→新:{}]", srv.get("ip"), oldDir, newDir);
        }
    }

    /**
     * 校验本地目录是否存在
     */
    private void checkLocalDirExist(String dir) {
        if (FileUtil.exist(dir)) {
            throw new ServiceException(StrUtil.format("本地目录已存在 [dir:{}]，请更换后缀", dir));
        }
    }

    /**
     * 校验远程目录是否存在（修复资源泄漏）
     */
    private void checkRemoteDirExist(String serverInfoJson, String dir) throws Exception {
        Map<String, Object> srv = JSON.parseObject(serverInfoJson, Map.class);
        try (SshSessionWrapper sessionWrapper = new SshSessionWrapper(buildSshSession(srv))) {
            Session session = sessionWrapper.getSession();
            String cmd = StrUtil.format("if [ -d {} ]; then echo '存在'; else echo '不存在'; fi", escapeShellArg(dir));
            String result = executeRemoteCommandWithResult(session, cmd);
            if ("存在".equals(result.trim())) {
                throw new ServiceException(StrUtil.format("远程目录已存在 [host:{}][dir:{}]，请更换后缀", srv.get("ip"), dir));
            }
        }
    }

    /**
     * 构建 SSH 会话（修复端口转换异常）
     */
    private Session buildSshSession(Map<String, Object> srv) throws Exception {
        String host = StrUtil.toString(srv.get("ip"));

        // 修复端口空指针+格式异常
        int port = 22;
        Object portObj = srv.get("port");
        if (portObj != null) {
            try {
                port = Integer.parseInt(portObj.toString().trim());
                if (port < 1 || port > 65535) {
                    port = 22;
                    log.warn("远程端口超出范围 [port:{}]，使用默认端口22", portObj);
                }
            } catch (NumberFormatException e) {
                port = 22;
                log.warn("远程端口格式错误 [port:{}]，使用默认端口22", portObj);
            }
        }

        String user = StrUtil.toString(srv.get("user"));
        String password = StrUtil.toString(srv.get("password"));
        String privateKey = StrUtil.toString(srv.get("privateKey"));

        JSch jsch = new JSch();
        if (StrUtil.isNotBlank(privateKey)) {
            jsch.addIdentity("remote-key", privateKey.getBytes(), null, null);
        }

        Session session = jsch.getSession(user, host, port);
        if (StrUtil.isNotBlank(password)) {
            session.setPassword(password);
        }
        session.setConfig("StrictHostKeyChecking", "no");
        session.connect(SSH_TIMEOUT);
        return session;
    }

    /**
     * 执行本地命令
     */
    private void executeLocalCommand(String command) throws Exception {
        log.info("执行本地命令: {}", command);
        Process process = Runtime.getRuntime().exec(new String[]{"/bin/bash", "-c", command});
        int exitCode = process.waitFor();
        if (exitCode != 0) {
            String errMsg = readInputStream(process.getErrorStream());
            throw new Exception(StrUtil.format("本地命令执行失败 [cmd:{}]，错误：{}", command, errMsg));
        }
    }

    /**
     * 执行远程命令
     */
    private void executeRemoteCommand(Session session, String command) throws Exception {
        log.info("执行远程命令: {}", command);
        ChannelExec exec = (ChannelExec) session.openChannel("exec");
        exec.setCommand(command);
        exec.connect(SSH_TIMEOUT);

        String errMsg = readInputStream(exec.getErrStream());
        while (!exec.isClosed()) {
            Thread.sleep(200);
        }

        if (exec.getExitStatus() != 0) {
            throw new Exception(StrUtil.format("远程命令执行失败 [cmd:{}]，错误：{}", command, errMsg));
        }
        exec.disconnect();
    }

    /**
     * 执行远程命令并返回结果
     */
    private String executeRemoteCommandWithResult(Session session, String command) throws Exception {
        ChannelExec exec = (ChannelExec) session.openChannel("exec");
        exec.setCommand(command);
        exec.connect(SSH_TIMEOUT);
        String result = readInputStream(exec.getInputStream());
        exec.disconnect();
        return result;
    }

    /**
     * 读取输入流
     */
    private String readInputStream(InputStream inputStream) throws IOException {
        if (inputStream == null) {
            return "";
        }
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, "UTF-8"))) {
            return reader.lines().collect(Collectors.joining(System.lineSeparator()));
        }
    }

    /**
     * 转义 Shell 命令参数，防止注入攻击
     */
    private String escapeShellArg(String arg) {
        if (StrUtil.isBlank(arg)) {
            return "''";
        }
        return "'" + arg.replace("'", "'\\''") + "'";
    }

    /**
     * SSH Session 包装类（自动关闭）
     */
    private static class SshSessionWrapper implements AutoCloseable {
        private final Session session;

        public SshSessionWrapper(Session session) {
            this.session = session;
        }

        public Session getSession() {
            return session;
        }

        @Override
        public void close() {
            if (session != null && session.isConnected()) {
                session.disconnect();
                log.debug("SSH Session 已关闭");
            }
        }
    }

    /**
     * 更新资产状态（部署成功）
     */
    private void updateAssetAfterDeploySuccess(UserAsset asset, SourceMarket market, String actualDeployDir, String accessUrl) {
        asset.setDeployStatus(2);
        asset.setDeployPath(actualDeployDir);
        asset.setLastDeployTime(new Date());
        asset.setSourceZipUrl(market.getBasePath());
        asset.setVersion(market.getCurrentVersion());
        userAssetsMapper.updateById(asset);

        userAssetsMapper.updateDeployStatus(asset.getId(), 2, actualDeployDir, new Date(), market.getTitle(),
                StrUtil.format("部署成功，访问地址：{}", accessUrl));
    }

    /**
     * 更新部署日志（成功）
     */
    private void updateDeployLogAfterSuccess(DeployLog deployLog, String actualDeployDir, String accessUrl) {
        deployLog.setEndTime(new Date());
        deployLog.setStatus("success");
        deployLog.setDeployPath(actualDeployDir);
        deployLog.setMessage(StrUtil.format("部署成功，访问地址：{}", accessUrl));
        deployLogMapper.updateById(deployLog);
    }

    @Override
    public boolean updateSource(Long assetId) {
        UserAsset asset = userAssetsMapper.selectAssetsById(assetId);
        if (asset == null) {
            throw new ServiceException(StrUtil.format("资产不存在 [assetId:{}]", assetId));
        }

        SourceMarket market = sourceMarketMapper.selectById(asset.getMarketId());
        if (market == null) {
            throw new ServiceException(StrUtil.format("源码包不存在 [marketId:{}]", asset.getMarketId()));
        }

        if (market.getCurrentVersion().equals(asset.getVersion())) {
            throw new ServiceException(StrUtil.format("当前已是最新版本 [assetId:{}][version:{}]", assetId, asset.getVersion()));
        }

        userAssetsMapper.updateDeployStatus(assetId, 1, null, new Date(), market.getTitle(),
                StrUtil.format("开始更新代码 [当前版本:{}→最新版本:{}]", asset.getVersion(), market.getCurrentVersion()));

        try {
            boolean success = deploy(assetId);
            if (success) {
                UserAsset updateVo = new UserAsset();
                updateVo.setId(assetId);
                updateVo.setVersion(market.getCurrentVersion());
                userAssetsMapper.updateById(updateVo);
                return true;
            } else {
                throw new Exception("部署环节返回失败");
            }
        } catch (Exception e) {
            log.error("更新代码异常 [assetId:{}]", assetId, e);
            userAssetsMapper.updateDeployStatus(assetId, 3, null, new Date(), market.getTitle(),
                    StrUtil.format("更新失败：{}", e.getMessage()));
            throw new ServiceException(StrUtil.format("更新失败：{}", e.getMessage()));
        }
    }

    @Override
    public Map<String, Object> getDeployStatus(Long assetId) {
        UserAsset asset = userAssetsMapper.selectAssetsById(assetId);
        if (asset == null) {
            throw new ServiceException(StrUtil.format("资产不存在 [assetId:{}]", assetId));
        }

        Map<String, Object> result = new HashMap<>();
        result.put("deployStatus", asset.getDeployStatus());
        result.put("deployPath", asset.getDeployPath());
        result.put("lastDeployTime", asset.getLastDeployTime());
        result.put("version", asset.getVersion());
        result.put("frontendEntry", asset.getFrontendEntry());

        try {
            if (StrUtil.isNotBlank(asset.getServerInfo())) {
                result.put("serverInfo", JSON.parseObject(asset.getServerInfo(), Map.class));
            } else {
                result.put("serverInfo", new HashMap<>());
            }
        } catch (Exception e) {
            log.warn("解析服务器信息失败 [assetId:{}]", assetId, e);
            result.put("serverInfo", new HashMap<>());
        }

        // 构建访问地址
        result.put("accessUrl", buildAccessUrl(asset, asset.getFrontendEntry()));

        DeployLog lastLog = deployLogMapper.selectLatestByAssetId(assetId);
        if (lastLog != null) {
            result.put("lastLog", lastLog);
        }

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
        List<Long> assetIds = userAssetsMapper.selectList(wr).stream()
                .map(UserAsset::getId)
                .collect(Collectors.toList());

        log.info("开始批量更新 [资产数量:{}]", assetIds.size());
        for (Long id : assetIds) {
            try {
                updateSource(id);
                log.info("批量更新成功 [assetId:{}]", id);
            } catch (Exception e) {
                log.error("批量更新失败 [assetId:{}]", id, e);
            }
        }
        log.info("批量更新完成 [资产数量:{}]", assetIds.size());
    }
}