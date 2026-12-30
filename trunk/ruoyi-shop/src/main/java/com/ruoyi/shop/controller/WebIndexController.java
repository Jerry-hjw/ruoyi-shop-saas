package com.ruoyi.shop.controller;

import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.framework.web.service.SysPermissionService;
import com.ruoyi.shop.handler.ShopWebIndex.*;
import com.ruoyi.shop.model.WebIndexModel;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/index")
public class WebIndexController extends BaseController {

    private final static Logger LOGGER = LoggerFactory.getLogger(WebIndexController.class);

    private final CountDayTotalHandler countDayTotalHandler;
    private final CountMemberSummaryTotalHandler countMemberSummaryTotalHandler;
    private final CountProductSummaryTotalHandler countProductSummaryTotalHandler;
    private final CountWaitingToDealWithTotalHandler countWaitingToDealWithTotalHandler;
    private final OrderStatisticsHandler orderStatisticsHandler;
    private final SysPermissionService sysPermissionService;

    @GetMapping(value = "/getWebIndexData")
    public AjaxResult getWebIndexData(String startDate, String endDate) {
        try {
            WebIndexModel webIndexModel = new WebIndexModel();
            countDayTotalHandler.run(webIndexModel);
            countMemberSummaryTotalHandler.run(webIndexModel);
            countProductSummaryTotalHandler.run(webIndexModel);
            countWaitingToDealWithTotalHandler.run(webIndexModel);
            orderStatisticsHandler.run(webIndexModel, startDate, endDate);
            webIndexModel.setIsShowData(sysPermissionService.checkPermi("shop:data") ? 1 : 0);
            return AjaxResult.success(webIndexModel);
        } catch (Exception e) {
            e.printStackTrace();
            return AjaxResult.error("服务器出故障了，请稍后再试");
        }
    }

    @GetMapping(value = "/getOrderStatistics")
    public AjaxResult getOrderStatistics(String startDate, String endDate) {
        try {
            WebIndexModel webIndexModel = new WebIndexModel();
            orderStatisticsHandler.run(webIndexModel, startDate, endDate);
            return AjaxResult.success(webIndexModel);
        } catch (Exception e) {
            e.printStackTrace();
            return AjaxResult.error("服务器出故障了，请稍后再试");
        }
    }

}
