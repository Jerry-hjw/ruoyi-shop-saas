package com.ruoyi.erp.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.model.domain.ErpStockAdjustDetailRfid;
import com.ruoyi.erp.form.ErpRfidForm;
import com.ruoyi.erp.form.ErpStockAdjustDetailRfidForm;
import com.ruoyi.model.ErpStockAdjustDetailRfidModel;
import com.ruoyi.model.ProductRfidModel;

import java.util.List;

/**
 * @author haojun.wu
 */
public interface IErpStockAdjustDetailRfidService extends IService<ErpStockAdjustDetailRfid> {

    List<ErpStockAdjustDetailRfidModel> getModelListByQueryForm(ErpStockAdjustDetailRfidForm queryForm);

    List<ProductRfidModel> getProductRfidModelList(ErpRfidForm rfidForm);

}
