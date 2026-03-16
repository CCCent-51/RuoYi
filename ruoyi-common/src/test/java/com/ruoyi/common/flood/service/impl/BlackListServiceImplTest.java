package com.ruoyi.common.flood.service.impl;

import com.ruoyi.common.flood.enums.BlockType;
import com.ruoyi.common.flood.model.BlackListEntry;
import com.ruoyi.common.flood.service.BlackListService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.data.redis.core.ZSetOperations;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 黑名单服务测试
 */
@ExtendWith(MockitoExtension.class)
class BlackListServiceImplTest {

    @Mock
    private RedisTemplate<String, Object> redisTemplate;

    @Mock
    private ValueOperations<String, Object> valueOperations;

    @Mock
    private ZSetOperations<String, Object> zSetOperations;

    @InjectMocks
    private BlackListServiceImpl blackListService;

    @BeforeEach
    void setUp() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(redisTemplate.opsForZSet()).thenReturn(zSetOperations);
    }

    @Test
    void testAddToBlackList() {
        String target = "192.168.1.100";
        BlockType type = BlockType.IP;
        String reason = "恶意攻击";
        Long duration = 3600L;

        when(valueOperations.set(anyString(), any(), anyLong(), any())).thenReturn(true);

        boolean result = blackListService.addToBlackList(target, type, reason, duration);

        assertTrue(result);
        verify(valueOperations).set(contains(target), any(BlackListEntry.class), eq(3600L), eq(TimeUnit.SECONDS));
    }

    @Test
    void testIsInBlackList() {
        String target = "192.168.1.100";
        BlockType type = BlockType.IP;

        when(valueOperations.get(anyString())).thenReturn(new BlackListEntry());

        boolean result = blackListService.isInBlackList(target, type);

        assertTrue(result);
        verify(valueOperations).get(contains(target));
    }

    @Test
    void testIsInBlackList_NotFound() {
        String target = "192.168.1.100";
        BlockType type = BlockType.IP;

        when(valueOperations.get(anyString())).thenReturn(null);

        boolean result = blackListService.isInBlackList(target, type);

        assertFalse(result);
    }

    @Test
    void testRemoveFromBlackList() {
        String target = "192.168.1.100";
        BlockType type = BlockType.IP;

        when(redisTemplate.delete(anyString())).thenReturn(true);

        boolean result = blackListService.removeFromBlackList(target, type);

        assertTrue(result);
        verify(redisTemplate).delete(contains(target));
    }

    @Test
    void testRecordFailCount() {
        String target = "192.168.1.100";
        BlockType type = BlockType.IP;

        when(valueOperations.increment(anyString())).thenReturn(1L);

        long count = blackListService.recordFailCount(target, type);

        assertEquals(1L, count);
        verify(valueOperations).increment(contains("fail_count"));
    }

    @Test
    void testGetFailCount() {
        String target = "192.168.1.100";
        BlockType type = BlockType.IP;

        when(valueOperations.get(anyString())).thenReturn(5L);

        long count = blackListService.getFailCount(target, type);

        assertEquals(5L, count);
    }

    @Test
    void testResetFailCount() {
        String target = "192.168.1.100";
        BlockType type = BlockType.IP;

        when(redisTemplate.delete(anyString())).thenReturn(true);

        blackListService.resetFailCount(target, type);

        verify(redisTemplate).delete(contains("fail_count"));
    }
}
