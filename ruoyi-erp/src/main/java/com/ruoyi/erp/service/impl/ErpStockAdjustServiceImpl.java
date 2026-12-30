package com.ruoyi.erp.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.ruoyi.common.annotation.DLock;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.erp.common.constant.CacheKeyConstant;
import com.ruoyi.erp.common.enums.ErpInventoryHistorySourceTypeEnum;
import com.ruoyi.erp.common.enums.ErpStockAdjustStatusEnum;
import com.ruoyi.erp.common.enums.WarehouseTypeEnum;
import com.ruoyi.model.domain.*;
import com.ruoyi.erp.form.ErpStockAdjustForm;
import com.ruoyi.erp.handler.InventoryHandler;
import com.ruoyi.erp.mapper.ErpStockAdjustMapper;
import com.ruoyi.model.SelectStockAdjustDetailModel;
import com.ruoyi.model.SelectStockAdjustModel;
import com.ruoyi.model.StockAdjustDetailModel;
import com.ruoyi.model.StockAdjustModel;
import com.ruoyi.erp.service.*;
import com.ruoyi.framework.web.service.TokenService;
import com.ruoyi.model.domain.*;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 调节单Service业务层处理
 *
 * @author ruoyi
 * @date 2021-04-14
 */
@Service
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class ErpStockAdjustServiceImpl extends ServiceImpl<ErpStockAdjustMapper, ErpStockAdjust> implements IErpStockAdjustService {

    private static final Logger log = LoggerFactory.getLogger(ErpStockAdjustServiceImpl.class);

    private final TokenService tokenService;
    private final IErpStockAdjustDetailService erpStockAdjustDetailService;
    private final IErpInventoryService inventoryService;
    private final IErpWarehouseService erpWarehouseService;
    private final InventoryHandler inventoryHandler;
    private final IErpSubInventoryService erpSubInventoryService;


    @Override
    public void addStockAdjust(StockAdjustModel stockAdjustModel, HttpServletRequest request) {
        //保存调节单
        ErpStockAdjust erpStockAdjust = new ErpStockAdjust();
        erpStockAdjust.setRemark(stockAdjustModel.getRemark());
        erpStockAdjust.setWarehouseId(stockAdjustModel.getWarehouseID());
        erpStockAdjust.setWarehouseSubId(stockAdjustModel.getWarehouseSubId());
        erpStockAdjust.setStatus(ErpStockAdjustStatusEnum.CREATED.getCode());
        erpStockAdjust.setCreator(this.tokenService.getLoginUser(request).getUser().getId());
        save(erpStockAdjust);

        if (StringUtils.isNotBlank(stockAdjustModel.getStockAdjust())) {
            //保存调节详情
            List<StockAdjustDetailModel> stockInDetailModelList = JSON.parseObject(stockAdjustModel.getStockAdjust(), new TypeReference<List<StockAdjustDetailModel>>() {
            });
            if (stockInDetailModelList != null && stockInDetailModelList.size() > 0) {
                List<ErpStockAdjustDetail> updateList=new ArrayList<>();
                for (StockAdjustDetailModel stockAdjustDetailModel : stockInDetailModelList) {
                    if (stockAdjustDetailModel.getProductId() != null) {
                        ErpStockAdjustDetail erpStockAdjustDetail = new ErpStockAdjustDetail();
                        erpStockAdjustDetail.setStockAdjustId(erpStockAdjust.getId());
                        erpStockAdjustDetail.setProductId(stockAdjustDetailModel.getProductId());
                        erpStockAdjustDetail.setSkuStockId(stockAdjustDetailModel.getSkuStockId());
                        erpStockAdjustDetail.setAdjustNumber(stockAdjustDetailModel.getAdjustQty());
                        erpStockAdjustDetail.setLockAdjustNumber(stockAdjustDetailModel.getLockAdjustNumber());
                        erpStockAdjustDetail.setConstituteAdjustNumber(stockAdjustDetailModel.getConstituteAdjustNumber());
                        erpStockAdjustDetail.setUnitId(stockAdjustDetailModel.getUnitId());
                        updateList.add(erpStockAdjustDetail);
                    }
                }
                erpStockAdjustDetailService.saveBatch(updateList);
            }
        }
    }

    @Override
    public TableDataInfo getErpStockAdjustModelList(ErpStockAdjustForm queryForm) {
        if (queryForm.getPageSize() != null && queryForm.getCurrentPage() != null) {
            PageHelper.startPage(queryForm.getCurrentPage(), queryForm.getPageSize());
        }
        TableDataInfo rspData = new TableDataInfo();
        List<StockAdjustModel> list = this.baseMapper.selectErpStockAdjustModelList(queryForm);
        rspData.setRows(list);
        rspData.setTotal(new PageInfo<>(list).getTotal());
        return rspData;
    }

    @Override
    public StockAdjustModel getErpStockAdjustModel(Long adjustId, Long warehouseId) {
        return this.baseMapper.selectErpStockAdjustModel(adjustId, warehouseId);
    }

    /**
     * 调节单审核通过
     * <p>
     * ① 状态改为：待调节
     * ② 不修改库存
     * ③ 不新增流水
     */
    @Override
    public void addStorage(StockAdjustModel stockAdjustModel, HttpServletRequest request) {
        log.info("approve stockAdjust : " + stockAdjustModel.getAdjustId());

        // 校验并获取调节单
        ErpStockAdjust erpStockAdjust = this.checkAndGetErpStockAdjust(stockAdjustModel.getAdjustId());
        ErpWarehouse warehouse = erpWarehouseService.getById(erpStockAdjust.getWarehouseId());
        if (warehouse != null) {
            erpStockAdjust.setApprover(this.tokenService.getLoginUser(request).getUser().getId());
            erpStockAdjust.setApproveTime(new Date());
            if (warehouse.getType().equals(WarehouseTypeEnum.BONDED.getCode())) {
                auditBondedAdjust(erpStockAdjust);
            } else {
                erpStockAdjust.setStatus(ErpStockAdjustStatusEnum.WAITING_ADJUST.getCode());
                super.updateById(erpStockAdjust);
            }
        }

        log.info("approve stockAdjust end...");
    }

    private void auditBondedAdjust(ErpStockAdjust erpStockAdjust) {
        //1. 校验仓库商品是否有足够调节的商品

        //2.为调节单绑定rfid，并修改rfid状态

        //3.修改库存，并出流水
        this.updateInventoryAndInsertHistory(erpStockAdjust);
        //4.更新调节单状态为已完成
        updateStockAdjust(erpStockAdjust);
    }

    private void updateStockAdjust(ErpStockAdjust erpStockAdjust) {
        erpStockAdjust.setStatus(ErpStockAdjustStatusEnum.COMPLETED.getCode());
        erpStockAdjust.setTransferTime(new Date());
        super.updateById(erpStockAdjust);
    }

    private ErpStockAdjust checkAndGetErpStockAdjust(Long adjustId) {
        if (adjustId == null) {
            throw new RuntimeException("调节单不能为空");
        }
        ErpStockAdjust erpStockAdjust = getById(adjustId);
        if (erpStockAdjust == null) {
            throw new RuntimeException("找不到调节单，调节单ID：" + adjustId);
        }
        return erpStockAdjust;
    }

    @Override
    @DLock(key = CacheKeyConstant.STOCK_LOCK)
    public synchronized void updateInventoryAndInsertHistory(ErpStockAdjust erpStockAdjust) {
        List<SelectStockAdjustDetailModel> selectStockAdjustDetailModels = erpStockAdjustDetailService.selectErpStockAdjustList(erpStockAdjust.getId());
        log.info("approve stockAdjust getDetailList : " + (selectStockAdjustDetailModels == null ? " detail list is empty" : "detail list size " + selectStockAdjustDetailModels.size()));
        if (selectStockAdjustDetailModels != null && selectStockAdjustDetailModels.size() > 0) {
            log.info("approve stockAdjust update inventory begin...");
            for (SelectStockAdjustDetailModel selectStockAdjustDetailModel : selectStockAdjustDetailModels) {
                //HL 注释的
//                ErpInventory erpInventory = getInventory(erpStockAdjust.getWarehouseId(), selectStockAdjustDetailModel.getProductId(), selectStockAdjustDetailModel.getSkuStockId());
//
//                // 1、构建库存流水
//                ErpInventoryHistory history = this.constructAdjustInventoryHistory(erpStockAdjust, selectStockAdjustDetailModel, erpInventory);
//
//                // 2、设置调节后的库存数量
//                int stockQuantity = erpInventory.getStockQuantity() == null ? 0 : erpInventory.getStockQuantity();
//                int constituteStockQuantity = erpInventory.getConstituteQuantity() == null ? 0 : erpInventory.getConstituteQuantity();
//                int adjustStockQuantity = selectStockAdjustDetailModel.getAdjustNumber() == null ? 0 : selectStockAdjustDetailModel.getAdjustNumber();
//                int adjustConstituteStockQuantity = selectStockAdjustDetailModel.getConstituteAdjustNumber() == null ? 0 : selectStockAdjustDetailModel.getConstituteAdjustNumber();
//                erpInventory.setStockQuantity(stockQuantity + adjustStockQuantity);
////                erpInventory.setConstituteQuantity(constituteStockQuantity + adjustConstituteStockQuantity);
//
//                // 3、持久化
//                erpInventoryMapper.updateById(erpInventory);
//                erpInventoryHistoryMapper.insert(history);
                inventoryHandler.updateInventoryAndCreateHistory(erpStockAdjust.getWarehouseId(), erpStockAdjust.getWarehouseSubId(), selectStockAdjustDetailModel.getProductId(),
                        selectStockAdjustDetailModel.getSkuStockId(), ErpInventoryHistorySourceTypeEnum.ADJUST_FORM.getCode(), erpStockAdjust.getId(), "",
                        selectStockAdjustDetailModel.getUnitId(), 0, selectStockAdjustDetailModel.getAdjustNumber(), 0, 0);

            }

            log.info("approve stockAdjust update inventory end...");
        }
    }

//    private ErpInventoryHistory constructAdjustInventoryHistory(ErpStockAdjust erpStockAdjust, SelectStockAdjustDetailModel selectStockAdjustDetailModel, ErpInventory erpInventory) {
//        ErpInventoryHistory erpInventoryHistory = new ErpInventoryHistory();
//        if (selectStockAdjustDetailModel.getAdjustNumber() != null && selectStockAdjustDetailModel.getAdjustNumber() != 0) {
//            int stockQuantity = erpInventory.getStockQuantity() == null ? 0 : erpInventory.getStockQuantity();
//            erpInventoryHistory.setBeforeQuantity(stockQuantity);
//        }
//        if (selectStockAdjustDetailModel.getConstituteAdjustNumber() != null && selectStockAdjustDetailModel.getConstituteAdjustNumber() != 0) {
//            int constituteStockQuantity = erpInventory.getConstituteQuantity() == null ? 0 : erpInventory.getConstituteQuantity();
//            // 设置库存套装流水
//            erpInventoryHistory.setConstituteBeforeQuantity(constituteStockQuantity);
//        }
//        erpInventoryHistory.setWarehouseId(erpStockAdjust.getWarehouseId());
//        erpInventoryHistory.setProductId(selectStockAdjustDetailModel.getProductId());
//        erpInventoryHistory.setSkuStockId(selectStockAdjustDetailModel.getSkuStockId());
//        erpInventoryHistory.setSourceType(ErpInventoryHistorySourceTypeEnum.ADJUST_FORM.getCode());
//        // 原生单号
//        erpInventoryHistory.setSourceId(erpStockAdjust.getId());
//        if (selectStockAdjustDetailModel.getAdjustNumber() != null && selectStockAdjustDetailModel.getAdjustNumber() != 0) {
//            int adjustStockQuantity = selectStockAdjustDetailModel.getAdjustNumber() == null ? 0 : selectStockAdjustDetailModel.getAdjustNumber();
//            erpInventoryHistory.setChangeQuantity(adjustStockQuantity);
//            erpInventoryHistory.setAfterQuantity(erpInventoryHistory.getBeforeQuantity() + erpInventoryHistory.getChangeQuantity());
//        }
////        if (selectStockAdjustDetailModel.getConstituteAdjustNumber() != null && selectStockAdjustDetailModel.getConstituteAdjustNumber() != 0) {
////            int adjustConstituteStockQuantity = selectStockAdjustDetailModel.getConstituteAdjustNumber() == null ? 0 : selectStockAdjustDetailModel.getConstituteAdjustNumber();
////            // 设置库存套装流水（setChangeQuantity、setAfterQuantity）
////            erpInventoryHistory.setConstituteChangeQuantity(adjustConstituteStockQuantity);
////            erpInventoryHistory.setConstituteAfterQuantity(erpInventoryHistory.getConstituteBeforeQuantity() + erpInventoryHistory.getConstituteChangeQuantity());
////        }
//
//        erpInventoryHistory.setCreateTime(new Date());
//        erpInventoryHistory.setUnitId(selectStockAdjustDetailModel.getUnitId());
//
//        return erpInventoryHistory;
//    }


    @Override
    public List<SelectStockAdjustModel> selectErpStockAdjustList(ErpStockAdjust erpStockAdjust) {
        List<SelectStockAdjustModel> selectStockAdjustModelList = baseMapper.selectErpStockAdjustList(erpStockAdjust);
        if (!selectStockAdjustModelList.isEmpty()) {
            for (SelectStockAdjustModel selectStockAdjustModel : selectStockAdjustModelList) {
                List<StockAdjustDetailModel> stockAdjustDetailModelList = new ArrayList<>();
                List<SelectStockAdjustDetailModel> selectStockAdjustDetailModels = erpStockAdjustDetailService.selectErpStockAdjustList(selectStockAdjustModel.getId());

                for (SelectStockAdjustDetailModel selectStockAdjustDetailModel : selectStockAdjustDetailModels) {
                    StockAdjustDetailModel stockAdjustDetailModel = new StockAdjustDetailModel();
                    stockAdjustDetailModel.setAdjustQty(selectStockAdjustDetailModel.getAdjustNumber());
                    stockAdjustDetailModel.setLockAdjustNumber(selectStockAdjustDetailModel.getLockAdjustNumber());
                    stockAdjustDetailModel.setConstituteAdjustNumber(selectStockAdjustDetailModel.getConstituteAdjustNumber());
                    //查询出库存信息
                    List<ErpInventory> erpInventorieList = inventoryService.getInventory(selectStockAdjustModel.getWarehouseId(), selectStockAdjustDetailModel.getProductId(), selectStockAdjustDetailModel.getSkuStockId());
                    for (ErpInventory erpInventory : erpInventorieList) {
                        if (erpInventory != null) {
                            stockAdjustDetailModel.setLockQuantity(erpInventory.getLockQuantity());
                            stockAdjustDetailModel.setStockQuantity(erpInventory.getStockQuantity());
                            stockAdjustDetailModel.setConstituteQuantity(erpInventory.getConstituteQuantity());
                        }
                    }
                    stockAdjustDetailModel.setProductId(selectStockAdjustDetailModel.getProductId());
                    stockAdjustDetailModel.setProductName(selectStockAdjustDetailModel.getProductName());
                    stockAdjustDetailModel.setProductSku(selectStockAdjustDetailModel.getProductSku());
                    stockAdjustDetailModel.setSkuStockId(selectStockAdjustDetailModel.getSkuStockId());
                    stockAdjustDetailModel.setUnitId(selectStockAdjustDetailModel.getUnitId());
                    stockAdjustDetailModel.setUnitName(selectStockAdjustDetailModel.getUnitName());
                    stockAdjustDetailModel.setAdjustDetailId(selectStockAdjustDetailModel.getId());
                    stockAdjustDetailModelList.add(stockAdjustDetailModel);
                }
                String json = JSON.toJSONString(stockAdjustDetailModelList);
                selectStockAdjustModel.setStockAdjust(json);
            }
        }
        return selectStockAdjustModelList;
    }

    //从子仓库获取库存数据
    @Override
    public List<SelectStockAdjustModel> selectErpStockAdjustListByWarehouseId(ErpStockAdjust erpStockAdjust) {
        List<SelectStockAdjustModel> selectStockAdjustModelList = baseMapper.selectErpStockAdjustList(erpStockAdjust);
        if (!selectStockAdjustModelList.isEmpty()) {
            for (SelectStockAdjustModel selectStockAdjustModel : selectStockAdjustModelList) {
                List<StockAdjustDetailModel> stockAdjustDetailModelList = new ArrayList<>();
                List<SelectStockAdjustDetailModel> selectStockAdjustDetailModels = erpStockAdjustDetailService.selectErpStockAdjustList(selectStockAdjustModel.getId());

                for (SelectStockAdjustDetailModel selectStockAdjustDetailModel : selectStockAdjustDetailModels) {
                    StockAdjustDetailModel stockAdjustDetailModel = new StockAdjustDetailModel();
                    stockAdjustDetailModel.setAdjustQty(selectStockAdjustDetailModel.getAdjustNumber());
                    stockAdjustDetailModel.setLockAdjustNumber(selectStockAdjustDetailModel.getLockAdjustNumber());
                    stockAdjustDetailModel.setConstituteAdjustNumber(selectStockAdjustDetailModel.getConstituteAdjustNumber());
                    //查询出库存信息
                    ErpSubInventory subInventory = erpSubInventoryService.getSubInventory(selectStockAdjustModel.getWarehouseId(),
                            selectStockAdjustModel.getWarehouseSubId(),
                            selectStockAdjustDetailModel.getProductId(),
                            selectStockAdjustDetailModel.getSkuStockId());
                    if (subInventory != null) {
                        stockAdjustDetailModel.setLockQuantity(subInventory.getLockQuantity());
                        stockAdjustDetailModel.setStockQuantity(subInventory.getStockQuantity());
                        stockAdjustDetailModel.setConstituteQuantity(subInventory.getConstituteQuantity());
                    }
                    /*List<ErpInventory> erpInventorieList = erpInventoryMapper.getInventory(selectStockAdjustModel.getWarehouseId(), selectStockAdjustDetailModel.getProductId(), selectStockAdjustDetailModel.getSkuStockId());
                    for (ErpInventory erpInventory : erpInventorieList) {
                        if (erpInventory != null) {
                            stockAdjustDetailModel.setLockQuantity(erpInventory.getLockQuantity());
                            stockAdjustDetailModel.setStockQuantity(erpInventory.getStockQuantity());
                            stockAdjustDetailModel.setConstituteQuantity(erpInventory.getConstituteQuantity());
                        }
                    }*/
                    stockAdjustDetailModel.setProductId(selectStockAdjustDetailModel.getProductId());
                    stockAdjustDetailModel.setProductName(selectStockAdjustDetailModel.getProductName());
                    stockAdjustDetailModel.setProductSku(selectStockAdjustDetailModel.getProductSku());
                    stockAdjustDetailModel.setSkuStockId(selectStockAdjustDetailModel.getSkuStockId());
                    stockAdjustDetailModel.setUnitId(selectStockAdjustDetailModel.getUnitId());
                    stockAdjustDetailModel.setUnitName(selectStockAdjustDetailModel.getUnitName());
                    stockAdjustDetailModel.setAdjustDetailId(selectStockAdjustDetailModel.getId());
                    stockAdjustDetailModelList.add(stockAdjustDetailModel);
                }
                String json = JSON.toJSONString(stockAdjustDetailModelList);
                selectStockAdjustModel.setStockAdjust(json);
            }
        }
        return selectStockAdjustModelList;
    }


    @Override
    public void updateByStockAdjust(StockAdjustModel stockAdjustModel, HttpServletRequest request) {

        // 保存调节单
        ErpStockAdjust erpStockAdjust = this.checkAndGetErpStockAdjust(stockAdjustModel.getAdjustId());
        erpStockAdjust.setRemark(stockAdjustModel.getRemark());
        erpStockAdjust.setWarehouseId(stockAdjustModel.getWarehouseID());
        erpStockAdjust.setWarehouseSubId(stockAdjustModel.getWarehouseSubId());

        super.updateById(erpStockAdjust);

        if (StringUtils.isNotBlank(stockAdjustModel.getStockAdjust())) {
            // 保存调节详情
            List<StockAdjustDetailModel> stockInDetailModelList = JSON.parseObject(stockAdjustModel.getStockAdjust(), new TypeReference<List<StockAdjustDetailModel>>() {
            });
            erpStockAdjustDetailService.deleteByAdjustId(stockAdjustModel.getAdjustId());
            List<ErpStockAdjustDetail> updateList=new ArrayList<>();
            if (!stockInDetailModelList.isEmpty()) {
                for (StockAdjustDetailModel stockAdjustDetailModel : stockInDetailModelList) {
                    if (stockAdjustDetailModel.getProductId() != null) {
                        ErpStockAdjustDetail erpStockAdjustDetail = new ErpStockAdjustDetail();
                        erpStockAdjustDetail.setStockAdjustId(erpStockAdjust.getId());
                        erpStockAdjustDetail.setProductId(stockAdjustDetailModel.getProductId());
                        erpStockAdjustDetail.setSkuStockId(stockAdjustDetailModel.getSkuStockId());
                        erpStockAdjustDetail.setAdjustNumber(stockAdjustDetailModel.getAdjustQty());
                        erpStockAdjustDetail.setLockAdjustNumber(stockAdjustDetailModel.getLockAdjustNumber());
                        erpStockAdjustDetail.setUnitId(stockAdjustDetailModel.getUnitId());
                        updateList.add(erpStockAdjustDetail);
                    }
                }
                erpStockAdjustDetailService.saveBatch(updateList);
            }
        }
    }

//    private ErpInventory getInventory(Long warehouseId, Long productId, Long skuStockId) {
//        LambdaQueryWrapper<ErpInventory> lqw = new LambdaQueryWrapper<>();
//        lqw.eq(ErpInventory::getWarehouseId, warehouseId);
//        lqw.eq(ErpInventory::getProductId, productId);
//        if (skuStockId == null) {
//            lqw.isNull(ErpInventory::getSkuStockId);
//        } else {
//            lqw.eq(ErpInventory::getSkuStockId, skuStockId);
//        }
//        return erpInventoryMapper.selectOne(lqw);
//    }

}
