package com.ruoyi.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.shop.domain.ShopOrderReturnReason;
import com.ruoyi.shop.service.IShopOrderReturnReasonService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.Date;
import java.util.List;

/**
 * 退货原因Controller
 *
 * @author ruoyi
 * @date 2021-02-22
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/orderReturnReason" )
public class ShopOrderReturnReasonController extends BaseController {

    private final IShopOrderReturnReasonService iShopOrderReturnReasonService;

    /**
     * 查询退货原因列表
     */
    @PreAuthorize("@ss.hasPermi('shop:orderReturnReason:list')")
    @GetMapping("/list")
    public TableDataInfo list(ShopOrderReturnReason shopOrderReturnReason)
    {
        startPage();
        LambdaQueryWrapper<ShopOrderReturnReason> lqw = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(shopOrderReturnReason.getName())){
            lqw.like(ShopOrderReturnReason::getName ,shopOrderReturnReason.getName());
        }
        if (shopOrderReturnReason.getSort() != null){
            lqw.like(ShopOrderReturnReason::getSort ,shopOrderReturnReason.getSort());
        }
        if (shopOrderReturnReason.getStatus() != null){
            lqw.like(ShopOrderReturnReason::getStatus ,shopOrderReturnReason.getStatus());
        }
        lqw.orderByDesc(ShopOrderReturnReason::getSort);
        List<ShopOrderReturnReason> list = iShopOrderReturnReasonService.list(lqw);
        return getDataTable(list);
    }

    /**
     * 导出退货原因列表
     */
    @PreAuthorize("@ss.hasPermi('shop:orderReturnReason:export')" )
    @Log(title = "退货原因" , businessType = BusinessType.EXPORT)
    @GetMapping("/export" )
    public AjaxResult export(ShopOrderReturnReason shopOrderReturnReason) {
        LambdaQueryWrapper<ShopOrderReturnReason> lqw = new LambdaQueryWrapper<>(shopOrderReturnReason);
        List<ShopOrderReturnReason> list = iShopOrderReturnReasonService.list(lqw);
        ExcelUtil<ShopOrderReturnReason> util = new ExcelUtil<>(ShopOrderReturnReason.class);
        return util.exportExcel(list, "orderReturnReason" );
    }

    /**
     * 获取退货原因详细信息
     */
    @PreAuthorize("@ss.hasPermi('shop:orderReturnReason:query')" )
    @GetMapping(value = "/{id}" )
    public AjaxResult getInfo(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopOrderReturnReasonService.getById(id));
    }

    /**
     * 新增退货原因
     */
    @PreAuthorize("@ss.hasPermi('shop:orderReturnReason:add')" )
    @Log(title = "退货原因" , businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ShopOrderReturnReason shopOrderReturnReason) {
        if(iShopOrderReturnReasonService.checkName(shopOrderReturnReason.getName())){
            return AjaxResult.error("已存在该退货类型");
        }
        shopOrderReturnReason.setCreateTime(new Date());
        return toAjax(iShopOrderReturnReasonService.save(shopOrderReturnReason) ? 1 : 0);
    }

    /**
     * 修改退货原因
     */
    @PreAuthorize("@ss.hasPermi('shop:orderReturnReason:edit')" )
    @Log(title = "退货原因" , businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ShopOrderReturnReason shopOrderReturnReason) {
        ShopOrderReturnReason orderReturnReason = iShopOrderReturnReasonService.getById(shopOrderReturnReason.getId());
        if(iShopOrderReturnReasonService.checkName(shopOrderReturnReason.getName()) && !orderReturnReason.getName().equals(shopOrderReturnReason.getName())){
            return AjaxResult.error("已存在该退货类型");
        }
        return toAjax(iShopOrderReturnReasonService.updateById(shopOrderReturnReason) ? 1 : 0);
    }

    /**
     * 删除退货原因
     */
    @PreAuthorize("@ss.hasPermi('shop:orderReturnReason:remove')" )
    @Log(title = "退货原因" , businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}" )
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iShopOrderReturnReasonService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 退货原因详细
     */
    @PreAuthorize("@ss.hasPermi('shop:orderReturnReason:list')" )
    @GetMapping(value = "/details/{id}" )
    public AjaxResult details(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopOrderReturnReasonService.getById(id));
    }
}
