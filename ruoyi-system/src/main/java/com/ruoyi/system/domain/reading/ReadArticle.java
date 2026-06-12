package com.ruoyi.system.domain.reading;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

public class ReadArticle extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    private Long articleId;

    @Excel(name = "标题")
    private String title;

    @Excel(name = "学科", readConverterExp = "chinese=语文,english=英语,math=数学,science=科学,history=历史")
    private String subject;

    @Excel(name = "年级")
    private String gradeLevel;

    @Excel(name = "难度")
    private String difficulty;

    @Excel(name = "文章类型")
    private String articleType;

    @Excel(name = "预计分钟")
    private Integer estimateMinutes;

    private String content;

    private String wordList;

    private String questionJson;

    @Excel(name = "示范文案")
    private String demoText;

    @Excel(name = "示范音频")
    private String demoAudioUrl;

    @Excel(name = "朗读音色")
    private String speechVoiceUri;

    @Excel(name = "跟读", readConverterExp = "0=支持,1=关闭")
    private String followEnabled;

    @Excel(name = "状态", readConverterExp = "0=正常,1=停用")
    private String status;

    @Excel(name = "排序")
    private Integer sortOrder;

    public Long getArticleId()
    {
        return articleId;
    }

    public void setArticleId(Long articleId)
    {
        this.articleId = articleId;
    }

    @NotBlank(message = "标题不能为空")
    @Size(max = 100, message = "标题不能超过100个字符")
    public String getTitle()
    {
        return title;
    }

    public void setTitle(String title)
    {
        this.title = title;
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

    public String getGradeLevel()
    {
        return gradeLevel;
    }

    public void setGradeLevel(String gradeLevel)
    {
        this.gradeLevel = gradeLevel;
    }

    public String getDifficulty()
    {
        return difficulty;
    }

    public void setDifficulty(String difficulty)
    {
        this.difficulty = difficulty;
    }

    public String getArticleType()
    {
        return articleType;
    }

    public void setArticleType(String articleType)
    {
        this.articleType = articleType;
    }

    public Integer getEstimateMinutes()
    {
        return estimateMinutes;
    }

    public void setEstimateMinutes(Integer estimateMinutes)
    {
        this.estimateMinutes = estimateMinutes;
    }

    @NotBlank(message = "正文不能为空")
    public String getContent()
    {
        return content;
    }

    public void setContent(String content)
    {
        this.content = content;
    }

    public String getWordList()
    {
        return wordList;
    }

    public void setWordList(String wordList)
    {
        this.wordList = wordList;
    }

    public String getQuestionJson()
    {
        return questionJson;
    }

    public void setQuestionJson(String questionJson)
    {
        this.questionJson = questionJson;
    }

    public String getDemoText()
    {
        return demoText;
    }

    public void setDemoText(String demoText)
    {
        this.demoText = demoText;
    }

    public String getDemoAudioUrl()
    {
        return demoAudioUrl;
    }

    public void setDemoAudioUrl(String demoAudioUrl)
    {
        this.demoAudioUrl = demoAudioUrl;
    }

    public String getSpeechVoiceUri()
    {
        return speechVoiceUri;
    }

    public void setSpeechVoiceUri(String speechVoiceUri)
    {
        this.speechVoiceUri = speechVoiceUri;
    }

    public String getFollowEnabled()
    {
        return followEnabled;
    }

    public void setFollowEnabled(String followEnabled)
    {
        this.followEnabled = followEnabled;
    }

    public String getStatus()
    {
        return status;
    }

    public void setStatus(String status)
    {
        this.status = status;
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
                .append("articleId", getArticleId())
                .append("title", getTitle())
                .append("subject", getSubject())
                .append("gradeLevel", getGradeLevel())
                .append("difficulty", getDifficulty())
                .append("articleType", getArticleType())
                .append("estimateMinutes", getEstimateMinutes())
                .append("content", getContent())
                .append("wordList", getWordList())
                .append("questionJson", getQuestionJson())
                .append("demoText", getDemoText())
                .append("demoAudioUrl", getDemoAudioUrl())
                .append("speechVoiceUri", getSpeechVoiceUri())
                .append("followEnabled", getFollowEnabled())
                .append("status", getStatus())
                .append("sortOrder", getSortOrder())
                .append("createBy", getCreateBy())
                .append("createTime", getCreateTime())
                .append("updateBy", getUpdateBy())
                .append("updateTime", getUpdateTime())
                .append("remark", getRemark())
                .toString();
    }
}
