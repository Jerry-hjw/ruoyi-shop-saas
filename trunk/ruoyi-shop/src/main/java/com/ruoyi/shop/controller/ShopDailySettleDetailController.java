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
import com.ruoyi.shop.domain.ShopDailySettle;
import com.ruoyi.shop.domain.ShopDailySettleDetail;
import com.ruoyi.shop.form.ShopDailySettleDetailForm;
import com.ruoyi.shop.form.ShopDailySettleForm;
import com.ruoyi.shop.service.IShopDailySettleDetailService;
import com.ruoyi.shop.service.IShopDailySettleService;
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
 * @date 2022-01-25
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/dailySettleDetail")
public class ShopDailySettleDetailController extends BaseController {

    private final IShopDailySettleDetailService dailySettleDetailService;
    private final IShopDailySettleService shopDailySettleService;

    /**
     * 查询商城日结详情列表
     */
    @PreAuthorize("@ss.hasPermi('shop:dailySettleDetail:list')")
    @GetMapping("/list")
    public TableDataInfo list(ShopDailySettleDetailForm queryForm) {
        startPage();
        List<ShopDailySettleDetail> list = this.dailySettleDetailService.getModelListByForm(queryForm);
        return getDataTable(list);
    }

    /**
     * 导出商城日结详情列表
     */
    @Log(title = "商城日结详情", businessType = BusinessType.EXPORT)
    @GetMapping("/export")
    public AjaxResult export(ShopDailySettleDetailForm queryForm) {
        Map<String, Object> map = new HashMap<>(20);
        ShopDailySettleForm settleForm = new ShopDailySettleForm();
        settleForm.setId(queryForm.getDailySettleId());
        List<ShopDailySettle> dailySettleList = this.shopDailySettleService.getListByForm(settleForm);
        if (dailySettleList == null || dailySettleList.size() == 0) {
            return AjaxResult.error("找不到日结单");
        }

        ShopDailySettle dailySettle = dailySettleList.get(0);
        dailySettle.getDailySettlePayTypeModelList().forEach(payTypeModel -> {
            if (payTypeModel.getType().toUpperCase(Locale.US).equals("TRADE")) {
                map.put("payTypeTrade", payTypeModel);
            } else if (payTypeModel.getType().toUpperCase(Locale.US).equals("REFUND")) {
                map.put("payTypeRefund", payTypeModel);
            }
        });

        String settleTimeString = DateFormatUtils.format(dailySettle.getSettleTime(), "yyyy-MM-dd");
        map.put("settleSn", dailySettle.getSettleSn());
        map.put("settleTime", settleTimeString);
        map.put("onlineTradeAmountTotal", dailySettle.getOnlineTradeAmountTotal());
        map.put("onlineRefundAmountTotal", dailySettle.getOnlineRefundAmountTotal());
        map.put("offlineTradeAmountTotal", dailySettle.getOfflineTradeAmountTotal());
        map.put("offlineDailyActualAmount", dailySettle.getOfflineDailyActualAmount());
        map.put("offlineMonthlyReceiveAmount", dailySettle.getOfflineMonthlyReceiveAmount());

        List<ShopDailySettleDetail> detailFirstLine = new ArrayList<>();
        List<ShopDailySettleDetail> anotherDetailList = new ArrayList<>();
        List<ShopDailySettleDetail> dailySettleDetails = this.dailySettleDetailService.getModelListByForm(queryForm);
        dailySettleDetails.forEach(shopDailySettleDetail -> {
            shopDailySettleDetail.setOrderCreateTimeStr(DateFormatUtils.format(shopDailySettleDetail.getOrderCreateTime(), "yyyy-MM-dd HH:mm:ss"));
            shopDailySettleDetail.setPayTypeStr(Objects.requireNonNull(PayTypeEnum.convert(shopDailySettleDetail.getPayType())).getName());
            shopDailySettleDetail.setSourceTypeStr(Objects.requireNonNull(SourceTypeEnum.convert(shopDailySettleDetail.getSourceType())).getName());
            shopDailySettleDetail.setOrderStatusStr(OrderStatusEnum.convert(shopDailySettleDetail.getOrderStatus()).getName());
            shopDailySettleDetail.setMemberUsername(shopDailySettleDetail.getMemberPhone() == null ? "非会员" : shopDailySettleDetail.getMemberPhone());
            if (shopDailySettleDetail.getPayType().equals(PayTypeEnum.MONTHLY.getCode())) {
                detailFirstLine.add(shopDailySettleDetail);
            } else {
                anotherDetailList.add(shopDailySettleDetail);
            }
        });
        map.put("detailFirstLine", detailFirstLine);
        map.put("anotherDetailList", anotherDetailList);

        map.put("currency", "（"+super.platformCurrency+"）");

        String filePath = Objects.requireNonNull(getClass().getResource("/")).getPath() + "templates/mall_daily&monthly_settle.xlsx";
        if(Objects.equals(this.platformType, "SG")){
            filePath = Objects.requireNonNull(getClass().getResource("/")).getPath() + "templates/mall_daily_settle_sg.xlsx";
        } else if(Objects.equals(this.platformType, "PNH")){
            filePath = Objects.requireNonNull(getClass().getResource("/")).getPath() + "templates/mall_daily_settle_pnh.xlsx";
        } else {
            if (detailFirstLine.size() == 0) {
                filePath = Objects.requireNonNull(getClass().getResource("/")).getPath() + "templates/mall_daily_settle.xlsx";
            }
        }
        TemplateExportParams templateExportParams = new TemplateExportParams(filePath);
        String sheetName = "商城日结" + settleTimeString + ".xlsx";
        ExportExcelForTemplateUtils.exportExcel(templateExportParams, map, sheetName);
        return AjaxResult.success(sheetName);
    }

    /**
     * 获取商城日结详情详细信息
     */
    @PreAuthorize("@ss.hasPermi('shop:dailySettleDetail:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id) {
        return AjaxResult.success(this.dailySettleDetailService.getById(id));
    }

    /**
     * 新增商城日结详情
     */
    @PreAuthorize("@ss.hasPermi('shop:dailySettleDetail:add')")
    @Log(title = "商城日结详情", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ShopDailySettleDetail shopDailySettleDetail) {
        return toAjax(this.dailySettleDetailService.save(shopDailySettleDetail) ? 1 : 0);
    }

    /**
     * 修改商城日结详情
     */
    @PreAuthorize("@ss.hasPermi('shop:dailySettleDetail:edit')")
    @Log(title = "商城日结详情", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ShopDailySettleDetail shopDailySettleDetail) {
        return toAjax(this.dailySettleDetailService.updateById(shopDailySettleDetail) ? 1 : 0);
    }

    /**
     * 删除商城日结详情
     */
    @PreAuthorize("@ss.hasPermi('shop:dailySettleDetail:remove')")
    @Log(title = "商城日结详情", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(this.dailySettleDetailService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 商城日结详情详细
     */
    @PreAuthorize("@ss.hasPermi('shop:dailySettleDetail:list')")
    @GetMapping(value = "/details/{id}")
    public AjaxResult details(@PathVariable("id") Long id) {
        return AjaxResult.success(this.dailySettleDetailService.getById(id));
    }

}
