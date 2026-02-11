package com.ruoyi.system.service.impl;

import com.ruoyi.system.domain.AdMatchStrategyConfig;
import com.ruoyi.system.domain.AdOrderConfig;
import com.ruoyi.system.mapper.AdMatchStrategyConfigMapper;
import com.ruoyi.system.mapper.AdOrderConfigMapper;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * AdMatchStrategyConfigServiceImpl 单元测试
 */
public class AdMatchStrategyConfigServiceImplTest {

    /**
     * 辅助方法：初始化 Service 并注入 Mock Mapper
     */
    private TestContext initService() throws Exception {
        AdMatchStrategyConfigServiceImpl service = new AdMatchStrategyConfigServiceImpl();
        MockAdMatchStrategyConfigMapper mockStrategyMapper = new MockAdMatchStrategyConfigMapper();
        MockAdOrderConfigMapper mockOrderMapper = new MockAdOrderConfigMapper();

        injectField(service, "adMatchStrategyConfigMapper", mockStrategyMapper);
        injectField(service, "adOrderConfigMapper", mockOrderMapper);

        return new TestContext(service, mockStrategyMapper, mockOrderMapper);
    }

    private void injectField(Object target, String fieldName, Object value) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }

    @Test
    public void testInsertSuccess() throws Exception {
        TestContext ctx = initService();
        AdMatchStrategyConfig config = new AdMatchStrategyConfig();
        config.setAppId(1L);
        config.setConfigId(100L);
        config.setSequence(1);
        config.setMatchCondition("[{\"fieldName\":\"channel_id\",\"matchType\":\"in\",\"matchValue\":\"123,456\"}]");

        AdOrderConfig orderConfig = new AdOrderConfig();
        orderConfig.setId(100L);
        orderConfig.setAppId(1L);
        ctx.mockOrderMapper.setOrderConfig(orderConfig);

        int result = ctx.service.insertAdMatchStrategyConfig(config);
        assertEquals(1, result);
        assertNotNull(config.getCreateTimeUnix());
        assertEquals(1, config.getValid());
    }

    @Test
    public void testInsertAppIdMismatch() throws Exception {
        TestContext ctx = initService();
        AdMatchStrategyConfig config = new AdMatchStrategyConfig();
        config.setAppId(1L);
        config.setConfigId(100L);
        config.setSequence(1);
        config.setMatchCondition("[{\"fieldName\":\"channel_id\",\"matchType\":\"in\",\"matchValue\":\"123\"}]");

        AdOrderConfig orderConfig = new AdOrderConfig();
        orderConfig.setId(100L);
        orderConfig.setAppId(2L); // 属于 appId 2
        ctx.mockOrderMapper.setOrderConfig(orderConfig);

        assertThrows(IllegalArgumentException.class, () -> {
            ctx.service.insertAdMatchStrategyConfig(config);
        }, "关联配置与快应用不匹配");
    }

    @Test
    public void testMatchValueWithSpace() throws Exception {
        TestContext ctx = initService();
        AdMatchStrategyConfig config = new AdMatchStrategyConfig();
        config.setAppId(1L);
        config.setConfigId(100L);
        config.setSequence(1);
        config.setMatchCondition("[{\"fieldName\":\"channel_id\",\"matchType\":\"in\",\"matchValue\":\"123 456\"}]");

        AdOrderConfig orderConfig = new AdOrderConfig();
        orderConfig.setId(100L);
        orderConfig.setAppId(1L);
        ctx.mockOrderMapper.setOrderConfig(orderConfig);

        assertThrows(IllegalArgumentException.class, () -> {
            ctx.service.insertAdMatchStrategyConfig(config);
        }, "匹配值不允许包含空格");
    }

    @Test
    public void testMatchValueContinuousComma() throws Exception {
        TestContext ctx = initService();
        AdMatchStrategyConfig config = new AdMatchStrategyConfig();
        config.setAppId(1L);
        config.setConfigId(100L);
        config.setSequence(1);
        config.setMatchCondition("[{\"fieldName\":\"channel_id\",\"matchType\":\"in\",\"matchValue\":\"123,,456\"}]");

        AdOrderConfig orderConfig = new AdOrderConfig();
        orderConfig.setId(100L);
        orderConfig.setAppId(1L);
        ctx.mockOrderMapper.setOrderConfig(orderConfig);

        assertThrows(IllegalArgumentException.class, () -> {
            ctx.service.insertAdMatchStrategyConfig(config);
        }, "匹配值不允许出现连续逗号");
    }

    @Test
    public void testSequenceNotUnique() throws Exception {
        TestContext ctx = initService();
        AdMatchStrategyConfig config = new AdMatchStrategyConfig();
        config.setAppId(1L);
        config.setConfigId(100L);
        config.setSequence(1);
        config.setMatchCondition("[{\"fieldName\":\"channel_id\",\"matchType\":\"in\",\"matchValue\":\"123\"}]");

        AdOrderConfig orderConfig = new AdOrderConfig();
        orderConfig.setId(100L);
        orderConfig.setAppId(1L);
        ctx.mockOrderMapper.setOrderConfig(orderConfig);
        
        ctx.mockStrategyMapper.setExists(true); // 模拟序号已存在

        assertThrows(IllegalArgumentException.class, () -> {
            ctx.service.insertAdMatchStrategyConfig(config);
        }, "序号已存在，不允许重复");
    }

    // 辅助类，包装 Service 和 Mock 对象
    private static class TestContext {
        final AdMatchStrategyConfigServiceImpl service;
        final MockAdMatchStrategyConfigMapper mockStrategyMapper;
        final MockAdOrderConfigMapper mockOrderMapper;

        TestContext(AdMatchStrategyConfigServiceImpl service, MockAdMatchStrategyConfigMapper sm, MockAdOrderConfigMapper om) {
            this.service = service;
            this.mockStrategyMapper = sm;
            this.mockOrderMapper = om;
        }
    }

    // ========== Mock Mapper 实现 ==========

    private static class MockAdMatchStrategyConfigMapper implements AdMatchStrategyConfigMapper {
        private boolean exists = false;
        public void setExists(boolean exists) { this.exists = exists; }

        @Override public int insertAdMatchStrategyConfig(AdMatchStrategyConfig config) { return 1; }
        @Override public int countSequenceExists(Long appId, Integer sequence, Long excludeId) { return exists ? 1 : 0; }
        
        @Override public AdMatchStrategyConfig selectAdMatchStrategyConfigByStrategyId(Long id) { return null; }
        @Override public List<AdMatchStrategyConfig> selectAdMatchStrategyConfigList(AdMatchStrategyConfig c) { return Collections.emptyList(); }
        @Override public int updateAdMatchStrategyConfig(AdMatchStrategyConfig c) { return 1; }
        @Override public int deleteAdMatchStrategyConfigByStrategyId(Long id) { return 1; }
        @Override public int deleteAdMatchStrategyConfigByStrategyIds(Long[] ids) { return 1; }
    }

    private static class MockAdOrderConfigMapper implements AdOrderConfigMapper {
        private AdOrderConfig orderConfig;
        public void setOrderConfig(AdOrderConfig orderConfig) { this.orderConfig = orderConfig; }

        @Override public AdOrderConfig selectAdOrderConfigById(Long id) { return orderConfig; }

        @Override public List<AdOrderConfig> selectAdOrderConfigList(AdOrderConfig c) { return Collections.emptyList(); }
        @Override public AdOrderConfig selectMinIdConfig() { return null; }
        @Override public List<AdOrderConfig> selectTop3MinIdConfigs() { return Collections.emptyList(); }
        @Override public List<AdOrderConfig> selectAdOrderConfigByIds(List<Long> ids) { return Collections.emptyList(); }
        @Override public int insertAdOrderConfig(AdOrderConfig c) { return 1; }
        @Override public int updateAdOrderConfig(AdOrderConfig c) { return 1; }
        @Override public int deleteAdOrderConfigById(Long id) { return 1; }
        @Override public int deleteAdOrderConfigByIds(Long[] ids) { return 1; }
    }
}
