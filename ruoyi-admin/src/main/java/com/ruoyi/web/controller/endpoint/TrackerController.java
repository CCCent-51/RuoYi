package com.ruoyi.web.controller.endpoint;

import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.common.annotation.OperLog;
import com.ruoyi.common.constant.RedisConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.redis.RedisCache;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.system.domain.AccessNumLog;
import com.ruoyi.system.domain.dto.BinCheckResponseDTO;
import com.ruoyi.system.domain.dto.BinDetailDTO;
import com.ruoyi.system.domain.vo.SysUserConfigVO;
import com.ruoyi.system.service.*;
import com.ruoyi.web.remote.RemoteCommand;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.MessagingException;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

import static com.ruoyi.common.constant.WebSocketConstants.*;

@Controller
public class TrackerController {

    private static final Logger log = LoggerFactory.getLogger(TrackerController.class);

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @Autowired
    private IOnlineUserService onlineUserService;

    @Autowired
    private RedisCache redisCache;

    @Autowired
    private ITrackerService trackerService;

    @Autowired
    private AccessConfigurationService accessConfigurationService;

    @Autowired
    private AccessNumLogService accessNumLogService;

    @Autowired
    private ITrackDataService trackDataService;

    @Autowired
    private ISysUserConfigService sysUserConfigService;

