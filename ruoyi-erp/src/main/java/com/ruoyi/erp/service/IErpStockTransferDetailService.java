package com.ruoyi.erp.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.model.domain.ErpStockTransferDetail;
import com.ruoyi.erp.form.ErpRfidForm;
import com.ruoyi.model.ErpStockTransferDetailModel;
import com.ruoyi.model.ProductRfidModel;

import java.util.List;

/**
 * 调拨单详细Service接口
 *
 * @author ruoyi
 * @date 2021-04-14
 */
public interface IErpStockTransferDetailService extends IService<ErpStockTransferDetail> {

    List<ProductRfidModel> getProductRfidList(ErpRfidForm rfidForm);
    List<ErpStockTransferDetailModel> selectInfoByStockTransferId(Long stockTransferId);
}
