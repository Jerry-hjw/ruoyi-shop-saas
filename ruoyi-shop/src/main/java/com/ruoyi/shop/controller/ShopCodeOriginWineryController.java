package com.ruoyi.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.enums.DeleteStatus;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.shop.domain.ShopCodeOriginWinery;
import com.ruoyi.shop.domain.ShopProduct;
import com.ruoyi.shop.model.ShopCodeOriginWineryModel;
import com.ruoyi.shop.service.IShopCodeOriginWineryService;
import com.ruoyi.shop.service.IShopProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 生產酒莊Controller
 *
 * @author ruoyi
 * @date 2021-03-16
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/shopCodeOriginWinery")
public class ShopCodeOriginWineryController extends BaseController {

    private final IShopCodeOriginWineryService shopCodeOriginWineryService;
    private final IShopProductService productService;

    /**
     * 查询生產酒莊及系列代碼列表
     */
    @PreAuthorize("@ss.hasPermi('shop:winery:list')")
    @GetMapping("/list")
    public TableDataInfo list(ShopCodeOriginWinery shopCodeOriginWinery) {
        startPage();
        LambdaQueryWrapper<ShopCodeOriginWinery> lqw = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(shopCodeOriginWinery.getName())) {
            lqw.like(ShopCodeOriginWinery::getName, shopCodeOriginWinery.getName());
        }
        lqw.eq(ShopCodeOriginWinery::getLevel, 1);
        lqw.orderByAsc(ShopCodeOriginWinery::getCode);
        List<ShopCodeOriginWinery> list = this.shopCodeOriginWineryService.list(lqw);
        if (list != null && list.size() > 0) {
            for (ShopCodeOriginWinery parent : list) {
                LambdaQueryWrapper<ShopCodeOriginWinery> innerLqw = new LambdaQueryWrapper<>();
                innerLqw.eq(ShopCodeOriginWinery::getLevel, 2);
                innerLqw.eq(ShopCodeOriginWinery::getParentId, parent.getId());
                innerLqw.orderByAsc(ShopCodeOriginWinery::getCode);
                List<ShopCodeOriginWinery> children = this.shopCodeOriginWineryService.list(innerLqw);
                if (children != null && children.size() > 0) {
                    parent.setChildren(children);
                }
            }
        }
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('shop:winery:list')")
    @GetMapping("/list/AllParent")
    public AjaxResult listAllParent() {
        LambdaQueryWrapper<ShopCodeOriginWinery> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ShopCodeOriginWinery::getLevel, 1);
        lqw.orderByAsc(ShopCodeOriginWinery::getCode);
        return AjaxResult.success(this.shopCodeOriginWineryService.list(lqw));
    }

    /**
     * 导出生產酒莊及系列代碼列表
     */
    @PreAuthorize("@ss.hasPermi('shop:winery:export')")
    @Log(title = "生產酒莊及系列代碼", businessType = BusinessType.EXPORT)
    @GetMapping("/export")
    public AjaxResult export(ShopCodeOriginWinery shopCodeOriginWinery) {
        LambdaQueryWrapper<ShopCodeOriginWinery> lqw = new LambdaQueryWrapper<>(shopCodeOriginWinery);
        List<ShopCodeOriginWinery> list = this.shopCodeOriginWineryService.list(lqw);
        ExcelUtil<ShopCodeOriginWinery> util = new ExcelUtil<>(ShopCodeOriginWinery.class);
        return util.exportExcel(list, "winery");
    }

    /**
     * 获取生產酒莊及系列代碼详细信息
     */
    @PreAuthorize("@ss.hasPermi('shop:winery:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id) {
        return AjaxResult.success(this.shopCodeOriginWineryService.getById(id));
    }

    /**
     * 新增生產酒莊及系列代碼
     */
    @PreAuthorize("@ss.hasPermi('shop:winery:add')")
    @Log(title = "生產酒莊及系列代碼", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ShopCodeOriginWinery shopCodeOriginWinery) {
//        this.shopCodeOriginWineryService.saveShopCodeOriginWinery(shopCodeOriginWinery);
        return AjaxResult.success(this.shopCodeOriginWineryService.saveShopCodeOriginWinery(shopCodeOriginWinery));
    }

    /**
     * 修改生產酒莊及系列代碼
     */
    @PreAuthorize("@ss.hasPermi('shop:winery:edit')")
    @Log(title = "生產酒莊及系列代碼", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ShopCodeOriginWinery shopCodeOriginWinery) {
        Boolean result = shopCodeOriginWineryService.ifExistsCode(shopCodeOriginWinery);
        if (result) {
            throw new RuntimeException("代码已存在");
        }
        boolean r = this.shopCodeOriginWineryService.updateCodeOriginWinery(shopCodeOriginWinery);
        return toAjax(r);
    }

    /**
     * 删除生產酒莊及系列代碼
     */
    @PreAuthorize("@ss.hasPermi('shop:winery:remove')")
    @Log(title = "生產酒莊及系列代碼", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        List<ShopCodeOriginWinery> wineryList = this.shopCodeOriginWineryService.listByIds(Arrays.asList(ids));
        if (wineryList != null && wineryList.size() > 0) {
            for (ShopCodeOriginWinery winery : wineryList) {
                List<ShopProduct> productList = this.productService.list(new LambdaQueryWrapper<ShopProduct>()
                        .eq(ShopProduct::getCodeOriginWineryId, winery.getParentId())
                        .eq(ShopProduct::getCodeOriginWineryCode, winery.getCode())
                        .eq(ShopProduct::getDeleteStatus, DeleteStatus.NOT_DELETE.getCode())
                );
                if (productList != null && productList.size() > 0) {
                    throw new RuntimeException("该编码已被使用，无法删除");
                }
            }
        }
        return toAjax(this.shopCodeOriginWineryService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 生產酒莊及系列代碼详细
     */
    @PreAuthorize("@ss.hasPermi('shop:winery:list')")
    @GetMapping(value = "/details/{id}")
    public AjaxResult details(@PathVariable("id") Long id) {
        return AjaxResult.success(this.shopCodeOriginWineryService.getById(id));
    }

    @GetMapping("/treeList")
    public AjaxResult treeList() {
        List<ShopCodeOriginWineryModel> list = shopCodeOriginWineryService.getSelectList();
        return AjaxResult.success(list);
    }

    @GetMapping("/listAll")
    public AjaxResult listAll() {
        List<ShopCodeOriginWinery> list = shopCodeOriginWineryService.list();
        return AjaxResult.success(list);
    }

}
