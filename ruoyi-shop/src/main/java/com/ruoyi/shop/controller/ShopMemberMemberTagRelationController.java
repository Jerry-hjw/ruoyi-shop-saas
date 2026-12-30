package com.ruoyi.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.shop.domain.ShopMemberMemberTagRelation;
import com.ruoyi.shop.service.IShopMemberMemberTagRelationService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 用户和标签关系Controller
 *
 * @author ruoyi
 * @date 2021-03-09
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/memberMemberTagRelation" )
public class ShopMemberMemberTagRelationController extends BaseController {

    private final IShopMemberMemberTagRelationService iShopMemberMemberTagRelationService;

    /**
     * 查询用户和标签关系列表
     */
    @PreAuthorize("@ss.hasPermi('shop:memberMemberTagRelation:list')")
    @GetMapping("/list")
    public TableDataInfo list(ShopMemberMemberTagRelation shopMemberMemberTagRelation)
    {
        startPage();
        LambdaQueryWrapper<ShopMemberMemberTagRelation> lqw = new LambdaQueryWrapper<>();
        List<ShopMemberMemberTagRelation> list = iShopMemberMemberTagRelationService.list(lqw);
        return getDataTable(list);
    }

    /**
     * 导出用户和标签关系列表
     */
    @PreAuthorize("@ss.hasPermi('shop:memberMemberTagRelation:export')" )
    @Log(title = "用户和标签关系" , businessType = BusinessType.EXPORT)
    @GetMapping("/export" )
    public AjaxResult export(ShopMemberMemberTagRelation shopMemberMemberTagRelation) {
        LambdaQueryWrapper<ShopMemberMemberTagRelation> lqw = new LambdaQueryWrapper<>(shopMemberMemberTagRelation);
        List<ShopMemberMemberTagRelation> list = iShopMemberMemberTagRelationService.list(lqw);
        ExcelUtil<ShopMemberMemberTagRelation> util = new ExcelUtil<>(ShopMemberMemberTagRelation.class);
        return util.exportExcel(list, "memberMemberTagRelation" );
    }

    /**
     * 获取用户和标签关系详细信息
     */
    @PreAuthorize("@ss.hasPermi('shop:memberMemberTagRelation:query')" )
    @GetMapping(value = "/{id}" )
    public AjaxResult getInfo(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopMemberMemberTagRelationService.getById(id));
    }

    /**
     * 新增用户和标签关系
     */
    @PreAuthorize("@ss.hasPermi('shop:memberMemberTagRelation:add')" )
    @Log(title = "用户和标签关系" , businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ShopMemberMemberTagRelation shopMemberMemberTagRelation) {
        return toAjax(iShopMemberMemberTagRelationService.save(shopMemberMemberTagRelation) ? 1 : 0);
    }

    /**
     * 修改用户和标签关系
     */
    @PreAuthorize("@ss.hasPermi('shop:memberMemberTagRelation:edit')" )
    @Log(title = "用户和标签关系" , businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ShopMemberMemberTagRelation shopMemberMemberTagRelation) {
        return toAjax(iShopMemberMemberTagRelationService.updateById(shopMemberMemberTagRelation) ? 1 : 0);
    }

    /**
     * 删除用户和标签关系
     */
    @PreAuthorize("@ss.hasPermi('shop:memberMemberTagRelation:remove')" )
    @Log(title = "用户和标签关系" , businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}" )
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iShopMemberMemberTagRelationService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 用户和标签关系详细
     */
    @PreAuthorize("@ss.hasPermi('shop:memberMemberTagRelation:list')" )
    @GetMapping(value = "/details/{id}" )
    public AjaxResult details(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopMemberMemberTagRelationService.getById(id));
    }
}
