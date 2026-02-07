package com.ruoyi.system.mapper;

import java.util.List;
import com.ruoyi.system.domain.QuickApp;

/**
 * 快应用列表Mapper接口
 * 
 * @author ruoyi
 * @date 2026-02-07
 */
public interface QuickAppMapper 
{
    /**
     * 查询快应用列表
     * 
     * @param appId 快应用列表主键
     * @return 快应用列表
     */
    public QuickApp selectQuickAppByAppId(Long appId);

    /**
     * 查询快应用列表列表
     * 
     * @param quickApp 快应用列表
     * @return 快应用列表集合
     */
    public List<QuickApp> selectQuickAppList(QuickApp quickApp);

    /**
     * 新增快应用列表
     * 
     * @param quickApp 快应用列表
     * @return 结果
     */
    public int insertQuickApp(QuickApp quickApp);

    /**
     * 修改快应用列表
     * 
     * @param quickApp 快应用列表
     * @return 结果
     */
    public int updateQuickApp(QuickApp quickApp);

    /**
     * 删除快应用列表
     * 
     * @param appId 快应用列表主键
     * @return 结果
     */
    public int deleteQuickAppByAppId(Long appId);

    /**
     * 批量删除快应用列表
     * 
     * @param appIds 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteQuickAppByAppIds(Long[] appIds);

    /**
     * 根据包名查询应用
     * 
     * @param appBundle 包名
     * @return 结果
     */
    public QuickApp selectQuickAppByBundle(String appBundle);

    /**
     * 根据包名缩写查询应用
     *
     * @param appBundleShort 包名缩写
     * @return 结果
     */
    public QuickApp selectQuickAppByBundleShort(String appBundleShort);

    /**
     * 根据appId列表批量查询应用
     *
     * @param appIds appId列表
     * @return 快应用集合
     */
    public List<QuickApp> selectQuickAppByAppIds(List<Long> appIds);
}

