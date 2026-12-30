package com.ruoyi.pos.tools;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.core.domain.model.ShopTakeDeliveryOperatorModel;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.erp.common.enums.ShopTakeDeliveryPosTypeEnum;
import com.ruoyi.erp.common.enums.StockTransferStatusEnum;
import com.ruoyi.erp.common.enums.WarehouseProductTypeEnum;
import com.ruoyi.erp.common.enums.WarehouseProductsStatusEnum;
import com.ruoyi.model.domain.*;
import com.ruoyi.erp.form.ErpStockTransferFrom;
import com.ruoyi.model.StockTransferPosModel;
import com.ruoyi.model.StockTransferProductModel;
import com.ruoyi.model.StockTransferRfidModel;
import com.ruoyi.erp.service.IErpStockTransferDetailRfidService;
import com.ruoyi.erp.service.IErpStockTransferDetailService;
import com.ruoyi.erp.service.IErpStockTransferService;
import com.ruoyi.erp.service.IErpWarehouseProductsService;
import com.ruoyi.erp.util.ErpCommonUtil;
import com.ruoyi.model.domain.ErpStockTransfer;
import com.ruoyi.model.domain.ErpStockTransferDetail;
import com.ruoyi.model.domain.ErpStockTransferDetailRfid;
import com.ruoyi.model.domain.ErpWarehouseProducts;
import com.ruoyi.model.exception.ApiException;
import com.ruoyi.model.exception.PosApiErrorCode;
import com.ruoyi.pos.model.*;
import com.ruoyi.pos.model.request.GetTransferDetailRequestBody;
import com.ruoyi.pos.model.request.GetTransferListRequestBody;
import com.ruoyi.pos.model.request.ToTransferRequestBody;
import com.ruoyi.pos.model.response.GetTransferDetailResponseBody;
import com.ruoyi.pos.model.response.ToTransferResponseBody;
import com.ruoyi.shop.utils.CommonUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Component
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class PosTransferTools extends PosBaseTools {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final IErpStockTransferService erpStockTransferService;

    private final IErpStockTransferDetailService erpStockTransferDetailService;

    private final IErpWarehouseProductsService erpWarehouseProductsService;

    private final IErpStockTransferDetailRfidService erpStockTransferDetailRfidService;

    public TableDataInfo query(GetTransferListRequestBody requestBody, Integer status, ShopTakeDeliveryOperatorModel operatorModel) {
        if (requestBody == null) {
            return null;
        }
        ErpStockTransferFrom queryForm = new ErpStockTransferFrom();
        queryForm.setCurrentPage(requestBody.getCurrentPage());
        queryForm.setPageSize(requestBody.getPageSize());
        queryForm.setStatus(status);
        queryForm.setTransferId(requestBody.getId());
        queryForm.setWarehouseId(operatorModel.getWarehouseId());
        if (operatorModel.getPosType().equals(ShopTakeDeliveryPosTypeEnum.SALES_POINT.getCode())) {
            queryForm.setWarehouseSubId(operatorModel.getWarehouseSubId());
        }
        if (status.equals(StockTransferStatusEnum.APPROVED.getCode())) {
            queryForm.setSortByApproveTime(true);
        } else {
            queryForm.setSortByTransferTime(true);
        }
        return erpStockTransferService.getList(queryForm);
    }

    @Transactional(rollbackFor = RuntimeException.class)
    public synchronized void doTransfer(ToTransferRequestBody requestBody, ToTransferResponseBody responseBody, ShopTakeDeliveryOperatorModel operatorModel) {
        logger.info("~~~~~~~~~~~~~~~~~~~ PosTransferTools doTransfer BEGIN ~~~~~~~~~~~~~~~~~~~");
        try {
            // 1.校验数据合法性
            checkParams(requestBody);

            // 2.获取调拨单
            ErpStockTransfer stockTransfer = getTransfer(requestBody.getId());

            // 3.根据RFID列表组装 商品 - RFIDList Map
            Map<String, List<String>> productRfidListMap = buildProductRfidListMap(requestBody.getRfidList(), responseBody);

            // 4.校验上送标签数量是否与调拨数量对等
            List<ErpStockTransferDetail> transferDetailList = checkQuantity(stockTransfer, productRfidListMap);

            // 5.保存调拨单对应的商品RFID
            saveTransferDetailRfid(stockTransfer, productRfidListMap, transferDetailList);

            // 6.更新库存生成流水
            erpStockTransferService.updateInventory(stockTransfer, transferDetailList, operatorModel);

            // 7.更新商品rfid明细表的仓库
            updateProductRfidWarehouse(stockTransfer.getToWarehouseId(), stockTransfer.getToWarehouseSubId(), requestBody.getRfidList());

            responseBody.setResult(true);
            responseBody.setMessage("调拨成功");

        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));

            throw e;
        }catch (RuntimeException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            responseBody.setResult(false);
            responseBody.setMessage(e.getMessage());

            throw e;
        } finally {
            logger.info("~~~~~~~~~~~~~~~~~~~ PosTransferTools doTransfer END ~~~~~~~~~~~~~~~~~~~");
        }
    }

    public void getTransferDetail(GetTransferDetailRequestBody requestBody, GetTransferDetailResponseBody responseBody) {
        ErpStockTransfer stockTransfer = erpStockTransferService.getById(requestBody.getId());
        if (stockTransfer == null) {
            throw new ApiException(PosApiErrorCode.CODE_7011.getCode(), PosApiErrorCode.CODE_7011.getMessage());
        }
        buildTransferDetail(stockTransfer, responseBody);
    }

    private void checkParams(ToTransferRequestBody requestBody) {
        if (requestBody.getRfidList() == null || requestBody.getRfidList().length == 0) {
            throw new ApiException(PosApiErrorCode.CODE_7012.getCode(), PosApiErrorCode.CODE_7012.getMessage());
        }
        if (requestBody.getId() == null) {
            throw new ApiException(PosApiErrorCode.CODE_7014.getCode(), PosApiErrorCode.CODE_7014.getMessage());
        }
    }

    private ErpStockTransfer getTransfer(Long id) {
        ErpStockTransfer stockTransfer = erpStockTransferService.getById(id);
        if (stockTransfer == null) {
            throw new ApiException(PosApiErrorCode.CODE_7011.getCode(), PosApiErrorCode.CODE_7011.getMessage());
        }
        if (!stockTransfer.getStatus().equals(StockTransferStatusEnum.APPROVED.getCode())) {
            throw new ApiException(PosApiErrorCode.CODE_7015.getCode(), PosApiErrorCode.CODE_7015.getMessage());
        }
        return stockTransfer;
    }

    private Map<String, List<String>> buildProductRfidListMap(String[] rfidList, ToTransferResponseBody responseBody) {
        List<ErpWarehouseProducts> warehouseProducts = erpWarehouseProductsService.getListByRfidList(Arrays.asList(rfidList));
        Map<String, List<String>> productRfidListMap = new HashMap<>(warehouseProducts.size());

        List<InvalidRfidModel> invalidRfidModelList = new ArrayList<>();
        for (ErpWarehouseProducts w : warehouseProducts) {
            if (!w.getStatus().equals(WarehouseProductsStatusEnum.TO_SALE.getCode())) {
//                throw new ApiException(PosApiErrorCode.CODE_7016.getCode(), PosApiErrorCode.CODE_7016.getMessage());
                logger.info(w.getRfid() + " doTransfer  " + PosApiErrorCode.CODE_7016.getCode() + " " + PosApiErrorCode.CODE_7016.getMessage());
                invalidRfidModelList.add(new InvalidRfidModel(w.getRfid(), w.getStatus(), w.getProductCode()));
                continue;
            }
            if (!w.getWarehouseProductType().equals(WarehouseProductTypeEnum.COMMON.getCode())) {
//                throw new ApiException(PosApiErrorCode.CODE_7017.getCode(), PosApiErrorCode.CODE_7017.getMessage());
                logger.info(w.getRfid() + " doTransfer " + PosApiErrorCode.CODE_7017.getCode() + " " + PosApiErrorCode.CODE_7017.getMessage());
                invalidRfidModelList.add(new InvalidRfidModel(w.getRfid(),-97, w.getProductCode()));
                continue;
            }
            String key = this.getMapKey(w.getWarehouseId(), w.getProductId(), w.getSkuStockId());
            if (productRfidListMap.containsKey(key)) {
                List<String> currentRfidList = productRfidListMap.get(key);
                currentRfidList.add(w.getRfid());
                productRfidListMap.put(key, currentRfidList);
            } else {
                List<String> initRfidList = new ArrayList<>();
                initRfidList.add(w.getRfid());
                productRfidListMap.put(key, initRfidList);
            }
        }
        if (!invalidRfidModelList.isEmpty()) {
            responseBody.setInvalidRfidModelList(invalidRfidModelList);
            throw new ApiException(PosApiErrorCode.CODE_0010.getCode(), PosApiErrorCode.CODE_0010.getMessage());
        }
        return productRfidListMap;
    }

    private List<ErpStockTransferDetail> checkQuantity(ErpStockTransfer stockTransfer, Map<String, List<String>> productRfidListMap) {
        List<ErpStockTransferDetail> transferDetailList = erpStockTransferDetailService.list(new LambdaQueryWrapper<ErpStockTransferDetail>().eq(ErpStockTransferDetail::getStockTransferId, stockTransfer.getId()));
        for (ErpStockTransferDetail transferDetail : transferDetailList) {
            String key = getMapKey(stockTransfer.getFromWarehouseId(), transferDetail.getProductId(), transferDetail.getSkuStockId());
            if (productRfidListMap.get(key) == null) {
                throw new ApiException(PosApiErrorCode.CODE_7018.getCode(), PosApiErrorCode.CODE_7018.getMessage());
            }
            int posAdjustNumber = productRfidListMap.get(key).size();
            if (posAdjustNumber != Math.abs(transferDetail.getTransferNumber())) {
                throw new RuntimeException("调拨数量不正确"
                        + "。调出仓库ID：" + stockTransfer.getFromWarehouseId()
                        + "，商品ID：" + transferDetail.getProductId()
                        + "，规格ID：" + transferDetail.getSkuStockId()
                        + "。调拨数量：" + transferDetail.getTransferNumber()
                        + "。该商品上送RFID数为：" + posAdjustNumber);
            }
        }
        return transferDetailList;
    }

    private void saveTransferDetailRfid(ErpStockTransfer stockTransfer, Map<String, List<String>> productRfidListMap, List<ErpStockTransferDetail> transferDetailList) {
        for (ErpStockTransferDetail transferDetail : transferDetailList) {
            String key = getMapKey(stockTransfer.getFromWarehouseId(), transferDetail.getProductId(), transferDetail.getSkuStockId());
            List<String> rfidList = productRfidListMap.get(key);
            for (String rfid : rfidList) {
                ErpStockTransferDetailRfid transferDetailRfid = erpStockTransferDetailRfidService.getOne(new LambdaQueryWrapper<ErpStockTransferDetailRfid>()
                        .eq(ErpStockTransferDetailRfid::getStockTransferDetailId, transferDetail.getId())
                        .eq(ErpStockTransferDetailRfid::getRfid, rfid));
                if (transferDetailRfid == null) {
                    ErpStockTransferDetailRfid detailRfid = new ErpStockTransferDetailRfid();
                    detailRfid.setStockTransferDetailId(transferDetail.getId());
                    detailRfid.setRfid(rfid);
                    erpStockTransferDetailRfidService.save(detailRfid);
                }
            }
        }
    }

    private void updateProductRfidWarehouse(Long toWarehouseId, Long toWarehouseSubId, String[] rfidList) {
        for (String rfid : Arrays.asList(rfidList)) {
//            erpWarehouseProductsService.updateProductWarehouse(toWarehouseId, rfid);
            erpWarehouseProductsService.updateProductWarehouseSub(toWarehouseId, toWarehouseSubId, rfid);
        }
    }

    private String getMapKey(Long warehouseId, Long productId, Long skuStockId) {
        return warehouseId + "_" + productId + "_" + (skuStockId == null ? "null" : skuStockId);
    }

    public List<PosTransferModel> buildTransferModelList(List<StockTransferPosModel> modelList) {
        List<PosTransferModel> transferModelList = new ArrayList<>();
        for (StockTransferPosModel transfer : modelList) {
            PosTransferModel transferModel = new PosTransferModel();
            transferModel.setId(transfer.getId());
            transferModel.setApproveTime(transfer.getApproveTime());
            transferModel.setFromWarehouse(transfer.getFromWarehouse());
            transferModel.setFromSubWarehouse(transfer.getFromWarehouseSub());
            transferModel.setToSubWarehouse(transfer.getToWarehouseSub());
            transferModel.setToWarehouse(transfer.getToWarehouse());
            transferModel.setAmount(transfer.getAmount());
            transferModelList.add(transferModel);
        }
        return transferModelList;
    }

    public List<PosTransferSuccessModel> buildTransferSuccessList(List<StockTransferPosModel> modelList) {
        List<PosTransferSuccessModel> transferSuccessModelList = new ArrayList<>();
        for (StockTransferPosModel transferPosModel : modelList) {
            PosTransferSuccessModel transferSuccessModel = new PosTransferSuccessModel();
            transferSuccessModel.setId(transferPosModel.getId());
            transferSuccessModel.setTransferTime(transferPosModel.getCompleteTime());
            transferSuccessModel.setFromWarehouse(transferPosModel.getFromWarehouse());
            transferSuccessModel.setFromSubWarehouse(transferPosModel.getFromWarehouseSub());
            transferSuccessModel.setToSubWarehouse(transferPosModel.getToWarehouseSub());
            transferSuccessModel.setToWarehouse(transferPosModel.getToWarehouse());
            transferSuccessModel.setAmount(transferPosModel.getAmount());
            transferSuccessModelList.add(transferSuccessModel);
        }
        return transferSuccessModelList;
    }

    private void buildTransferDetail(ErpStockTransfer stockTransfer, GetTransferDetailResponseBody responseBody) {
        StockTransferPosModel transferPosModel = erpStockTransferService.getTransferModel(stockTransfer.getId());
        List<StockTransferProductModel> transferProductModelList = erpStockTransferService.getTransferProductList(stockTransfer.getId());
        responseBody.setId(stockTransfer.getId());
        responseBody.setTransferTime(transferPosModel.getCompleteTime());
        StockTransferStatusEnum statusEnum = StockTransferStatusEnum.convert(stockTransfer.getStatus());
        if(statusEnum != null){
            responseBody.setStatus(statusEnum.getInfo());
        }
        responseBody.setAmount(transferPosModel.getAmount());
        responseBody.setFromWarehouse(transferPosModel.getFromWarehouse());
        responseBody.setToWarehouse(transferPosModel.getToWarehouse());
        responseBody.setTerminalNumber(transferPosModel.getTerminalNumber());
        responseBody.setOperator(transferPosModel.getOperator());
        responseBody.setToWarehouseId(stockTransfer.getToWarehouseId());
        responseBody.setToSubWarehouseId(stockTransfer.getToWarehouseSubId());
        responseBody.setFromSubWarehouseId(stockTransfer.getFromWarehouseSubId());
        responseBody.setFromSubWarehouse(transferPosModel.getFromWarehouseSub());
        responseBody.setToSubWarehouse(transferPosModel.getToWarehouseSub());
        List<PosTransferProductModel> posTransferProductModelList = new ArrayList<>();
        for (StockTransferProductModel transferProductModel : transferProductModelList) {
            PosTransferProductModel posTransferProductModel = new PosTransferProductModel();
            posTransferProductModel.setAmount(transferProductModel.getAmount());
            posTransferProductModel.setProductId(transferProductModel.getProductId());
            posTransferProductModel.setName(transferProductModel.getName());
            posTransferProductModel.setLogo(CommonUtils.getFullPath(transferProductModel.getLogo()));
            posTransferProductModel.setSpecId(transferProductModel.getSpecId() == null ? 0 : transferProductModel.getSpecId());
            posTransferProductModel.setSku(ErpCommonUtil.getSpecStringBySpData(transferProductModel.getSku()));
            List<PosTransferRfidModel> posTransferRfidModels = new ArrayList<>();
            for (StockTransferRfidModel transferRfidModel : transferProductModel.getTransferRfidModelList()) {
                PosTransferRfidModel posTransferRfidModel = new PosTransferRfidModel();
                posTransferRfidModel.setRfid(transferRfidModel.getRfid());
                posTransferRfidModel.setProductSn(transferRfidModel.getProductSn());
                posTransferRfidModel.setEntryTime(transferRfidModel.getEntryTime());
                posTransferRfidModel.setItemNo(transferRfidModel.getItemNo());
                posTransferRfidModels.add(posTransferRfidModel);
            }
            posTransferProductModel.setTransferRfidModelList(posTransferRfidModels);
            posTransferProductModelList.add(posTransferProductModel);
        }
        responseBody.setTransferProductList(posTransferProductModelList);
    }

}
