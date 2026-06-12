package com.ruoyi.web.controller.reading;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.system.service.reading.IReadCheckinService;

@RestController
@RequestMapping("/reading/dashboard")
public class ReadDashboardController extends BaseController
{
    @Autowired
    private IReadCheckinService checkinService;

    @PreAuthorize("@ss.hasPermi('reading:dashboard:view')")
    @GetMapping
    public AjaxResult dashboard()
    {
        return success(checkinService.selectReadDashboard());
    }
}
