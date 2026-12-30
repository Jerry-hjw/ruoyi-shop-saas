package com.ruoyi.pos.tools;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.DLock;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.core.domain.model.ShopTakeDeliveryOperatorModel;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.erp.common.constant.CacheKeyConstant;
import com.ruoyi.erp.common.enums.*;
import com.ruoyi.model.domain.*;
import com.ruoyi.erp.form.ErpStockAdjustDetailRfidForm;
import com.ruoyi.erp.form.ErpStockAdjustForm;
import com.ruoyi.model.ErpStockAdjustDetailRfidModel;
import com.ruoyi.model.ErpWarehouseProductsAdjustModel;
import com.ruoyi.model.StockAdjustDetailModel;
import com.ruoyi.model.StockAdjustModel;
import com.ruoyi.erp.service.*;
import com.ruoyi.erp.tools.RfidStatusLogTools;
import com.ruoyi.model.domain.*;
import com.ruoyi.model.exception.ApiErrorCode;
import com.ruoyi.model.exception.PosApiErrorCode;
import com.ruoyi.model.exception.ApiException;
import com.ruoyi.pos.model.*;
import com.ruoyi.pos.model.request.GetHandleStockAdjustRequestBody;
import com.ruoyi.pos.model.request.GetStockAdjustListRequestBody;
import com.ruoyi.pos.model.response.GetHandleStockAdjustResponseBody;
import com.ruoyi.pos.model.response.GetStockAdjustDetailResponseBody;
import com.ruoyi.pos.model.response.GetStockAdjustListResponseBody;
import com.ruoyi.pos.utils.PosCommonUtil;
import com.ruoyi.shop.domain.ShopTakeDeliverySalespoint;
import com.ruoyi.shop.service.IShopTakeDeliveryOperatorService;
import com.ruoyi.shop.service.IShopTakeDeliveryPosService;
import com.ruoyi.shop.service.IShopTakeDeliverySalespointService;
import com.ruoyi.shop.utils.CommonUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * @author haojun.wu
 */
