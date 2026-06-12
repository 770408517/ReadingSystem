package com.ruoyi.system.mapper.reading;

import java.util.List;
import com.ruoyi.system.domain.reading.ReadArticle;

public interface ReadArticleMapper
{
    public ReadArticle selectReadArticleById(Long articleId);

    public List<ReadArticle> selectReadArticleList(ReadArticle article);

    public int insertReadArticle(ReadArticle article);

    public int updateReadArticle(ReadArticle article);

    public int deleteReadArticleById(Long articleId);

    public int deleteReadArticleByIds(Long[] articleIds);
}
