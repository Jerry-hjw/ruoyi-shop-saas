package com.ruoyi.shop.handler;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.DistributorStatus;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.shop.common.enums.OrderSettlementStatusEnum;
import com.ruoyi.shop.domain.ShopDistributor;
import com.ruoyi.shop.domain.ShopOrder;
import com.ruoyi.shop.model.order.DistributorOrderModel;
import com.ruoyi.shop.service.IShopDistributorService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Component
public class OrderHandler extends Handler {

//    private final Logger logger = LoggerFactory.getLogger(OrderHandler.class);

    @Value("${common.shopType:OVERSEA}")
    private String shopType;
    @Value("${common.platformCurrency:HKD}")
    protected String platformCurrency;
    private final IShopDistributorService distributorService;

    public AjaxResult exportDistributorOrderExcel(Date beginTime, Date endTime) {
        String beginTimeString = beginTime == null ? "" : DateFormatUtils.format(beginTime, "yyyy-MM-dd");
        String endTimeString = endTime == null ? "" : DateFormatUtils.format(endTime, "yyyy-MM-dd");

        List<ShopOrder> queryOrderList = new ArrayList<>();
        ShopOrder queryOrder;

        List<ShopDistributor> distributorList = this.distributorService.list(new LambdaQueryWrapper<ShopDistributor>().eq(ShopDistributor::getAuditStatus, DistributorStatus.APPROVED.getCode()));
        if (distributorList != null && distributorList.size() > 0) {
            for (ShopDistributor distributor : distributorList) {
                queryOrder = new ShopOrder();
                queryOrder.setDistributorId(distributor.getId());
                queryOrder.setReturnStatus(0);
                queryOrder.setDistributorName(distributor.getName());
                queryOrder.setSettlementStatus(OrderSettlementStatusEnum.SETTLED.getCode());
                if (beginTime != null) {
                    queryOrder.setSettleTimeBegin(beginTime);
                }
                if (endTime != null) {
                    queryOrder.setSettleTimeEnd(endTime);
                }
                queryOrderList.add(queryOrder);
            }
        }

        List<ShopOrder> distributorOrderList = new ArrayList<>();
        List<ShopOrder> shopOrderList;
        if (queryOrderList.size() > 0) {
            for (ShopOrder o : queryOrderList) {
                shopOrderList = this.distributorService.getDistributorOrderList(o);
                for(ShopOrder shopOrder:shopOrderList){
                    shopOrder.setDistributorName(o.getDistributorName());
                }
                distributorOrderList.addAll(shopOrderList);
            }
        }

        String sheetName;
        if (beginTimeString.equals(endTimeString)) {
            sheetName = "分销商订单报表" + beginTimeString;
        } else {
            sheetName = "分销商订单报表" + beginTimeString + "至" + endTimeString;
        }
        return this.handleExportDistributorOrderExcel(distributorOrderList, sheetName);
    }

    /**
     * 导出分销商订单Excel
     */
    public AjaxResult handleExportDistributorOrderExcel(List<ShopOrder> distributorOrderList, String sheetName) {
        List<DistributorOrderModel> excelList = new ArrayList<>();
        for (ShopOrder order : distributorOrderList) {
            DistributorOrderModel distributorOrderModel = new DistributorOrderModel();
            if (order.getDistributorRank() != null) {
                if (order.getDistributorRank() == 1) {
                    distributorOrderModel.setDistributorRank("一级");
                    if (order.getDistributorProfit() != null) {
                        distributorOrderModel.setCurrency(platformCurrency);
                        distributorOrderModel.setDistributorProfit(order.getDistributorProfit().toString());
                    } else {
                        distributorOrderModel.setDistributorProfit("-");
                    }

                    if (order.getActualRefund() != null) {
                        distributorOrderModel.setCurrency(platformCurrency);
                        distributorOrderModel.setActualRefund(order.getActualRefund().toString());
                    } else {
                        distributorOrderModel.setActualRefund("-");
                    }
                } else {
                    distributorOrderModel.setDistributorRank("二级");

                    if (order.getSecondDistributorProfit() != null) {
                        distributorOrderModel.setCurrency(platformCurrency);
                        distributorOrderModel.setDistributorProfit(order.getSecondDistributorProfit().toString());
                    } else {
                        distributorOrderModel.setDistributorProfit("-");
                    }

                    if (order.getSecondDistributorCommission() != null) {
                        distributorOrderModel.setCurrency(platformCurrency);
                        distributorOrderModel.setActualRefund(order.getSecondDistributorCommission().toString());
                    } else {
                        distributorOrderModel.setActualRefund("-");
                    }
                }
            }
            distributorOrderModel.setReturnStatus(order.getReturnStatus());
            distributorOrderModel.setCreateTime(order.getCreateTime());
            distributorOrderModel.setMemberUsername(order.getMemberUsername());
            distributorOrderModel.setOrderSn(order.getOrderSn());
            distributorOrderModel.setSettlementStatus(order.getSettlementStatus());
            distributorOrderModel.setDistributorName(order.getDistributorName());
            distributorOrderModel.setCurrency(platformCurrency);
            distributorOrderModel.setTotalAmount(order.getTotalAmount().toString());
            distributorOrderModel.setStatus(order.getStatus());
            distributorOrderModel.setSettleTime(order.getSettleTime());
            distributorOrderModel.setDistributorName(order.getDistributorName());
            excelList.add(distributorOrderModel);
        }
        ExcelUtil<DistributorOrderModel> util = new ExcelUtil<>(DistributorOrderModel.class);
        return util.exportExcel(excelList, sheetName);
    }

}




