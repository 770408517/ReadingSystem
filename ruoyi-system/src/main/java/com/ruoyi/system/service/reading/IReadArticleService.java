package com.ruoyi.system.service.reading;

import java.util.List;
import com.ruoyi.system.domain.reading.ReadArticle;

public interface IReadArticleService
{
    public ReadArticle selectReadArticleById(Long articleId);

    public List<ReadArticle> selectReadArticleList(ReadArticle article);

    public int insertReadArticle(ReadArticle article);

    public int updateReadArticle(ReadArticle article);

    public int deleteReadArticleByIds(Long[] articleIds);

    public int deleteReadArticleById(Long articleId);
}
