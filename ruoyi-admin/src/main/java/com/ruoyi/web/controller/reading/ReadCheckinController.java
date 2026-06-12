package com.ruoyi.web.controller.reading;

import java.util.List;
import javax.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.system.domain.reading.ReadCheckin;
import com.ruoyi.system.service.reading.IReadCheckinService;

@RestController
@RequestMapping("/reading/checkin")
public class ReadCheckinController extends BaseController
{
    @Autowired
    private IReadCheckinService checkinService;

    @PreAuthorize("@ss.hasPermi('reading:checkin:list')")
    @GetMapping("/list")
    public TableDataInfo list(ReadCheckin checkin)
    {
        startPage();
        List<ReadCheckin> list = checkinService.selectReadCheckinList(checkin);
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('reading:checkin:export')")
    @Log(title = "阅读打卡", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, ReadCheckin checkin)
    {
        List<ReadCheckin> list = checkinService.selectReadCheckinList(checkin);
        ExcelUtil<ReadCheckin> util = new ExcelUtil<ReadCheckin>(ReadCheckin.class);
        util.exportExcel(response, list, "阅读打卡数据");
    }

    @PreAuthorize("@ss.hasPermi('reading:checkin:query')")
    @GetMapping(value = "/{checkinId}")
    public AjaxResult getInfo(@PathVariable("checkinId") Long checkinId)
    {
        return success(checkinService.selectReadCheckinById(checkinId));
    }

    @PreAuthorize("@ss.hasPermi('reading:checkin:add')")
    @Log(title = "阅读打卡", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ReadCheckin checkin)
    {
        return toAjax(checkinService.insertReadCheckin(checkin));
    }

    @PreAuthorize("@ss.hasPermi('reading:checkin:edit')")
    @Log(title = "阅读打卡", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ReadCheckin checkin)
    {
        return toAjax(checkinService.updateReadCheckin(checkin));
    }

    @PreAuthorize("@ss.hasPermi('reading:checkin:remove')")
    @Log(title = "阅读打卡", businessType = BusinessType.DELETE)
    @DeleteMapping("/{checkinIds}")
    public AjaxResult remove(@PathVariable Long[] checkinIds)
    {
        return toAjax(checkinService.deleteReadCheckinByIds(checkinIds));
    }
}
