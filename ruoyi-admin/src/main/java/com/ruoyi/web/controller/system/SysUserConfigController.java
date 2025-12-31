package com.ruoyi.web.controller.system;

import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.utils.Result;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.system.domain.SysUserConfig;
import com.ruoyi.system.domain.dto.ConfigSubmitDTO;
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
@CrossOrigin // 跨域支持（前端本地调试用，生产环境可配置Nginx跨域）
public class SysUserConfigController {

    @Autowired
    private ISysUserConfigService sysUserConfigService;

    /**
     * 获取用户配置
     * @return 配置数据
     */
    @PostMapping("/get")
    public ResponseEntity<Map<String, Object>> getUserConfig() {
        Map<String, Object> result = new HashMap<>();
        try {
            LoginUser loginUser = SecurityUtils.getLoginUser();
            SysUserConfig userConfig = sysUserConfigService.getUserConfig(loginUser.getUsername());
            result.put("code", 200);
            result.put("msg", "查询成功");
            result.put("data", userConfig);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "查询失败：" + e.getMessage());
            result.put("data", null);
        }
        return ResponseEntity.ok(result);
    }

    /**
     * 保存用户配置
     * @param dto 配置DTO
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

    @GetMapping("/export")
    public void exportUserConfig(HttpServletResponse response) throws IOException {
        // 新增：允许前端获取Content-Disposition响应头（跨域场景下必需）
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
    public Result importUserConfig(@RequestParam MultipartFile file) {
        try {
            boolean success = sysUserConfigService.importUserConfig(file);
            return success ? Result.ok("导入成功"): Result.error("导入配置失败");
        } catch (Exception e) {
            return Result.error("导入配置失败");
        }

    }
}