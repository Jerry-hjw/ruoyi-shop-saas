package com.ruoyi.shop.controller;

import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.shop.domain.ShopChangeProductPriceHistory;
import com.ruoyi.shop.service.IShopChangeProductPriceHistoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 调价单历史Controller
 *
 * @author ruoyi
 * @date 2022-02-17
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/history" )
public class ShopChangeProductPriceHistoryController extends BaseController {

    private final IShopChangeProductPriceHistoryService iShopChangeProductPriceHistoryService;

    /**
     * 查询调价单历史列表
     */
    @PreAuthorize("@ss.hasPermi('shop:history:list')")
    @GetMapping("/list")
    public TableDataInfo list(ShopChangeProductPriceHistory shopChangeProductPriceHistory)
    {
        startPage();
        List<ShopChangeProductPriceHistory> list = iShopChangeProductPriceHistoryService.showShopChangeProductPriceHistory(shopChangeProductPriceHistory);
        return getDataTable(list);
    }

    /**
     * 导出调价单历史列表
     */
    @PreAuthorize("@ss.hasPermi('shop:history:export')" )
    @Log(title = "调价单历史" , businessType = BusinessType.EXPORT)
    @GetMapping("/export" )
    public AjaxResult export(ShopChangeProductPriceHistory shopChangeProductPriceHistory) {
        List<ShopChangeProductPriceHistory> list = iShopChangeProductPriceHistoryService.showShopChangeProductPriceHistory(shopChangeProductPriceHistory);
        ExcelUtil<ShopChangeProductPriceHistory> util = new ExcelUtil<>(ShopChangeProductPriceHistory.class);
        return util.exportExcel(list, "history" );
    }

    /**
     * 获取调价单历史详细信息
     */
    @PreAuthorize("@ss.hasPermi('shop:history:query')" )
    @GetMapping(value = "/{id}" )
    public AjaxResult getInfo(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopChangeProductPriceHistoryService.getById(id));
    }

    /**
     * 新增调价单历史
     */
    @PreAuthorize("@ss.hasPermi('shop:history:add')" )
    @Log(title = "调价单历史" , businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ShopChangeProductPriceHistory shopChangeProductPriceHistory) {
        return toAjax(iShopChangeProductPriceHistoryService.save(shopChangeProductPriceHistory) ? 1 : 0);
    }

    /**
     * 修改调价单历史
     */
    @PreAuthorize("@ss.hasPermi('shop:history:edit')" )
    @Log(title = "调价单历史" , businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ShopChangeProductPriceHistory shopChangeProductPriceHistory) {
        return toAjax(iShopChangeProductPriceHistoryService.updateById(shopChangeProductPriceHistory) ? 1 : 0);
    }

    /**
     * 删除调价单历史
     */
    @PreAuthorize("@ss.hasPermi('shop:history:remove')" )
    @Log(title = "调价单历史" , businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}" )
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iShopChangeProductPriceHistoryService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 调价单历史详细
     */
    @PreAuthorize("@ss.hasPermi('shop:history:list')" )
    @GetMapping(value = "/details/{id}" )
    public AjaxResult details(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopChangeProductPriceHistoryService.getById(id));
    }
}
