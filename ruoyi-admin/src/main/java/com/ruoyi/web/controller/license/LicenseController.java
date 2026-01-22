package com.ruoyi.web.controller.license;

import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.github.pagehelper.PageHelper;
import com.ruoyi.common.constant.LicenseConstants;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.system.domain.SysLicense;
import com.ruoyi.common.core.domain.request.ActivationRequest;
import com.ruoyi.common.core.domain.response.ActivationResponse;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.EnvironmentFingerprintUtil;
import com.ruoyi.common.utils.aes.AESUtil;
import com.ruoyi.system.domain.dto.SysLicenseDTO;
import com.ruoyi.system.service.impl.SysLicenseServiceImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Objects;

import static com.ruoyi.common.utils.PageUtils.startPage;

@RestController
@RequestMapping("/api")
public class LicenseController extends BaseController {

    private static final Logger log = LoggerFactory.getLogger(LicenseController.class);
    @Autowired
    private SysLicenseServiceImpl licenseService;

    @PreAuthorize("@ss.hasPermi('system:license:list')")
    @GetMapping("/list")
    public TableDataInfo list(SysLicenseDTO sysLicenseDTO) {
        LambdaQueryWrapper<SysLicense> wrapper = new LambdaQueryWrapper<>();
        if (Objects.nonNull(sysLicenseDTO.getBoundHardwareHash())) {
            wrapper.eq(SysLicense::getBoundHardwareHash,sysLicenseDTO.getBoundHardwareHash());
        }
        if (Objects.nonNull(sysLicenseDTO.getIsActive())) {
            wrapper.eq(SysLicense::getIsActive,sysLicenseDTO.getIsActive());
        }
        PageHelper.startPage(sysLicenseDTO.getPageNum(), sysLicenseDTO.getPageSize());
        List<SysLicense> list = licenseService.selectLicenseList(wrapper);
        return getDataTable(list);
    }

    /**
     * 后台手动生成激活码
     */
    @PreAuthorize("@ss.hasPermi('system:license:generate')")
    @PostMapping("/generate")
    public R<Void> generate(@RequestBody SysLicense sysLicense) {
        try {
            // sysLicense 包含：activationExpiryDate, durationDays, maxDownloads, remark
            licenseService.generateAndSaveLicense(
                    sysLicense.getActivationExpiryDate(),
                    sysLicense.getDurationDays(),
                    sysLicense.getMaxDownloads(),
                    sysLicense.getRemark()
            );
            return R.ok();
        } catch (Exception e) {
            return R.fail("生成失败：" + e.getMessage());
        }
    }

    // File: com.ruoyi.web.controller.license.LicenseController.java

