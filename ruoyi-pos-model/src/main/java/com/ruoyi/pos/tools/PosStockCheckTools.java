package com.ruoyi.pos.tools;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.core.domain.model.ShopTakeDeliveryOperatorModel;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.erp.common.enums.ErpStockCheckDetailRfidCheckStatusEnum;
import com.ruoyi.erp.common.enums.ErpStockCheckStatusEnum;
import com.ruoyi.erp.common.enums.WarehouseProductsStatusEnum;
import com.ruoyi.model.domain.*;
import com.ruoyi.erp.form.ErpStockCheckDetailRfidForm;
import com.ruoyi.erp.form.ErpStockCheckForm;
import com.ruoyi.model.CheckModel;
import com.ruoyi.model.ErpCheckDetailModel;
import com.ruoyi.model.ErpCheckRfidModel;
import com.ruoyi.model.ErpStockCheckDetailRfidModel;
import com.ruoyi.erp.service.*;
import com.ruoyi.model.domain.*;
import com.ruoyi.model.exception.ApiException;
import com.ruoyi.model.exception.PosApiErrorCode;
import com.ruoyi.pos.model.*;
import com.ruoyi.pos.model.request.GetCheckRfidListRequestBody;
import com.ruoyi.pos.model.request.GetHandleCheckUpdateRequestBody;
import com.ruoyi.pos.model.request.GetStockCheckListRequestBody;
import com.ruoyi.pos.model.request.GetStockCheckingRfidListRequestBody;
import com.ruoyi.pos.model.response.*;
import com.ruoyi.pos.utils.PosCommonUtil;
import com.ruoyi.shop.service.IShopTakeDeliveryOperatorService;
import com.ruoyi.shop.service.IShopTakeDeliveryPosService;
import com.ruoyi.shop.utils.CommonUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang.time.DateFormatUtils;
import org.apache.commons.lang3.StringUtils;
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
public class PosStockCheckTools extends PosBaseTools {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final IErpStockCheckService erpStockCheckService;
    private final IErpStockCheckDetailService erpStockCheckDetailService;
    private final IErpStockCheckDetailRfidService erpStockCheckDetailRfidService;
    private final IErpWarehouseService erpWarehouseService;
    private final IErpWarehouseProductsService warehouseProductsService;
    private final IShopTakeDeliveryOperatorService takeDeliveryOperatorService;
    private final IShopTakeDeliveryPosService takeDeliveryPosService;
    private final IErpWarehouseSubService warehouseSubService;

    public synchronized void handleCheckEnd(ErpStockCheck stockCheck, ShopTakeDeliveryOperatorModel operatorModel) {

        // ① 将盘点单状态改为待审批
        stockCheck.setStatus(ErpStockCheckStatusEnum.WAITING_JUDGE.getCode());
        stockCheck.setCheckCompletedTime(new Date());
        stockCheck.setOperator(operatorModel.getId());
        stockCheck.setTerminalNumberId(operatorModel.getPosId());

        // ② 更新盘点单详情库存差异
        List<ErpStockCheckDetail> checkDetailList = this.erpStockCheckDetailService.list(new LambdaQueryWrapper<ErpStockCheckDetail>().eq(ErpStockCheckDetail::getStockCheckId, stockCheck.getId()));
        if (checkDetailList != null && checkDetailList.size() > 0) {
            for (ErpStockCheckDetail checkDetail : checkDetailList) {
                Integer actualQuantity = checkDetail.getActualQuantity() == null ? 0 : checkDetail.getActualQuantity();
                Integer theoryQuantity = checkDetail.getTheoryQuantity() == null ? 0 : checkDetail.getTheoryQuantity();
                Integer actualLockQuantity = checkDetail.getActualLockQuantity() == null ? 0 : checkDetail.getActualLockQuantity();
                Integer theoryLockQuantity = checkDetail.getTheoryLockQuantity() == null ? 0 : checkDetail.getTheoryLockQuantity();
                Integer actualConstituteQuantity = checkDetail.getActualConstituteQuantity() == null ? 0 : checkDetail.getActualConstituteQuantity();
                Integer theoryConstituteQuantity = checkDetail.getTheoryConstituteQuantity() == null ? 0 : checkDetail.getTheoryConstituteQuantity();
                checkDetail.setDifferentlQuantity(actualQuantity - theoryQuantity);
                checkDetail.setDifferentLockQuantity(actualLockQuantity - theoryLockQuantity);
                checkDetail.setDifferentConstituteQuantity(actualConstituteQuantity - theoryConstituteQuantity);
            }
        }

        // ③ 持久化
        this.erpStockCheckService.updateById(stockCheck);
        this.erpStockCheckDetailService.updateBatchById(checkDetailList);

    }

