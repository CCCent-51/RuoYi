package com.ruoyi.web.controller.hai;

import com.ruoyi.common.utils.Result;
import com.ruoyi.system.domain.AccessConfiguration;
import com.ruoyi.system.service.AccessConfigurationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/domain")
public class AccessConfigurationController {

    @Autowired
    private AccessConfigurationService accessConfigurationService;

    @RequestMapping("/addConfig")
    public Result<?> addConfig(AccessConfiguration config) {
        return accessConfigurationService.addConfig(config);
    }
}
