package com.ruoyi.system.mapper;

import java.util.List;
import com.ruoyi.system.domain.SysDevice;

public interface SysDeviceMapper
{
    public List<SysDevice> selectDeviceList(SysDevice device);
    public SysDevice selectDeviceById(Long deviceId);
    public SysDevice checkDeviceCodeUnique(String deviceCode);
    public int insertDevice(SysDevice device);
    public int updateDevice(SysDevice device);
    public int deleteDeviceById(Long deviceId);
    public int deleteDeviceByIds(Long[] deviceIds);
}