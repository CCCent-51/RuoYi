package com.ruoyi.web.controller.open;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.common.constant.OpenWebStatus;
import com.ruoyi.common.constant.SystemConfigKeys;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.enums.UAChannelEnum;
import com.ruoyi.common.enums.UserTypeEnum;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.system.domain.dto.DeliveryParamsInfo;
import com.ruoyi.system.domain.vo.AdSlotOrderVO;
import com.ruoyi.system.domain.vo.NativeSlotConfig;
import com.ruoyi.system.domain.vo.ProcessedConfig;
import com.ruoyi.system.domain.vo.QuickAppUserConfigResponse;
import com.ruoyi.system.domain.vo.SlotConfig;
import com.ruoyi.system.ip2region.Ip2RegionService;
import com.ruoyi.system.service.IAdOrderConfigService;
import com.ruoyi.system.service.ISysConfigService;
import com.ruoyi.system.util.DeliveryParamsParseUtils;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;

/**
 * 快应用用户配置开放接口（无鉴权）
 *
 * 提供快应用启动时查询用户配置的接口，该接口QPS较高。
 *
 * @author ruoyi
 * @date 2025-01-30
 */
@Api(tags = "快应用用户配置开放接口")
@RestController
@Anonymous
@RequestMapping("/open/quickapp/user")
public class QuickAppUserConfigOpenController extends BaseController
{
    private static final Logger log = LoggerFactory.getLogger(QuickAppUserConfigOpenController.class);

    @Autowired
    private ISysConfigService sysConfigService;

    @Autowired
    private Ip2RegionService ip2RegionService;

    @Autowired
    private IAdOrderConfigService adOrderConfigService;

