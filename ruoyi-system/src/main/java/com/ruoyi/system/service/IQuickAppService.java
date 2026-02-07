package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.system.domain.QuickApp;

/**
 * 快应用列表Service接口
 * 
 * @author ruoyi
 * @date 2026-02-07
 */
public interface IQuickAppService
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
     * 校验包名是否存在
     *
     * @param appBundle 包名
     * @param excludeAppId 排除的主键
     * @return 是否存在
     */
    public boolean checkBundleExists(String appBundle, Long excludeAppId);

    /**
     * 校验包名缩写是否存在
     *
     * @param appBundleShort 包名缩写
     * @param excludeAppId 排除的主键
     * @return 是否存在
     */
    public boolean checkBundleShortExists(String appBundleShort, Long excludeAppId);
}

