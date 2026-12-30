package com.ruoyi.tx.controller;

import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.tx.domain.TxCurrency;
import com.ruoyi.tx.service.ITxCurrencyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 货币代码管理Controller
 *
 * @author ruoyi
 * @date 2020-08-12
 */
@RestController
@RequestMapping("/tx/currency" )
public class TxCurrencyController extends BaseController {

    @Autowired
    private ITxCurrencyService iTxCurrencyService;

    /**
     * 查询货币代码列表
     */
    @PreAuthorize("@ss.hasPermi('tx:currency:list')")
    @GetMapping("/list")
    public TableDataInfo list(TxCurrency txCurrency)
    {
        startPage();
        List<TxCurrency> list = iTxCurrencyService.list(txCurrency);
        return getDataTable(list);
    }

    /**
     * 导出【请填写功能名称】列表
     */
//    @PreAuthorize("@ss.hasPermi('tx:currency:export')" )
//    @GetMapping("/export" )
//    public AjaxResult export(TxCurrency txCurrency) {
//        LambdaQueryWrapper<TxCurrency> lqw = new LambdaQueryWrapper<TxCurrency>(txCurrency);
//        List<TxCurrency> list = iTxCurrencyService.list(lqw);
//        ExcelUtil<TxCurrency> util = new ExcelUtil<TxCurrency>(TxCurrency. class);
//        return util.exportExcel(list, "currency" );
//    }


    /**
     * 获取货币代码详细信息
     */
    @PreAuthorize("@ss.hasPermi('tx:currency:query')" )
    @GetMapping(value = "/{id}" )
    public AjaxResult getInfo(@PathVariable("id" ) Long id) {
//        TxCurrency currency = iTxCurrencyService.getById(id);
        return AjaxResult.success(iTxCurrencyService.getById(id));
    }

    /**
     * 新增货币代码
     */
    @PreAuthorize("@ss.hasPermi('tx:currency:add')" )
    @PostMapping
    public AjaxResult add(@RequestBody TxCurrency txCurrency) {

        return toAjax(iTxCurrencyService.insertCurrency(txCurrency));
    }

    /**
     * 修改货币代码信息
     */
    @PreAuthorize("@ss.hasPermi('tx:currency:edit')" )
    @PutMapping
    public AjaxResult edit(@RequestBody TxCurrency txCurrency) {
        return toAjax(iTxCurrencyService.updateCurrencyById(txCurrency));
    }

    /**
     * 状态修改
     */
    @PreAuthorize("@ss.hasPermi('tx:currency:edit')")
    @PutMapping("/changeStatus")
    public AjaxResult changeStatus(@RequestBody TxCurrency txCurrency)
    {
        return toAjax(iTxCurrencyService.updateCurrencyById(txCurrency));
    }

    /**
     * 刪除货币代码
     */
    @PreAuthorize("@ss.hasPermi('tx:currency:remove')" )
    @DeleteMapping("/{ids}" )
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iTxCurrencyService.deleteByIds(ids));
    }

    @RequestMapping(value = "/getCurrencies",method = RequestMethod.GET)
    public AjaxResult getCurrencies(){
        return AjaxResult.success(iTxCurrencyService.list());
    }
}
