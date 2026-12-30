package com.ruoyi.erp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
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
 * RFID table
 *
 * @author ruoyi
 * @date 2021-09-02
 */
public interface ErpWarehouseProductsMapper extends BaseMapper<ErpWarehouseProducts> {

    List<ErpWarehouseProducts> selectRfidList(ErpWarehouseProductsQueryForm queryForm);

    Integer countRfidList(ErpWarehouseProductsQueryForm queryForm);

    List<ErpWarehouseProductsModel> selectModelListByForm(ErpWarehouseProductsForm queryForm);

    List<ErpWarehouseProducts> selectListByOrderReturnApplyId(@Param("returnApplyId") Long returnApplyId);

    /**
     * 跟据出仓单编号获取RFID列表
     *
     * @param stockOutId
     * @return
     */
    List<ErpWarehouseProducts> getListByStockOutId(@Param("stockOutId") Long stockOutId);

    List<ErpWarehouseProducts> getListByStockOutIdAndProduct(@Param("stockOutId") Long stockOutId, @Param("productId") Long productId, @Param("skuStockId") Long skuStockId);

    List<ErpWarehouseProducts> getListByOrderItemId(@Param("orderId") Long orderId, @Param("orderItemId") Long orderItemId);

    List<ErpWarehouseProducts> getListByOrderItemModel(@Param("orderId") Long orderId, @Param("orderItemId") Long orderItemId, @Param("productId") Long productId, @Param("skuId") Long skuId);

    List<WarehouseProductsDetailModel> getList(@Param("model") WarehouseProductsDetailModel warehouseProductsDetailModel);

    /**
     * @param queryForm
     * @return
     */
    List<ErpWarehouseProducts> getListByStockOutInfo(@Param("query") ErpRfidForm queryForm);

    /**
     * 获取类型为其他的出仓单关联RFID
     *
     * @param queryForm
     * @return
     */
    List<ErpWarehouseProducts> getListByOtherStockOut(@Param("query") ErpRfidForm queryForm);


    /**
     * 跟据拆装或组装单的中的套装商品RFID记录的ID和类型获取关联的单品商品RFID记录
     */
    List<ErpWarehouseProducts> getListByConstituteId(@Param("constituteRfidId") Long constituteRfidId, @Param("type") int type);

    List<ErpWarehouseProducts> getByConstituteId(@Param("constituteId") Long constituteId, @Param("type") int type);


    Integer getProductTypeByProductId(@Param("productId") Long productId);


    /**
     * 跟据自提出仓单编号获取RFID列表
     *
     * @param stockOutId
     * @return
     */
    List<ErpWarehouseProducts> getListBySelfPickupStockOutId(@Param("stockOutId") Long stockOutId);

    /**
     * 跟据内部销售出仓单编号获取RFID列表
     *
     * @param stockOutId
     * @return
     */
    List<ErpWarehouseProducts> getListByInnerSaleStockOutId(@Param("stockOutId") Long stockOutId);

    List<ErpWarehouseProducts> getListByInnerSaleStockOutIdAndProduct(@Param("stockOutId") Long stockOutId, @Param("productId") Long productId, @Param("skuStockId") Long skuStockId);


    /**
     * 获取自提退仓的进货仓的RFID列表
     *
     * @param StockInId
     * @return
     */
    List<ErpWarehouseProducts> getListBySelfWithdrawalStockInId(@Param("StockInId") Long StockInId);

    /**
     * 获取退货的进货仓的RFID列表
     *
     * @param StockInId 进仓单ID
     * @param productId
     * @param skStockId = 0 时，不作为查询条件, 是NULL时，增加sku_stock_id is null条件
     * @return
     */
    List<ErpWarehouseProducts> getListByReturnStockInId(@Param("StockInId") Long StockInId,
                                                        @Param("productId") Long productId, @Param("skuStockId") Long skStockId);

    /**
     * 获取退货的进货仓的RFID列表
     *
     * @param StockInId 进仓单ID
     * @return
     */
    List<ErpWarehouseProducts> getListByReturnStockInIdNew(@Param("stockInId") Long StockInId);


