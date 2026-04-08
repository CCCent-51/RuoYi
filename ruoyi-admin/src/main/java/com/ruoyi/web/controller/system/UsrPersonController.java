package com.ruoyi.web.controller.system;

import java.util.List;
import javax.servlet.http.HttpServletResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.system.domain.UsrPerson;
import com.ruoyi.system.service.IUsrPersonService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 人员信息Controller
 * 
 * @author ruoyi
 */
@RestController
@RequestMapping("/system/person")
public class UsrPersonController extends BaseController
{
    @Autowired
    private IUsrPersonService usrPersonService;

    /**
     * 查询人员信息列表
     */
    @PreAuthorize("@ss.hasPermi('system:person:list')")
    @GetMapping("/list")
    public TableDataInfo list(UsrPerson usrPerson)
    {
        startPage();
        List<UsrPerson> list = usrPersonService.selectUsrPersonList(usrPerson);
        return getDataTable(list);
    }

    /**
     * 导出人员信息列表
     */
    @PreAuthorize("@ss.hasPermi('system:person:export')")
    @Log(title = "人员信息", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, UsrPerson usrPerson)
    {
        List<UsrPerson> list = usrPersonService.selectUsrPersonList(usrPerson);
        ExcelUtil<UsrPerson> util = new ExcelUtil<UsrPerson>(UsrPerson.class);
        util.exportExcel(response, list, "人员信息数据");
    }

    /**
     * 获取人员信息详细信息
     */
    @PreAuthorize("@ss.hasPermi('system:person:query')")
    @GetMapping(value = "/{personId}")
    public AjaxResult getInfo(@PathVariable("personId") Long personId)
    {
        return success(usrPersonService.selectUsrPersonByPersonId(personId));
    }

    /**
     * 新增人员信息
     */
    @PreAuthorize("@ss.hasPermi('system:person:add')")
    @Log(title = "人员信息", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody UsrPerson usrPerson)
    {
        return toAjax(usrPersonService.insertUsrPerson(usrPerson));
    }

    /**
     * 修改人员信息
     */
    @PreAuthorize("@ss.hasPermi('system:person:edit')")
    @Log(title = "人员信息", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody UsrPerson usrPerson)
    {
        return toAjax(usrPersonService.updateUsrPerson(usrPerson));
    }

    /**
     * 删除人员信息
     */
    @PreAuthorize("@ss.hasPermi('system:person:remove')")
    @Log(title = "人员信息", businessType = BusinessType.DELETE)
	@DeleteMapping("/{personIds}")
    public AjaxResult remove(@PathVariable Long[] personIds)
    {
        return toAjax(usrPersonService.deleteUsrPersonByPersonIds(personIds));
    }
}
