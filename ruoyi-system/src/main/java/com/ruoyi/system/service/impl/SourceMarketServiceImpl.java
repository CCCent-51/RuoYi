package com.ruoyi.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.pagehelper.PageHelper;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.system.domain.SourceMarket;
import com.ruoyi.system.mapper.SourceMarketMapper;
import com.ruoyi.system.service.SourceMarketService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SourceMarketServiceImpl implements SourceMarketService {

    private final SourceMarketMapper sourceMarketMapper;

    @Override
    public IPage<SourceMarket> listPage(int page, int size, String title) {
        PageHelper.startPage(page, size);
        LambdaQueryWrapper<SourceMarket> wrapper = new LambdaQueryWrapper<>();
        
        // 如果前端传了标题，进行模糊查询
        if (StringUtils.hasText(title)) {
            wrapper.like(SourceMarket::getTitle, title);
        }
        
        // 按创建时间倒序排，让新品排在前面
        wrapper.orderByDesc(SourceMarket::getCreateTime);

        List<SourceMarket> sourceMarketPage = sourceMarketMapper.selectList( wrapper);
        IPage<SourceMarket> iPage = new Page<>();
        iPage.setRecords(sourceMarketPage);
        iPage.setTotal(sourceMarketMapper.selectCount(wrapper));
        return iPage;
    }
}