@Component
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class PosStockAdjustTools extends PosBaseTools {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final IErpStockAdjustService erpStockAdjustService;
    private final IErpStockAdjustDetailService erpStockAdjustDetailService;
    private final IErpStockAdjustDetailRfidService erpStockAdjustDetailRfidService;
    private final IErpWarehouseProductsService warehouseProductsService;
    private final IShopTakeDeliveryPosService takeDeliveryPosService;
    private final IShopTakeDeliveryOperatorService takeDeliveryOperatorService;
    private final IErpCheckLackAdjustRfidService checkLackAdjustRfidService;
    private final RfidStatusLogTools rfidStatusLogTools;
    private final IShopTakeDeliverySalespointService salespointService;

    public synchronized void handleAdjust(GetHandleStockAdjustRequestBody requestBody, GetHandleStockAdjustResponseBody responseBody, ShopTakeDeliveryOperatorModel operatorModel) {
        logger.info("~~~~~~~~~~~~~~~~~~~ PosStockAdjustTools handleAdjust BEGIN ~~~~~~~~~~~~~~~~~~~");

        // 1、校验：参数
        this.checkParams(requestBody.getAdjustId(), requestBody.getAdjustRfidModelList());

        // 2、校验并获取 调节单
        ErpStockAdjust stockAdjust = this.getAndCheckErpStockAdjust(requestBody.getAdjustId());

        // 3、校验：RFID
        List<ErpWarehouseProductsAdjustModel> warehouseProductsList = this.checkAndGetRfidModel(responseBody, stockAdjust, requestBody.getAdjustRfidModelList());

        // 4、获取RFID MAP
        Map<String, List<ErpWarehouseProductsAdjustModel>> productRfidListMap = this.getAdjustProductRfidListMap(warehouseProductsList);

        // 5、校验：调节数量
        List<ErpStockAdjustDetail> stockAdjustDetailList = this.checkAdjustQuantity(stockAdjust, productRfidListMap);

        // 6、保存RFID到 erp_stock_adjust_detail_rfid
        this.saveAdjustDetailRfid(responseBody, stockAdjust, stockAdjustDetailList, productRfidListMap);

        // 7、更新库存与添加流水
        this.erpStockAdjustService.updateInventoryAndInsertHistory(stockAdjust);

        // 8、更新调节单状态为已完成
        stockAdjust.setStatus(ErpStockAdjustStatusEnum.COMPLETED.getCode());
        stockAdjust.setTransferTime(new Date());
        stockAdjust.setOperator(operatorModel.getId());
        stockAdjust.setTerminalNumberId(operatorModel.getPosId());
        this.erpStockAdjustService.updateById(stockAdjust);

        logger.info("~~~~~~~~~~~~~~~~~~~ PosStockAdjustTools handleAdjust END ~~~~~~~~~~~~~~~~~~~");

    }

    public List<ErpWarehouseProductsAdjustModel> checkAndGetRfidModel(GetHandleStockAdjustResponseBody responseBody, ErpStockAdjust stockAdjust, List<PosAdjustRfidModel> rfidList) {
        List<InvalidRfidModel> invalidRfidModelList = new ArrayList<>();

        List<ErpWarehouseProductsAdjustModel> warehouseProductsList = new ArrayList<>();
        ErpWarehouseProductsAdjustModel warehouseProductsAdjustModel;
        ErpWarehouseProducts warehouseProducts;
        for (PosAdjustRfidModel rfidModel : rfidList) {
            warehouseProducts = this.warehouseProductsService.getByRfid(rfidModel.getRfid());
            // ① 校验：RFID是否存在
            if (warehouseProducts == null) {
                // -99 无效的rfid（在数据库找不到）
                invalidRfidModelList.add(new InvalidRfidModel(rfidModel.getRfid(), -99,""));
            } else {
                // -97 rfid商品不为【普通商品】/【套装商品】
                if (warehouseProducts.getWarehouseProductType() != WarehouseProductTypeEnum.COMMON.getCode().intValue()) {
                    invalidRfidModelList.add(new InvalidRfidModel(rfidModel.getRfid(), -97,warehouseProducts.getProductCode()));
                }
            }
            warehouseProductsAdjustModel = new ErpWarehouseProductsAdjustModel();
            warehouseProductsAdjustModel.setWarehouseProducts(warehouseProducts);
            warehouseProductsAdjustModel.setRemark(rfidModel.getRemark());
            warehouseProductsList.add(warehouseProductsAdjustModel);
        }

        List<ErpStockAdjustDetail> adjustDetailList = this.erpStockAdjustDetailService.list(new LambdaQueryWrapper<ErpStockAdjustDetail>().eq(ErpStockAdjustDetail::getStockAdjustId, stockAdjust.getId()));
        Map<String, ErpStockAdjustDetail> adjustDetailMap = new HashMap<>(adjustDetailList.size());
        for (ErpStockAdjustDetail adjustDetail : adjustDetailList) {
            String key = this.getMapKey(stockAdjust.getWarehouseId(), adjustDetail.getProductId(), adjustDetail.getSkuStockId());
            adjustDetailMap.put(key, adjustDetail);
        }
        for (ErpWarehouseProductsAdjustModel o : warehouseProductsList) {
            String key = this.getMapKey(o.getWarehouseProducts().getWarehouseId(), o.getWarehouseProducts().getProductId(), o.getWarehouseProducts().getSkuStockId());
            // 校验：RFID对应的商品是否需要调节
            if (adjustDetailMap.get(key) == null) {
                // -98 rfid不在调节单内（rfid对应的商品不需要调节）
                invalidRfidModelList.add(new InvalidRfidModel(o.getWarehouseProducts().getRfid(), -98,o.getWarehouseProducts().getProductCode()));
            }
        }

        if (invalidRfidModelList.size() > 0) {
            responseBody.setInvalidRfidModelList(invalidRfidModelList);
            throw new ApiException(PosApiErrorCode.CODE_0010.getCode(), PosApiErrorCode.CODE_0010.getMessage());
        }

        return warehouseProductsList;
    }

    @DLock(key = CacheKeyConstant.WAREHOUSE_PRODUCT_UPDATE)
    public void saveAdjustDetailRfid(GetHandleStockAdjustResponseBody responseBody, ErpStockAdjust stockAdjust, List<ErpStockAdjustDetail> stockAdjustDetailList, Map<String, List<ErpWarehouseProductsAdjustModel>> warehouseProductsListMap) {
        List<InvalidRfidModel> invalidRfidModelList = new ArrayList<>();

        List<ErpStockAdjustDetailRfid> adjustDetailRfidSaveList = new ArrayList<>();
        List<ErpWarehouseProducts> warehouseProductsUpdateList = new ArrayList<>();

        for (ErpStockAdjustDetail adjustDetail : stockAdjustDetailList) {
            String key = this.getMapKey(stockAdjust.getWarehouseId(), adjustDetail.getProductId(), adjustDetail.getSkuStockId());
            List<ErpWarehouseProductsAdjustModel> warehouseProductsList = warehouseProductsListMap.get(key);
            for (ErpWarehouseProductsAdjustModel o : warehouseProductsList) {
                Long logId = this.rfidStatusLogTools.save(o.getWarehouseProducts(),"调节(原)", RfidStatusLogOperateTypeEnum.ADJUST.getCode(),stockAdjust.getId().toString());
                ErpStockAdjustDetailRfid stockAdjustDetailRfid = this.erpStockAdjustDetailRfidService.getOne(new LambdaQueryWrapper<ErpStockAdjustDetailRfid>()
                        .eq(ErpStockAdjustDetailRfid::getStockAdjustDetailId, adjustDetail.getId())
                        .eq(ErpStockAdjustDetailRfid::getRfid, o.getWarehouseProducts().getRfid())
                );

                if (stockAdjustDetailRfid == null) {
                    stockAdjustDetailRfid = new ErpStockAdjustDetailRfid();
                    stockAdjustDetailRfid.setStockAdjustDetailId(adjustDetail.getId());
                    stockAdjustDetailRfid.setRfid(o.getWarehouseProducts().getRfid());
                    stockAdjustDetailRfid.setRemark(o.getRemark());
                    adjustDetailRfidSaveList.add(stockAdjustDetailRfid);
                }

                int adjustNumber = adjustDetail.getAdjustNumber() == null ? 0 : adjustDetail.getAdjustNumber();
//                int constAdjustNumber = adjustDetail.getConstituteAdjustNumber() == null ? 0 : adjustDetail.getConstituteAdjustNumber();
                if (o.getWarehouseProducts().getWarehouseProductType() != WarehouseProductTypeEnum.COMBIN.getCode().intValue()) {
                    if (adjustNumber > 0) {
                        // ① 只能调节【可用】库存，不能调节【冻结】、【套装】库存。
                        // POS机上送RFID商品列表，后台检查是否存在对应的RFID，并且状态是已报损，全部核对完毕后，更新状态为待销售。完成调节处理
                        if (o.getWarehouseProducts().getStatus() == WarehouseProductsStatusEnum.ERROR.getCode().intValue()) {
                            if (o.getWarehouseProducts().getWarehouseProductType() == WarehouseProductTypeEnum.COMMON.getCode().intValue()) {
                                o.getWarehouseProducts().setStatus(WarehouseProductsStatusEnum.TO_SALE.getCode());
                                o.getWarehouseProducts().setUpdateTime(new Date());
                            }
                        } else {
                            invalidRfidModelList.add(new InvalidRfidModel(o.getWarehouseProducts().getRfid(), o.getWarehouseProducts().getStatus(),o.getWarehouseProducts().getProductCode()));
                        }
                    } else if (adjustNumber < 0) {
                        if (o.getWarehouseProducts().getStatus() == WarehouseProductsStatusEnum.TO_SALE.getCode().intValue()) {
                            o.getWarehouseProducts().setStatus(WarehouseProductsStatusEnum.ERROR.getCode());
                            o.getWarehouseProducts().setUpdateTime(new Date());
                        } else {
                            invalidRfidModelList.add(new InvalidRfidModel(o.getWarehouseProducts().getRfid(), o.getWarehouseProducts().getStatus(),o.getWarehouseProducts().getProductCode()));
                        }
                    }
                } else {
                    logger.warn("-------------------------------------------------------------");
                    logger.warn("-------------------------------------------------------------");
                    logger.warn("-------------------------------------------------------------");
                    logger.warn("------------------------不能调节套装单品-------------------");
                    logger.warn("-------------------------------------------------------------");
                    logger.warn("-------------------------------------------------------------");
                    logger.warn("-------------------------------------------------------------");
                    invalidRfidModelList.add(new InvalidRfidModel(o.getWarehouseProducts().getRfid(), o.getWarehouseProducts().getStatus(),o.getWarehouseProducts().getProductCode()));
                }

//                if (o.getIsAssembled() == 0) {
//                    if (adjustNumber > 0) {
//                        // ① 只能调节【可用】、【套装】库存，不能调节【冻结】库存。
//                        // POS机上送RFID商品列表，后台检查是否存在对应的RFID，并且状态是已报损，全部核对完毕后，更新状态为待销售。完成调节处理
//                        if (o.getStatus() == WarehouseProductsStatusEnum.ERROR.getCode().intValue()) {
//                            if (o.getWarehouseProductType() == WarehouseProductTypeEnum.COMMON.getCode().intValue()) {
//                                o.setStatus(WarehouseProductsStatusEnum.TO_SALE.getCode());
//                            }
//                        } else {
//                            invalidRfidModelList.add(new InvalidRfidModel(o.getRfid(), o.getStatus()));
//                        }
//                    } else if (adjustNumber < 0) {
//                        if (o.getStatus() == WarehouseProductsStatusEnum.TO_SALE.getCode().intValue()) {
//                            o.setStatus(WarehouseProductsStatusEnum.ERROR.getCode());
//                        } else {
//                            invalidRfidModelList.add(new InvalidRfidModel(o.getRfid(), o.getStatus()));
//                        }
//                    }
//                } else {
//                    if (constAdjustNumber > 0) {
//                        if (o.getStatus() == WarehouseProductsStatusEnum.ERROR.getCode().intValue()) {
//                            if (o.getWarehouseProductType() == WarehouseProductTypeEnum.COMBIN.getCode().intValue()) {
//                                logger.warn("-------------------------------------------------------------");
//                                logger.warn("-------------------------------------------------------------");
//                                logger.warn("-------------------------------------------------------------");
//                                logger.warn("-----组装的单品报损只能拆装，不能通过调节增加调回去-----");
//                                logger.warn("-------------------------------------------------------------");
//                                logger.warn("-------------------------------------------------------------");
//                                logger.warn("-------------------------------------------------------------");
//                                invalidRfidModelList.add(new InvalidRfidModel(o.getRfid(), o.getStatus()));
//                            }
//                        } else {
//                            invalidRfidModelList.add(new InvalidRfidModel(o.getRfid(), o.getStatus()));
//                        }
//                    } else if (constAdjustNumber < 0) {
//                        if (o.getStatus() == WarehouseProductsStatusEnum.ASSEMBLED.getCode().intValue()) {
//                            // a. 设置单品状态
//                            o.setStatus(WarehouseProductsStatusEnum.ERROR.getCode());
//                            // b. 设置组装状态
//                            ErpWarehouseProducts constituteRfid = this.warehouseProductsService.getSetRfidBySingleRfid(o.getRfid(), WarehouseProductsStatusEnum.TO_SALE.getCode());
//                            if (constituteRfid == null) {
//                                throw new ApiException(PosApiErrorCode.CODE_1018.getCode(), PosApiErrorCode.CODE_1018.getMessage() + "。RFID：" + o.getRfid() + "，状态：待销售");
//                            }
//                            constituteRfid.setStatus(WarehouseProductsStatusEnum.LACKED.getCode());
//                            constituteWarehouseProductsUpdateList.add(constituteRfid);
//                        } else {
//                            invalidRfidModelList.add(new InvalidRfidModel(o.getRfid(), o.getStatus()));
//                        }
//                    }
//                }
                warehouseProductsUpdateList.add(o.getWarehouseProducts());
                this.rfidStatusLogTools.save(o.getWarehouseProducts(),"调节(新)", RfidStatusLogOperateTypeEnum.ADJUST.getCode(),stockAdjust.getId().toString(),logId);
            }
        }

        if (invalidRfidModelList.size() > 0) {
            responseBody.setInvalidRfidModelList(invalidRfidModelList);
            throw new ApiException(PosApiErrorCode.CODE_0010.getCode(), PosApiErrorCode.CODE_0010.getMessage());
        }

        this.erpStockAdjustDetailRfidService.saveBatch(adjustDetailRfidSaveList);
        if (warehouseProductsUpdateList.size() > 0) {
            this.warehouseProductsService.updateBatchById(warehouseProductsUpdateList);
        }
//        if (constituteWarehouseProductsUpdateList.size() > 0) {
//            this.warehouseProductsService.updateBatchById(constituteWarehouseProductsUpdateList);
//        }
    }

    public List<ErpStockAdjustDetail> checkAdjustQuantity(ErpStockAdjust stockAdjust, Map<String, List<ErpWarehouseProductsAdjustModel>> productRfidListMap) {
        List<ErpStockAdjustDetail> adjustDetailList = this.erpStockAdjustDetailService.list(new LambdaQueryWrapper<ErpStockAdjustDetail>().eq(ErpStockAdjustDetail::getStockAdjustId, stockAdjust.getId()));
        for (ErpStockAdjustDetail adjustDetail : adjustDetailList) {
            String key = this.getMapKey(stockAdjust.getWarehouseId(), adjustDetail.getProductId(), adjustDetail.getSkuStockId());
            if (productRfidListMap.get(key) == null || productRfidListMap.get(key).size() == 0) {
                throw new ApiException(PosApiErrorCode.CODE_1011.getCode(), "不含调节所需的RFID"
                        + "，调节详情ID为：" + adjustDetail.getId()
                        + "，商品ID为：" + adjustDetail.getProductId()
                        + (adjustDetail.getSkuStockId() == null ? "" : "规格ID为：" + adjustDetail.getSkuStockId())
                );
            }
            int posAdjustNumber = productRfidListMap.get(key).size();
            int detailAdjustNumber = adjustDetail.getAdjustNumber() == null ? 0 : adjustDetail.getAdjustNumber();
//            int detailConstituteAdjustNumber = adjustDetail.getConstituteAdjustNumber() == null ? 0 : adjustDetail.getConstituteAdjustNumber();
            if (posAdjustNumber != Math.abs(detailAdjustNumber)) {
                throw new ApiException(PosApiErrorCode.CODE_1012.getCode(), "调节数量不正确！调节详情ID为：" + adjustDetail.getId()
                        + "。仓库ID：" + stockAdjust.getWarehouseId()
                        + "，商品ID：" + adjustDetail.getProductId()
                        + "，规格ID：" + adjustDetail.getSkuStockId()
                        + "。需调节数为：" + detailAdjustNumber
                        + "。该商品上送RFID数为：" + posAdjustNumber);
            }
        }
        return adjustDetailList;
    }

    /**
     * key: __REDACTED_SECRET__
     * value: ErpWarehouseProductsAdjustModel list
     */
    public Map<String, List<ErpWarehouseProductsAdjustModel>> getAdjustProductRfidListMap(List<ErpWarehouseProductsAdjustModel> warehouseProductsList) {
        Map<String, List<ErpWarehouseProductsAdjustModel>> productRfidListMap = new HashMap<>(warehouseProductsList.size());
        if (warehouseProductsList != null && warehouseProductsList.size() > 0) {
            for (ErpWarehouseProductsAdjustModel o : warehouseProductsList) {
                String key = this.getMapKey(o.getWarehouseProducts().getWarehouseId(), o.getWarehouseProducts().getProductId(), o.getWarehouseProducts().getSkuStockId());
                if (productRfidListMap.containsKey(key)) {
                    List<ErpWarehouseProductsAdjustModel> currentRfidList = productRfidListMap.get(key);
                    currentRfidList.add(o);
                    productRfidListMap.put(key, currentRfidList);
                } else {
                    List<ErpWarehouseProductsAdjustModel> initRfidList = new ArrayList<>();
                    initRfidList.add(o);
                    productRfidListMap.put(key, initRfidList);
                }
            }
        }
        return productRfidListMap;
    }

    /**
     * key: __REDACTED_SECRET__
     * value: ErpWarehouseProducts list
     */
    public Map<String, List<ErpWarehouseProducts>> getProductRfidListMap(List<ErpWarehouseProducts> warehouseProductsList) {
        Map<String, List<ErpWarehouseProducts>> productRfidListMap = new HashMap<>(warehouseProductsList.size());
        if (warehouseProductsList != null && warehouseProductsList.size() > 0) {
            for (ErpWarehouseProducts o : warehouseProductsList) {
                String key = this.getMapKey(o.getWarehouseId(), o.getProductId(), o.getSkuStockId());
                if (productRfidListMap.containsKey(key)) {
                    List<ErpWarehouseProducts> currentRfidList = productRfidListMap.get(key);
                    currentRfidList.add(o);
                    productRfidListMap.put(key, currentRfidList);
                } else {
                    List<ErpWarehouseProducts> initRfidList = new ArrayList<>();
                    initRfidList.add(o);
                    productRfidListMap.put(key, initRfidList);
                }
            }
        }
        return productRfidListMap;
    }

//    private List<String> getRfidList(List<ErpWarehouseProducts> warehouseProductsList) {
//        List<String> rfidList = new ArrayList<>();
//        if (warehouseProductsList != null && warehouseProductsList.size() > 0) {
//            for (ErpWarehouseProducts o : warehouseProductsList) {
//                rfidList.add(o.getRfid());
//            }
//        }
//        return rfidList;
////        if (warehouseProductsList == null || warehouseProductsList.size() == 0) {
////            return "";
////        }
////        StringBuilder resultString = new StringBuilder();
////        for (int x = 0; x < warehouseProductsList.size(); x++) {
////            if (x == warehouseProductsList.size() - 1) {
////                resultString.append(warehouseProductsList.get(x).getRfid());
////            } else {
////                resultString.append(warehouseProductsList.get(x).getRfid()).append(",");
////            }
////        }
////        return resultString.toString();
//    }

    private String getMapKey(Long warehouseId, Long productId, Long skuStockId) {
        return warehouseId + "_" + productId + "_" + (skuStockId == null ? "null" : skuStockId);
    }

    public void checkParams(Long adjustId, List<PosAdjustRfidModel> rfidList) {
        if (rfidList == null || rfidList.size() == 0) {
            throw new ApiException(PosApiErrorCode.CODE_0013.getCode(), PosApiErrorCode.CODE_0013.getMessage());
        }
        if (adjustId == null) {
            throw new ApiException(PosApiErrorCode.CODE_1014.getCode(), PosApiErrorCode.CODE_1014.getMessage());
        }
    }

    public ErpStockAdjust getAndCheckErpStockAdjust(Long adjustId) {
        ErpStockAdjust stockAdjust = this.erpStockAdjustService.getById(adjustId);
        if (stockAdjust == null) {
            throw new ApiException(PosApiErrorCode.CODE_1015.getCode(), PosApiErrorCode.CODE_1015.getMessage());
        }
        if (stockAdjust.getStatus() != ErpStockAdjustStatusEnum.WAITING_ADJUST.getCode().intValue()) {
            throw new ApiException(PosApiErrorCode.CODE_1016.getCode(), PosApiErrorCode.CODE_1016.getMessage());
        }
        return stockAdjust;
    }

    public void setStockAdjustDetailResponse(GetStockAdjustDetailResponseBody responseBody, Long adjustId, Long warehouseId) {
        StockAdjustModel adjustModel = this.erpStockAdjustService.getErpStockAdjustModel(adjustId, warehouseId);
        if (adjustModel == null) {
            throw new ApiException(ApiErrorCode.CODE_500.getCode(), "找不到对应的调节单信息： " + adjustId);
        }
        responseBody.setAdjustId(adjustId);
        responseBody.setIsCreateByCheck(adjustModel.getCheckId() != null);

        if (adjustModel.getOperator() != null) {
            responseBody.setOperator(this.takeDeliveryOperatorService.getById(adjustModel.getOperator()).getOperatorName());
        }

        if (adjustModel.getTerminalNumberId() != null) {
            responseBody.setTerminalNumber(this.takeDeliveryPosService.getById(adjustModel.getTerminalNumberId()).getTerminalNumber());
        }
        responseBody.setWarehouseSubId(adjustModel.getWarehouseSubId());
        responseBody.setWarehouseSubName(adjustModel.getWarehouseSubName());

        if (adjustModel.getStatus() == ErpStockAdjustStatusEnum.COMPLETED.getCode().intValue()) {
            if (adjustModel.getAdjustTime() != null) {
                responseBody.setAdjustTime(DateFormatUtils.format(adjustModel.getAdjustTime(), "yyyy-MM-dd HH:mm:ss"));
            }
        } else {
            if (adjustModel.getApproveTime() != null) {
                responseBody.setAdjustTime(DateFormatUtils.format(adjustModel.getApproveTime(), "yyyy-MM-dd HH:mm:ss"));
            }
        }

        List<ErpWarehouseProducts> lackRfidList = this.getLackRfidList(adjustId);
        Map<String, List<ErpWarehouseProducts>> lackRfidListMap = this.getProductRfidListMap(lackRfidList);

        List<PosStockAdjustProductModel> productModelList;
        PosStockAdjustProductModel productModel;
        if (adjustModel.getDetailModelList() != null && adjustModel.getDetailModelList().size() > 0) {
            productModelList = new ArrayList<>();
            for (StockAdjustDetailModel detailModel : adjustModel.getDetailModelList()) {
                productModel = new PosStockAdjustProductModel();
                productModel.setName(detailModel.getProductName());
                productModel.setQuantity(detailModel.getAdjustQty());
                productModel.setProductId(detailModel.getProductId());
                if (detailModel.getSkuStockId() != null) {
                    productModel.setSpec(PosCommonUtil.getSpecStringBySpData(detailModel.getSpData()));
                    productModel.setSkuStockId(detailModel.getSkuStockId());
                    if (StringUtils.isBlank(detailModel.getSkuStockPic())) {
                        productModel.setLogo(CommonUtils.getFullPath(detailModel.getProductPic()));
                    } else {
                        productModel.setLogo(CommonUtils.getFullPath(detailModel.getSkuStockPic()));
                    }
                } else {
                    productModel.setLogo(CommonUtils.getFullPath(detailModel.getProductPic()));
                }
                productModel.setRfidModelList(this.initRfidModelList(detailModel.getAdjustDetailId()));

                String key = this.getMapKey(warehouseId, detailModel.getProductId(), detailModel.getSkuStockId());
                productModel.setLackRfidModelList(this.getRfidListByModelList(lackRfidListMap.get(key)));

                productModelList.add(productModel);
            }
            responseBody.setProductModelList(productModelList);

        }
    }

    private List<PosStockAdjustRfidModel> getRfidListByModelList(List<ErpWarehouseProducts> modelList) {
        List<PosStockAdjustRfidModel> rfidList = new ArrayList<>();
        PosStockAdjustRfidModel model;
        if (modelList != null && modelList.size() > 0) {
            for (ErpWarehouseProducts o : modelList) {
                model = new PosStockAdjustRfidModel();
                model.setRfid(o.getRfid());
                model.setProductSn(o.getProductCode());
                if (o.getStockInTime() != null) {
                    model.setStockInTime(DateFormatUtils.format(o.getStockInTime(), "yyyy-MM-dd HH:mm:ss"));
                }
                rfidList.add(model);
            }
        }
        return rfidList;
    }

    private List<ErpWarehouseProducts> getLackRfidList(Long adjustId) {
        List<ErpWarehouseProducts> erpWarehouseProductsList = new ArrayList<>();
        List<ErpCheckLackAdjustRfid> checkLackAdjustRfidList = this.checkLackAdjustRfidService.list(new LambdaQueryWrapper<ErpCheckLackAdjustRfid>().eq(ErpCheckLackAdjustRfid::getStockAdjustId, adjustId));
        if (checkLackAdjustRfidList != null && checkLackAdjustRfidList.size() > 0) {
            for (ErpCheckLackAdjustRfid o : checkLackAdjustRfidList) {
                erpWarehouseProductsList.add(this.warehouseProductsService.getByRfid(o.getRfid()));
            }
        }
        return erpWarehouseProductsList;
    }

    public List<PosStockAdjustRfidModel> initRfidModelList(Long adjustDetailId) {
        List<PosStockAdjustRfidModel> modelList = new ArrayList<>();
        PosStockAdjustRfidModel model;

        ErpStockAdjustDetailRfidForm queryForm = new ErpStockAdjustDetailRfidForm();
        queryForm.setStockAdjustDetailId(adjustDetailId);
        List<ErpStockAdjustDetailRfidModel> adjustDetailRfidList = this.erpStockAdjustDetailRfidService.getModelListByQueryForm(queryForm);
        if (adjustDetailRfidList != null && adjustDetailRfidList.size() > 0) {
            for (ErpStockAdjustDetailRfidModel adjustDetailRfid : adjustDetailRfidList) {
                model = new PosStockAdjustRfidModel();
                model.setRfid(adjustDetailRfid.getRfid());
                model.setProductSn(adjustDetailRfid.getProductSn());
                model.setRemark(adjustDetailRfid.getRemark());
                model.setItemNo(adjustDetailRfid.getItemNo());
                if (adjustDetailRfid.getStockInTime() != null) {
                    model.setStockInTime(DateFormatUtils.format(adjustDetailRfid.getStockInTime(), "yyyy-MM-dd HH:mm:ss"));
                }
                modelList.add(model);
            }
        }
        return modelList;
    }

    public TableDataInfo getStockAdjustTableDataInfo(GetStockAdjustListRequestBody requestBody, Integer status, ShopTakeDeliveryOperatorModel operatorModel) {
        if (requestBody == null) {
            return null;
        }
        ErpStockAdjustForm queryForm = new ErpStockAdjustForm();
        queryForm.setPageSize(requestBody.getPageSize());
        queryForm.setCurrentPage(requestBody.getCurrentPage());
        queryForm.setStatus(status);
        queryForm.setWarehouseId(operatorModel.getWarehouseId());
        if (operatorModel.getPosType().equals(ShopTakeDeliveryPosTypeEnum.SALES_POINT.getCode())){
            ShopTakeDeliverySalespoint salesPoint = salespointService.getById(operatorModel.getSalespointId());
            if (salesPoint != null) {
                queryForm.setWarehouseSubId(salesPoint.getSubWarehouseId());
            }
        }
        this.setQueryDate(queryForm, requestBody.getDate(), status);
        if (status == ErpStockAdjustStatusEnum.WAITING_ADJUST.getCode().intValue()) {
            queryForm.setIsSortByApproveTimeDesc(true);
        } else if (status == ErpStockAdjustStatusEnum.COMPLETED.getCode().intValue()) {
            queryForm.setIsSortByTransferTimeDesc(true);
        }

        if (requestBody.getAdjustId() != null) {
            queryForm.setId(requestBody.getAdjustId());
        }
        return this.erpStockAdjustService.getErpStockAdjustModelList(queryForm);
    }

    private void setQueryDate(ErpStockAdjustForm queryForm, String dateString, Integer status) {
        try {
            Date inputDate = DateUtils.parseDate(dateString, "yyyy-MM-dd");
            if (status == ErpStockAdjustStatusEnum.WAITING_ADJUST.getCode().intValue()) {
                queryForm.setApproveBeginTime(DateUtils.truncate(inputDate, Calendar.DATE));
                queryForm.setApproveEndTime(DateUtils.ceiling(inputDate, Calendar.DATE));
            } else if (status == ErpStockAdjustStatusEnum.COMPLETED.getCode().intValue()) {
                queryForm.setAdjustBeginTime(DateUtils.truncate(inputDate, Calendar.DATE));
                queryForm.setAdjustEndTime(DateUtils.ceiling(inputDate, Calendar.DATE));
            }
        } catch (Exception ignored) {
        }
    }

    public void setStockAdjustListResponse(List<StockAdjustModel> modelList, Long total, GetStockAdjustListResponseBody responseBody) {
        List<PosStockAdjustModel> responseModelList = new ArrayList<>();
        PosStockAdjustModel responseModel;
        for (StockAdjustModel model : modelList) {
            responseModel = new PosStockAdjustModel();
            responseModel.setAdjustId(model.getAdjustId());
            responseModel.setAdjustProductNumber(model.getProductNumber());
            responseModel.setWarehouseSubName(model.getWarehouseSubName());
            if (model.getStatus() == ErpStockAdjustStatusEnum.WAITING_ADJUST.getCode().intValue()) {
                if (model.getApproveTime() != null) {
                    responseModel.setJudgeAdjustTime(DateFormatUtils.format(model.getApproveTime(), "yyyy-MM-dd HH:mm:ss"));
                }
            } else if (model.getStatus() == ErpStockAdjustStatusEnum.COMPLETED.getCode().intValue()) {
                if (model.getAdjustTime() != null) {
                    responseModel.setAdjustTime(DateFormatUtils.format(model.getAdjustTime(), "yyyy-MM-dd HH:mm:ss"));
                }
            }

            responseModelList.add(responseModel);
        }

        responseBody.setStockAdjustModelList(responseModelList);
        responseBody.setTotal(total);
    }

}
