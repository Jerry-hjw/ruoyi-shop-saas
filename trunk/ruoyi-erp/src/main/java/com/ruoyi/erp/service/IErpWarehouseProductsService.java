package com.ruoyi.erp.service;


import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.model.domain.ErpInventory;
import com.ruoyi.model.domain.ErpWarehouseProducts;
import com.ruoyi.erp.form.ErpRfidForm;
import com.ruoyi.erp.form.ErpWarehouseProductsForm;
import com.ruoyi.erp.form.ErpWarehouseProductsQueryForm;
import com.ruoyi.model.*;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * RFID Service接口
 *
 * @author ruoyi
 * @date 2021-09-02
 */
public interface IErpWarehouseProductsService extends IService<ErpWarehouseProducts> {

    List<ErpWarehouseProductsModel> getModelListByForm(ErpWarehouseProductsForm queryForm);

    /**
     * skuStockId  = 0 时，表示不以skuStockId 做为查询条件
     * skuStockId = null时，会加上 skuStockId is null的查询条件。
     *
     * @param queryForm
     * @return
     */
    List<ErpWarehouseProducts> getListByForm(ErpWarehouseProductsForm queryForm);

    /**
     * 跟据Long WarehouseId, Long productId, Long skuStockId 获取对应的RFID记录
     *
     * @return
     */
    List<ErpWarehouseProducts> getByProductInfo(Long WarehouseId, Long productId, Long skuStockId);

    /**
     * 跟据Long WarehouseId, Long productId, Long skuStockId 获取对应的RFID记录
     *
     * @return
     */
    List<ErpWarehouseProducts> getByProductInfoStatus(Long WarehouseId, Long productId, Long skuStockId, Integer status);

    /**
     * 跟据Long WarehouseId, subWarehouseId Long productId, Long skuStockId 获取对应的RFID记录
     *
     * @return
     */
    List<ErpWarehouseProducts> getByProductInfoStatus(Long WarehouseId, Long warehouseSubId, Long productId, Long skuStockId, Integer status);

    /**
     * 跟据Long WarehouseId, Long productId, Long skuStockId 获取对应的RFID记录
     *
     * @return
     */
    List<ErpWarehouseProducts> getByProductInfoStatusAndType(Long WarehouseId, Long productId, Long skuStockId, Integer status, Integer warehouseProductType);

    List<ErpWarehouseProducts> getByProductInfoStatusAndType(Long WarehouseId, Long WarehouseSubId, Long productId, Long skuStockId, Integer status, Integer warehouseProductType);


    //getByProductInfoStatusAndTypeNew


    List<ErpWarehouseProducts> getByProductInfoStatusAndTypeNew(Long WarehouseId, Long productId, Long skuStockId, Integer status, Integer warehouseProductType);

    List<ErpWarehouseProducts> getByProductInfoStatusAndTypeNew(Long WarehouseId, Long WarehouseSubId, Long productId, Long skuStockId, Integer status, Integer warehouseProductType);


    //获取大仓库可替换的RFID列表
    List<ErpWarehouseProducts> getReplaceRFID(Long warehouseId, Long warehouseSubId, Long productId, Long skuStockId, Integer status, Integer warehouseProductType);


    /**
     * 跟据进仓单编号, WarehouseId, Long productId, Long skuStockId 获取对应的RFID记录
     *
     * @return
     */
    List<ErpWarehouseProducts> getByProductInfoByStockIn(Long stockInId, Long WarehouseId, Long productId, Long skuStockId);

    ErpWarehouseProducts getByRfid(String rfid);

    List<ErpWarehouseProducts> selectRfidList(ErpWarehouseProductsQueryForm queryForm);

    Integer countRfidList(ErpWarehouseProductsQueryForm queryForm);

    List<ErpWarehouseProducts> getListByRfidList(List<String> rfidList);

    /**
     * 跟据出仓单编号获取RFID 列表
     *
     * @param stockOutId
     * @return
     */
    List<ErpWarehouseProducts> getListByStockOutId(Long stockOutId);

    List<ErpWarehouseProducts> getListByStockOutIdAndProduct(Long stockOutId, Long productId, Long skuId);


    /**
     * 获取自提出仓单RFID列表
     *
     * @param stockOutId
     * @return
     */
    List<ErpWarehouseProducts> getListBySelfPickupStockOutId(Long stockOutId);

    /**
     * 获取内部销售出仓单RFID列表
     *
     * @param stockOutId
     * @return
     */
    List<ErpWarehouseProducts> getListByInnerSaleStockOutId(Long stockOutId);

    List<ErpWarehouseProducts> getListByInnerSaleStockOutIdAndProduct(Long stockOutId, Long productId, Long sukId);

    /**
     * 跟据出仓单编号获取RFID 列表
     *
     * @return
     */
    List<ErpWarehouseProducts> getListByStockOutProduct(ErpRfidForm queryForm);

    /**
     * 获取类型为其他的出仓单关联RFID
     *
     * @return
     */
    List<ErpWarehouseProducts> getListByOtherStockOut(ErpRfidForm queryForm);

    List<ErpWarehouseProducts> getListByOrderItemId(Long orderId, Long orderItemId);

    List<ErpWarehouseProducts> getListByOrderItemModel(Long orderId, Long orderItemId, Long productId, Long skuId);

    List<WarehouseProductsDetailModel> getList(WarehouseProductsDetailModel warehouseProductsDetailModel);

    void updateProductWarehouse(Long toWarehouseId, String rfid);

