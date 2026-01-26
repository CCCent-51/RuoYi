package com.ruoyi.system.service.impl;

import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.constant.LicenseConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.utils.EnvironmentFingerprintUtil;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.aes.AESUtil;
import com.ruoyi.system.domain.SysLicense;
import com.ruoyi.common.core.domain.request.ActivationRequest;
import com.ruoyi.common.core.domain.response.ActivationResponse;
import com.ruoyi.system.mapper.LicenseMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.*;

@Service
public class SysLicenseServiceImpl {
    private static final Logger log = LoggerFactory.getLogger(SysLicenseServiceImpl.class);

    @Autowired
    private LicenseMapper licenseMapper;

    @Autowired
    private EnvironmentFingerprintUtil environmentFingerprintUtil;

    /**
     * 1. 核心激活校验：直接根据短码查询数据库
     */
    public R<SysLicense> validateAndProcess(String shortCode) {
        try {
            if (StringUtils.isEmpty(shortCode)) {
                return R.fail("激活码不能为空");
            }

            // 直接通过短码查找记录
            SysLicense license = licenseMapper.findByCodeData(shortCode);
            if (license == null) {
                return R.fail("该激活码不存在，请检查输入是否正确");
            }

            // 硬件指纹比对
            String currentDeviceId = environmentFingerprintUtil.generateEnvironmentHash();
            if (license.getIsActive() == 1) {
                // 如果已激活，强制检查是否属于当前设备
                if (!currentDeviceId.equals(license.getBoundHardwareHash())) {
                    return R.fail("激活失败：该激活码已被其他设备占用");
                }
            }

            // 检查最晚激活期限
            if (license.getActivationExpiryDate() != null && new Date().after(license.getActivationExpiryDate())) {
                return R.fail("激活失败：该激活码已超过最晚激活期限");
            }

            return R.ok(license);
        } catch (Exception e) {
            log.error("校验异常", e);
            return R.fail("系统校验错误");
        }
    }

    /**
     * 2. 生成 16 位短激活码 (例如: X7R2-K9P1-W4M5-Q8V3)
     */
    @Transactional
    public SysLicense generateAndSaveLicense(Date expiryDate, int durationDays, int maxDownloads, String remark) {
        String shortCode = generateSecureShortCode();

        SysLicense license = new SysLicense();
        license.setCodeData(shortCode); // 短码存入 code_data
        license.setCodeSignature("SIMPLE_RANDOM"); // 标识这是随机码模式
        license.setActivationExpiryDate(expiryDate);
        license.setDurationDays(durationDays);
        license.setMaxDownloads(maxDownloads);
        license.setRemainingDownloads(maxDownloads);
        license.setIsActive(0); // 待激活
        license.setProductId(UUID.randomUUID().toString().substring(0, 8));
        license.setRemark(remark);
        license.setCreateTime(new Date());
        license.setCreateBy(SecurityUtils.getUsername());

        licenseMapper.save(license);
        return license;
    }

    private String generateSecureShortCode() {
        // 排除易混淆字符 0, O, I, 1, L
        String chars = "ABCDEFGHJKMNPQRSTUVWXYZ23456789";
        SecureRandom rd = new SecureRandom();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 16; i++) {
            if (i > 0 && i % 4 == 0) sb.append("-");
            sb.append(chars.charAt(rd.nextInt(chars.length())));
        }
        return sb.toString();
    }

    /**
     * 3. 计算 Token 及 续期
     */
    public Date calculateTokenExpiry(Date baseDate, int durationDays) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(baseDate);
        cal.add(Calendar.DAY_OF_YEAR, durationDays);
        return cal.getTime();
    }

    public String generateEncryptedToken(String hash, Date expiry) throws Exception {
        JSONObject payload = new JSONObject();
        payload.put("hash", hash);
        payload.put("expiry", expiry.getTime());
        return AESUtil.encrypt(payload.toJSONString(), LicenseConstants.CLIENT_SIDE_AES_KEY);
    }

    public String refreshToken(String hardwareHash) {
        SysLicense activeLicense = findActiveLicenseByHardwareHash(hardwareHash);
        if (activeLicense == null || (activeLicense.getTokenExpiryDate() != null && new Date().after(activeLicense.getTokenExpiryDate()))) {
            return null;
        }
        try {
            return generateEncryptedToken(hardwareHash, activeLicense.getTokenExpiryDate());
        } catch (Exception e) { return null; }
    }

    // --- 数据库基础操作 ---
    public SysLicense findActiveLicenseByHardwareHash(String hardwareHash) {
        return licenseMapper.findActiveByHardwareHash(hardwareHash, 1);
    }

    @Transactional
    public void updateOrSaveLicense(SysLicense license) {
        if (license.getId() == null) licenseMapper.save(license);
        else licenseMapper.updateById(license);
    }

    public R<ActivationResponse> getActivationDetail(ActivationRequest request) {
        SysLicense license = findActiveLicenseByHardwareHash(request.getHardwareHash());
        if (license == null) return R.fail("未激活");
        return R.ok(ActivationResponse.builder()
                .tokenExpiryDate(license.getTokenExpiryDate())
                .maxDownloads(license.getMaxDownloads())
                .remainingDownloads(license.getRemainingDownloads())
                .build());
    }

    @Transactional
    public synchronized boolean decrementDownloadCount(String hardwareHash) {
        SysLicense license = findActiveLicenseByHardwareHash(hardwareHash);
        if (license != null && license.getRemainingDownloads() > 0) {
            license.setRemainingDownloads(license.getRemainingDownloads() - 1);
            licenseMapper.updateById(license);
            return true;
        }
        return false;
    }

    public List<SysLicense> selectLicenseList(LambdaQueryWrapper<SysLicense> wrapper) { return licenseMapper.selectList(wrapper); }
    public void revokeLicense(Long id) {
        SysLicense license = licenseMapper.findById(id);
        if (license != null) { license.setIsActive(2); licenseMapper.updateById(license); }
    }
    public void removeLicense(Long id) { licenseMapper.deleteById(id); }
}