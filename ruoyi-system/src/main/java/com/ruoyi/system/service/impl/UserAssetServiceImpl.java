package com.ruoyi.system.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.ruoyi.system.domain.AssetDomains;
import com.ruoyi.system.domain.SourceMarket;
import com.ruoyi.system.domain.UserAsset;
import com.ruoyi.system.domain.dto.UserAssetDTO;
import com.ruoyi.system.mapper.AssetDomainsMapper;
import com.ruoyi.system.mapper.SourceMarketMapper;
import com.ruoyi.system.mapper.UserAssetMapper;
import com.ruoyi.system.service.UserAssetService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class UserAssetServiceImpl implements UserAssetService {

    private final UserAssetMapper userAssetsMapper;
    private final AssetDomainsMapper assetDomainsMapper;
    private final SourceMarketMapper sourceMarketMapper;

    @Override
    public Map<String, Object> getInstalledAssets(int page, int size, String query) {
        PageHelper.startPage(page, size);
        // 调用包含联表查询的 Mapper
        List<UserAssetDTO> list = userAssetsMapper.selectInstalledAssets(query);
        PageInfo<UserAssetDTO> pageInfo = new PageInfo<>(list);

        Map<String, Object> result = new HashMap<>();
        result.put("rows", pageInfo.getList());
        result.put("total", pageInfo.getTotal());
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateAssetConfig(UserAssetDTO data) {
        // 1. 更新主表 user_assets
        userAssetsMapper.updateById(data);

        // 2. 处理域名关联 (先删后增 或 比较差异更新)
        // 这里采用先删除该资产下所有旧域名，再插入新域名的逻辑（最稳健）
        assetDomainsMapper.deleteByAssetId(data.getId());

        if (data.getDomains() != null && !data.getDomains().isEmpty()) {
            for (AssetDomains domain : data.getDomains()) {
                domain.setAssetId(data.getId());
                assetDomainsMapper.insert(domain);
            }
        }
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean installSource(Integer marketId) {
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
    public List<Map<String, Object>> getDomainHealth(Integer assetId) {
        return assetDomainsMapper.selectHealthStatusByAssetId(assetId);
    }
}