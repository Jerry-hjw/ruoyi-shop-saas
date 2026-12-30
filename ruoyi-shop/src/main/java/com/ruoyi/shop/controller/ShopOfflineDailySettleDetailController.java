package com.ruoyi.shop.controller;

import cn.afterturn.easypoi.excel.entity.TemplateExportParams;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.config.RuoYiConfig;
import com.ruoyi.common.constant.Constants;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.excel.ExportExcelForTemplateUtils;
import com.ruoyi.common.utils.file.FileUploadUtils;
import com.ruoyi.erp.util.ErpCommonUtil;
import com.ruoyi.shop.common.enums.OfflineDailySettleStatusEnum;
import com.ruoyi.shop.common.enums.PayTypeEnum;
import com.ruoyi.shop.common.enums.SourceTypeEnum;
import com.ruoyi.shop.domain.ShopOfflineDailySettle;
import com.ruoyi.shop.domain.ShopOfflineDailySettleDetail;
import com.ruoyi.shop.form.ShopOfflineDailySettleDetailForm;
import com.ruoyi.shop.form.ShopOfflineDailySettleForm;
import com.ruoyi.shop.model.ShopOfflineDailySettleDetailModel;
import com.ruoyi.shop.model.ShopOfflineDailySettleModel;
import com.ruoyi.shop.model.ShopPayTypeModel;
import com.ruoyi.shop.service.IShopOfflineDailySettleDetailService;
import com.ruoyi.shop.service.IShopOfflineDailySettleService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.*;

