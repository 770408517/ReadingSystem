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
import com.ruoyi.system.domain.reading.ReadStudent;
import com.ruoyi.system.service.reading.IReadStudentService;

@RestController
@RequestMapping("/reading/student")
public class ReadStudentController extends BaseController
{
    @Autowired
    private IReadStudentService studentService;

    @PreAuthorize("@ss.hasPermi('reading:student:list')")
    @GetMapping("/list")
    public TableDataInfo list(ReadStudent student)
    {
        startPage();
        return getDataTable(studentService.selectReadStudentList(student));
    }

    @PreAuthorize("@ss.hasPermi('reading:student:export')")
    @Log(title = "阅读学生", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, ReadStudent student)
    {
        List<ReadStudent> list = studentService.selectReadStudentList(student);
        ExcelUtil<ReadStudent> util = new ExcelUtil<ReadStudent>(ReadStudent.class);
        util.exportExcel(response, list, "阅读学生数据");
    }

    @PreAuthorize("@ss.hasPermi('reading:student:query')")
    @GetMapping("/{studentId}")
    public AjaxResult getInfo(@PathVariable Long studentId)
    {
        return success(studentService.selectReadStudentById(studentId));
    }

    @PreAuthorize("@ss.hasPermi('reading:student:add')")
    @Log(title = "阅读学生", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody ReadStudent student)
    {
        student.setCreateBy(getUsername());
        return toAjax(studentService.insertReadStudent(student));
    }

    @PreAuthorize("@ss.hasPermi('reading:student:edit')")
    @Log(title = "阅读学生", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody ReadStudent student)
    {
        student.setUpdateBy(getUsername());
        return toAjax(studentService.updateReadStudent(student));
    }

    @PreAuthorize("@ss.hasPermi('reading:student:remove')")
    @Log(title = "阅读学生", businessType = BusinessType.DELETE)
    @DeleteMapping("/{studentIds}")
    public AjaxResult remove(@PathVariable Long[] studentIds)
    {
        return toAjax(studentService.deleteReadStudentByIds(studentIds));
    }
}
