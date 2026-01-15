package com.ruoyi.system.service.impl;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.system.domain.AssetDomains;
import com.ruoyi.system.domain.SourceMarket;
import com.ruoyi.system.domain.SysLicense;
import com.ruoyi.system.domain.UserAsset;
import com.ruoyi.system.domain.dto.AssetDomainDTO;
import com.ruoyi.system.domain.dto.UserAssetDTO;
import com.ruoyi.system.mapper.AssetDomainsMapper;
import com.ruoyi.system.mapper.LicenseMapper;
import com.ruoyi.system.mapper.SourceMarketMapper;
import com.ruoyi.system.mapper.UserAssetMapper;
import com.ruoyi.system.service.DeployService;
import com.ruoyi.system.service.UserAssetService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;

@Service
@RequiredArgsConstructor
public class UserAssetServiceImpl implements UserAssetService {

    private final UserAssetMapper userAssetsMapper;
    private final AssetDomainsMapper assetDomainsMapper;
    private final SourceMarketMapper sourceMarketMapper;
    @Autowired
    private DeployService deployService;
    private final LicenseMapper licenseMapper;

    @Override
    public Map<String, Object> getInstalledAssets(int page, int size, String query, Integer deployStatus, Integer marketStatus) {
        PageHelper.startPage(page, size);
        // 修复：添加orderBy参数
        List<UserAssetDTO> list = userAssetsMapper.selectInstalledAssets(query, deployStatus, marketStatus,"createTime");

        // 为每个资产查询域名状态
        for (UserAssetDTO asset : list) {
            List<AssetDomainDTO> domainHealth = getDomainHealth(asset.getId());
            List<String> fullUrl = new ArrayList<>();
            domainHealth.forEach(domain -> {
                fullUrl.add(domain.getFullUrl());
            });
            asset.setDomains(domainHealth);
            asset.setFullUrl(fullUrl);
        }

        PageInfo<UserAssetDTO> pageInfo = new PageInfo<>(list);
        Map<String, Object> result = new HashMap<>();
        result.put("rows", pageInfo.getList());
        result.put("total", pageInfo.getTotal());
        return result;
    }

