package com.ruoyi.shop.controller;

import cn.afterturn.easypoi.excel.entity.TemplateExportParams;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.excel.ExportExcelForTemplateUtils;
import com.ruoyi.shop.common.enums.OrderStatusEnum;
import com.ruoyi.shop.common.enums.PayTypeEnum;
import com.ruoyi.shop.common.enums.SourceTypeEnum;
import com.ruoyi.shop.domain.ShopMonthlySettle;
import com.ruoyi.shop.domain.ShopMonthlySettleDetail;
import com.ruoyi.shop.form.ShopMonthlySettleDetailForm;
import com.ruoyi.shop.form.ShopMonthlySettleForm;
import com.ruoyi.shop.service.IShopMonthlySettleDetailService;
import com.ruoyi.shop.service.IShopMonthlySettleService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * 商城日结详情Controller
 *
 * @author haojun.wu
 * @date 2022-01-26
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/monthlySettleDetail")
public class ShopMonthlySettleDetailController extends BaseController {

    private final IShopMonthlySettleDetailService monthlySettleDetailService;
    private final IShopMonthlySettleService shopMonthlySettleService;

    /**
     * 查询商城日结详情列表
     */
    @PreAuthorize("@ss.hasPermi('shop:monthlySettleDetail:list')")
    @GetMapping("/list")
    public TableDataInfo list(ShopMonthlySettleDetailForm queryForm) {
        startPage();
        List<ShopMonthlySettleDetail> list = this.monthlySettleDetailService.getModelListByForm(queryForm);
        return getDataTable(list);
    }

