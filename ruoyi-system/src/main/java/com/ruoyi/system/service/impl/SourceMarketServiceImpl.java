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
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SourceMarketServiceImpl implements SourceMarketService {

    private final SourceMarketMapper sourceMarketMapper;

    @Override
    public IPage<SourceMarket> listPage(int page, int size, String title, String category) {
        PageHelper.startPage(page, size);
        LambdaQueryWrapper<SourceMarket> wrapper = new LambdaQueryWrapper<>();

        if (StringUtils.hasText(title)) {
            wrapper.like(SourceMarket::getTitle, title);
        }

        if (StringUtils.hasText(category)) {
            wrapper.eq(SourceMarket::getCategory, category);
        }

        wrapper.orderByDesc(SourceMarket::getCreateTime);

        List<SourceMarket> sourceMarketPage = sourceMarketMapper.selectList(wrapper);
        IPage<SourceMarket> iPage = new Page<>();
        iPage.setRecords(sourceMarketPage);
        iPage.setTotal(sourceMarketMapper.selectCount(wrapper));
        return iPage;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean create(SourceMarket sourceMarket) {
        sourceMarket.setCreateTime(new Date());
        return sourceMarketMapper.insert(sourceMarket) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean update(SourceMarket sourceMarket) {
        return sourceMarketMapper.updateById(sourceMarket) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean delete(Integer id) {
        return sourceMarketMapper.deleteById(id) > 0;
    }

    @Override
    public SourceMarket getById(Integer id) {
        return sourceMarketMapper.selectById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchDelete(List<Integer> ids) {
        return sourceMarketMapper.deleteBatchIds(ids) > 0;
    }
}