    private String extractDomain(String fullUrl) {
        if (fullUrl == null || fullUrl.trim().isEmpty()) {
            return "";
        }
        // 从完整URL中提取域名部分
        return fullUrl.replaceAll("/.*", "");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateAssetConfig(UserAssetDTO data) {
        // 验证数据完整性
        if (data.getId() == null) {
            throw new ServiceException("资产ID不能为空");
        }

        // 1. 更新主表 user_assets
        UserAsset userAsset = convertToEntity(data);
        int updateResult = userAssetsMapper.updateById(userAsset);

        if (updateResult == 0) {
            throw new ServiceException("更新资产配置失败");
        }

        // 2. 处理域名关联 - 先删除后插入
        assetDomainsMapper.deleteByAssetId(data.getId());

        if (data.getFullUrl() != null && !data.getFullUrl().isEmpty()) {
            for (String url : data.getFullUrl()) {
                // 验证URL格式
                if (url != null && !url.trim().isEmpty()) {
                    AssetDomains domain = new AssetDomains();
                    domain.setAssetId(data.getId());
                    domain.setDomain(extractDomain(url));
                    domain.setFullUrl(url);
                    domain.setIsOnline(0); // 默认离线，等待健康检查
                    domain.setHttpCode(0);
                    domain.setResponseMs(0L);
                    assetDomainsMapper.insert(domain);
                }
            }
        }

        return true;
    }

    private UserAsset convertToEntity(UserAssetDTO dto) {
        UserAsset entity = new UserAsset();
        entity.setId(dto.getId());
        entity.setMarketId(dto.getMarketId());
        entity.setTitle(dto.getTitle());
        entity.setVersion(dto.getVersion());
        entity.setFrontendEntry(dto.getFrontendEntry());
        entity.setUseIpRegistry(dto.getUseIpRegistry());
        entity.setBlockComputer(dto.getBlockComputer());
        entity.setBlockIOS(dto.getBlockIOS());
        entity.setBlockAndroid(dto.getBlockAndroid());

        // 处理国家白名单JSON
        if (dto.getCountryWhitelist() != null && !dto.getCountryWhitelist().isEmpty()) {
            entity.setCountryWhitelist(JSON.toJSONString(dto.getCountryWhitelist()));
        } else {
            entity.setCountryWhitelist("[]");
        }

        entity.setCertificateEmail(dto.getCertificateEmail());
        entity.setErrorMessage(dto.getErrorMessage());
        entity.setDeductionNote(dto.getDeductionNote());
        entity.setCurrencySymbol(dto.getCurrencySymbol());
        entity.setDeductionAmount(dto.getDeductionAmount());
        entity.setSuccessMessage(dto.getSuccessMessage());
        entity.setSuccessUrl(dto.getSuccessUrl());
        entity.setVcodeTemplate(dto.getVcodeTemplate());
        entity.setEnableLoginSync(dto.getEnableLoginSync());
        entity.setStatus(dto.getStatus() != null ? dto.getStatus() : 1);

        // 修复：添加部署相关字段
        entity.setDeployStatus(dto.getDeployStatus());
        entity.setDeployPath(dto.getDeployPath());
        entity.setSourceZipUrl(dto.getSourceZipUrl());
        entity.setLastDeployTime(dto.getLastDeployTime());
        entity.setServerInfo(dto.getServerInfo() != null ? dto.getServerInfo() : null);
        entity.setDeployLog(dto.getDeployLog());
        entity.setAutoUpdate(dto.getAutoUpdate());

        return entity;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean installSource(Integer marketId, String hardwareHash) {
        // 1. 检查是否已安装
        LambdaQueryWrapper<UserAsset> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserAsset::getMarketId, marketId);
        List<UserAsset> userAssetList = userAssetsMapper.selectList(queryWrapper);

        if (CollectionUtils.isNotEmpty(userAssetList)) {
            throw new ServiceException("当前源码已安装，不可重复安装");
        }

        // 2. 查询市场源码模板详情
        SourceMarket market = sourceMarketMapper.selectById(marketId);
        if (market == null) {
            throw new ServiceException("安装失败：未找到对应的源码模板");
        }

        // 3. 创建用户资产记录
        UserAsset newAsset = new UserAsset();
        newAsset.setMarketId(market.getId());
        newAsset.setTitle(market.getTitle());
        newAsset.setVersion(market.getCurrentVersion());

        // 设置部署相关信息
        newAsset.setSourceZipUrl(market.getBasePath());
        newAsset.setDeployStatus(0); // 未部署
        newAsset.setAutoUpdate(1);   // 默认开启自动更新

        // 设置默认配置
        newAsset.setUseIpRegistry(1);
        newAsset.setBlockComputer(0);
        newAsset.setBlockIOS(0);
        newAsset.setBlockAndroid(0);
        newAsset.setCurrencySymbol("$");
        newAsset.setDeductionAmount(BigDecimal.valueOf(0.00));
        newAsset.setStatus(1);

        // 4. 保存到数据库
        int rows = userAssetsMapper.insert(newAsset);

        // 5. 异步触发首次部署
        if (rows > 0) {
            deployService.asyncDeploy(newAsset.getId());
        }
        // 6. 扣减下载数量
        licenseMapper.updateByHardwareHash(hardwareHash);

        return rows > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteAsset(Long id) {
        // 联动删除：1. 域名表 2. SSL日志表 3. 采集数据表 4. 主表
        assetDomainsMapper.deleteByAssetId(id);
        userAssetsMapper.deleteSslLogsByAssetId(id);
        userAssetsMapper.deleteCapturedDataByAssetId(id);
        return userAssetsMapper.deleteById(id) > 0;
    }

    @Override
    public List<AssetDomainDTO> getDomainHealth(Long assetId) {
        return assetDomainsMapper.selectHealthStatusByAssetId(assetId);
    }

    @Override
    public UserAssetDTO getAssetConfig(Long id) {
        UserAssetDTO assetDTO = userAssetsMapper.selectById(id);
        if (assetDTO == null) {
            throw new ServiceException("未找到对应的资产配置");
        }
        List<AssetDomainDTO> domainHealth = getDomainHealth(assetDTO.getId());
        assetDTO.setDomains(domainHealth);
        return assetDTO;
    }

    // 新增：获取部署中的资产列表
    public List<UserAssetDTO> getDeployingAssets() {
        return userAssetsMapper.selectByDeployStatus(1); // 1=部署中
    }

    // 根据状态获取源码
    public List<UserAssetDTO> selectByMarketStatus(Integer marketStatus) {
        return userAssetsMapper.selectByMarketStatus(marketStatus);
    }

    // 新增：批量更新部署状态
    public boolean batchUpdateDeployStatus(List<Long> assetIds, Integer deployStatus) {
        return userAssetsMapper.batchUpdateDeployStatus(assetIds, deployStatus) > 0;
    }
}