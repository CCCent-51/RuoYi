package com.ruoyi.common.flood.service.impl;

import com.ruoyi.common.constant.CacheConstants;
import com.ruoyi.common.core.redis.RedisCache;
import com.ruoyi.common.flood.enums.BlockType;
import com.ruoyi.common.flood.model.BlackListEntry;
import com.ruoyi.common.flood.service.BlackListService;
import com.ruoyi.common.utils.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 黑名单服务实现（基于 Redis）
 *
 * @author ruoyi
 */
@Service
public class BlackListServiceImpl implements BlackListService {

    private static final Logger log = LoggerFactory.getLogger(BlackListServiceImpl.class);

    @Autowired
    private RedisCache redisCache;

    private static final String BLACKLIST_PREFIX = CacheConstants.RATE_LIMIT_KEY + "blacklist:";
    private static final String FAIL_COUNT_PREFIX = CacheConstants.RATE_LIMIT_KEY + "fail_count:";

    @Override
    public void addToBlackList(String target, BlockType blockType, String reason, Long duration) {
        if (StringUtils.isEmpty(target) || blockType == null) {
            return;
        }

        LocalDateTime endTime = duration != null ?
                LocalDateTime.now().plusSeconds(duration) : null;
        addToBlackList(target, blockType, reason, endTime);
    }

    @Override
    public void addToBlackList(String target, BlockType blockType, String reason, LocalDateTime endTime) {
        if (StringUtils.isEmpty(target) || blockType == null) {
            return;
        }

        String key = buildBlackListKey(target, blockType);
        BlackListEntry entry = new BlackListEntry(target, blockType, reason, endTime);

        long expireSeconds = Long.MAX_VALUE;
        if (endTime != null) {
            expireSeconds = java.time.Duration.between(LocalDateTime.now(), endTime).getSeconds();
            if (expireSeconds <= 0) {
                return; // 已经过期
            }
        }

        redisCache.setCacheObject(key, entry, (int) Math.min(expireSeconds, Integer.MAX_VALUE), TimeUnit.SECONDS);
        log.info("添加黑名单: target={}, type={}, reason={}, expire={}s", target, blockType, reason, expireSeconds);
    }

    @Override
    public void removeFromBlackList(String target, BlockType blockType) {
        if (StringUtils.isEmpty(target) || blockType == null) {
            return;
        }

        String key = buildBlackListKey(target, blockType);
        redisCache.deleteObject(key);
        log.info("移除黑名单: target={}, type={}", target, blockType);
    }

    @Override
    public boolean isInBlackList(String target, BlockType blockType) {
        if (StringUtils.isEmpty(target) || blockType == null) {
            return false;
        }

        String key = buildBlackListKey(target, blockType);
        BlackListEntry entry = redisCache.getCacheObject(key);

        if (entry == null) {
            return false;
        }

        if (entry.isExpired()) {
            redisCache.deleteObject(key);
            return false;
        }

        return true;
    }

    @Override
    public BlackListEntry getBlackListEntry(String target, BlockType blockType) {
        if (StringUtils.isEmpty(target) || blockType == null) {
            return null;
        }

        String key = buildBlackListKey(target, blockType);
        return redisCache.getCacheObject(key);
    }

    @Override
    public List<BlackListEntry> getAllBlackList(BlockType blockType) {
        String pattern = BLACKLIST_PREFIX + blockType.getCode() + ":*";
        // 注意：生产环境慎用 keys 命令，建议使用 scan
        // 这里简化处理
        return new ArrayList<>();
    }

    @Override
    public void batchAddToBlackList(Set<String> targets, BlockType blockType, String reason, Long duration) {
        if (targets == null || targets.isEmpty()) {
            return;
        }
        for (String target : targets) {
            addToBlackList(target, blockType, reason, duration);
        }
    }

    @Override
    public void batchRemoveFromBlackList(Set<String> targets, BlockType blockType) {
        if (targets == null || targets.isEmpty()) {
            return;
        }
        for (String target : targets) {
            removeFromBlackList(target, blockType);
        }
    }

    @Override
    public void cleanExpiredEntries() {
        // Redis 会自动清理过期 key，此方法用于其他存储方式
        log.info("清理过期黑名单条目");
    }

    @Override
    public long incrementFailCount(String target, BlockType blockType) {
        if (StringUtils.isEmpty(target) || blockType == null) {
            return 0;
        }

        String key = buildFailCountKey(target, blockType);
        Long count = redisCache.redisTemplate.opsForValue().increment(key);

        // 设置 1 小时过期
        redisCache.redisTemplate.expire(key, 1, TimeUnit.HOURS);

        return count != null ? count : 0;
    }

    @Override
    public long getFailCount(String target, BlockType blockType) {
        if (StringUtils.isEmpty(target) || blockType == null) {
            return 0;
        }

        String key = buildFailCountKey(target, blockType);
        Object value = redisCache.getCacheObject(key);
        return value != null ? Long.parseLong(value.toString()) : 0;
    }

    @Override
    public void resetFailCount(String target, BlockType blockType) {
        if (StringUtils.isEmpty(target) || blockType == null) {
            return;
        }

        String key = buildFailCountKey(target, blockType);
        redisCache.deleteObject(key);
    }

    @Override
    public boolean checkAndAutoBan(String target, BlockType blockType, int maxFailCount, long banDuration) {
        long failCount = incrementFailCount(target, blockType);

        if (failCount >= maxFailCount) {
            addToBlackList(target, blockType,
                    "自动封禁：失败次数超过 " + maxFailCount + " 次", banDuration);
            resetFailCount(target, blockType);
            log.warn("自动封禁: target={}, type={}, failCount={}", target, blockType, failCount);
            return true;
        }

        return false;
    }

    private String buildBlackListKey(String target, BlockType blockType) {
        return BLACKLIST_PREFIX + blockType.getCode() + ":" + target;
    }

    private String buildFailCountKey(String target, BlockType blockType) {
        return FAIL_COUNT_PREFIX + blockType.getCode() + ":" + target;
    }
}
