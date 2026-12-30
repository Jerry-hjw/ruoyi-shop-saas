package com.ruoyi.smc.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.shop.domain.ShopOrder;
import com.ruoyi.smc.model.SmcOrderDetailModel;

import java.math.BigDecimal;
import java.util.Date;
public interface ISmcOrderService extends IService<ShopOrder> {

    TableDataInfo getList(Long distributorId, Integer[] status, String startTime, String endTime, String searchValue, Integer pageIndex, Integer pageSize);

    TableDataInfo getListByPromoter(String promoterId, Integer[] status, String startTime, String endTime, String searchValue, Integer pageIndex, Integer pageSize);

    BigDecimal getCommissionByStatus(Long distributorId, Integer[] status, Date startTime, Date endTime, String searchValue);

    BigDecimal getPromoterCommissionByStatus(String promoterId, Integer[] status, Date startTime, Date endTime, String searchValue);

    BigDecimal getMemberCommissionByStatus(Long distributorId,Long memberId, String promoterId, Integer[] status, Date startTime, Date endTime, String searchValue);

    Integer getQtyByDistributor(Long distributorId, Date beginTime, Date endTime);

    BigDecimal getCompleteCommission(Long distributorId, Date startTime, Date endTime);

    SmcOrderDetailModel getOrderDetail(String orderSn);

    TableDataInfo getMemberOrderList(Long distributorId,Long memberId, String promoterId, Integer[] status, String startTime, String endTime, String searchValue, Integer pageIndex, Integer pageSize);

}
