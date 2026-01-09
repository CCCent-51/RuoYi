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
import com.ruoyi.system.service.UserAssetService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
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
    private final LicenseMapper licenseMapper;

    @Override
    public Map<String, Object> getInstalledAssets(int page, int size, String query) {
        PageHelper.startPage(page, size);
        List<UserAssetDTO> list = userAssetsMapper.selectInstalledAssets(query);

        // 为每个资产查询域名状态
        for (UserAssetDTO asset : list) {
            List<AssetDomainDTO> domainHealth = getDomainHealth(asset.getId());
            ArrayList<String> fullUrl = new ArrayList<>();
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

        // 处理国家白名单JSON - 修复逻辑
        if (dto.getCountryWhitelist() != null && !dto.getCountryWhitelist().isEmpty()) {
            entity.setCountryWhitelist(JSON.toJSONString(dto.getCountryWhitelist()));
        } else {
            entity.setCountryWhitelist("[]"); // 设置为空数组JSON
        }

        entity.setCertificateEmail(dto.getCertificateEmail());
        entity.setErrorMessage(dto.getErrorMessage());
        entity.setDeductionNote(dto.getDeductionNote());
        entity.setCurrencySymbol(dto.getCurrencySymbol());
        entity.setDeductionAmount(dto.getDeductionAmount());
        entity.setSuccessMessage(dto.getSuccessMessage());
        entity.setSuccessUrl(dto.getSuccessUrl());

        // 修复：添加 vcodeTemplate 字段映射
        entity.setVcodeTemplate(dto.getVcodeTemplate());
        entity.setEnableLoginSync(dto.getEnableLoginSync());

        // 设置状态，如果为空则默认为1（正常）
        entity.setStatus(dto.getStatus() != null ? dto.getStatus() : 1);

        return entity;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean installSource(Integer marketId, String hardwareHash) {
        if (marketId == null || marketId == 0) {
            throw new ServiceException("参数错误");
        }
        if (hardwareHash == null || hardwareHash.isEmpty()) {
            throw new ServiceException("激活错误");
        }
        LambdaQueryWrapper<SysLicense> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysLicense::getBoundHardwareHash, hardwareHash);
        wrapper.orderByDesc(SysLicense::getCreateTime);
        List<SysLicense> sysLicenses = licenseMapper.selectList(wrapper);
        if (CollectionUtils.isEmpty(sysLicenses)) {
            throw new ServiceException("激活错误");
        }
        SysLicense sysLicense = sysLicenses.get(0);
        Integer remainingDownloads = sysLicense.getRemainingDownloads();
        if (remainingDownloads == null || remainingDownloads == 0) {
            throw new ServiceException("暂无下载量");
        }

        Map<String, Object> map = new HashMap<>();
        map.put("market_id", marketId);
        List<UserAsset> userAssetList = userAssetsMapper.selectByMap(map);
        if (CollectionUtils.isNotEmpty(userAssetList)) {
            throw new ServiceException("当前源码已安装，不可重复安装");
        }
        // 1. 查询市场源码模板详情
        SourceMarket market = sourceMarketMapper.selectById(marketId);
        if (market == null) {
            throw new RuntimeException("安装失败：未找到对应的源码模板");
        }

        // 2. 创建用户资产对象，并从模板拷贝初始值
        UserAsset newAsset = new UserAsset();
        newAsset.setMarketId(market.getId());
        newAsset.setTitle(market.getTitle()); // 默认使用源码名称作为资产标题
        newAsset.setVersion(market.getCurrentVersion());

        // 3. 设置默认初始化配置 (对应 Step 1 & Step 2 的初始状态)
        newAsset.setUseIpRegistry(1);       // 默认开启防红
        newAsset.setBlockComputer(0);       // 默认不拦截PC
        newAsset.setCurrencySymbol("$");    // 默认货币
        newAsset.setDeductionAmount(BigDecimal.valueOf(0.00));  // 默认金额
        newAsset.setStatus(1);              // 状态：正常

        // 4. 执行插入
        int rows = userAssetsMapper.insert(newAsset);

        // 5. 如果有默认域名或初始化SSL日志的需求，可以在此继续扩展
        // todo

        // 6.扣减下载量
        remainingDownloads = remainingDownloads - 1;
        sysLicense.setRemainingDownloads(remainingDownloads);

        licenseMapper.updateById(sysLicense);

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
        // 使用 Mapper 查询，会自动处理关联的域名数据
        UserAssetDTO assetDTO = userAssetsMapper.selectById(id);
        if (assetDTO == null) {
            throw new ServiceException("未找到对应的资产配置");
        }
        List<AssetDomainDTO> domainHealth = getDomainHealth(assetDTO.getId());
        assetDTO.setDomains(domainHealth);
        return assetDTO;
    }
}