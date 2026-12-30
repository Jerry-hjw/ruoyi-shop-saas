package com.ruoyi.erp.controller;

import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.model.domain.ErpPurchasePaymentPlan;
import com.ruoyi.model.ErpPurchasePaymentPlanModel;
import com.ruoyi.model.PurchasePaymentDetailsModel;
import com.ruoyi.erp.service.IErpPurchasePaymentPlanService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 采购支付计划Controller
 *
 * @author ruoyi
 * @date 2023-02-15
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/erp/purchasePaymentPlan")
public class ErpPurchasePaymentPlanController extends BaseController {

    private final IErpPurchasePaymentPlanService iErpPurchasePaymentPlanService;

    /**
     * 查询采购支付计划列表
     */
    //@PreAuthorize("@ss.hasPermi('erp:purchasePaymentApply:list')")
    @GetMapping("/list")
    public TableDataInfo list(ErpPurchasePaymentPlanModel queryForm) {
        startPage();
        List<ErpPurchasePaymentPlanModel> list = iErpPurchasePaymentPlanService.getPurchasePlanList(queryForm);
        return getDataTable(list);
    }


    /**
     * 通过采购单Id获取预计采购计划List
     * type:0->普通采购单  1->内部采购单
     */
    @GetMapping(value = "/details/{id}/{type}")
    public AjaxResult purchasePaymentDetails(@PathVariable("id") Long id, @PathVariable("type") Integer type) {
        return AjaxResult.success(iErpPurchasePaymentPlanService.getPurchasePaymentDetailsById(id, type));
    }
    /**
     * 导出采购支付计划列表
     */
    @Log(title = "采购支付计划", businessType = BusinessType.EXPORT)
    @GetMapping("/export")
    public AjaxResult export(ErpPurchasePaymentPlanModel queryForm) {
        List<ErpPurchasePaymentPlanModel> list = iErpPurchasePaymentPlanService.getPurchasePlanList(queryForm);
        List<String> currencyList = list.stream().map(i -> i.getCurrency()).distinct().collect(Collectors.toList());
        for (String currency : currencyList) {
            List<ErpPurchasePaymentPlanModel> collect = list.stream().filter(i -> i.getCurrency().equals(currency)).collect(Collectors.toList());
            ErpPurchasePaymentPlanModel model = calAmount(currency, collect);
            list.add(model);
        }
        ExcelUtil<ErpPurchasePaymentPlanModel> util = new ExcelUtil<>(ErpPurchasePaymentPlanModel.class);
        return util.exportExcel(list, "purchasePaymentPlan");
    }

    private ErpPurchasePaymentPlanModel calAmount(String currency, List<ErpPurchasePaymentPlanModel> collect) {
        ErpPurchasePaymentPlanModel model = new ErpPurchasePaymentPlanModel();
        model.setCurrency(currency+"合计：");
        BigDecimal unPayAmount = BigDecimal.ZERO; // = collect.stream().map(item -> item.getUnPayAmount()).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal payAmount = BigDecimal.ZERO;
        BigDecimal applyAmount = BigDecimal.ZERO;
        BigDecimal payedAmount = BigDecimal.ZERO;

        for (ErpPurchasePaymentPlanModel item : collect) {
            unPayAmount = unPayAmount.add(item.getUnPayAmount());
            payAmount = payAmount.add(item.getPayAmount());
            applyAmount = applyAmount.add(item.getApplyAmount());
            payedAmount = payedAmount.add(item.getPayedAmount());
        }

        model.setUnPayAmount(unPayAmount);
        model.setPayAmount(payAmount);
        model.setApplyAmount(applyAmount);
        model.setPayedAmount(payedAmount);
        return model;
    }
    /**
     * 获取采购支付计划详细信息
     */
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id) {
        return AjaxResult.success(iErpPurchasePaymentPlanService.getById(id));
    }

    /**
     * 新增采购支付计划
     */
    @Log(title = "采购支付计划", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ErpPurchasePaymentPlan erpPurchasePaymentPlan) {
        return toAjax(iErpPurchasePaymentPlanService.save(erpPurchasePaymentPlan) ? 1 : 0);
    }
    /**
     * 新增或修改采购支付计划
     */
    @Log(title = "采购支付计划", businessType = BusinessType.INSERT)
    @PostMapping("/save")
    public AjaxResult savePurchasePlan( PurchasePaymentDetailsModel model) {
        return toAjax(iErpPurchasePaymentPlanService.saveOrUpdatePlan(model) ? 1 : 0);
    }

    /**
     * 修改采购支付计划
     */
    @Log(title = "采购支付计划", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ErpPurchasePaymentPlan erpPurchasePaymentPlan) {
        return toAjax(iErpPurchasePaymentPlanService.updateById(erpPurchasePaymentPlan) ? 1 : 0);
    }

    /**
     * 删除采购支付计划
     */
    @Log(title = "采购支付计划", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iErpPurchasePaymentPlanService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

}
