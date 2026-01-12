package com.ruoyi.system.service.impl;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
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

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DeployServiceImpl implements DeployService {

    private static final Logger log = LoggerFactory.getLogger(DeployServiceImpl.class);
    private final UserAssetMapper userAssetsMapper;
    private final SourceMarketMapper sourceMarketMapper;
    private final DeployLogMapper deployLogMapper;

    @Override
    @Async
    public void asyncDeploy(Long assetId) {
        deploy(assetId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deploy(Long assetId) {
        // 1. 获取资产信息
        UserAsset asset = userAssetsMapper.selectAssetsById(assetId);
        if (asset == null) {
            throw new ServiceException("资产不存在");
        }

        // 2. 更新部署状态为部署中
        userAssetsMapper.updateDeployStatus(assetId, 1, null, new Date(), null,"开始部署...");

        // 3. 记录部署日志
        DeployLog log = new DeployLog();
        log.setAssetId(assetId);
        log.setStartTime(new Date());
        log.setStatus("deploying");
        log.setMessage("开始部署");
        deployLogMapper.insert(log);

        try {
            // 4. 获取源码包信息
            SourceMarket market = sourceMarketMapper.selectById(asset.getMarketId());
            String zipUrl = asset.getSourceZipUrl() != null ? asset.getSourceZipUrl() : market.getBasePath();

            // 5. 模拟部署过程
            String deployPath = "/var/www/html/" + generateDeployPath(asset);
            Thread.sleep(3000); // 模拟部署耗时

            // 6. 更新部署信息
            userAssetsMapper.updateDeployStatus(assetId, 2, deployPath, new Date(), market.getTitle(), "部署成功");

            // 7. 更新部署日志
            log.setEndTime(new Date());
            log.setStatus("success");
            log.setDeployPath(deployPath);
            log.setMessage("部署成功");
            deployLogMapper.updateById(log);

            return true;

        } catch (Exception e) {
            // 部署失败
            userAssetsMapper.updateDeployStatus(assetId, 3, null, new Date(), null, "部署失败: " + e.getMessage());

            log.setEndTime(new Date());
            log.setStatus("failed");
            log.setMessage("部署失败: " + e.getMessage());
            deployLogMapper.updateById(log);

            throw new ServiceException("部署失败: " + e.getMessage());
        }
    }

    @Override
    public boolean updateSource(Long assetId) {
        UserAsset asset = userAssetsMapper.selectAssetsById(assetId);
        if (asset == null) {
            throw new ServiceException("资产不存在");
        }

        // 1. 检查是否需要更新
        SourceMarket market = sourceMarketMapper.selectById(asset.getMarketId());
        if (market.getCurrentVersion().equals(asset.getVersion())) {
            throw new ServiceException("当前已是最新版本");
        }

        // 2. 开始更新
        userAssetsMapper.updateDeployStatus(assetId, 1, null, new Date(), market.getTitle(), "开始更新代码...");

        try {
            // 3. 模拟更新过程
            Thread.sleep(2000);

            // 4. 更新版本信息
            asset.setVersion(market.getCurrentVersion());
            userAssetsMapper.updateById(asset);

            // 5. 更新部署状态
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
        if (asset == null) {
            throw new ServiceException("资产不存在");
        }

        Map<String, Object> result = new HashMap<>();
        result.put("deployStatus", asset.getDeployStatus());
        result.put("deployPath", asset.getDeployPath());
        result.put("lastDeployTime", asset.getLastDeployTime());
        result.put("version", asset.getVersion());

        // 处理serverInfo JSON
        if (asset.getServerInfo() != null) {
            try {
                Map<String, Object> serverInfo = JSON.parseObject(asset.getServerInfo(), Map.class);
                result.put("serverInfo", serverInfo);
            } catch (Exception e) {
                result.put("serverInfo", new HashMap<>());
            }
        } else {
            result.put("serverInfo", new HashMap<>());
        }

        // 获取最近的部署日志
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
        List<Long> collect = userAssetsMapper.selectList(wr).stream().map(UserAsset::getId).collect(Collectors.toList());
        for (Long id : collect) {
            try {
                updateSource(id);
            } catch (Exception e) {
                log.info(e.getMessage());
            }
        }
    }

    private String generateDeployPath(UserAsset asset) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
        return "asset_" + asset.getId() + "_" + sdf.format(new Date());
    }
}