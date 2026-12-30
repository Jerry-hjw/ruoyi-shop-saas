package com.ruoyi.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.shop.domain.ShopPayTypeStatus;
import com.ruoyi.shop.service.IShopPayTypeStatusService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 支付类型表Controller
 *
 * @author ruoyi
 * @date 2021-06-03
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/shopPayTypeStatus" )
public class ShopPayTypeStatusController extends BaseController {

    private final IShopPayTypeStatusService iShopPayTypeStatusService;

    /**
     * 查询支付类型表列表
     */
    @PreAuthorize("@ss.hasPermi('shop:shopPayTypeStatus:list')")
    @GetMapping("/list")
    public TableDataInfo list(ShopPayTypeStatus shopPayTypeStatus)
    {
        startPage();
        LambdaQueryWrapper<ShopPayTypeStatus> lqw = new LambdaQueryWrapper<>();
        List<ShopPayTypeStatus> list = iShopPayTypeStatusService.list(lqw);
        return getDataTable(list);
    }

    /**
     * 导出支付类型表列表
     */
    @PreAuthorize("@ss.hasPermi('shop:shopPayTypeStatus:export')" )
    @Log(title = "支付类型表" , businessType = BusinessType.EXPORT)
    @GetMapping("/export" )
    public AjaxResult export(ShopPayTypeStatus shopPayTypeStatus) {
        LambdaQueryWrapper<ShopPayTypeStatus> lqw = new LambdaQueryWrapper<>(shopPayTypeStatus);
        List<ShopPayTypeStatus> list = iShopPayTypeStatusService.list(lqw);
        ExcelUtil<ShopPayTypeStatus> util = new ExcelUtil<>(ShopPayTypeStatus.class);
        return util.exportExcel(list, "shopPayTypeStatus" );
    }

    /**
     * 获取支付类型表详细信息
     */
    @PreAuthorize("@ss.hasPermi('shop:shopPayTypeStatus:query')" )
    @GetMapping(value = "/{id}" )
    public AjaxResult getInfo(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopPayTypeStatusService.getById(id));
    }

    /**
     * 新增支付类型表
     */
    @PreAuthorize("@ss.hasPermi('shop:shopPayTypeStatus:add')" )
    @Log(title = "支付类型表" , businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ShopPayTypeStatus shopPayTypeStatus) {
        return toAjax(iShopPayTypeStatusService.save(shopPayTypeStatus) ? 1 : 0);
    }

    /**
     * 修改支付类型表
     */
    @PreAuthorize("@ss.hasPermi('shop:shopPayTypeStatus:edit')" )
    @Log(title = "支付类型表" , businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ShopPayTypeStatus shopPayTypeStatus) {
        return toAjax(iShopPayTypeStatusService.updateById(shopPayTypeStatus) ? 1 : 0);
    }

    /**
     * 删除支付类型表
     */
    @PreAuthorize("@ss.hasPermi('shop:shopPayTypeStatus:remove')" )
    @Log(title = "支付类型表" , businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}" )
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iShopPayTypeStatusService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 支付类型表详细
     */
    @PreAuthorize("@ss.hasPermi('shop:shopPayTypeStatus:list')" )
    @GetMapping(value = "/details/{id}" )
    public AjaxResult details(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopPayTypeStatusService.getById(id));
    }
}
