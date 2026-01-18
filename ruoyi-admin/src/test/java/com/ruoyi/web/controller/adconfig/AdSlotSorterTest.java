package com.ruoyi.web.controller.adconfig;

import com.ruoyi.system.domain.AdLevel;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 广告位排序算法测试类
 *
 * @author ruoyi
 */
public class AdSlotSorterTest {

    /**
     * 广告位排序算法（从Controller中提取的独立版本）
     */
    public List<Long> sortAdSlots(List<AdLevel> levels) {
        List<Long> result = new ArrayList<>();

        if (levels == null || levels.isEmpty()) {
            return result;
        }

        // 解析每个层级的广告位ID列表
        List<String[]> levelSlots = new ArrayList<>();
        for (AdLevel level : levels) {
            if (level.getAdSlotIds() != null && !level.getAdSlotIds().trim().isEmpty()) {
                String[] slots = level.getAdSlotIds().split(",");
                levelSlots.add(slots);
            }
        }

        // 找出最大列数
        int maxColumns = levelSlots.stream()
            .mapToInt(slots -> slots.length)
            .max()
            .orElse(0);

        // 按列优先遍历，收集结果
        for (int col = 0; col < maxColumns; col++) {
            for (String[] levelSlot : levelSlots) {
                if (col < levelSlot.length) {
                    String slotIdStr = levelSlot[col].trim();
                    if (!slotIdStr.isEmpty()) {
                        try {
                            Long slotId = Long.parseLong(slotIdStr);
                            result.add(slotId);
                        } catch (NumberFormatException e) {
                            // 跳过无效的ID
                        }
                    }
                }
            }
        }

        return result;
    }

    /**
     * 测试场景1: 正常情况 - 完整的层级交叉排序
     */
    @Test
    void testSortAdSlotsNormal() {
        AdSlotSorterTest sorter = new AdSlotSorterTest();

        // 创建测试数据
        List<AdLevel> levels = createMockLevelsWithSlots();

        // 调用排序方法
        List<Long> result = sorter.sortAdSlots(levels);

        // 验证排序结果: [1001, 2001, 3001, 1002, 2002, 3002, 1003, 3003, 3004]
        List<Long> expectedSlots = Arrays.asList(1001L, 2001L, 3001L, 1002L, 2002L, 3002L, 1003L, 3003L, 3004L);
        assertEquals(expectedSlots, result);
    }

