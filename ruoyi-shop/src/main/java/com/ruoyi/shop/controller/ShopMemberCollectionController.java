package com.ruoyi.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.shop.domain.ShopMemberCollection;
import com.ruoyi.shop.service.IShopMemberCollectionService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 商品收藏Controller
 *
 * @author ruoyi
 * @date 2021-03-17
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/shopMemberCollection" )
public class ShopMemberCollectionController extends BaseController {

    private final IShopMemberCollectionService iShopMemberCollectionService;

    /**
     * 查询商品收藏列表
     */
    @PreAuthorize("@ss.hasPermi('shop:shopMemberCollection:list')")
    @GetMapping("/list")
    public TableDataInfo list(ShopMemberCollection shopMemberCollection)
    {
        startPage();
        LambdaQueryWrapper<ShopMemberCollection> lqw = new LambdaQueryWrapper<>();
        List<ShopMemberCollection> list = iShopMemberCollectionService.list(lqw);
        return getDataTable(list);
    }

    /**
     * 导出商品收藏列表
     */
    @PreAuthorize("@ss.hasPermi('shop:shopMemberCollection:export')" )
    @GetMapping("/export" )
    public AjaxResult export(ShopMemberCollection shopMemberCollection) {
        LambdaQueryWrapper<ShopMemberCollection> lqw = new LambdaQueryWrapper<>(shopMemberCollection);
        List<ShopMemberCollection> list = iShopMemberCollectionService.list(lqw);
        ExcelUtil<ShopMemberCollection> util = new ExcelUtil<>(ShopMemberCollection.class);
        return util.exportExcel(list, "shopMemberCollection" );
    }

    /**
     * 获取商品收藏详细信息
     */
    @PreAuthorize("@ss.hasPermi('shop:shopMemberCollection:query')" )
    @GetMapping(value = "/{id}" )
    public AjaxResult getInfo(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopMemberCollectionService.getById(id));
    }

    /**
     * 新增商品收藏
     */
    @PreAuthorize("@ss.hasPermi('shop:shopMemberCollection:add')" )
    @PostMapping
    public AjaxResult add(@RequestBody ShopMemberCollection shopMemberCollection) {
        return toAjax(iShopMemberCollectionService.save(shopMemberCollection) ? 1 : 0);
    }

    /**
     * 修改商品收藏
     */
    @PreAuthorize("@ss.hasPermi('shop:shopMemberCollection:edit')" )
    @PutMapping
    public AjaxResult edit(@RequestBody ShopMemberCollection shopMemberCollection) {
        return toAjax(iShopMemberCollectionService.updateById(shopMemberCollection) ? 1 : 0);
    }

    /**
     * 删除商品收藏
     */
    @PreAuthorize("@ss.hasPermi('shop:shopMemberCollection:remove')" )
    @DeleteMapping("/{ids}" )
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iShopMemberCollectionService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 商品收藏详细
     */
    @PreAuthorize("@ss.hasPermi('shop:shopMemberCollection:list')" )
    @GetMapping(value = "/details/{id}" )
    public AjaxResult details(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopMemberCollectionService.getById(id));
    }
}
