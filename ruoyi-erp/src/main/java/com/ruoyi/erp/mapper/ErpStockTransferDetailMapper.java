package com.ruoyi.erp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.model.domain.ErpStockTransferDetail;
import com.ruoyi.erp.form.ErpRfidForm;
import com.ruoyi.model.ErpStockTransferDetailModel;
import com.ruoyi.model.ProductRfidModel;

import java.util.List;

/**
 * 调拨单详细Mapper接口
 *
 * @author ruoyi
 * @date 2021-04-14
 */
public interface ErpStockTransferDetailMapper extends BaseMapper<ErpStockTransferDetail> {

    List<ErpStockTransferDetail> selectByStockTransferId(Long stockTransferId);

    List<ErpStockTransferDetailModel> selectInfoByStockTransferId(Long stockTransferId);

    List<ProductRfidModel> getProductRfidList(ErpRfidForm rfidForm);
}
