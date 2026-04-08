package com.ruoyi.system.mapper;

import java.util.List;
import com.ruoyi.system.domain.UsrPerson;

/**
 * 人员信息Mapper接口
 * 
 * @author ruoyi
 */
public interface UsrPersonMapper 
{
    /**
     * 查询人员信息
     * 
     * @param personId 人员信息主键
     * @return 人员信息
     */
    public UsrPerson selectUsrPersonByPersonId(Long personId);

    /**
     * 查询人员信息列表
     * 
     * @param usrPerson 人员信息
     * @return 人员信息集合
     */
    public List<UsrPerson> selectUsrPersonList(UsrPerson usrPerson);

    /**
     * 新增人员信息
     * 
     * @param usrPerson 人员信息
     * @return 结果
     */
    public int insertUsrPerson(UsrPerson usrPerson);

    /**
     * 修改人员信息
     * 
     * @param usrPerson 人员信息
     * @return 结果
     */
    public int updateUsrPerson(UsrPerson usrPerson);

    /**
     * 删除人员信息
     * 
     * @param personId 人员信息主键
     * @return 结果
     */
    public int deleteUsrPersonByPersonId(Long personId);

    /**
     * 批量删除人员信息
     * 
     * @param personIds 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteUsrPersonByPersonIds(Long[] personIds);
}
