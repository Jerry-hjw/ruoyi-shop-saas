package com.ruoyi.shop.controller;

import cn.afterturn.easypoi.excel.entity.TemplateExportParams;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.excel.ExportExcelForTemplateUtils;
import com.ruoyi.model.SelectModel;
import com.ruoyi.erp.util.ErpCommonUtil;
import com.ruoyi.shop.common.enums.FranchiseeTypeEnum;
import com.ruoyi.shop.domain.ShopAllianceRebateMonthlySettle;
import com.ruoyi.shop.domain.ShopAllianceRebateMonthlySettleTotal;
import com.ruoyi.shop.form.ShopAllianceRebateMonthlySettleForm;
import com.ruoyi.shop.model.ShopAllianceRebateMonthlySettleShowModel;
import com.ruoyi.shop.service.IShopAllianceRebateMonthlySettleService;
import com.ruoyi.shop.service.IShopAllianceRebateMonthlySettleTotalService;
import com.ruoyi.system.service.ISysUserService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * 加盟商月结Controller
 *
 * @author ruoyi
 * @date 2022-01-04
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/rebateMonthlySettle")
public class ShopAllianceRebateMonthlySettleController extends BaseController {

    private final IShopAllianceRebateMonthlySettleService allianceRebateMonthlySettleService;
    private final IShopAllianceRebateMonthlySettleTotalService allianceRebateMonthlySettleTotalService;
    private final ISysUserService sysUserService;

    /**
     * 查询加盟商月结列表
     */
    @PreAuthorize("@ss.hasPermi('shop:rebateMonthlySettle:list')")
    @GetMapping("/list")
    public TableDataInfo list(ShopAllianceRebateMonthlySettleForm queryForm) {
        startPage();
        List<ShopAllianceRebateMonthlySettleShowModel> list = this.allianceRebateMonthlySettleService.getModelListByQueryForm(queryForm);
        return getDataTable(list);
    }

    /**
     * 导出加盟商月结列表
     */
    @PreAuthorize("@ss.hasPermi('shop:rebateMonthlySettle:export')")
    @Log(title = "加盟商月结", businessType = BusinessType.EXPORT)
    @GetMapping("/export")
    public AjaxResult export(ShopAllianceRebateMonthlySettleForm queryForm) {
        ShopAllianceRebateMonthlySettleTotal settleTotal = this.allianceRebateMonthlySettleTotalService.getById(queryForm.getAllianceRebateMonthlySettleTotalId());
        if (settleTotal == null) {
            throw new RuntimeException("找不到加盟商月结单");
        }

        Map<String, Object> map = new HashMap<>(10);
        map.put("settleSn", settleTotal.getSettleSn());
        map.put("amountTotal", settleTotal.getAmountTotal());
        map.put("settleAmountTotal", settleTotal.getSettleAmountTotal());
        map.put("createTime", DateFormatUtils.format(settleTotal.getCreateTime(), "yyyy-MM-dd HH:mm:ss"));

        SysUser user = this.sysUserService.selectUserById(settleTotal.getCheckerId());
        map.put("checker", user == null ? "" : user.getUserName());
        map.put("checkTime", user == null ? "" : DateFormatUtils.format(settleTotal.getCheckTime(), "yyyy-MM-dd HH:mm:ss"));

        String beginTime = DateFormatUtils.format(settleTotal.getSettleTimeBegin(), "yyyy-MM-dd");
        String endTime = DateFormatUtils.format(settleTotal.getSettleTimeEnd().getTime() - 1, "yyyy-MM-dd");
        map.put("settleMonth", beginTime + " ~ " + endTime);

        List<ShopAllianceRebateMonthlySettleShowModel> modelList = this.allianceRebateMonthlySettleService.getModelListByQueryForm(queryForm);
        if (modelList != null && modelList.size() > 0) {
            for (ShopAllianceRebateMonthlySettleShowModel model : modelList) {
                model.setBaseProfitPercentString(model.getBaseProfitPercent().stripTrailingZeros().toPlainString() + "%");
                model.setSuperProfitPercentString(model.getSuperProfitPercent().stripTrailingZeros().toPlainString() + "%");
                model.setFranchiseeTypeString(Objects.requireNonNull(FranchiseeTypeEnum.convert(model.getFranchiseeType())).getName());
            }
        } else {
            modelList = new ArrayList<>();
        }
        map.put("modelList", modelList);

        String filePath = Objects.requireNonNull(getClass().getResource("/")).getPath() + "templates/alliance_total_settle_two.xlsx";
        TemplateExportParams templateExportParams = new TemplateExportParams(filePath);
        String sheetName = "加盟商月结报表" + settleTotal.getSettleMonth() + ".xlsx";
        ExportExcelForTemplateUtils.exportExcel(templateExportParams, map, sheetName);
        return AjaxResult.success(sheetName);
    }

