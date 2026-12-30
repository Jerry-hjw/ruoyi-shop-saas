package com.ruoyi.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.shop.common.enums.SaleSettleTypeEnum;
import com.ruoyi.shop.domain.ShopOfflineDailySettle;
import com.ruoyi.shop.domain.ShopTakeDeliveryPos;
import com.ruoyi.shop.form.ShopOfflineDailySettleForm;
import com.ruoyi.shop.handler.OfflineDailySettleHandler;
import com.ruoyi.shop.model.ShopOfflineDailySettleHKModel;
import com.ruoyi.shop.model.ShopOfflineDailySettleModel;
import com.ruoyi.shop.model.ShopOfflineDailySettleSGModel;
import com.ruoyi.shop.service.IShopOfflineDailySettleService;
import com.ruoyi.shop.service.IShopTakeDeliveryPosService;
import com.ruoyi.shop.tools.CopyAttrValuesTools;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.time.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * 线下销售及到店付款日结Controller
 *
 * @author hojun.wu
 * @date 2022-01-20
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/offlineDailySettle")
public class ShopOfflineDailySettleController extends BaseController {

    private final IShopOfflineDailySettleService offlineDailySettleService;
    private final OfflineDailySettleHandler offlineDailySettleHandler;
    private final IShopTakeDeliveryPosService shopTakeDeliveryPosService;

    /**
     * 查询线下销售及到店付款日结列表
     */
    @GetMapping("/list")
    public TableDataInfo list(ShopOfflineDailySettleForm queryForm) {
        startPage();
        List<ShopOfflineDailySettleModel> modelList = this.offlineDailySettleService.getModelListByForm(queryForm);
        return getDataTable(modelList);
    }

    /**
     * 导出线下销售及到店付款日结列表
     */
    @GetMapping("/export")
    public AjaxResult export(ShopOfflineDailySettleForm queryForm) {
        AjaxResult result;
        List<ShopOfflineDailySettleModel> modelList = this.offlineDailySettleService.getModelListByForm(queryForm);
        if(this.platformType.equals("CN")) {
            ExcelUtil<ShopOfflineDailySettleModel> util = new ExcelUtil<>(ShopOfflineDailySettleModel.class);
            result= util.exportExcel(modelList, "offlineDailySettle");
        } else if(this.platformType.equals("HK")) {
            List<ShopOfflineDailySettleHKModel> modelListHkd = new ArrayList<>();
            CopyAttrValuesTools t = new CopyAttrValuesTools();
            modelListHkd = t.listCopyPropertiesOffline(modelList,modelListHkd);
            ExcelUtil<ShopOfflineDailySettleHKModel> util = new ExcelUtil<>(ShopOfflineDailySettleHKModel.class);
            result= util.exportExcel(modelListHkd, "offlineDailySettle");
        } else {
            List<ShopOfflineDailySettleSGModel> modelListSg = new ArrayList<>();
            CopyAttrValuesTools t = new CopyAttrValuesTools();
            modelListSg = t.listCopyPropertiesOfflineSg(modelList,modelListSg);
            ExcelUtil<ShopOfflineDailySettleSGModel> util = new ExcelUtil<>(ShopOfflineDailySettleSGModel.class);
            result= util.exportExcel(modelListSg, "offlineDailySettle");
        }
        return result;
    }
    /**
     * 获取线下销售及到店付款日结详细信息
     */
    @PreAuthorize("@ss.hasPermi('shop:offlineDailySettle:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id) {
        return AjaxResult.success(this.offlineDailySettleService.getById(id));
    }

    /**
     * 新增线下销售及到店付款日结
     */
    @PreAuthorize("@ss.hasPermi('shop:offlineDailySettle:add')")
    @PostMapping
    public AjaxResult add(@RequestBody ShopOfflineDailySettle shopOfflineDailySettle) {
        return toAjax(this.offlineDailySettleService.save(shopOfflineDailySettle) ? 1 : 0);
    }

    /**
     * 修改线下销售及到店付款日结
     */
    @PreAuthorize("@ss.hasPermi('shop:offlineDailySettle:edit')")
    @PutMapping
    public AjaxResult edit(@RequestBody ShopOfflineDailySettle shopOfflineDailySettle) {
        return toAjax(this.offlineDailySettleService.updateById(shopOfflineDailySettle) ? 1 : 0);
    }

    /**
     * 删除线下销售及到店付款日结
     */
    @PreAuthorize("@ss.hasPermi('shop:offlineDailySettle:remove')")
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(this.offlineDailySettleService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 线下销售及到店付款日结详细
     */
    @PreAuthorize("@ss.hasPermi('shop:offlineDailySettle:list')")
    @GetMapping(value = "/details/{id}")
    public AjaxResult details(@PathVariable("id") Long id) {
        return AjaxResult.success(this.offlineDailySettleService.getById(id));
    }
    /**
     * 手动生成记录
     */
    @GetMapping("/createRecord")
    public AjaxResult createRecord() {
        if (!this.checkDailySettlement(new Date(),SaleSettleTypeEnum.OFFLINE.getCode())) {
            return AjaxResult.error("当天线下销售还没日结，请等待日结后再尝试");
        }
        if (!this.checkDailySettlement(new Date(),SaleSettleTypeEnum.CASH.getCode())) {
            return AjaxResult.error("当天到店支付还没日结，请等待日结后再尝试");
        }
        List<ShopOfflineDailySettle> dailySettleList = offlineDailySettleService.list(new LambdaQueryWrapper<ShopOfflineDailySettle>()
                .eq(ShopOfflineDailySettle::getSettleTime, DateUtils.truncate(new Date(), Calendar.DATE)));
        if (dailySettleList != null && dailySettleList.size() > 0) {
            return AjaxResult.error("当天已生成结算记录");
        }
        offlineDailySettleHandler.settle(0, null);
        return AjaxResult.success();
    }

    public boolean checkDailySettlement(Date timeLimitEndTime,Integer settleType){
        ShopTakeDeliveryPos shopTakeDeliveryPos = shopTakeDeliveryPosService.list().get(0);
        Date dailySettlementTime;
        if(SaleSettleTypeEnum.CASH.getCode().equals(settleType)){
            dailySettlementTime = shopTakeDeliveryPos.getDailySettlementCashTime();
        }else{
            dailySettlementTime = shopTakeDeliveryPos.getDailySettlementTime();
        }
        timeLimitEndTime = DateUtils.truncate(timeLimitEndTime, Calendar.DATE);
        return dailySettlementTime == null || timeLimitEndTime.compareTo(dailySettlementTime) < 0;
    }

}
