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
import com.ruoyi.system.domain.reading.ReadArticle;
import com.ruoyi.system.service.reading.IReadArticleService;

@RestController
@RequestMapping("/reading/article")
public class ReadArticleController extends BaseController {
    @Autowired
    private IReadArticleService articleService;

    @PreAuthorize("@ss.hasPermi('reading:article:list')")
    @GetMapping("/list")
    public TableDataInfo list(ReadArticle article) {
        startPage();
        List<ReadArticle> list = articleService.selectReadArticleList(article);
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('reading:article:export')")
    @Log(title = "阅读文章", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, ReadArticle article) {
        List<ReadArticle> list = articleService.selectReadArticleList(article);
        ExcelUtil<ReadArticle> util = new ExcelUtil<ReadArticle>(ReadArticle.class);
        util.exportExcel(response, list, "阅读文章数据");
    }

    @PreAuthorize("@ss.hasPermi('reading:article:query')")
    @GetMapping(value = "/{articleId}")
    public AjaxResult getInfo(@PathVariable("articleId") Long articleId) {
        return success(articleService.selectReadArticleById(articleId));
    }

    @PreAuthorize("@ss.hasPermi('reading:article:add')")
    @Log(title = "阅读文章", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody ReadArticle article) {
        article.setCreateBy(getUsername());
        return toAjax(articleService.insertReadArticle(article));
    }

    @PreAuthorize("@ss.hasPermi('reading:article:edit')")
    @Log(title = "阅读文章", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody ReadArticle article) {
        article.setUpdateBy(getUsername());
        return toAjax(articleService.updateReadArticle(article));
    }

    @PreAuthorize("@ss.hasPermi('reading:article:remove')")
    @Log(title = "阅读文章", businessType = BusinessType.DELETE)
    @DeleteMapping("/{articleIds}")
    public AjaxResult remove(@PathVariable Long[] articleIds) {
        return toAjax(articleService.deleteReadArticleByIds(articleIds));
    }
}
