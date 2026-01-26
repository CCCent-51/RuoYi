package com.ruoyi.framework.aspectj;

import com.ruoyi.common.annotation.RequiresLicense;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.EnvironmentFingerprintUtil;
import com.ruoyi.system.domain.SysLicense;
import com.ruoyi.system.service.impl.SysLicenseServiceImpl;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.util.Date;

@Aspect
@Component
public class LicenseAspect {
    @Autowired
    private SysLicenseServiceImpl licenseService;

    @Autowired
    private EnvironmentFingerprintUtil environmentFingerprintUtil;

    @Before("@annotation(requiresLicense) || @within(requiresLicense)")
    public void doBefore(RequiresLicense requiresLicense) {
        String deviceId = environmentFingerprintUtil.generateEnvironmentHash();
        SysLicense activeLicense = licenseService.findActiveLicenseByHardwareHash(deviceId);

        if (activeLicense == null || activeLicense.getIsActive() != 1) {
            throw new ServiceException("系统未激活，请联系管理员获取授权码", 403);
        }

        if (activeLicense.getTokenExpiryDate() != null && new Date().after(activeLicense.getTokenExpiryDate())) {
            throw new ServiceException("授权已过期，请重新激活", 403);
        }
    }
}