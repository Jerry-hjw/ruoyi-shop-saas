package com.ruoyi.cms.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

import java.io.IOException;
import java.util.List;
import java.util.Arrays;

import com.ruoyi.cms.domain.CmsFriendLink;
import com.ruoyi.cms.service.ICmsFriendLinkService;
import com.ruoyi.common.config.RuoYiConfig;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.file.FileUploadUtils;
import lombok.RequiredArgsConstructor;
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
 * 相關網站 Controller
 * 
 * @author ruoyi
 * @date 2020-10-21
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/cms/friendLink" )
public class CmsFriendLinkController extends BaseController {

    @Autowired
    private ICmsFriendLinkService iCmsFriendLinkService;

    /**
     * 查询 相關網站 列表
     */
    @PreAuthorize("@ss.hasPermi('cms:friendLink:list')")
    @GetMapping("/list")
    public TableDataInfo list(CmsFriendLink cmsFriendLink)
    {
        startPage();
        List<CmsFriendLink> list = iCmsFriendLinkService.list(cmsFriendLink);
        return getDataTable(list);
    }

    /**
     * 导出 相關網站 列表
     */
    @PreAuthorize("@ss.hasPermi('cms:friendLink:export')" )
    @Log(title = "【导出相關網站列表】" , businessType = BusinessType.EXPORT)
    @GetMapping("/export" )
    public AjaxResult export(CmsFriendLink cmsFriendLink) {
        LambdaQueryWrapper<CmsFriendLink> lqw = new LambdaQueryWrapper<CmsFriendLink>(cmsFriendLink);
        List<CmsFriendLink> list = iCmsFriendLinkService.list(lqw);
        ExcelUtil<CmsFriendLink> util = new ExcelUtil<CmsFriendLink>(CmsFriendLink. class);
        return util.exportExcel(list, "friendLink" );
    }

    /**
     * 获取相關網站详细信息
     */
    @PreAuthorize("@ss.hasPermi('cms:friendLink:query')" )
    @GetMapping(value = "/{id}" )
    public AjaxResult getInfo(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iCmsFriendLinkService.getById(id));
    }

    /**
     * 新增相關網站
     */
    @PreAuthorize("@ss.hasPermi('cms:friendLink:add')" )
    @Log(title = "新增相關網站" , businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(CmsFriendLink cmsFriendLink, @RequestParam("filePath") MultipartFile file) throws IOException {
        if (!file.isEmpty())
        {
            String filePath = FileUploadUtils.upload(RuoYiConfig.getProfile(), file).replace("//","/");
            cmsFriendLink.setLogo(filePath);
        }
        return toAjax(iCmsFriendLinkService.save(cmsFriendLink) ? 1 : 0);
    }

    /**
     * 修改相關網站
     */
    @PreAuthorize("@ss.hasPermi('cms:friendLink:edit')" )
    @Log(title = "修改相關網站" , businessType = BusinessType.UPDATE)
    @PostMapping(value = "/edit")
    public AjaxResult edit(CmsFriendLink cmsFriendLink, MultipartFile filePath) {
        return toAjax(iCmsFriendLinkService.updateById(cmsFriendLink, filePath) ? 1 : 0);
    }

    /**
     * 刪除相關網站
     */
    @PreAuthorize("@ss.hasPermi('cms:friendLink:remove')" )
    @Log(title = "刪除相關網站" , businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}" )
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iCmsFriendLinkService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }
}
