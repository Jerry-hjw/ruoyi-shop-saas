package com.ruoyi.shop.controller;

import cn.afterturn.easypoi.excel.entity.TemplateExportParams;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.constant.SystemConfigTypeConstant;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.shop.handler.OrderHandler;
import com.ruoyi.shop.model.ShopSalesReportModel;
import com.ruoyi.shop.service.IShopOrderService;
import com.ruoyi.system.domain.SysConfig;
import com.ruoyi.system.domain.SysConfigType;
import com.ruoyi.system.service.ISysConfigService;
import com.ruoyi.system.service.ISysConfigTypeService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 销售报表 Controller
 *
 * @author ruoyi
 * @data 2021-10-20
 */

@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/report")
public class ShopOrderReportController extends BaseController {

    private static final Logger logger = LoggerFactory.getLogger(ShopOrderReportController.class);

    private final ISysConfigTypeService sysConfigTypeService;
    private final ISysConfigService sysConfigService;
    private final IShopOrderService shopOrderService;
    private final OrderHandler orderHandler;
    /**
     * 查询对应的参数设置
     *
     * @return
     */
    @PreAuthorize("@ss.hasPermi('shop:orderSetting:list')")
    @GetMapping("/list")
    public AjaxResult list() {
        SysConfigType sysConfigType = sysConfigTypeService.getOne(new LambdaQueryWrapper<SysConfigType>().eq(SysConfigType::getConfigKey, SystemConfigTypeConstant.REPORT_TYPE));
        List<SysConfig> sysConfigList = new ArrayList<>();
        if (sysConfigType != null) {
            sysConfigList = sysConfigService.getListByConfigTypeId(sysConfigType.getId());
        }
        return AjaxResult.success(sysConfigList);
    }

    /**
     * 导出报表
     */
    @GetMapping("/exportReport")
    public AjaxResult exportReport(ShopSalesReportModel reportModel) {
        TemplateExportParams templateExportParams;
        String fileName;
        String filePath;
        switch (reportModel.getReportType()) {
            case 0:
                filePath = Objects.requireNonNull(getClass().getResource("/")).getPath();
                filePath = filePath + "templates/销售结算报表"+this.platformType+".xlsx";
                templateExportParams = new TemplateExportParams(filePath);
                fileName = shopOrderService.exportSalesOrderReport(reportModel, templateExportParams);
                break;
            case 1:
                filePath = Objects.requireNonNull(getClass().getResource("/")).getPath() + "templates/销售点日结单.xlsx";
                templateExportParams = new TemplateExportParams(filePath);
                fileName = shopOrderService.exportPointSaleDailyReport(reportModel, templateExportParams);
                break;
            case 2:
                fileName = shopOrderService.exportCommoditySaleDetailsReport(reportModel);
                break;
            case 3:
                return this.orderHandler.exportDistributorOrderExcel(reportModel.getTimeLimitBeginTime(), reportModel.getTimeLimitEndTime());
            case 4:
                filePath = Objects.requireNonNull(getClass().getResource("/")).getPath() + "templates/到店支付日结报表.xlsx";
                templateExportParams = new TemplateExportParams(filePath);
                fileName = shopOrderService.exportPointSaleDailyReportOnLine(reportModel, templateExportParams);
                break;
            default:
                logger.warn("=============== ShopOrderReportController exportReport 找不到可用报表类型");
                throw new RuntimeException("ShopOrderReportController exportReport 找不到可用报表类型");
        }
        return AjaxResult.success(fileName);
    }
}
