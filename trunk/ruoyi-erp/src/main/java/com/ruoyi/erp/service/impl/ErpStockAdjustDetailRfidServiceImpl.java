package com.ruoyi.erp.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.model.domain.ErpStockAdjustDetailRfid;
import com.ruoyi.erp.form.ErpRfidForm;
import com.ruoyi.erp.form.ErpStockAdjustDetailRfidForm;
import com.ruoyi.erp.mapper.ErpStockAdjustDetailRfidMapper;
import com.ruoyi.model.ErpStockAdjustDetailRfidModel;
import com.ruoyi.model.ProductRfidModel;
import com.ruoyi.erp.service.IErpStockAdjustDetailRfidService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author haojun.wu
 */
@Service
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class ErpStockAdjustDetailRfidServiceImpl extends ServiceImpl<ErpStockAdjustDetailRfidMapper, ErpStockAdjustDetailRfid> implements IErpStockAdjustDetailRfidService {

    private final ErpStockAdjustDetailRfidMapper stockAdjustDetailRfidMapper;

    @Override
    public List<ErpStockAdjustDetailRfidModel> getModelListByQueryForm(ErpStockAdjustDetailRfidForm queryForm) {
        return this.stockAdjustDetailRfidMapper.selectModelListByQueryForm(queryForm);
    }

    @Override
    public List<ProductRfidModel> getProductRfidModelList(ErpRfidForm rfidForm) {
        return this.stockAdjustDetailRfidMapper.selectProductRfidModelList(rfidForm);
    }

}