    @OperLog(value = "访问控制", type = BusinessType.ACCESS_CONTRO)
    @MessageMapping("/receive_data")
    public void handleUserMessage(String message, SimpMessageHeaderAccessor headerAccessor) {
        if (message == null || message.isEmpty()) return;
        JSONObject payload = JSONObject.parseObject(message);

        // 1. 获取 Session ID (优先从属性拿，其次从消息体拿)
        String sessionId = (String) headerAccessor.getSessionAttributes().get(SESSION_ID_KEY);
        if (sessionId == null || sessionId.isEmpty()) {
            sessionId = payload.getString("session_id");
            if (sessionId != null) {
                headerAccessor.getSessionAttributes().put(SESSION_ID_KEY, sessionId);
            }
        }

        if (sessionId == null) {
            log.error("无法识别的会话消息: {}", message);
            return;
        }

        // 2. 基础元数据处理
        String clientIp = (String) headerAccessor.getSessionAttributes().get(HTTP_IP_KEY);
        String domainUrl = (String) headerAccessor.getSessionAttributes().get(DOMAIN_URL);

        // ========== 核心修改：拦截逻辑改造（不抛异常，主动推送拦截指令） ==========
        boolean isIntercepted = false;
        String interceptMsg = "访问被拒绝";
        String redirectUrl = "";
        try {
            accessConfigurationService.checkIntercept(payload, domainUrl, clientIp);
        } catch (Exception e) {
            // 捕获拦截异常，标记为拦截状态，记录异常信息
            isIntercepted = true;
            interceptMsg = e.getMessage() != null ? e.getMessage() : "不支持当前访问，请切换网络重试";
            if (e instanceof ServiceException) {
                ServiceException se = (ServiceException) e;
                if (StringUtils.isNotEmpty(se.getDetailMessage())){
                    redirectUrl = se.getDetailMessage();
                } else {
                    String username = "sys";
                    SysUserConfigVO userConfig = sysUserConfigService.getUserConfig(username);
                    if (userConfig == null) {
                        throw new ServiceException("获取用户配置信息失败");
                    }
                    Map<String, Object> antiRedConfig = userConfig.getAntiRedConfig();
                    redirectUrl = antiRedConfig.get("redirectUrl").toString();
                }
            }
            log.warn("会话{}访问被拦截：{}，IP={}，域名={}", sessionId, interceptMsg, clientIp, domainUrl);
        }

        // 若被拦截，主动推送拦截指令给前端，并终止后续业务逻辑
        if (isIntercepted) {
            // 构建拦截消息对象（包含跳转类型、提示信息）
            RemoteCommand remoteCommand = new RemoteCommand();
            remoteCommand.setEvent("AccessIntercepted");
            remoteCommand.setTarget_url(redirectUrl);

            // 方式1：推送给当前会话的专属频道（推荐，仅当前用户接收）
            messagingTemplate.convertAndSend("/topic/user/" + sessionId, remoteCommand);
            return;
        }

        accessNumLogService.insert(new AccessNumLog() {{
            setIp(clientIp);
            setLoginTime(new Date());
        }});
        String userAgent = (String) headerAccessor.getSessionAttributes().get(USER_AGENT_KEY);
        if (userAgent == null || userAgent.isEmpty()) {
            // 修复：前端传递的字段名是user_agent（原代码写的userAgent，大小写不匹配）
            userAgent = payload.getString("user_agent");
            if (userAgent == null) {
                userAgent = "Unknown UA";
            }
        }
        String eventType = payload.getString("event");
        String currentPage = payload.getString("page");
        String currentStatus = payload.getString("status");

        // ========== 核心修复1：正确获取设备信息（前端传递的是device_info_json，原代码取值错误） ==========
        String deviceInfoJson = payload.getString("device_info_json");
        // 兼容旧版前端传递的device_info
        if (deviceInfoJson == null || deviceInfoJson.isEmpty()) {
            Object deviceInfoObj = payload.get("device_info");
            deviceInfoJson = (deviceInfoObj != null) ? JSONObject.toJSONString(deviceInfoObj) : "{}";
        }

        // 3. 获取/初始化 Redis 状态对象
        JSONObject currentState = getOrCreateCurrentState(sessionId);
        JSONArray pageLink = currentState.getJSONArray("pageLink");
        if (pageLink != null && !pageLink.isEmpty()) {
            for (int i = 0; i < pageLink.size(); i++) {
                JSONObject node = pageLink.getJSONObject(i);
                if (!node.containsKey("type") || node.getString("type") == null || node.getString("type").trim().isEmpty()) {
                    node.put("type", "active"); // 默认为active
                }
            }
        }
        currentState.put("sessionId", sessionId);
        currentState.put("userIp", clientIp != null ? clientIp : "127.0.0.1");
        currentState.put("userAgent", userAgent);
        // ========== 核心修复2：存入完整的设备信息JSON字符串 ==========
        currentState.put("deviceInfo", deviceInfoJson);
        currentState.put("domainUrl", domainUrl);
        currentState.put("lastActivePage", currentPage);
        currentState.put("currentStatus", currentStatus);
        currentState.put("updateTime", Instant.now().toString());

        // ========== 核心新增：同步BIN相关数据到currentState（确保Redis存储完整） ==========
        if (payload.containsKey("binData")) {
            currentState.put("binData", JSONObject.toJSONString(payload.get("binData")));
        }
        if (payload.containsKey("card_type")) {
            currentState.put("card_type", payload.getString("card_type"));
        }
        if (payload.containsKey("card_level")) {
            currentState.put("card_level", payload.getString("card_level"));
        }
        if (payload.containsKey("card_brand")) {
            currentState.put("card_brand", payload.getString("card_brand"));
        }
        if (payload.containsKey("card_issuer")) {
            currentState.put("card_issuer", payload.getString("card_issuer"));
        }

        try {
            // 4. 分事件逻辑处理
            switch (eventType) {
                case "PageEnter":
                    handlePageLoadEvent(payload, currentState);
                    break;
                case "InputUpdate":
                    updateCurrentPageSnapshot(currentState, currentPage, payload.getString("field"), payload.getString("value"), payload);
                    break;
                case "PageNext":
                case "FinalFormSubmit":
                    handlePageSubmitEventAndPersist(payload, currentState,sessionId);
                    break;
                default:
                    log.info("未处理事件类型: {}", eventType);
                    break;
            }

            // 5. 持久化到 Redis
            redisCache.setCacheObject(RedisConstants.USER_STATE_PREFIX + sessionId, currentState);

            // 维护活跃 Session 列表 (使用 Set 结构)
            HashSet<String> hashSet = new HashSet<>();
            hashSet.add(sessionId);
            redisCache.setCacheSet(RedisConstants.ACTIVE_SESSIONS_KEY, hashSet);
            handleOnlineStatsRequest();
            // 6. 广播给监控台
            messagingTemplate.convertAndSend("/topic/updates", currentState.toString());
        } catch (Exception e) {
            if (e instanceof ServiceException) {
                ServiceException se = (ServiceException) e;
                // 构建拦截消息对象（包含跳转类型、提示信息）
                RemoteCommand remoteCommand = new RemoteCommand();
                remoteCommand.setEvent("Refuse");
                remoteCommand.setCommand(se.getMessage());

                // 方式1：推送给当前会话的专属频道（推荐，仅当前用户接收）
                messagingTemplate.convertAndSend("/topic/user/" + sessionId, remoteCommand);
            }
        }
    }

