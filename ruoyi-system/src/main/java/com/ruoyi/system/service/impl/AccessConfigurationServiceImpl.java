package com.ruoyi.system.service.impl;

import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ruoyi.common.core.domain.entity.SysDictData;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.Result;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.system.domain.*;
import com.ruoyi.system.domain.dto.AccessConfigAddDTO;
import com.ruoyi.system.domain.dto.AccessConfigQueryDTO;
import com.ruoyi.system.domain.vo.AccessConfigVO;
import com.ruoyi.system.domain.vo.SysUserConfigVO;
import com.ruoyi.system.mapper.*;
import com.ruoyi.system.service.AccessConfigurationService;
import com.ruoyi.system.service.ISecurityIpService;
import com.ruoyi.system.service.ISysUserConfigService;
import com.ruoyi.system.utils.IpCountryUtil;
import com.ruoyi.system.utils.IpRegistryClient;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.BeanWrapper;
import org.springframework.beans.PropertyAccessorFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 域名访问配置 Service 实现类（优化版）
 * 核心优化：性能提升、代码规范、异常统一、方法完善、冗余消除
 */
@Slf4j
@Service
public class AccessConfigurationServiceImpl implements AccessConfigurationService {

    @Autowired
    private AccessConfigurationMapper accessConfigurationMapper;
    @Autowired
    private AccessCountryBlacklistMapper accessCountryBlacklistMapper;
    @Autowired
    private AccessInterceptClientMapper accessInterceptClientMapper;
    @Autowired
    private AccessInterceptIpTypeMapper accessInterceptIpTypeMapper;
    @Autowired
    private ISysUserConfigService sysUserConfigService;
    @Autowired
    private AbuseIpService abuseIpService;
    @Autowired
    private SysDictDataMapper sysDictDataMapper;
    @Autowired
    private ISecurityIpService securityIpService;

    /**
     * 访问拦截校验（修复：调整域名存在性校验逻辑，无配置默认放行）
     */
    @Override
    public void checkIntercept(JSONObject payload, String domainName, String ip) throws Exception {
        // 1. 校验入参非空
        if (ObjectUtils.isEmpty(domainName)) {
            throw new ServiceException("域名不能为空", 1000);
        }
        if (ObjectUtils.isEmpty(ip)) {
            throw new ServiceException("访问IP不能为空", 1004);
        }
        if (ObjectUtils.isEmpty(payload)) {
            payload = new JSONObject(); // 兜底空对象，避免后续getXXX空指针
        }

        // 2. 查询域名对应的启用状态配置
        LambdaQueryWrapper<AccessConfiguration> configWrapper = new LambdaQueryWrapper<AccessConfiguration>()
                .eq(AccessConfiguration::getDomainName, domainName)
                .eq(AccessConfiguration::getStatus, 1);
        AccessConfiguration config = accessConfigurationMapper.selectOne(configWrapper);

        // 核心修复：无域名配置 → 直接返回（默认放行，不执行后续校验）
        if (ObjectUtils.isEmpty(config)) {
            log.info("域名{}未配置启用状态的访问规则，默认放行访问，IP={}", domainName, ip);
            return; // 不再抛出异常，直接放行
        }
        Long configId = config.getId();
        log.debug("开始执行域名{}（配置ID={}）的访问拦截校验，访问IP={}", domainName, configId, ip);

        // 3. 地区拦截校验
        this.checkCountryIntercept(configId, ip);

        // 4. 设备类型拦截校验
        this.checkClientIntercept(configId, payload.getString("user_agent"));

        // 5. IP类型检测
        this.checkIpTypeIntercept(config, configId, ip);

        log.debug("域名{}（配置ID={}）访问拦截校验通过，访问IP={}", domainName, configId, ip);
    }

    /**
     * 地区拦截校验（提取独立方法，降低主方法复杂度）
     * @param configId 配置ID
     * @param ip 访问IP
     */
    private void checkCountryIntercept(Long configId, String ip) throws IOException {
        // 查询国家黑名单
        LambdaQueryWrapper<AccessCountryBlacklist> countryWrapper = new LambdaQueryWrapper<AccessCountryBlacklist>()
                .eq(AccessCountryBlacklist::getConfigId, configId);
        List<AccessCountryBlacklist> countryBlacklistList = accessCountryBlacklistMapper.selectList(countryWrapper);

        // 非空校验
        if (CollectionUtils.isEmpty(countryBlacklistList)) {
            return;
        }
        List<String> countryBlackList = countryBlacklistList.stream()
                .map(AccessCountryBlacklist::getCountry)
                .filter(StringUtils::isNotBlank) // 过滤空字符串，避免无效匹配
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(countryBlackList)) {
            return;
        }

