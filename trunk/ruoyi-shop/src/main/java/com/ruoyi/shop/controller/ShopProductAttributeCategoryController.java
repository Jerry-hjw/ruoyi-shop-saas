package com.ruoyi.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.shop.domain.ShopProduct;
import com.ruoyi.shop.domain.ShopProductAttribute;
import com.ruoyi.shop.domain.ShopProductAttributeCategory;
import com.ruoyi.shop.service.IShopProductAttributeCategoryService;
import com.ruoyi.shop.service.IShopProductAttributeService;
import com.ruoyi.shop.service.IShopProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.Date;
import java.util.List;

/**
 * 产品属性分类Controller
 *
 * @author ruoyi
 * @date 2020-12-23
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/productAttribute/category" )
public class ShopProductAttributeCategoryController extends BaseController {

    private final IShopProductAttributeCategoryService iShopProductAttributeCategoryService;

    private final IShopProductAttributeService iShopProductAttributeService;

    private final IShopProductService iShopProductService;
    /**
     * 查询产品属性分类列表
     */
    @PreAuthorize("@ss.hasPermi('shop:attributeType:list')")
    @GetMapping("/list")
    public TableDataInfo list(ShopProductAttributeCategory shopProductAttributeCategory)
    {
        startPage();
        LambdaQueryWrapper<ShopProductAttributeCategory> lqw = new LambdaQueryWrapper<>();
        if (shopProductAttributeCategory.getName() != null){
            lqw.like(ShopProductAttributeCategory::getName ,shopProductAttributeCategory.getName());
        }
        List<ShopProductAttributeCategory> list = iShopProductAttributeCategoryService.list(lqw);
        return getDataTable(list);
    }

    /**
     * 导出产品属性分类列表
     */
    @PreAuthorize("@ss.hasPermi('shop:attributeType:export')" )
    @Log(title = "产品属性分类" , businessType = BusinessType.EXPORT)
    @GetMapping("/export" )
    public AjaxResult export(ShopProductAttributeCategory shopProductAttributeCategory) {
        LambdaQueryWrapper<ShopProductAttributeCategory> lqw = new LambdaQueryWrapper<>(shopProductAttributeCategory);
        List<ShopProductAttributeCategory> list = iShopProductAttributeCategoryService.list(lqw);
        ExcelUtil<ShopProductAttributeCategory> util = new ExcelUtil<>(ShopProductAttributeCategory.class);
        return util.exportExcel(list, "type" );
    }

    /**
     * 获取产品属性分类详细信息
     */
    @PreAuthorize("@ss.hasPermi('shop:attributeType:query')" )
    @GetMapping(value = "/{id}" )
    public AjaxResult getInfo(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopProductAttributeCategoryService.getById(id));
    }

    /**
     * 新增产品属性分类
     */
    @PreAuthorize("@ss.hasPermi('shop:attributeType:add')" )
    @Log(title = "产品属性分类" , businessType = BusinessType.INSERT)
    @PostMapping("/add")
    public AjaxResult add(@RequestBody ShopProductAttributeCategory shopProductAttributeCategory) {
        shopProductAttributeCategory.setCreateTime(new Date());
        return toAjax(iShopProductAttributeCategoryService.save(shopProductAttributeCategory) ? 1 : 0);
    }

    /**
     * 修改产品属性分类
     */
    @PreAuthorize("@ss.hasPermi('shop:attributeType:edit')" )
    @Log(title = "产品属性分类" , businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ShopProductAttributeCategory shopProductAttributeCategory) {
        return toAjax(iShopProductAttributeCategoryService.updateById(shopProductAttributeCategory) ? 1 : 0);
    }

    /**
     * 删除产品属性分类
     */
    @PreAuthorize("@ss.hasPermi('shop:attributeType:remove')" )
    @Log(title = "产品属性分类" , businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}" )
    @Transactional
    public AjaxResult remove(@PathVariable Long[] ids) {
        LambdaQueryWrapper<ShopProduct> shopProductLambdaQueryWrapper = new LambdaQueryWrapper<>();
        shopProductLambdaQueryWrapper.eq(ShopProduct::getProductAttributeCategoryId,ids[0]);
        List<ShopProduct> shopProductList = iShopProductService.list(shopProductLambdaQueryWrapper);
        if (shopProductList.size() > 0){
            return AjaxResult.error("有商品引用了属性类型，不可删除！");
        }
        List<Long> idList = Arrays.asList(ids);
        QueryWrapper<ShopProductAttribute> queryWrapper = new QueryWrapper<>();
        idList.forEach(id->queryWrapper.in("PRODUCT_ATTRIBUTE_CATEGORY_ID",id));
        iShopProductAttributeService.remove(queryWrapper);
        return toAjax(iShopProductAttributeCategoryService.removeByIds(idList) ? 1 : 0);
    }

    /**
     * 产品属性分类详细
     */
    @PreAuthorize("@ss.hasPermi('shop:attributeType:list')" )
    @GetMapping(value = "/details/{id}" )
    public AjaxResult details(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopProductAttributeCategoryService.getById(id));
    }
}