    /**
     * 导出商城日结详情列表
     */
    @Log(title = "商城月结详情", businessType = BusinessType.EXPORT)
    @GetMapping("/export")
    public AjaxResult export(ShopMonthlySettleDetailForm queryForm) {
        Map<String, Object> map = new HashMap<>(20);
        ShopMonthlySettleForm settleForm = new ShopMonthlySettleForm();
        settleForm.setId(queryForm.getMonthlySettleId());
        List<ShopMonthlySettle> monthlySettleList = this.shopMonthlySettleService.getModelListByForm(settleForm);
        if (monthlySettleList == null || monthlySettleList.size() == 0) {
            return AjaxResult.error("找不到月结单");
        }
        ShopMonthlySettle monthlySettle = monthlySettleList.get(0);
        monthlySettle.getMonthlySettlePayTypeModelList().forEach(payTypeModel -> {
            if (payTypeModel.getType().toUpperCase(Locale.US).equals("TRADE")) {
                map.put("payTypeTrade", payTypeModel);
            } else if (payTypeModel.getType().toUpperCase(Locale.US).equals("REFUND")) {
                map.put("payTypeRefund", payTypeModel);
            }
        });

        map.put("settleSn", monthlySettle.getSettleSn());
        map.put("onlineTradeAmountTotal", monthlySettle.getOnlineTradeAmountTotal());
        map.put("onlineRefundAmountTotal", monthlySettle.getOnlineRefundAmountTotal());
        map.put("offlineTradeAmountTotal", monthlySettle.getOfflineTradeAmountTotal());
        map.put("offlineMonthlyActualAmount", monthlySettle.getOfflineMonthlyActualAmount());
        map.put("offlineMonthlyReceiveAmount", monthlySettle.getOfflineMonthlyReceiveAmount());

        if (monthlySettle.getSettleBeginTime() != null && monthlySettle.getSettleEndTime() != null) {
            String beginTime = DateFormatUtils.format(monthlySettle.getSettleBeginTime(), "yyyy-MM-dd");
            String endTime = DateFormatUtils.format(monthlySettle.getSettleEndTime().getTime() - 1, "yyyy-MM-dd");
            map.put("settleTime", beginTime + " ~ " + endTime);
        }

        map.put("currency", "（"+super.platformCurrency+"）");

        List<ShopMonthlySettleDetail> detailFirstLine = new ArrayList<>();
        List<ShopMonthlySettleDetail> anotherDetailList = new ArrayList<>();
        List<ShopMonthlySettleDetail> monthlySettleDetails = this.monthlySettleDetailService.getModelListByForm(queryForm);
        monthlySettleDetails.forEach(monthlySettleDetail -> {
            monthlySettleDetail.setOrderCreateTimeStr(DateFormatUtils.format(monthlySettleDetail.getOrderCreateTime(), "yyyy-MM-dd HH:mm:ss"));
            monthlySettleDetail.setPayTypeStr(PayTypeEnum.convert(monthlySettleDetail.getPayType()).getName());
            monthlySettleDetail.setSourceTypeStr(SourceTypeEnum.convert(monthlySettleDetail.getSourceType()).getName());
            monthlySettleDetail.setOrderStatusStr(OrderStatusEnum.convert(monthlySettleDetail.getOrderStatus()).getName());
            monthlySettleDetail.setMemberUsername(monthlySettleDetail.getMemberUsername() == null ? "非会员" : monthlySettleDetail.getMemberUsername());
            if (monthlySettleDetail.getPayType().equals(PayTypeEnum.MONTHLY.getCode())) {
                detailFirstLine.add(monthlySettleDetail);
            } else {
                anotherDetailList.add(monthlySettleDetail);
            }
        });

        map.put("detailFirstLine", detailFirstLine);
        map.put("anotherDetailList", anotherDetailList);

        String filePath = Objects.requireNonNull(getClass().getResource("/")).getPath() + "templates/mall_monthly&allType_settle.xlsx";
        if(Objects.equals(this.platformType, "SG")){
            filePath = Objects.requireNonNull(getClass().getResource("/")).getPath() + "templates/mall_monthly_settle_sg.xlsx";
        } else if(Objects.equals(this.platformType, "PNH")){
            filePath = Objects.requireNonNull(getClass().getResource("/")).getPath() + "templates/mall_monthly_settle_pnh.xlsx";
        } else {
            if (detailFirstLine.size() == 0) {
                filePath = Objects.requireNonNull(getClass().getResource("/")).getPath() + "templates/mall_monthly_settle.xlsx";
            }
        }
        TemplateExportParams templateExportParams = new TemplateExportParams(filePath);
        String settleTimeString = DateFormatUtils.format(monthlySettle.getSettleTime(), "yyyy-MM-dd");
        String sheetName = "商城月结" + settleTimeString + ".xlsx";
        ExportExcelForTemplateUtils.exportExcel(templateExportParams, map, sheetName);
        return AjaxResult.success(sheetName);
    }

    /**
     * 获取商城日结详情详细信息
     */
    @PreAuthorize("@ss.hasPermi('shop:monthlySettleDetail:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id) {
        return AjaxResult.success(this.monthlySettleDetailService.getById(id));
    }

    /**
     * 新增商城日结详情
     */
    @PreAuthorize("@ss.hasPermi('shop:monthlySettleDetail:add')")
    @Log(title = "商城日结详情", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ShopMonthlySettleDetail shopMonthlySettleDetail) {
        return toAjax(this.monthlySettleDetailService.save(shopMonthlySettleDetail) ? 1 : 0);
    }

    /**
     * 修改商城日结详情
     */
    @PreAuthorize("@ss.hasPermi('shop:monthlySettleDetail:edit')")
    @Log(title = "商城日结详情", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ShopMonthlySettleDetail shopMonthlySettleDetail) {
        return toAjax(this.monthlySettleDetailService.updateById(shopMonthlySettleDetail) ? 1 : 0);
    }

    /**
     * 删除商城日结详情
     */
    @PreAuthorize("@ss.hasPermi('shop:monthlySettleDetail:remove')")
    @Log(title = "商城日结详情", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(this.monthlySettleDetailService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 商城日结详情详细
     */
    @PreAuthorize("@ss.hasPermi('shop:monthlySettleDetail:list')")
    @GetMapping(value = "/details/{id}")
    public AjaxResult details(@PathVariable("id") Long id) {
        return AjaxResult.success(this.monthlySettleDetailService.getById(id));
    }

}
