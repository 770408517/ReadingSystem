package com.ruoyi.system.domain.reading;

import java.util.Date;
import javax.validation.constraints.NotBlank;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

public class ReadPlanTask extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    private Long taskId;

    private Long planId;

    private String planName;

    private Long articleId;

    @Excel(name = "任务标题")
    private String taskTitle;

    private String articleTitle;

    private String subject;

    private String gradeLevel;

    @Excel(name = "完成要求")
    private String requirement;

    @Excel(name = "完成期限", readConverterExp = "today=当天必须完成,week=本周必须完成,custom=指定日期")
    private String dueType;

    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "截止日期", width = 30, dateFormat = "yyyy-MM-dd")
    private Date dueDate;

    @Excel(name = "跟读", readConverterExp = "0=支持,1=关闭")
    private String followRequired;

    @Excel(name = "排序")
    private Integer sortOrder;

    public Long getTaskId()
    {
        return taskId;
    }

    public void setTaskId(Long taskId)
    {
        this.taskId = taskId;
    }

    public Long getPlanId()
    {
        return planId;
    }

    public void setPlanId(Long planId)
    {
        this.planId = planId;
    }

    public String getPlanName()
    {
        return planName;
    }

    public void setPlanName(String planName)
    {
        this.planName = planName;
    }

    public Long getArticleId()
    {
        return articleId;
    }

    public void setArticleId(Long articleId)
    {
        this.articleId = articleId;
    }

    @NotBlank(message = "任务标题不能为空")
    public String getTaskTitle()
    {
        return taskTitle;
    }

    public void setTaskTitle(String taskTitle)
    {
        this.taskTitle = taskTitle;
    }

    public String getArticleTitle()
    {
        return articleTitle;
    }

    public void setArticleTitle(String articleTitle)
    {
        this.articleTitle = articleTitle;
    }

    public String getSubject()
    {
        return subject;
    }

    public void setSubject(String subject)
    {
        this.subject = subject;
    }

    public String getGradeLevel()
    {
        return gradeLevel;
    }

    public void setGradeLevel(String gradeLevel)
    {
        this.gradeLevel = gradeLevel;
    }

    public String getRequirement()
    {
        return requirement;
    }

    public void setRequirement(String requirement)
    {
        this.requirement = requirement;
    }

    public String getDueType()
    {
        return dueType;
    }

    public void setDueType(String dueType)
    {
        this.dueType = dueType;
    }

    public Date getDueDate()
    {
        return dueDate;
    }

    public void setDueDate(Date dueDate)
    {
        this.dueDate = dueDate;
    }

    public String getFollowRequired()
    {
        return followRequired;
    }

    public void setFollowRequired(String followRequired)
    {
        this.followRequired = followRequired;
    }

    public Integer getSortOrder()
    {
        return sortOrder;
    }

    public void setSortOrder(Integer sortOrder)
    {
        this.sortOrder = sortOrder;
    }

    @Override
    public String toString()
    {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
                .append("taskId", getTaskId())
                .append("planId", getPlanId())
                .append("articleId", getArticleId())
                .append("taskTitle", getTaskTitle())
                .append("requirement", getRequirement())
                .append("dueType", getDueType())
                .append("dueDate", getDueDate())
                .append("followRequired", getFollowRequired())
                .append("sortOrder", getSortOrder())
                .append("createTime", getCreateTime())
                .append("updateTime", getUpdateTime())
                .toString();
    }
}