    /**
     * 查询用户配置接口
     *
     * @param sourceBundle 来源宿主包名
     * @param originalDeliveryParams 原始的投放参数（JSON字符串）
     * @param deviceID 设备ID（预留字段，暂时用不到）
     * @return 用户配置信息
     */
    @ApiOperation("查询用户配置接口")
    @ApiImplicitParams({
        @ApiImplicitParam(name = "sourceBundle", value = "来源宿主包名", dataType = "String", dataTypeClass = String.class, paramType = "query", required = true),
        @ApiImplicitParam(name = "originalDeliveryParams", value = "原始的投放参数（JSON字符串）", dataType = "String", dataTypeClass = String.class, paramType = "query", required = true),
        @ApiImplicitParam(name = "deviceID", value = "设备ID（预留字段）", dataType = "String", dataTypeClass = String.class, paramType = "query", required = false)
    })
    @GetMapping("/config")
    public R<QuickAppUserConfigResponse> getUserConfig(
        @RequestParam(required = false) String sourceBundle,
        @RequestParam(required = false) String originalDeliveryParams,
        @RequestParam(required = false) String deviceID,
        @RequestParam(required = false, defaultValue = "com.hb.zytj.dailystar.ry") String appBundle)
    {
        try
        {
            // 1. 解析投放参数
            DeliveryParamsInfo deliveryParams = DeliveryParamsParseUtils.parse(originalDeliveryParams);

            // 2. 批量查询系统配置（一次性查询，提高性能）
            List<String> configKeys = Arrays.asList(
                SystemConfigKeys.QUICK_APP_USER_STATIC_CONFIG,
                SystemConfigKeys.QUICK_APP_CITY_BLACK_LIST,
                SystemConfigKeys.QUICK_APP_PACKAGE_BLACK_LIST
            );
            Map<String, String> configMap = sysConfigService.selectConfigByKeys(configKeys);

            // 3. 判断userType
            Integer userType = determineUserType(deliveryParams, sourceBundle, configMap);

            // 4. 获取广告位配置列表（仅推广用户需要下发广告位配置）
            List<AdSlotOrderVO> slotOrderList = new ArrayList<>();
            if (UserTypeEnum.PROMOTION.getCode().equals(userType))
            {
                slotOrderList = adOrderConfigService.getClientAdSlotOrderListByStrategy(appBundle, deliveryParams);
                if (slotOrderList == null || slotOrderList.isEmpty())
                {
                    log.error("QuickAppUserConfigOpenController.getUserConfig# 广告位配置列表为空，返回空列表 appBundle={}, originalDeliveryParams={}", appBundle, originalDeliveryParams);
                    slotOrderList = new ArrayList<>();
                }
            }

            // 5. 构建slotConfig
            NativeSlotConfig nativeSlotConfig = new NativeSlotConfig();
            nativeSlotConfig.setSlotOrderList(slotOrderList);

            SlotConfig slotConfig = new SlotConfig();
            slotConfig.setNativeConfig(nativeSlotConfig);

            // 6. 构建processedConfig
            ProcessedConfig processedConfig = new ProcessedConfig();
            processedConfig.setUserType(userType);
            processedConfig.setSlotConfig(slotConfig);

            // 7. 获取staticConfig
            String staticConfigStr = configMap.get(SystemConfigKeys.QUICK_APP_USER_STATIC_CONFIG);
            JSONObject staticConfig = null;
            if (StringUtils.isNotEmpty(staticConfigStr))
            {
                try
                {
                    staticConfig = JSON.parseObject(staticConfigStr);
                }
                catch (Exception e)
                {
                    log.error("QuickAppUserConfigOpenController.getUserConfig# 解析staticConfig失败 configValue={} msg={}", 
                        staticConfigStr, e.getMessage());
                    staticConfig = new JSONObject();
                }
            }
            else
            {
                staticConfig = new JSONObject();
            }

            // 8. 构建返回值
            QuickAppUserConfigResponse response = new QuickAppUserConfigResponse();
            response.setProcessedConfig(processedConfig);
            response.setStaticConfig(staticConfig);

            return OpenWebStatus.SUCCESS.buildSuccess(response);
        }
        catch (Exception e)
        {
            log.error("QuickAppUserConfigOpenController.getUserConfig# 查询用户配置异常 sourceBundle={} msg={}", 
                sourceBundle, e.getMessage(), e);
            return R.fail("查询用户配置失败");
        }
    }

    /**
     * 判断userType
     * userType默认为1，推广，如果isW是true表示是白名单用户，则userType=1，
     * 否则满足以下任意一个条件则userType=0，非推广：
     * 1. originalDeliveryParams为空或UATrackId为空或oaid为空
     * 2. IP解析城市在屏蔽城市列表中
     * 3. sourceBundle在屏蔽包名列表中
     * 4. UAchannelID为空或不在渠道列表中
     *
     * @param deliveryParams 投放参数（可能为null）
     * @param sourceBundle 来源宿主包名
     * @param configMap 系统配置Map
     * @return userType，1表示推广，0表示非推广
     */
    private Integer determineUserType(DeliveryParamsInfo deliveryParams, String sourceBundle, Map<String, String> configMap)
    {
        // 如果deliveryParams为null，直接返回0（非推广）
        if (deliveryParams == null)
        {
            log.debug("QuickAppUserConfigOpenController.determineUserType# deliveryParams为null，返回非推广");
            return UserTypeEnum.NON_PROMOTION.getCode();
        }

        // 如果isW是true表示是白名单用户，则userType=1
        if (Boolean.TRUE.equals(deliveryParams.getIsW()))
        {
            return UserTypeEnum.PROMOTION.getCode();
        }

        // 条件1：UATrackId为空或oaid为空
        if (StringUtils.isEmpty(deliveryParams.getUaTrackId()) || 
            StringUtils.isEmpty(deliveryParams.getOaid()))
        {
            log.debug("QuickAppUserConfigOpenController.determineUserType# 条件1命中：UATrackId或oaid为空");
            return UserTypeEnum.NON_PROMOTION.getCode();
        }

        // 条件2：IP解析城市在屏蔽城市列表中
        if (isCityInBlackList(deliveryParams.getUserIp(), configMap))
        {
            log.debug("QuickAppUserConfigOpenController.determineUserType# 条件2命中：城市在屏蔽列表中 ip={}", 
                deliveryParams.getUserIp());
            return UserTypeEnum.NON_PROMOTION.getCode();
        }

        // 条件3：sourceBundle在屏蔽包名列表中
        if (isPackageInBlackList(sourceBundle, configMap))
        {
            log.debug("QuickAppUserConfigOpenController.determineUserType# 条件3命中：包名在屏蔽列表中 sourceBundle={}", 
                sourceBundle);
            return UserTypeEnum.NON_PROMOTION.getCode();
        }

        // 条件4：UAchannelID为空或不在渠道列表中
        String uaChannelId = deliveryParams.getUaChannelId();
        if (StringUtils.isEmpty(uaChannelId) || !UAChannelEnum.isValid(uaChannelId))
        {
            log.debug("QuickAppUserConfigOpenController.determineUserType# 条件4命中：渠道ID非法 uaChannelId={}", 
                uaChannelId);
            return UserTypeEnum.NON_PROMOTION.getCode();
        }

        // 所有条件都不满足，返回1（推广）
        return UserTypeEnum.PROMOTION.getCode();
    }

