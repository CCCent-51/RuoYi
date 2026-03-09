package com.ruoyi.system.service;

import com.ruoyi.common.core.domain.model.TokenInfo;
import com.ruoyi.system.domain.SysUserOnline;

/**
 * 在线用户 服务层
 * 
 * @author ruoyi
 */
public interface ISysUserOnlineService
{
    /**
     * 通过登录地址查询信息
     * 
     * @param ipaddr 登录地址
     * @param tokenInfo 用户信息
     * @return 在线用户信息
     */
    public SysUserOnline selectOnlineByIpaddr(String ipaddr, TokenInfo tokenInfo);

    /**
     * 通过用户名称查询信息
     * 
     * @param userName 用户名称
     * @param tokenInfo 用户信息
     * @return 在线用户信息
     */
    public SysUserOnline selectOnlineByUserName(String userName, TokenInfo tokenInfo);

    /**
     * 通过登录地址/用户名称查询信息
     * 
     * @param ipaddr 登录地址
     * @param userName 用户名称
     * @param tokenInfo 用户信息
     * @return 在线用户信息
     */
    public SysUserOnline selectOnlineByInfo(String ipaddr, String userName, TokenInfo tokenInfo);

    /**
     * 设置在线用户信息
     *
     * @param tokenInfo 用户信息
     * @return 在线用户
     */
    public SysUserOnline loginUserToUserOnline(TokenInfo tokenInfo);
}
