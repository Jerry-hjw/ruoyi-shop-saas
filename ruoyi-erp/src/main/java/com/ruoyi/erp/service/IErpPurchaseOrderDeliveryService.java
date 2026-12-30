package com.ruoyi.erp.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.model.domain.ErpPurchaseOrderDelivery;
import com.ruoyi.model.ErpPurchaseOrderDeliveryModel;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpServletRequest;

/**
 * 【请填写功能名称】Service接口
 *
 * @author ruoyi
 * @date 2022-08-17
 */
public interface IErpPurchaseOrderDeliveryService extends IService<ErpPurchaseOrderDelivery> {

    ErpPurchaseOrderDeliveryModel getDetailsById(Long id);

    @Transactional
    void addAndUpdateErpPurchaseOrderDelivery(ErpPurchaseOrderDeliveryModel erpPurchaseOrderDelivery, HttpServletRequest request);

    @Transactional
    boolean approvePurchaseDeliveryOrder(ErpPurchaseOrderDeliveryModel model, HttpServletRequest request);

    boolean cancelById(Long dnID);
}