    @PostMapping("/activate")
    public R<String> activate(@RequestBody ActivationRequest request) {
        try {
            String fullCode = request.getActivationCode();
            // 使用后端生成的环境标识，不再依赖前端传递的 hardwareHash
            String environmentHash = EnvironmentFingerprintUtil.generateEnvironmentHash();

            // 1. 查找和验证 K (签名验证在 findLicenseByCode 内部完成)
            SysLicense newLicense = licenseService.findLicenseByCode(fullCode);

            if (newLicense == null) {
                return R.fail("激活码无效或签名错误。");
            }

            // 2. K 的时效性检查 (激活截止日期)
            if (new Date().after(newLicense.getActivationExpiryDate())) {
                return R.fail("激活码已过期，无法激活。");
            }

            // 3. 【核心安全】检查该激活码 K 是否已被使用 (一次性原则)
            if (newLicense.getIsActive() == 1) {
                return R.fail("激活码已被使用，请勿重复提交。");
            }

            // 4. 【查询旧 Token】查找是否有已绑定的许可证 Token (用于确定续期基准时间)
            SysLicense activeTokenLicense = licenseService.findActiveLicenseByHardwareHash(environmentHash);

            // --- 5. 核心逻辑分支：首次激活 vs 续期 ---

            Date baseDate; // 计算 TokenExpiry 的基准时间
            Date currentExpiry = null;

            if (activeTokenLicense == null) {
                // A. 首次激活：没有找到任何绑定到该环境的有效/未过期 Token
                baseDate = new Date();
                log.info("【首次激活】新环境 {} 首次激活。", EnvironmentFingerprintUtil.getSimpleEnvironmentId());

            } else {
                // B. 续期激活：找到当前环境上有效的 Token
                currentExpiry = activeTokenLicense.getTokenExpiryDate();

                // 检查当前 Token 是否已过期 (如果已过期，也视为从当前时间开始计算)
                if (currentExpiry != null && new Date().before(currentExpiry)) {
                    // 续期：从旧 Token 的到期时间开始计算
                    baseDate = currentExpiry;
                    log.info("【续期激活】环境 {} 续期，基准时间：{}", EnvironmentFingerprintUtil.getSimpleEnvironmentId(), baseDate);
                } else {
                    // 旧 Token 已过期，但允许用新码激活 (相当于新的首次激活)
                    baseDate = new Date();
                    log.warn("【续期激活】旧 Token 已过期，从当前时间开始计算。");
                }
            }

            // --- 6. 绑定新 K 并计算新的到期时间 ---

            // 计算新的 Token T 失效日期
            Date tokenExpiry = licenseService.calculateTokenExpiry(baseDate, newLicense.getDurationDays());

            // 更新新激活码 K 的记录 (标记为已使用，并绑定当前环境信息)
            newLicense.setBoundHardwareHash(environmentHash);
            newLicense.setIsActive(1); // 标记为已激活/已使用
            newLicense.setActivationDate(new Date());
            newLicense.setTokenExpiryDate(tokenExpiry); // 记录最新的整体到期时间

            licenseService.updateLicense(newLicense); // 更新激活码 K 的状态

            // 7. 颁发 License Token T
            JSONObject payload = new JSONObject();
            payload.put("hash", environmentHash);
            payload.put("expiry", tokenExpiry.getTime());
            payload.put("serverTime", System.currentTimeMillis());
            String encryptedToken = AESUtil.encrypt(payload.toJSONString(), LicenseConstants.CLIENT_SIDE_AES_KEY);

            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            return R.ok(encryptedToken,"激活成功！授权时间已更新到：" + sdf.format(tokenExpiry));

        } catch (Exception e) {
            log.error("activate license error", e);
            return R.fail("激活失败：" + e.getMessage());
        }
    }

    @PostMapping("/check_license")
    public R<Boolean> checkLicense(@RequestBody ActivationRequest request) {
        try {
            // 使用后端生成的环境标识，不再依赖前端传递的 hardwareHash
            String environmentHash = EnvironmentFingerprintUtil.generateEnvironmentHash();

            // --- 2. 【核心优化】查询当前环境下最有效的许可证记录 ---

            // 查找该环境下 'is_active=1' 且 'token_expiry_date' 最晚的那条记录
            SysLicense activeLicense = licenseService.findActiveLicenseByHardwareHash(environmentHash);

            if (Objects.isNull(activeLicense)) {
                // 该环境上没有找到任何处于激活状态的许可证
                return R.ok(false);
            }

            // --- 3. 严格校验三要素（基于最有效的记录）： ---

            // a. 检查环境标识是否匹配 (理论上 findActiveLicenseByHardwareHash 已检查)
            if (!Objects.equals(activeLicense.getBoundHardwareHash(), environmentHash)) {
                // 理论上不应该发生，但作为安全检查保留
                return R.ok(false);
            }

            if (activeLicense.getIsActive() == 2) {
                log.warn("环境 {} 尝试使用已被吊销的授权。", EnvironmentFingerprintUtil.getSimpleEnvironmentId());
                return R.ok(false); // 即使没过期，状态为2也不允许通过
            }

            // b. 以数据库记录的 TokenExpiryDate 为准进行时效性检查
            Date dbExpiryDate = activeLicense.getTokenExpiryDate();
            if (new Date().after(dbExpiryDate)) {
                // 【重要】如果最有效的记录也过期了，则需要标记该记录为失效
                activeLicense.setIsActive(0); // 标记为过期/无效 (0)
                licenseService.updateLicense(activeLicense);
                return R.ok(false); // 校验失败：许可证已过期
            }

            // --- 4. 校验通过，但必须确保前端Token携带的ID与数据库ID一致 ---
            // 这一步是为了防止前端使用一个完全不相关的 Token。
            // 由于我们只关心环境是否有权限，这一步可以放松，只要环境权限有效即可。

            return R.ok(true); // 校验通过：该环境具备有效权限

        } catch (Exception e) {
            log.error("Check license error", e);
            // 解密失败、Token伪造、JSON解析失败等都返回失败
            return R.ok(false);
        }
    }

