package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.system.domain.AdOrderConfig;
import com.ruoyi.system.domain.vo.AdSlotOrderVO;

/**
 * 广告顺序配置Service接口
 * 
 * @author ruoyi
 * @date 2025-01-01
 */
public interface IAdOrderConfigService
{
    /**
     * 查询广告顺序配置
     * 
     * @param id 主键ID
     * @return 广告顺序配置信息
     */
    AdOrderConfig selectAdOrderConfigById(Long id);

    /**
     * 查询广告顺序配置列表
     *
     * @param adOrderConfig 广告顺序配置
     * @return 广告顺序配置集合
     */
    List<AdOrderConfig> selectAdOrderConfigList(AdOrderConfig adOrderConfig);

    /**
     * 查询ID最小的有效广告顺序配置（用于开放接口）
     *
     * @return 广告顺序配置信息，如果不存在返回null
     */
    AdOrderConfig selectMinIdConfig();

    /**
     * 查询前3个ID最小的有效广告顺序配置（用于开放接口兜底逻辑）
     *
     * @return 广告顺序配置集合，最多返回3条记录
     */
    List<AdOrderConfig> selectTop3MinIdConfigs();

    /**
     * 新增广告顺序配置
     * 
     * @param adOrderConfig 广告顺序配置
     * @return 结果
     */
    int insertAdOrderConfig(AdOrderConfig adOrderConfig);

    /**
     * 修改广告顺序配置
     * 
     * @param adOrderConfig 广告顺序配置
     * @return 结果
     */
    int updateAdOrderConfig(AdOrderConfig adOrderConfig);

    /**
     * 批量删除广告顺序配置（软删除）
     * 
     * @param ids 需要删除的主键ID数组
     * @return 结果
     */
    int deleteAdOrderConfigByIds(Long[] ids);

    /**
     * 删除广告顺序配置信息（软删除）
     * 
     * @param id 主键ID
     * @return 结果
     */
    int deleteAdOrderConfigById(Long id);

    /**
     * C端查询广告顺序集成信息
     *
     * 说明：
     *  - 内部会自动选择ID最小的有效配置，并基于该配置下的层级与广告位信息
     *    生成已排好序的广告位列表。
     *  - 为保证性能，结果会缓存在本地（Caffeine），TTL约3分钟自动刷新。
     *  - 遵循“尽力返回”的原则，个别异常数据会被跳过，不影响整体返回。
     *
     * @return 已排好序的广告位配置顺序列表（可能为空列表，但不为null）
     */
    List<AdSlotOrderVO> getClientAdSlotOrderList();

    /**
     * C端查询广告顺序集成信息（基于快应用包名与匹配策略命中目标配置）
     *
     * @param appBundle 快应用包名
     * @param deliveryParams 投放参数
     * @return 已排好序的广告位配置顺序列表（可能为空列表，但不为null）
     */
    List<AdSlotOrderVO> getClientAdSlotOrderListByStrategy(String appBundle, com.ruoyi.system.domain.dto.DeliveryParamsInfo deliveryParams);
}

