package com.ruoyi.web.controller.business;


import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.system.business.domain.BizCustomer;
import com.ruoyi.system.business.service.IBizCustomerService;
import com.ruoyi.system.service.ISysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户信息
 * 
 * @author ruoyi
 */
@RestController
@RequestMapping("/business/customer")
public class BizCustomerController extends BaseController
{
    @Autowired
    private IBizCustomerService customerService;

    /**
     * 获取用户列表
     */

    @PreAuthorize("@ss.hasPermi('system:user:list')")
    @GetMapping("/list")
    public TableDataInfo list(BizCustomer customer)
    {
        startPage();
        List<BizCustomer> list = customerService.selectCustomerList(customer);
        return getDataTable(list);
    }

    }
