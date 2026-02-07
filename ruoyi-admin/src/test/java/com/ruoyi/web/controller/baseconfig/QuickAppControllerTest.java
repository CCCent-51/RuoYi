package com.ruoyi.web.controller.baseconfig;

import com.alibaba.fastjson2.JSON;
import com.ruoyi.system.domain.QuickApp;
import com.ruoyi.system.service.IQuickAppService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.core.domain.entity.SysUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 快应用管理-应用列表 单元测试 (方案B: 纯Mock单元测试)
 */
public class QuickAppControllerTest {

    private MockMvc mockMvc;

    @Mock
    private IQuickAppService quickAppService;

    @InjectMocks
    private QuickAppController quickAppController;

    private QuickApp testApp;

    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(quickAppController).build();

        // 模拟登录态
        LoginUser loginUser = new LoginUser();
        SysUser user = new SysUser();
        user.setUserId(1L);
        user.setUserName("admin");
        loginUser.setUser(user);
        loginUser.setPermissions(new HashSet<>());
        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(loginUser, null, new ArrayList<>());
        SecurityContextHolder.getContext().setAuthentication(authentication);

        testApp = new QuickApp();
        testApp.setAppId(1L);
        testApp.setAppName("测试应用");
        testApp.setAppBundle("com.test.app");
        testApp.setAppBundleShort("testapp");
    }

    @Test
    public void testList() throws Exception {
        List<QuickApp> list = new ArrayList<>();
        list.add(testApp);
        when(quickAppService.selectQuickAppList(any(QuickApp.class))).thenReturn(list);

        mockMvc.perform(get("/baseconfig/quickapp/list")
                .param("appName", "测试"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.rows").isArray());
    }

    @Test
    public void testAddQuickAppSuccess() throws Exception {
        when(quickAppService.checkBundleExists(eq("com.test.app"), any())).thenReturn(false);
        when(quickAppService.insertQuickApp(any(QuickApp.class))).thenReturn(1);

        mockMvc.perform(post("/baseconfig/quickapp")
                .contentType(MediaType.APPLICATION_JSON)
                .content(JSON.toJSONString(testApp)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    public void testAddQuickAppDuplicate() throws Exception {
        // 测试包名重复
        when(quickAppService.checkBundleExists(eq("com.test.app"), any())).thenReturn(true);

        mockMvc.perform(post("/baseconfig/quickapp")
                .contentType(MediaType.APPLICATION_JSON)
                .content(JSON.toJSONString(testApp)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.msg").value("应用包名已存在，请更换"));

        // 测试包名缩写重复
        when(quickAppService.checkBundleExists(any(), any())).thenReturn(false);
        when(quickAppService.checkBundleShortExists(eq("testapp"), any())).thenReturn(true);

        mockMvc.perform(post("/baseconfig/quickapp")
                .contentType(MediaType.APPLICATION_JSON)
                .content(JSON.toJSONString(testApp)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.msg").value("包名缩写已存在，请更换"));
    }

    @Test
    public void testEditQuickAppSuccess() throws Exception {
        when(quickAppService.selectQuickAppByAppId(1L)).thenReturn(testApp);
        when(quickAppService.checkBundleShortExists(any(), any())).thenReturn(false);
        when(quickAppService.updateQuickApp(any(QuickApp.class))).thenReturn(1);

        QuickApp updateApp = new QuickApp();
        updateApp.setAppId(1L);
        updateApp.setAppName("新名称");
        updateApp.setAppBundle("com.test.app");

        mockMvc.perform(put("/baseconfig/quickapp")
                .contentType(MediaType.APPLICATION_JSON)
                .content(JSON.toJSONString(updateApp)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    public void testEditQuickAppBundleModified() throws Exception {
        when(quickAppService.selectQuickAppByAppId(1L)).thenReturn(testApp);

        QuickApp updateApp = new QuickApp();
        updateApp.setAppId(1L);
        updateApp.setAppBundle("com.new.bundle"); // 修改了包名

        mockMvc.perform(put("/baseconfig/quickapp")
                .contentType(MediaType.APPLICATION_JSON)
                .content(JSON.toJSONString(updateApp)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.msg").value("应用包名不允许修改"));
    }

    @Test
    public void testRemove() throws Exception {
        when(quickAppService.deleteQuickAppByAppId(1L)).thenReturn(1);

        mockMvc.perform(delete("/baseconfig/quickapp/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }
}
