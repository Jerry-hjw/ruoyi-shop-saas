package com.ruoyi.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.shop.domain.ShopMemberProductCategoryRelation;
import com.ruoyi.shop.service.IShopMemberProductCategoryRelationService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 会员与产品分类关系（用户喜欢的分类）Controller
 *
 * @author ruoyi
 * @date 2021-03-09
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/memberProductCategoryRelation" )
public class ShopMemberProductCategoryRelationController extends BaseController {

    private final IShopMemberProductCategoryRelationService iShopMemberProductCategoryRelationService;

    /**
     * 查询会员与产品分类关系（用户喜欢的分类）列表
     */
    @PreAuthorize("@ss.hasPermi('shop:memberProductCategoryRelation:list')")
    @GetMapping("/list")
    public TableDataInfo list(ShopMemberProductCategoryRelation shopMemberProductCategoryRelation)
    {
        startPage();
        LambdaQueryWrapper<ShopMemberProductCategoryRelation> lqw = new LambdaQueryWrapper<>();
        List<ShopMemberProductCategoryRelation> list = iShopMemberProductCategoryRelationService.list(lqw);
        return getDataTable(list);
    }

    /**
     * 导出会员与产品分类关系（用户喜欢的分类）列表
     */
    @PreAuthorize("@ss.hasPermi('shop:memberProductCategoryRelation:export')" )
    @Log(title = "会员与产品分类关系（用户喜欢的分类）" , businessType = BusinessType.EXPORT)
    @GetMapping("/export" )
    public AjaxResult export(ShopMemberProductCategoryRelation shopMemberProductCategoryRelation) {
        LambdaQueryWrapper<ShopMemberProductCategoryRelation> lqw = new LambdaQueryWrapper<>(shopMemberProductCategoryRelation);
        List<ShopMemberProductCategoryRelation> list = iShopMemberProductCategoryRelationService.list(lqw);
        ExcelUtil<ShopMemberProductCategoryRelation> util = new ExcelUtil<>(ShopMemberProductCategoryRelation.class);
        return util.exportExcel(list, "memberProductCategoryRelation" );
    }

    /**
     * 获取会员与产品分类关系（用户喜欢的分类）详细信息
     */
    @PreAuthorize("@ss.hasPermi('shop:memberProductCategoryRelation:query')" )
    @GetMapping(value = "/{id}" )
    public AjaxResult getInfo(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopMemberProductCategoryRelationService.getById(id));
    }

    /**
     * 新增会员与产品分类关系（用户喜欢的分类）
     */
    @PreAuthorize("@ss.hasPermi('shop:memberProductCategoryRelation:add')" )
    @Log(title = "会员与产品分类关系（用户喜欢的分类）" , businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ShopMemberProductCategoryRelation shopMemberProductCategoryRelation) {
        return toAjax(iShopMemberProductCategoryRelationService.save(shopMemberProductCategoryRelation) ? 1 : 0);
    }

    /**
     * 修改会员与产品分类关系（用户喜欢的分类）
     */
    @PreAuthorize("@ss.hasPermi('shop:memberProductCategoryRelation:edit')" )
    @Log(title = "会员与产品分类关系（用户喜欢的分类）" , businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ShopMemberProductCategoryRelation shopMemberProductCategoryRelation) {
        return toAjax(iShopMemberProductCategoryRelationService.updateById(shopMemberProductCategoryRelation) ? 1 : 0);
    }

    /**
     * 删除会员与产品分类关系（用户喜欢的分类）
     */
    @PreAuthorize("@ss.hasPermi('shop:memberProductCategoryRelation:remove')" )
    @Log(title = "会员与产品分类关系（用户喜欢的分类）" , businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}" )
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iShopMemberProductCategoryRelationService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 会员与产品分类关系（用户喜欢的分类）详细
     */
    @PreAuthorize("@ss.hasPermi('shop:memberProductCategoryRelation:list')" )
    @GetMapping(value = "/details/{id}" )
    public AjaxResult details(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopMemberProductCategoryRelationService.getById(id));
    }
}