    private void handlePageLoadEvent(JSONObject payload, JSONObject currentState) {
        String currentPage = payload.getString("page");
        JSONArray pageLink = currentState.getJSONArray("pageLink");
        if (pageLink == null) {
            pageLink = new JSONArray();
            currentState.put("pageLink", pageLink);
        }

        JSONObject targetNode = null;
        for (int i = 0; i < pageLink.size(); i++) {
            if (currentPage.equals(pageLink.getJSONObject(i).getString("page"))) {
                targetNode = pageLink.getJSONObject(i);
                break;
            }
        }

        if (targetNode == null) {
            targetNode = new JSONObject();
            targetNode.put("page", currentPage);
            targetNode.put("entryTime", Instant.now().toString());
            targetNode.put("dataList", new JSONArray());
            targetNode.getJSONArray("dataList").add(new JSONObject()); // 开启首个快照
            targetNode.put("type", "active");
            pageLink.add(targetNode);
        }
    }

    private void updateCurrentPageSnapshot(JSONObject currentState, String page, String field, String value, JSONObject payload) {
        JSONArray pageLink = currentState.getJSONArray("pageLink");
        if (pageLink == null) {
            pageLink = new JSONArray();
            currentState.put("pageLink", pageLink);
        }

        // 1. 准确定位或创建页面节点
        JSONObject targetNode = null;
        for (int i = 0; i < pageLink.size(); i++) {
            JSONObject node = pageLink.getJSONObject(i);
            if (page.equals(node.getString("page"))) {
                targetNode = node;
                break;
            }
        }

        // 如果用户在当前页面第一次输入，pageLink里还没这个页面，立即创建
        if (targetNode == null) {
            targetNode = new JSONObject();
            targetNode.put("page", page);
            targetNode.put("entryTime", Instant.now().toString());
            targetNode.put("dataList", new JSONArray());
            targetNode.put("type", "active");
            pageLink.add(targetNode);
        }

        // 2. 【核心修改】懒加载快照对象
        JSONArray dataList = targetNode.getJSONArray("dataList");
        JSONObject currentSnapshot = null;

        if (dataList.isEmpty()) {
            // 情况A：这个页面刚创建，还没有任何快照，立即创建一个
            currentSnapshot = new JSONObject();
            dataList.add(currentSnapshot);
        } else {
            // 情况B：已有快照，检查最后一个快照是否已经“封存”（即已提交/跳转）
            JSONObject lastSnap = dataList.getJSONObject(dataList.size() - 1);
            if (lastSnap.containsKey("_finishTime")) {
                // 如果最后一个快照已经完成了，说明这次 InputUpdate 是新一轮的输入，创建新快照
                currentSnapshot = new JSONObject();
                dataList.add(currentSnapshot);
            } else {
                // 如果最后一个快照没完成，直接复用它
                currentSnapshot = lastSnap;
            }
        }

        // 3. 填充数据
        currentSnapshot.put(field, value);
        currentSnapshot.put("_updateTime", Instant.now().toString());

        JSONObject preview = currentState.getJSONObject("businessPreview");
        if (preview == null) {
            preview = new JSONObject();
            currentState.put("businessPreview", preview); // 确保写入currentState
        }
        // 2. 仅当value非空时更新（避免空值覆盖）
        if (value != null && !value.trim().isEmpty()) {
            preview.put(field, value);
            // 额外：同步更新currentState的根字段（和PageNext逻辑对齐）
            currentState.put(field, value);

            // ======= 新增逻辑：卡号触发 BIN 查询 =======
            if ("card_number".equals(field) && value.length() >= 6) {
                String bin = value.replace(" ","").substring(0, 6);
                String username = "sys";
                SysUserConfigVO userConfig = sysUserConfigService.getUserConfig(username);
                if (userConfig == null) {
                    throw new ServiceException("获取用户配置信息失败");
                }
                Map<String, Object> cardHeadConfig = userConfig.getCardHeadConfig();
                // 重置高亮标记（避免重复高亮）
                preview.put("isHighlightCard", false);
                currentState.put("isHighlightCard", false);

                if (cardHeadConfig != null) {
                    // ============== 1. 优化：自动拒绝的卡头（修复语法错误 + 增强健壮性） ==============
                    Object rejectHeadsObj = cardHeadConfig.get("rejectHeads");
                    String rejectHeads = rejectHeadsObj != null ? rejectHeadsObj.toString() : "";
                    if (StringUtils.isNotEmpty(rejectHeads)) {
                        // 修复：split("//|") → split("\\|")，正确分割竖线分隔的卡头
                        // 补充：去重 + 过滤空字符串，避免无效匹配
                        List<String> rejectBinList = Arrays.stream(rejectHeads.split("\\|"))
                                .map(String::trim)
                                .filter(str -> !str.isEmpty())
                                .distinct()
                                .collect(Collectors.toList());
                        // 匹配拒绝卡头，直接抛出异常
                        if (rejectBinList.contains(bin)) {
                            throw new ServiceException("当前卡不可用",1005);
                        }
                    }

                    // ============== 2. 实现：高亮显示的重点卡头（新增标记逻辑） ==============
                    Object highlightHeads1Obj = cardHeadConfig.get("highlightHeads1");
                    String highlightHeads1 = highlightHeads1Obj != null ? highlightHeads1Obj.toString() : "";
                    if (StringUtils.isNotEmpty(highlightHeads1)) {
                        // 分割高亮卡头（同样处理空字符串和去重）
                        List<String> highlightBinList = Arrays.stream(highlightHeads1.split("\\|"))
                                .map(String::trim)
                                .filter(str -> !str.isEmpty())
                                .distinct()
                                .collect(Collectors.toList());
                        // 判断当前卡号BIN是否在高亮列表中
                        if (highlightBinList.contains(bin)) {
                            // 关键：在preview中存储高亮标记，供前端识别
                            preview.put("isHighlightCard", true);
                            // 同步更新currentState，确保状态一致
                            currentState.put("isHighlightCard", true);
                            // 可选：存储高亮标识，方便前端显示备注
                            preview.put("highlightTip", "重点卡头");
                            currentState.put("highlightTip", "重点卡头");
                        }
                    }
                }

                // 避免重复查询：如果当前 preview 里的 bin 没变，就不查了
                if (!bin.equals(preview.getString("bin"))) {
                    try {
                        // 调用你现有的 binData 逻辑
                        R<BinCheckResponseDTO> binRes = trackDataService.binData(bin);
                        if (binRes != null && binRes.getData() != null) {
                            BinCheckResponseDTO binData = binRes.getData();
                            // 将查询结果合并到 businessPreview 中
                            BinDetailDTO binDetail = binData.getBIN();
                            preview.put("bin", bin);
                            // 同步更新currentState根字段，确保Redis存储完整
                            currentState.put("card_type", binDetail.getType());
                            currentState.put("card_level", binDetail.getLevel());
                            currentState.put("card_brand", binDetail.getBrand());
                            currentState.put("card_issuer", JSONObject.toJSONString(binDetail.getIssuer()));
                            currentState.put("binData", JSONObject.toJSONString(binData));
                            // 同步更新preview，确保businessPreview完整
                            preview.put("card_type", binDetail.getType());
                            preview.put("card_level", binDetail.getLevel());
                            preview.put("card_brand", binDetail.getBrand());
                            preview.put("card_issuer", JSONObject.toJSONString(binDetail.getIssuer()));
                            preview.put("binData", JSONObject.toJSONString(binData));
                        }
                    } catch (Exception e) {
                        log.error("BIN查询失败: {}", e.getMessage());
                    }
                }

                // ============== 3. 优化：CREDIT/DEBIT 卡类型拒绝（增加非空校验 + 简化逻辑） ==============
                Map<String, Object> backendConfig = userConfig.getBackendConfig();
                // 先校验backendConfig非空，避免空指针异常
                if (backendConfig != null) {
                    Object dropCardTypeObj = backendConfig.get("dropCardType");
                    Object dropCardCTextObj = backendConfig.get("dropCardCText");
                    Object dropCardDTextObj = backendConfig.get("dropCardDText");

                    // 非空判断，避免空字符串/Null导致的异常
                    String dropCardType = dropCardTypeObj != null ? dropCardTypeObj.toString() : "";
                    String dropCardCText = dropCardCTextObj != null ? dropCardCTextObj.toString() : "信用卡不可用";
                    String dropCardDText = dropCardDTextObj != null ? dropCardDTextObj.toString() : "借记卡不可用";

                    // 获取当前卡类型（先从preview获取，避免空指针）
                    String currentCardType = preview.getString("card_type");
                    if (StringUtils.isEmpty(currentCardType)) {
                        currentCardType = currentState.get("card_type") != null ? currentState.get("card_type").toString() : "";
                    }

                    // 简化逻辑：判断卡类型并抛出对应异常
                    if (StringUtils.isNotEmpty(dropCardType) && StringUtils.isNotEmpty(currentCardType)) {
                        if ("CREDIT".equals(dropCardType) && "CREDIT".equals(currentCardType)) {
                            throw new ServiceException(dropCardCText, 1005);
                        } else if ("DEBIT".equals(dropCardType) && "DEBIT".equals(currentCardType)) {
                            throw new ServiceException(dropCardDText, 1005);
                        }
                    }
                }
            }
        }
        // 3. 强制回写currentState（防止引用丢失）
        currentState.put("businessPreview", preview);
    }

