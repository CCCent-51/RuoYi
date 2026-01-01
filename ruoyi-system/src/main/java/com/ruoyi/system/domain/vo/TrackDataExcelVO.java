package com.ruoyi.system.domain.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.fastjson2.JSON;
import com.ruoyi.system.domain.dto.StepDTO;
import com.ruoyi.system.domain.dto.StepRawDTO;
import com.ruoyi.system.domain.dto.TrackDataDTO;
import lombok.Data;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Data
public class TrackDataExcelVO {
    @ExcelProperty(value = "会话ID")
    private String sessionId;

    @ExcelProperty(value = "域名")
    private String domain;

    @ExcelProperty(value = "访问IP")
    private String ip;

    @ExcelProperty(value = "会话创建时间")
    private String createTime;

    @ExcelProperty(value = "最后活跃页面")
    private String lastActivePage;

    @ExcelProperty(value = "用户代理")
    private String userAgent;

    @ExcelProperty(value = "最后操作人")
    private String lastOperator;

    @ExcelProperty(value = "页面步骤（结构化数据）")
    private String steps;

    @ExcelProperty(value = "原始页面步骤")
    private String stepsRaw;

    @ExcelProperty(value = "业务汇总信息")
    private String businessPreview;

    /**
     * 从TrackDataDTO转换为ExcelVO（处理复杂字段）
     */
    public static TrackDataExcelVO fromDTO(TrackDataDTO dto) {
        if (dto == null) {
            return null;
        }
        TrackDataExcelVO vo = new TrackDataExcelVO();
        // 基础字段赋值
        vo.setSessionId(dto.getSessionId());
        vo.setDomain(dto.getDomain());
        vo.setIp(dto.getIp());
        vo.setCreateTime(dto.getCreateTime());
        vo.setLastActivePage(dto.getLastActivePage());
        vo.setUserAgent(dto.getUserAgent());
        vo.setLastOperator(dto.getLastOperator());

        // 1. List<StepDTO> → JSON字符串
        List<StepDTO> stepList = dto.getSteps();
        vo.setSteps(stepList == null ? "" : JSON.toJSONString(stepList));

        // 2. List<StepRawDTO> → JSON字符串
        List<StepRawDTO> stepRawList = dto.getStepsRaw();
        vo.setStepsRaw(stepRawList == null ? "" : JSON.toJSONString(stepRawList));

        // 3. Map<String, String> → 两种格式可选（二选一）
        Map<String, String> businessMap = dto.getBusinessPreview();
        if (businessMap == null || businessMap.isEmpty()) {
            vo.setBusinessPreview("");
        } else {
            // 方式1：JSON字符串（便于后续导入解析）
//            vo.setBusinessPreview(JSON.toJSONString(businessMap));
            // 方式2：自定义键值对拼接（更易阅读，如：key1:value1;key2:value2）
            String businessStr = businessMap.entrySet().stream()
                    .map(entry -> entry.getKey() + ":" + entry.getValue())
                    .collect(Collectors.joining(";"));
            vo.setBusinessPreview(businessStr);
        }
        return vo;
    }
}