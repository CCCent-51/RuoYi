package com.ruoyi.web.controller.open;

import com.alibaba.fastjson2.JSON;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.system.service.*;
import com.ruoyi.web.controller.open.dto.EventTrackingBatchRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * 单元测试：将截获的 JSON 反序列化为 EventTrackingBatchRequest 并调用 batchInsert。
 */
class EventTrackingOpenControllerTest {

    @Mock
    private IEventTrackingService eventTrackingService;
    @Mock
    private ICallbackStatisticsService callbackStatisticsService;
    @Mock
    private ILaunchLinkService launchLinkService;
    @Mock
    private ILinkConfigService linkConfigService;
    @Mock
    private IQuickAppUserService quickAppUserService;

    @InjectMocks
    private EventTrackingOpenController controller;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        // 默认 mock 行为
        when(eventTrackingService.insertEventTrackingBatch(any())).thenReturn(10);
        when(callbackStatisticsService.updateTotalEcpmFenByDimension(any(), any(), any(), any())).thenReturn(0);
        when(callbackStatisticsService.insertCallbackStatistics(any())).thenReturn(1);
    }

    @Test
    void testBatchInsertWithSampleJson() {
        String json = "{\"metricList\":[{\"adBrand\":\"交易猫\",\"adButton\":\"\",\"adConfigID\":\"\",\"adType\":\"N\",\"adnAdSlotID\":\"2017496114839683072\",\"adnAppID\":\"\",\"adnID\":\"\",\"appBundle\":\"com.hb.zytj.dailystar.ry\",\"appID\":\"\",\"appVersion\":\"8\",\"convertType\":\"1\",\"countryID\":\"\",\"deviceBrand\":\"HONOR\",\"deviceID\":\"69a6bf96-1cff-450a-92c1-91816deef46b\",\"deviceModel\":\"BRP-AN00\",\"ecpmFen\":\"2044\",\"engineSubVersion\":\"\",\"engineVersion\":\"6107\",\"errorCode\":\"\",\"eventTime\":\"1770254039696\",\"eventType\":\"1040\",\"msg\":\"\",\"network\":\"wifi\",\"osType\":\"android\",\"osVersion\":\"35\",\"sourceBundle\":\"com.hihonor.magazine\",\"userType\":\"1\",\"uuid\":\"654d58de-b022-4a1e-8f50-6b14d323454a\"},{\"adBrand\":\"\",\"adButton\":\"\",\"adConfigID\":\"\",\"adType\":\"N\",\"adnAdSlotID\":\"2017496114839683072\",\"adnAppID\":\"\",\"adnID\":\"\",\"appBundle\":\"com.hb.zytj.dailystar.ry\",\"appID\":\"\",\"appVersion\":\"8\",\"convertType\":\"\",\"countryID\":\"\",\"deviceBrand\":\"HONOR\",\"deviceID\":\"69a6bf96-1cff-450a-92c1-91816deef46b\",\"deviceModel\":\"BRP-AN00\",\"ecpmFen\":\"\",\"engineSubVersion\":\"\",\"engineVersion\":\"6107\",\"errorCode\":\"\",\"eventTime\":\"1770254039909\",\"eventType\":\"1020\",\"msg\":\"\",\"network\":\"wifi\",\"osType\":\"android\",\"osVersion\":\"35\",\"sourceBundle\":\"com.hihonor.magazine\",\"userType\":\"1\",\"uuid\":\"654d58de-b022-4a1e-8f50-6b14d323454a\"},{\"adBrand\":\"交易猫\",\"adButton\":\"\",\"adConfigID\":\"\",\"adType\":\"N\",\"adnAdSlotID\":\"2017496114839683072\",\"adnAppID\":\"\",\"adnID\":\"\",\"appBundle\":\"com.hb.zytj.dailystar.ry\",\"appID\":\"\",\"appVersion\":\"8\",\"convertType\":\"1\",\"countryID\":\"\",\"deviceBrand\":\"HONOR\",\"deviceID\":\"69a6bf96-1cff-450a-92c1-91816deef46b\",\"deviceModel\":\"BRP-AN00\",\"ecpmFen\":\"2044\",\"engineSubVersion\":\"\",\"engineVersion\":\"6107\",\"errorCode\":\"\",\"eventTime\":\"1770254039901\",\"eventType\":\"1040\",\"msg\":\"\",\"network\":\"wifi\",\"osType\":\"android\",\"osVersion\":\"35\",\"sourceBundle\":\"com.hihonor.magazine\",\"userType\":\"1\",\"uuid\":\"654d58de-b022-4a1e-8f50-6b14d323454a\"},{\"adBrand\":\"\",\"adButton\":\"\",\"adConfigID\":\"\",\"adType\":\"N\",\"adnAdSlotID\":\"2017496114839683072\",\"adnAppID\":\"\",\"adnID\":\"\",\"appBundle\":\"com.hb.zytj.dailystar.ry\",\"appID\":\"\",\"appVersion\":\"8\",\"convertType\":\"\",\"countryID\":\"\",\"deviceBrand\":\"HONOR\",\"deviceID\":\"69a6bf96-1cff-450a-92c1-91816deef46b\",\"deviceModel\":\"BRP-AN00\",\"ecpmFen\":\"\",\"engineSubVersion\":\"\",\"engineVersion\":\"6107\",\"errorCode\":\"\",\"eventTime\":\"1770254039950\",\"eventType\":\"1060\",\"msg\":\"\",\"network\":\"wifi\",\"osType\":\"android\",\"osVersion\":\"35\",\"sourceBundle\":\"com.hihonor.magazine\",\"userType\":\"1\",\"uuid\":\"654d58de-b022-4a1e-8f50-6b14d323454a\"},{\"adBrand\":\"交易猫\",\"adButton\":\"\",\"adConfigID\":\"\",\"adType\":\"N\",\"adnAdSlotID\":\"2017496114839683072\",\"adnAppID\":\"\",\"adnID\":\"\",\"appBundle\":\"com.hb.zytj.dailystar.ry\",\"appID\":\"\",\"appVersion\":\"8\",\"convertType\":\"1\",\"countryID\":\"\",\"deviceBrand\":\"HONOR\",\"deviceID\":\"69a6bf96-1cff-450a-92c1-91816deef46b\",\"deviceModel\":\"BRP-AN00\",\"ecpmFen\":\"2044\",\"engineSubVersion\":\"\",\"engineVersion\":\"6107\",\"errorCode\":\"\",\"eventTime\":\"1770254040040\",\"eventType\":\"1040\",\"msg\":\"\",\"network\":\"wifi\",\"osType\":\"android\",\"osVersion\":\"35\",\"sourceBundle\":\"com.hihonor.magazine\",\"userType\":\"1\",\"uuid\":\"654d58de-b022-4a1e-8f50-6b14d323454a\"},{\"adBrand\":\"交易猫\",\"adButton\":\"\",\"adConfigID\":\"\",\"adType\":\"N\",\"adnAdSlotID\":\"2017496114839683072\",\"adnAppID\":\"\",\"adnID\":\"\",\"appBundle\":\"com.hb.zytj.dailystar.ry\",\"appID\":\"\",\"appVersion\":\"8\",\"convertType\":\"1\",\"countryID\":\"\",\"deviceBrand\":\"HONOR\",\"deviceID\":\"69a6bf96-1cff-450a-92c1-91816deef46b\",\"deviceModel\":\"BRP-AN00\",\"ecpmFen\":\"2044\",\"engineSubVersion\":\"\",\"engineVersion\":\"6107\",\"errorCode\":\"\",\"eventTime\":\"1770254040197\",\"eventType\":\"1040\",\"msg\":\"\",\"network\":\"wifi\",\"osType\":\"android\",\"osVersion\":\"35\",\"sourceBundle\":\"com.hihonor.magazine\",\"userType\":\"1\",\"uuid\":\"654d58de-b022-4a1e-8f50-6b14d323454a\"},{\"adBrand\":\"交易猫\",\"adButton\":\"\",\"adConfigID\":\"\",\"adType\":\"N\",\"adnAdSlotID\":\"2017496114839683072\",\"adnAppID\":\"\",\"adnID\":\"\",\"appBundle\":\"com.hb.zytj.dailystar.ry\",\"appID\":\"\",\"appVersion\":\"8\",\"convertType\":\"1\",\"countryID\":\"\",\"deviceBrand\":\"HONOR\",\"deviceID\":\"69a6bf96-1cff-450a-92c1-91816deef46b\",\"deviceModel\":\"BRP-AN00\",\"ecpmFen\":\"2044\",\"engineSubVersion\":\"\",\"engineVersion\":\"6107\",\"errorCode\":\"\",\"eventTime\":\"1770254040393\",\"eventType\":\"1040\",\"msg\":\"\",\"network\":\"wifi\",\"osType\":\"android\",\"osVersion\":\"35\",\"sourceBundle\":\"com.hihonor.magazine\",\"userType\":\"1\",\"uuid\":\"654d58de-b022-4a1e-8f50-6b14d323454a\"},{\"adBrand\":\"\",\"adButton\":\"\",\"adConfigID\":\"\",\"adType\":\"N\",\"adnAdSlotID\":\"2017492149212020736\",\"adnAppID\":\"\",\"adnID\":\"\",\"appBundle\":\"com.hb.zytj.dailystar.ry\",\"appID\":\"\",\"appVersion\":\"8\",\"convertType\":\"\",\"countryID\":\"\",\"deviceBrand\":\"HONOR\",\"deviceID\":\"69a6bf96-1cff-450a-92c1-91816deef46b\",\"deviceModel\":\"BRP-AN00\",\"ecpmFen\":\"\",\"engineSubVersion\":\"\",\"engineVersion\":\"6107\",\"errorCode\":\"\",\"eventTime\":\"1770254040419\",\"eventType\":\"1020\",\"msg\":\"\",\"network\":\"wifi\",\"osType\":\"android\",\"osVersion\":\"35\",\"sourceBundle\":\"com.hihonor.magazine\",\"userType\":\"1\",\"uuid\":\"654d58de-b022-4a1e-8f50-6b14d323454a\"},{\"adBrand\":\"\",\"adButton\":\"\",\"adConfigID\":\"\",\"adType\":\"N\",\"adnAdSlotID\":\"2017492149212020736\",\"adnAppID\":\"\",\"adnID\":\"\",\"appBundle\":\"com.hb.zytj.dailystar.ry\",\"appID\":\"\",\"appVersion\":\"8\",\"convertType\":\"\",\"countryID\":\"\",\"deviceBrand\":\"HONOR\",\"deviceID\":\"69a6bf96-1cff-450a-92c1-91816deef46b\",\"deviceModel\":\"BRP-AN00\",\"ecpmFen\":\"\",\"engineSubVersion\":\"\",\"engineVersion\":\"6107\",\"errorCode\":\"\",\"eventTime\":\"1770254040455\",\"eventType\":\"1060\",\"msg\":\"\",\"network\":\"wifi\",\"osType\":\"android\",\"osVersion\":\"35\",\"sourceBundle\":\"com.hihonor.magazine\",\"userType\":\"1\",\"uuid\":\"654d58de-b022-4a1e-8f50-6b14d323454a\"},{\"adBrand\":\"交易猫\",\"adButton\":\"\",\"adConfigID\":\"\",\"adType\":\"N\",\"adnAdSlotID\":\"2017496114839683072\",\"adnAppID\":\"\",\"adnID\":\"\",\"appBundle\":\"com.hb.zytj.dailystar.ry\",\"appID\":\"\",\"appVersion\":\"8\",\"convertType\":\"1\",\"countryID\":\"\",\"deviceBrand\":\"HONOR\",\"deviceID\":\"69a6bf96-1cff-450a-92c1-91816deef46b\",\"deviceModel\":\"BRP-AN00\",\"ecpmFen\":\"2044\",\"engineSubVersion\":\"\",\"engineVersion\":\"6107\",\"errorCode\":\"\",\"eventTime\":\"1770254040587\",\"eventType\":\"1040\",\"msg\":\"\",\"network\":\"wifi\",\"osType\":\"android\",\"osVersion\":\"35\",\"sourceBundle\":\"com.hihonor.magazine\",\"userType\":\"1\",\"uuid\":\"654d58de-b022-4a1e-8f50-6b14d323454a\"}],\"originalDeliveryParams\":\"{\\\"creative_name\\\":\\\"__CREATIVENAME__\\\",\\\"trace_time\\\":\\\"__TIME__\\\",\\\"channelInfo\\\":\\\"ad02003trackParam2018206540456771584\\\",\\\"os\\\":\\\"0\\\",\\\"group_name\\\":\\\"__GROUPNAME__\\\",\\\"ip\\\":\\\"115.152.18.164\\\",\\\"link_id\\\":\\\"mrtw-stznhaphn-zy0001\\\",\\\"ad_placement_id\\\":\\\"__AD_PLACEMENT_ID__\\\",\\\"creative_id\\\":\\\"50099873554\\\",\\\"advertiser_id\\\":\\\"367023\\\",\\\"campaign_name\\\":\\\"__CAMPAIGNNAME__\\\",\\\"pkg_name\\\":\\\"__PKG_NAME__\\\",\\\"group_id\\\":\\\"50099799171\\\",\\\"track_id\\\":\\\"50099873554_ea315b313baf42a687dd7963794a4186_25f2d86585d14eb88d1bbae0457aabfc_0_0_1872953615052177408\\\",\\\"extraJson\\\":\\\"{\\\\\\\"creativeId\\\\\\\":\\\\\\\"50099873554\\\\\\\",\\\\\\\"impId\\\\\\\":\\\\\\\"ea315b313baf42a687dd7963794a4186\\\\\\\",\\\\\\\"requestId\\\\\\\":\\\\\\\"25f2d86585d14eb88d1bbae0457aabfc\\\\\\\",\\\\\\\"ri\\\\\\\":0,\\\\\\\"adUnitId\\\\\\\":\\\\\\\"1872953615052177408\\\\\\\",\\\\\\\"deliveryType\\\\\\\":\\\\\\\"cp\\\\\\\",\\\\\\\"trackId\\\\\\\":\\\\\\\"50099873554_ea315b313baf42a687dd7963794a4186_25f2d86585d14eb88d1bbae0457aabfc_0_0_1872953615052177408\\\\\\\",\\\\\\\"ver\\\\\\\":\\\\\\\"1.0\\\\\\\",\\\\\\\"referrer\\\\\\\":\\\\\\\"Honor\\\\\\\"}\\\",\\\"channel_id\\\":\\\"stznhaphn\\\",\\\"request_id\\\":\\\"25f2d86585d14eb88d1bbae0457aabfc\\\",\\\"campaign_id\\\":\\\"50099705231\\\",\\\"oaid\\\":\\\"69a6bf96-1cff-450a-92c1-91816deef46b\\\",\\\"sub_channel\\\":\\\"__SUB_CHANNEL__\\\",\\\"user_agent\\\":\\\"Dalvik/2.1.0 (Linux; U; Android 15; BRP-AN00 Build/HONORBRP-AN00)  u9b54u6cd5u753bu62a5/200013301\\\"}\"}";
        EventTrackingBatchRequest req = JSON.parseObject(json, EventTrackingBatchRequest.class);
        R<?> resp = controller.batchInsert(req);
        assertNotNull(resp);
        System.out.println(resp);
    }
}

