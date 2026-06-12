package com.ruoyi.web.controller.reading;

import java.util.List;
import javax.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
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
import com.ruoyi.system.domain.reading.ReadPlan;
import com.ruoyi.system.service.reading.IReadPlanService;

@RestController
@RequestMapping("/reading/plan")
public class ReadPlanController extends BaseController
{
    @Autowired
    private IReadPlanService planService;

    @PreAuthorize("@ss.hasPermi('reading:plan:list')")
    @GetMapping("/list")
    public TableDataInfo list(ReadPlan plan)
    {
        startPage();
        return getDataTable(planService.selectReadPlanList(plan));
    }

    @PreAuthorize("@ss.hasPermi('reading:plan:export')")
    @Log(title = "阅读计划", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, ReadPlan plan)
    {
        List<ReadPlan> list = planService.selectReadPlanList(plan);
        ExcelUtil<ReadPlan> util = new ExcelUtil<ReadPlan>(ReadPlan.class);
        util.exportExcel(response, list, "阅读计划数据");
    }

    @PreAuthorize("@ss.hasPermi('reading:plan:query')")
    @GetMapping("/{planId}")
    public AjaxResult getInfo(@PathVariable Long planId)
    {
        return success(planService.selectReadPlanById(planId));
    }

    @PreAuthorize("@ss.hasPermi('reading:plan:add')")
    @Log(title = "阅读计划", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody ReadPlan plan)
    {
        plan.setCreateBy(getUsername());
        return toAjax(planService.insertReadPlan(plan));
    }

    @PreAuthorize("@ss.hasPermi('reading:plan:edit')")
    @Log(title = "阅读计划", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody ReadPlan plan)
    {
        plan.setUpdateBy(getUsername());
        return toAjax(planService.updateReadPlan(plan));
    }

    @PreAuthorize("@ss.hasPermi('reading:plan:remove')")
    @Log(title = "阅读计划", businessType = BusinessType.DELETE)
    @DeleteMapping("/{planIds}")
    public AjaxResult remove(@PathVariable Long[] planIds)
    {
        return toAjax(planService.deleteReadPlanByIds(planIds));
    }
}
