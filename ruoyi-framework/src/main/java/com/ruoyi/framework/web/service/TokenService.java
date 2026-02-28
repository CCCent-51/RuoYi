package com.ruoyi.framework.web.service;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import javax.servlet.http.HttpServletRequest;

import com.ruoyi.common.constant.CacheConstants;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.system.service.ISysUserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import com.ruoyi.common.constant.Constants;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.core.domain.model.TokenInfo;
import com.ruoyi.common.core.redis.RedisCache;
import com.ruoyi.common.utils.ServletUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.http.UserAgentUtils;
import com.ruoyi.common.utils.ip.AddressUtils;
import com.ruoyi.common.utils.ip.IpUtils;
import com.ruoyi.common.utils.uuid.IdUtils;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;

/**
 * token验证处理
 * 
 * @author ruoyi
 */
@Component
public class TokenService
{
    private static final Logger log = LoggerFactory.getLogger(TokenService.class);

    // 令牌自定义标识
    @Value("${token.header}")
    private String header;

    // 令牌秘钥
    @Value("${token.secret}")
    private String secret;

    // 令牌有效期（默认30分钟）
    @Value("${token.expireTime}")
    private int expireTime;

    protected static final long MILLIS_SECOND = 1000;

    protected static final long MILLIS_MINUTE = 60 * MILLIS_SECOND;

    private static final Long MILLIS_MINUTE_TWENTY = 20 * 60 * 1000L;

    @Autowired
    private RedisCache redisCache;

    @Autowired
    private ISysUserService userService;

    @Autowired
    private SysPermissionService permissionService;

    /**
     * 获取用户身份信息
     * 
     * @return 用户信息
     */
    public LoginUser getLoginUser(HttpServletRequest request)
    {
        // 获取请求携带的令牌
        String token = getToken(request);
        if (StringUtils.isNotEmpty(token))
        {
            try
            {
                Claims claims = parseToken(token);
                // 解析对应的权限以及用户信息
                String uuid = (String) claims.get(Constants.LOGIN_USER_KEY);
                String tokenKey = getTokenKey(uuid);
                
                // 从token缓存中获取登录信息
                TokenInfo tokenInfo = redisCache.getCacheObject(tokenKey);
                if (tokenInfo == null) {
                    return null;
                }
                
                // 从用户权限缓存中获取权限信息
                String username = tokenInfo.getUsername();
                LoginUser user = getUser(username);
                user.setTokenInfo(tokenInfo);
                
                return user;
            }
            catch (Exception e)
            {
                log.error("获取用户信息异常'{}'", e.getMessage());
            }
        }
        return null;
    }

    /**
     * 加载用户权限信息
     * 
     * @param username 用户名
     * @return 用户权限信息
     */
    private LoginUser getUser(String username) {

        String permissionKey = getUserPermissionKey(username);
        LoginUser user = redisCache.getCacheObject(permissionKey);

        // 如果权限缓存不存在，重新加载
        if (user == null) {
            user = refreshUserPermissionCache(username);
        }
        return user;
    }

    public LoginUser refreshUserPermissionCache(String username) {
        LoginUser loginUser = null;
        try {
            String permissionKey = getUserPermissionKey(username);
            SysUser user = userService.selectUserByUserName(username);
            loginUser = new LoginUser(user.getUserId(), user.getDeptId(), user, permissionService.getMenuPermission(user));
            redisCache.setCacheObject(permissionKey, loginUser, expireTime, TimeUnit.MINUTES);
        } catch (Exception e) {
            log.error("刷新用户权限缓存异常'{}'", e.getMessage());
        }
        return loginUser;
    }

    /**
     * 获取用户权限缓存键
     * 
     * @param username 用户名
     * @return 缓存键
     */
    private String getUserPermissionKey(String username) {
        return CacheConstants.USER_PERMISSION_KEY + username;
    }

    /**
     * 清除用户权限缓存
     * 
     * @param username 用户名
     */
    public void clearUserPermissionCache(String username) {
        try {
            String permissionKey = getUserPermissionKey(username);
            redisCache.deleteObject(permissionKey);
            log.info("清除用户权限缓存成功，用户名: {}", username);
        } catch (Exception e) {
            log.error("清除用户权限缓存异常'{}'", e.getMessage());
        }
    }