    /**
     * 测试场景2: 空数据
     */
    @Test
    void testSortAdSlotsEmpty() {
        AdSlotSorterTest sorter = new AdSlotSorterTest();

        // 准备空数据
        List<AdLevel> levels = Collections.emptyList();

        // 调用排序方法
        List<Long> result = sorter.sortAdSlots(levels);

        // 验证结果为空
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    /**
     * 测试场景3: 包含无效ID的层级数据
     */
    @Test
    void testSortAdSlotsWithInvalidIds() {
        AdSlotSorterTest sorter = new AdSlotSorterTest();

        // 创建包含无效ID的层级数据
        List<AdLevel> levelsWithInvalidIds = new ArrayList<>();
        AdLevel level1 = new AdLevel();
        level1.setId(1L);
        level1.setConfigId(1L);
        level1.setLevelOrder(1);
        level1.setAdSlotIds("1001,invalid,1003"); // 包含无效的ID
        levelsWithInvalidIds.add(level1);

        // 调用排序方法
        List<Long> result = sorter.sortAdSlots(levelsWithInvalidIds);

        // 验证只包含有效的ID，跳过无效的ID
        List<Long> expectedSlots = Arrays.asList(1001L, 1003L);
        assertEquals(expectedSlots, result);
    }

    /**
     * 测试场景4: 单层级多ID
     */
    @Test
    void testSortAdSlotsSingleLevel() {
        AdSlotSorterTest sorter = new AdSlotSorterTest();

        // 创建单层级数据
        List<AdLevel> singleLevel = new ArrayList<>();
        AdLevel level1 = new AdLevel();
        level1.setId(1L);
        level1.setConfigId(1L);
        level1.setLevelOrder(1);
        level1.setAdSlotIds("1001,1002,1003,1004,1005");
        singleLevel.add(level1);

        // 调用排序方法
        List<Long> result = sorter.sortAdSlots(singleLevel);

        // 验证结果与输入相同
        List<Long> expectedSlots = Arrays.asList(1001L, 1002L, 1003L, 1004L, 1005L);
        assertEquals(expectedSlots, result);
    }

    /**
     * 测试场景5: 多层级，不同数量的广告位
     */
    @Test
    void testSortAdSlotsUnevenLevels() {
        AdSlotSorterTest sorter = new AdSlotSorterTest();

        // 创建层级数量不均匀的数据
        List<AdLevel> levels = new ArrayList<>();

        // 层级1: 2个广告位
        AdLevel level1 = new AdLevel();
        level1.setId(1L);
        level1.setConfigId(1L);
        level1.setLevelOrder(1);
        level1.setAdSlotIds("1001,1002");
        levels.add(level1);

        // 层级2: 4个广告位
        AdLevel level2 = new AdLevel();
        level2.setId(2L);
        level2.setConfigId(1L);
        level2.setLevelOrder(2);
        level2.setAdSlotIds("2001,2002,2003,2004");
        levels.add(level2);

        // 层级3: 1个广告位
        AdLevel level3 = new AdLevel();
        level3.setId(3L);
        level3.setConfigId(1L);
        level3.setLevelOrder(3);
        level3.setAdSlotIds("3001");
        levels.add(level3);

        // 调用排序方法
        List<Long> result = sorter.sortAdSlots(levels);

        // 验证排序结果: [1001, 2001, 3001, 1002, 2002, -, 2003, -, -, 2004]
        List<Long> expectedSlots = Arrays.asList(1001L, 2001L, 3001L, 1002L, 2002L, 2003L, 2004L);
        assertEquals(expectedSlots, result);
    }

    /**
     * 测试场景6: 层级顺序不连续
     */
    @Test
    void testSortAdSlotsNonSequentialLevels() {
        AdSlotSorterTest sorter = new AdSlotSorterTest();

        // 创建层级顺序不连续的数据
        List<AdLevel> levels = new ArrayList<>();

        // 层级1
        AdLevel level1 = new AdLevel();
        level1.setId(1L);
        level1.setConfigId(1L);
        level1.setLevelOrder(1);
        level1.setAdSlotIds("1001");
        levels.add(level1);

        // 层级3 (跳过层级2)
        AdLevel level3 = new AdLevel();
        level3.setId(3L);
        level3.setConfigId(1L);
        level3.setLevelOrder(3);
        level3.setAdSlotIds("3001");
        levels.add(level3);

        // 调用排序方法
        List<Long> result = sorter.sortAdSlots(levels);

        // 验证排序结果
        List<Long> expectedSlots = Arrays.asList(1001L, 3001L);
        assertEquals(expectedSlots, result);
    }

    /**
     * 创建包含广告位的层级测试数据
     */
    private List<AdLevel> createMockLevelsWithSlots() {
        List<AdLevel> levels = new ArrayList<>();

        // 层级1 (levelOrder=1): 1001,1002,1003
        AdLevel level1 = new AdLevel();
        level1.setId(1L);
        level1.setConfigId(1L);
        level1.setLevelOrder(1);
        level1.setAdSlotIds("1001,1002,1003");
        levels.add(level1);

        // 层级2 (levelOrder=2): 2001,2002
        AdLevel level2 = new AdLevel();
        level2.setId(2L);
        level2.setConfigId(1L);
        level2.setLevelOrder(2);
        level2.setAdSlotIds("2001,2002");
        levels.add(level2);

        // 层级3 (levelOrder=3): 3001,3002,3003,3004
        AdLevel level3 = new AdLevel();
        level3.setId(3L);
        level3.setConfigId(1L);
        level3.setLevelOrder(3);
        level3.setAdSlotIds("3001,3002,3003,3004");
        levels.add(level3);

        return levels;
    }
}
