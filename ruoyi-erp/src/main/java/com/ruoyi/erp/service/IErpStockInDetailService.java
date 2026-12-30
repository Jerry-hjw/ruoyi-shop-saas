package com.ruoyi.erp.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.model.domain.ErpStockInDetail;
import com.ruoyi.model.StockInDetailModel;

import java.util.List;

/**
 * 进仓单明细Service接口
 *
 * @author ruoyi
 * @date 2021-04-09
 */
public interface IErpStockInDetailService extends IService<ErpStockInDetail> {
    List<ErpStockInDetail> getStockInDetailByStockInId(Long stockInId);

    void deleteByStockInId(Long stockInId);

    List<StockInDetailModel> getDetailInfoByStockInId(Long stockInId);

    /**
     * 检查商品是否存在于已创建状态的进仓单中
     *
     * @return
     */
    int checkProductExistInStockIn(Long productId);

    Integer getWarehouseProductCount(Long id, Integer printStatus);

}
