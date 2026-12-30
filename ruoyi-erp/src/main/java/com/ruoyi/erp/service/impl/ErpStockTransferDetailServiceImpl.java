package com.ruoyi.erp.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.model.domain.ErpStockTransferDetail;
import com.ruoyi.erp.form.ErpRfidForm;
import com.ruoyi.erp.mapper.ErpStockTransferDetailMapper;
import com.ruoyi.model.ErpStockTransferDetailModel;
import com.ruoyi.model.ProductRfidModel;
import com.ruoyi.erp.service.IErpStockTransferDetailService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 调拨单详细Service业务层处理
 *
 * @author ruoyi
 * @date 2021-04-14
 */
@Service
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class ErpStockTransferDetailServiceImpl extends ServiceImpl<ErpStockTransferDetailMapper, ErpStockTransferDetail> implements IErpStockTransferDetailService {

    //    private static final Logger log = LoggerFactory.getLogger(ErpStockTransferDetailServiceImpl.class);

    @Override
    public List<ProductRfidModel> getProductRfidList(ErpRfidForm rfidForm) {
        return baseMapper.getProductRfidList(rfidForm);
    }

    @Override
    public List<ErpStockTransferDetailModel> selectInfoByStockTransferId(Long stockTransferId) {
        return baseMapper.selectInfoByStockTransferId(stockTransferId);
    }
}
