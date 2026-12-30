package com.ruoyi.erp.mapper;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.model.domain.ErpPurchasePaymentPlan;
import com.ruoyi.model.ErpPurchasePaymentPlanModel;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 采购支付计划Mapper接口
 *
 * @author ruoyi
 * @date 2023-02-15
 */
public interface ErpPurchasePaymentPlanMapper extends BaseMapper<ErpPurchasePaymentPlan> {

    List<ErpPurchasePaymentPlanModel> getPurchasePlanList(ErpPurchasePaymentPlanModel queryForm);

    ErpPurchasePaymentPlanModel getDetailByPurchaseId(Long purchaseId, Integer orderType);

    List<ErpPurchasePaymentPlanModel> getList(@Param("id")Long id, @Param("orderType")Integer orderType);

    void removeById(@Param("purchaseOrderId") Long purchaseOrderId, @Param("orderType")Integer orderType, @Param("status")Integer status,@Param("idList") List<Long> idList);

    void resetPaymentPlan(@Param("purchaseOrderId") Long purchaseOrderId, @Param("orderType")Integer orderType);
}
