package com.ruoyi.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.shop.domain.ShopMemberPrice;
import com.ruoyi.shop.service.IShopMemberPriceService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 商品会员价格Controller
 *
 * @author ruoyi
 * @date 2020-12-22
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/price" )
public class ShopMemberPriceController extends BaseController {

    private final IShopMemberPriceService iShopMemberPriceService;

    /**
     * 查询商品会员价格列表
     */
    @PreAuthorize("@ss.hasPermi('shop:price:list')")
    @GetMapping("/list")
    public TableDataInfo list(ShopMemberPrice shopMemberPrice)
    {
        startPage();
        LambdaQueryWrapper<ShopMemberPrice> lqw = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(shopMemberPrice.getMemberLevelName())){
            lqw.like(ShopMemberPrice::getMemberLevelName ,shopMemberPrice.getMemberLevelName());
        }
        List<ShopMemberPrice> list = iShopMemberPriceService.list(lqw);
        return getDataTable(list);
    }

    /**
     * 导出商品会员价格列表
     */
    @PreAuthorize("@ss.hasPermi('shop:price:export')" )
    @Log(title = "商品会员价格" , businessType = BusinessType.EXPORT)
    @GetMapping("/export" )
    public AjaxResult export(ShopMemberPrice shopMemberPrice) {
        LambdaQueryWrapper<ShopMemberPrice> lqw = new LambdaQueryWrapper<>(shopMemberPrice);
        List<ShopMemberPrice> list = iShopMemberPriceService.list(lqw);
        ExcelUtil<ShopMemberPrice> util = new ExcelUtil<>(ShopMemberPrice.class);
        return util.exportExcel(list, "price" );
    }

    /**
     * 获取商品会员价格详细信息
     */
    @PreAuthorize("@ss.hasPermi('shop:price:query')" )
    @GetMapping(value = "/{id}" )
    public AjaxResult getInfo(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopMemberPriceService.getById(id));
    }

    /**
     * 新增商品会员价格
     */
    @PreAuthorize("@ss.hasPermi('shop:price:add')" )
    @Log(title = "商品会员价格" , businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ShopMemberPrice shopMemberPrice) {
        return toAjax(iShopMemberPriceService.save(shopMemberPrice) ? 1 : 0);
    }

    /**
     * 修改商品会员价格
     */
    @PreAuthorize("@ss.hasPermi('shop:price:edit')" )
    @Log(title = "商品会员价格" , businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ShopMemberPrice shopMemberPrice) {
        return toAjax(iShopMemberPriceService.updateById(shopMemberPrice) ? 1 : 0);
    }

    /**
     * 删除商品会员价格
     */
    @PreAuthorize("@ss.hasPermi('shop:price:remove')" )
    @Log(title = "商品会员价格" , businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}" )
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iShopMemberPriceService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 商品会员价格详细
     */
    @PreAuthorize("@ss.hasPermi('shop:price:list')" )
    @GetMapping(value = "/details/{id}" )
    public AjaxResult details(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopMemberPriceService.getById(id));
    }
}
