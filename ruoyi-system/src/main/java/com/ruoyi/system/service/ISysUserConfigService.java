package com.ruoyi.system.service;

import com.ruoyi.system.domain.SysUserConfig;
import com.ruoyi.system.domain.dto.ConfigSubmitDTO;
import org.springframework.web.multipart.MultipartFile;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

public interface ISysUserConfigService {
    /**
     * 获取用户配置（按用户名）
     * @param username 用户名
     * @return 配置信息
     */
    SysUserConfig getUserConfig(String username);

    /**
     * 保存/更新用户配置
     * @param dto 前端提交的配置DTO
     * @return 是否成功
     */
    boolean saveOrUpdateUserConfig(ConfigSubmitDTO dto);

    /**
     * 导出用户配置（JSON格式文件）
     * @param username 用户名
     * @param response 响应对象（用于下载文件）
     * @throws IOException 流异常
     */
    void exportUserConfig(String username, HttpServletResponse response) throws IOException;

    /**
     * 导入配置（覆盖当前用户配置）
     * @param file 上传的配置文件（JSON格式）
     * @return 是否成功
     * @throws Exception 异常
     */
    boolean importUserConfig(MultipartFile file) throws Exception;
}