    /**
     * 判断IP解析的城市是否在屏蔽城市列表中
     *
     * @param userIp 用户IP
     * @param configMap 系统配置Map
     * @return true表示在屏蔽列表中，false表示不在
     */
    private boolean isCityInBlackList(String userIp, Map<String, String> configMap)
    {
        if (StringUtils.isEmpty(userIp))
        {
            return true; // IP为空，认为在屏蔽列表中
        }

        // 解析IP获取省市
        Optional<String[]> provinceCityOpt = ip2RegionService.resolveProvinceCity(userIp);
        if (!provinceCityOpt.isPresent())
        {
            return true; // 无法解析IP，认为在屏蔽列表中
        }

        String[] provinceCity = provinceCityOpt.get();
        String province = provinceCity.length > 0 ? provinceCity[0] : null;
        String city = provinceCity.length > 1 ? provinceCity[1] : null;

        if (StringUtils.isEmpty(province) && StringUtils.isEmpty(city))
        {
            return true; // 解析结果为空，认为在屏蔽列表中
        }

        // 获取屏蔽城市列表配置
        String cityBlackListStr = configMap.get(SystemConfigKeys.QUICK_APP_CITY_BLACK_LIST);
        if (StringUtils.isEmpty(cityBlackListStr))
        {
            return false; // 配置为空，不在屏蔽列表中
        }

        try
        {
            // 解析JSON配置：{"广东省":["佛山","深圳"],"浙江省":["杭州"]}
            JSONObject cityBlackList = JSON.parseObject(cityBlackListStr);
            if (cityBlackList == null || cityBlackList.isEmpty())
            {
                return false;
            }

            // 遍历配置，检查是否匹配
            for (Map.Entry<String, Object> entry : cityBlackList.entrySet())
            {
                String configProvince = entry.getKey();
                Object citiesObj = entry.getValue();
                
                if (citiesObj == null)
                {
                    continue;
                }

                // 检查省份是否匹配（包含关系）
                boolean provinceMatch = false;
                if (StringUtils.isNotEmpty(province) && StringUtils.isNotEmpty(configProvince))
                {
                    // 省份包含关系匹配
                    if (province.contains(configProvince) || configProvince.contains(province))
                    {
                        provinceMatch = true;
                    }
                }

                // 如果省份匹配，检查城市
                if (provinceMatch)
                {
                // citiesObj可能是List或数组
                List<String> cities = null;
                if (citiesObj instanceof List)
                {
                    @SuppressWarnings("unchecked")
                    List<Object> objList = (List<Object>) citiesObj;
                    cities = new ArrayList<>();
                    for (Object obj : objList)
                    {
                        if (obj != null)
                        {
                            cities.add(obj.toString());
                        }
                    }
                }
                else if (citiesObj instanceof String[])
                {
                    cities = Arrays.asList((String[]) citiesObj);
                }
                else
                {
                    // 尝试解析为List
                    try
                    {
                        cities = JSON.parseArray(citiesObj.toString(), String.class);
                    }
                    catch (Exception e)
                    {
                        log.warn("QuickAppUserConfigOpenController.isCityInBlackList# 解析城市列表失败 province={} citiesObj={}", 
                            configProvince, citiesObj);
                        continue;
                    }
                }

                    if (cities != null && !cities.isEmpty())
                    {
                        // 检查城市是否匹配（包含关系）
                        for (String configCity : cities)
                        {
                            if (StringUtils.isNotEmpty(configCity) && StringUtils.isNotEmpty(city))
                            {
                                // 城市包含关系匹配
                                if (city.contains(configCity) || configCity.contains(city))
                                {
                                    log.debug("QuickAppUserConfigOpenController.isCityInBlackList# 城市匹配 province={} city={} configProvince={} configCity={}", 
                                        province, city, configProvince, configCity);
                                    return true; // 匹配到任意一个城市，返回true
                                }
                            }
                        }
                    }
                    else
                    {
                        // 如果城市列表为空，只要省份匹配就认为匹配
                        log.debug("QuickAppUserConfigOpenController.isCityInBlackList# 省份匹配但城市列表为空 province={} configProvince={}", 
                            province, configProvince);
                        return true;
                    }
                }
            }

            return false; // 没有匹配到
        }
        catch (Exception e)
        {
            log.error("QuickAppUserConfigOpenController.isCityInBlackList# 解析屏蔽城市列表配置失败 configValue={} msg={}", 
                cityBlackListStr, e.getMessage());
            return false; // 解析失败，认为不在屏蔽列表中（避免误杀）
        }
    }

