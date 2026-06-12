package com.ruoyi.system.domain.reading;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

public class ReadCheckin extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    private Long checkinId;

    private Long planId;

    private String planName;

    private Long taskId;

    private String taskTitle;

    @Excel(name = "学生ID")
    private Long studentId;

    @Excel(name = "学生姓名")
    private String studentName;

    @Excel(name = "年级")
    private String gradeLevel;

    @Excel(name = "班级")
    private String className;

    private Long articleId;

    @Excel(name = "文章标题")
    private String articleTitle;

    @Excel(name = "学科", readConverterExp = "chinese=语文,english=英语,math=数学,science=科学,history=历史")
    private String subject;

    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "打卡日期", width = 30, dateFormat = "yyyy-MM-dd")
    private Date checkinDate;

    @Excel(name = "完成状态", readConverterExp = "todo=待完成,done=已完成,late=逾期完成")
    private String completionStatus;

    @Excel(name = "阅读模式", readConverterExp = "silent=自主阅读,follow=跟读模式,listen=听读模式")
    private String readMode;

    @Excel(name = "阅读时长")
    private Integer durationSeconds;

    @Excel(name = "答对题数")
    private Integer correctCount;

    @Excel(name = "总题数")
    private Integer totalCount;

    @Excel(name = "获得积分")
    private Integer pointsEarned;

    @Excel(name = "上传音频")
    private String audioUrl;

    public Long getCheckinId()
    {
        return checkinId;
    }

    public void setCheckinId(Long checkinId)
    {
        this.checkinId = checkinId;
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

    public Long getTaskId()
    {
        return taskId;
    }

    public void setTaskId(Long taskId)
    {
        this.taskId = taskId;
    }

    public String getTaskTitle()
    {
        return taskTitle;
    }

    public void setTaskTitle(String taskTitle)
    {
        this.taskTitle = taskTitle;
    }

    public Long getStudentId()
    {
        return studentId;
    }

    public void setStudentId(Long studentId)
    {
        this.studentId = studentId;
    }

    public String getStudentName()
    {
        return studentName;
    }

    public void setStudentName(String studentName)
    {
        this.studentName = studentName;
    }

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

    public Long getArticleId()
    {
        return articleId;
    }

    public void setArticleId(Long articleId)
    {
        this.articleId = articleId;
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

    public Date getCheckinDate()
    {
        return checkinDate;
    }

    public void setCheckinDate(Date checkinDate)
    {
        this.checkinDate = checkinDate;
    }

    public String getCompletionStatus()
    {
        return completionStatus;
    }

    public void setCompletionStatus(String completionStatus)
    {
        this.completionStatus = completionStatus;
    }

    public String getReadMode()
    {
        return readMode;
    }

    public void setReadMode(String readMode)
    {
        this.readMode = readMode;
    }

    public Integer getDurationSeconds()
    {
        return durationSeconds;
    }

    public void setDurationSeconds(Integer durationSeconds)
    {
        this.durationSeconds = durationSeconds;
    }

    public Integer getCorrectCount()
    {
        return correctCount;
    }

    public void setCorrectCount(Integer correctCount)
    {
        this.correctCount = correctCount;
    }

    public Integer getTotalCount()
    {
        return totalCount;
    }

    public void setTotalCount(Integer totalCount)
    {
        this.totalCount = totalCount;
    }

    public Integer getPointsEarned()
    {
        return pointsEarned;
    }

    public void setPointsEarned(Integer pointsEarned)
    {
        this.pointsEarned = pointsEarned;
    }

    public String getAudioUrl()
    {
        return audioUrl;
    }

    public void setAudioUrl(String audioUrl)
    {
        this.audioUrl = audioUrl;
    }

    @Override
    public String toString()
    {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
            .append("checkinId", getCheckinId())
            .append("planId", getPlanId())
            .append("taskId", getTaskId())
            .append("studentId", getStudentId())
            .append("studentName", getStudentName())
            .append("gradeLevel", getGradeLevel())
            .append("className", getClassName())
            .append("articleId", getArticleId())
            .append("articleTitle", getArticleTitle())
            .append("subject", getSubject())
            .append("checkinDate", getCheckinDate())
            .append("completionStatus", getCompletionStatus())
            .append("readMode", getReadMode())
            .append("durationSeconds", getDurationSeconds())
            .append("correctCount", getCorrectCount())
            .append("totalCount", getTotalCount())
            .append("pointsEarned", getPointsEarned())
            .append("audioUrl", getAudioUrl())
            .append("createTime", getCreateTime())
            .toString();
    }
}
