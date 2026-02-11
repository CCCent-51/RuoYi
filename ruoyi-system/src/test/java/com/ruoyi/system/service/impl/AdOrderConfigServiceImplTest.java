package com.ruoyi.system.service.impl;

import com.ruoyi.system.domain.vo.AdSlotOrderVO;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * AdOrderConfigServiceImpl 单元测试（任务三改造后版本）
 */
public class AdOrderConfigServiceImplTest
{
    /**
     * 任务三改造后：getClientAdSlotOrderList() 已废弃，固定返回空列表。
     */
    @Test
    public void testGetClientAdSlotOrderListDeprecatedReturnsEmpty()
    {
        AdOrderConfigServiceImpl service = new AdOrderConfigServiceImpl();
        List<AdSlotOrderVO> result = service.getClientAdSlotOrderList();
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }
}
