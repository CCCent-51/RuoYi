package com.ruoyi.system.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.core.domain.PageResult;
import com.ruoyi.system.domain.AccessNumLog;
import com.ruoyi.system.domain.Fish;
import com.ruoyi.system.domain.UserSession;
import com.ruoyi.system.domain.dto.TrackDataDTO;
import com.ruoyi.system.domain.dto.TrackQueryDTO;

import java.util.List;

public interface ITrackDataService {
    PageResult<TrackDataDTO> pageQuery(TrackQueryDTO query);

    void deleteByIds(List<String> sessionIds);

    void clearAll();

    List<UserSession> list(LambdaQueryWrapper<UserSession> objectLambdaQueryWrapper);

    long count(LambdaQueryWrapper<UserSession> objectLambdaQueryWrapper);
}
