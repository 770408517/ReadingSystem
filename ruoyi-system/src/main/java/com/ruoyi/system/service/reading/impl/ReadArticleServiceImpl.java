package com.ruoyi.system.service.reading.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.system.domain.reading.ReadArticle;
import com.ruoyi.system.mapper.reading.ReadArticleMapper;
import com.ruoyi.system.service.reading.IReadArticleService;

@Service
public class ReadArticleServiceImpl implements IReadArticleService
{
    @Autowired
    private ReadArticleMapper articleMapper;

    @Override
    public ReadArticle selectReadArticleById(Long articleId)
    {
        return articleMapper.selectReadArticleById(articleId);
    }

    @Override
    public List<ReadArticle> selectReadArticleList(ReadArticle article)
    {
        return articleMapper.selectReadArticleList(article);
    }

    @Override
    public int insertReadArticle(ReadArticle article)
    {
        article.setCreateTime(DateUtils.getNowDate());
        return articleMapper.insertReadArticle(article);
    }

    @Override
    public int updateReadArticle(ReadArticle article)
    {
        article.setUpdateTime(DateUtils.getNowDate());
        return articleMapper.updateReadArticle(article);
    }

    @Override
    public int deleteReadArticleByIds(Long[] articleIds)
    {
        return articleMapper.deleteReadArticleByIds(articleIds);
    }

    @Override
    public int deleteReadArticleById(Long articleId)
    {
        return articleMapper.deleteReadArticleById(articleId);
    }
}
