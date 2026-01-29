package com.ruoyi.system.service.impl;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.common.annotation.DataSource;
import com.ruoyi.common.constant.CacheConstants;
import com.ruoyi.common.constant.UserConstants;
import com.ruoyi.common.core.redis.RedisCache;
import com.ruoyi.common.core.text.Convert;
import com.ruoyi.common.enums.DataSourceType;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.system.domain.SysConfig;
import com.ruoyi.system.mapper.SysConfigMapper;
import com.ruoyi.system.service.ISysConfigService;

/**
 * 参数配置 服务层实现
 * 
 * @author ruoyi
 */
@Service
public class SysConfigServiceImpl implements ISysConfigService
{
    private static final Logger log = LoggerFactory.getLogger(SysConfigServiceImpl.class);

    @Autowired
    private SysConfigMapper configMapper;

    @Autowired
    private RedisCache redisCache;

    /**
     * 项目启动时，初始化参数到缓存
     */
    @PostConstruct
    public void init()
    {
        loadingConfigCache();
    }

    /**
     * 查询参数配置信息
     * 
     * @param configId 参数配置ID
     * @return 参数配置信息
     */
    @Override
    @DataSource(DataSourceType.MASTER)
    public SysConfig selectConfigById(Long configId)
    {
        SysConfig config = new SysConfig();
        config.setConfigId(configId);
        return configMapper.selectConfig(config);
    }

    /**
     * 根据键名查询参数配置信息
     *
     * @param configKey 参数key
     * @return 参数键值
     */
    @Override
    public String selectConfigByKey(String configKey)
    {
        String configValue = Convert.toStr(redisCache.getCacheObject(getCacheKey(configKey)));
        if (StringUtils.isNotEmpty(configValue))
        {
            return configValue;
        }
        SysConfig config = new SysConfig();
        config.setConfigKey(configKey);
        SysConfig retConfig = configMapper.selectConfig(config);
        if (StringUtils.isNotNull(retConfig))
        {
            redisCache.setCacheObject(getCacheKey(configKey), retConfig.getConfigValue());
            return retConfig.getConfigValue();
        }
        return StringUtils.EMPTY;
    }

    /**
     * 根据键名列表批量查询参数配置信息（开放接口用）
     *
     * @param configKeys 参数键名列表
     * @return 参数键值对，key为参数键名，value为参数值
     */
    @Override
    public Map<String, String> selectConfigByKeys(List<String> configKeys)
    {
        Map<String, String> result = new HashMap<>();
        if (configKeys == null || configKeys.isEmpty())
        {
            return result;
        }

        // 打印入口日志（只打数量，避免日志过大）
        log.info("批量查询参数配置，参数数量: {}", configKeys.size());

        // 入参限制：最多支持 20 个 key，防止一次请求过大拖垮系统
        if (configKeys.size() > 20)
        {
            log.error("批量查询参数配置失败，参数数量超过20个，实际数量: {}", configKeys.size());
            return result;
        }

        // 过滤空 key
        List<String> filteredKeys = new ArrayList<>(configKeys.size());
        for (String key : configKeys)
        {
            if (StringUtils.isNotEmpty(key))
            {
                filteredKeys.add(key);
            }
        }

        if (filteredKeys.isEmpty())
        {
            return result;
        }

        // 构造 Redis 缓存 key 列表，并一次性批量查询缓存（减少网络 IO）
        List<String> cacheKeyList = new ArrayList<>(filteredKeys.size());
        for (String key : filteredKeys)
        {
            cacheKeyList.add(getCacheKey(key));
        }

        List<String> cacheValues = redisCache.getCacheObjects(cacheKeyList);

        // 一次性先从缓存结果中判断命中与否，收集未命中的 key
        List<String> missKeys = new ArrayList<>(filteredKeys.size());
        for (int i = 0; i < filteredKeys.size(); i++)
        {
            String configKey = filteredKeys.get(i);
            String cacheValue = cacheValues != null && i < cacheValues.size() ? Convert.toStr(cacheValues.get(i)) : null;

            if (StringUtils.isNotEmpty(cacheValue))
            {
                // 缓存命中
                result.put(configKey, cacheValue);
            }
            else
            {
                // 缓存未命中，记录下来后续统一查 DB
                missKeys.add(configKey);
            }
        }

        // 如果全部命中缓存，则无需访问数据库
        if (missKeys.isEmpty())
        {
            return result;
        }

        try
        {
            // 对未命中的 key 进行一次性数据库批量查询
            List<SysConfig> configs = configMapper.selectConfigByKeys(missKeys);

            // 批量构造需要写入缓存的 key-value 映射
            Map<String, String> cacheToUpdate = new HashMap<>(configs.size());

            for (SysConfig config : configs)
            {
                String key = config.getConfigKey();
                String value = config.getConfigValue();

                // 回写返回结果
                result.put(key, value);

                // 收集需要回填缓存的数据
                cacheToUpdate.put(getCacheKey(key), value);
            }

            // 批量回填缓存，后续请求可直接走缓存
            try
            {
                redisCache.setCacheObjects(cacheToUpdate);
            }
            catch (Exception e)
            {
                // 更新缓存失败不影响主流程，打日志即可
                log.warn("批量查询参数配置时批量更新缓存失败", e);
            }
        }
        catch (Exception e)
        {
            log.error("批量查询参数配置异常", e);
        }

        return result;
    }

