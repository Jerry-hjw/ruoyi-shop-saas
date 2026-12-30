package com.ruoyi.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.shop.domain.ShopSubjectProductRelation;
import com.ruoyi.shop.service.IShopSubjectProductRelationService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 专题商品关系Controller
 *
 * @author ruoyi
 * @date 2020-12-22
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/relation" )
public class ShopSubjectProductRelationController extends BaseController {

    private final IShopSubjectProductRelationService iShopSubjectProductRelationService;

    /**
     * 查询专题商品关系列表
     */
    @PreAuthorize("@ss.hasPermi('shop:relation:list')")
    @GetMapping("/list")
    public TableDataInfo list(ShopSubjectProductRelation shopSubjectProductRelation)
    {
        startPage();
        LambdaQueryWrapper<ShopSubjectProductRelation> lqw = new LambdaQueryWrapper<>();
        List<ShopSubjectProductRelation> list = iShopSubjectProductRelationService.list(lqw);
        return getDataTable(list);
    }

    /**
     * 导出专题商品关系列表
     */
    @PreAuthorize("@ss.hasPermi('shop:relation:export')" )
    @Log(title = "专题商品关系" , businessType = BusinessType.EXPORT)
    @GetMapping("/export" )
    public AjaxResult export(ShopSubjectProductRelation shopSubjectProductRelation) {
        LambdaQueryWrapper<ShopSubjectProductRelation> lqw = new LambdaQueryWrapper<>(shopSubjectProductRelation);
        List<ShopSubjectProductRelation> list = iShopSubjectProductRelationService.list(lqw);
        ExcelUtil<ShopSubjectProductRelation> util = new ExcelUtil<>(ShopSubjectProductRelation.class);
        return util.exportExcel(list, "relation" );
    }

    /**
     * 获取专题商品关系详细信息
     */
    @PreAuthorize("@ss.hasPermi('shop:relation:query')" )
    @GetMapping(value = "/{id}" )
    public AjaxResult getInfo(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopSubjectProductRelationService.getById(id));
    }

    /**
     * 新增专题商品关系
     */
    @PreAuthorize("@ss.hasPermi('shop:relation:add')" )
    @Log(title = "专题商品关系" , businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ShopSubjectProductRelation shopSubjectProductRelation) {
        return toAjax(iShopSubjectProductRelationService.save(shopSubjectProductRelation) ? 1 : 0);
    }

    /**
     * 修改专题商品关系
     */
    @PreAuthorize("@ss.hasPermi('shop:relation:edit')" )
    @Log(title = "专题商品关系" , businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ShopSubjectProductRelation shopSubjectProductRelation) {
        return toAjax(iShopSubjectProductRelationService.updateById(shopSubjectProductRelation) ? 1 : 0);
    }

    /**
     * 删除专题商品关系
     */
    @PreAuthorize("@ss.hasPermi('shop:relation:remove')" )
    @Log(title = "专题商品关系" , businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}" )
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iShopSubjectProductRelationService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 专题商品关系详细
     */
    @PreAuthorize("@ss.hasPermi('shop:relation:list')" )
    @GetMapping(value = "/details/{id}" )
    public AjaxResult details(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopSubjectProductRelationService.getById(id));
    }
}
