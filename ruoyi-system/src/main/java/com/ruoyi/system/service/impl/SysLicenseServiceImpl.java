package com.ruoyi.system.service.impl;

import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.constant.LicenseConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.system.domain.SysLicense;
import com.ruoyi.common.core.domain.request.ActivationRequest;
import com.ruoyi.common.core.domain.response.ActivationResponse;
import com.ruoyi.common.utils.aes.AESUtil;
import com.ruoyi.common.utils.sign.SignatureUtil;
import com.ruoyi.system.mapper.LicenseMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.*;

@Service
public class SysLicenseServiceImpl {

    private static final Logger log = LoggerFactory.getLogger(SysLicenseServiceImpl.class);
    @Autowired
    private LicenseMapper licenseMapper;

    /** -------------------------- 激活码 K 管理 (管理侧) -------------------------- */

    /**
     * 生成带下载限制的激活码
     */
    public SysLicense generateAndSaveLicense(Date expiryDate, int durationDays, int maxDownloads, String remark) throws Exception {
        // 1. 构造 Data 元数据
        String uniqueId = java.util.UUID.randomUUID().toString();
        Map<String, Object> dataMap = new HashMap<>();
        dataMap.put("id", uniqueId);
        dataMap.put("expiry", expiryDate.getTime());
        dataMap.put("duration", durationDays);
        // [新增] 将下载量写入元数据，确保被签名保护
        dataMap.put("downloads", maxDownloads);

        String codeData = Base64.getEncoder().encodeToString(JSONObject.toJSONString(dataMap).getBytes(StandardCharsets.UTF_8));

        // 2. 生成 Signature (K = Data.Signature)
        String codeSignature = SignatureUtil.signData(codeData);

        // 3. 存储到数据库
        SysLicense license = new SysLicense();
        license.setProductId(UUID.randomUUID().toString().replace("-", ""));
        license.setCodeData(codeData);
        license.setCodeSignature(codeSignature);
        license.setActivationExpiryDate(expiryDate);
        license.setDurationDays(durationDays);
        license.setIsActive(0); // 未激活

        // [新增] 初始化下载次数
        license.setMaxDownloads(maxDownloads);
        license.setRemainingDownloads(maxDownloads); // 初始时，剩余 = 总量
        license.setRemark(remark);

        licenseMapper.save(license);

        return license;
    }

    /** -------------------------- 激活码 K 验证 (激活侧) -------------------------- */

    /**
            * 通过完整的激活码 K (Data.Signature) 查找许可证记录 (已包含签名验证)
            * 修正：在 service 层完成 K 的签名校验。
            */
    public SysLicense findLicenseByCode(String activationCode) {
        if (!activationCode.contains(LicenseConstants.K_SEPARATOR)) return null;

        String[] parts = activationCode.split("\\" + LicenseConstants.K_SEPARATOR);
        if (parts.length != 2) return null;

        String codeData = parts[0];
        String inputSignature = parts[1]; // 用户输入的签名

        // 1. 数据库查找 K 的数据段
        SysLicense sysLicense = licenseMapper.findByCodeData(codeData);
        if (sysLicense == null) return null;

        // 2. 🚨 核心安全：校验签名 (使用我们自己的工具方法)
        try {
            if (SignatureUtil.verifySignature(codeData, inputSignature)) {
                // 签名通过，将完整的许可证记录返回给 Controller
                return sysLicense;
            }
        } catch (Exception e) {
            log.error("License signature verification failed for codeData: {}", codeData, e);
            // 签名验证失败，返回 null
            return null;
        }

        // 如果签名不匹配
        return null;
    }

    /**
     * 【新增】查找当前硬件上最活跃（最新到期）的许可证记录
     * 用于续期时确定 Token 的基准到期时间。
     */
    public SysLicense findActiveLicenseByHardwareHash(String hardwareHash) {
        // 假设你的 LicenseMapper 有一个方法来查找：
        // 1. bound_hardware_hash = H
        // 2. is_active = 1
        // 3. token_expiry_date > 当前时间 (可选，取决于你的续期策略，这里假设只要绑定过且没被吊销就算)
        // 4. 按 token_expiry_date 降序排列 (取最新到期的一条记录作为基准)

        // ⚠️ 实际代码中需要添加 Mapper 方法：
        SysLicense license = licenseMapper.findActiveByHardwareHash(hardwareHash,1);

        if (Objects.isNull(license)) {
            return null;
        }

        // 在内存中查找最合适的记录（假设 Mapper 已经按到期时间排序）
        // 实际应在 SQL 中完成。这里我们简单返回第一条，你需要确保 SQL 做了排序。
        return license;
    }