    /**
     * 获取验证码开关
     * 
     * @return true开启，false关闭
     */
    @Override
    public boolean selectCaptchaEnabled()
    {
        String captchaEnabled = selectConfigByKey("sys.account.captchaEnabled");
        if (StringUtils.isEmpty(captchaEnabled))
        {
            return true;
        }
        return Convert.toBool(captchaEnabled);
    }

    /**
     * 查询参数配置列表
     * 
     * @param config 参数配置信息
     * @return 参数配置集合
     */
    @Override
    public List<SysConfig> selectConfigList(SysConfig config)
    {
        return configMapper.selectConfigList(config);
    }

    /**
     * 新增参数配置
     * 
     * @param config 参数配置信息
     * @return 结果
     */
    @Override
    public int insertConfig(SysConfig config)
    {
        int row = configMapper.insertConfig(config);
        if (row > 0)
        {
            redisCache.setCacheObject(getCacheKey(config.getConfigKey()), config.getConfigValue());
        }
        return row;
    }

    /**
     * 修改参数配置
     * 
     * @param config 参数配置信息
     * @return 结果
     */
    @Override
    public int updateConfig(SysConfig config)
    {
        SysConfig temp = configMapper.selectConfigById(config.getConfigId());
        if (!StringUtils.equals(temp.getConfigKey(), config.getConfigKey()))
        {
            redisCache.deleteObject(getCacheKey(temp.getConfigKey()));
        }

        int row = configMapper.updateConfig(config);
        if (row > 0)
        {
            redisCache.setCacheObject(getCacheKey(config.getConfigKey()), config.getConfigValue());
        }
        return row;
    }

    /**
     * 批量删除参数信息
     * 
     * @param configIds 需要删除的参数ID
     */
    @Override
    public void deleteConfigByIds(Long[] configIds)
    {
        for (Long configId : configIds)
        {
            SysConfig config = selectConfigById(configId);
            if (StringUtils.equals(UserConstants.YES, config.getConfigType()))
            {
                throw new ServiceException(String.format("内置参数【%1$s】不能删除 ", config.getConfigKey()));
            }
            configMapper.deleteConfigById(configId);
            redisCache.deleteObject(getCacheKey(config.getConfigKey()));
        }
    }

    /**
     * 加载参数缓存数据
     */
    @Override
    public void loadingConfigCache()
    {
        List<SysConfig> configsList = configMapper.selectConfigList(new SysConfig());
        for (SysConfig config : configsList)
        {
            redisCache.setCacheObject(getCacheKey(config.getConfigKey()), config.getConfigValue());
        }
    }

    /**
     * 清空参数缓存数据
     */
    @Override
    public void clearConfigCache()
    {
        Collection<String> keys = redisCache.keys(CacheConstants.SYS_CONFIG_KEY + "*");
        redisCache.deleteObject(keys);
    }

    /**
     * 重置参数缓存数据
     */
    @Override
    public void resetConfigCache()
    {
        clearConfigCache();
        loadingConfigCache();
    }

    /**
     * 校验参数键名是否唯一
     * 
     * @param config 参数配置信息
     * @return 结果
     */
    @Override
    public boolean checkConfigKeyUnique(SysConfig config)
    {
        Long configId = StringUtils.isNull(config.getConfigId()) ? -1L : config.getConfigId();
        SysConfig info = configMapper.checkConfigKeyUnique(config.getConfigKey());
        if (StringUtils.isNotNull(info) && info.getConfigId().longValue() != configId.longValue())
        {
            return UserConstants.NOT_UNIQUE;
        }
        return UserConstants.UNIQUE;
    }

    /**
     * 设置cache key
     * 
     * @param configKey 参数键
     * @return 缓存键key
     */
    private String getCacheKey(String configKey)
    {
        return CacheConstants.SYS_CONFIG_KEY + configKey;
    }
}
