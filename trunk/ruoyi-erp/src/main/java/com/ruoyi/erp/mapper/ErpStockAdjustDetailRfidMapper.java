package com.ruoyi.erp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.model.domain.ErpStockAdjustDetailRfid;
import com.ruoyi.erp.form.ErpRfidForm;
import com.ruoyi.erp.form.ErpStockAdjustDetailRfidForm;
import com.ruoyi.model.ErpStockAdjustDetailRfidModel;
import com.ruoyi.model.ProductRfidModel;

import java.util.List;

/**
 * @author haojun.wu
 */
public interface ErpStockAdjustDetailRfidMapper extends BaseMapper<ErpStockAdjustDetailRfid> {

    List<ErpStockAdjustDetailRfidModel> selectModelListByQueryForm(ErpStockAdjustDetailRfidForm queryForm);

    List<ProductRfidModel> selectProductRfidModelList(ErpRfidForm rfidForm);

}
