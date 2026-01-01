package com.ruoyi.system.service.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.alibaba.fastjson2.JSONWriter;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.system.domain.SysUserConfigMain;
import com.ruoyi.system.domain.SysUserConfigItem;
import com.ruoyi.system.domain.dto.ConfigImportExportDTO;
import com.ruoyi.system.domain.dto.ConfigSubmitDTO;
import com.ruoyi.system.domain.vo.SysUserConfigVO;
import com.ruoyi.system.mapper.SysUserConfigMainMapper;
import com.ruoyi.system.mapper.SysUserConfigItemMapper;
import com.ruoyi.system.service.ISysUserConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.URLEncoder;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class SysUserConfigServiceImpl implements ISysUserConfigService {

    @Autowired
    private SysUserConfigMainMapper configMainMapper;

    @Autowired
    private SysUserConfigItemMapper configItemMapper;

    // 配置类型常量
    private static final String CONFIG_TYPE_ANTI_RED = "anti_red";
    private static final String CONFIG_TYPE_BACKEND = "backend";
    private static final String CONFIG_TYPE_CARD_HEAD = "card_head";
    private static final String CONFIG_TYPE_TG_BACKUP = "tg_backup";

    @Override
    public SysUserConfigVO getUserConfig(String username) {
        if (!StringUtils.hasText(username)) {
            throw new IllegalArgumentException("用户名不能为空");
        }

        SysUserConfigVO configVO = new SysUserConfigVO();
        // 1. 查询该用户所有主表记录
        List<SysUserConfigMain> mainList = configMainMapper.selectListByUsername(username);
        if (CollectionUtils.isEmpty(mainList)) {
            return configVO; // 返回空VO，前端使用默认配置
        }

        // 2. 遍历主表，查询对应明细表，封装为Map
        for (SysUserConfigMain main : mainList) {
            Long mainId = main.getId();
            String configType = main.getConfigType();
            // 先校验主表ID和配置类型非空（额外防护）
            if (mainId == null || !StringUtils.hasText(configType)) {
                continue; // 跳过无效的主表记录
            }

            // 查询明细表
            List<SysUserConfigItem> itemList = configItemMapper.selectListByConfigMainId(mainId);

            // 优化核心：解决所有空指针风险，流式编程增加空值过滤
            Map<String, Object> configMap = Optional.ofNullable(itemList)
                    // 若itemList为null，转为空流，避免.stream()空指针
                    .orElse(Collections.emptyList())
                    .stream()
                    // 过滤掉item为null的元素
                    .filter(Objects::nonNull)
                    // 过滤掉configKey为null的元素（避免toMap键为空）
                    .filter(item -> StringUtils.hasText(item.getConfigKey()))
                    // 转换为键值对（Collectors.toMap的安全写法）
                    .collect(Collectors.toMap(
                            SysUserConfigItem::getConfigKey, // key：配置键（已过滤非空）
                            item -> {
                                // 处理配置值：兼容null、JSON格式、普通字符串
                                String configValue = item.getConfigValue();
                                // 若配置值为null，返回空字符串（或根据业务返回null，这里推荐非空）
                                if (!StringUtils.hasText(configValue)) {
                                    return "";
                                }
                                // 尝试解析JSON，兼容复杂类型
                                try {
                                    return JSON.parse(configValue);
                                } catch (Exception e) {
                                    // 解析失败时，直接返回原始字符串（避免异常扩散）
                                    return configValue;
                                }
                            },
                            (k1, k2) -> k2, // 重复键取后者（保持原有逻辑）
                            HashMap::new // 指定Map实现类，避免默认的LinkedHashMap（可选，增强可控性）
                    ));

            // 按配置类型赋值
            switch (configType) {
                case CONFIG_TYPE_ANTI_RED:
                    configVO.setAntiRedConfig(configMap);
                    break;
                case CONFIG_TYPE_BACKEND:
                    configVO.setBackendConfig(configMap);
                    break;
                case CONFIG_TYPE_CARD_HEAD:
                    configVO.setCardHeadConfig(configMap);
                    break;
                case CONFIG_TYPE_TG_BACKUP:
                    configVO.setTgBackupConfig(configMap);
                    break;
                default:
                    break;
            }
        }

        return configVO;
    }

    @Override
    @Transactional(rollbackFor = Exception.class) // 事务保证：主表+明细表同时操作
    public boolean saveOrUpdateUserConfig(ConfigSubmitDTO dto) {
        if (dto == null) {
            throw new IllegalArgumentException("配置数据不能为空");
        }

        LoginUser loginUser = SecurityUtils.getLoginUser();
        String username = loginUser.getUsername();

        // 1. 处理防红安全配置
        this.saveOrUpdateConfigItem(username, CONFIG_TYPE_ANTI_RED, dto.getAntiRedConfig());
        // 2. 处理核心业务模式配置
        this.saveOrUpdateConfigItem(username, CONFIG_TYPE_BACKEND, dto.getBackendConfig());
        // 3. 处理卡头识别策略配置
        this.saveOrUpdateConfigItem(username, CONFIG_TYPE_CARD_HEAD, dto.getCardHeadConfig());
        // 4. 处理TG通知链路配置
        this.saveOrUpdateConfigItem(username, CONFIG_TYPE_TG_BACKUP, dto.getTgBackupConfig());

        return true;
    }

    /**
     * 保存/更新单个类型的配置（主表+明细表）
     * @param username 用户名
     * @param configType 配置类型
     * @param configJson 配置JSON字符串
     */
    private void saveOrUpdateConfigItem(String username, String configType, String configJson) {
        // 1. 新增/更新主表
        SysUserConfigMain main = new SysUserConfigMain();
        main.setUsername(username);
        main.setConfigType(configType);
        configMainMapper.upsertByUsernameAndType(main);

        // 2. 查询主表ID
        SysUserConfigMain dbMain = configMainMapper.selectByUsernameAndType(username, configType);
        if (dbMain == null) {
            throw new RuntimeException("配置主表插入失败，无法获取主表ID");
        }
        Long mainId = dbMain.getId();

        // 3. 删除该主表下原有配置项
        configItemMapper.deleteByConfigMainId(mainId);

        // 4. 解析JSON，批量插入新配置项
        if (StringUtils.hasText(configJson)) {
            JSONObject configObj = JSON.parseObject(configJson);
            List<SysUserConfigItem> itemList = new ArrayList<>();

            for (String key : configObj.keySet()) {
                Object value = configObj.get(key);
                SysUserConfigItem item = new SysUserConfigItem();
                item.setConfigMainId(mainId);
                item.setConfigKey(key);
                // 复杂对象转为JSON字符串存储，简单类型直接存储
                item.setConfigValue(value instanceof Map
                        ? JSON.toJSONString(value, JSONWriter.Feature.PrettyFormat)
                        : String.valueOf(value));
                itemList.add(item);
            }

            // 批量插入
            if (!CollectionUtils.isEmpty(itemList)) {
                configItemMapper.batchInsert(itemList);
            }
        }
    }

    @Override
    public void exportUserConfig(String username, HttpServletResponse response) throws IOException {
        // 1. 重置响应头
        response.reset();
        // 2. 获取用户聚合配置
        SysUserConfigVO configVO = this.getUserConfig(username);
        if (configVO == null) {
            throw new RuntimeException("该用户暂无配置可导出");
        }

        // 3. 封装导出DTO
        ConfigImportExportDTO exportDTO = new ConfigImportExportDTO();
        exportDTO.setUsername(username);
        exportDTO.setVersion("1.0.0");
        exportDTO.setExportTime(new Date().toString());
        exportDTO.setAntiRedConfig(configVO.getAntiRedConfig());
        exportDTO.setBackendConfig(configVO.getBackendConfig());
        exportDTO.setCardHeadConfig(configVO.getCardHeadConfig());
        exportDTO.setTgBackupConfig(configVO.getTgBackupConfig());

        // 4. 设置响应头
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");
        response.setHeader("Access-Control-Expose-Headers", "Content-Disposition");
        String fileName = URLEncoder.encode(username + "_系统配置_" + System.currentTimeMillis() + ".json", "UTF-8");
        response.setHeader("Content-Disposition", "attachment;filename=\"" + fileName + "\"");
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");

        // 5. 写入响应流
        OutputStreamWriter writer = new OutputStreamWriter(response.getOutputStream(), "UTF-8");
        writer.write(JSON.toJSONString(exportDTO, JSONWriter.Feature.PrettyFormat, JSONWriter.Feature.ReferenceDetection));
        writer.flush();
        writer.close();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean importUserConfig(MultipartFile file) throws Exception {
        // 1. 校验文件
        if (file == null || file.isEmpty()) {
            throw new RuntimeException("请选择要导入的配置文件");
        }
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !originalFilename.endsWith(".json")) {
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

        // 3. 解析导出DTO
        ConfigImportExportDTO importDTO = JSON.parseObject(sb.toString(), ConfigImportExportDTO.class);
        if (importDTO == null) {
            throw new RuntimeException("配置文件格式错误，无法解析");
        }

        // 4. 封装提交DTO
        ConfigSubmitDTO submitDTO = new ConfigSubmitDTO();
        submitDTO.setAntiRedConfig(JSON.toJSONString(importDTO.getAntiRedConfig()));
        submitDTO.setBackendConfig(JSON.toJSONString(importDTO.getBackendConfig()));
        submitDTO.setCardHeadConfig(JSON.toJSONString(importDTO.getCardHeadConfig()));
        submitDTO.setTgBackupConfig(JSON.toJSONString(importDTO.getTgBackupConfig()));

        // 5. 保存配置
        return this.saveOrUpdateUserConfig(submitDTO);
    }
}