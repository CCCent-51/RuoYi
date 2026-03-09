package com.ruoyi.system.service.impl;

import com.ruoyi.common.core.domain.model.TokenInfo;
import org.springframework.stereotype.Service;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.system.domain.SysUserOnline;
import com.ruoyi.system.service.ISysUserOnlineService;

/**
 * 在线用户 服务层处理
 * 
 * @author ruoyi
 */
@Service
public class SysUserOnlineServiceImpl implements ISysUserOnlineService
{
    /**
     * 通过登录地址查询信息
     * 
     * @param ipaddr 登录地址
     * @param tokenInfo 用户信息
     * @return 在线用户信息
     */
    @Override
    public SysUserOnline selectOnlineByIpaddr(String ipaddr, TokenInfo tokenInfo)
    {
        if (StringUtils.equals(ipaddr, tokenInfo.getIpaddr()))
        {
            return loginUserToUserOnline(tokenInfo);
        }
        return null;
    }

    /**
     * 通过用户名称查询信息
     * 
     * @param userName 用户名称
     * @param tokenInfo 用户信息
     * @return 在线用户信息
     */
    @Override
    public SysUserOnline selectOnlineByUserName(String userName, TokenInfo tokenInfo)
    {
        if (StringUtils.equals(userName, tokenInfo.getUsername()))
        {
            return loginUserToUserOnline(tokenInfo);
        }
        return null;
    }

    /**
     * 通过登录地址/用户名称查询信息
     * 
     * @param ipaddr 登录地址
     * @param userName 用户名称
     * @param tokenInfo 用户信息
     * @return 在线用户信息
     */
    @Override
    public SysUserOnline selectOnlineByInfo(String ipaddr, String userName, TokenInfo tokenInfo)
    {
        if (StringUtils.equals(ipaddr, tokenInfo.getIpaddr()) && StringUtils.equals(userName, tokenInfo.getUsername()))
        {
            return loginUserToUserOnline(tokenInfo);
        }
        return null;
    }

    /**
     * 设置在线用户信息
     * 
     * @param tokenInfo 用户信息
     * @return 在线用户
     */
    @Override
    public SysUserOnline loginUserToUserOnline(TokenInfo tokenInfo)
    {
        if (StringUtils.isNull(tokenInfo))
        {
            return null;
        }
        SysUserOnline sysUserOnline = new SysUserOnline();
        sysUserOnline.setTokenId(tokenInfo.getToken());
        sysUserOnline.setUserName(tokenInfo.getUsername());
        sysUserOnline.setIpaddr(tokenInfo.getIpaddr());
        sysUserOnline.setLoginLocation(tokenInfo.getLoginLocation());
        sysUserOnline.setBrowser(tokenInfo.getBrowser());
        sysUserOnline.setOs(tokenInfo.getOs());
        sysUserOnline.setLoginTime(tokenInfo.getLoginTime());
        return sysUserOnline;
    }
}