    /**
     * 判断包名是否在屏蔽包名列表中
     *
     * @param sourceBundle 来源宿主包名
     * @param configMap 系统配置Map
     * @return true表示在屏蔽列表中，false表示不在
     */
    private boolean isPackageInBlackList(String sourceBundle, Map<String, String> configMap)
    {
        if (StringUtils.isEmpty(sourceBundle))
        {
            return true; // 包名为空，则认为在屏蔽列表中，需要屏蔽
        }

        // 获取屏蔽包名列表配置
        String packageBlackListStr = configMap.get(SystemConfigKeys.QUICK_APP_PACKAGE_BLACK_LIST);
        if (StringUtils.isEmpty(packageBlackListStr))
        {
            return false; // 配置为空，不在屏蔽列表中
        }

        try
        {
            // 解析JSON配置：["browser","com.cat.readall","null"]
            List<String> packageBlackList = JSON.parseArray(packageBlackListStr, String.class);
            if (packageBlackList == null || packageBlackList.isEmpty())
            {
                return false;
            }

            // 完全匹配方可认为命中
            for (String blackPackage : packageBlackList)
            {
                if (StringUtils.isNotEmpty(blackPackage) && blackPackage.equals(sourceBundle))
                {
                    log.debug("QuickAppUserConfigOpenController.isPackageInBlackList# 包名匹配 sourceBundle={} blackPackage={}", 
                        sourceBundle, blackPackage);
                    return true;
                }
            }

            return false; // 没有匹配到
        }
        catch (Exception e)
        {
            log.error("QuickAppUserConfigOpenController.isPackageInBlackList# 解析屏蔽包名列表配置失败 configValue={} msg={}", 
                packageBlackListStr, e.getMessage());
            return false; // 解析失败，认为不在屏蔽列表中（避免误杀）
        }
    }
}

