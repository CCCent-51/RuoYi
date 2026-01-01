package com.ruoyi.system.service;

import com.ruoyi.system.domain.vo.SysUserConfigVO;
import com.ruoyi.system.domain.dto.ConfigSubmitDTO;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 用户配置服务接口
 */
public interface ISysUserConfigService {
    /**
     * 获取用户聚合配置
     * @param username 用户名
     * @return 配置聚合VO
     */
    SysUserConfigVO getUserConfig(String username);

    /**
     * 保存/更新用户配置（整合主表+明细表）
     * @param dto 配置提交DTO
     * @return 操作结果
     */
    boolean saveOrUpdateUserConfig(ConfigSubmitDTO dto);

    /**
     * 导出用户配置
     * @param username 用户名
     * @param response 响应对象
     * @throws IOException 异常
     */
    void exportUserConfig(String username, HttpServletResponse response) throws IOException;

    /**
     * 导入用户配置
     * @param file 上传文件
     * @return 操作结果
     * @throws Exception 异常
     */
    boolean importUserConfig(MultipartFile file) throws Exception;
}