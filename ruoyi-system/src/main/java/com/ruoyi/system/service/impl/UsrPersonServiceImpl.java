package com.ruoyi.system.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.system.mapper.UsrPersonMapper;
import com.ruoyi.system.domain.UsrPerson;
import com.ruoyi.system.service.IUsrPersonService;
import com.ruoyi.common.utils.DateUtils;

/**
 * 人员信息Service业务层处理
 * 
 * @author ruoyi
 */
@Service
public class UsrPersonServiceImpl implements IUsrPersonService 
{
    @Autowired
    private UsrPersonMapper usrPersonMapper;

    /**
     * 查询人员信息
     * 
     * @param personId 人员信息主键
     * @return 人员信息
     */
    @Override
    public UsrPerson selectUsrPersonByPersonId(Long personId)
    {
        return usrPersonMapper.selectUsrPersonByPersonId(personId);
    }

    /**
     * 查询人员信息列表
     * 
     * @param usrPerson 人员信息
     * @return 人员信息
     */
    @Override
    public List<UsrPerson> selectUsrPersonList(UsrPerson usrPerson)
    {
        return usrPersonMapper.selectUsrPersonList(usrPerson);
    }

    /**
     * 新增人员信息
     * 
     * @param usrPerson 人员信息
     * @return 结果
     */
    @Override
    public int insertUsrPerson(UsrPerson usrPerson)
    {
        usrPerson.setCreateTime(DateUtils.getNowDate());
        return usrPersonMapper.insertUsrPerson(usrPerson);
    }

    /**
     * 修改人员信息
     * 
     * @param usrPerson 人员信息
     * @return 结果
     */
    @Override
    public int updateUsrPerson(UsrPerson usrPerson)
    {
        usrPerson.setUpdateTime(DateUtils.getNowDate());
        return usrPersonMapper.updateUsrPerson(usrPerson);
    }

    /**
     * 批量删除人员信息
     * 
     * @param personIds 需要删除的人员信息主键
     * @return 结果
     */
    @Override
    public int deleteUsrPersonByPersonIds(Long[] personIds)
    {
        return usrPersonMapper.deleteUsrPersonByPersonIds(personIds);
    }

    /**
     * 删除人员信息信息
     * 
     * @param personId 人员信息主键
     * @return 结果
     */
    @Override
    public int deleteUsrPersonByPersonId(Long personId)
    {
        return usrPersonMapper.deleteUsrPersonByPersonId(personId);
    }
}