    public void handleCheckUpdate(GetHandleCheckUpdateRequestBody requestBody, GetHandleCheckUpdateResponseBody responseBody) {

        logger.info("~~~~~~~~~~~~~~~~~~~ PosStockCheckTools handleCheckUpdate BEGIN ~~~~~~~~~~~~~~~~~~~");
        long allBeginTime = new Date().getTime();

        // 1、校验：盘点单号
        long beginTime = new Date().getTime();
        this.validateCheckId(requestBody.getCheckId());
        long endTime = new Date().getTime();
        logger.info("校验：盘点单号耗时--------------------------------------------------------------" + (endTime - beginTime));

        // 2、校验：rfid
        beginTime = new Date().getTime();
        this.validateRfidList(responseBody, requestBody.getRfidList(), requestBody.getCheckId());
        endTime = new Date().getTime();
        logger.info("校验：rfid耗时--------------------------------------------------------------" + (endTime - beginTime));

        // 3、更新盘点状态
        beginTime = new Date().getTime();
        this.updateCheckStatus(requestBody.getCheckId(), requestBody.getRfidList());
        endTime = new Date().getTime();
        logger.info("更新盘点状态耗时--------------------------------------------------------------" + (endTime - beginTime));

        long allEndTime = new Date().getTime();
        logger.info("handleCheckUpdate 更新盘点单总耗时--------------------------------------------------------------" + (allEndTime - allBeginTime));

        logger.info("~~~~~~~~~~~~~~~~~~~ PosStockCheckTools handleCheckUpdate END ~~~~~~~~~~~~~~~~~~~");

    }

    public void validateCheckId(Long checkId) {
        if (checkId == null) {
            throw new ApiException(PosApiErrorCode.CODE_2001.getCode(), PosApiErrorCode.CODE_2001.getMessage());
        }
        ErpStockCheck stockCheck = this.erpStockCheckService.getById(checkId);
        if (stockCheck == null) {
            throw new ApiException(PosApiErrorCode.CODE_2002.getCode(), "无效的盘点单号：" + checkId);
        }
        if (stockCheck.getStatus() != ErpStockCheckStatusEnum.CHECKING.getCode().intValue()) {
            throw new ApiException(PosApiErrorCode.CODE_2010.getCode(), "盘点单不在盘点中，单号：" + checkId);
        }
    }

