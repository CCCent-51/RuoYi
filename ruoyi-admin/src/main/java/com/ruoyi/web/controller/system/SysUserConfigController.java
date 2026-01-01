package com.ruoyi.web.controller.system;

import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.utils.Result;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.system.domain.dto.ConfigSubmitDTO;
import com.ruoyi.system.domain.vo.SysUserConfigVO;
import com.ruoyi.system.service.ISysUserConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/system/config")
@CrossOrigin
public class SysUserConfigController {

    @Autowired
    private ISysUserConfigService sysUserConfigService;

    /**
     * 获取用户配置
     * @return 配置聚合VO
     */
    @PostMapping("/get")
    public Result<SysUserConfigVO> getUserConfig() {
        try {
            LoginUser loginUser = SecurityUtils.getLoginUser();
            SysUserConfigVO userConfig = sysUserConfigService.getUserConfig(loginUser.getUsername());
            return Result.OK(userConfig);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.FAIL("查询失败：" + e.getMessage());
        }
    }

    /**
     * 保存用户配置
     * @param dto 配置提交DTO
     * @return 保存结果
     */
    @PostMapping("/save")
    public ResponseEntity<Map<String, Object>> saveUserConfig(@RequestBody ConfigSubmitDTO dto) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = sysUserConfigService.saveOrUpdateUserConfig(dto);
            result.put("code", success ? 200 : 500);
            result.put("msg", success ? "保存成功" : "保存失败");
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "保存失败：" + e.getMessage());
        }
        return ResponseEntity.ok(result);
    }

    /**
     * 导出用户配置
     * @param response 响应对象
     * @throws IOException 异常
     */
    @GetMapping("/export")
    public void exportUserConfig(HttpServletResponse response) throws IOException {
        // 暴露响应头，支持跨域下载
        response.setHeader("Access-Control-Expose-Headers", "Content-Disposition");
        LoginUser loginUser = SecurityUtils.getLoginUser();
        sysUserConfigService.exportUserConfig(loginUser.getUsername(), response);
    }

    /**
     * 导入用户配置
     * @param file 配置文件
     * @return 导入结果
     */
    @PostMapping("/import")
    public Result<?> importUserConfig(@RequestParam MultipartFile file) {
        try {
            boolean success = sysUserConfigService.importUserConfig(file);
            return success ? Result.ok("导入成功") : Result.error("导入配置失败");
        } catch (Exception e) {
            return Result.error("导入配置失败：" + e.getMessage());
        }
    }
}