package com.ruoyi.erp.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.model.domain.ErpCompositeDisassembleSingleRfid;
import com.ruoyi.erp.form.ErpRfidForm;
import com.ruoyi.model.ProductRfidModel;

import java.util.List;

/**
 * 复合商品拆装组成商品的RFIDService接口
 *
 * @author ruoyi
 * @date 2021-12-08
 */
public interface IErpCompositeDisassembleSingleRfidService extends IService<ErpCompositeDisassembleSingleRfid> {

    List<ProductRfidModel> getProductRfidModelList(ErpRfidForm rfidForm);

}