    List<ErpWarehouseProducts> selectListForStockIn(@Param("query") ErpRfidForm queryForm);

    List<ErpWarehouseProducts> selectListForStockOut(@Param("query") ErpRfidForm queryForm);

    List<ShopOrderWarehouseProductsModel> getStockInSelWithdrawal(@Param("stockInId") Long stockInId);

    /**
     * 限制替换is_refund is null or = 0
     *
     * @param replaceRfid      进行替换的RFID
     * @param toBeReplacedRfid 被替换的RFID
     * @return
     */
    int replaceRfidByWarehouseProductsId(@Param("replaceRfid") Long replaceRfid, @Param("toBeReplacedRfid") Long toBeReplacedRfid);

    ErpWarehouseProducts getSetRfidBySingelRfid(@Param("rfid") String rfid);

    ErpWarehouseProducts getSetRfidBySingleRfid(@Param("rfid") String rfid, @Param("status") Integer status);

    Integer getCountBySetId(@Param("id") Long id);

    List<ErpWarehouseProducts> getListBySetId(@Param("id") Long id);

    int replaceShopOrderWarehouseProductsForOut(@Param("replaceRfid") Long replaceRfid, @Param("toBeReplacedRfid") Long toBeReplacedRfid);

    int replaceShopOrderWarehouseProductsForSelfPickUpOut(@Param("replaceRfid") Long replaceRfid, @Param("toBeReplacedRfid") Long toBeReplacedRfid);

    int replaceB2bOrderDetailRfidOut(@Param("replaceWpId") Long replaceWpId, @Param("replaceRfid") String replaceRfid, @Param("toBeReplacedRfid") Long toBeReplacedRfid);

    int replaceSeckillWarehouseProducts(@Param("replaceRfid") Long replaceRfid, @Param("toBeReplacedRfid") Long toBeReplacedRfid);

    int replaceActivityWarehouseProducts(@Param("replaceRfid") Long replaceRfid, @Param("toBeReplacedRfid") Long toBeReplacedRfid);

    List<ErpWarehouseProducts> getListBySetId(@Param("id") Long id, @Param("type") Integer type);

    int getOrderRfidCountByTakeDeliveryId(@Param("stockInId") Long stockInId);

    List<ProductRfidModel> getReplaceProductList(ErpRfidForm rfidForm);

    Integer replaceConstituteRfid(@Param("oldId") Long oldId, @Param("newId") Long newId, @Param("type") Integer type);

    List<PrintWarehouseRfidModel> getWarehouseModel();

    int updateStatusByShopOrderId(@Param("orderId") Long orderId, @Param("status") Integer status, @Param("updateTime") Date updateTime);

    List<ErpWarehouseProducts> selectListByWarehouseAndProductType(@Param("warehouseId") Long warehouseId, @Param("warehouseSubId") Long warehouseSubId, @Param("productType") Integer productType);

    List<ErpWarehouseProducts> getListByPrintBatchNumber(@Param("printBatchNumber") String printBatchNumber);

    List<ProductCountBySubWarehouseModel> productCountBySubWarehouse(@Param("model") ProductCountBySubWarehouseModel model);

    /**
     * 只算进仓完成的进货价
     *
     * @param warehouseType
     * @param productId
     * @param skuId
     * @return
     */
    BigDecimal getMaxInPrice(@Param("warehouseType") Integer warehouseType, @Param("productId") Long productId, @Param("skuId") Long skuId);

    /**
     * 只算进仓完成的进货价
     *
     * @param warehouseType
     * @param productId
     * @param skuId
     * @return
     */
    BigDecimal getNewInPrice(@Param("warehouseType") Integer warehouseType, @Param("productId") Long productId, @Param("skuId") Long skuId);

    List<ErpWarehouseProductsModel> getProductList(@Param("rfids") String[] rfids);

    List<ErpWarehouseProducts> getListByQueryForm(ErpWarehouseProductsModel queryFrom);

    List<ErpWarehouseProducts> getListByQueryFormSub(ErpWarehouseProductsModel queryFrom);
}
