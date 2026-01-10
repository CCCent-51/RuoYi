package com.ruoyi.web.controller.system;

import com.ruoyi.common.constant.OpenWebStatus;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.system.service.ISysConfigService;
import com.ruoyi.web.controller.system.SysConfigOpenController;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

/**
 * 参数配置开放接口测试类
 *
 * @author ruoyi
 */
@ExtendWith(MockitoExtension.class)
public class SysConfigOpenControllerTest {

    @Mock
    private ISysConfigService configService;

    @InjectMocks
    private SysConfigOpenController controller;

    /**
     * 测试场景1: 正常批量查询
     */
    @Test
    void testBatchQueryNormal() {
        // 准备测试数据
        List<String> configKeys = Arrays.asList("sys.test.key1", "sys.test.key2", "sys.test.key3");
        Map<String, String> expectedResult = new HashMap<>();
        expectedResult.put("sys.test.key1", "value1");
        expectedResult.put("sys.test.key2", "value2");
        expectedResult.put("sys.test.key3", "value3");

        // 模拟服务返回
        when(configService.selectConfigByKeys(configKeys)).thenReturn(expectedResult);

        // 调用被测试方法
        R<Map<String, String>> result = controller.batchQuery(configKeys);

        // 验证结果
        assertNotNull(result);
        assertEquals(OpenWebStatus.SUCCESS.getCode(), result.getCode());
        assertNotNull(result.getData());
        assertEquals(expectedResult, result.getData());

        // 验证服务调用
        verify(configService, times(1)).selectConfigByKeys(configKeys);
    }

    /**
     * 测试场景2: 空参数列表
     */
    @Test
    void testBatchQueryEmptyList() {
        // 准备空列表
        List<String> configKeys = Collections.emptyList();
        Map<String, String> expectedResult = new HashMap<>();

        // 模拟服务返回
        when(configService.selectConfigByKeys(configKeys)).thenReturn(expectedResult);

        // 调用被测试方法
        R<Map<String, String>> result = controller.batchQuery(configKeys);

        // 验证结果
        assertNotNull(result);
        assertEquals(OpenWebStatus.SUCCESS.getCode(), result.getCode());
        assertNotNull(result.getData());
        assertTrue(result.getData().isEmpty());

        // 验证服务调用
        verify(configService, times(1)).selectConfigByKeys(configKeys);
    }
}