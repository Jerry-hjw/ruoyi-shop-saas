package com.ruoyi.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.shop.domain.ShopSubject;
import com.ruoyi.shop.service.IShopSubjectService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 专题Controller
 *
 * @author ruoyi
 * @date 2020-12-22
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/subject" )
public class ShopSubjectController extends BaseController {

    private final IShopSubjectService iShopSubjectService;

    /**
     * 查询专题列表
     */
    @PreAuthorize("@ss.hasPermi('shop:subject:list')")
    @GetMapping("/list")
    public TableDataInfo list(ShopSubject shopSubject)
    {
        startPage();
        LambdaQueryWrapper<ShopSubject> lqw = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(shopSubject.getCategoryName())){
            lqw.like(ShopSubject::getCategoryName ,shopSubject.getCategoryName());
        }
        List<ShopSubject> list = iShopSubjectService.list(lqw);
        return getDataTable(list);
    }

    /**
     * 查询所有专题列表
     */
    @GetMapping("/listAll")
    public AjaxResult listAll()
    {
        return AjaxResult.success(iShopSubjectService.list());
    }

    /**
     * 导出专题列表
     */
    @PreAuthorize("@ss.hasPermi('shop:subject:export')" )
    @Log(title = "专题" , businessType = BusinessType.EXPORT)
    @GetMapping("/export" )
    public AjaxResult export(ShopSubject shopSubject) {
        LambdaQueryWrapper<ShopSubject> lqw = new LambdaQueryWrapper<>(shopSubject);
        List<ShopSubject> list = iShopSubjectService.list(lqw);
        ExcelUtil<ShopSubject> util = new ExcelUtil<>(ShopSubject.class);
        return util.exportExcel(list, "subject" );
    }

    /**
     * 获取专题详细信息
     */
    @PreAuthorize("@ss.hasPermi('shop:subject:query')" )
    @GetMapping(value = "/{id}" )
    public AjaxResult getInfo(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopSubjectService.getById(id));
    }

    /**
     * 新增专题
     */
    @PreAuthorize("@ss.hasPermi('shop:subject:add')" )
    @Log(title = "专题" , businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ShopSubject shopSubject) {
        return toAjax(iShopSubjectService.save(shopSubject) ? 1 : 0);
    }

    /**
     * 修改专题
     */
    @PreAuthorize("@ss.hasPermi('shop:subject:edit')" )
    @Log(title = "专题" , businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ShopSubject shopSubject) {
        return toAjax(iShopSubjectService.updateById(shopSubject) ? 1 : 0);
    }

    /**
     * 删除专题
     */
    @PreAuthorize("@ss.hasPermi('shop:subject:remove')" )
    @Log(title = "专题" , businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}" )
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iShopSubjectService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 专题详细
     */
    @PreAuthorize("@ss.hasPermi('shop:subject:list')" )
    @GetMapping(value = "/details/{id}" )
    public AjaxResult details(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopSubjectService.getById(id));
    }
}
