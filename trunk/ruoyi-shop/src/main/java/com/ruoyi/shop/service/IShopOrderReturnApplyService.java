package com.ruoyi.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.shop.domain.ShopOrderReturnApply;
import com.ruoyi.shop.model.UpdateOrderStatusModel;

import java.util.List;

/**
 * 订单退货申请Service接口
 *
 * @author ruoyi
 * @date 2021-03-09
 */
public interface IShopOrderReturnApplyService extends IService<ShopOrderReturnApply> {

    /**
     * 修改申请状态
     */
    int updateStatus(Long id, UpdateOrderStatusModel statusParam);

    /**
     * 查询退货申请以及退货商品
     * @param id
     * @return
     */
    ShopOrderReturnApply getOrderReturnApplyDetailsData(Long id);

    TableDataInfo getOrderReturnApplyTableDataInfo(Integer showRefundStatus, Long id, Integer pageSize, Integer currentPage);

    Integer countOrderReturnApplyByMemberId(Long memberId);

    ShopOrderReturnApply getByOrderId(Long orderId);

    List<ShopOrderReturnApply> getList(ShopOrderReturnApply shopOrderReturnApply);

    void saveOfflineSalesRefund(Long orderId);

}
