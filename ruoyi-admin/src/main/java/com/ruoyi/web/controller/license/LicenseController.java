package com.ruoyi.web.controller.license;

import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.github.pagehelper.PageHelper;
import com.ruoyi.common.annotation.RequiresLicense;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.domain.response.ActivationResponse;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.utils.EnvironmentFingerprintUtil;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.sign.SignatureUtil;
import com.ruoyi.system.domain.SysLicense;
import com.ruoyi.common.core.domain.request.ActivationRequest;
import com.ruoyi.system.domain.dto.SysLicenseDTO;
import com.ruoyi.system.service.impl.SysLicenseServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.*;

@Slf4j
@RestController
@RequestMapping("/api")
public class LicenseController extends BaseController {

    @Autowired
    private SysLicenseServiceImpl licenseService;

    @Autowired
    private EnvironmentFingerprintUtil environmentFingerprintUtil;

    @RequiresLicense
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
     * 后台手动生成激活码 (管理端调用)
     */
    @RequiresLicense
    @PreAuthorize("@ss.hasPermi('system:license:generate')")
    @PostMapping("/generate")
    public R<String> generate(@RequestBody SysLicense sysLicense) {
        try {

            SysLicense generated = licenseService.generateAndSaveLicense(
                    sysLicense.getActivationExpiryDate(),
                    sysLicense.getDurationDays(),
                    sysLicense.getMaxDownloads(),
                    sysLicense.getRemark());

            return R.ok(generated.getCodeData(), "生成成功"); // 返回给后台管理员发给客户
        } catch (Exception e) {
            log.error("生成失败", e);
            return R.fail("生成失败：" + e.getMessage());
        }
    }

    @PostMapping("/activate")
    public R<String> activate(@RequestBody ActivationRequest request) {
        try {
            R<SysLicense> verifyResult = licenseService.validateAndProcess(request.getActivationCode());
            if (verifyResult.getCode() != 200) {
                return R.fail(verifyResult.getMsg());
            }

            SysLicense license = verifyResult.getData();
            String currentDeviceId = environmentFingerprintUtil.generateEnvironmentHash();

            // 计算有效期：支持在原有有效期上累加
            SysLicense activeToken = licenseService.findActiveLicenseByHardwareHash(currentDeviceId);
            Date baseDate = (activeToken != null && new Date().before(activeToken.getTokenExpiryDate()))
                    ? activeToken.getTokenExpiryDate() : new Date();

            Date tokenExpiry = licenseService.calculateTokenExpiry(baseDate, license.getDurationDays());

            // 更新激活信息并绑定机器码
            license.setBoundHardwareHash(currentDeviceId);
            license.setIsActive(1);
            license.setActivationDate(new Date());
            license.setTokenExpiryDate(tokenExpiry);
            licenseService.updateOrSaveLicense(license);

            // 生成加密令牌返给前端
            String encryptedToken = licenseService.generateEncryptedToken(currentDeviceId, tokenExpiry);

            return R.ok(encryptedToken, "激活成功！有效期至：" + new SimpleDateFormat("yyyy-MM-dd").format(tokenExpiry));
        } catch (Exception e) {
            return R.fail("激活处理异常");
        }
    }

    @PostMapping("/check_license")
    public R<Boolean> checkLicense() {
        try {
            // 使用后端生成的环境标识，不再依赖前端传递的 hardwareHash
            String environmentHash = environmentFingerprintUtil.generateEnvironmentHash();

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
                log.warn("环境 {} 尝试使用已被吊销的授权。", environmentFingerprintUtil.getSimpleEnvironmentId());
                return R.ok(false); // 即使没过期，状态为2也不允许通过
            }

            // b. 以数据库记录的 TokenExpiryDate 为准进行时效性检查
            Date dbExpiryDate = activeLicense.getTokenExpiryDate();
            if (new Date().after(dbExpiryDate)) {
                // 【重要】如果最有效的记录也过期了，则需要标记该记录为失效
                activeLicense.setIsActive(0); // 标记为过期/无效 (0)
                licenseService.updateOrSaveLicense(activeLicense);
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
    public R<String> refreshToken() {
        try {
            // 使用后端生成的环境标识，不再依赖前端传递的 hardwareHash
            String environmentHash = environmentFingerprintUtil.generateEnvironmentHash();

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
    public R<ActivationResponse> getActivationDetail() {
        try {
            // 使用后端生成的环境标识，不再依赖前端传递的 hardwareHash
            String environmentHash = environmentFingerprintUtil.generateEnvironmentHash();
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
    public R<Void> consumeDownload() {
        // 使用后端生成的环境标识，不再依赖前端传递的 hardwareHash
        String environmentHash = environmentFingerprintUtil.generateEnvironmentHash();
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
    @RequiresLicense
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
    @RequiresLicense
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

    @RequiresLicense
    @PutMapping("/updateRemark")
    public R<Void> updateRemark(@RequestBody SysLicense sysLicense) {
        if (sysLicense.getId() == null) return R.fail("ID不能为空");
        try {
            licenseService.updateOrSaveLicense(sysLicense);
            return R.ok();
        } catch (Exception e) {
            return R.fail("修改失败：" + e.getMessage());
        }
    }



}