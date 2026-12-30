package com.ruoyi.shop.controller;

import cn.afterturn.easypoi.excel.entity.TemplateExportParams;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.excel.ExportExcelForTemplateUtils;
import com.ruoyi.shop.common.enums.FranchiseeTypeEnum;
import com.ruoyi.shop.common.enums.OrderStatusEnum;
import com.ruoyi.shop.common.enums.PayTypeEnum;
import com.ruoyi.shop.common.enums.SourceTypeEnum;
import com.ruoyi.shop.domain.ShopAllianceRebateMonthlySettleDetail;
import com.ruoyi.shop.form.ShopAllianceRebateMonthlySettleForm;
import com.ruoyi.shop.model.ShopAllianceRebateMonthlySettleDetailModel;
import com.ruoyi.shop.model.ShopAllianceRebateMonthlySettleShowModel;
import com.ruoyi.shop.service.IShopAllianceRebateMonthlySettleDetailService;
import com.ruoyi.shop.service.IShopAllianceRebateMonthlySettleService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.*;

/**
 * 加盟商月结清算详情Controller
 *
 * @author ruoyi
 * @date 2022-01-04
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/rebateMonthlySettle/detail")
public class ShopAllianceRebateMonthlySettleDetailController extends BaseController {

    private final IShopAllianceRebateMonthlySettleDetailService allianceRebateMonthlySettleDetailService;
    private final IShopAllianceRebateMonthlySettleService allianceRebateMonthlySettleService;

    /**
     * 查询加盟商月结清算详情列表
     */
    @PreAuthorize("@ss.hasPermi('shop:allianceRebate:list')")
    @GetMapping(value = "/list")
    public TableDataInfo list(ShopAllianceRebateMonthlySettleDetailModel queryForm) {
        startPage();
        List<ShopAllianceRebateMonthlySettleDetailModel> list = this.allianceRebateMonthlySettleDetailService.getModelListByForm(queryForm);
        return getDataTable(list);
    }

    /**
     * 导出加盟商月结清算详情列表
     */
    @PreAuthorize("@ss.hasPermi('shop:allianceRebate:export')")
    @Log(title = "加盟商月结清算详情", businessType = BusinessType.EXPORT)
    @GetMapping("/export")
    public AjaxResult export(ShopAllianceRebateMonthlySettleDetailModel queryForm) {
        ShopAllianceRebateMonthlySettleForm settleForm = new ShopAllianceRebateMonthlySettleForm();
        settleForm.setId(queryForm.getSettleId());
        List<ShopAllianceRebateMonthlySettleShowModel> settleList = this.allianceRebateMonthlySettleService.getModelListByQueryForm(settleForm);
        if (settleList == null || settleList.size() == 0) {
            throw new RuntimeException("找不到加盟商月结单");
        }
        ShopAllianceRebateMonthlySettleShowModel settle = settleList.get(0);

        Map<String, Object> map = new HashMap<>(10);
        map.put("settleSn", settle.getSettleSn());
        map.put("allianceName", settle.getFranchiseeName());
        map.put("allianceTypeString", FranchiseeTypeEnum.convert(settle.getFranchiseeType()).getName());
        map.put("location", settle.getLocation());
        map.put("baseProfitPercentString", settle.getBaseProfitPercent().stripTrailingZeros().toPlainString() + "%");
        map.put("superProfitPercentString", settle.getSuperProfitPercent().stripTrailingZeros().toPlainString() + "%");
        map.put("amountTotal", settle.getAmountTotal());
        map.put("settleAmountTotal", settle.getSettleAmountTotal());

        String beginTime = DateFormatUtils.format(settle.getSettleTimeBegin(), "yyyy-MM-dd");
        String endTime = DateFormatUtils.format(settle.getSettleTimeEnd().getTime() - 1, "yyyy-MM-dd");
        map.put("settleMonth", beginTime + " ~ " + endTime);

        List<ShopAllianceRebateMonthlySettleDetailModel> modelList = this.allianceRebateMonthlySettleDetailService.getModelListByForm(queryForm);
        if (modelList != null && modelList.size() > 0) {
            for (ShopAllianceRebateMonthlySettleDetailModel model : modelList) {
                model.setPayTypeString(PayTypeEnum.convert(model.getPayType()).getName());
                model.setStatusString(OrderStatusEnum.convert(model.getStatus()).getName());
                model.setSourceTypeString(SourceTypeEnum.convert(model.getSourceType()).getName());
                model.setRefundTypeString(model.getRefundType() == null ? "否" : "是");
                model.setCompleteTimeString(DateFormatUtils.format(model.getCompleteTime(), "yyyy-MM-dd HH:mm:ss"));
                model.setCreateTimeString(DateFormatUtils.format(model.getCreateTime(), "yyyy-MM-dd HH:mm:ss"));
                if (model.getDiscountRate().compareTo(BigDecimal.ZERO) == 0) {
                    model.setDiscountRateString("");
                } else {
                    model.setDiscountRateString(BigDecimal.ONE.subtract(model.getDiscountRate().divide(new BigDecimal(100))).multiply(BigDecimal.TEN).stripTrailingZeros().toPlainString() + "折");
                }
            }
        } else {
            modelList = new ArrayList<>();
        }
        map.put("modelList", modelList);

        String filePath = Objects.requireNonNull(getClass().getResource("/")).getPath() + "templates/alliance_total_settle_three.xlsx";
        TemplateExportParams templateExportParams = new TemplateExportParams(filePath);
        String sheetName = "加盟商月结报表详情" + settle.getSettleMonth() + ".xlsx";
        ExportExcelForTemplateUtils.exportExcel(templateExportParams, map, sheetName);
        return AjaxResult.success(sheetName);
    }

    /**
     * 获取加盟商月结清算详情详细信息
     */
    @PreAuthorize("@ss.hasPermi('shop:allianceRebate:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id) {
        return AjaxResult.success(this.allianceRebateMonthlySettleDetailService.getById(id));
    }

    /**
     * 新增加盟商月结清算详情
     */
    @PreAuthorize("@ss.hasPermi('shop:allianceRebate:add')")
    @Log(title = "加盟商月结清算详情", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ShopAllianceRebateMonthlySettleDetail shopAllianceRebateMonthlySettleDetail) {
        return toAjax(this.allianceRebateMonthlySettleDetailService.save(shopAllianceRebateMonthlySettleDetail) ? 1 : 0);
    }

    /**
     * 修改加盟商月结清算详情
     */
    @PreAuthorize("@ss.hasPermi('shop:allianceRebate:edit')")
    @Log(title = "加盟商月结清算详情", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ShopAllianceRebateMonthlySettleDetail shopAllianceRebateMonthlySettleDetail) {
        return toAjax(this.allianceRebateMonthlySettleDetailService.updateById(shopAllianceRebateMonthlySettleDetail) ? 1 : 0);
    }

    /**
     * 删除加盟商月结清算详情
     */
    @PreAuthorize("@ss.hasPermi('shop:allianceRebate:remove')")
    @Log(title = "加盟商月结清算详情", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(this.allianceRebateMonthlySettleDetailService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 加盟商月结清算详情详细
     */
    @PreAuthorize("@ss.hasPermi('shop:allianceRebate:list')")
    @GetMapping(value = "/details/{id}")
    public AjaxResult details(@PathVariable("id") Long id) {
        return AjaxResult.success(this.allianceRebateMonthlySettleDetailService.getById(id));
    }
}