    /**
     * 获取加盟商月结详细信息
     */
    @PreAuthorize("@ss.hasPermi('shop:rebateMonthlySettle:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id) {
        return AjaxResult.success(this.allianceRebateMonthlySettleService.getById(id));
    }

    /**
     * 【审批】加盟商月结清算
     */
    @PutMapping(value = "/approve")
    public AjaxResult approve(@RequestBody ShopAllianceRebateMonthlySettle settle) {
//        this.allianceRebateMonthlySettleHandler.handleApprove(settle.getId(), settle.getStatus());
        return AjaxResult.success();
    }

    /**
     * 新增加盟商月结
     */
    @PreAuthorize("@ss.hasPermi('shop:rebateMonthlySettle:add')")
    @Log(title = "加盟商月结", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ShopAllianceRebateMonthlySettle shopAllianceRebateMonthlySettle) {
        return toAjax(this.allianceRebateMonthlySettleService.save(shopAllianceRebateMonthlySettle) ? 1 : 0);
    }

    /**
     * 修改加盟商月结
     */
    @PreAuthorize("@ss.hasPermi('shop:rebateMonthlySettle:edit')")
    @Log(title = "加盟商月结", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ShopAllianceRebateMonthlySettle shopAllianceRebateMonthlySettle) {
        return toAjax(this.allianceRebateMonthlySettleService.updateById(shopAllianceRebateMonthlySettle) ? 1 : 0);
    }

    /**
     * 删除加盟商月结
     */
    @PreAuthorize("@ss.hasPermi('shop:rebateMonthlySettle:remove')")
    @Log(title = "加盟商月结", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(this.allianceRebateMonthlySettleService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 加盟商月结详细
     */
    @PreAuthorize("@ss.hasPermi('shop:rebateMonthlySettle:list')")
    @GetMapping(value = "/details/{id}")
    public AjaxResult details(@PathVariable("id") Long id) {
        return AjaxResult.success(this.allianceRebateMonthlySettleService.getById(id));
    }

    /**
     * 获取可导出年月
     */
    @GetMapping(value = "/getAllianceSettledMonth")
    public AjaxResult getAllianceSettledMonth() {
        List<ShopAllianceRebateMonthlySettle> settleList = this.allianceRebateMonthlySettleService.list(new LambdaQueryWrapper<ShopAllianceRebateMonthlySettle>()
                .groupBy(ShopAllianceRebateMonthlySettle::getSettleMonth)
                .orderByDesc(ShopAllianceRebateMonthlySettle::getSettleMonth));

        List<SelectModel> selectModelList = new ArrayList<>();
        SelectModel selectModel;
        if (settleList != null && settleList.size() > 0) {
            for (ShopAllianceRebateMonthlySettle o : settleList) {
                selectModel = new SelectModel();
                String name = ErpCommonUtil.formatMonth(String.valueOf(o.getSettleMonth()));
                selectModel.setName(name);
                selectModel.setValue(o.getSettleMonth());
                selectModelList.add(selectModel);
            }
        }

        return AjaxResult.success(selectModelList);
    }

//    /**
//     * 加盟商【再次结算】
//     */
//    @Log(title = "加盟商【再次结算】", businessType = BusinessType.INSERT)
//    @PostMapping("/settleAgain")
//    public AjaxResult add(@RequestBody ShopAllianceRebateMonthlySettleForm form) {
//        ShopAllianceRebateMonthlySettle oldSettle = this.allianceRebateMonthlySettleService.getById(form.getOldSettleId());
//        this.allianceRebateMonthlySettleHandler.settleAgain(oldSettle);
//        return AjaxResult.success();
//    }

}
