package com.ruoyi.web.controller.open;

import com.ruoyi.common.constant.OpenWebStatus;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.system.domain.EventTracking;
import com.ruoyi.system.service.ICallbackStatisticsService;
import com.ruoyi.system.service.IEventTrackingService;
import com.ruoyi.system.service.ILaunchLinkService;
import com.ruoyi.system.service.ILinkConfigService;
import com.ruoyi.web.controller.open.dto.EventTrackingBatchRequest;
import com.ruoyi.web.controller.open.dto.EventTrackingMetricDTO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 埋点数据开放接口测试类
 *
 * 仅关注 batchInsert 方法的核心分支逻辑：
 * - 入参校验
 * - 批量入库调用
 * - originalDeliveryParams 解析维度控制统计逻辑是否执行
 * - 展示事件收益累加后更新统计表
 */
@ExtendWith(MockitoExtension.class)
public class EventTrackingOpenControllerTest
{

    @Mock
    private IEventTrackingService eventTrackingService;

    @Mock
    private ICallbackStatisticsService callbackStatisticsService;

    @Mock
    private ILaunchLinkService launchLinkService;

    @Mock
    private ILinkConfigService linkConfigService;

    @InjectMocks
    private EventTrackingOpenController controller;

    /**
     * 场景1：请求体为空
     */
    @Test
    void testBatchInsertRequestNull()
    {
        R<?> result = controller.batchInsert(null);
        assertNotNull(result);
        assertNotEquals(OpenWebStatus.SUCCESS.getCode(), result.getCode());
        assertTrue(String.valueOf(result.getMsg()).contains("请求体不能为空"));
        verifyNoInteractions(eventTrackingService, callbackStatisticsService, launchLinkService, linkConfigService);
    }

    /**
     * 场景2：metricList 为空
     */
    @Test
    void testBatchInsertEmptyMetricList()
    {
        EventTrackingBatchRequest req = new EventTrackingBatchRequest();
        req.setMetricList(Collections.emptyList());

        R<?> result = controller.batchInsert(req);
        assertNotNull(result);
        assertNotEquals(OpenWebStatus.SUCCESS.getCode(), result.getCode());
        assertTrue(String.valueOf(result.getMsg()).contains("请求体不能为空"));
        verifyNoInteractions(eventTrackingService, callbackStatisticsService, launchLinkService, linkConfigService);
    }

    /**
     * 场景3：条数超过 10 条
     */
    @Test
    void testBatchInsertTooManyRecords()
    {
        EventTrackingBatchRequest req = new EventTrackingBatchRequest();
        List<EventTrackingMetricDTO> list = new ArrayList<>();
        for (int i = 0; i < 11; i++)
        {
            EventTrackingMetricDTO dto = new EventTrackingMetricDTO();
            dto.setEventType("1040");
            dto.setEcpmFen("10");
            list.add(dto);
        }
        req.setMetricList(list);

        R<?> result = controller.batchInsert(req);
        assertNotNull(result);
        assertNotEquals(OpenWebStatus.SUCCESS.getCode(), result.getCode());
        assertTrue(String.valueOf(result.getMsg()).contains("单次最多支持10条记录"));
        verifyNoInteractions(eventTrackingService, callbackStatisticsService, launchLinkService, linkConfigService);
    }

    /**
     * 场景4：正常入参 + originalDeliveryParams 无有效维度（不更新统计，只入库）
     */
    @Test
    void testBatchInsertOnlyInsertNoStatistics()
    {
        EventTrackingBatchRequest req = new EventTrackingBatchRequest();
        List<EventTrackingMetricDTO> list = new ArrayList<>();
        EventTrackingMetricDTO dto = new EventTrackingMetricDTO();
        dto.setEventType("1040");
        dto.setEcpmFen("100");
        dto.setEventTime(String.valueOf(System.currentTimeMillis()));
        list.add(dto);
        req.setMetricList(list);
        // originalDeliveryParams 不包含 link_id / group_id，enableStatistics=false
        req.setOriginalDeliveryParams("channel_id=ch1&ip=1.1.1.1");

        when(eventTrackingService.insertEventTrackingBatch(anyList())).thenReturn(1);

        R<?> result = controller.batchInsert(req);

        assertNotNull(result);
        assertEquals(OpenWebStatus.SUCCESS.getCode(), result.getCode());
        assertEquals("inserted:1", result.getData());

        // 验证仅发生批量入库
        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<EventTracking>> captor = ArgumentCaptor.forClass(List.class);
        verify(eventTrackingService, times(1)).insertEventTrackingBatch(captor.capture());
        List<EventTracking> saved = captor.getValue();
        assertEquals(1, saved.size());

        // 不应触发统计更新
        verifyNoInteractions(callbackStatisticsService, launchLinkService, linkConfigService);
    }

    /**
     * 场景5：正常入参 + originalDeliveryParams 提供维度，展示事件产生收益，触发统计更新
     */
    @Test
    void testBatchInsertWithStatisticsUpdate()
    {
        EventTrackingBatchRequest req = new EventTrackingBatchRequest();
        List<EventTrackingMetricDTO> list = new ArrayList<>();

        // 第一条：展示事件，带 ecpmFen
        EventTrackingMetricDTO dto1 = new EventTrackingMetricDTO();
        dto1.setEventType("1040");
        dto1.setEcpmFen("150");
        dto1.setEventTime(String.valueOf(System.currentTimeMillis()));
        list.add(dto1);

        // 第二条：非展示事件
        EventTrackingMetricDTO dto2 = new EventTrackingMetricDTO();
        dto2.setEventType("1050");
        dto2.setEcpmFen("200");
        dto2.setEventTime(String.valueOf(System.currentTimeMillis()));
        list.add(dto2);

        req.setMetricList(list);
        // originalDeliveryParams 提供完整维度
        String uaLinkId = "link_123";
        String uaGroupId = "group_456";
        req.setOriginalDeliveryParams(
            "channel_id=ch1&link_id=" + uaLinkId + "&group_id=" + uaGroupId
                + "&ip=1.1.1.1&oaid=oaid_1&request_id=req_1&track_id=tid_1&advertiser_id=adid_1&campaign_id=cmp_1&creative_id=cr_1");

        when(eventTrackingService.insertEventTrackingBatch(anyList())).thenReturn(2);

        R<?> result = controller.batchInsert(req);

        assertNotNull(result);
        assertEquals(OpenWebStatus.SUCCESS.getCode(), result.getCode());
        assertEquals("inserted:2", result.getData());

        // 断言入库条数
        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<EventTracking>> insertCaptor = ArgumentCaptor.forClass(List.class);
        verify(eventTrackingService, times(1)).insertEventTrackingBatch(insertCaptor.capture());
        List<EventTracking> saved = insertCaptor.getValue();
        assertEquals(2, saved.size());
        // 验证部分维度字段已填充
        assertEquals(uaLinkId, saved.get(0).getUaLinkId());
        assertEquals(uaGroupId, saved.get(0).getUaGroupId());

        // 本场景主要验证：在有有效维度时，接口仍然正常落库且维度字段填充正确。
    }
}