    public void validateRfidList(GetHandleCheckUpdateResponseBody responseBody, List<String> rfidList, Long checkId) {
        List<InvalidRfidModel> invalidRfidModelList = new ArrayList<>();

        List<ErpStockCheckDetailRfid> needCheckRfidList = this.erpStockCheckDetailRfidService.getRfidListByCheckId(checkId);
        // key:__REDACTED_SECRET__   value:checkStatus
        Map<String, Integer> needCheckRfidMap = new HashMap<>(needCheckRfidList.size());
        for (ErpStockCheckDetailRfid o : needCheckRfidList) {
            if (o == null) {
                throw new ApiException(PosApiErrorCode.CODE_2014.getCode(), PosApiErrorCode.CODE_2014.getMessage());
            }
            needCheckRfidMap.put(o.getRfid(), o.getCheckStatus());
        }

        Map<String, String> rfidMap = new HashMap<>(rfidList.size());
        for (String rfid : rfidList) {
            rfidMap.put(rfid, rfid);
        }

        List<ErpWarehouseProducts> warehouseProductsList = this.warehouseProductsService.getListByRfidList(rfidList);
        for (ErpWarehouseProducts warehouseProducts : warehouseProductsList) {
            rfidMap.remove(warehouseProducts.getRfid());
            if (needCheckRfidMap.get(warehouseProducts.getRfid()) == null) {
                // -98 rfid不在盘点单内
                invalidRfidModelList.add(new InvalidRfidModel(warehouseProducts.getRfid(), -98, ""));
            } else if (warehouseProducts.getStatus() != WarehouseProductsStatusEnum.TO_SALE.getCode().intValue()
                    && warehouseProducts.getStatus() != WarehouseProductsStatusEnum.LOCKED.getCode().intValue()
                    && warehouseProducts.getStatus() != WarehouseProductsStatusEnum.TO_OUT.getCode().intValue()
                    && warehouseProducts.getStatus() != WarehouseProductsStatusEnum.ASSEMBLED.getCode().intValue()) {
                invalidRfidModelList.add(new InvalidRfidModel(warehouseProducts.getRfid(), warehouseProducts.getStatus(), warehouseProducts.getProductCode()));
            }
        }

        if (rfidMap.size() > 0) {
            for (String rfid : rfidMap.keySet()) {
                invalidRfidModelList.add(new InvalidRfidModel(rfid, -99, ""));
            }
        }

        if (invalidRfidModelList.size() > 0) {
            responseBody.setInvalidRfidModelList(invalidRfidModelList);
            throw new ApiException(PosApiErrorCode.CODE_0010.getCode(), PosApiErrorCode.CODE_0010.getMessage());
        }

    }

    public void updateCheckStatus(Long checkId, List<String> rfidList) {
        logger.info("updateCheckStatus BEGIN ----------------------------");

        // 获取盘点 RFID LIST
        long beginTime = new Date().getTime();
        List<ErpStockCheckDetailRfid> checkDetailRfidList = this.erpStockCheckDetailRfidService.getListByCheckIdAndRfidList(checkId, rfidList, ErpStockCheckDetailRfidCheckStatusEnum.UNCHECK.getCode());
        long endTime = new Date().getTime();
        logger.info("updateCheckStatus getListByCheckIdAndRfidList time: " + (endTime - beginTime));

        // 更新：盘点状态，更新时间
        beginTime = new Date().getTime();
        if (checkDetailRfidList != null && checkDetailRfidList.size() > 0) {
            Date updateTime = new Date();
            for (ErpStockCheckDetailRfid o : checkDetailRfidList) {
                o.setCheckStatus(ErpStockCheckDetailRfidCheckStatusEnum.CHECKED.getCode());
                o.setUpdateTime(updateTime);
            }
            this.erpStockCheckDetailRfidService.updateBatchById(checkDetailRfidList);
        }
        endTime = new Date().getTime();
        logger.info("updateCheckStatus checkDetailRfidList updateBatchById time: " + (endTime - beginTime));

        beginTime = new Date().getTime();
        List<ErpStockCheckDetailRfidModel> checkedModelList = this.erpStockCheckDetailRfidService.getCheckedListByCheckId(checkId);
        endTime = new Date().getTime();
        logger.info("updateCheckStatus getCheckedListByCheckId time: " + (endTime - beginTime));

        Map<Long, Integer> saleQuantityMap;
        Map<Long, Integer> lockQuantityMap;
        Map<Long, Integer> constituteMap;
        if (checkedModelList != null && checkedModelList.size() > 0) {
            List<Long> checkDetailIdList = new ArrayList<>(checkedModelList.size());

            // 获取Map  detailId : 已盘点数
            saleQuantityMap = new HashMap<>(checkedModelList.size());
            lockQuantityMap = new HashMap<>(checkedModelList.size());
            constituteMap = new HashMap<>(checkedModelList.size());
            for (ErpStockCheckDetailRfidModel model : checkedModelList) {
                checkDetailIdList.add(model.getStockCheckDetailId());
                if (model.getWarehouseProductsStatus() == WarehouseProductsStatusEnum.TO_SALE.getCode().intValue()) {
                    this.setQuantityMap(saleQuantityMap, model);
                } else if (model.getWarehouseProductsStatus() == WarehouseProductsStatusEnum.ASSEMBLED.getCode().intValue()) {
                    this.setQuantityMap(constituteMap, model);
                } else { // 冻结（已冻结、待出货）
                    this.setQuantityMap(lockQuantityMap, model);
                }
            }

            // 更新盘点库存数
            beginTime = new Date().getTime();
            List<ErpStockCheckDetail> checkDetailList = this.erpStockCheckDetailService.listByIds(checkDetailIdList);
            endTime = new Date().getTime();
            logger.info("updateCheckStatus checkDetailList listByIds time: " + (endTime - beginTime));

            beginTime = new Date().getTime();
            Map<Long, ErpStockCheckDetail> checkDetailMap = new HashMap<>();
            for (ErpStockCheckDetail checkDetail : checkDetailList) {
                checkDetailMap.put(checkDetail.getId(), checkDetail);
            }
            endTime = new Date().getTime();
            logger.info("updateCheckStatus init checkDetailMap time: " + (endTime - beginTime));

            beginTime = new Date().getTime();
            for (ErpStockCheckDetailRfidModel model : checkedModelList) {
                ErpStockCheckDetail checkDetail = checkDetailMap.get(model.getStockCheckDetailId());
                if (checkDetail != null) {
                    if (saleQuantityMap.get(model.getStockCheckDetailId()) != null) {
                        checkDetail.setActualQuantity(saleQuantityMap.get(model.getStockCheckDetailId()));
                        checkDetail.setDifferentlQuantity(checkDetail.getActualQuantity() - checkDetail.getTheoryQuantity());
                    }
                    if (lockQuantityMap.get(model.getStockCheckDetailId()) != null) {
                        checkDetail.setActualLockQuantity(lockQuantityMap.get(model.getStockCheckDetailId()));
                        checkDetail.setDifferentLockQuantity(checkDetail.getActualLockQuantity() - checkDetail.getTheoryLockQuantity());
                    }
                    if (constituteMap.get(model.getStockCheckDetailId()) != null) {
                        checkDetail.setActualConstituteQuantity(constituteMap.get(model.getStockCheckDetailId()));
                        checkDetail.setDifferentConstituteQuantity(checkDetail.getActualConstituteQuantity() - checkDetail.getTheoryConstituteQuantity());
                    }
                    checkDetailList.add(checkDetail);
                }
            }
            endTime = new Date().getTime();
            logger.info("updateCheckStatus construct checkDetailList time: " + (endTime - beginTime));

            beginTime = new Date().getTime();
            if (checkDetailList.size() > 0) {
                this.erpStockCheckDetailService.updateBatchById(checkDetailList);
            }
            endTime = new Date().getTime();
            logger.info("updateCheckStatus update checkDetailList time: " + (endTime - beginTime));

        }

        logger.info("updateCheckStatus END ----------------------------");
    }

