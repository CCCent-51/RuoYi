package com.ruoyi.system.service.impl;

import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.utils.Result;
import com.ruoyi.system.domain.AccessConfiguration;
import com.ruoyi.system.domain.IpRegistryResponse;
import com.ruoyi.system.mapper.AccessConfigurationMapper;
import com.ruoyi.system.service.AccessConfigurationService;
import com.ruoyi.system.utils.IpCountryUtil;
import com.ruoyi.system.utils.IpRegistryClient;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Service
public class AccessConfigurationServiceImpl implements AccessConfigurationService {

    @Autowired
    private AccessConfigurationMapper accessConfigurationMapper;

    // 未作转发处理，拦截未完善
    @Override
    public void checkIntercept(JSONObject payload, String domainName, String ip) throws Exception {
        AccessConfiguration one = accessConfigurationMapper.selectOne(new LambdaQueryWrapper<AccessConfiguration>() {{
            eq(AccessConfiguration::getDomainName, domainName);
        }});
        if (ObjectUtils.isEmpty(one)) throw new NullPointerException("该域名未配置");
        String country = IpCountryUtil.getCountryByIp(ip);
        if (ObjectUtils.isNotEmpty(one.getCountriesBlacklist()))
            if (one.getCountriesBlacklist().contains(country) || "China".equals(country))
                throw new RuntimeException("不支持当前地区访问，请切换网络或换个地区重试");
        // Win-Ios-Android
        List<String> list = Arrays.asList(one.getInterceptClient().split("-"));
        String userAgent = String.valueOf(payload.get("user_agent"));
        boolean flag = list.stream().anyMatch(userAgent::contains);
        if (flag) throw new RuntimeException("不支持当前设备访问，请换个设备重试");
        // IP类型检测   ----- 假的？
        String interceptSendWeb = one.getInterceptSendWeb();
        List<String> ipType = new ArrayList<>();
        if (ObjectUtils.isNotEmpty(interceptSendWeb)) {
            ipType = Arrays.asList(interceptSendWeb.split("-"));
            //是否启用api验证
            String openIpregistry = one.getOpenIpregistry();
            if (ObjectUtils.isNotEmpty(openIpregistry)) {
                IpRegistryResponse ipInfo = new IpRegistryClient().getIpInfo(ip);
                this.getSecurity(ipInfo, ipType);
            }
        }
    }


    public void getSecurity(IpRegistryResponse ipInfo, List<String> ipType) {
        IpRegistryResponse.Security security = ipInfo.getSecurity();
        if (ipType.contains("proxy"))
            if (security.getIsProxy()) {
                throw new RuntimeException("不支持已代理IP访问，请稍后重试");
            }
        if (ipType.contains("vpn"))
            if (security.getIsVpn()) {
                throw new RuntimeException("不支持VPN访问，请稍后重试");
            }
        if (ipType.contains("tor"))
            if (security.getIsTor()) {
                throw new RuntimeException("不支持Tor网络访问，请稍后重试");
            }
        if (ipType.contains("tor_exit"))
            if (security.getIsTorExit()) {
                throw new RuntimeException("不支持Tor出口访问，请稍后重试");
            }
        if (ipType.contains("cloud_provider"))
            if (security.getIsCloudProvider()) {
                throw new RuntimeException("不支持云服务访问，请稍后重试");
            }
        if (ipType.contains("relay"))
            if (security.getIsRelay()) {
                throw new RuntimeException("不支持中继访问，请稍后重试");
            }
        if (ipType.contains("anonymous"))
            if (security.getIsAnonymous()) {
                throw new RuntimeException("您的ip来源存在威胁，请稍后重试");
            }
    }

    @Override
    public Result<?> addConfig(AccessConfiguration config) {
        if (ObjectUtils.isEmpty(config.getDomainName()))
            throw new NullPointerException("域名不能为空");
        int save = accessConfigurationMapper.insert(config);
        return save > 0 ? Result.OK(save) : Result.error("添加失败");
    }
}
