package com.ruoyi.erp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.model.domain.ErpCompositeDisassembleSingleRfid;
import com.ruoyi.erp.form.ErpRfidForm;
import com.ruoyi.model.ProductRfidModel;

import java.util.List;

/**
 * 复合商品拆装组成商品的RFIDMapper接口
 *
 * @author ruoyi
 * @date 2021-12-08
 */
public interface ErpCompositeDisassembleSingleRfidMapper extends BaseMapper<ErpCompositeDisassembleSingleRfid> {

    List<ProductRfidModel> selectProductRfidModelList(ErpRfidForm rfidForm);

}
