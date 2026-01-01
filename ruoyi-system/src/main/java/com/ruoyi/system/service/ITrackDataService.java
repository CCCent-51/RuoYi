package com.ruoyi.system.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.core.domain.PageResult;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.system.domain.UserSession;
import com.ruoyi.system.domain.dto.BinCheckResponseDTO;
import com.ruoyi.system.domain.dto.TrackDataDTO;
import com.ruoyi.system.domain.dto.TrackQueryDTO;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

public interface ITrackDataService {
    PageResult<TrackDataDTO> pageQuery(TrackQueryDTO query);

    void deleteByIds(List<String> sessionIds);

    void clearAll();

    List<UserSession> list(LambdaQueryWrapper<UserSession> objectLambdaQueryWrapper);

    long count(LambdaQueryWrapper<UserSession> objectLambdaQueryWrapper);

    void exportData(TrackQueryDTO query, HttpServletResponse response);

    R<BinCheckResponseDTO> binData(String bin);
}
