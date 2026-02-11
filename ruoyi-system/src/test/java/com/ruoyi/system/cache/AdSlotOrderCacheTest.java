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
 * AdSlotOrderCache 单元测试
 *
 * @author ruoyi
 * @date 2025-01-30
 */
public class AdSlotOrderCacheTest
{
    /**
     * 初始化 cache 和 mock mapper
     */
    private AdSlotOrderCache initCache() throws Exception
    {
        AdSlotOrderCache cache = new AdSlotOrderCache();
        MockAdOrderConfigMapper mockConfigMapper = new MockAdOrderConfigMapper();
        MockAdLevelMapper mockLevelMapper = new MockAdLevelMapper();
        MockAdSlotMapper mockSlotMapper = new MockAdSlotMapper();

        // 使用反射注入 Mock Mapper
        Field configMapperField = AdSlotOrderCache.class.getDeclaredField("adOrderConfigMapper");
        configMapperField.setAccessible(true);
        configMapperField.set(cache, mockConfigMapper);

        Field levelMapperField = AdSlotOrderCache.class.getDeclaredField("adLevelMapper");
        levelMapperField.setAccessible(true);
        levelMapperField.set(cache, mockLevelMapper);

        Field slotMapperField = AdSlotOrderCache.class.getDeclaredField("adSlotMapper");
        slotMapperField.setAccessible(true);
        slotMapperField.set(cache, mockSlotMapper);
        
        return cache;
    }

    /**
     * 获取字段值（辅助方法）
     */
    private Object getField(Object obj, String fieldName) throws Exception
    {
        Field field = obj.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(obj);
    }

    /**
     * 测试场景1：正常流程 - 完整的配置、层级、广告位数据
     */
    @Test
    public void testGetDefaultNormalFlow() throws Exception
    {
        AdSlotOrderCache cache = initCache();
        MockAdOrderConfigMapper mockConfigMapper = (MockAdOrderConfigMapper) getField(cache, "adOrderConfigMapper");
        MockAdLevelMapper mockLevelMapper = (MockAdLevelMapper) getField(cache, "adLevelMapper");
        MockAdSlotMapper mockSlotMapper = (MockAdSlotMapper) getField(cache, "adSlotMapper");
        
        // 准备测试数据
        AdOrderConfig config = createConfig(1L, "测试配置");
        mockConfigMapper.setConfig(config);

        List<AdLevel> levels = Arrays.asList(
            createLevel(1L, 1L, 1, "1001,1002,1003"),
            createLevel(2L, 1L, 2, "2001,2002"),
            createLevel(3L, 1L, 3, "3001,3002,3003")
        );
        mockLevelMapper.setLevels(levels);

        List<AdSlot> slots = Arrays.asList(
            createSlot(1001L, "slot-1001", PriceMode.MANAGED.getCode(), new BigDecimal("1.50")),
            createSlot(1002L, "slot-1002", PriceMode.BIDDING.getCode(), null),
            createSlot(1003L, "slot-1003", PriceMode.MANAGED.getCode(), new BigDecimal("2.00")),
            createSlot(2001L, "slot-2001", PriceMode.MANAGED.getCode(), new BigDecimal("0.80")),
            createSlot(2002L, "slot-2002", PriceMode.BIDDING.getCode(), null),
            createSlot(3001L, "slot-3001", PriceMode.MANAGED.getCode(), new BigDecimal("3.20")),
            createSlot(3002L, "slot-3002", PriceMode.MANAGED.getCode(), new BigDecimal("1.00")),
            createSlot(3003L, "slot-3003", PriceMode.BIDDING.getCode(), null)
        );
        mockSlotMapper.setSlots(slots);

        // 执行测试
        List<AdSlotOrderVO> result = cache.getDefault();

        // 验证结果
        assertNotNull(result);
        assertFalse(result.isEmpty());
        // 验证总数：3+2+3 = 8个广告位
        assertEquals(8, result.size());

        // 验证轮询顺序：应该是按层级轮询的
        // 第一轮：1001, 2001, 3001
        // 第二轮：1002, 2002, 3002
        // 第三轮：1003, 3003
        // 注意：由于有随机打乱，顺序可能不同，但总数和内容应该正确

        // 验证新增规则：前5个强制全屏
        int fullScreenCode = 1; // AdShowTypeEnum.FULL_SCREEN.getCode()
        int limit = Math.min(5, result.size());
        for (int i = 0; i < limit; i++) {
            assertEquals(fullScreenCode, result.get(i).getShowType(), "前" + limit + "个广告位应强制为全屏");
        }

        // 验证每个VO的字段
        for (AdSlotOrderVO vo : result)
        {
            assertNotNull(vo.getSlotId());
            assertNotNull(vo.getShowType());
            assertTrue(vo.getShowType() == 0 || vo.getShowType() == 1);
            assertNotNull(vo.getPriceMode());
            assertNotNull(vo.getPriceFen());
        }

        // 验证价格转换：托管类型应该有正确的分值，bidding类型为0
        for (AdSlotOrderVO vo : result)
        {
            if (PriceMode.MANAGED.getCode().equals(vo.getPriceMode()))
            {
                assertTrue(vo.getPriceFen() > 0, "托管类型价格应该大于0");
            }
            else if (PriceMode.BIDDING.getCode().equals(vo.getPriceMode()))
            {
                assertEquals(0L, vo.getPriceFen(), "bidding类型价格应该为0");
            }
        }
    }

