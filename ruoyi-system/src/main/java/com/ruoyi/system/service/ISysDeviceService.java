package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.system.domain.SysDevice;

public interface ISysDeviceService
{
    public List<SysDevice> selectDeviceList(SysDevice device);
    public SysDevice selectDeviceById(Long deviceId);
    public String checkDeviceCodeUnique(SysDevice device);
    public int insertDevice(SysDevice device);
    public int updateDevice(SysDevice device);
    public int deleteDeviceById(Long deviceId);
    public int deleteDeviceByIds(Long[] deviceIds);
}