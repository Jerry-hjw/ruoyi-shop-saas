package com.ruoyi.cms.controller;

import cn.hutool.core.date.DateTime;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

import java.util.List;
import java.util.Arrays;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.github.pagehelper.PageInfo;
import com.ruoyi.cms.domain.CmsArticle;
import com.ruoyi.cms.service.ICmsArticleService;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.utils.ServletUtils;
import com.ruoyi.framework.web.service.TokenService;
import lombok.RequiredArgsConstructor;
import net.sf.ehcache.transaction.xa.EhcacheXAException;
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
import com.ruoyi.cms.domain.CmsArticleCategory;
import com.ruoyi.cms.service.ICmsArticleCategoryService;
import com.ruoyi.common.utils.poi.ExcelUtil;

/**
 * 文章分类Controller
 *
 * @author ruoyi
 * @date 2020-12-09
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/cms/category")
public class CmsArticleCategoryController extends BaseController {

    private final ICmsArticleCategoryService iCmsArticleCategoryService;

    private final ICmsArticleService iCmsArticleService;

    private final TokenService tokenService;

    /**
     * 查询文章分类列表
     */
    @PreAuthorize("@ss.hasPermi('cms:category:list')")
    @GetMapping("/list")
    public AjaxResult list(CmsArticleCategory category) {
        startPage();
        QueryWrapper<CmsArticleCategory> wrapper = new QueryWrapper<>();
        if (category.getName() != null && !("".equals(category.getName()))) {
            wrapper.like("name", category.getName());
            if (category.getStatus() != null && !("".equals(category.getStatus()))) {
                wrapper.eq("status", category.getStatus());
            }
        } else {
            if ("".equals(category.getStatus())) category.setStatus(null);
            wrapper.setEntity(category.setName(null));
        }
        List<CmsArticleCategory> cmsArticleCategories = iCmsArticleCategoryService.list(wrapper);
        Long total = new PageInfo(cmsArticleCategories).getTotal();
        AjaxResult ajaxResult = AjaxResult.success(cmsArticleCategories);
        ajaxResult.put("total",total);
        return ajaxResult;
    }

    /**
     * 导出文章分类列表
     */
    @PreAuthorize("@ss.hasPermi('cms:category:export')")
    @Log(title = "文章分类", businessType = BusinessType.EXPORT)
    @GetMapping("/export")
    public AjaxResult export(CmsArticleCategory cmsArticleCategory) {
        LambdaQueryWrapper<CmsArticleCategory> lqw = new LambdaQueryWrapper<CmsArticleCategory>(cmsArticleCategory);
        List<CmsArticleCategory> list = iCmsArticleCategoryService.list(lqw);
        ExcelUtil<CmsArticleCategory> util = new ExcelUtil<CmsArticleCategory>(CmsArticleCategory.class);
        return util.exportExcel(list, "category");
    }

    /**
     * 获取文章分类详细信息
     */
    @PreAuthorize("@ss.hasPermi('cms:category:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id) {
        return AjaxResult.success(iCmsArticleCategoryService.getById(id));
    }

    /**
     * 新增文章分类
     */
    @PreAuthorize("@ss.hasPermi('cms:category:add')")
    @Log(title = "文章分类", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody CmsArticleCategory cmsArticleCategory) {
        LoginUser loginUser = tokenService.getLoginUser(ServletUtils.getRequest());
        cmsArticleCategory.setCreateTime(new DateTime());
        cmsArticleCategory.setCreateBy(loginUser.getUser().getUserName());
        return toAjax(iCmsArticleCategoryService.save(cmsArticleCategory) ? 1 : 0);
    }

    /**
     * 修改文章分类
     */
    @PreAuthorize("@ss.hasPermi('cms:category:edit')")
    @Log(title = "文章分类", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody CmsArticleCategory cmsArticleCategory) {
        LoginUser loginUser = tokenService.getLoginUser(ServletUtils.getRequest());
        cmsArticleCategory.setUpdateBy(loginUser.getUser().getUserName());
        cmsArticleCategory.setUpdateTime(new DateTime());
        return toAjax(iCmsArticleCategoryService.updateById(cmsArticleCategory) ? 1 : 0);
    }

    /**
     * 删除文章分类
     */
    @PreAuthorize("@ss.hasPermi('cms:category:remove')")
    @Log(title = "文章分类", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        LambdaQueryWrapper<CmsArticle> lqw = new LambdaQueryWrapper<>();
        lqw.eq(CmsArticle::getArticleCategoryId,ids[0]);
        List<CmsArticle> iCmsArticleServiceList = iCmsArticleService.list(lqw);
        if (iCmsArticleServiceList.size() > 0){
            return AjaxResult.error("有文章引用了分类不能删除！");
        }
        return toAjax(iCmsArticleCategoryService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 文章分类详细
     */
    @GetMapping(value = "/details/{id}")
    public AjaxResult details(@PathVariable("id") Long id) {
        return AjaxResult.success(iCmsArticleCategoryService.getById(id));
    }
}
