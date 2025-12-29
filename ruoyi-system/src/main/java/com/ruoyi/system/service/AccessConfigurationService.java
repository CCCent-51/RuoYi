package com.ruoyi.system.service;

import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.ruoyi.common.utils.Result;
import com.ruoyi.system.domain.AccessConfiguration;
import com.ruoyi.system.domain.dto.AccessConfigAddDTO;
import com.ruoyi.system.domain.dto.AccessConfigQueryDTO;
import com.ruoyi.system.domain.vo.AccessConfigVO;

import java.util.List;

public interface AccessConfigurationService {

    void checkIntercept(JSONObject payload, String domainName, String ip) throws Exception;

    Result<?> addConfig(AccessConfigAddDTO accessConfigAddDTO);

    /**
     * 分页查询域名配置列表（含子表数据）
     * @param queryDTO 查询条件+分页参数
     * @return 分页结果（含VO列表）
     */
    IPage<AccessConfigVO> listConfig(AccessConfigQueryDTO queryDTO);

    /**
     * 根据ID查询域名配置（含子表数据）
     * @param id 配置ID
     * @return 配置VO（含子表）
     */
    AccessConfigVO getConfigById(Long id);

    /**
     * 编辑域名配置（主表+3张子表：先删后增）
     * @param addDTO 编辑DTO（复用新增DTO，含ID）
     * @return 操作结果
     */
    boolean editConfig(AccessConfigAddDTO addDTO);

    /**
     * 根据ID删除域名配置（主表+3张子表：级联删除）
     * @param id 配置ID
     * @return 操作结果
     */
    boolean deleteConfig(Long id);

    /**
     * 批量删除域名配置（主表+3张子表：批量级联删除）
     * @param ids 配置ID列表
     * @return 操作结果
     */
    boolean batchDeleteConfig(List<Long> ids);

    /**
     * 更新域名配置状态（启用/禁用）
     * @param id 配置ID
     * @param status 目标状态（1=启用，0=禁用）
     * @return 操作结果
     */
    boolean updateConfigStatus(Long id, Integer status);
}
