package com.ruoyi.system.service.impl;

import com.ruoyi.system.domain.AdSlot;
import com.ruoyi.system.domain.QuickApp;
import com.ruoyi.system.mapper.AdSlotMapper;
import com.ruoyi.system.mapper.QuickAppMapper;
import org.junit.jupiter.api.Test;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * 广告位列表回填逻辑单元测试 (手动 Mock 实现)
 */
public class AdSlotServiceImplTest {

    @Test
    public void testSelectAdSlotList_ForManagement_BatchFilling() throws Exception {
        // 1. 创建 Service 实例
        AdSlotServiceImpl adSlotService = new AdSlotServiceImpl();

        // 2. 手动注入 Mock Mapper
        injectField(adSlotService, "adSlotMapper", new MockAdSlotMapper());
        injectField(adSlotService, "quickAppMapper", new MockQuickAppMapper());

        // 3. 执行测试
        List<AdSlot> result = adSlotService.selectAdSlotListForManagement(new AdSlot());

        // 4. 验证回填
        assertEquals(2, result.size());
        assertEquals("测试应用101", result.get(0).getAppName());
        assertEquals("com.test.101", result.get(0).getAppBundle());
    }

    private void injectField(Object target, String fieldName, Object value) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }

    private static class MockAdSlotMapper implements AdSlotMapper {
        @Override
        public List<AdSlot> selectAdSlotList(AdSlot adSlot) {
            AdSlot s1 = new AdSlot(); s1.setAppId(101L);
            AdSlot s2 = new AdSlot(); s2.setAppId(102L);
            return Arrays.asList(s1, s2);
        }
        @Override public AdSlot selectAdSlotByAdSlotId(Long id) { return null; }
        @Override public AdSlot selectAdSlotByAdnSlotId(String id) { return null; }
        @Override public int insertAdSlot(AdSlot a) { return 0; }
        @Override public int updateAdSlot(AdSlot a) { return 0; }
        @Override public int deleteAdSlotById(Long id) { return 0; }
        @Override public int deleteAdSlotByIds(Long[] ids) { return 0; }
    }

    private static class MockQuickAppMapper implements QuickAppMapper {
        @Override
        public List<QuickApp> selectQuickAppByAppIds(List<Long> ids) {
            QuickApp a1 = new QuickApp(); a1.setAppId(101L); a1.setAppName("测试应用101"); a1.setAppBundle("com.test.101");
            QuickApp a2 = new QuickApp(); a2.setAppId(102L); a2.setAppName("测试应用102"); a2.setAppBundle("com.test.102");
            return Arrays.asList(a1, a2);
        }
        @Override public QuickApp selectQuickAppByAppId(Long id) { return null; }
        @Override public List<QuickApp> selectQuickAppList(QuickApp q) { return null; }
        @Override public int insertQuickApp(QuickApp q) { return 0; }
        @Override public int updateQuickApp(QuickApp q) { return 0; }
        @Override public int deleteQuickAppByAppId(Long id) { return 0; }
        @Override public int deleteQuickAppByAppIds(Long[] ids) { return 0; }
        @Override public QuickApp selectQuickAppByBundle(String b) { return null; }
        @Override public QuickApp selectQuickAppByBundleShort(String s) { return null; }
    }
}

