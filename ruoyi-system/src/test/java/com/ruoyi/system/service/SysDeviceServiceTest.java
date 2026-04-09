package com.ruoyi.system.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.ruoyi.system.domain.SysDevice;
import com.ruoyi.system.mapper.SysDeviceMapper;
import com.ruoyi.system.service.impl.SysDeviceServiceImpl;
import java.util.Arrays;
import java.util.List;

@ExtendWith(MockitoExtension.class)
public class SysDeviceServiceTest
{
    @Mock
    private SysDeviceMapper deviceMapper;

    @InjectMocks
    private SysDeviceServiceImpl deviceService;

    private SysDevice testDevice;

    @BeforeEach
    public void setUp()
    {
        testDevice = new SysDevice();
        testDevice.setDeviceId(1L);
        testDevice.setDeviceCode("TEST001");
        testDevice.setDeviceName("测试设备");
        testDevice.setDeviceType("测试类型");
        testDevice.setStatus("0");
    }

    @Test
    public void testSelectDeviceList()
    {
        List<SysDevice> deviceList = Arrays.asList(testDevice);
        when(deviceMapper.selectDeviceList(any(SysDevice.class))).thenReturn(deviceList);
        
        List<SysDevice> result = deviceService.selectDeviceList(testDevice);
        
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("TEST001", result.get(0).getDeviceCode());
    }

    @Test
    public void testSelectDeviceById()
    {
        when(deviceMapper.selectDeviceById(1L)).thenReturn(testDevice);
        
        SysDevice result = deviceService.selectDeviceById(1L);
        
        assertNotNull(result);
        assertEquals("TEST001", result.getDeviceCode());
    }

    @Test
    public void testCheckDeviceCodeUnique_NewCode()
    {
        when(deviceMapper.checkDeviceCodeUnique("TEST001")).thenReturn(null);
        
        String result = deviceService.checkDeviceCodeUnique(testDevice);
        
        assertEquals("0", result);
    }

    @Test
    public void testCheckDeviceCodeUnique_ExistingCode()
    {
        SysDevice existingDevice = new SysDevice();
        existingDevice.setDeviceId(2L);
        existingDevice.setDeviceCode("TEST001");
        
        when(deviceMapper.checkDeviceCodeUnique("TEST001")).thenReturn(existingDevice);
        
        testDevice.setDeviceId(1L);
        String result = deviceService.checkDeviceCodeUnique(testDevice);
        
        assertEquals("1", result);
    }

    @Test
    public void testInsertDevice()
    {
        when(deviceMapper.insertDevice(any(SysDevice.class))).thenReturn(1);
        
        int result = deviceService.insertDevice(testDevice);
        
        assertEquals(1, result);
    }

    @Test
    public void testUpdateDevice()
    {
        when(deviceMapper.updateDevice(any(SysDevice.class))).thenReturn(1);
        
        int result = deviceService.updateDevice(testDevice);
        
        assertEquals(1, result);
    }

    @Test
    public void testDeleteDeviceById()
    {
        when(deviceMapper.deleteDeviceById(1L)).thenReturn(1);
        
        int result = deviceService.deleteDeviceById(1L);
        
        assertEquals(1, result);
    }

    @Test
    public void testDeleteDeviceByIds()
    {
        Long[] deviceIds = {1L, 2L, 3L};
        when(deviceMapper.deleteDeviceByIds(deviceIds)).thenReturn(3);
        
        int result = deviceService.deleteDeviceByIds(deviceIds);
        
        assertEquals(3, result);
    }
}