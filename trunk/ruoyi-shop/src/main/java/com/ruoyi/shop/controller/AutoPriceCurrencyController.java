package com.ruoyi.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.shop.domain.AutoPriceCurrency;
import com.ruoyi.shop.service.IAutoPriceCurrencyService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 自动调价货币表Controller
 *
 * @author ruoyi
 * @date 2023-09-21
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/currency" )
public class AutoPriceCurrencyController extends BaseController {

    private final IAutoPriceCurrencyService iAutoPriceCurrencyService;

    /**
     * 查询自动调价货币表列表
     */
    @PreAuthorize("@ss.hasPermi('shop:currency:list')")
    @GetMapping("/list")
    public TableDataInfo list(AutoPriceCurrency autoPriceCurrency)
    {
        startPage();
        LambdaQueryWrapper<AutoPriceCurrency> lqw = new LambdaQueryWrapper<AutoPriceCurrency>();
        if (StringUtils.isNotBlank(autoPriceCurrency.getCurrencyName())){
            lqw.like(AutoPriceCurrency::getCurrencyName ,autoPriceCurrency.getCurrencyName());
        }
        if (StringUtils.isNotBlank(autoPriceCurrency.getCurrencyNameEn())){
            lqw.like(AutoPriceCurrency::getCurrencyNameEn ,autoPriceCurrency.getCurrencyNameEn());
        }
        if (StringUtils.isNotBlank(autoPriceCurrency.getStatus())){
            lqw.like(AutoPriceCurrency::getStatus ,autoPriceCurrency.getStatus());
        }
        if (autoPriceCurrency.getSort() != null){
            lqw.like(AutoPriceCurrency::getSort ,autoPriceCurrency.getSort());
        }
        lqw.orderByAsc(AutoPriceCurrency::getSort);
        List<AutoPriceCurrency> list = iAutoPriceCurrencyService.list(lqw);
        return getDataTable(list);
    }

    /**
     * 查询自动调价货币表列表
     */
    @GetMapping("/getList")
    public AjaxResult getList() {
        LambdaQueryWrapper<AutoPriceCurrency> lqw = new LambdaQueryWrapper<AutoPriceCurrency>();
        lqw.orderByAsc(AutoPriceCurrency::getSort);
        List<AutoPriceCurrency> list = iAutoPriceCurrencyService.list(lqw);
        return AjaxResult.success(list);
    }
    
    /**
     * 导出自动调价货币表列表
     */
    @PreAuthorize("@ss.hasPermi('shop:currency:export')" )
    @Log(title = "自动调价货币表" , businessType = BusinessType.EXPORT)
    @GetMapping("/export" )
    public AjaxResult export(AutoPriceCurrency autoPriceCurrency) {
        LambdaQueryWrapper<AutoPriceCurrency> lqw = new LambdaQueryWrapper<AutoPriceCurrency>(autoPriceCurrency);
        List<AutoPriceCurrency> list = iAutoPriceCurrencyService.list(lqw);
        ExcelUtil<AutoPriceCurrency> util = new ExcelUtil<AutoPriceCurrency>(AutoPriceCurrency. class);
        return util.exportExcel(list, "currency" );
    }

    /**
     * 获取自动调价货币表详细信息
     */
    @PreAuthorize("@ss.hasPermi('shop:currency:query')" )
    @GetMapping(value = "/{id}" )
    public AjaxResult getInfo(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iAutoPriceCurrencyService.getById(id));
    }

    /**
     * 新增自动调价货币表
     */
    @PreAuthorize("@ss.hasPermi('shop:currency:add')" )
    @Log(title = "自动调价货币表" , businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody AutoPriceCurrency autoPriceCurrency) {
        return toAjax(iAutoPriceCurrencyService.save(autoPriceCurrency) ? 1 : 0);
    }

    /**
     * 修改自动调价货币表
     */
    @PreAuthorize("@ss.hasPermi('shop:currency:edit')" )
    @Log(title = "自动调价货币表" , businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody AutoPriceCurrency autoPriceCurrency) {
        return toAjax(iAutoPriceCurrencyService.updateById(autoPriceCurrency) ? 1 : 0);
    }

    /**
     * 删除自动调价货币表
     */
    @PreAuthorize("@ss.hasPermi('shop:currency:remove')" )
    @Log(title = "自动调价货币表" , businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}" )
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iAutoPriceCurrencyService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 自动调价货币表详细
     */
    @PreAuthorize("@ss.hasPermi('shop:currency:list')" )
    @GetMapping(value = "/details/{id}" )
    public AjaxResult details(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iAutoPriceCurrencyService.getById(id));
    }
}
