package com.ruoyi.web.controller.business;


import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.bean.BeanUtils;
import com.ruoyi.system.business.domain.BizCustomer;
import com.ruoyi.system.business.domain.dto.BizCustomerAddDTO;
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

    @PreAuthorize("@ss.hasPermi('business:customer:list')")
    @GetMapping("/list")
    public TableDataInfo list(BizCustomer customer)
    {
        startPage();
        List<BizCustomer> list = customerService.selectCustomerList(customer);
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('business:customer:add')")
    @Log(title = "客户管理", businessType = BusinessType.INSERT)
    @PostMapping("/add")
    public AjaxResult add(@RequestBody BizCustomerAddDTO addDto){
        BizCustomer customer = new BizCustomer();
        BeanUtils.copyProperties(addDto, customer);
        return toAjax(customerService.insertCustomer(customer));
    }

    @PreAuthorize("@ss.hasPermi('business:customer:edit')")
    @Log(title="客户管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody BizCustomer customer){
        return new AjaxResult();
    }

    @PreAuthorize("@ss.hasPermi('business:customer:remove')")
    @Log(title="客户管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{customerIds}")
    public AjaxResult remove(@PathVariable Long[] customerIds){
        return AjaxResult.success();
    }


}