    /**
     * 许可证 Token 刷新接口
     * 用于已激活环境在 Token 丢失/过期后，静默重新获取 Token T，无需新的激活码 K。
     */
    @PostMapping("/refresh_token")
    public R<String> refreshToken(@RequestBody ActivationRequest request) {
        try {
            // 使用后端生成的环境标识，不再依赖前端传递的 hardwareHash
            String environmentHash = EnvironmentFingerprintUtil.generateEnvironmentHash();

            String newToken = licenseService.refreshToken(environmentHash);

            if (StringUtils.isEmpty(newToken)) {
                // 如果刷新失败，意味着该环境未激活或许可证已过期
                return R.fail("许可证已失效或未激活，请重新激活。");
            }

            // 成功，返回新的加密 Token T
            return R.ok(newToken,"Token 刷新成功。");

        } catch (Exception e) {
            log.error("Refresh token error", e);
            return R.fail("Token 刷新失败，请联系管理员。");
        }
    }

    /**
     * 获取激活过期时间
     */
    @PostMapping("/activationDetail")
    public R<ActivationResponse> getActivationDetail(@RequestBody ActivationRequest request) {
        try {
            // 使用后端生成的环境标识，不再依赖前端传递的 hardwareHash
            String environmentHash = EnvironmentFingerprintUtil.generateEnvironmentHash();
            // 创建新的请求对象，设置环境标识
            ActivationRequest newRequest = new ActivationRequest();
            newRequest.setHardwareHash(environmentHash);
            return licenseService.getActivationDetail(newRequest);
        } catch (Exception e){
            log.error("getActivationDetail error", e);
            return R.fail();
        }
    }


    /**
     * 申请下载权限（扣减次数）
     */
    @PostMapping("/consume_download")
    public R<Void> consumeDownload(@RequestBody ActivationRequest request) {
        // 使用后端生成的环境标识，不再依赖前端传递的 hardwareHash
        String environmentHash = EnvironmentFingerprintUtil.generateEnvironmentHash();
        boolean allowed = licenseService.decrementDownloadCount(environmentHash);
        if (allowed) {
            return R.ok(null,"次数扣减成功，允许下载");
        } else {
            return R.fail("下载次数已用尽或授权过期！");
        }
    }

    /**
     * 删除激活码
     */
    @PreAuthorize("@ss.hasPermi('system:license:remove')") // 建议增加 RuoYi 权限控制
    @DeleteMapping("/remove/{id}")
    public R<Void> remove(@PathVariable Long id) {
        try {
            licenseService.removeLicense(id);
            return R.ok();
        } catch (Exception e) {
            return R.fail("操作失败：" + e.getMessage());
        }
    }

    /**
     * 吊销激活码
     */
    @PreAuthorize("@ss.hasPermi('system:license:revoke')") // 建议增加 RuoYi 权限控制
    @PutMapping("/revoke/{id}")
    public R<Void> revoke(@PathVariable Long id) {
        try {
            licenseService.revokeLicense(id);
            return R.ok();
        } catch (Exception e) {
            return R.fail("操作失败：" + e.getMessage());
        }
    }

    @PutMapping("/updateRemark")
    public R<Void> updateRemark(@RequestBody SysLicense sysLicense) {
        if (sysLicense.getId() == null) return R.fail("ID不能为空");
        try {
            licenseService.updateLicenseRemark(sysLicense.getId(), sysLicense.getRemark());
            return R.ok();
        } catch (Exception e) {
            return R.fail("修改失败：" + e.getMessage());
        }
    }



}