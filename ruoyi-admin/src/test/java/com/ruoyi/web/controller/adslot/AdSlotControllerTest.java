package com.ruoyi.web.controller.adslot;

import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.system.domain.AdSlot;
import com.ruoyi.system.domain.QuickApp;
import com.ruoyi.system.service.IAdSlotService;
import com.ruoyi.system.service.IQuickAppService;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * 广告位控制层校验逻辑单元测试 (手动 Mock 实现)
 */
public class AdSlotControllerTest {

    @Test
    public void testAddAdSlot_WithoutAppId() throws Exception {
        AdSlotController controller = new AdSlotController() {
            @Override
            public String getUsername() { return "admin"; }
        };
        injectField(controller, "quickAppService", new MockQuickAppService());
        injectField(controller, "adSlotService", new MockAdSlotService());

        AdSlot adSlot = new AdSlot();
        AjaxResult result = controller.add(adSlot);
        assertEquals(500, result.get("code"));
        assertEquals("所属快应用不能为空", result.get("msg"));
    }

    @Test
    public void testAddAdSlot_WithInvalidAppId() throws Exception {
        AdSlotController controller = new AdSlotController() {
            @Override
            public String getUsername() { return "admin"; }
        };
        injectField(controller, "quickAppService", new MockQuickAppService());
        injectField(controller, "adSlotService", new MockAdSlotService());

        AdSlot adSlot = new AdSlot();
        adSlot.setAppId(999L);
        AjaxResult result = controller.add(adSlot);
        assertEquals(500, result.get("code"));
        assertEquals("所属快应用不存在或已删除", result.get("msg"));
    }

    @Test
    public void testEditAdSlot_WithValidAppId() throws Exception {
        AdSlotController controller = new AdSlotController() {
            @Override
            public String getUsername() { return "admin"; }
        };
        injectField(controller, "quickAppService", new MockQuickAppService());
        injectField(controller, "adSlotService", new MockAdSlotService());

        AdSlot adSlot = new AdSlot();
        adSlot.setAdSlotId(1L);
        adSlot.setAppId(101L);
        adSlot.setAdnSlotId("adn-123");

        AjaxResult result = controller.edit(adSlot);
        assertEquals(200, result.get("code"));
    }

    private void injectField(Object target, String fieldName, Object value) throws Exception {
        Class<?> clazz = target.getClass();
        while (clazz != null) {
            try {
                Field field = clazz.getDeclaredField(fieldName);
                field.setAccessible(true);
                field.set(target, value);
                return;
            } catch (NoSuchFieldException e) {
                clazz = clazz.getSuperclass();
            }
        }
        throw new NoSuchFieldException("Field " + fieldName + " not found in " + target.getClass().getName());
    }

    private static class MockQuickAppService implements IQuickAppService {
        @Override
        public QuickApp selectQuickAppByAppId(Long appId) {
            if (appId != null && appId.equals(101L)) {
                return new QuickApp();
            }
            return null;
        }

        @Override public java.util.List<QuickApp> selectQuickAppList(QuickApp quickApp) { return null; }
        @Override public int insertQuickApp(QuickApp quickApp) { return 0; }
        @Override public int updateQuickApp(QuickApp quickApp) { return 0; }
        @Override public int deleteQuickAppByAppId(Long appId) { return 0; }
        @Override public int deleteQuickAppByAppIds(Long[] appIds) { return 0; }
        @Override public boolean checkBundleExists(String appBundle, Long excludeAppId) { return false; }
        @Override public boolean checkBundleShortExists(String appBundleShort, Long excludeAppId) { return false; }
    }

    private static class MockAdSlotService implements IAdSlotService {
        @Override public AdSlot selectAdSlotByIdForManagement(Long id) { return null; }
        @Override public AdSlot selectAdSlotByAdnSlotIdForManagement(String adnSlotId) { return null; }
        @Override public java.util.List<AdSlot> selectAdSlotList(AdSlot adSlot) { return null; }
        @Override public AdSlot selectAdSlotById(Long id) { return null; }
        @Override public AdSlot selectAdSlotByAdnSlotId(String adnSlotId) { return null; }
        @Override public java.util.List<AdSlot> selectAdSlotListForManagement(AdSlot adSlot) { return null; }
        @Override public int insertAdSlot(AdSlot adSlot) { return 1; }
        @Override public int updateAdSlot(AdSlot adSlot) { return 1; }
        @Override public int deleteAdSlotByIds(Long[] ids) { return 0; }
        @Override public int deleteAdSlotById(Long id) { return 0; }
        @Override public boolean checkAdnSlotIdExists(String adnSlotId, Long excludeId) { return false; }

    }
}