    /**
     * 计算 Token T 的失效日期
     * 修正：接受一个基准日期 (baseDate)，实现续期功能
     */
    public Date calculateTokenExpiry(Date baseDate, int durationDays) {
        Calendar cal = Calendar.getInstance();
        // 使用传入的基准日期作为计算起点
        cal.setTime(baseDate);
        cal.add(Calendar.DAY_OF_YEAR, durationDays);
        return cal.getTime();
    }

    /**
     * 更新许可证记录 (激活、绑定硬件等)
     */
    public SysLicense updateLicense(SysLicense license) {
        licenseMapper.updateById(license);
        return license;
    }

    public SysLicense findById(long licenseId) {
        return licenseMapper.findById(licenseId);
    }

    /**
     * 根据硬件指纹 H 查找最有效的许可证记录，并重新颁发 Token T
     * @param hardwareHash 客户端硬件指纹
     * @return 新的加密 Token T，如果无法刷新则返回 null
     */
    public String refreshToken(String hardwareHash) {
        // 1. 查找该硬件下最有效的许可证记录
        // 假设 findActiveLicenseByHardwareHash 已实现，返回 is_active=1 且 token_expiry_date 最晚的记录
        SysLicense activeLicense = licenseMapper.findActiveByHardwareHash(hardwareHash,1);

        if (activeLicense == null) {
            // 该硬件从未激活或所有许可证已过期
            return null;
        }

        Date expiryDate = activeLicense.getTokenExpiryDate();

        // 2. 检查记录是否仍在有效期内
        if (new Date().after(expiryDate)) {
            // 虽然记录 is_active=1，但已过期，安全起见在此时标记为过期
            activeLicense.setIsActive(0);
            licenseMapper.updateById(activeLicense);
            return null;
        }

        // 3. 重新生成 Token T 的 Payload
        String tokenPayload = String.format("{\"license\":%d,\"hash\":\"%s\",\"expiry\":\"%s\"}",
                activeLicense.getId(), activeLicense.getBoundHardwareHash(), expiryDate.toString());

        try {
            // 4. 加密并返回新的 Token T
            return AESUtil.encrypt(tokenPayload, LicenseConstants.CLIENT_SIDE_AES_KEY);
        } catch (Exception e) {
            log.error("Failed to encrypt new token during refresh.", e);
            return null;
        }
    }

    /**
     * 尝试扣减下载次数
     * @param hardwareHash 硬件指纹
     * @return true=扣减成功(允许下载), false=次数不足或无权限
     */
    public synchronized boolean decrementDownloadCount(String hardwareHash) {
        // 1. 找到当前硬件绑定的有效 License
        SysLicense license = licenseMapper.findActiveByHardwareHash(hardwareHash, 1);

        if (license == null) {
            return false;
        }

        // 2. 检查是否过期
        if (new Date().after(license.getTokenExpiryDate())) {
            return false;
        }

        // 3. 检查剩余次数
        int remaining = license.getRemainingDownloads() != null ? license.getRemainingDownloads() : 0;
        if (remaining <= 0) {
            return false;
        }

        // 4. 扣减并更新
        license.setRemainingDownloads(remaining - 1);
        licenseMapper.updateById(license);
        return true;
    }

    public R<ActivationResponse> getActivationDetail(ActivationRequest request) {
        SysLicense license = licenseMapper.findActiveByHardwareHash(request.getHardwareHash(), 1);
        if (Objects.isNull(license)) {
            return R.fail();
        }
        ActivationResponse response = ActivationResponse.builder()
                .tokenExpiryDate(license.getTokenExpiryDate())
                .maxDownloads(license.getMaxDownloads())          // [新增]
                .remainingDownloads(license.getRemainingDownloads()) // [新增]
                .build();
        return R.ok(response);
    }

    /**
     * 吊销/禁用许可证
     *
     * @param id       数据库ID
     */
    public void revokeLicense(Long id) {
        SysLicense license = licenseMapper.findById(id);
        if (license != null) {
            // 将状态设为 2，表示永久禁用
            license.setIsActive(2);
            String username = SecurityUtils.getUsername();
            license.setUpdateBy(username);
            license.setUpdateTime(new Date());
            license.setRemark(license.getRemark() + " [已吊销]");
            licenseMapper.updateById(license);
            log.warn("许可证 ID: {} 已被管理员吊销。", id);
        }
    }

    public List<SysLicense> selectLicenseList(LambdaQueryWrapper<SysLicense> wrapper) {
        List<SysLicense> sysLicenses = licenseMapper.selectList(wrapper);
        if (sysLicenses != null) {
            return sysLicenses;
        }
        return new ArrayList<>();
    }

    public void removeLicense(Long id) {
        licenseMapper.deleteById(id);
    }

    public void updateLicenseRemark(Long id, String remark) {
        SysLicense license = licenseMapper.findById(id);
        if (license != null) {
            license.setRemark(remark);
            license.setUpdateTime(new Date());
            licenseMapper.updateById(license);
        }
    }
}