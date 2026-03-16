package com.ruoyi.common.flood.service;

import com.ruoyi.common.flood.enums.BlockType;
import com.ruoyi.common.flood.model.BlackListEntry;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

/**
 * 黑名单服务接口
 *
 * @author ruoyi
 */
public interface BlackListService {

    /**
     * 添加黑名单
     *
     * @param target    封禁目标
     * @param blockType 封禁类型
     * @param reason    封禁原因
     * @param duration  封禁时长（秒），null 表示永久
     */
    void addToBlackList(String target, BlockType blockType, String reason, Long duration);

    /**
     * 添加黑名单（指定结束时间）
     *
     * @param target    封禁目标
     * @param blockType 封禁类型
     * @param reason    封禁原因
     * @param endTime   结束时间
     */
    void addToBlackList(String target, BlockType blockType, String reason, LocalDateTime endTime);

    /**
     * 从黑名单移除
     *
     * @param target    封禁目标
     * @param blockType 封禁类型
     */
    void removeFromBlackList(String target, BlockType blockType);

    /**
     * 检查是否在黑名单中
     *
     * @param target    检查目标
     * @param blockType 封禁类型
     * @return true 表示在黑名单中
     */
    boolean isInBlackList(String target, BlockType blockType);

    /**
     * 获取黑名单条目
     *
     * @param target    封禁目标
     * @param blockType 封禁类型
     * @return 黑名单条目
     */
    BlackListEntry getBlackListEntry(String target, BlockType blockType);

    /**
     * 获取所有黑名单
     *
     * @param blockType 封禁类型
     * @return 黑名单列表
     */
    List<BlackListEntry> getAllBlackList(BlockType blockType);

    /**
     * 批量添加黑名单
     *
     * @param targets   封禁目标集合
     * @param blockType 封禁类型
     * @param reason    封禁原因
     * @param duration  封禁时长（秒）
     */
    void batchAddToBlackList(Set<String> targets, BlockType blockType, String reason, Long duration);

    /**
     * 批量移除黑名单
     *
     * @param targets   封禁目标集合
     * @param blockType 封禁类型
     */
    void batchRemoveFromBlackList(Set<String> targets, BlockType blockType);

    /**
     * 清理过期的黑名单
     */
    void cleanExpiredEntries();

    /**
     * 记录访问失败次数
     *
     * @param target    目标
     * @param blockType 类型
     * @return 当前失败次数
     */
    long incrementFailCount(String target, BlockType blockType);

    /**
     * 获取失败次数
     *
     * @param target    目标
     * @param blockType 类型
     * @return 失败次数
     */
    long getFailCount(String target, BlockType blockType);

    /**
     * 重置失败次数
     *
     * @param target    目标
     * @param blockType 类型
     */
    void resetFailCount(String target, BlockType blockType);

    /**
     * 自动封禁检查（根据失败次数）
     *
     * @param target       目标
     * @param blockType    类型
     * @param maxFailCount 最大失败次数
     * @param banDuration  封禁时长（秒）
     * @return true 表示触发封禁
     */
    boolean checkAndAutoBan(String target, BlockType blockType, int maxFailCount, long banDuration);
}
