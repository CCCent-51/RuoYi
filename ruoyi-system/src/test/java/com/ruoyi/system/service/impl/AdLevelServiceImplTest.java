package com.ruoyi.system.service.impl;

import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.system.domain.AdLevel;
import com.ruoyi.system.domain.AdOrderConfig;
import com.ruoyi.system.domain.AdSlot;
import com.ruoyi.system.mapper.AdLevelMapper;
import com.ruoyi.system.service.IAdOrderConfigService;
import com.ruoyi.system.service.IAdSlotService;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

/**
 * AdLevelServiceImpl 单元测试（Mock DB/依赖）
 *
 * @author ruoyi
 * @date 2026-02-08
 */
public class AdLevelServiceImplTest
{
    @Test
    public void testInsertAdLevel_Success_AppIdBackfillAndSlotCheckPass() throws Exception
    {
        AdLevelServiceImpl service = new AdLevelServiceImpl();

        MockAdLevelMapper mockAdLevelMapper = new MockAdLevelMapper();
        MockAdOrderConfigService mockAdOrderConfigService = new MockAdOrderConfigService(101L);
        MockAdSlotService mockAdSlotService = new MockAdSlotService(101L);

        injectField(service, "adLevelMapper", mockAdLevelMapper);
        injectField(service, "adOrderConfigService", mockAdOrderConfigService);
        injectField(service, "adSlotService", mockAdSlotService);

        AdLevel level = new AdLevel();
        level.setConfigId(1L);
        level.setAdSlotIds("1001,1002");

        int ret = service.insertAdLevel(level);

        assertEquals(1, ret);
        assertEquals(101L, level.getAppId());
        assertEquals(101L, mockAdLevelMapper.getLastInserted().getAppId());
        assertEquals("1001,1002", mockAdLevelMapper.getLastInserted().getAdSlotIds());
    }

    @Test
    public void testInsertAdLevel_Fail_WhenSlotAppIdMismatch() throws Exception
    {
        AdLevelServiceImpl service = new AdLevelServiceImpl();

        injectField(service, "adLevelMapper", new MockAdLevelMapper());
        injectField(service, "adOrderConfigService", new MockAdOrderConfigService(101L));
        injectField(service, "adSlotService", new MockAdSlotService(999L));

        AdLevel level = new AdLevel();
        level.setConfigId(1L);
        level.setAdSlotIds("1001");

        ServiceException ex = assertThrows(ServiceException.class, () -> service.insertAdLevel(level));
        assertTrue(ex.getMessage().contains("广告位ID与快应用ID不匹配"));
    }

    @Test
    public void testInsertAdLevel_Fail_WhenConfigNotFoundOrNoAppId() throws Exception
    {
        AdLevelServiceImpl service = new AdLevelServiceImpl();

        injectField(service, "adLevelMapper", new MockAdLevelMapper());
        injectField(service, "adOrderConfigService", new MockAdOrderConfigService(null));
        injectField(service, "adSlotService", new MockAdSlotService(101L));

        AdLevel level = new AdLevel();
        level.setConfigId(1L);
        level.setAdSlotIds("1001");

        ServiceException ex = assertThrows(ServiceException.class, () -> service.insertAdLevel(level));
        assertTrue(ex.getMessage().contains("配置不存在或未绑定快应用ID"));
    }

    private void injectField(Object target, String fieldName, Object value) throws Exception
    {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }

    private static class MockAdLevelMapper implements AdLevelMapper
    {
        private AdLevel lastInserted;

        public AdLevel getLastInserted()
        {
            return lastInserted;
        }

        @Override
        public int insertAdLevel(AdLevel adLevel)
        {
            this.lastInserted = adLevel;
            return 1;
        }

        @Override
        public int updateAdLevel(AdLevel adLevel)
        {
            return 0;
        }

        @Override
        public AdLevel selectAdLevelById(Long id)
        {
            return null;
        }

        @Override
        public java.util.List<AdLevel> selectAdLevelListByConfigId(Long configId)
        {
            return null;
        }

        @Override
        public java.util.List<AdLevel> selectAdLevelList(AdLevel adLevel)
        {
            return null;
        }

        @Override
        public AdLevel selectAdLevelByConfigIdAndLevel(Long configId, Integer levelOrder, Long excludeId)
        {
            return null;
        }

        @Override
        public int deleteAdLevelById(Long id)
        {
            return 0;
        }

        @Override
        public int deleteAdLevelByIds(Long[] ids)
        {
            return 0;
        }

        @Override
        public int deleteAdLevelByConfigId(Long configId)
        {
            return 0;
        }
    }

    private static class MockAdOrderConfigService implements IAdOrderConfigService
    {
        private final Long appId;

        public MockAdOrderConfigService(Long appId)
        {
            this.appId = appId;
        }

        @Override
        public AdOrderConfig selectAdOrderConfigById(Long id)
        {
            if (appId == null)
            {
                return null;
            }
            AdOrderConfig config = new AdOrderConfig();
            config.setId(id);
            config.setAppId(appId);
            return config;
        }

        @Override
        public java.util.List<AdOrderConfig> selectAdOrderConfigList(AdOrderConfig adOrderConfig)
        {
            return null;
        }

        @Override
        public AdOrderConfig selectMinIdConfig()
        {
            return null;
        }

        @Override
        public java.util.List<AdOrderConfig> selectTop3MinIdConfigs()
        {
            return null;
        }

        @Override
        public int insertAdOrderConfig(AdOrderConfig adOrderConfig)
        {
            return 0;
        }

        @Override
        public int updateAdOrderConfig(AdOrderConfig adOrderConfig)
        {
            return 0;
        }

        @Override
        public int deleteAdOrderConfigByIds(Long[] ids)
        {
            return 0;
        }

        @Override
        public int deleteAdOrderConfigById(Long id)
        {
            return 0;
        }

        @Override
        public java.util.List<com.ruoyi.system.domain.vo.AdSlotOrderVO> getClientAdSlotOrderList()
        {
            return null;
        }
    }

    private static class MockAdSlotService implements IAdSlotService
    {
        private final Long appId;

        public MockAdSlotService(Long appId)
        {
            this.appId = appId;
        }

        @Override
        public AdSlot selectAdSlotById(Long id)
        {
            AdSlot slot = new AdSlot();
            slot.setAdSlotId(id);
            slot.setAppId(appId);
            return slot;
        }

        @Override
        public AdSlot selectAdSlotByIdForManagement(Long id)
        {
            return null;
        }

        @Override
        public AdSlot selectAdSlotByAdnSlotIdForManagement(String adnSlotId)
        {
            return null;
        }

        @Override
        public AdSlot selectAdSlotByAdnSlotId(String adnSlotId)
        {
            return null;
        }

        @Override
        public java.util.List<AdSlot> selectAdSlotListForManagement(AdSlot adSlot)
        {
            return null;
        }

        @Override
        public java.util.List<AdSlot> selectAdSlotList(AdSlot adSlot)
        {
            return null;
        }

        @Override
        public int insertAdSlot(AdSlot adSlot)
        {
            return 0;
        }

        @Override
        public int updateAdSlot(AdSlot adSlot)
        {
            return 0;
        }

        @Override
        public int deleteAdSlotByIds(Long[] ids)
        {
            return 0;
        }

        @Override
        public int deleteAdSlotById(Long id)
        {
            return 0;
        }

        @Override
        public boolean checkAdnSlotIdExists(String adnSlotId, Long excludeId)
        {
            return false;
        }
    }
}