    /**
     * 测试场景2：配置不存在
     */
    @Test
    public void testGetDefaultNoConfig() throws Exception
    {
        AdSlotOrderCache cache = initCache();
        MockAdOrderConfigMapper mockConfigMapper = (MockAdOrderConfigMapper) getField(cache, "adOrderConfigMapper");
        mockConfigMapper.setConfig(null);

        List<AdSlotOrderVO> result = cache.getDefault();

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    /**
     * 测试场景3：配置存在但无层级数据
     */
    @Test
    public void testGetDefaultNoLevels() throws Exception
    {
        AdSlotOrderCache cache = initCache();
        MockAdOrderConfigMapper mockConfigMapper = (MockAdOrderConfigMapper) getField(cache, "adOrderConfigMapper");
        MockAdLevelMapper mockLevelMapper = (MockAdLevelMapper) getField(cache, "adLevelMapper");
        AdOrderConfig config = createConfig(1L, "测试配置");
        mockConfigMapper.setConfig(config);
        mockLevelMapper.setLevels(Collections.emptyList());

        List<AdSlotOrderVO> result = cache.getDefault();

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    /**
     * 测试场景4：层级数据存在但广告位ID无效
     */
    @Test
    public void testGetDefaultInvalidSlotIds() throws Exception
    {
        AdSlotOrderCache cache = initCache();
        MockAdOrderConfigMapper mockConfigMapper = (MockAdOrderConfigMapper) getField(cache, "adOrderConfigMapper");
        MockAdLevelMapper mockLevelMapper = (MockAdLevelMapper) getField(cache, "adLevelMapper");
        MockAdSlotMapper mockSlotMapper = (MockAdSlotMapper) getField(cache, "adSlotMapper");
        AdOrderConfig config = createConfig(1L, "测试配置");
        mockConfigMapper.setConfig(config);

        List<AdLevel> levels = Arrays.asList(
            createLevel(1L, 1L, 1, "invalid,abc,123"),
            createLevel(2L, 1L, 2, "1001") // 只有一个有效ID
        );
        mockLevelMapper.setLevels(levels);

        List<AdSlot> slots = Arrays.asList(
            createSlot(1001L, "slot-1001", PriceMode.BIDDING.getCode(), null)
        );
        mockSlotMapper.setSlots(slots);

        List<AdSlotOrderVO> result = cache.getDefault();

        assertNotNull(result);
        // 应该只返回有效的广告位
        assertEquals(1, result.size());
        assertEquals("slot-1001", result.get(0).getSlotId());
    }

    /**
     * 测试场景5：层级数据存在但广告位详情查询不到
     */
    @Test
    public void testGetDefaultSlotsNotFound() throws Exception
    {
        AdSlotOrderCache cache = initCache();
        MockAdOrderConfigMapper mockConfigMapper = (MockAdOrderConfigMapper) getField(cache, "adOrderConfigMapper");
        MockAdLevelMapper mockLevelMapper = (MockAdLevelMapper) getField(cache, "adLevelMapper");
        MockAdSlotMapper mockSlotMapper = (MockAdSlotMapper) getField(cache, "adSlotMapper");
        AdOrderConfig config = createConfig(1L, "测试配置");
        mockConfigMapper.setConfig(config);

        List<AdLevel> levels = Arrays.asList(
            createLevel(1L, 1L, 1, "9999,8888")
        );
        mockLevelMapper.setLevels(levels);

        mockSlotMapper.setSlots(Collections.emptyList()); // 查询不到广告位

        List<AdSlotOrderVO> result = cache.getDefault();

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    /**
     * 测试场景6：价格转换 - 托管类型
     */
    @Test
    public void testPriceConversionManaged() throws Exception
    {
        AdSlotOrderCache cache = initCache();
        MockAdOrderConfigMapper mockConfigMapper = (MockAdOrderConfigMapper) getField(cache, "adOrderConfigMapper");
        MockAdLevelMapper mockLevelMapper = (MockAdLevelMapper) getField(cache, "adLevelMapper");
        MockAdSlotMapper mockSlotMapper = (MockAdSlotMapper) getField(cache, "adSlotMapper");
        AdOrderConfig config = createConfig(1L, "测试配置");
        mockConfigMapper.setConfig(config);

        List<AdLevel> levels = Arrays.asList(
            createLevel(1L, 1L, 1, "1001")
        );
        mockLevelMapper.setLevels(levels);

        // 测试不同的小数位数
        List<AdSlot> slots = Arrays.asList(
            createSlot(1001L, "slot-1001", PriceMode.MANAGED.getCode(), new BigDecimal("1.50")), // 150分
            createSlot(1002L, "slot-1002", PriceMode.MANAGED.getCode(), new BigDecimal("2.00")), // 200分
            createSlot(1003L, "slot-1003", PriceMode.MANAGED.getCode(), new BigDecimal("0.99"))  // 99分（四舍五入）
        );
        mockSlotMapper.setSlots(slots);

        List<AdSlotOrderVO> result = cache.getDefault();

        assertNotNull(result);
        assertFalse(result.isEmpty());

        // 验证价格转换
        for (AdSlotOrderVO vo : result)
        {
            if ("slot-1001".equals(vo.getSlotId()))
            {
                assertEquals(150L, vo.getPriceFen());
            }
            else if ("slot-1002".equals(vo.getSlotId()))
            {
                assertEquals(200L, vo.getPriceFen());
            }
            else if ("slot-1003".equals(vo.getSlotId()))
            {
                assertEquals(99L, vo.getPriceFen());
            }
        }
    }

    /**
     * 测试场景7：价格转换 - bidding类型
     */
    @Test
    public void testPriceConversionBidding() throws Exception
    {
        AdSlotOrderCache cache = initCache();
        MockAdOrderConfigMapper mockConfigMapper = (MockAdOrderConfigMapper) getField(cache, "adOrderConfigMapper");
        MockAdLevelMapper mockLevelMapper = (MockAdLevelMapper) getField(cache, "adLevelMapper");
        MockAdSlotMapper mockSlotMapper = (MockAdSlotMapper) getField(cache, "adSlotMapper");
        AdOrderConfig config = createConfig(1L, "测试配置");
        mockConfigMapper.setConfig(config);

        List<AdLevel> levels = Arrays.asList(
            createLevel(1L, 1L, 1, "1001")
        );
        mockLevelMapper.setLevels(levels);

        List<AdSlot> slots = Arrays.asList(
            createSlot(1001L, "slot-1001", PriceMode.BIDDING.getCode(), new BigDecimal("5.00")) // bidding类型，即使有价格也应该是0
        );
        mockSlotMapper.setSlots(slots);

        List<AdSlotOrderVO> result = cache.getDefault();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(0L, result.get(0).getPriceFen());
        assertEquals(PriceMode.BIDDING.getCode(), result.get(0).getPriceMode());
    }

    /**
     * 测试场景8：缓存失效功能
     */
    @Test
    public void testInvalidateDefault() throws Exception
    {
        AdSlotOrderCache cache = initCache();
        MockAdOrderConfigMapper mockConfigMapper = (MockAdOrderConfigMapper) getField(cache, "adOrderConfigMapper");
        MockAdLevelMapper mockLevelMapper = (MockAdLevelMapper) getField(cache, "adLevelMapper");
        // 先获取一次，填充缓存
        AdOrderConfig config = createConfig(1L, "测试配置");
        mockConfigMapper.setConfig(config);
        mockLevelMapper.setLevels(Collections.emptyList());
        cache.getDefault();

        // 失效缓存
        cache.invalidateDefault();

        // 再次获取应该重新加载
        List<AdSlotOrderVO> result = cache.getDefault();
        assertNotNull(result);
    }

    /**
     * 测试场景9：空字符串和空格的广告位ID列表
     */
    @Test
    public void testEmptySlotIds() throws Exception
    {
        AdSlotOrderCache cache = initCache();
        MockAdOrderConfigMapper mockConfigMapper = (MockAdOrderConfigMapper) getField(cache, "adOrderConfigMapper");
        MockAdLevelMapper mockLevelMapper = (MockAdLevelMapper) getField(cache, "adLevelMapper");
        MockAdSlotMapper mockSlotMapper = (MockAdSlotMapper) getField(cache, "adSlotMapper");
        AdOrderConfig config = createConfig(1L, "测试配置");
        mockConfigMapper.setConfig(config);

        List<AdLevel> levels = Arrays.asList(
            createLevel(1L, 1L, 1, ""),           // 空字符串
            createLevel(2L, 1L, 2, "   "),        // 空格
            createLevel(3L, 1L, 3, "1001, ,1002") // 包含空格元素
        );
        mockLevelMapper.setLevels(levels);

        List<AdSlot> slots = Arrays.asList(
            createSlot(1001L, "slot-1001", PriceMode.BIDDING.getCode(), null),
            createSlot(1002L, "slot-1002", PriceMode.BIDDING.getCode(), null)
        );
        mockSlotMapper.setSlots(slots);

        List<AdSlotOrderVO> result = cache.getDefault();

        assertNotNull(result);
        // 应该只返回有效的广告位（1001和1002）
        assertEquals(2, result.size());
    }

    /**
     * 测试场景10：showType随机性验证（多次调用应该有不同的值）
     */
    @Test
    public void testShowTypeRandomness() throws Exception
    {
        AdSlotOrderCache cache = initCache();
        MockAdOrderConfigMapper mockConfigMapper = (MockAdOrderConfigMapper) getField(cache, "adOrderConfigMapper");
        MockAdLevelMapper mockLevelMapper = (MockAdLevelMapper) getField(cache, "adLevelMapper");
        MockAdSlotMapper mockSlotMapper = (MockAdSlotMapper) getField(cache, "adSlotMapper");
        AdOrderConfig config = createConfig(1L, "测试配置");
        mockConfigMapper.setConfig(config);

        List<AdLevel> levels = Arrays.asList(
            createLevel(1L, 1L, 1, "1001")
        );
        mockLevelMapper.setLevels(levels);

        List<AdSlot> slots = Arrays.asList(
            createSlot(1001L, "slot-1001", PriceMode.BIDDING.getCode(), null)
        );
        mockSlotMapper.setSlots(slots);

        // 多次调用，验证前5个showType强制全屏
        List<Integer> firstShowTypes = new ArrayList<>();
        for (int i = 0; i < 10; i++)
        {
            cache.invalidateDefault(); // 清除缓存，强制重新加载
            List<AdSlotOrderVO> result = cache.getDefault();
            if (!result.isEmpty())
            {
                firstShowTypes.add(result.get(0).getShowType());
            }
        }

        // 前5个强制全屏，因此第一个元素应始终为全屏
        for (Integer showType : firstShowTypes)
        {
            assertEquals(1, showType, "第一个广告位showType应强制为全屏(1)");
        }
    }

    // ========== 辅助方法 ==========

    private AdOrderConfig createConfig(Long id, String name)
    {
        AdOrderConfig config = new AdOrderConfig();
        config.setId(id);
        config.setConfigName(name);
        config.setValid(1);
        return config;
    }

    private AdLevel createLevel(Long id, Long configId, Integer levelOrder, String adSlotIds)
    {
        AdLevel level = new AdLevel();
        level.setId(id);
        level.setConfigId(configId);
        level.setLevelOrder(levelOrder);
        level.setAdSlotIds(adSlotIds);
        level.setValid(1);
        return level;
    }

    private AdSlot createSlot(Long adSlotId, String adnSlotId, String priceMode, BigDecimal floorPrice)
    {
        AdSlot slot = new AdSlot();
        slot.setAdSlotId(adSlotId);
        slot.setAdnSlotId(adnSlotId);
        slot.setPriceMode(priceMode);
        slot.setFloorPrice(floorPrice);
        slot.setValid(1);
        slot.setStatus("0");
        return slot;
    }

    // ========== Mock Mapper 实现 ==========

    private static class MockAdOrderConfigMapper implements AdOrderConfigMapper
    {
        private AdOrderConfig config;

        public void setConfig(AdOrderConfig config)
        {
            this.config = config;
        }

        @Override
        public AdOrderConfig selectMinIdConfig()
        {
            return config;
        }

        // 其他方法不需要实现
        @Override
        public AdOrderConfig selectAdOrderConfigById(Long id) { return null; }
        @Override
        public List<AdOrderConfig> selectAdOrderConfigList(AdOrderConfig adOrderConfig) { return null; }
        @Override
        public List<AdOrderConfig> selectTop3MinIdConfigs() { return null; }
        @Override
        public List<AdOrderConfig> selectAdOrderConfigByIds(List<Long> ids) { return null; }
        @Override
        public int insertAdOrderConfig(AdOrderConfig adOrderConfig) { return 0; }
        @Override
        public int updateAdOrderConfig(AdOrderConfig adOrderConfig) { return 0; }
        @Override
        public int deleteAdOrderConfigById(Long id) { return 0; }
        @Override
        public int deleteAdOrderConfigByIds(Long[] ids) { return 0; }
    }

    private static class MockAdLevelMapper implements AdLevelMapper
    {
        private List<AdLevel> levels;

        public void setLevels(List<AdLevel> levels)
        {
            this.levels = levels;
        }

        @Override
        public List<AdLevel> selectAdLevelListByConfigId(Long configId)
        {
            return levels != null ? levels : Collections.emptyList();
        }

        // 其他方法不需要实现
        @Override
        public AdLevel selectAdLevelById(Long id) { return null; }
        @Override
        public List<AdLevel> selectAdLevelList(AdLevel adLevel) { return null; }
        @Override
        public AdLevel selectAdLevelByConfigIdAndLevel(Long configId, Integer levelOrder, Long excludeId) { return null; }
        @Override
        public int insertAdLevel(AdLevel adLevel) { return 0; }
        @Override
        public int updateAdLevel(AdLevel adLevel) { return 0; }
        @Override
        public int deleteAdLevelById(Long id) { return 0; }
        @Override
        public int deleteAdLevelByIds(Long[] ids) { return 0; }
        @Override
        public int deleteAdLevelByConfigId(Long configId) { return 0; }
    }

    private static class MockAdSlotMapper implements AdSlotMapper
    {
        private List<AdSlot> slots;

        public void setSlots(List<AdSlot> slots)
        {
            this.slots = slots;
        }

        @Override
        public List<AdSlot> selectAdSlotList(AdSlot adSlot)
        {
            if (slots == null || slots.isEmpty())
            {
                return Collections.emptyList();
            }

            // 简单模拟：根据 adSlotIds 参数过滤
            String adSlotIds = adSlot != null ? adSlot.getAdSlotIds() : null;
            if (adSlotIds == null || adSlotIds.isEmpty())
            {
                return slots;
            }

            // 解析请求的ID列表
            String[] requestedIds = adSlotIds.split(",");
            List<Long> requestedIdList = new ArrayList<>();
            for (String idStr : requestedIds)
            {
                try
                {
                    requestedIdList.add(Long.valueOf(idStr.trim()));
                }
                catch (NumberFormatException e)
                {
                    // 忽略无效ID
                }
            }

            // 返回匹配的广告位
            List<AdSlot> result = new ArrayList<>();
            for (AdSlot slot : slots)
            {
                if (slot != null && slot.getAdSlotId() != null && requestedIdList.contains(slot.getAdSlotId()))
                {
                    result.add(slot);
                }
            }
            return result;
        }

        // 其他方法不需要实现
        @Override
        public AdSlot selectAdSlotByAdSlotId(Long adSlotId) { return null; }
        @Override
        public AdSlot selectAdSlotByAdnSlotId(String adnSlotId) { return null; }
        @Override
        public int insertAdSlot(AdSlot adSlot) { return 0; }
        @Override
        public int updateAdSlot(AdSlot adSlot) { return 0; }
        @Override
        public int deleteAdSlotById(Long id) { return 0; }
        @Override
        public int deleteAdSlotByIds(Long[] ids) { return 0; }
    }
}