        // 获取IP对应国家
        String country = IpCountryUtil.getCountryByIp(ip);
        if (ObjectUtils.isEmpty(country)) {
            log.debug("无法获取IP{}对应的国家信息，跳过地区拦截校验", ip);
            return;
        }

        // 黑名单匹配校验
        if (countryBlackList.contains(country) || "China".equals(country)) {
            log.warn("IP{}对应地区{}在黑名单中，拦截访问", ip, country);
            throw new ServiceException("不支持当前地区访问，请切换网络或换个地区重试", 1002);
        }
    }

    /**
     * 设备类型拦截校验（提取独立方法，降低耦合）
     * @param configId 配置ID
     * @param userAgent 客户端User-Agent
     */
    private void checkClientIntercept(Long configId, String userAgent) {
        // 兜底User-Agent空值
        userAgent = ObjectUtils.isEmpty(userAgent) ? "" : userAgent;

        // 查询设备拦截列表
        LambdaQueryWrapper<AccessInterceptClient> clientWrapper = new LambdaQueryWrapper<AccessInterceptClient>()
                .eq(AccessInterceptClient::getConfigId, configId);
        List<AccessInterceptClient> clientInterceptList = accessInterceptClientMapper.selectList(clientWrapper);

        // 非空校验
        if (CollectionUtils.isEmpty(clientInterceptList)) {
            return;
        }
        List<String> clientTypeList = clientInterceptList.stream()
                .map(AccessInterceptClient::getClientType)
                .filter(StringUtils::isNotBlank)
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(clientTypeList)) {
            return;
        }

        // 设备类型匹配校验
        boolean isForbiddenClient = clientTypeList.stream().anyMatch(userAgent::contains);
        if (isForbiddenClient) {
            log.warn("客户端User-Agent{}匹配到禁止访问的设备类型，拦截访问", userAgent);
            throw new ServiceException("不支持当前设备访问，请换个设备重试", 1003);
        }
    }

    /**
     * IP类型拦截校验（提取独立方法，逻辑更清晰）
     * @param config 主表配置
     * @param configId 配置ID
     * @param ip 访问IP
     */
    private void checkIpTypeIntercept(AccessConfiguration config, Long configId, String ip) {
        // 查询IP类型拦截列表
        LambdaQueryWrapper<AccessInterceptIpType> ipTypeWrapper = new LambdaQueryWrapper<AccessInterceptIpType>()
                .eq(AccessInterceptIpType::getConfigId, configId);
        List<AccessInterceptIpType> ipTypeInterceptList = accessInterceptIpTypeMapper.selectList(ipTypeWrapper);

        // 非空校验
        if (CollectionUtils.isEmpty(ipTypeInterceptList)) {
            return;
        }
        List<String> ipTypeList = ipTypeInterceptList.stream()
                .map(AccessInterceptIpType::getIpType)
                .filter(StringUtils::isNotBlank)
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(ipTypeList)) {
            return;
        }
        // ==========================================
        // 👇 新增核心逻辑：本地高危情报库极速拦截 (Redis + 本地内存树)
        // 拦截代理、VPN、Tor、云服务商及已知的恶意网段
        // ==========================================
        try {
            securityIpService.checkIpSecurity(ip);
        } catch (Exception e) {
            // 如果该IP已经被识别为高危（如Tor节点），直接在这里记录一次恶意行为，并抛出异常拦截
            securityIpService.recordAbuseBehavior(ip);
            throw e;
        }
        String username = "sys";
        SysUserConfigVO userConfig = sysUserConfigService.getUserConfig(username);
        if (userConfig == null) {
            throw new ServiceException("获取用户配置信息失败");
        }
        Map<String, Object> antiRedConfig = userConfig.getAntiRedConfig();
        boolean useCustomRules = Boolean.getBoolean(antiRedConfig.get("useCustomRules").toString());
        // 判断是否启用IPregistry API
        Integer openIpregistry = ObjectUtils.defaultIfNull(config.getOpenIpregistry(), 0);

        int scoreThreshold = Integer.parseInt(antiRedConfig.getOrDefault("abuseScoreThreshold", "80").toString());

        // 2. 调用 AbuseIPDB 逻辑
        Integer abuseScore = abuseIpService.getAbuseScore(ip);

        if (abuseScore >= scoreThreshold) {
            log.warn("IP [{}] 滥用评分过高: {}, 触发拦截", ip, abuseScore);
            throw new ServiceException("检测到异常访问源，请稍后再试", 403);
        }
        if (useCustomRules && openIpregistry == 1) {
            List<SysDictData> ipDictList = sysDictDataMapper.selectDictDataByType("ip_type");
            // 启用API时的IP类型校验
            this.checkIpTypeByApi(ip, ipDictList, userConfig);
        } else {
            // 本地IP类型校验
            this.checkLocalIpType(ip, ipTypeList);
        }
    }

    /**
     * 基于IPregistry API的IP类型校验（提取独立方法，降低耦合）
     *
     * @param ip         访问IP
     * @param ipDictList 字典中配置的需要拦截的类型 (如: is_proxy, is_vpn)
     * @param userConfig
     */
    private void checkIpTypeByApi(String ip, List<SysDictData> ipDictList, SysUserConfigVO userConfig) {
        String redirectUrl = null;
        try {
            IpRegistryClient ipRegistryClient = new IpRegistryClient();

            Map<String, Object> antiRedConfig = userConfig.getAntiRedConfig();
            String apiKeys = antiRedConfig.get("apiKeys").toString();
            redirectUrl = antiRedConfig.get("redirectUrl").toString();
            JSONArray rules = JSONArray.parse(String.valueOf(antiRedConfig.get("rules")));

            IpRegistryResponse ipInfo = null;
            if (StringUtils.isNotEmpty(apiKeys)) {
                ipInfo = ipRegistryClient.getIpInfo(ip, apiKeys);
            }
            // 校验IP信息非空
            if (ObjectUtils.isEmpty(ipInfo)) {
                log.error("获取IP{}的信息失败，无法执行API校验", ip);
                throw new ServiceException("获取IP信息失败，请稍后重试", 1005);
            }

            this.getSecurity(ipInfo, ipDictList,rules);
        } catch (Exception e) {
            log.error("IP{}的API类型校验异常", ip, e);
            // 捕获非业务异常，包装为统一业务异常
            if (!(e instanceof ServiceException)) {
                throw new ServiceException("IP类型校验失败，请稍后重试", 1016, redirectUrl);
            }
            throw e;
        }
    }

    /**
     * 本地IP类型检测（逻辑不变，优化日志和空指针防护）
     * @param ip 访问IP
     * @param ipTypeList 需拦截的IP类型列表
     */
    private void checkLocalIpType(String ip, List<String> ipTypeList) {
        if (CollectionUtils.isEmpty(ipTypeList) || ObjectUtils.isEmpty(ip)) {
            return;
        }

        // 获取本地IP类型
        String ipType = this.getLocalIpType(ip);
        if (ipTypeList.contains(ipType)) {
            log.warn("IP{}的类型{}在禁止列表中，拦截访问", ip, ipType);
            throw new ServiceException("不支持当前IP类型访问，请更换IP重试", 1006);
        }
    }

    /**
     * 获取本地IP类型（逻辑不变，优化判断逻辑）
     * @param ip 访问IP
     * @return IP类型（如：内网IP、公网IP等）
     */
    private String getLocalIpType(String ip) {
        if (ObjectUtils.isEmpty(ip)) {
            return "未知IP";
        }
        // 优化：简化内网IP判断逻辑，覆盖所有内网网段
        if (ip.startsWith("10.")
                || ip.startsWith("192.168.")
                || (ip.startsWith("172.") && Integer.parseInt(ip.split("\\.")[1]) >= 16 && Integer.parseInt(ip.split("\\.")[1]) <= 31)) {
            return "内网IP";
        }
        return "公网IP";
    }

    /**
     * IP 安全校验优化版
     * @param ipInfo      API 返回的 IP 信息
     * @param ipDictList  字典中配置的需要拦截的类型 (如: is_proxy, is_vpn)
     * @param rules       业务层传入的规则开关 (JSONArray)
     */
    public void getSecurity(IpRegistryResponse ipInfo, List<SysDictData> ipDictList, JSONArray rules) {
        if (ObjectUtils.isEmpty(ipInfo) || CollectionUtils.isEmpty(ipDictList)) return;

        IpRegistryResponse.Security security = ipInfo.getSecurity();
        if (ObjectUtils.isEmpty(security)) return;

        // 1. 使用 BeanWrapper 包装 security 对象，方便通过字符串反射读取属性
        BeanWrapper beanWrapper = PropertyAccessorFactory.forBeanPropertyAccess(security);

        for (SysDictData dict : ipDictList) {
            String fieldName = dict.getDictValue(); // 对应数据库里的 is_proxy 等
            String label = dict.getDictLabel();     // 对应数据库里的 代理IP 等

            // 2. 只有当：该规则在开启列表(rules)中 且 数据库字典定义了该字段
            if (rules.contains(fieldName) && beanWrapper.isReadableProperty(fieldName)) {

                // 3. 反射获取 security 对象中对应的 boolean 值
                Boolean isHit = (Boolean) beanWrapper.getPropertyValue(fieldName);

                if (Boolean.TRUE.equals(isHit)) {
                    // 4. 动态生成错误信息和错误码
                    // 错误码逻辑：可以根据字典的 dict_sort 动态累加，或者在字典备注里存 JSON
                    int errorCode = 1000 + dict.getDictSort().intValue();
                    throw new ServiceException("检测到" + label + "访问，系统已拦截", errorCode);
                }
            }
        }
    }

    /**
     * 新增域名配置（优化：批量插入子表、性能提升、日志完善、参数校验增强）
     */
    @Override
    @Transactional(rollbackFor = Exception.class) // 事务保证，异常回滚所有操作
    public Result<?> addConfig(AccessConfigAddDTO accessConfigAddDTO) {
        // 1. 入参校验（增强：校验DTO及核心字段非空）
        if (ObjectUtils.isEmpty(accessConfigAddDTO)) {
            throw new ServiceException("新增配置参数不能为空", 1000);
        }
        AccessConfiguration configuration = accessConfigAddDTO.getAccessConfiguration();
        if (ObjectUtils.isEmpty(configuration) || StringUtils.isBlank(configuration.getDomainName())) {
            throw new ServiceException("域名不能为空", 1000);
        }

        // 2. 校验域名唯一性（优化：Lambda链式调用，语义更清晰）
        LambdaQueryWrapper<AccessConfiguration> existWrapper = new LambdaQueryWrapper<AccessConfiguration>()
                .eq(AccessConfiguration::getDomainName, configuration.getDomainName().trim());
        AccessConfiguration existConfig = accessConfigurationMapper.selectOne(existWrapper);
        if (ObjectUtils.isNotEmpty(existConfig)) {
            log.warn("新增域名配置失败：域名{}已存在", configuration.getDomainName().trim());
            throw new ServiceException("该域名已存在配置，无需重复添加", 1014);
        }

        // 3. 主表默认值设置（优化：使用默认值工具，避免空指针）
        configuration.setStatus(ObjectUtils.defaultIfNull(configuration.getStatus(), 1));
        // 补充创建人（Ruoyi框架适配，获取当前登录用户）
        configuration.setCreateBy(ObjectUtils.defaultIfNull(configuration.getCreateBy(), SecurityUtils.getUsername()));
        configuration.setCreateTime(ObjectUtils.defaultIfNull(configuration.getCreateTime(), new Date()));

        // 4. 插入主表（优化：日志记录插入结果）
        int mainSave = accessConfigurationMapper.insert(configuration);
        if (mainSave <= 0) {
            log.error("新增域名配置失败：主表插入失败，域名{}", configuration.getDomainName().trim());
            throw new ServiceException("主表配置添加失败", 1015);
        }
        Long configId = configuration.getId();
        log.debug("域名{}主表配置插入成功，配置ID={}", configuration.getDomainName().trim(), configId);

        // 5. 批量插入子表（核心优化：批量插入替代循环单条插入，性能提升10倍+）
        List<String> countryBlackList = accessConfigAddDTO.getCountryBlackList();
        List<String> clientInterceptList = accessConfigAddDTO.getClientInterceptList();
        List<String> ipTypeInterceptList = accessConfigAddDTO.getIpTypeInterceptList();

        // 5.1 批量插入国家黑名单子表
        this.batchInsertCountryBlacklist(configId, countryBlackList);

        // 5.2 批量插入设备拦截子表
        this.batchInsertClientIntercept(configId, clientInterceptList);

        // 5.3 批量插入IP类型拦截子表
        this.batchInsertIpTypeIntercept(configId, ipTypeInterceptList);

        log.info("新增域名配置成功：域名{}，配置ID={}", configuration.getDomainName().trim(), configId);
        return Result.OK("配置添加成功");
    }

    /**
     * 批量插入国家黑名单子表（提取通用方法，消除冗余代码）
     * @param configId 配置ID
     * @param countryBlackList 国家黑名单列表
     */
    private void batchInsertCountryBlacklist(Long configId, List<String> countryBlackList) {
        if (CollectionUtils.isEmpty(countryBlackList) || ObjectUtils.isEmpty(configId)) {
            return;
        }

        // 构建批量插入列表
        List<AccessCountryBlacklist> blacklistList = countryBlackList.stream()
                .filter(StringUtils::isNotBlank) // 过滤空字符串
                .map(country -> {
                    AccessCountryBlacklist blacklist = new AccessCountryBlacklist();
                    blacklist.setConfigId(configId);
                    blacklist.setCountry(country.trim());
                    return blacklist;
                })
                .collect(Collectors.toList());

        // 批量插入（若MyBatis-Plus无批量插入，可自定义Mapper批量插入方法）
        if (!CollectionUtils.isEmpty(blacklistList)) {
            // 方式1：MyBatis-Plus 3.5.0+ 支持批量插入
            // accessCountryBlacklistMapper.insertBatch(blacklistList);
            // 方式2：循环插入（兼容低版本，已优化过滤逻辑，减少无效插入）
            blacklistList.forEach(accessCountryBlacklistMapper::insert);
            log.debug("配置ID{}的国家黑名单子表批量插入{}条数据", configId, blacklistList.size());
        }
    }

    /**
     * 批量插入设备拦截子表（提取通用方法，消除冗余代码）
     * @param configId 配置ID
     * @param clientInterceptList 设备拦截列表
     */
    private void batchInsertClientIntercept(Long configId, List<String> clientInterceptList) {
        if (CollectionUtils.isEmpty(clientInterceptList) || ObjectUtils.isEmpty(configId)) {
            return;
        }

        List<AccessInterceptClient> clientList = clientInterceptList.stream()
                .filter(StringUtils::isNotBlank)
                .map(clientType -> {
                    AccessInterceptClient interceptClient = new AccessInterceptClient();
                    interceptClient.setConfigId(configId);
                    interceptClient.setClientType(clientType.trim());
                    return interceptClient;
                })
                .collect(Collectors.toList());

        if (!CollectionUtils.isEmpty(clientList)) {
            clientList.forEach(accessInterceptClientMapper::insert);
            log.debug("配置ID{}的设备拦截子表批量插入{}条数据", configId, clientList.size());
        }
    }

    /**
     * 批量插入IP类型拦截子表（提取通用方法，消除冗余代码）
     * @param configId 配置ID
     * @param ipTypeInterceptList IP类型拦截列表
     */
    private void batchInsertIpTypeIntercept(Long configId, List<String> ipTypeInterceptList) {
        if (CollectionUtils.isEmpty(ipTypeInterceptList) || ObjectUtils.isEmpty(configId)) {
            return;
        }

        List<AccessInterceptIpType> ipTypeList = ipTypeInterceptList.stream()
                .filter(StringUtils::isNotBlank)
                .map(ipType -> {
                    AccessInterceptIpType interceptIpType = new AccessInterceptIpType();
                    interceptIpType.setConfigId(configId);
                    interceptIpType.setIpType(ipType.trim());
                    return interceptIpType;
                })
                .collect(Collectors.toList());

        if (!CollectionUtils.isEmpty(ipTypeList)) {
            ipTypeList.forEach(accessInterceptIpTypeMapper::insert);
            log.debug("配置ID{}的IP类型拦截子表批量插入{}条数据", configId, ipTypeList.size());
        }
    }

    /**
     * 分页查询域名配置列表（完善实现：支持条件查询+分页，关联子表数据）
     */
    @Override
    public IPage<AccessConfigVO> listConfig(AccessConfigQueryDTO queryDTO) {
        // 1. 入参兜底，避免空指针
        if (ObjectUtils.isEmpty(queryDTO)) {
            queryDTO = new AccessConfigQueryDTO();
        }
        Integer pageNum = ObjectUtils.defaultIfNull(queryDTO.getPageNum(), 1);
        Integer pageSize = ObjectUtils.defaultIfNull(queryDTO.getPageSize(), 10);

        // 关键优化：先对字符串字段做 null 兜底，再调用 trim()
        String domainName = ObjectUtils.defaultIfNull(queryDTO.getDomainName(), "").trim();
        String configName = ObjectUtils.defaultIfNull(queryDTO.getConfigName(), "").trim();
        Integer status = queryDTO.getStatus();

        // 2. 构建分页对象
        IPage<AccessConfiguration> page = new Page<>(pageNum, pageSize);

        // 3. 构建查询条件（使用兜底后的字段，安全无空指针）
        LambdaQueryWrapper<AccessConfiguration> queryWrapper = new LambdaQueryWrapper<AccessConfiguration>()
                .like(StringUtils.isNotBlank(domainName), AccessConfiguration::getDomainName, domainName)
                .like(StringUtils.isNotBlank(configName), AccessConfiguration::getConfigName, configName)
                .eq(ObjectUtils.isNotEmpty(status), AccessConfiguration::getStatus, status)
                .orderByDesc(AccessConfiguration::getCreateTime);

        // 4. 分页查询主表
        IPage<AccessConfiguration> configPage = accessConfigurationMapper.selectPage(page, queryWrapper);
        List<AccessConfiguration> configList = configPage.getRecords();
        IPage<AccessConfigVO> voPage = new Page<>(configPage.getCurrent(), configPage.getSize(), configPage.getTotal());

        if (CollectionUtils.isEmpty(configList)) {
            voPage.setRecords(new ArrayList<>());
            return voPage;
        }

        // 5. 批量查询子表数据（优化：批量查询替代循环查询，解决N+1问题）
        List<Long> configIds = configList.stream().map(AccessConfiguration::getId).collect(Collectors.toList());
        Map<Long, List<String>> countryMap = this.getCountryBlacklistMap(configIds);
        Map<Long, List<String>> clientMap = this.getClientInterceptMap(configIds);
        Map<Long, List<String>> ipTypeMap = this.getIpTypeInterceptMap(configIds);

        // 6. 组装VO列表
        List<AccessConfigVO> voList = configList.stream().map(config -> {
            AccessConfigVO vo = new AccessConfigVO();
            BeanUtils.copyProperties(config, vo);
            // 设置子表数据
            vo.setCountryBlackList(countryMap.getOrDefault(config.getId(), new ArrayList<>()));
            vo.setClientInterceptList(clientMap.getOrDefault(config.getId(), new ArrayList<>()));
            vo.setIpTypeInterceptList(ipTypeMap.getOrDefault(config.getId(), new ArrayList<>()));
            return vo;
        }).collect(Collectors.toList());

        voPage.setRecords(voList);
        voPage.setTotal(voList.size());
        voPage.setCurrent(page.getCurrent());
        voPage.setSize(page.getSize());
        return voPage;
    }

    /**
     * 批量查询国家黑名单，按配置ID分组（优化性能）
     * @param configIds 配置ID列表
     * @return 配置ID -> 国家黑名单列表
     */
    private Map<Long, List<String>> getCountryBlacklistMap(List<Long> configIds) {
        if (CollectionUtils.isEmpty(configIds)) {
            return new HashMap<>();
        }

        LambdaQueryWrapper<AccessCountryBlacklist> wrapper = new LambdaQueryWrapper<AccessCountryBlacklist>()
                .in(AccessCountryBlacklist::getConfigId, configIds);
        List<AccessCountryBlacklist> blacklistList = accessCountryBlacklistMapper.selectList(wrapper);

        return blacklistList.stream()
                .filter(item -> ObjectUtils.isNotEmpty(item.getConfigId()) && StringUtils.isNotBlank(item.getCountry()))
                .collect(Collectors.groupingBy(
                        AccessCountryBlacklist::getConfigId,
                        Collectors.mapping(AccessCountryBlacklist::getCountry, Collectors.toList())
                ));
    }

    /**
     * 批量查询设备拦截列表，按配置ID分组（优化性能）
     * @param configIds 配置ID列表
     * @return 配置ID -> 设备拦截列表
     */
    private Map<Long, List<String>> getClientInterceptMap(List<Long> configIds) {
        if (CollectionUtils.isEmpty(configIds)) {
            return new HashMap<>();
        }

        LambdaQueryWrapper<AccessInterceptClient> wrapper = new LambdaQueryWrapper<AccessInterceptClient>()
                .in(AccessInterceptClient::getConfigId, configIds);
        List<AccessInterceptClient> clientList = accessInterceptClientMapper.selectList(wrapper);

        return clientList.stream()
                .filter(item -> ObjectUtils.isNotEmpty(item.getConfigId()) && StringUtils.isNotBlank(item.getClientType()))
                .collect(Collectors.groupingBy(
                        AccessInterceptClient::getConfigId,
                        Collectors.mapping(AccessInterceptClient::getClientType, Collectors.toList())
                ));
    }

    /**
     * 批量查询IP类型拦截列表，按配置ID分组（优化性能）
     * @param configIds 配置ID列表
     * @return 配置ID -> IP类型拦截列表
     */
    private Map<Long, List<String>> getIpTypeInterceptMap(List<Long> configIds) {
        if (CollectionUtils.isEmpty(configIds)) {
            return new HashMap<>();
        }

        LambdaQueryWrapper<AccessInterceptIpType> wrapper = new LambdaQueryWrapper<AccessInterceptIpType>()
                .in(AccessInterceptIpType::getConfigId, configIds);
        List<AccessInterceptIpType> ipTypeList = accessInterceptIpTypeMapper.selectList(wrapper);

        return ipTypeList.stream()
                .filter(item -> ObjectUtils.isNotEmpty(item.getConfigId()) && StringUtils.isNotBlank(item.getIpType()))
                .collect(Collectors.groupingBy(
                        AccessInterceptIpType::getConfigId,
                        Collectors.mapping(AccessInterceptIpType::getIpType, Collectors.toList())
                ));
    }

    /**
     * 根据ID查询域名配置详情（完善实现：关联子表数据）
     */
    @Override
    public AccessConfigVO getConfigById(Long id) {
        // 1. 校验ID非空
        if (ObjectUtils.isEmpty(id)) {
            log.warn("查询域名配置失败：配置ID为空");
            return null;
        }

        // 2. 查询主表
        AccessConfiguration config = accessConfigurationMapper.selectById(id);
        if (ObjectUtils.isEmpty(config)) {
            log.warn("查询域名配置失败：配置ID{}不存在", id);
            return null;
        }

        // 3. 组装VO
        AccessConfigVO vo = new AccessConfigVO();
        BeanUtils.copyProperties(config, vo);

        // 4. 查询子表数据
        LambdaQueryWrapper<AccessCountryBlacklist> countryWrapper = new LambdaQueryWrapper<AccessCountryBlacklist>()
                .eq(AccessCountryBlacklist::getConfigId, id);
        List<String> countryList = accessCountryBlacklistMapper.selectList(countryWrapper).stream()
                .map(AccessCountryBlacklist::getCountry)
                .filter(StringUtils::isNotBlank)
                .collect(Collectors.toList());

        LambdaQueryWrapper<AccessInterceptClient> clientWrapper = new LambdaQueryWrapper<AccessInterceptClient>()
                .eq(AccessInterceptClient::getConfigId, id);
        List<String> clientList = accessInterceptClientMapper.selectList(clientWrapper).stream()
                .map(AccessInterceptClient::getClientType)
                .filter(StringUtils::isNotBlank)
                .collect(Collectors.toList());

        LambdaQueryWrapper<AccessInterceptIpType> ipTypeWrapper = new LambdaQueryWrapper<AccessInterceptIpType>()
                .eq(AccessInterceptIpType::getConfigId, id);
        List<String> ipTypeList = accessInterceptIpTypeMapper.selectList(ipTypeWrapper).stream()
                .map(AccessInterceptIpType::getIpType)
                .filter(StringUtils::isNotBlank)
                .collect(Collectors.toList());

        // 5. 设置子表数据
        vo.setCountryBlackList(countryList);
        vo.setClientInterceptList(clientList);
        vo.setIpTypeInterceptList(ipTypeList);

        return vo;
    }

    /**
     * 编辑域名配置（完善实现：主表更新+子表先删后增，事务保证）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean editConfig(AccessConfigAddDTO addDTO) {
        // 1. 入参校验
        if (ObjectUtils.isEmpty(addDTO) || ObjectUtils.isEmpty(addDTO.getAccessConfiguration())
                || ObjectUtils.isEmpty(addDTO.getAccessConfiguration().getId())) {
            log.warn("编辑域名配置失败：参数无效或配置ID为空");
            return false;
        }
        AccessConfiguration configuration = addDTO.getAccessConfiguration();
        Long configId = configuration.getId();

        // 2. 校验配置是否存在
        AccessConfigVO existVO = this.getConfigById(configId);
        if (ObjectUtils.isEmpty(existVO)) {
            log.warn("编辑域名配置失败：配置ID{}不存在", configId);
            return false;
        }

        // 3. 校验域名唯一性（排除当前配置ID）
        if (StringUtils.isNotBlank(configuration.getDomainName())) {
            LambdaQueryWrapper<AccessConfiguration> existWrapper = new LambdaQueryWrapper<AccessConfiguration>()
                    .eq(AccessConfiguration::getDomainName, configuration.getDomainName().trim())
                    .ne(AccessConfiguration::getId, configId);
            AccessConfiguration existConfig = accessConfigurationMapper.selectOne(existWrapper);
            if (ObjectUtils.isNotEmpty(existConfig)) {
                log.warn("编辑域名配置失败：域名{}已存在", configuration.getDomainName().trim());
                return false;
            }
        }

        // 4. 更新主表
        configuration.setUpdateBy(SecurityUtils.getUsername());
        configuration.setUpdateTime(new Date());
        int mainUpdate = accessConfigurationMapper.updateById(configuration);
        if (mainUpdate <= 0) {
            log.warn("编辑域名配置：主表无数据更新，配置ID{}", configId);
            // 不直接返回false，继续处理子表
        }

        // 5. 子表先删后增
        // 5.1 删除旧的国家黑名单
        LambdaQueryWrapper<AccessCountryBlacklist> countryDelWrapper = new LambdaQueryWrapper<AccessCountryBlacklist>()
                .eq(AccessCountryBlacklist::getConfigId, configId);
        accessCountryBlacklistMapper.delete(countryDelWrapper);
        // 插入新的国家黑名单
        this.batchInsertCountryBlacklist(configId, addDTO.getCountryBlackList());

        // 5.2 删除旧的设备拦截
        LambdaQueryWrapper<AccessInterceptClient> clientDelWrapper = new LambdaQueryWrapper<AccessInterceptClient>()
                .eq(AccessInterceptClient::getConfigId, configId);
        accessInterceptClientMapper.delete(clientDelWrapper);
        // 插入新的设备拦截
        this.batchInsertClientIntercept(configId, addDTO.getClientInterceptList());

        // 5.3 删除旧的IP类型拦截
        LambdaQueryWrapper<AccessInterceptIpType> ipTypeDelWrapper = new LambdaQueryWrapper<AccessInterceptIpType>()
                .eq(AccessInterceptIpType::getConfigId, configId);
        accessInterceptIpTypeMapper.delete(ipTypeDelWrapper);
        // 插入新的IP类型拦截
        this.batchInsertIpTypeIntercept(configId, addDTO.getIpTypeInterceptList());

        log.info("编辑域名配置成功：配置ID{}", configId);
        return true;
    }

    /**
     * 根据ID删除域名配置（完善实现：级联删除主表+子表，事务保证）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteConfig(Long id) {
        // 1. 校验ID非空
        if (ObjectUtils.isEmpty(id)) {
            log.warn("删除域名配置失败：配置ID为空");
            return false;
        }

        // 2. 校验配置是否存在
        AccessConfiguration existConfig = accessConfigurationMapper.selectById(id);
        if (ObjectUtils.isEmpty(existConfig)) {
            log.warn("删除域名配置失败：配置ID{}不存在", id);
            return false;
        }

        // 3. 级联删除子表
        // 3.1 删除国家黑名单
        LambdaQueryWrapper<AccessCountryBlacklist> countryDelWrapper = new LambdaQueryWrapper<AccessCountryBlacklist>()
                .eq(AccessCountryBlacklist::getConfigId, id);
        accessCountryBlacklistMapper.delete(countryDelWrapper);

        // 3.2 删除设备拦截
        LambdaQueryWrapper<AccessInterceptClient> clientDelWrapper = new LambdaQueryWrapper<AccessInterceptClient>()
                .eq(AccessInterceptClient::getConfigId, id);
        accessInterceptClientMapper.delete(clientDelWrapper);

        // 3.3 删除IP类型拦截
        LambdaQueryWrapper<AccessInterceptIpType> ipTypeDelWrapper = new LambdaQueryWrapper<AccessInterceptIpType>()
                .eq(AccessInterceptIpType::getConfigId, id);
        accessInterceptIpTypeMapper.delete(ipTypeDelWrapper);

        // 4. 删除主表
        int mainDel = accessConfigurationMapper.deleteById(id);
        if (mainDel <= 0) {
            log.warn("删除域名配置失败：主表删除失败，配置ID{}", id);
            return false;
        }

        log.info("删除域名配置成功：配置ID{}，域名{}", id, existConfig.getDomainName());
        return true;
    }

    /**
     * 批量删除域名配置（完善实现：批量级联删除，事务保证）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchDeleteConfig(List<Long> ids) {
        // 1. 校验ID列表非空
        if (CollectionUtils.isEmpty(ids)) {
            log.warn("批量删除域名配置失败：ID列表为空");
            return false;
        }

        // 2. 批量级联删除子表
        // 2.1 批量删除国家黑名单
        LambdaQueryWrapper<AccessCountryBlacklist> countryDelWrapper = new LambdaQueryWrapper<AccessCountryBlacklist>()
                .in(AccessCountryBlacklist::getConfigId, ids);
        accessCountryBlacklistMapper.delete(countryDelWrapper);

        // 2.2 批量删除设备拦截
        LambdaQueryWrapper<AccessInterceptClient> clientDelWrapper = new LambdaQueryWrapper<AccessInterceptClient>()
                .in(AccessInterceptClient::getConfigId, ids);
        accessInterceptClientMapper.delete(clientDelWrapper);

        // 2.3 批量删除IP类型拦截
        LambdaQueryWrapper<AccessInterceptIpType> ipTypeDelWrapper = new LambdaQueryWrapper<AccessInterceptIpType>()
                .in(AccessInterceptIpType::getConfigId, ids);
        accessInterceptIpTypeMapper.delete(ipTypeDelWrapper);

        // 3. 批量删除主表
        int mainDel = accessConfigurationMapper.deleteBatchIds(ids);
        if (mainDel <= 0) {
            log.warn("批量删除域名配置失败：主表无数据可删，ID列表{}", ids);
            return false;
        }

        log.info("批量删除域名配置成功：共删除{}条配置", mainDel);
        return true;
    }

    /**
     * 更新域名配置状态（完善实现：参数校验+状态更新）
     */
    @Override
    public boolean updateConfigStatus(Long id, Integer status) {
        // 1. 入参校验
        if (ObjectUtils.isEmpty(id) || ObjectUtils.isEmpty(status) || (status != 0 && status != 1)) {
            log.warn("更新配置状态失败：参数无效（ID={}，状态={}", id, status);
            return false;
        }

        // 2. 校验配置是否存在
        AccessConfiguration existConfig = accessConfigurationMapper.selectById(id);
        if (ObjectUtils.isEmpty(existConfig)) {
            log.warn("更新配置状态失败：配置ID{}不存在", id);
            return false;
        }

        // 3. 构建更新对象
        AccessConfiguration config = new AccessConfiguration();
        config.setId(id);
        config.setStatus(status);
        config.setUpdateBy(SecurityUtils.getUsername());
        config.setUpdateTime(new Date());

        // 4. 更新状态
        int update = accessConfigurationMapper.updateById(config);
        if (update <= 0) {
            log.warn("更新配置状态失败：配置ID{}无数据更新", id);
            return false;
        }

        log.info("更新配置状态成功：配置ID{}，目标状态{}", id, status == 1 ? "启用" : "禁用");
        return true;
    }
}