    /**
     * 删除用户身份信息
     */
    public void delLoginUser(String token)
    {
        if (StringUtils.isNotEmpty(token))
        {
            String userKey = getTokenKey(token);
            redisCache.deleteObject(userKey);
        }
    }

    /**
     * 创建令牌
     * 
     * @param loginUser 用户信息
     * @return 令牌
     */
    public String createToken(LoginUser loginUser)
    {
        String token = IdUtils.fastUUID();
        TokenInfo tokenInfo = new TokenInfo();
        tokenInfo.setToken(token);
        tokenInfo.setUsername(loginUser.getUsername());
        setUserAgent(tokenInfo);
        refreshToken(tokenInfo);

        String permissionKey = getUserPermissionKey(loginUser.getUsername());
        redisCache.setCacheObject(permissionKey, loginUser, expireTime, TimeUnit.MINUTES);

        Map<String, Object> claims = new HashMap<>();
        claims.put(Constants.LOGIN_USER_KEY, token);
        claims.put(Constants.JWT_USERNAME, loginUser.getUsername());
        return createToken(claims);
    }

    /**
     * 验证令牌有效期，相差不足20分钟，自动刷新缓存
     *
     * @return 令牌
     */
    public void verifyToken(TokenInfo tokenInfo)
    {
        long expireTime = tokenInfo.getExpireTime();
        long currentTime = System.currentTimeMillis();
        if (expireTime - currentTime <= MILLIS_MINUTE_TWENTY)
        {
            refreshToken(tokenInfo);
        }
    }

    /**
     * 刷新令牌有效期
     *
     */
    public void refreshToken(TokenInfo tokenInfo)
    {
        tokenInfo.setLoginTime(System.currentTimeMillis());
        tokenInfo.setExpireTime(tokenInfo.getLoginTime() + expireTime * MILLIS_MINUTE);
        
        // 缓存token信息
        String tokenKey = getTokenKey(tokenInfo.getToken());
        redisCache.setCacheObject(tokenKey, tokenInfo, expireTime, TimeUnit.MINUTES);
    }

    /**
     * 设置用户代理信息
     *
     */
    public void setUserAgent(TokenInfo tokenInfo)
    {
        try {
            String userAgent = ServletUtils.getRequest().getHeader("User-Agent");
            String ip = IpUtils.getIpAddr();
            tokenInfo.setIpaddr(ip);
            tokenInfo.setLoginLocation(AddressUtils.getRealAddressByIP(ip));
            tokenInfo.setBrowser(UserAgentUtils.getBrowser(userAgent));
            tokenInfo.setOs(UserAgentUtils.getOperatingSystem(userAgent));
        } catch (Exception e) {
            // 如果获取请求信息失败，使用默认值
            tokenInfo.setIpaddr("127.0.0.1");
            tokenInfo.setLoginLocation("本地");
            tokenInfo.setBrowser("Unknown");
            tokenInfo.setOs("Unknown");
        }
    }

    /**
     * 从数据声明生成令牌
     *
     * @param claims 数据声明
     * @return 令牌
     */
    private String createToken(Map<String, Object> claims)
    {
        String token = Jwts.builder()
                .setClaims(claims)
                .signWith(SignatureAlgorithm.HS512, secret).compact();
        return token;
    }

    /**
     * 从令牌中获取数据声明
     *
     * @param token 令牌
     * @return 数据声明
     */
    private Claims parseToken(String token)
    {
        return Jwts.parser()
                .setSigningKey(secret)
                .parseClaimsJws(token)
                .getBody();
    }

    /**
     * 获取请求token
     *
     * @param request
     * @return token
     */
    private String getToken(HttpServletRequest request)
    {
        String token = request.getHeader(header);
        if (StringUtils.isNotEmpty(token) && token.startsWith(Constants.TOKEN_PREFIX))
        {
            token = token.replace(Constants.TOKEN_PREFIX, "");
        }
        return token;
    }

    private String getTokenKey(String uuid)
    {
        return CacheConstants.LOGIN_TOKEN_KEY + uuid;
    }
}
