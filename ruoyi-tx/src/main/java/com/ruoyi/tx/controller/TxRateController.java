package com.ruoyi.tx.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

import java.util.List;
import java.util.Arrays;

import com.ruoyi.common.utils.StringUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.tx.domain.TxRate;
import com.ruoyi.tx.service.ITxRateService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 货币汇率Controller
 *
 * @author ruoyi
 * @date 2021-07-26
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/tx/rate" )
public class TxRateController extends BaseController {

    private final ITxRateService iTxRateService;

    /**
     * 查询货币汇率列表
     */
    @PreAuthorize("@ss.hasPermi('tx:rate:list')")
    @GetMapping("/list")
    public TableDataInfo list(TxRate txRate)
    {
        startPage();
        LambdaQueryWrapper<TxRate> lqw = new LambdaQueryWrapper<TxRate>();
        List<TxRate> list = iTxRateService.list(lqw);
        return getDataTable(list);
    }

    /**
     * 导出货币汇率列表
     */
    @PreAuthorize("@ss.hasPermi('tx:rate:export')" )
    @GetMapping("/export" )
    public AjaxResult export(TxRate txRate) {
        LambdaQueryWrapper<TxRate> lqw = new LambdaQueryWrapper<TxRate>(txRate);
        List<TxRate> list = iTxRateService.list(lqw);
        ExcelUtil<TxRate> util = new ExcelUtil<TxRate>(TxRate. class);
        return util.exportExcel(list, "rate" );
    }

    /**
     * 获取货币汇率详细信息
     */
    @PreAuthorize("@ss.hasPermi('tx:rate:query')" )
    @GetMapping(value = "/{id}" )
    public AjaxResult getInfo(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iTxRateService.getById(id));
    }

    /**
     * 新增货币汇率
     */
    @PreAuthorize("@ss.hasPermi('tx:rate:add')" )
    @PostMapping
    public AjaxResult add(@RequestBody TxRate txRate) {
        return toAjax(iTxRateService.save(txRate) ? 1 : 0);
    }

    /**
     * 修改货币汇率
     */
    @PreAuthorize("@ss.hasPermi('tx:rate:edit')" )
    @PutMapping
    public AjaxResult edit(@RequestBody TxRate txRate) {
        return toAjax(iTxRateService.updateById(txRate) ? 1 : 0);
    }

    /**
     * 删除货币汇率
     */
    @PreAuthorize("@ss.hasPermi('tx:rate:remove')" )
    @DeleteMapping("/{ids}" )
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iTxRateService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 货币汇率详细
     */
    @PreAuthorize("@ss.hasPermi('tx:rate:list')" )
    @GetMapping(value = "/details/{id}" )
    public AjaxResult details(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iTxRateService.getById(id));
    }
}
