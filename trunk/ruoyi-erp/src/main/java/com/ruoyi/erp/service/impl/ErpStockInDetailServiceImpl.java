package com.ruoyi.erp.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.model.domain.ErpStockInDetail;
import com.ruoyi.erp.mapper.ErpStockInDetailMapper;
import com.ruoyi.model.StockInDetailModel;
import com.ruoyi.erp.service.IErpStockInDetailService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 进仓单明细Service业务层处理
 *
 * @author ruoyi
 * @date 2021-04-09
 */
@Service
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class ErpStockInDetailServiceImpl extends ServiceImpl<ErpStockInDetailMapper, ErpStockInDetail> implements IErpStockInDetailService {

    private final ErpStockInDetailMapper erpStockInDetailMapper;

    @Override
    public List<ErpStockInDetail> getStockInDetailByStockInId(Long stockInId) {
        return erpStockInDetailMapper.getStockInDetailByStockInId(stockInId);
    }

    @Override
    public List<StockInDetailModel> getDetailInfoByStockInId(Long stockInId) {
        return erpStockInDetailMapper.getDetailInfoByStockInId(stockInId);
    }

    @Override
    public void deleteByStockInId(Long stockInId) {
        erpStockInDetailMapper.deleteByStockInId(stockInId);
    }

    /**
     * 检查商品ID是否存在于已创建状态的进仓单中
     */
    @Override
    public int checkProductExistInStockIn(Long productId) {
        return erpStockInDetailMapper.checkProductExistInStockIn(productId);
    }

    @Override
    public Integer getWarehouseProductCount(Long id, Integer printStatus) {
        return erpStockInDetailMapper.getWarehouseProductCount(id, printStatus);
    }
}
