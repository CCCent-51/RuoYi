package com.ruoyi.system.service.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.TypeReference;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.ruoyi.system.domain.vo.CapturedDataVO;
import com.ruoyi.system.mapper.CapturedDataMapper;
import com.ruoyi.system.service.CapturedDataService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
@RequiredArgsConstructor
public class CapturedDataServiceImpl implements CapturedDataService {

    private final CapturedDataMapper capturedDataMapper;

    @Override
    public Map<String, Object> selectPageList(int page, int size, Integer assetId, String account) {
        PageHelper.startPage(page, size);
        List<CapturedDataVO> list = capturedDataMapper.selectCapturedList(assetId, account);
        
        // 处理每行数据的 JSON 负载
        list.forEach(vo -> {
            String rawJson = capturedDataMapper.selectPayloadById(vo.getId());
            if (rawJson != null) {
                vo.setPayloadMap(JSON.parseObject(rawJson, new TypeReference<Map<String, Object>>(){}));
            }
        });

        PageInfo<CapturedDataVO> pageInfo = new PageInfo<>(list);
        Map<String, Object> res = new HashMap<>();
        res.put("rows", pageInfo.getList());
        res.put("total", pageInfo.getTotal());
        return res;
    }

    @Override
    public CapturedDataVO selectById(Integer id) {
        // 1. 从数据库获取详情 VO
        CapturedDataVO detail = capturedDataMapper.selectDetailById(id);

        if (detail != null && detail.getPayload() != null) {
            // 2. 将字符串形式的 payload 转换为 Map，方便前端直接使用
            // 这里建议在 VO 中增加一个 String payload 字段用于接收数据库原始值
            try {
                Map<String, Object> map = JSON.parseObject(
                        detail.getPayload(),
                        new TypeReference<Map<String, Object>>(){}
                );
                detail.setPayloadMap(map);
            } catch (Exception e) {
                // 防止 JSON 格式异常导致接口报错
                log.error("JSON 解析失败: {}", e.getMessage());
            }
        }

        // 3. 顺便标记为已读（业务逻辑优化）
        if (detail != null && detail.getIsRead() == 0) {
            capturedDataMapper.updateReadStatus(id);
        }

        return detail;
    }

    @Override
    public boolean updateReadStatus(Integer id) {
        return capturedDataMapper.updateReadStatus(id) > 0;
    }

    @Override
    public boolean deleteBatch(Integer[] ids) {
        return capturedDataMapper.deleteBatch(ids) > 0;
    }
}