    private void setQuantityMap(Map<Long, Integer> quantityMap, ErpStockCheckDetailRfidModel model) {
        Integer quantity = quantityMap.get(model.getStockCheckDetailId());
        if (quantity == null) {
            quantityMap.put(model.getStockCheckDetailId(), model.getCheckedQuantity());
        } else {
            quantityMap.put(model.getStockCheckDetailId(), model.getCheckedQuantity() + quantity);
        }
    }

    public void beginCheckValidate(Long warehouseId, Long warehouseSubId) {
        // 1、校验：仓库ID是否有效
        this.validateWarehouseId(warehouseId, warehouseSubId);

        // 2、校验：仓库ID是否有盘点中的盘点单
        this.validateChecking(warehouseId, warehouseSubId);
    }

    public void validateWarehouseId(Long warehouseId, Long warehouseSubId) {
        LambdaQueryWrapper<ErpWarehouse> warehouseLqw = new LambdaQueryWrapper<>();
        warehouseLqw.eq(ErpWarehouse::getId, warehouseId);
        warehouseLqw.eq(ErpWarehouse::getStatus, 1);
        ErpWarehouse warehouse = this.erpWarehouseService.getOne(warehouseLqw);
        if (warehouse == null) {
            throw new ApiException(PosApiErrorCode.CODE_8002.getCode(), PosApiErrorCode.CODE_8002.getMessage() + "。仓库ID为：" + warehouseId);
        }

        ErpWarehouseSub warehouseSub = this.warehouseSubService.getById(warehouseSubId);
        if (warehouseSub == null) {
            throw new ApiException(PosApiErrorCode.CODE_8002.getCode(), PosApiErrorCode.CODE_8002.getMessage() + "。子仓库ID为：" + warehouseSubId);
        }
    }

