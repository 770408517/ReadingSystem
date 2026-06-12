package com.ruoyi.system.domain.reading;

import javax.validation.constraints.NotBlank;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

public class ReadStudent extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    private Long studentId;

    @Excel(name = "学生姓名")
    private String studentName;

    @Excel(name = "年级")
    private String gradeLevel;

    @Excel(name = "班级")
    private String className;

    @Excel(name = "常用学科")
    private String subjectTags;

    @Excel(name = "监护人")
    private String guardianName;

    @Excel(name = "联系电话")
    private String guardianPhone;

    @Excel(name = "状态", readConverterExp = "0=正常,1=停用")
    private String status;

    public Long getStudentId()
    {
        return studentId;
    }

    public void setStudentId(Long studentId)
    {
        this.studentId = studentId;
    }

    @NotBlank(message = "学生姓名不能为空")
    public String getStudentName()
    {
        return studentName;
    }

    public void setStudentName(String studentName)
    {
        this.studentName = studentName;
    }

    @NotBlank(message = "年级不能为空")
    public String getGradeLevel()
    {
        return gradeLevel;
    }

    public void setGradeLevel(String gradeLevel)
    {
        this.gradeLevel = gradeLevel;
    }

    public String getClassName()
    {
        return className;
    }

    public void setClassName(String className)
    {
        this.className = className;
    }

    public String getSubjectTags()
    {
        return subjectTags;
    }

    public void setSubjectTags(String subjectTags)
    {
        this.subjectTags = subjectTags;
    }

    public String getGuardianName()
    {
        return guardianName;
    }

    public void setGuardianName(String guardianName)
    {
        this.guardianName = guardianName;
    }

    public String getGuardianPhone()
    {
        return guardianPhone;
    }

    public void setGuardianPhone(String guardianPhone)
    {
        this.guardianPhone = guardianPhone;
    }

    public String getStatus()
    {
        return status;
    }

    public void setStatus(String status)
    {
        this.status = status;
    }

    @Override
    public String toString()
    {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
                .append("studentId", getStudentId())
                .append("studentName", getStudentName())
                .append("gradeLevel", getGradeLevel())
                .append("className", getClassName())
                .append("subjectTags", getSubjectTags())
                .append("guardianName", getGuardianName())
                .append("guardianPhone", getGuardianPhone())
                .append("status", getStatus())
                .append("createBy", getCreateBy())
                .append("createTime", getCreateTime())
                .append("updateBy", getUpdateBy())
                .append("updateTime", getUpdateTime())
                .append("remark", getRemark())
                .toString();
    }
}