    List<ProductRfidModel> selectListByRfidForm(ErpRfidForm rfidForm);

    List<ErpWarehouseProducts> getNeedPrintRfidList();

    /**
     * 跟据拆装或组装单的中的套装商品RFID记录的ID和类型获取关联的单品商品RFID记录
     *
     * @param constituteRfid
     * @return
     */
    List<ErpWarehouseProducts> getListByConstituteRfid(Long constituteRfid);


    /**
     * 跟据组装单号获取RFID列表
     *
     * @param constituteId
     * @param type         1:组装，2拆装
     * @return
     */
    List<WarehouseProductModel> getListByConstituteId(Long constituteId, Integer type);

    /**
     * 通过商品ID，规格ID和状态获取对应数量
     *
     * @param productId
     * @param skuId
     * @param status
     * @return
     */
    Integer getCountByProductInfoStatusAndType(Long WarehouseId, Long productId, Long skuId, Integer status, Integer warehouseProductType);

    /**
     * 跟据product ID检查是套装还是单品
     *
     * @param shopProductId
     * @return 0 - 普通商品, 1 - 套装商品
     */
    Integer isProductSet(Long shopProductId);

    /**
     * 获取自提退仓的进货仓的RFID列表
     *
     * @param StockInId
     * @return
     */
    List<ErpWarehouseProducts> getListBySelfWithdrawalStockInId(Long StockInId);

    /**
     * 获取退货进仓的进货仓的RFID列表
     *
     * @param StockInId
     * @return
     */
    List<ErpWarehouseProducts> getListByReturnStockInId(Long StockInId);

    /**
     * 获取入仓单对应的RFID记录
     *
     * @param rfidForm
     * @return
     */
    List<ProductRfidModel> selectListForStockIn(ErpRfidForm rfidForm);

    List<ProductRfidModel> selectListForStockOut(ErpRfidForm rfidForm);

    List<ErpWarehouseProducts> selectListForStockOutNew(ErpRfidForm rfidForm);

    List<ErpWarehouseProducts> selectListForStockInNew(ErpRfidForm rfidForm);

    int getPrintCount(ErpRfidForm rfidForm);

    List<ShopOrderWarehouseProductsModel> getStockInSelWithdrawal(Long StockInId);

    /**
     * 限制替换is_refund is null or = 0
     *
     * @param replaceRfid      进行替换的RFID
     * @param toBeReplacedRfid 被替换的RFID
     * @return
     */
    int replaceRfidByWarehouseProductsId(@Param("replaceRfid") Long replaceRfid, @Param("toBeReplacedRfid") Long toBeReplacedRfid);

    ErpWarehouseProducts getSetRfidBySingelRfid(String rfid);

    ErpWarehouseProducts getSetRfidBySingleRfid(String rfid, Integer status);

    Integer getCountBySetId(Long id);

    /**
     * 通过套装主商品rfid的id获取对应单品rfid
     *
     * @param id
     * @return
     */
    List<ErpWarehouseProducts> getListBySetId(Long id);


    /**
     * 更新活动中被替换的RFID
     *
     * @param type
     * @param outWarehouseProductId
     * @param beReplacedWarehouseProductId
     */
    void replaceActivityRfid(Integer type, Long outWarehouseProductId,
                             Long beReplacedWarehouseProductId);

    /**
     * 上送的冻结RFID，也要查是否要与
     *
     * @param stockOutType
     * @param outWarehouseProductId
     * @param beReplacedWarehouseProductId
     */
    void replaceOutOrderRfid(int stockOutType, Long outWarehouseProductId, String outRfid,
                             Long beReplacedWarehouseProductId);

    /**
     * 通过套装主商品rfid的id和类型获取对应单品rfid
     *
     * @param id
     * @param type
     * @return
     */
    List<ErpWarehouseProducts> getListBySetIdAndType(Long id, Integer type);

    int getOrderRfidCountByTakeDeliveryId(Long stockInId);

    List<ProductRfidModel> getReplaceProductList(ErpRfidForm rfidForm);

    Integer replaceConstituteRfid(Long oldId, Long newId, Integer type);

    List<PrintWarehouseRfidModel> getWarehouseModel();

    List<ErpWarehouseProducts> getListByOrderReturnApplyId(Long returnApplyId);

    void updateRfidStatusByShopOrderId(Long orderId, Integer status, Date updateTime);

    List<ErpWarehouseProducts> getListByWarehouseAndProductType(Long warehouseId, Long warehouseSubId, Integer productType);


    List<ErpWarehouseProducts> getListByPrintBatchNumber(String printBatchNumber);

    List<ProductCountBySubWarehouseModel> productCountBySubWarehouse(ProductCountBySubWarehouseModel model);

    BigDecimal getMaxInPrice(Integer warehouseType, Long productId, Long skuId);

    BigDecimal getNewInPrice(Integer warehouseType, Long productId, Long skuId);

    /**
     * 根据RFID获取相应商品信息
     *
     * @param rfids
     * @return
     */
    List<ErpWarehouseProductsModel> getProductList(String[] rfids);

    /**
     * 更新RFID 子仓库
     *
     * @param toWarehouseId
     * @param toWarehouseSubId
     * @param rfid
     */
    void updateProductWarehouseSub(Long toWarehouseId, Long toWarehouseSubId, String rfid);

    List<ErpWarehouseProducts> freezeRfidListTwo(ErpInventory inventory, Integer salesInventory);

    List<ErpWarehouseProducts> thawRfidList(ErpInventory inventory, Integer absSalesInventory);
}
