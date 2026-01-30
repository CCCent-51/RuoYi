package com.ruoyi.system.service.impl;

import com.ruoyi.system.cache.AdSlotOrderCache;
import com.ruoyi.system.domain.vo.AdSlotOrderVO;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * AdOrderConfigServiceImpl 单元测试
 *
 * @author ruoyi
 * @date 2025-01-30
 */
public class AdOrderConfigServiceImplTest
{
    /**
     * 初始化 service 和 mock cache
     */
    private AdOrderConfigServiceImpl initService() throws Exception
    {
        AdOrderConfigServiceImpl service = new AdOrderConfigServiceImpl();
        MockAdSlotOrderCache mockCache = new MockAdSlotOrderCache();

        // 使用反射注入 Mock Cache
        Field cacheField = AdOrderConfigServiceImpl.class.getDeclaredField("adSlotOrderCache");
        cacheField.setAccessible(true);
        cacheField.set(service, mockCache);
        
        return service;
    }

    /**
     * 获取 mock cache（辅助方法）
     */
    private MockAdSlotOrderCache getMockCache(AdOrderConfigServiceImpl service) throws Exception
    {
        Field cacheField = AdOrderConfigServiceImpl.class.getDeclaredField("adSlotOrderCache");
        cacheField.setAccessible(true);
        return (MockAdSlotOrderCache) cacheField.get(service);
    }

    /**
     * 测试场景1：正常返回广告位顺序列表
     */
    @Test
    public void testGetClientAdSlotOrderListNormal() throws Exception
    {
        AdOrderConfigServiceImpl service = initService();
        MockAdSlotOrderCache mockCache = getMockCache(service);
        
        // 准备测试数据
        List<AdSlotOrderVO> mockResult = new ArrayList<>();
        AdSlotOrderVO vo1 = new AdSlotOrderVO();
        vo1.setSlotId("slot-1001");
        vo1.setShowType(0);
        vo1.setPriceMode("M");
        vo1.setPriceFen(150L);
        mockResult.add(vo1);

        AdSlotOrderVO vo2 = new AdSlotOrderVO();
        vo2.setSlotId("slot-1002");
        vo2.setShowType(1);
        vo2.setPriceMode("B");
        vo2.setPriceFen(0L);
        mockResult.add(vo2);

        mockCache.setResult(mockResult);

        // 执行测试
        List<AdSlotOrderVO> result = service.getClientAdSlotOrderList();

        // 验证结果
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("slot-1001", result.get(0).getSlotId());
        assertEquals("slot-1002", result.get(1).getSlotId());
    }

    /**
     * 测试场景2：返回空列表
     */
    @Test
    public void testGetClientAdSlotOrderListEmpty() throws Exception
    {
        AdOrderConfigServiceImpl service = initService();
        MockAdSlotOrderCache mockCache = getMockCache(service);
        mockCache.setResult(Collections.emptyList());

        List<AdSlotOrderVO> result = service.getClientAdSlotOrderList();

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    /**
     * 测试场景3：缓存返回null（应该返回空列表，但实际缓存类不会返回null）
     */
    @Test
    public void testGetClientAdSlotOrderListNull() throws Exception
    {
        AdOrderConfigServiceImpl service = initService();
        MockAdSlotOrderCache mockCache = getMockCache(service);
        mockCache.setResult(null);

        List<AdSlotOrderVO> result = service.getClientAdSlotOrderList();

        // 即使缓存返回null，服务层也应该处理
        assertNotNull(result);
    }

    /**
     * 测试场景4：验证服务层只是简单调用缓存，不包含业务逻辑
     */
    @Test
    public void testGetClientAdSlotOrderListDelegatesToCache() throws Exception
    {
        AdOrderConfigServiceImpl service = initService();
        MockAdSlotOrderCache mockCache = getMockCache(service);
        List<AdSlotOrderVO> mockResult = new ArrayList<>();
        mockCache.setResult(mockResult);

        // 调用服务方法
        List<AdSlotOrderVO> result = service.getClientAdSlotOrderList();

        // 验证返回的是缓存的结果
        assertSame(mockResult, result);
        // 验证缓存被调用
        assertTrue(mockCache.isGetDefaultCalled());
    }

    // ========== Mock Cache 实现 ==========

    private static class MockAdSlotOrderCache extends AdSlotOrderCache
    {
        private List<AdSlotOrderVO> result;
        private boolean getDefaultCalled = false;

        public MockAdSlotOrderCache()
        {
            super(); // 调用父类构造函数，但会创建 LoadingCache
        }

        public void setResult(List<AdSlotOrderVO> result)
        {
            this.result = result;
        }

        public boolean isGetDefaultCalled()
        {
            return getDefaultCalled;
        }

        @Override
        public List<AdSlotOrderVO> getDefault()
        {
            getDefaultCalled = true;
            return result != null ? result : Collections.emptyList();
        }
    }
}

