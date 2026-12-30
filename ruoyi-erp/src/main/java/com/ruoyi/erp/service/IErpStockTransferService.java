package com.ruoyi.erp.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.common.core.domain.model.ShopTakeDeliveryOperatorModel;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.model.domain.ErpStockTransfer;
import com.ruoyi.model.domain.ErpStockTransferDetail;
import com.ruoyi.erp.form.ErpStockTransferFrom;
import com.ruoyi.model.ErpStockTransferModel;
import com.ruoyi.model.StockTransferPosModel;
import com.ruoyi.model.StockTransferProductModel;

import java.util.List;
import java.util.Map;

/**
 * 调拨单Service接口
 *
 * @author ruoyi
 * @date 2021-04-14
 */
public interface IErpStockTransferService extends IService<ErpStockTransfer> {

    Map<String, String> approveTransfer(Long id, Integer status, Long userId, String rejectReason);

    boolean createStockTransfer(ErpStockTransferModel stockTransferModel);

    boolean removeStockTransferByIds(List<Long> ids);

    boolean updateTransfer(ErpStockTransferModel stockTransferModel);

    ErpStockTransferModel getStockTransferById(Long id);

    TableDataInfo getList(ErpStockTransferFrom queryForm);

    void updateInventory(ErpStockTransfer stockTransfer, List<ErpStockTransferDetail> transferDetailList, ShopTakeDeliveryOperatorModel operatorModel);

    StockTransferPosModel getTransferModel(Long id);

    List<StockTransferProductModel> getTransferProductList(Long id);
}