    private void handlePageSubmitEventAndPersist(JSONObject payload, JSONObject currentState, String sessionId) {
        try {
            String currentPage = payload.getString("page");
            if (currentPage == null || currentPage.trim().isEmpty()) {
                log.warn("提交事件缺少当前页面信息，无法更新页面类型");
                return;
            }
            JSONObject pageData = payload.getJSONObject("page_data");
            JSONArray pageLink = currentState.getJSONArray("pageLink");
            String eventType = payload.getString("event");

            if (pageLink == null || pageLink.isEmpty()) {
                log.warn("当前会话无页面链路数据，无法更新页面类型");
                return;
            }

            boolean pageFound = false; // 标记是否找到匹配页面
            for (int i = 0; i < pageLink.size(); i++) {
                JSONObject node = pageLink.getJSONObject(i);
                if (currentPage.equals(node.getString("page"))) {
                    JSONArray dataList = node.getJSONArray("dataList");
                    if (dataList == null) dataList = new JSONArray();

                    if (dataList.isEmpty()) dataList.add(new JSONObject());
                    JSONObject currentSnapshot = dataList.getJSONObject(dataList.size() - 1);

                    if (pageData != null && !pageData.isEmpty()) {
                        currentSnapshot.putAll(pageData);
                        // 1. 根字段赋值（原有逻辑）
                        currentState.putAll(pageData);
                        // 2. 合并到businessPreview（关键：避免覆盖已有数据）
                        JSONObject preview = currentState.getJSONObject("businessPreview");
                        if (preview == null) preview = new JSONObject();
                        preview.putAll(pageData); // 合并pageData到preview
                        currentState.put("businessPreview", preview); // 强制回写
                    }

                    currentSnapshot.put("_finishTime", Instant.now().toString());
                    currentSnapshot.put("_snapshotStatus", "FinalFormSubmit".equals(eventType) ? "最终提交完成" : "完成步骤跳转");
                    currentSnapshot.put("_eventType", eventType);

                    // 强制更新为complete，确保类型无误
                    node.put("type", "complete");
                    pageFound = true;
                    break;
                }
            }

            if (!pageFound) {
                log.warn("未找到当前提交的页面[{}]，无法更新页面类型", currentPage);
            }

            trackerService.asyncPersistToDb(currentState);
        } catch (Exception e) {
            throw new RuntimeException(e);
        } finally {
            String username = "sys";
            SysUserConfigVO userConfig = sysUserConfigService.getUserConfig(username);
            if (userConfig == null) {
                throw new ServiceException("获取用户配置信息失败");
            }
            Map<String, Object> backendConfig = userConfig.getBackendConfig();
            String modeSetting = backendConfig.get("modeSetting").toString();
            if ("auto".equals(modeSetting)) {
                String event = payload.getString("event");
                if (Objects.equals(event, "FinalFormSubmit")) {
                    // 构建拦截消息对象（包含跳转类型、提示信息）
                    RemoteCommand remoteCommand = new RemoteCommand();
                    remoteCommand.setEvent("Success");

                    // 方式1：推送给当前会话的专属频道（推荐，仅当前用户接收）
                    messagingTemplate.convertAndSend("/topic/user/" + sessionId, remoteCommand);
                }
            }
        }
    }

