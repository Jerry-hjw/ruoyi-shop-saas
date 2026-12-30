package com.ruoyi.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.shop.domain.ShopProductAttribute;
import com.ruoyi.shop.domain.ShopProductAttributeType;
import com.ruoyi.shop.service.IShopProductAttributeService;
import com.ruoyi.shop.service.IShopProductAttributeTypeService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 产品属性分类Controller
 *
 * @author ruoyi
 * @date 2020-12-21
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
    @RequestMapping("/shop/attributeType" )
public class ShopProductAttributeTypeController extends BaseController {
    @Autowired
    private final IShopProductAttributeTypeService iShopProductAttributeTypeService;
    @Autowired
    private final IShopProductAttributeService iShopProductAttributeService;
    /**
     * 查询产品属性分类列表
     */
    @PreAuthorize("@ss.hasPermi('shop:attributeType:list')")
    @GetMapping("/list")
    public TableDataInfo list(ShopProductAttributeType shopProductAttributeType)
    {
        startPage();
        LambdaQueryWrapper<ShopProductAttributeType> lqw = new LambdaQueryWrapper<>();
        if (shopProductAttributeType.getName() != null){
            lqw.like(ShopProductAttributeType::getName ,shopProductAttributeType.getName());
        }
        List<ShopProductAttributeType> list = iShopProductAttributeTypeService.list(lqw);
        return getDataTable(list);
    }

    /**
     * 导出产品属性分类列表
     */
    @PreAuthorize("@ss.hasPermi('shop:attributeType:export')" )
    @Log(title = "产品属性分类" , businessType = BusinessType.EXPORT)
    @GetMapping("/export" )
    public AjaxResult export(ShopProductAttributeType shopProductAttributeType) {
        LambdaQueryWrapper<ShopProductAttributeType> lqw = new LambdaQueryWrapper<>(shopProductAttributeType);
        List<ShopProductAttributeType> list = iShopProductAttributeTypeService.list(lqw);
        ExcelUtil<ShopProductAttributeType> util = new ExcelUtil<>(ShopProductAttributeType.class);
        return util.exportExcel(list, "type" );
    }

    /**
     * 获取产品属性分类详细信息
     */
    @PreAuthorize("@ss.hasPermi('shop:attributeType:query')" )
    @GetMapping(value = "/{id}" )
    public AjaxResult getInfo(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopProductAttributeTypeService.getById(id));
    }

    /**
     * 新增产品属性分类
     */
    @PreAuthorize("@ss.hasPermi('shop:attributeType:add')" )
    @Log(title = "产品属性分类" , businessType = BusinessType.INSERT)
    @PostMapping("/add")
    public AjaxResult add(@RequestBody ShopProductAttributeType shopProductAttributeType) {
        return toAjax(iShopProductAttributeTypeService.save(shopProductAttributeType) ? 1 : 0);
    }

    /**
     * 修改产品属性分类
     */
    @PreAuthorize("@ss.hasPermi('shop:attributeType:edit')" )
    @Log(title = "产品属性分类" , businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ShopProductAttributeType shopProductAttributeType) {
        return toAjax(iShopProductAttributeTypeService.updateById(shopProductAttributeType) ? 1 : 0);
    }

    /**
     * 删除产品属性分类
     */
    @PreAuthorize("@ss.hasPermi('shop:attributeType:remove')" )
    @Log(title = "产品属性分类" , businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}" )
    @Transactional
    public AjaxResult remove(@PathVariable Long[] ids) {
        List<Long> idList = Arrays.asList(ids);
        QueryWrapper<ShopProductAttribute> queryWrapper = new QueryWrapper<>();
        idList.forEach(id->queryWrapper.in("PRODUCT_ATTRIBUTE_CATEGORY_ID",id));
        iShopProductAttributeService.remove(queryWrapper);
        return toAjax(iShopProductAttributeTypeService.removeByIds(idList) ? 1 : 0);
    }

    /**
     * 产品属性分类详细
     */
    @PreAuthorize("@ss.hasPermi('shop:attributeType:list')" )
    @GetMapping(value = "/details/{id}" )
    public AjaxResult details(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopProductAttributeTypeService.getById(id));
    }
}
