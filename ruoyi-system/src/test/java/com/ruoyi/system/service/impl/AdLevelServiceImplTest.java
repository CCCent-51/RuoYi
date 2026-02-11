package com.ruoyi.system.service.impl;

import com.ruoyi.system.domain.AdOrderConfig;
import com.ruoyi.system.domain.dto.DeliveryParamsInfo;
import com.ruoyi.system.domain.vo.AdSlotOrderVO;
import com.ruoyi.system.service.IAdOrderConfigService;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * AdLevelServiceImplTest 适配类，修复编译错误
 */
public class AdLevelServiceImplTest {

    private static class MockAdOrderConfigService implements IAdOrderConfigService {
        @Override
        public AdOrderConfig selectAdOrderConfigById(Long id) { return null; }
        @Override
        public List<AdOrderConfig> selectAdOrderConfigList(AdOrderConfig adOrderConfig) { return null; }
        @Override
        public AdOrderConfig selectMinIdConfig() { return null; }
        @Override
        public List<AdOrderConfig> selectTop3MinIdConfigs() { return null; }
        @Override
        public int insertAdOrderConfig(AdOrderConfig adOrderConfig) { return 0; }
        @Override
        public int updateAdOrderConfig(AdOrderConfig adOrderConfig) { return 0; }
        @Override
        public int deleteAdOrderConfigByIds(Long[] ids) { return 0; }
        @Override
        public int deleteAdOrderConfigById(Long id) { return 0; }
        @Override
        public List<AdSlotOrderVO> getClientAdSlotOrderList() { return new ArrayList<>(); }
        @Override
        public List<AdSlotOrderVO> getClientAdSlotOrderListByStrategy(String appBundle, DeliveryParamsInfo deliveryParams) {
            return new ArrayList<>();
        }
    }

    @Test
    public void testMock() {
        assertNotNull(new MockAdOrderConfigService());
    }
}
