package com.ruoyi.cms.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

import java.io.IOException;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Arrays;

import com.ruoyi.common.config.RuoYiConfig;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.enums.ArticleStatusEnums;
import com.ruoyi.common.utils.ServletUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.file.FileUploadUtils;
import com.ruoyi.framework.web.domain.server.Sys;
import com.ruoyi.framework.web.service.TokenService;
import com.ruoyi.system.service.ISysConfigService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.time.DateUtils;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.cms.domain.CmsArticle;
import com.ruoyi.cms.service.ICmsArticleService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;

/**
 * 文章Controller
 *
 * @author ruoyi
 * @date 2021-04-13
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/cms/article")
public class CmsArticleController extends BaseController {

    private final ICmsArticleService iCmsArticleService;

    private final TokenService tokenService;

    private final ISysConfigService sysConfigService;

    /**
     * 查询文章列表
     */
    @PreAuthorize("@ss.hasPermi('cms:article:list')")
    @GetMapping("/list")
    public TableDataInfo list(CmsArticle cmsArticle, Date beginTime, Date endTime) {
        startPage();
        LambdaQueryWrapper<CmsArticle> lqw = new LambdaQueryWrapper<>();
        if (cmsArticle.getType() != null) {
            lqw.eq(CmsArticle::getType, cmsArticle.getType());
        }
        if (StringUtils.isNotBlank(cmsArticle.getTitle())) {
            lqw.like(CmsArticle::getTitle, cmsArticle.getTitle());
        }
        if (cmsArticle.getStatus() != null) {
            lqw.eq(CmsArticle::getStatus, cmsArticle.getStatus());
        }
        if (cmsArticle.getArticleCategoryId() != null) {
            lqw.eq(CmsArticle::getArticleCategoryId, cmsArticle.getArticleCategoryId());
        }
        if (beginTime != null) { // 創建時間開始
            lqw.ge(CmsArticle::getCreateTime, DateUtils.truncate(beginTime, Calendar.DATE));
        }
        if (endTime != null) { // 創建時間結束
            lqw.lt(CmsArticle::getCreateTime, DateUtils.ceiling(endTime, Calendar.DATE));
        }
        lqw.orderByDesc(CmsArticle::getCreateTime);
        List<CmsArticle> list = iCmsArticleService.list(lqw);
        return getDataTable(list);
    }

    /**
     * 导出文章列表
     */
    @PreAuthorize("@ss.hasPermi('cms:article:export')")
    @Log(title = "文章", businessType = BusinessType.EXPORT)
    @GetMapping("/export")
    public AjaxResult export(CmsArticle cmsArticle) {
        LambdaQueryWrapper<CmsArticle> lqw = new LambdaQueryWrapper<>(cmsArticle);
        List<CmsArticle> list = iCmsArticleService.list(lqw);
        ExcelUtil<CmsArticle> util = new ExcelUtil<>(CmsArticle.class);
        return util.exportExcel(list, "article");
    }

    /**
     * 获取文章详细信息
     */
    @PreAuthorize("@ss.hasPermi('cms:article:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id) {
        return AjaxResult.success(iCmsArticleService.getById(id));
    }

    /**
     * 新增文章
     */
    @PreAuthorize("@ss.hasPermi('cms:article:add')")
    @Log(title = "文章", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(CmsArticle cmsArticle, MultipartFile pictureFiles) throws IOException {
        if (StringUtils.isNotNull(pictureFiles)){
            String picture = FileUploadUtils.upload(RuoYiConfig.getProfile(),pictureFiles).replace("//","/");
            cmsArticle.setPicture(picture);
        }

        cmsArticle.setStatus(ArticleStatusEnums.ON.getCode());
        cmsArticle.setCreateTime(new Date());
        return toAjax(iCmsArticleService.save(cmsArticle) ? 1 : 0);
    }

    /**
     * 修改文章
     */
    @PreAuthorize("@ss.hasPermi('cms:article:edit')")
    @Log(title = "文章", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(CmsArticle cmsArticle, MultipartFile pictureFiles) throws IOException {
        if (StringUtils.isNotNull(pictureFiles)){
            String picture = FileUploadUtils.upload(RuoYiConfig.getProfile(),pictureFiles).replace("//","/");
            cmsArticle.setPicture(picture);
        }

        LoginUser loginUser = tokenService.getLoginUser(ServletUtils.getRequest());
        if (loginUser != null) {
            cmsArticle.setUpdateBy(loginUser.getUser().getUserName());
        }
        cmsArticle.setUpdateTime(new Date());
        return toAjax(iCmsArticleService.updateById(cmsArticle) ? 1 : 0);
    }

    /**
     * 删除文章
     */
    @PreAuthorize("@ss.hasPermi('cms:article:remove')")
    @Log(title = "文章", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iCmsArticleService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 文章详细
     */
    @PreAuthorize("@ss.hasPermi('cms:article:list')")
    @GetMapping(value = "/details/{id}")
    public AjaxResult details(@PathVariable("id") Long id) {
        return AjaxResult.success(iCmsArticleService.getById(id));
    }

    /**
     * 更新 发布/下架状态
     */
    @PreAuthorize("@ss.hasPermi('cms:article:list')")
    @PostMapping(value = "/updateStatus/{id}")
    public void updateStatus(@PathVariable("id") Long id, Integer status) {
        CmsArticle article = this.iCmsArticleService.getById(id);
        article.setStatus(status);
        article.setUpdateTime(new Date());
        LoginUser loginUser = tokenService.getLoginUser(ServletUtils.getRequest());
        if (loginUser != null) {
            article.setUpdateBy(loginUser.getUser().getUserName());
        }
        this.iCmsArticleService.updateById(article);
    }

}
