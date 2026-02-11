package com.ruoyi.system.cache;

import com.ruoyi.common.enums.PriceMode;
import com.ruoyi.system.domain.AdLevel;
import com.ruoyi.system.domain.AdOrderConfig;
import com.ruoyi.system.domain.AdSlot;
import com.ruoyi.system.domain.vo.AdSlotOrderVO;
import com.ruoyi.system.mapper.AdLevelMapper;
import com.ruoyi.system.mapper.AdOrderConfigMapper;
import com.ruoyi.system.mapper.AdSlotMapper;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * AdSlotOrderCache 单元测试（任务三改造后版本）
 * 验证：基于 configId 的缓存加载与 VO 构建逻辑
 */
public class AdSlotOrderCacheTest
{
    private AdSlotOrderCache initCache() throws Exception
    {
        AdSlotOrderCache cache = new AdSlotOrderCache();
        MockAdOrderConfigMapper mockConfigMapper = new MockAdOrderConfigMapper();
        MockAdLevelMapper mockLevelMapper = new MockAdLevelMapper();
        MockAdSlotMapper mockSlotMapper = new MockAdSlotMapper();

        setField(cache, "adOrderConfigMapper", mockConfigMapper);
        setField(cache, "adLevelMapper", mockLevelMapper);
        setField(cache, "adSlotMapper", mockSlotMapper);
        
        return cache;
    }

    private void setField(Object obj, String fieldName, Object value) throws Exception {
        Field field = AdSlotOrderCache.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(obj, value);
    }

    private Object getField(Object obj, String fieldName) throws Exception {
        Field field = AdSlotOrderCache.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(obj);
    }

    @Test
    public void testGetByConfigIdNormalFlow() throws Exception
    {
        AdSlotOrderCache cache = initCache();
        MockAdOrderConfigMapper mockConfigMapper = (MockAdOrderConfigMapper) getField(cache, "adOrderConfigMapper");
        MockAdLevelMapper mockLevelMapper = (MockAdLevelMapper) getField(cache, "adLevelMapper");
        MockAdSlotMapper mockSlotMapper = (MockAdSlotMapper) getField(cache, "adSlotMapper");
        
        Long configId = 100L;
        AdOrderConfig config = new AdOrderConfig();
        config.setId(configId);
        mockConfigMapper.setConfig(config);

        mockLevelMapper.setLevels(Arrays.asList(
            createLevel(1L, configId, 1, "1001,1002")
        ));

        mockSlotMapper.setSlots(Arrays.asList(
            createSlot(1001L, "slot-1", PriceMode.MANAGED.getCode(), new BigDecimal("1.00")),
            createSlot(1002L, "slot-2", PriceMode.BIDDING.getCode(), null)
        ));

        // 执行
        List<AdSlotOrderVO> result = cache.getByConfigIdFromLCache(configId);

        // 验证
        assertNotNull(result);
        assertEquals(2, result.size());
        
        // 验证前5个全屏规则（此处只有2个，应全部为1）
        assertEquals(1, result.get(0).getShowType());
        assertEquals(1, result.get(1).getShowType());

        // 验证价格转换
        AdSlotOrderVO managedVo = result.stream().filter(v -> "slot-1".equals(v.getSlotId())).findFirst().orElse(null);
        assertEquals(100L, managedVo.getPriceFen());
    }

    @Test
    public void testConfigNotFoundReturnsEmpty() throws Exception
    {
        AdSlotOrderCache cache = initCache();
        MockAdOrderConfigMapper mockConfigMapper = (MockAdOrderConfigMapper) getField(cache, "adOrderConfigMapper");
        mockConfigMapper.setConfig(null); // 模拟数据库查不到

        List<AdSlotOrderVO> result = cache.getByConfigIdFromLCache(999L);
        assertTrue(result.isEmpty());
    }

    private AdLevel createLevel(Long id, Long configId, Integer order, String slotIds) {
        AdLevel level = new AdLevel();
        level.setId(id);
        level.setConfigId(configId);
        level.setLevelOrder(order);
        level.setAdSlotIds(slotIds);
        level.setValid(1);
        return level;
    }

    private AdSlot createSlot(Long id, String adnId, String mode, BigDecimal price) {
        AdSlot slot = new AdSlot();
        slot.setAdSlotId(id);
        slot.setAdnSlotId(adnId);
        slot.setPriceMode(mode);
        slot.setFloorPrice(price);
        slot.setValid(1);
        return slot;
    }

    private static class MockAdOrderConfigMapper implements AdOrderConfigMapper {
        private AdOrderConfig config;
        public void setConfig(AdOrderConfig config) { this.config = config; }
        @Override public AdOrderConfig selectAdOrderConfigById(Long id) { return config; }
        @Override public List<AdOrderConfig> selectAdOrderConfigList(AdOrderConfig c) { return null; }
        @Override public AdOrderConfig selectMinIdConfig() { return null; }
        @Override public List<AdOrderConfig> selectTop3MinIdConfigs() { return null; }
        @Override public List<AdOrderConfig> selectAdOrderConfigByIds(List<Long> ids) { return null; }
        @Override public int insertAdOrderConfig(AdOrderConfig c) { return 0; }
        @Override public int updateAdOrderConfig(AdOrderConfig c) { return 0; }
        @Override public int deleteAdOrderConfigByIds(Long[] ids) { return 0; }
        @Override public int deleteAdOrderConfigById(Long id) { return 0; }
    }

    private static class MockAdLevelMapper implements AdLevelMapper {
        private List<AdLevel> levels;
        public void setLevels(List<AdLevel> levels) { this.levels = levels; }
        @Override public List<AdLevel> selectAdLevelListByConfigId(Long configId) { return levels; }
        @Override public AdLevel selectAdLevelById(Long id) { return null; }
        @Override public List<AdLevel> selectAdLevelList(AdLevel l) { return null; }
        @Override public int insertAdLevel(AdLevel l) { return 0; }
        @Override public int updateAdLevel(AdLevel l) { return 0; }
        @Override public int deleteAdLevelById(Long id) { return 0; }
        @Override public int deleteAdLevelByIds(Long[] ids) { return 0; }
        @Override public int deleteAdLevelByConfigId(Long configId) { return 0; }
        @Override public AdLevel selectAdLevelByConfigIdAndLevel(Long configId, Integer levelOrder, Long excludeId) { return null; }
    }

    private static class MockAdSlotMapper implements AdSlotMapper {
        private List<AdSlot> slots;
        public void setSlots(List<AdSlot> slots) { this.slots = slots; }
        @Override public List<AdSlot> selectAdSlotList(AdSlot s) { return slots; }
        @Override public AdSlot selectAdSlotByAdSlotId(Long id) { return null; }
        @Override public AdSlot selectAdSlotByAdnSlotId(String id) { return null; }
        @Override public int insertAdSlot(AdSlot s) { return 0; }
        @Override public int updateAdSlot(AdSlot s) { return 0; }
        @Override public int deleteAdSlotById(Long id) { return 0; }
        @Override public int deleteAdSlotByIds(Long[] ids) { return 0; }
    }
}
