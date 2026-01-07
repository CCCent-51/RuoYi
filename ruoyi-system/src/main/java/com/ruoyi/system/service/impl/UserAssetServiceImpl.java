package com.ruoyi.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.pagehelper.PageHelper;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.system.domain.SourceMarket;
import com.ruoyi.system.domain.UserAsset;
import com.ruoyi.system.mapper.SourceMarketMapper;
import com.ruoyi.system.mapper.UserAssetMapper;
import com.ruoyi.system.service.UserAssetService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class UserAssetServiceImpl implements UserAssetService {

    private final UserAssetMapper userAssetMapper;

    private final SourceMarketMapper marketMapper;

    @Override
    public IPage<UserAsset> getInstalledAssets(int page, int size, String query) {
        PageHelper.startPage(page, size);
        LambdaQueryWrapper<UserAsset> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(query)) {
            wrapper.like(UserAsset::getTitle, query);
        }
        wrapper.orderByDesc(UserAsset::getCreateTime);
        List<UserAsset> userAssetList = userAssetMapper.selectList( wrapper);
        IPage<UserAsset> iPage = new Page<>();
        iPage.setTotal(userAssetMapper.selectCount(wrapper));
        iPage.setRecords(userAssetList);
        return iPage;
    }

    @Override
    public boolean updateAssetConfig(Integer id, UserAsset data) {
        data.setId(id);
        return userAssetMapper.updateById(data) > 0;
    }

    @Override
    public boolean installSource(Integer marketId) {
        SourceMarket sourceMarket = marketMapper.selectById(marketId);
        UserAsset newUserAsset = new UserAsset();
        newUserAsset.setMarketId(marketId);
        newUserAsset.setTitle(sourceMarket.getTitle());
        newUserAsset.setStatus(1);
        return userAssetMapper.insert(newUserAsset) > 0;
    }

    @Override
    public boolean deleteAsset(Integer id) {
        return userAssetMapper.deleteById(id) > 0;
    }

    @Override
    public Map<String, Object> getDomainHealth(Integer id) {
        // 模拟获取健康状态逻辑
        Map<String, Object> status = new HashMap<>();
        status.put("assetId", id);
        status.put("isOnline", true);
        status.put("lastCheck", LocalDateTime.now());
        return status;
    }
}