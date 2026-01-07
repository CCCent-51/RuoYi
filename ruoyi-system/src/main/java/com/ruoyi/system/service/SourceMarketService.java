package com.ruoyi.system.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.ruoyi.system.domain.SourceMarket;

public interface SourceMarketService {
    IPage<SourceMarket> listPage(int page, int size, String title);
}