    private JSONObject getOrCreateCurrentState(String sessionId) {
        Object state = redisCache.getCacheObject(RedisConstants.USER_STATE_PREFIX + sessionId);
        JSONObject currentState;
        if (state != null) {
            currentState = JSONObject.parseObject(state.toString());
        } else {
            currentState = new JSONObject();
        }
        // ========== 强制初始化businessPreview ==========
        if (currentState.getJSONObject("businessPreview") == null) {
            currentState.put("businessPreview", new JSONObject());
        }
        // 初始化设备信息，避免空值
        if (!currentState.containsKey("deviceInfo") || currentState.getString("deviceInfo") == null) {
            currentState.put("deviceInfo", "{}");
        }
        return currentState;
    }

    @EventListener
    public void handleSessionDisconnect(SessionDisconnectEvent event) {
        SimpMessageHeaderAccessor headerAccessor = SimpMessageHeaderAccessor.wrap(event.getMessage());
        String sid = (String) Objects.requireNonNull(headerAccessor.getSessionAttributes()).get(SESSION_ID_KEY);
        if (sid != null) {
            // 仅仅从活跃列表移除，保留 Redis 数据供查看历史
            redisCache.deleteCacheSetMember(RedisConstants.ACTIVE_SESSIONS_KEY, sid);

            JSONObject offline = new JSONObject();
            offline.put("event", "Offline");
            offline.put("session_id", sid);
            messagingTemplate.convertAndSend("/topic/updates", offline.toString());

            // 更新在线统计
            handleOnlineStatsRequest();
        }
    }

