package com.ruoyi.system.domain.reading;

import java.io.Serializable;

public class ReadDashboard implements Serializable
{
    private static final long serialVersionUID = 1L;

    private Long articleCount;
    private Long todayCheckinCount;
    private Long activeStudentCount;
    private Long pointsIssued;
    private Long englishArticleCount;
    private Long chineseArticleCount;
    private Double averageAccuracy;

    public Long getArticleCount()
    {
        return articleCount;
    }

    public void setArticleCount(Long articleCount)
    {
        this.articleCount = articleCount;
    }

    public Long getTodayCheckinCount()
    {
        return todayCheckinCount;
    }

    public void setTodayCheckinCount(Long todayCheckinCount)
    {
        this.todayCheckinCount = todayCheckinCount;
    }

    public Long getActiveStudentCount()
    {
        return activeStudentCount;
    }

    public void setActiveStudentCount(Long activeStudentCount)
    {
        this.activeStudentCount = activeStudentCount;
    }

    public Long getPointsIssued()
    {
        return pointsIssued;
    }

    public void setPointsIssued(Long pointsIssued)
    {
        this.pointsIssued = pointsIssued;
    }

    public Long getEnglishArticleCount()
    {
        return englishArticleCount;
    }

    public void setEnglishArticleCount(Long englishArticleCount)
    {
        this.englishArticleCount = englishArticleCount;
    }

    public Long getChineseArticleCount()
    {
        return chineseArticleCount;
    }

    public void setChineseArticleCount(Long chineseArticleCount)
    {
        this.chineseArticleCount = chineseArticleCount;
    }

    public Double getAverageAccuracy()
    {
        return averageAccuracy;
    }

    public void setAverageAccuracy(Double averageAccuracy)
    {
        this.averageAccuracy = averageAccuracy;
    }
}
