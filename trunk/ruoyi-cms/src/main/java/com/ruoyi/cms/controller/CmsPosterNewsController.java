package com.ruoyi.cms.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

import java.io.File;
import java.io.IOException;
import java.text.ParseException;
import java.util.Date;
import java.util.List;
import java.util.Arrays;

import com.ruoyi.cms.domain.CmsPosterNews;
import com.ruoyi.cms.model.CmsPosterNewsModel;
import com.ruoyi.cms.service.ICmsPosterNewsService;
import com.ruoyi.common.config.RuoYiConfig;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.utils.ServletUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.file.FileUploadUtils;
import com.ruoyi.framework.web.service.TokenService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.time.DateUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;
import org.springframework.web.multipart.MultipartFile;

/**
 * 【请填写功能名称】Controller
 *
 * @author ruoyi
 * @date 2020-09-17
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/cms/posterNews" )
public class CmsPosterNewsController extends BaseController {

    private final ICmsPosterNewsService iCmsPosterNewsService;

    private final TokenService tokenService;

    public Logger logger = LoggerFactory.getLogger(this.getClass());

    /**
     * 查询【请填写功能名称】列表
     */
    @PreAuthorize("@ss.hasPermi('cms:posterNews:list')")
    @GetMapping("/list")
    public TableDataInfo list(CmsPosterNewsModel cmsPosterNewsModel) throws ParseException {
        startPage();
        LambdaQueryWrapper<CmsPosterNews> lqw = new LambdaQueryWrapper<CmsPosterNews>();
        if (StringUtils.isNotBlank(cmsPosterNewsModel.getFilePath())){
            lqw.eq(CmsPosterNews::getFilePath ,cmsPosterNewsModel.getFilePath());
        }
        if (StringUtils.isNotBlank(cmsPosterNewsModel.getMessage())){
            lqw.like(CmsPosterNews::getMessage ,cmsPosterNewsModel.getMessage());
        }
        if (cmsPosterNewsModel.getSequence() != null){
            lqw.eq(CmsPosterNews::getSequence ,cmsPosterNewsModel.getSequence());
        }
        if (StringUtils.isNotBlank(cmsPosterNewsModel.getStatus())){
            lqw.eq(CmsPosterNews::getStatus ,cmsPosterNewsModel.getStatus());
        }
        if (StringUtils.isNotEmpty(cmsPosterNewsModel.getReleaseTimeBegin())){
            lqw.ge(CmsPosterNews::getBeginTime , DateUtils.parseDate(cmsPosterNewsModel.getReleaseTimeBegin(),"yyyy-MM-dd HH:mm:ss"));
        }
        if (StringUtils.isNotEmpty(cmsPosterNewsModel.getReleaseTimeEnd())){
            lqw.le(CmsPosterNews::getBeginTime ,DateUtils.parseDate(cmsPosterNewsModel.getReleaseTimeEnd(),"yyyy-MM-dd HH:mm:ss"));
        }
        if (StringUtils.isNotEmpty(cmsPosterNewsModel.getOffShelfTimeBegin())){
            lqw.ge(CmsPosterNews::getEndTime ,DateUtils.parseDate(cmsPosterNewsModel.getOffShelfTimeBegin(),"yyyy-MM-dd HH:mm:ss"));
        }
        if (StringUtils.isNotEmpty(cmsPosterNewsModel.getOffShelfTimeEnd())){
            lqw.le(CmsPosterNews::getEndTime ,DateUtils.parseDate(cmsPosterNewsModel.getOffShelfTimeEnd(),"yyyy-MM-dd HH:mm:ss"));
        }
        lqw.orderByDesc(CmsPosterNews::getCreateTime);
        List<CmsPosterNews> list = iCmsPosterNewsService.list(lqw);
        return getDataTable(list);
    }

    /**
     * 导出【请填写功能名称】列表
     */
    @PreAuthorize("@ss.hasPermi('cms:posterNews:export')" )
    @Log(title = "导出海报报表" , businessType = BusinessType.EXPORT)
    @GetMapping("/export" )
    public AjaxResult export(CmsPosterNews cmsPosterNews) {
        LambdaQueryWrapper<CmsPosterNews> lqw = new LambdaQueryWrapper<CmsPosterNews>(cmsPosterNews);
        List<CmsPosterNews> list = iCmsPosterNewsService.list(lqw);
        ExcelUtil<CmsPosterNews> util = new ExcelUtil<CmsPosterNews>(CmsPosterNews. class);
        return util.exportExcel(list, "posterNews" );
    }

    /**
     * 获取【请填写功能名称】详细信息
     */
    @PreAuthorize("@ss.hasPermi('cms:posterNews:query')" )
    @GetMapping(value = "/{id}" )
    public AjaxResult getInfo(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iCmsPosterNewsService.getById(id));
    }

    /**
     * 新增【请填写功能名称】
     */
    @PreAuthorize("@ss.hasPermi('cms:posterNews:add')" )
    @Log(title = "新增海报" , businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(CmsPosterNews cmsPosterNews,@RequestParam("filePaths") MultipartFile file) throws IOException {
        if (!file.isEmpty())
        {
            String filePath = FileUploadUtils.upload(RuoYiConfig.getProfile(), file).replace("//","/");
            cmsPosterNews.setFilePath(filePath);
        }
        cmsPosterNews.setCreateTime(new Date());
        // 获取当前的用户
        LoginUser loginUser = tokenService.getLoginUser(ServletUtils.getRequest());
        cmsPosterNews.setUpdateTime(new Date());
        cmsPosterNews.setUpdateBy(loginUser.getUsername());
        return toAjax(iCmsPosterNewsService.save(cmsPosterNews) ? 1 : 0);
    }

    /**
     * 修改【请填写功能名称】
     */
    @PreAuthorize("@ss.hasPermi('cms:posterNews:edit')" )
    @Log(title = "修改海报" , businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(CmsPosterNewsModel cmsPosterNewsModel, MultipartFile filePaths) throws Exception {
        return toAjax(iCmsPosterNewsService.updateById(cmsPosterNewsModel,filePaths) ? 1 : 0);
    }

    /**
     * 刪除【请填写功能名称】
     */
    @PreAuthorize("@ss.hasPermi('cms:posterNews:remove')" )
    @Log(title = "刪除海报" , businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}" )
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iCmsPosterNewsService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 修改【修改狀態】
     */
    @PreAuthorize("@ss.hasPermi('cms:posterNews:changeStatus')")
    @Log(title = "改变海报状态", businessType = BusinessType.UPDATE)
    @PutMapping("/{id}")
    public AjaxResult changeStatus(@PathVariable Long id, @RequestBody String status) {
        CmsPosterNews posterNews = this.iCmsPosterNewsService.getById(id);
        posterNews.setStatus(status);
        return toAjax(this.iCmsPosterNewsService.updateById(posterNews) ? 1 : 0);
    }

}
