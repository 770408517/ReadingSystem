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
import com.ruoyi.system.domain.reading.ReadPlanTask;
import com.ruoyi.system.service.reading.IReadPlanTaskService;

@RestController
@RequestMapping("/reading/task")
public class ReadPlanTaskController extends BaseController
{
    @Autowired
    private IReadPlanTaskService taskService;

    @PreAuthorize("@ss.hasPermi('reading:task:list')")
    @GetMapping("/list")
    public TableDataInfo list(ReadPlanTask task)
    {
        startPage();
        return getDataTable(taskService.selectReadPlanTaskList(task));
    }

    @PreAuthorize("@ss.hasPermi('reading:task:export')")
    @Log(title = "阅读任务", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, ReadPlanTask task)
    {
        List<ReadPlanTask> list = taskService.selectReadPlanTaskList(task);
        ExcelUtil<ReadPlanTask> util = new ExcelUtil<ReadPlanTask>(ReadPlanTask.class);
        util.exportExcel(response, list, "阅读任务数据");
    }

    @PreAuthorize("@ss.hasPermi('reading:task:query')")
    @GetMapping("/{taskId}")
    public AjaxResult getInfo(@PathVariable Long taskId)
    {
        return success(taskService.selectReadPlanTaskById(taskId));
    }

    @PreAuthorize("@ss.hasPermi('reading:task:add')")
    @Log(title = "阅读任务", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody ReadPlanTask task)
    {
        return toAjax(taskService.insertReadPlanTask(task));
    }

    @PreAuthorize("@ss.hasPermi('reading:task:edit')")
    @Log(title = "阅读任务", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody ReadPlanTask task)
    {
        return toAjax(taskService.updateReadPlanTask(task));
    }

    @PreAuthorize("@ss.hasPermi('reading:task:remove')")
    @Log(title = "阅读任务", businessType = BusinessType.DELETE)
    @DeleteMapping("/{taskIds}")
    public AjaxResult remove(@PathVariable Long[] taskIds)
    {
        return toAjax(taskService.deleteReadPlanTaskByIds(taskIds));
    }
}
