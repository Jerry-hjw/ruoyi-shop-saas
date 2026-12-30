package com.ruoyi.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.shop.domain.ShopProductAttributeValue;
import com.ruoyi.shop.service.IShopProductAttributeValueService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 存储产品参数信息的Controller
 *
 * @author ruoyi
 * @date 2020-12-22
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/value" )
public class ShopProductAttributeValueController extends BaseController {

    private final IShopProductAttributeValueService iShopProductAttributeValueService;

    /**
     * 查询存储产品参数信息的列表
     */
    @PreAuthorize("@ss.hasPermi('shop:value:list')")
    @GetMapping("/list")
    public TableDataInfo list(ShopProductAttributeValue shopProductAttributeValue)
    {
        startPage();
        LambdaQueryWrapper<ShopProductAttributeValue> lqw = new LambdaQueryWrapper<>();
        List<ShopProductAttributeValue> list = iShopProductAttributeValueService.list(lqw);
        return getDataTable(list);
    }

    /**
     * 导出存储产品参数信息的列表
     */
    @PreAuthorize("@ss.hasPermi('shop:value:export')" )
    @Log(title = "存储产品参数信息的" , businessType = BusinessType.EXPORT)
    @GetMapping("/export" )
    public AjaxResult export(ShopProductAttributeValue shopProductAttributeValue) {
        LambdaQueryWrapper<ShopProductAttributeValue> lqw = new LambdaQueryWrapper<>(shopProductAttributeValue);
        List<ShopProductAttributeValue> list = iShopProductAttributeValueService.list(lqw);
        ExcelUtil<ShopProductAttributeValue> util = new ExcelUtil<>(ShopProductAttributeValue.class);
        return util.exportExcel(list, "value" );
    }

    /**
     * 获取存储产品参数信息的详细信息
     */
    @PreAuthorize("@ss.hasPermi('shop:value:query')" )
    @GetMapping(value = "/{id}" )
    public AjaxResult getInfo(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopProductAttributeValueService.getById(id));
    }

    /**
     * 新增存储产品参数信息的
     */
    @PreAuthorize("@ss.hasPermi('shop:value:add')" )
    @Log(title = "存储产品参数信息的" , businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ShopProductAttributeValue shopProductAttributeValue) {
        return toAjax(iShopProductAttributeValueService.save(shopProductAttributeValue) ? 1 : 0);
    }

    /**
     * 修改存储产品参数信息的
     */
    @PreAuthorize("@ss.hasPermi('shop:value:edit')" )
    @Log(title = "存储产品参数信息的" , businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ShopProductAttributeValue shopProductAttributeValue) {
        return toAjax(iShopProductAttributeValueService.updateById(shopProductAttributeValue) ? 1 : 0);
    }

    /**
     * 删除存储产品参数信息的
     */
    @PreAuthorize("@ss.hasPermi('shop:value:remove')" )
    @Log(title = "存储产品参数信息的" , businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}" )
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iShopProductAttributeValueService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 存储产品参数信息的详细
     */
    @PreAuthorize("@ss.hasPermi('shop:value:list')" )
    @GetMapping(value = "/details/{id}" )
    public AjaxResult details(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopProductAttributeValueService.getById(id));
    }
}