/**
 * 线下销售及到店付款日结详情Controller
 *
 * @author haojun.wu
 * @date 2022-01-20
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/offlineDailySettleDetail")
public class ShopOfflineDailySettleDetailController extends BaseController {

    private final IShopOfflineDailySettleService offlineDailySettleService;
    private final IShopOfflineDailySettleDetailService offlineDailySettleDetailService;

    /**
     * 查询线下销售及到店付款日结详情列表
     */
    @GetMapping("/list")
    public TableDataInfo list(ShopOfflineDailySettleDetailForm queryForm) {
        startPage();
        List<ShopOfflineDailySettleDetailModel> list = this.offlineDailySettleDetailService.getModelListByForm(queryForm);
        return getDataTable(list);
    }

    /**
     * 导出线下销售及到店付款日结详情列表
     */
    // TODO: 2022/3/31  导出报表
    @Log(title = "线下销售及到店付款日结详情", businessType = BusinessType.EXPORT)
    @GetMapping("/export")
    public AjaxResult export(ShopOfflineDailySettleDetailForm queryForm) {
        Map<String, Object> map = new HashMap<>(20);

        ShopOfflineDailySettleForm settleForm = new ShopOfflineDailySettleForm();
        settleForm.setId(queryForm.getOfflineDailySettleId());
        List<ShopOfflineDailySettleModel> settleModelList = this.offlineDailySettleService.getModelListByForm(settleForm);
        if (settleModelList == null || settleModelList.size() == 0) {
            throw new RuntimeException("找不到日结单");
        }
        ShopOfflineDailySettleModel settleModel = settleModelList.get(0);
        for (ShopPayTypeModel payTypeModel : settleModel.getPayTypeModelList()) {
            if(payTypeModel.getCurrency() != null){
                if (payTypeModel.getCurrency().toUpperCase(Locale.US).equals(ErpCommonUtil.HKD)) {
                    map.put("payTypeHkd", payTypeModel);
                } else if (payTypeModel.getCurrency().toUpperCase(Locale.US).equals(ErpCommonUtil.MOP)) {
                    map.put("payTypeMop", payTypeModel);
                }
            }
        }

        String settleTimeString = DateFormatUtils.format(settleModel.getSettleTime(), "yyyy-MM-dd");
        map.put("settleTime", settleTimeString);
        map.put("settleSn", settleModel.getSettleSn());
        map.put("saleLocation", settleModel.getSaleLocation());
        map.put("tradeAmountTotalHkd", settleModel.getTradeAmountTotalHkd());
//        map.put("dailyActualSettleAmountHkd", settleModel.getDailyActualSettleAmountHkd());
        map.put("dailyActualSettleAmountMop", settleModel.getDailyActualSettleAmountMop());
//        map.put("monthlyActualSettleAmountHkd", settleModel.getMonthlyActualSettleAmountHkd());

        List<ShopOfflineDailySettleDetailModel> detailFirstLine = new ArrayList<>();
        List<ShopOfflineDailySettleDetailModel> anotherDetailList = new ArrayList<>();
        List<ShopOfflineDailySettleDetailModel> detailModelList = this.offlineDailySettleDetailService.getModelListByForm(queryForm);
        for (ShopOfflineDailySettleDetailModel shopOfflineDailySettleDetailModel : detailModelList) {
            shopOfflineDailySettleDetailModel.setOrderCreateTimeString(DateFormatUtils.format(shopOfflineDailySettleDetailModel.getOrderCreateTime(), "yyyy-MM-dd HH:mm:ss"));
            shopOfflineDailySettleDetailModel.setPayTypeString(PayTypeEnum.convert(shopOfflineDailySettleDetailModel.getPayType()).getName());
            shopOfflineDailySettleDetailModel.setSourceTypeString(SourceTypeEnum.convert(shopOfflineDailySettleDetailModel.getSourceType()).getName());
            shopOfflineDailySettleDetailModel.setMemberUsername(shopOfflineDailySettleDetailModel.getMemberUsername() == null ? "非会员" : shopOfflineDailySettleDetailModel.getMemberUsername());
            if (shopOfflineDailySettleDetailModel.getPayType().equals(PayTypeEnum.MONTHLY.getCode())) {
                detailFirstLine.add(shopOfflineDailySettleDetailModel);
            } else {
                anotherDetailList.add(shopOfflineDailySettleDetailModel);
            }
        }
        map.put("detailFirstLine", detailFirstLine);
        map.put("anotherDetailList", anotherDetailList);

        String type = this.platformType.toLowerCase();
        String offlineDailyAndMonthlySettleFile = "templates/offline_daily&monthly_settle_"+type+".xlsx";
        String offlineDailySettleFile = "templates/offline_daily_settle_"+type+".xlsx";
        String filePath = Objects.requireNonNull(getClass().getResource("/")).getPath() +offlineDailyAndMonthlySettleFile;
        if (detailFirstLine.size() == 0) {
            filePath = Objects.requireNonNull(getClass().getResource("/")).getPath() + offlineDailySettleFile;
        }
        TemplateExportParams templateExportParams = new TemplateExportParams(filePath);
        String sheetName = "线下销售及到店付款日结" + settleTimeString + ".xlsx";
        ExportExcelForTemplateUtils.exportExcel(templateExportParams, map, sheetName);
        return AjaxResult.success(sheetName);
    }

    /**
     * 获取线下销售及到店付款日结详情详细信息
     */
    @PreAuthorize("@ss.hasPermi('shop:offlineDailySettleDetail:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id) {
        return AjaxResult.success(this.offlineDailySettleDetailService.getById(id));
    }

    /**
     * 新增线下销售及到店付款日结详情
     */
    @PreAuthorize("@ss.hasPermi('shop:offlineDailySettleDetail:add')")
    @Log(title = "线下销售及到店付款日结详情", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ShopOfflineDailySettleDetail shopOfflineDailySettleDetail) {
        return toAjax(this.offlineDailySettleDetailService.save(shopOfflineDailySettleDetail) ? 1 : 0);
    }

    /**
     * 修改线下销售及到店付款日结详情
     */
    @PreAuthorize("@ss.hasPermi('shop:offlineDailySettleDetail:edit')")
    @Log(title = "线下销售及到店付款日结详情", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ShopOfflineDailySettleDetail shopOfflineDailySettleDetail) {
        return toAjax(this.offlineDailySettleDetailService.updateById(shopOfflineDailySettleDetail) ? 1 : 0);
    }

    /**
     * 删除线下销售及到店付款日结详情
     */
    @PreAuthorize("@ss.hasPermi('shop:offlineDailySettleDetail:remove')")
    @Log(title = "线下销售及到店付款日结详情", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(this.offlineDailySettleDetailService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 线下销售及到店付款日结详情详细
     */
    @PreAuthorize("@ss.hasPermi('shop:offlineDailySettleDetail:list')")
    @GetMapping(value = "/details/{id}")
    public AjaxResult details(@PathVariable("id") Long id) {
        return AjaxResult.success(this.offlineDailySettleDetailService.getById(id));
    }

    /**
     * 线下销售及到店付款日结【审批】
     */
    @GetMapping("/check")
    public AjaxResult check(ShopOfflineDailySettle shopOfflineDailySettle) {
        ShopOfflineDailySettle offlineDailySettle = this.offlineDailySettleService.getById(shopOfflineDailySettle.getId());
        //交易总金额为0的日结单审批通过直接设置为已完成
        if (offlineDailySettle.getTradeAmountTotalHkd().compareTo(BigDecimal.ZERO) == 0) {
            shopOfflineDailySettle.setStatus(OfflineDailySettleStatusEnum.SUCCESS.getCode());
        }
        return toAjax(this.offlineDailySettleService.updateById(shopOfflineDailySettle) ? 1 : 0);
    }

    /**
     * 线下销售及到店付款日结【确认收款】
     */
    @PutMapping("/confirmPay")
    public AjaxResult confirmPay(ShopOfflineDailySettle shopOfflineDailySettle, MultipartFile pictureFile) throws IOException {
        if (com.ruoyi.common.utils.StringUtils.isNotNull(pictureFile)) {
            String picture = FileUploadUtils.upload(RuoYiConfig.getProfile(), pictureFile).replace("//", "/");
            shopOfflineDailySettle.setVoucherPic(picture);
        }
        return toAjax(this.offlineDailySettleService.updateById(shopOfflineDailySettle) ? 1 : 0);
    }

}
