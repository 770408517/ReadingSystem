package com.ruoyi.system.domain.reading;

import java.util.Date;
import javax.validation.constraints.NotBlank;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

public class ReadPlan extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    private Long planId;

    @Excel(name = "计划名称")
    private String planName;

    @Excel(name = "年级")
    private String gradeLevel;

    @Excel(name = "学科", readConverterExp = "chinese=语文,english=英语,math=数学,science=科学,history=历史")
    private String subject;

    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "开始日期", width = 30, dateFormat = "yyyy-MM-dd")
    private Date startDate;

    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "结束日期", width = 30, dateFormat = "yyyy-MM-dd")
    private Date endDate;

    @Excel(name = "默认期限", readConverterExp = "today=当天必须完成,week=本周必须完成,custom=指定日期")
    private String dueType;

    @Excel(name = "任务要求")
    private String requirement;

    @Excel(name = "适用学生")
    private String studentScope;

    @Excel(name = "状态", readConverterExp = "0=启用,1=停用")
    private String status;

    private Integer taskCount;

    private Integer finishedCount;

    public Long getPlanId()
    {
        return planId;
    }

    public void setPlanId(Long planId)
    {
        this.planId = planId;
    }

    @NotBlank(message = "计划名称不能为空")
    public String getPlanName()
    {
        return planName;
    }

    public void setPlanName(String planName)
    {
        this.planName = planName;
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

    @NotBlank(message = "学科不能为空")
    public String getSubject()
    {
        return subject;
    }

    public void setSubject(String subject)
    {
        this.subject = subject;
    }

    public Date getStartDate()
    {
        return startDate;
    }

    public void setStartDate(Date startDate)
    {
        this.startDate = startDate;
    }

    public Date getEndDate()
    {
        return endDate;
    }

    public void setEndDate(Date endDate)
    {
        this.endDate = endDate;
    }

    public String getDueType()
    {
        return dueType;
    }

    public void setDueType(String dueType)
    {
        this.dueType = dueType;
    }

    public String getRequirement()
    {
        return requirement;
    }

    public void setRequirement(String requirement)
    {
        this.requirement = requirement;
    }

    public String getStudentScope()
    {
        return studentScope;
    }

    public void setStudentScope(String studentScope)
    {
        this.studentScope = studentScope;
    }

    public String getStatus()
    {
        return status;
    }

    public void setStatus(String status)
    {
        this.status = status;
    }

    public Integer getTaskCount()
    {
        return taskCount;
    }

    public void setTaskCount(Integer taskCount)
    {
        this.taskCount = taskCount;
    }

    public Integer getFinishedCount()
    {
        return finishedCount;
    }

    public void setFinishedCount(Integer finishedCount)
    {
        this.finishedCount = finishedCount;
    }

    @Override
    public String toString()
    {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
                .append("planId", getPlanId())
                .append("planName", getPlanName())
                .append("gradeLevel", getGradeLevel())
                .append("subject", getSubject())
                .append("startDate", getStartDate())
                .append("endDate", getEndDate())
                .append("dueType", getDueType())
                .append("requirement", getRequirement())
                .append("studentScope", getStudentScope())
                .append("status", getStatus())
                .append("taskCount", getTaskCount())
                .append("finishedCount", getFinishedCount())
                .append("createBy", getCreateBy())
                .append("createTime", getCreateTime())
                .append("updateBy", getUpdateBy())
                .append("updateTime", getUpdateTime())
                .append("remark", getRemark())
                .toString();
    }
}
