package com.ruoyi.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.shop.domain.ShopSearchCategory;
import com.ruoyi.shop.service.IShopSearchCategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.Date;
import java.util.List;

/**
 * 查询分类表Controller
 *
 * @author ruoyi
 * @date 2021-04-25
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/searchCategory")
public class ShopSearchCategoryController extends BaseController {

    private final IShopSearchCategoryService iShopSearchCategoryService;

    /**
     * 查询查询分类表列表
     */
    @PreAuthorize("@ss.hasPermi('system:category:list')")
    @GetMapping("/list")
    public TableDataInfo list(ShopSearchCategory shopSearchCategory) {
        startPage();
        LambdaQueryWrapper<ShopSearchCategory> lqw = new LambdaQueryWrapper<>();
        if (shopSearchCategory.getStatus() != null) {
            lqw.eq(ShopSearchCategory::getStatus, shopSearchCategory.getStatus());
        }
        if (StringUtils.isNotBlank(shopSearchCategory.getName())) {
            lqw.like(ShopSearchCategory::getName, shopSearchCategory.getName());
        }
        lqw.orderByDesc(ShopSearchCategory::getCreateTime);
        List<ShopSearchCategory> list = iShopSearchCategoryService.list(lqw);
        return getDataTable(list);
    }

    /**
     * 导出查询分类表列表
     */
    @PreAuthorize("@ss.hasPermi('system:category:export')")
    @Log(title = "查询分类表", businessType = BusinessType.EXPORT)
    @GetMapping("/export")
    public AjaxResult export(ShopSearchCategory shopSearchCategory) {
        LambdaQueryWrapper<ShopSearchCategory> lqw = new LambdaQueryWrapper<>(shopSearchCategory);
        List<ShopSearchCategory> list = iShopSearchCategoryService.list(lqw);
        ExcelUtil<ShopSearchCategory> util = new ExcelUtil<>(ShopSearchCategory.class);
        return util.exportExcel(list, "category");
    }

    /**
     * 获取查询分类表详细信息
     */
    @PreAuthorize("@ss.hasPermi('system:category:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id) {
        return AjaxResult.success(iShopSearchCategoryService.getById(id));
    }

    /**
     * 新增查询分类表
     */
    @PreAuthorize("@ss.hasPermi('system:category:add')")
    @Log(title = "查询分类表", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ShopSearchCategory shopSearchCategory) {
        shopSearchCategory.setCreateTime(new Date());
        return toAjax(iShopSearchCategoryService.save(shopSearchCategory) ? 1 : 0);
    }

    /**
     * 修改查询分类表
     */
    @PreAuthorize("@ss.hasPermi('system:category:edit')")
    @Log(title = "查询分类表", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ShopSearchCategory shopSearchCategory) {
        return toAjax(iShopSearchCategoryService.updateById(shopSearchCategory) ? 1 : 0);
    }

    /**
     * 删除查询分类表
     */
    @PreAuthorize("@ss.hasPermi('system:category:remove')")
    @Log(title = "查询分类表", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iShopSearchCategoryService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 查询分类表详细
     */
    @PreAuthorize("@ss.hasPermi('system:category:list')")
    @GetMapping(value = "/details/{id}")
    public AjaxResult details(@PathVariable("id") Long id) {
        return AjaxResult.success(iShopSearchCategoryService.getById(id));
    }
}
