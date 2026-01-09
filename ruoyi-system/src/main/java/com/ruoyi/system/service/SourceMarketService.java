package com.ruoyi.system.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.ruoyi.system.domain.SourceMarket;

import java.util.List;

public interface SourceMarketService {
    IPage<SourceMarket> listPage(int page, int size, String query, String category);
    boolean create(SourceMarket sourceMarket);
    boolean update(SourceMarket sourceMarket);
    boolean delete(Integer id);
    SourceMarket getById(Integer id);
    boolean batchDelete(List<Integer> ids);
    boolean toggleStatus(Integer id);
}