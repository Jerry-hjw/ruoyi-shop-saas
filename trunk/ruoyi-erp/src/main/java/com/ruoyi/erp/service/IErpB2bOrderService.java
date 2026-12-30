package com.ruoyi.erp.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.model.domain.ErpB2bOrder;
import com.ruoyi.model.B2bOrderModel;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * 【内部销售单】Service接口
 *
 * @author ruoyi
 * @date 2021-09-22
 */
public interface IErpB2bOrderService extends IService<ErpB2bOrder> {

    void saveB2bOrder(B2bOrderModel b2bOrderModel, HttpServletRequest request);

    B2bOrderModel getB2bOrderBy(Long id);

    void auditPass(B2bOrderModel b2bOrderModel, HttpServletRequest request);

    List<B2bOrderModel> getB2bOrderList(B2bOrderModel b2bOrderModel);

    List<B2bOrderModel> handleB2bOrderListByOrderModel(B2bOrderModel b2bOrderModel);

    void revokeB2bOrderHandle(Long orderId, Long warehouseId);
}
