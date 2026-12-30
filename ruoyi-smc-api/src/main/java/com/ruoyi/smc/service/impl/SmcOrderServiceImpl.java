package com.ruoyi.smc.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageInfo;
import com.ruoyi.common.annotation.DataSource;
import com.github.pagehelper.PageHelper;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.DataSourceType;
import com.ruoyi.shop.common.enums.OrderStatusEnum;
import com.ruoyi.shop.domain.ShopOrder;
import com.ruoyi.smc.mapper.SmcOrderMapper;
import com.ruoyi.smc.model.SmcGetOrderListModel;
import com.ruoyi.smc.model.SmcOrderDetailModel;
import com.ruoyi.smc.model.SmcOrderListModel;
import com.ruoyi.smc.service.ISmcOrderService;
import org.apache.ibatis.annotations.Param;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

@Service
public class SmcOrderServiceImpl extends ServiceImpl<SmcOrderMapper, ShopOrder> implements ISmcOrderService {

    @Autowired
    private SmcOrderMapper orderMapper;

    @Override
    public TableDataInfo getList(Long distributorId, Integer[] status, String startTime, String endTime, String searchValue, Integer pageIndex, Integer pageSize) {
        return getOrderList(distributorId, status, startTime, endTime, searchValue, pageIndex, pageSize);
    }

    @Override
    public TableDataInfo getListByPromoter(String promoterId, Integer[] status, String startTime, String endTime, String searchValue, Integer pageIndex, Integer pageSize) {
        return getOrderListByPromoter(promoterId, status, startTime, endTime, searchValue, pageIndex, pageSize);
    }

    @Override
    public BigDecimal getCommissionByStatus(Long distributorId, Integer[] status, Date startTime, Date endTime, String searchValue) {
        return orderMapper.getCommissionByStatus(distributorId, status, startTime, endTime, searchValue);
    }

    @Override
    public BigDecimal getPromoterCommissionByStatus(String promoterId, Integer[] status, Date startTime, Date endTime, String searchValue) {
        return orderMapper.getPromoterCommissionByStatus(promoterId, status, startTime, endTime, searchValue);
    }

    @Override
    public BigDecimal getMemberCommissionByStatus(Long distributorId,Long memberId, String promoterId, Integer[] status, Date startTime, Date endTime, String searchValue) {
        return orderMapper.getMemberCommissionByStatus(distributorId, memberId, promoterId, status, startTime, endTime, searchValue);
    }

    @Override
    public Integer getQtyByDistributor(Long distributorId, Date beginTime, Date endTime) {
        return getQty(distributorId, beginTime, endTime);
    }

    @Override
    public BigDecimal getCompleteCommission(Long distributorId, Date startTime, Date endTime) {
        return orderMapper.getCompleteCommission(distributorId, startTime, endTime);
    }

    @Override
    public SmcOrderDetailModel getOrderDetail(String orderSn) {
        return orderMapper.getOrderDetail(orderSn);
    }

    @Override
    public TableDataInfo getMemberOrderList(Long distributorId,Long memberId, String promoterId, Integer[] status, String startTime, String endTime, String searchValue, Integer pageIndex, Integer pageSize) {
        return getMemberOrder(distributorId, memberId, promoterId, status, startTime, endTime, searchValue, pageIndex, pageSize);
    }


    //=================================private================================
    private Integer getQty(Long distributorId, Date beginTime, Date endTime){
        LambdaQueryWrapper<ShopOrder> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.and(QueryWrapper -> QueryWrapper
                .eq(ShopOrder::getDistributorId, distributorId)
                .or()
                .eq(ShopOrder::getSecDistributorId, distributorId));
        queryWrapper.in(ShopOrder::getStatus, Arrays.asList(
                OrderStatusEnum.SUCCESS.getCode()));
        if (beginTime != null) {
            queryWrapper.ge(ShopOrder::getReceiveTime, beginTime);
        }
        if (endTime != null) {
            queryWrapper.lt(ShopOrder::getReceiveTime, endTime);
        }
        return this.count(queryWrapper);
    }

    private TableDataInfo getOrderList(Long distributorId, Integer[] status, String startTime, String endTime, String searchValue, Integer pageIndex, Integer pageSize) {
        if (pageIndex != null && pageSize != null) {
            PageHelper.startPage(pageIndex, pageSize);
        }
        TableDataInfo table = new TableDataInfo();
        List<SmcOrderListModel> list = orderMapper.getOrderList(distributorId, status, startTime, endTime, searchValue);
        table.setRows(list);
        table.setTotal(new PageInfo(list).getTotal());
        return table;
    }

    private TableDataInfo getOrderListByPromoter(String promoterId, Integer[] status, String startTime, String endTime, String searchValue, Integer pageIndex, Integer pageSize) {
        if (pageIndex != null && pageSize != null) {
            PageHelper.startPage(pageIndex, pageSize);
        }
        TableDataInfo table = new TableDataInfo();
        List<SmcOrderListModel> list = orderMapper.getOrderListByPromoter(promoterId, status, startTime, endTime, searchValue);
        table.setRows(list);
        table.setTotal(new PageInfo(list).getTotal());
        return table;
    }

    private TableDataInfo getMemberOrder(Long distributorId, Long memberId, String promoterId, Integer[] status, String startTime, String endTime, String searchValue, Integer pageIndex, Integer pageSize) {
        if (pageIndex != null && pageSize != null) {
            PageHelper.startPage(pageIndex, pageSize);
        }
        TableDataInfo table = new TableDataInfo();
        List<SmcOrderListModel> list = orderMapper.getMemberOrderList(distributorId, memberId, promoterId, startTime, endTime, status, searchValue);
        table.setRows(list);
        table.setTotal(new PageInfo(list).getTotal());
        return table;
    }
}
