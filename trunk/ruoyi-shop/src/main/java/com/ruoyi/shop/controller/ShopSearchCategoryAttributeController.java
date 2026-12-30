package com.ruoyi.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.shop.domain.ShopSearchCategoryAttribute;
import com.ruoyi.shop.service.IShopSearchCategoryAttributeService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.Date;
import java.util.List;

/**
 * 查询分类属性Controller
 *
 * @author ruoyi
 * @date 2021-04-25
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/searchCategoryAttribute")
public class ShopSearchCategoryAttributeController extends BaseController {

    private final IShopSearchCategoryAttributeService iShopSearchCategoryAttributeService;

    /**
     * 查询查询分类属性列表
     */
    @PreAuthorize("@ss.hasPermi('system:attribute:list')")
    @GetMapping("/list")
    public TableDataInfo list(ShopSearchCategoryAttribute shopSearchCategoryAttribute) {
        startPage();
        LambdaQueryWrapper<ShopSearchCategoryAttribute> lqw = new LambdaQueryWrapper<>();
        if (shopSearchCategoryAttribute.getStatus() != null) {
            lqw.eq(ShopSearchCategoryAttribute::getStatus, shopSearchCategoryAttribute.getStatus());
        }
        if (StringUtils.isNotBlank(shopSearchCategoryAttribute.getName())) {
            lqw.like(ShopSearchCategoryAttribute::getName, shopSearchCategoryAttribute.getName());
        }
        if (shopSearchCategoryAttribute.getSearchCategoryId() != null) {
            lqw.like(ShopSearchCategoryAttribute::getSearchCategoryId, shopSearchCategoryAttribute.getSearchCategoryId());
        }
        lqw.orderByDesc(ShopSearchCategoryAttribute::getCreateTime);
        List<ShopSearchCategoryAttribute> list = iShopSearchCategoryAttributeService.list(lqw);
        return getDataTable(list);
    }

    /**
     * 导出查询分类属性列表
     */
    @PreAuthorize("@ss.hasPermi('system:attribute:export')")
    @Log(title = "查询分类属性", businessType = BusinessType.EXPORT)
    @GetMapping("/export")
    public AjaxResult export(ShopSearchCategoryAttribute shopSearchCategoryAttribute) {
        LambdaQueryWrapper<ShopSearchCategoryAttribute> lqw = new LambdaQueryWrapper<>(shopSearchCategoryAttribute);
        List<ShopSearchCategoryAttribute> list = iShopSearchCategoryAttributeService.list(lqw);
        ExcelUtil<ShopSearchCategoryAttribute> util = new ExcelUtil<>(ShopSearchCategoryAttribute.class);
        return util.exportExcel(list, "attribute");
    }

    /**
     * 获取查询分类属性详细信息
     */
    @PreAuthorize("@ss.hasPermi('system:attribute:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id) {
        return AjaxResult.success(iShopSearchCategoryAttributeService.getById(id));
    }

    /**
     * 新增查询分类属性
     */
    @PreAuthorize("@ss.hasPermi('system:attribute:add')")
    @Log(title = "查询分类属性", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ShopSearchCategoryAttribute shopSearchCategoryAttribute) {
        shopSearchCategoryAttribute.setCreateTime(new Date());
        return toAjax(iShopSearchCategoryAttributeService.save(shopSearchCategoryAttribute) ? 1 : 0);
    }

    /**
     * 修改查询分类属性
     */
    @PreAuthorize("@ss.hasPermi('system:attribute:edit')")
    @Log(title = "查询分类属性", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ShopSearchCategoryAttribute shopSearchCategoryAttribute) {
        return toAjax(iShopSearchCategoryAttributeService.updateById(shopSearchCategoryAttribute) ? 1 : 0);
    }

    /**
     * 删除查询分类属性
     */
    @PreAuthorize("@ss.hasPermi('system:attribute:remove')")
    @Log(title = "查询分类属性", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iShopSearchCategoryAttributeService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 查询分类属性详细
     */
    @PreAuthorize("@ss.hasPermi('system:attribute:list')")
    @GetMapping(value = "/details/{id}")
    public AjaxResult details(@PathVariable("id") Long id) {
        return AjaxResult.success(iShopSearchCategoryAttributeService.getById(id));
    }
}
