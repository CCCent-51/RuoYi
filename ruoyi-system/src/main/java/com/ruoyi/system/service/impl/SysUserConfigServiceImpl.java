package com.ruoyi.system.service.impl;

import com.alibaba.fastjson2.JSONObject;
import com.alibaba.fastjson2.JSONWriter;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.system.domain.SysUserConfig;
import com.ruoyi.system.domain.dto.ConfigImportExportDTO;
import com.ruoyi.system.domain.dto.ConfigSubmitDTO;
import com.ruoyi.system.mapper.SysUserConfigMapper;
import com.ruoyi.system.service.ISysUserConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.URLEncoder;
import java.util.Date;

@Service
public class SysUserConfigServiceImpl implements ISysUserConfigService {

    @Autowired
    private SysUserConfigMapper sysUserConfigMapper;

    @Override
    public SysUserConfig getUserConfig(String username) {
        if (!StringUtils.hasText(username)) {
            throw new IllegalArgumentException("用户名不能为空");
        }
        return sysUserConfigMapper.selectByUsername(username);
    }

    @Override
    public boolean saveOrUpdateUserConfig(ConfigSubmitDTO dto) {
        if (dto == null ) {
            throw new IllegalArgumentException("配置数据不能为空");
        }
        // 封装实体
        LoginUser loginUser = SecurityUtils.getLoginUser();
        SysUserConfig config = new SysUserConfig();
        config.setUsername(loginUser.getUsername());
        config.setAntiRedConfig(dto.getAntiRedForm());
        config.setBackendConfig(dto.getBackendForm());
        config.setCardHeadConfig(dto.getCardHeadForm());
        config.setTgBackupConfig(dto.getTgForm());
        // 执行UPSERT（插入或更新）
        int affectRows = sysUserConfigMapper.upsertByUsername(config);
        return affectRows > 0;
    }

    @Override
    public void exportUserConfig(String username, HttpServletResponse response) throws IOException {
        // 1. 强制清空响应头，防止残留配置导致文件类型错乱
        response.reset();
        // 2. 获取用户配置
        SysUserConfig userConfig = this.getUserConfig(username);
        if (userConfig == null) {
            throw new RuntimeException("该用户暂无配置可导出");
        }
        // 3. 封装导出DTO
        ConfigImportExportDTO exportDTO = new ConfigImportExportDTO();
        exportDTO.setUsername(username);
        exportDTO.setVersion("1.0.0");
        exportDTO.setExportTime(new Date().toString());
        exportDTO.setAntiRedForm(JSONObject.parse(userConfig.getAntiRedConfig()));
        exportDTO.setBackendForm(JSONObject.parse(userConfig.getBackendConfig()));
        exportDTO.setCardHeadForm(JSONObject.parse(userConfig.getCardHeadConfig()));
        exportDTO.setTgForm(JSONObject.parse(userConfig.getTgBackupConfig()));

        // 4. 关键兜底：明确JSON类型，杜绝Excel流
        response.setCharacterEncoding("UTF-8");
        // 明确JSON MIME类型，固定写法
        response.setContentType("application/json;charset=UTF-8");
        response.setHeader("Access-Control-Expose-Headers", "Content-Disposition");
        String fileName = URLEncoder.encode(username + "_系统配置_" + System.currentTimeMillis() + ".json", "UTF-8");
        // 文件名必须加引号，兼容所有浏览器
        response.setHeader("Content-Disposition", "attachment;filename=\"" + fileName + "\"");
        // 禁止缓存，防止文件残留
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");

        // 5. 写入响应流（格式化JSON，确保内容正确）
        OutputStreamWriter writer = new OutputStreamWriter(response.getOutputStream(), "UTF-8");
        // 格式化+禁用循环引用检测，防止JSON序列化失败
        writer.write(JSONObject.toJSONString(exportDTO, JSONWriter.Feature.PrettyFormat, JSONWriter.Feature.ReferenceDetection));
        writer.flush();
        writer.close();
    }

    @Override
    public boolean importUserConfig(MultipartFile file) throws Exception {
        // 1. 校验文件
        if (file == null || file.isEmpty()) {
            throw new RuntimeException("请选择要导入的配置文件");
        }
        String originalFilename = file.getOriginalFilename();
        if (!originalFilename.endsWith(".json")) {
            throw new RuntimeException("仅支持JSON格式文件导入");
        }
        // 2. 读取文件内容
        BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream(), "UTF-8"));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            sb.append(line);
        }
        reader.close();
        // 3. 解析为导出DTO
        ConfigImportExportDTO importDTO = JSONObject.parseObject(sb.toString(), ConfigImportExportDTO.class);
        if (importDTO == null) {
            throw new RuntimeException("配置文件格式错误，无法解析");
        }
        // 4. 封装提交DTO（覆盖当前用户配置）
        ConfigSubmitDTO submitDTO = new ConfigSubmitDTO();
        LoginUser loginUser = SecurityUtils.getLoginUser();
        submitDTO.setUsername(loginUser.getUsername());
        submitDTO.setAntiRedForm(JSONObject.toJSONString(importDTO.getAntiRedForm()));
        submitDTO.setBackendForm(JSONObject.toJSONString(importDTO.getBackendForm()));
        submitDTO.setCardHeadForm(JSONObject.toJSONString(importDTO.getCardHeadForm()));
        submitDTO.setTgForm(JSONObject.toJSONString(importDTO.getTgForm()));
        // 5. 保存配置
        return this.saveOrUpdateUserConfig(submitDTO);
    }
}