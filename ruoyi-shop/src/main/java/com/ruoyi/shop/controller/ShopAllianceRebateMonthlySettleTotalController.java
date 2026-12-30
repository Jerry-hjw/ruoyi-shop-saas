package com.ruoyi.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.framework.web.service.TokenService;
import com.ruoyi.shop.domain.ShopAllianceRebateMonthlySettle;
import com.ruoyi.shop.domain.ShopAllianceRebateMonthlySettleTotal;
import com.ruoyi.shop.form.ShopAllianceRebateMonthlySettleTotalForm;
import com.ruoyi.shop.handler.AllianceRebateMonthlySettleHandler;
import com.ruoyi.shop.model.ShopAllianceRebateMonthlySettleTotalModel;
import com.ruoyi.shop.service.IShopAllianceRebateMonthlySettleService;
import com.ruoyi.shop.service.IShopAllianceRebateMonthlySettleTotalService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

/**
 * 加盟商月结（总）Controller
 *
 * @author ruoyi
 * @date 2022-01-10
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/rebateMonthlySettleTotal")
public class ShopAllianceRebateMonthlySettleTotalController extends BaseController {

    private final IShopAllianceRebateMonthlySettleTotalService allianceRebateMonthlySettleTotalService;
    private final IShopAllianceRebateMonthlySettleService allianceRebateMonthlySettleService;
    private final AllianceRebateMonthlySettleHandler allianceRebateMonthlySettleHandler;
    private final TokenService tokenService;

    /**
     * 查询加盟商月结（总）列表
     */
    @PreAuthorize("@ss.hasPermi('shop:rebateMonthlySettleTotal:list')")
    @GetMapping("/list")
    public TableDataInfo list(ShopAllianceRebateMonthlySettleTotalForm queryForm) {
        startPage();
        List<ShopAllianceRebateMonthlySettleTotalModel> modelList = this.allianceRebateMonthlySettleTotalService.getModelListByForm(queryForm);
        return getDataTable(modelList);
    }

    /**
     * 导出加盟商月结（总）列表
     */
    @PreAuthorize("@ss.hasPermi('shop:rebateMonthlySettleTotal:export')")
    @GetMapping("/export")
    public AjaxResult export(ShopAllianceRebateMonthlySettleTotalForm queryForm) {
        List<ShopAllianceRebateMonthlySettleTotalModel> modelList = this.allianceRebateMonthlySettleTotalService.getModelListByForm(queryForm);
        if (modelList != null && modelList.size() > 0) {
            String beginTime;
            String endTime;
            for (ShopAllianceRebateMonthlySettleTotalModel model : modelList) {
                beginTime = DateFormatUtils.format(model.getSettleTimeBegin(), "yyyy-MM-dd");
                endTime = DateFormatUtils.format(model.getSettleTimeEnd().getTime() - 1, "yyyy-MM-dd");
                model.setSettleMonthString(beginTime + " ~ " + endTime);
            }
        }

        ExcelUtil<ShopAllianceRebateMonthlySettleTotalModel> util = new ExcelUtil<>(ShopAllianceRebateMonthlySettleTotalModel.class);
        return util.exportExcel(modelList, "rebateMonthlySettleTotal");
    }

    /**
     * 获取加盟商月结（总）详细信息
     */
    @PreAuthorize("@ss.hasPermi('shop:rebateMonthlySettleTotal:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id) {
        return AjaxResult.success(this.allianceRebateMonthlySettleTotalService.getById(id));
    }

    /**
     * 新增加盟商月结（总）
     */
    @PreAuthorize("@ss.hasPermi('shop:rebateMonthlySettleTotal:add')")
    @PostMapping
    public AjaxResult add(@RequestBody ShopAllianceRebateMonthlySettleTotal shopAllianceRebateMonthlySettleTotal) {
        return toAjax(this.allianceRebateMonthlySettleTotalService.save(shopAllianceRebateMonthlySettleTotal) ? 1 : 0);
    }

    /**
     * 修改加盟商月结（总）
     */
    @PreAuthorize("@ss.hasPermi('shop:rebateMonthlySettleTotal:edit')")
    @PutMapping
    public AjaxResult edit(@RequestBody ShopAllianceRebateMonthlySettleTotal shopAllianceRebateMonthlySettleTotal) {
        return toAjax(this.allianceRebateMonthlySettleTotalService.updateById(shopAllianceRebateMonthlySettleTotal) ? 1 : 0);
    }

    /**
     * 删除加盟商月结（总）
     */
    @PreAuthorize("@ss.hasPermi('shop:rebateMonthlySettleTotal:remove')")
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(this.allianceRebateMonthlySettleTotalService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 加盟商月结（总）详细
     */
    @PreAuthorize("@ss.hasPermi('shop:rebateMonthlySettleTotal:list')")
    @GetMapping(value = "/details/{id}")
    public AjaxResult details(@PathVariable("id") Long id) {
        return AjaxResult.success(this.allianceRebateMonthlySettleTotalService.getById(id));
    }

    /**
     * 【审批】加盟商【总】月结清算
     */
    @PutMapping(value = "/approve")
    public AjaxResult approveTotal(@RequestBody ShopAllianceRebateMonthlySettleTotalForm form, HttpServletRequest request) {
        ShopAllianceRebateMonthlySettleTotal settleTotal = this.allianceRebateMonthlySettleTotalService.getById(form.getTotalSettleId());
        if (settleTotal == null) {
            throw new RuntimeException("找不到总清算单");
        }

        // 清算
        List<ShopAllianceRebateMonthlySettle> settleList = this.allianceRebateMonthlySettleService.list(new LambdaQueryWrapper<ShopAllianceRebateMonthlySettle>()
                .eq(ShopAllianceRebateMonthlySettle::getAllianceRebateMonthlySettleTotalId, form.getTotalSettleId())
        );
        if (settleList != null && settleList.size() > 0) {
            this.allianceRebateMonthlySettleHandler.handleApproveTotal(settleList, form.getStatus());
        }

        // 更新总清算单
        settleTotal.setCheckerId(this.tokenService.getLoginUser(request).getUser().getId());
        settleTotal.setCheckTime(new Date());
        settleTotal.setStatus(form.getStatus());
        this.allianceRebateMonthlySettleTotalService.updateById(settleTotal);

        return AjaxResult.success();
    }

    /**
     * 【审批】加盟商【总】月结清算
     */
    @GetMapping(value = "/settle")
    public AjaxResult settleTotal() {
        this.allianceRebateMonthlySettleHandler.settle();
        return AjaxResult.success();
    }

    /**
     * 再次结算
     */
    @GetMapping(value = "/settleAgain/{id}")
    public AjaxResult settleAgain(@PathVariable("id") Long id) {
        ShopAllianceRebateMonthlySettleTotal settleTotal = this.allianceRebateMonthlySettleTotalService.getById(id);
        if (settleTotal == null) {
            throw new RuntimeException("找不到加盟商结算单");
        }
        this.allianceRebateMonthlySettleHandler.settleAgain(settleTotal);
        return AjaxResult.success();
    }

}
