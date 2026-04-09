package com.ruoyi.system.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.common.constant.UserConstants;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.system.domain.SysDevice;
import com.ruoyi.system.mapper.SysDeviceMapper;
import com.ruoyi.system.service.ISysDeviceService;

@Service
public class SysDeviceServiceImpl implements ISysDeviceService
{
    @Autowired
    private SysDeviceMapper deviceMapper;

    @Override
    public List<SysDevice> selectDeviceList(SysDevice device)
    {
        return deviceMapper.selectDeviceList(device);
    }

    @Override
    public SysDevice selectDeviceById(Long deviceId)
    {
        return deviceMapper.selectDeviceById(deviceId);
    }

    @Override
    public String checkDeviceCodeUnique(SysDevice device)
    {
        Long deviceId = StringUtils.isNull(device.getDeviceId()) ? -1L : device.getDeviceId();
        SysDevice info = deviceMapper.checkDeviceCodeUnique(device.getDeviceCode());
        if (StringUtils.isNotNull(info) && info.getDeviceId().longValue() != deviceId.longValue())
        {
            return "1";
        }
        return "0";
    }

    @Override
    public int insertDevice(SysDevice device)
    {
        return deviceMapper.insertDevice(device);
    }

    @Override
    public int updateDevice(SysDevice device)
    {
        return deviceMapper.updateDevice(device);
    }

    @Override
    public int deleteDeviceById(Long deviceId)
    {
        return deviceMapper.deleteDeviceById(deviceId);
    }

    @Override
    public int deleteDeviceByIds(Long[] deviceIds)
    {
        return deviceMapper.deleteDeviceByIds(deviceIds);
    }
}