    public void validateChecking(Long warehouseId, Long warehouseSubId) {
        LambdaQueryWrapper<ErpStockCheck> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ErpStockCheck::getWarehouseId, warehouseId);
        lqw.eq(ErpStockCheck::getWarehouseSubId, warehouseSubId);
        lqw.eq(ErpStockCheck::getStatus, ErpStockCheckStatusEnum.CHECKING.getCode());
        ErpStockCheck stockCheck = this.erpStockCheckService.getOne(lqw);
        if (stockCheck != null) {
            throw new ApiException(PosApiErrorCode.CODE_2018.getCode(), PosApiErrorCode.CODE_2018.getMessage() + "。仓库ID为：" + warehouseId + "，子仓库ID为：" + warehouseSubId);
        }

        lqw = new LambdaQueryWrapper<>();
        lqw.eq(ErpStockCheck::getWarehouseId, warehouseId);
        lqw.eq(ErpStockCheck::getWarehouseSubId, warehouseSubId);
        lqw.eq(ErpStockCheck::getStatus, ErpStockCheckStatusEnum.WAITING_JUDGE.getCode());
        stockCheck = this.erpStockCheckService.getOne(lqw);
        if (stockCheck != null) {
            throw new ApiException(PosApiErrorCode.CODE_2019.getCode(), PosApiErrorCode.CODE_2019.getMessage() + "。仓库ID为：" + warehouseId + "，子仓库ID为：" + warehouseSubId);
        }

    }

    public void setStockCheckDetailResponse(GetStockCheckDetailResponseBody responseBody, ErpStockCheckForm queryForm) {
        TableDataInfo tableDataInfo = this.erpStockCheckService.getErpStockCheckDetailTableDataInfo(queryForm);
        if (tableDataInfo != null) {
            if (tableDataInfo.getRows() != null && tableDataInfo.getRows().size() > 0) {
                List<PosStockCheckProductModel> responseModelList = new ArrayList<>();
                PosStockCheckProductModel responseModel;
                boolean isNeedAdd = true;
                for (ErpCheckDetailModel model : (List<ErpCheckDetailModel>) tableDataInfo.getRows()) {
                    if (isNeedAdd) {
                        responseBody.setCheckId(model.getCheckId());
                        responseBody.setCheckStatus(model.getCheckStatus());
                        responseBody.setWarehouseName(model.getWarehouseName());
                        responseBody.setWarehouseSubName(model.getWarehouseSubName());
                        if (model.getOperator() != null) {
                            responseBody.setOperator(this.takeDeliveryOperatorService.getById(model.getOperator()).getOperatorName());
                        }
                        if (model.getTerminalNumberId() != null) {
                            responseBody.setTerminalNumber(this.takeDeliveryPosService.getById(model.getTerminalNumberId()).getTerminalNumber());
                        }
                        if (model.getCheckBeginTime() != null) {
                            responseBody.setCheckBeginTime(DateFormatUtils.format(model.getCheckBeginTime(), "yyyy-MM-dd HH:mm:ss"));
                        }
                        if (model.getCheckCompletedTime() != null) {
                            responseBody.setCheckEndTime(DateFormatUtils.format(model.getCheckCompletedTime(), "yyyy-MM-dd HH:mm:ss"));
                        }
                        isNeedAdd = false;
                    }
                    responseModel = new PosStockCheckProductModel();
                    responseModel.setProductId(model.getProductId());
                    responseModel.setName(model.getProductName());

                    // 理论库存数
                    int theoryQuantity = model.getTheoryQuantity() == null ? 0 : model.getTheoryQuantity();
                    int theoryLockQuantity = model.getTheoryLockQuantity() == null ? 0 : model.getTheoryLockQuantity();
                    int theoryConstituteQuantity = model.getTheoryConstituteQuantity() == null ? 0 : model.getTheoryConstituteQuantity();
                    responseModel.setTheoryQuantity(theoryQuantity + theoryLockQuantity + theoryConstituteQuantity);

                    // 实际库存数
                    int actualQuantity = model.getActualQuantity() == null ? 0 : model.getActualQuantity();
                    int actualLockQuantity = model.getActualLockQuantity() == null ? 0 : model.getActualLockQuantity();
                    int actualConstituteQuantity = model.getActualConstituteQuantity() == null ? 0 : model.getActualConstituteQuantity();
                    responseModel.setActualQuantity(actualQuantity + actualLockQuantity + actualConstituteQuantity);

                    if (model.getSkuStockId() != null && StringUtils.isNotBlank(model.getSpData())) {
                        responseModel.setSkuStockId(model.getSkuStockId());
                        responseModel.setSpec(PosCommonUtil.getSpecStringBySpData(model.getSpData()));
                        if (StringUtils.isBlank(model.getSkuStockPic())) {
                            responseModel.setLogo(CommonUtils.getFullPath(model.getProductPic()));
                        } else {
                            responseModel.setLogo(CommonUtils.getFullPath(model.getSkuStockPic()));
                        }
                    } else {
                        responseModel.setLogo(CommonUtils.getFullPath(model.getProductPic()));
                    }
                    responseModelList.add(responseModel);
                }
                responseBody.setProductModelList(responseModelList);
                responseBody.setProductModelListTotal(tableDataInfo.getTotal());
                responseBody.setHasCheckQuantity(this.erpStockCheckService.countCheckQuantity(queryForm.getCheckId(), ErpStockCheckDetailRfidCheckStatusEnum.CHECKED.getCode()));
                responseBody.setHasNotCheckQuantity(this.erpStockCheckService.countCheckQuantity(queryForm.getCheckId(), ErpStockCheckDetailRfidCheckStatusEnum.UNCHECK.getCode()));
                responseBody.setCheckTotalQuantity(this.erpStockCheckService.countCheckQuantity(queryForm.getCheckId(), null));
            }
        }
    }

    public TableDataInfo getStockCheckingRfidTableDataInfo(GetStockCheckingRfidListRequestBody requestBody) {
        // 校验
        if (requestBody == null || requestBody.getCheckId() == null) {
            throw new ApiException(PosApiErrorCode.CODE_2001.getCode(),PosApiErrorCode.CODE_2001.getMessage());
        }
        ErpStockCheck check = this.erpStockCheckService.getById(requestBody.getCheckId());
        if (check == null) {
            throw new ApiException(PosApiErrorCode.CODE_2002.getCode(),PosApiErrorCode.CODE_2002.getMessage());
        }
        if (check.getStatus() != ErpStockCheckStatusEnum.CHECKING.getCode().intValue()) {
            throw new ApiException(PosApiErrorCode.CODE_2010.getCode(),PosApiErrorCode.CODE_2010.getMessage());
        }

        // 分页
        if (requestBody.getCurrentPage() != null && requestBody.getPageSize() != null) {
            PageHelper.startPage(requestBody.getCurrentPage(), requestBody.getPageSize());
        }

        List<ErpCheckRfidModel> erpCheckRfidModelList = this.erpStockCheckService.getCheckRfidModelList(requestBody.getCheckId(), ErpStockCheckDetailRfidCheckStatusEnum.CHECKED.getCode(), requestBody.getUpdateTIme());
        List<PosStockCheckingRfidModel> h5ModelList = new ArrayList<>();
        PosStockCheckingRfidModel h5Model;
        long total = 0;
        if (erpCheckRfidModelList != null && erpCheckRfidModelList.size() > 0) {
            for (ErpCheckRfidModel model : erpCheckRfidModelList) {
                h5Model = new PosStockCheckingRfidModel();
                h5Model.setRfid(model.getRfid());
                h5Model.setSpecId(model.getSpecId());
                h5Model.setProductId(model.getProductId());
                h5Model.setProductSn(model.getProductCode());
                if (model.getStockInTime() != null) {
                    h5Model.setStockInTime(DateFormatUtils.format(model.getStockInTime(), "yyyy-MM-dd HH:mm:ss"));
                }
                if (model.getUpdateTime() != null) {
                    h5Model.setUpdateTime(DateFormatUtils.format(model.getUpdateTime(), "yyyy-MM-dd HH:mm:ss"));
                }
                h5ModelList.add(h5Model);
            }
            total = new PageInfo(erpCheckRfidModelList).getTotal();
        }

        TableDataInfo rspData = new TableDataInfo();
        rspData.setTotal(total);
        rspData.setRows(h5ModelList);
        return rspData;
    }

    public TableDataInfo getStockCheckTableDataInfo(GetStockCheckListRequestBody requestBody, ShopTakeDeliveryOperatorModel operatorModel ) {
        if (requestBody == null) {
            return null;
        }


        ErpStockCheckForm queryForm = new ErpStockCheckForm();
        queryForm.setPageSize(requestBody.getPageSize());
        queryForm.setCurrentPage(requestBody.getCurrentPage());
        queryForm.setStatus(requestBody.getCheckStatus());
        queryForm.setIsSortByCheckTimeDesc(true);
        queryForm.setWarehouseSubId(operatorModel.getWarehouseSubId());
        return this.erpStockCheckService.getModelListByForm(queryForm);
    }

    public void setStockCheckListResponse(List<CheckModel> modelList, Long total, GetStockCheckListResponseBody responseBody) {
        List<PosStockCheckModel> responseModelList = new ArrayList<>();
        PosStockCheckModel responseModel;
        for (CheckModel model : modelList) {
            responseModel = new PosStockCheckModel();
            responseModel.setCheckStatus(model.getCheckStatus());
            responseModel.setCheckId(model.getId());
            responseModel.setWarehouseName(model.getWarehouseName());
            responseModel.setWarehouseSubName(model.getWarehouseSubName());
            if (model.getCheckTime() != null) {
                responseModel.setCheckBeginTime(DateFormatUtils.format(model.getCheckTime(), "yyyy-MM-dd HH:mm:ss"));
            }
            if (model.getCheckCompletedTime() != null) {
                responseModel.setCheckEndTime(DateFormatUtils.format(model.getCheckCompletedTime(), "yyyy-MM-dd HH:mm:ss"));
            }
            responseModelList.add(responseModel);
        }

        responseBody.setStockCheckModelList(responseModelList);
        responseBody.setTotal(total);
    }

    public void setCheckRfidListResponse(GetCheckRfidListResponseBody responseBody, GetCheckRfidListRequestBody requestBody) {
        ErpStockCheckDetailRfidForm queryForm = new ErpStockCheckDetailRfidForm();
        if (requestBody.getIsCheck() != null) {
            if (requestBody.getIsCheck()) {
                queryForm.setCheckStatus(ErpStockCheckDetailRfidCheckStatusEnum.CHECKED.getCode());
            } else {
                queryForm.setCheckStatus(ErpStockCheckDetailRfidCheckStatusEnum.UNCHECK.getCode());
            }
        }
        queryForm.setProductId(requestBody.getProductId());
        queryForm.setSkuStockId(requestBody.getSpecId());
        queryForm.setCheckId(requestBody.getCheckId());
        queryForm.setPageSize(requestBody.getPageSize());
        queryForm.setCurrentPage(requestBody.getCurrentPage());
        TableDataInfo tableDataInfo = this.erpStockCheckDetailRfidService.getTableDataInfoByCheckIdAndProductId(queryForm);

        List<PosStockCheckRfidModel> resultModelList = new ArrayList<>();
        PosStockCheckRfidModel resultModel;
        for (ErpStockCheckDetailRfidModel o : (List<ErpStockCheckDetailRfidModel>) tableDataInfo.getRows()) {
            resultModel = new PosStockCheckRfidModel();
            resultModel.setRfid(o.getRfid());
            resultModel.setProductSn(o.getProductSn());
            resultModel.setItemNo(o.getItemNo());
            if (o.getStockInTime() != null) {
                resultModel.setStockInTime(DateFormatUtils.format(o.getStockInTime(), "yyyy-MM-dd HH:mm:ss"));
            }
            resultModel.setIsCheck(o.getCheckStatus() != ErpStockCheckDetailRfidCheckStatusEnum.UNCHECK.getCode().intValue());
            resultModelList.add(resultModel);
        }

        responseBody.setRfidModelList(resultModelList);
        responseBody.setTotal(tableDataInfo.getTotal());
    }

}