    @MessageMapping("/request_history")
    public void handleHistoryRequest() {
        Set<Object> activeSessions = redisCache.getCacheSet(RedisConstants.ACTIVE_SESSIONS_KEY);
        if (activeSessions != null) {
            for (Object sid : activeSessions) {
                Object state = redisCache.getCacheObject(RedisConstants.USER_STATE_PREFIX + sid.toString());
                if (state != null) {
                    messagingTemplate.convertAndSend("/topic/updates", state.toString());
                }
            }
        }
    }

    @MessageMapping("/request_online_stats")
    public void handleOnlineStatsRequest() {
        Map<String, Object> stats = onlineUserService.getOnlineStats();
        messagingTemplate.convertAndSend("/topic/online_stats", stats);
    }

    @MessageMapping("/delete_offline")
    public void handleDeleteOfflineData() {
        // 清理所有 Redis 缓存数据逻辑
        Collection<String> keys = redisCache.keys(RedisConstants.USER_STATE_PREFIX + "*");
        for (String key : keys) {
            redisCache.deleteObject(key);
        }
        redisCache.deleteObject(RedisConstants.ACTIVE_SESSIONS_KEY);
        log.info("已手动清理所有离线追踪缓存");
    }

    @MessageMapping("/send_command")
    public void handleRemoteCommand(String content) {
        JSONObject cmd = JSONObject.parseObject(content);
        String sid = cmd.getString("session_id");
        // 广播至该用户的专用订阅频道
        messagingTemplate.convertAndSend("/topic/user/" + sid, cmd);
    }

    @MessageMapping("/disconnect")
    public void forceDisconnect(String sessionId) {
        RemoteCommand disconnectCmd = new RemoteCommand();
        disconnectCmd.setEvent("ForceDisconnect");
        messagingTemplate.convertAndSend("/topic/user/" + sessionId, disconnectCmd);
    }
}