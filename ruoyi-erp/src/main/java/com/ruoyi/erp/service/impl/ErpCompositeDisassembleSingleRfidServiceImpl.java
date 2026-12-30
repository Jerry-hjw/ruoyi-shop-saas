package com.ruoyi.erp.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.model.domain.ErpCompositeDisassembleSingleRfid;
import com.ruoyi.erp.form.ErpRfidForm;
import com.ruoyi.erp.mapper.ErpCompositeDisassembleSingleRfidMapper;
import com.ruoyi.model.ProductRfidModel;
import com.ruoyi.erp.service.IErpCompositeDisassembleSingleRfidService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 复合商品拆装组成商品的RFIDService业务层处理
 *
 * @author ruoyi
 * @date 2021-12-08
 */
@Service
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class ErpCompositeDisassembleSingleRfidServiceImpl extends ServiceImpl<ErpCompositeDisassembleSingleRfidMapper, ErpCompositeDisassembleSingleRfid> implements IErpCompositeDisassembleSingleRfidService {

    private final ErpCompositeDisassembleSingleRfidMapper compositeDisassembleSingleRfidMapper;

    @Override
    public List<ProductRfidModel> getProductRfidModelList(ErpRfidForm rfidForm) {
        return this.compositeDisassembleSingleRfidMapper.selectProductRfidModelList(rfidForm);
    }

}
