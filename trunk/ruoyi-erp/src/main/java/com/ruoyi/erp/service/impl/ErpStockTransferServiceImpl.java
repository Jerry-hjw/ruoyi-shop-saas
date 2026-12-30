package com.ruoyi.erp.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.ruoyi.common.annotation.DLock;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.domain.model.ShopTakeDeliveryOperatorModel;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.erp.common.constant.CacheKeyConstant;
import com.ruoyi.erp.common.enums.ErpInventoryHistorySourceTypeEnum;
import com.ruoyi.erp.common.enums.StockTransferStatusEnum;
import com.ruoyi.erp.common.enums.WarehouseTypeEnum;
import com.ruoyi.model.domain.*;
import com.ruoyi.erp.form.ErpStockTransferFrom;
import com.ruoyi.erp.handler.InventoryHandler;
import com.ruoyi.erp.handler.SubInventoryHandler;
import com.ruoyi.erp.mapper.ErpStockTransferMapper;
import com.ruoyi.model.ErpStockTransferDetailModel;
import com.ruoyi.model.ErpStockTransferModel;
import com.ruoyi.model.StockTransferPosModel;
import com.ruoyi.model.StockTransferProductModel;
import com.ruoyi.erp.service.IErpStockTransferDetailService;
import com.ruoyi.erp.service.IErpStockTransferService;
import com.ruoyi.erp.service.IErpSubInventoryService;
import com.ruoyi.erp.service.IErpWarehouseService;
import com.ruoyi.model.domain.*;
import com.ruoyi.system.service.ISysUserService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * 调拨单Service业务层处理
 *
 * @author ruoyi
 * @date 2021-04-14
 */
@Service
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class ErpStockTransferServiceImpl extends ServiceImpl<ErpStockTransferMapper, ErpStockTransfer>
        implements IErpStockTransferService {

    private static final Logger log = LoggerFactory.getLogger(ErpStockTransferServiceImpl.class);
    private final IErpWarehouseService erpWarehouseServiceImpl;
    private final IErpSubInventoryService erpSubInventoryService;
    private final IErpStockTransferDetailService erpStockTransferDetailService;
    private final ISysUserService userService;
    @Autowired
    private final InventoryHandler inventoryHandler;
    @Autowired
    private final SubInventoryHandler subInventoryHandler;

    @Override
    public synchronized Map<String, String> approveTransfer(Long id, Integer status, Long userId, String rejectReason) {

        Map<String, String> respMap = new HashMap<>();
        respMap.put("status", "success");//

        ErpStockTransfer erpStockTransfer = baseMapper.selectById(id);
        if (erpStockTransfer == null || erpStockTransfer.getStatus() != 0) {

            log.info("aprove stockTransfer status is not pending for approve ");
            respMap.put("status", "falied");
            respMap.put("msg", "调拔单状态不是待审批");
            return respMap;
        }
        log.info("aprove stockTransfer begin " + erpStockTransfer);

        if (WarehouseTypeEnum.BONDED.getCode().equals(
                erpWarehouseServiceImpl.getWarehouseType(erpStockTransfer.getFromWarehouseId()))) {
            throw new RuntimeException("保税仓不能进行调拨操作");
        }


        erpStockTransfer.setApprover(userId);
        erpStockTransfer.setApproveTime(new Date());
//		erpStockTransfer.setTransferTime(new Date());
        boolean updateResult;
        if (status == 2) {// reject
            erpStockTransfer.setStatus(StockTransferStatusEnum.REJECTED.getCode());//set status = 拒绝
            erpStockTransfer.setRejectReason(rejectReason);
//            updateResult = updateById(erpStockTransfer);
//            if (!updateResult) {
//                respMap.put("status", "falied");
//                respMap.put("msg", "审批失败");
//            }
            log.info("aprove stockTransfer reject ");
        }else{
            //更新状态为己审批
            erpStockTransfer.setStatus(StockTransferStatusEnum.APPROVED.getCode());//set status = 己审批
        }

        updateResult = updateById(erpStockTransfer);
        if (!updateResult) {
            respMap.put("status", "falied");
            respMap.put("msg", "审批失败");
        }

        // approved flow
		/*LambdaQueryWrapper<ErpStockTransferDetail> detailWrapper = new LambdaQueryWrapper<ErpStockTransferDetail>();
		detailWrapper.eq(ErpStockTransferDetail::getStockTransferId, id);
		List<ErpStockTransferDetail> detailList = erpStockTransferDetailMapper.selectList(detailWrapper);
		
		if (!CollectionUtils.isEmpty(detailList)) {
			LambdaQueryWrapper<ErpInventory> inventoryWrapper = null;
			LambdaQueryWrapper<ErpInventory> toInventoryWrapper = null;
			ErpInventory fromWarehouseInventory = null;
			ErpInventory toWarehouseInventory = null;
			List<ErpInventory> listInventory = new ArrayList<ErpInventory>();
			
			for (ErpStockTransferDetail stockTransferDetail : detailList) {
				inventoryWrapper = new LambdaQueryWrapper<>();
				
				inventoryWrapper.eq(ErpInventory::getWarehouseId, erpStockTransfer.getFromWarehouseId());
				inventoryWrapper.eq(ErpInventory::getProductId, stockTransferDetail.getProductId());
				if (stockTransferDetail.getUnitId() != null) {
					inventoryWrapper.eq(ErpInventory::getUnitId, stockTransferDetail.getUnitId());
				} else {
					inventoryWrapper.isNull(ErpInventory::getUnitId);
				}
				if (stockTransferDetail.getSkuStockId() != null) {
					inventoryWrapper.eq(ErpInventory::getSkuStockId, stockTransferDetail.getSkuStockId());
				} else {
					inventoryWrapper.isNull(ErpInventory::getSkuStockId);
				}
				
				fromWarehouseInventory = erpInventoryMapper.selectOne(inventoryWrapper);
				log.info("aprove stockTransfer fromInventory updateBefore : " + fromWarehouseInventory.toString());
				//检查源仓库商品库存数
				if (fromWarehouseInventory == null || 
						fromWarehouseInventory.getStockQuantity().intValue() < stockTransferDetail.getTransferNumber()) {
					respMap.put("status", "falied");
					respMap.put("productId", String.valueOf(stockTransferDetail.getProductId()));
					respMap.put("msg", "审批失败，商品库存不足");
					log.info("aprove stockTransfer fromInventory not enough  ");
					return respMap;
				}
				
				//源仓库库存减去调拔数
				fromWarehouseInventory.setStockQuantity(
						fromWarehouseInventory.getStockQuantity() - stockTransferDetail.getTransferNumber());
				
				//更新源仓库库存
				log.info("aprove stockTransfer fromInventory updateAfter: " + fromWarehouseInventory.toString());
				erpInventoryMapper.updateById(fromWarehouseInventory);
				
				//新增源仓库库存流水
				insertInventoryHistory(erpStockTransfer.getFromWarehouseId(), 
						erpStockTransfer.getId(), 
						fromWarehouseInventory.getStockQuantity() + stockTransferDetail.getTransferNumber(),
						fromWarehouseInventory.getStockQuantity(), 
						stockTransferDetail);
				
				
				
				//更新目标仓库
				toInventoryWrapper = new LambdaQueryWrapper<>();
				
				toInventoryWrapper.eq(ErpInventory::getWarehouseId, erpStockTransfer.getToWarehouseId());
				toInventoryWrapper.eq(ErpInventory::getProductId, stockTransferDetail.getProductId());
				if (stockTransferDetail.getSkuStockId() != null) {
					toInventoryWrapper.eq(ErpInventory::getSkuStockId, stockTransferDetail.getSkuStockId());
				} else {
					toInventoryWrapper.isNull(ErpInventory::getSkuStockId);
				}
//				if (stockTransferDetail.getUnitId() != null) {
//					toInventoryWrapper.eq(ErpInventory::getUnitId, stockTransferDetail.getUnitId());
//				} else {
//					toInventoryWrapper.isNull(ErpInventory::getUnitId);
//				}
				
				toWarehouseInventory = erpInventoryMapper.selectOne(toInventoryWrapper);
				//增加目标仓库库存数
				if (toWarehouseInventory == null) {
					toWarehouseInventory = new ErpInventory();
					toWarehouseInventory.setWarehouseId(erpStockTransfer.getToWarehouseId());
					toWarehouseInventory.setProductId(stockTransferDetail.getProductId());
					toWarehouseInventory.setSkuStockId(stockTransferDetail.getSkuStockId());
					toWarehouseInventory.setUnitId(stockTransferDetail.getUnitId());
					toWarehouseInventory.setStockQuantity(stockTransferDetail.getTransferNumber());
					toWarehouseInventory.setLastCheckQuantity(0);
					toWarehouseInventory.setLockQuantity(0);
					toWarehouseInventory.setProductType(fromWarehouseInventory.getProductType());
					toWarehouseInventory.setUnitCost(fromWarehouseInventory.getUnitCost());
					log.info("aprove stockTransfer toInventory update : " + toWarehouseInventory.toString());
					erpInventoryMapper.insert(toWarehouseInventory);
				} else {
					log.info("aprove stockTransfer toInventory updateBefore : " + toWarehouseInventory.toString());
                    //计算移动平均
					BigDecimal stockQuantity = BigDecimal.valueOf(toWarehouseInventory.getStockQuantity() != null ? toWarehouseInventory.getStockQuantity() : 0);
					BigDecimal lockQuantity = BigDecimal.valueOf(toWarehouseInventory.getLockQuantity() != null ? toWarehouseInventory.getLockQuantity() : 0);
					BigDecimal oldUnitCost = toWarehouseInventory.getUnitCost() != null ? toWarehouseInventory.getUnitCost() : BigDecimal.ZERO;
					BigDecimal inNumber = BigDecimal.valueOf(stockTransferDetail.getTransferNumber()!= null ? stockTransferDetail.getTransferNumber() : 0);
					BigDecimal inPrice = fromWarehouseInventory.getUnitCost() != null ? fromWarehouseInventory.getUnitCost(): BigDecimal.ZERO;
					BigDecimal unitCost =(stockQuantity.add(lockQuantity).multiply(oldUnitCost)).add(inNumber.multiply(inPrice))
												.divide(stockQuantity.add(lockQuantity).add(inNumber), 2, RoundingMode.HALF_UP);
					
					toWarehouseInventory.setUnitCost(unitCost);
					
					toWarehouseInventory.setStockQuantity(
							toWarehouseInventory.getStockQuantity().intValue() + stockTransferDetail.getTransferNumber());
					
					log.info("aprove stockTransfer toInventory updateAfter : " + toWarehouseInventory.toString());
					erpInventoryMapper.updateById(toWarehouseInventory);
				}
				
				
				//新增目标仓库入库流水
				insertInventoryHistory(erpStockTransfer.getToWarehouseId(), 
						erpStockTransfer.getId(), 
						toWarehouseInventory.getStockQuantity() - stockTransferDetail.getTransferNumber(),
						toWarehouseInventory.getStockQuantity(), 
						stockTransferDetail);
				
				listInventory.add(toWarehouseInventory);
			}
			
			// 商品移动平均价高于售价时，将商品状态设为下架
//	        stockInService.setProductStatusDown(listInventory);

			erpStockTransfer.setStatus(1);//set status = 己审批
			
			//更新状态为己审批
			updateResult = erpStockTransferMapper.updateById(erpStockTransfer);
			if (updateResult < 1) {
				respMap.put("status", "falied");
				respMap.put("msg", "审批失败");
				return respMap;
			}
		}*/
        log.info("aprove stockTransfer success : " + erpStockTransfer.getId());

        return respMap;
    }

//	private void insertInventoryHistory(Long wareHouseId,
//			    Long souceId,
//				int beforeQuantitiy,
//				int afterQuantitiy,
//				ErpStockTransferDetail stockTransferDetail) {
//
//
//		ErpInventoryHistory sourceHistory = new ErpInventoryHistory();
//		sourceHistory.setWarehouseId(wareHouseId);
//		sourceHistory.setProductId(stockTransferDetail.getProductId());
//		sourceHistory.setSkuStockId(stockTransferDetail.getSkuStockId());
//		sourceHistory.setUnitId(stockTransferDetail.getUnitId());
//
//		sourceHistory.setBeforeQuantity(beforeQuantitiy);
//		sourceHistory.setChangeQuantity(stockTransferDetail.getTransferNumber());
//		sourceHistory.setAfterQuantity(afterQuantitiy);
//
//		sourceHistory.setSourceId(souceId);
//		sourceHistory.setSourceType(3);//调拔单 map to sys_dict_data(dict_type:erp_form_type)
////		sourceHistory.setRemark("transfer from");
//		sourceHistory.setCreateTime(new Date());
//
//		log.info("aprove stockTransfer add iventory history: " + sourceHistory);
//		erpInventoryHistoryMapper.insert(sourceHistory);
//	}

    //更新子仓库流水
//	@DLock(key = __REDACTED_SECRET__)
//	private void insertSubInventoryHistory(Long wareHouseId,
//										   Long subWareHouseId,
//										   Long sourceId,
//										   int beforeQuantitiy,
//										   int afterQuantitiy,
//										   ErpStockTransferDetail detail) {
//
//		ErpSubInventoryHistory sourceSubHistory = new ErpSubInventoryHistory();
//		sourceSubHistory.setWarehouseId(wareHouseId);
//		sourceSubHistory.setWarehouseSubId(subWareHouseId);
//		sourceSubHistory.setProductId(detail.getProductId());
//		sourceSubHistory.setSkuStockId(detail.getSkuStockId());
//		sourceSubHistory.setUnitId(detail.getUnitId());
//
//		sourceSubHistory.setBeforeQuantity(beforeQuantitiy);
//		sourceSubHistory.setChangeQuantity(detail.getTransferNumber());
//		sourceSubHistory.setAfterQuantity(afterQuantitiy);
//
//		sourceSubHistory.setSourceId(sourceId);
//		sourceSubHistory.setSourceType(3);//调拔单 map to sys_dict_data(dict_type:erp_form_type)
////		sourceHistory.setRemark("transfer from");
//		sourceSubHistory.setCreateTime(new Date());
//
//		log.info("aprove stockTransfer add iventory history: " + sourceSubHistory);
//		erpSubInventoryHistoryMapper.insert(sourceSubHistory);
//	}

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean createStockTransfer(ErpStockTransferModel stockTransferModel) {
        if (stockTransferModel == null
                || stockTransferModel.getFromWarehouseId() == null
                || stockTransferModel.getToWarehouseId() == null
                || CollectionUtils.isEmpty(stockTransferModel.getStockTransferDetail())) {
            return false;
        }

        if (WarehouseTypeEnum.BONDED.getCode().equals(
                erpWarehouseServiceImpl.getWarehouseType(stockTransferModel.getFromWarehouseId()))) {
            throw new RuntimeException("保税仓不能创建调拨单");
        }
        if (stockTransferModel.getToWarehouseSubId().compareTo(stockTransferModel.getFromWarehouseSubId()) == 0) {
            throw new RuntimeException("同一仓库不能进行调拔");
        }


        ErpStockTransfer erpStockTransfer = new ErpStockTransfer();

        erpStockTransfer.setFromWarehouseId(stockTransferModel.getFromWarehouseId());
        erpStockTransfer.setToWarehouseId(stockTransferModel.getToWarehouseId());
        erpStockTransfer.setFromWarehouseSubId(stockTransferModel.getFromWarehouseSubId());
        erpStockTransfer.setToWarehouseSubId(stockTransferModel.getToWarehouseSubId());
        erpStockTransfer.setStatus(0);// 0 创建
        erpStockTransfer.setRemark(stockTransferModel.getRemark());
        erpStockTransfer.setCreator(stockTransferModel.getCreator());
        erpStockTransfer.setTransferTime(new Date());

        boolean result = save(erpStockTransfer);
        if (!result) {
            return false;
        }

        ErpStockTransferDetail detail;
        List<ErpStockTransferDetail> updateList=new ArrayList<>();
        for (ErpStockTransferDetailModel detailModel : stockTransferModel.getStockTransferDetail()) {
            detail = new ErpStockTransferDetail();

            detail.setStockTransferId(erpStockTransfer.getId());
            detail.setProductId(detailModel.getProductId());
            detail.setSkuStockId(detailModel.getSkuStockId());
            detail.setUnitId(detailModel.getUnitId());
            detail.setTransferNumber(detailModel.getTransferNumber());
            updateList.add(detail);
        }
        erpStockTransferDetailService.saveBatch(updateList);
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean removeStockTransferByIds(List<Long> ids) {
        if (CollectionUtils.isEmpty(ids)) {
            return false;
        }
        Map<String, Object> deleteParamMap;
        for (Long id : ids) {
            deleteParamMap = new HashMap<>();
            deleteParamMap.put("stock_transfer_id", id);
            erpStockTransferDetailService.removeByMap(deleteParamMap);
            removeById(id);
        }

        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateTransfer(ErpStockTransferModel stockTransferModel) {

        ErpStockTransfer erpStockTransfer = getById(stockTransferModel.getId());

        if (erpStockTransfer.getStatus() != 0) {//只有状态为创建的单可以进和编辑
            return false;
        }

        if (CollectionUtils.isEmpty(stockTransferModel.getStockTransferDetail())) {
            return false;
        }

        if (stockTransferModel.getToWarehouseSubId().compareTo(stockTransferModel.getFromWarehouseSubId()) == 0) {
            throw new RuntimeException("同一仓库不能进行调拔");
        }

        erpStockTransfer.setFromWarehouseId(stockTransferModel.getFromWarehouseId());
        erpStockTransfer.setToWarehouseId(stockTransferModel.getToWarehouseId());
        erpStockTransfer.setFromWarehouseSubId(stockTransferModel.getFromWarehouseSubId());
        erpStockTransfer.setToWarehouseSubId(stockTransferModel.getToWarehouseSubId());
        erpStockTransfer.setRemark(stockTransferModel.getRemark());
        erpStockTransfer.setCreator(stockTransferModel.getCreator());

        if (!updateById(erpStockTransfer)) {
            return false;
        }

        //update detail record
        Map<String, Object> deleteParamMap = new HashMap<>();
        deleteParamMap.put("stock_transfer_id", erpStockTransfer.getId());
        erpStockTransferDetailService.removeByMap(deleteParamMap);
        ErpStockTransferDetail detailEntity;
        List<ErpStockTransferDetailModel> stockTransferDetailModelList = stockTransferModel.getStockTransferDetail();
        List<ErpStockTransferDetail> erpStockTransferDetailList = new ArrayList<>();
        for (ErpStockTransferDetail detail : stockTransferDetailModelList) {
            detailEntity = new ErpStockTransferDetail();

            detailEntity.setStockTransferId(erpStockTransfer.getId());
            detailEntity.setProductId(detail.getProductId());
            detailEntity.setSkuStockId(detail.getSkuStockId());
            detailEntity.setUnitId(detail.getUnitId());
            detailEntity.setTransferNumber(detail.getTransferNumber());
            erpStockTransferDetailList.add(detailEntity);
        }
        return erpStockTransferDetailService.saveBatch(erpStockTransferDetailList);
    }

    @Override
    public ErpStockTransferModel getStockTransferById(Long id) {

        ErpStockTransferModel stockTransferModel = new ErpStockTransferModel();

        ErpStockTransfer erpStockTransfer = getById(id);

        BeanUtils.copyProperties(erpStockTransfer, stockTransferModel);
        ErpWarehouse warehouse = erpWarehouseServiceImpl.getById(erpStockTransfer.getFromWarehouseId());
        stockTransferModel.setFromWarehouseName(warehouse.getName());
        stockTransferModel.setFromWarehouseType(warehouse.getType());
        ErpWarehouse toWarehouse = erpWarehouseServiceImpl.getById(erpStockTransfer.getToWarehouseId());
        stockTransferModel.setToWarehouseName(toWarehouse.getName());
        stockTransferModel.setToWarehouseType(toWarehouse.getType());

        stockTransferModel.setStockTransferDetail(erpStockTransferDetailService.selectInfoByStockTransferId(id));
        SysUser user = userService.selectUserById(stockTransferModel.getApprover());
        if (user != null) {
            stockTransferModel.setApproverName(user.getUserName());
        }
        if (!stockTransferModel.getStockTransferDetail().isEmpty()) {
            ErpSubInventory subInventory;
            for (ErpStockTransferDetailModel erpStockTransferDetailModel : stockTransferModel.getStockTransferDetail()) {
//				List<ErpInventory> erpInventorieList  = erpInventoryMapper.getInventory(warehouse.getId(),erpStockTransferDetailModel.getProductId(),erpStockTransferDetailModel.getSkuStockId());
                subInventory = erpSubInventoryService.getSubInventory(stockTransferModel.getFromWarehouseId(), stockTransferModel.getFromWarehouseSubId(),
                        erpStockTransferDetailModel.getProductId(), erpStockTransferDetailModel.getSkuStockId());

                erpStockTransferDetailModel.setStockQuantity(subInventory.getStockQuantity());
//				if (!erpInventorieList.isEmpty()){
//					//这里应该只有一条记录
//					for (ErpInventory erpInventory:erpInventorieList){
//						erpStockTransferDetailModel.setStockQuantity(erpInventory.getStockQuantity());
//					}
//				}
            }
        }


        return stockTransferModel;
    }

    @Override
    public TableDataInfo getList(ErpStockTransferFrom queryForm) {
        if (queryForm.getPageSize() != null && queryForm.getCurrentPage() != null) {
            PageHelper.startPage(queryForm.getCurrentPage(), queryForm.getPageSize());
        } else {
            PageHelper.startPage(0, 10);
        }
        TableDataInfo rspData = new TableDataInfo();
        List<StockTransferPosModel> modelList = baseMapper.getList(queryForm);
        rspData.setRows(modelList);
        rspData.setTotal(new PageInfo<>(modelList).getTotal());
        return rspData;
    }

    @Override
    @DLock(key = CacheKeyConstant.STOCK_LOCK)
//	public void updateInventory(ErpStockTransfer stockTransfer, List<ErpStockTransferDetail> transferDetailList, ShopTakeDeliveryOperatorModel operatorModel) {
//		if (!CollectionUtils.isEmpty(transferDetailList)) {
//			LambdaQueryWrapper<ErpInventory> inventoryWrapper  ;
//			LambdaQueryWrapper<ErpInventory> toInventoryWrapper ;
//			ErpInventory fromWarehouseInventory;
//			ErpInventory toWarehouseInventory;
//			List<ErpInventory> listInventory = new ArrayList<>();
//
//			for (ErpStockTransferDetail stockTransferDetail : transferDetailList) {
//				inventoryWrapper = new LambdaQueryWrapper<>();
//
//				inventoryWrapper.eq(ErpInventory::getWarehouseId, stockTransfer.getFromWarehouseId());
//				inventoryWrapper.eq(ErpInventory::getProductId, stockTransferDetail.getProductId());
//
//				if (stockTransferDetail.getSkuStockId() != null) {
//					inventoryWrapper.eq(ErpInventory::getSkuStockId, stockTransferDetail.getSkuStockId());
//				} else {
//					inventoryWrapper.isNull(ErpInventory::getSkuStockId);
//				}
//
//				fromWarehouseInventory = erpInventoryMapper.selectOne(inventoryWrapper);
//
//				//检查源仓库商品库存数
//				if (fromWarehouseInventory == null ||
//						fromWarehouseInventory.getStockQuantity() < stockTransferDetail.getTransferNumber()) {
//					log.info("aprove stockTransfer fromInventory error  : " + stockTransferDetail);
//					throw new RuntimeException("商品库存不足");
//				}
//
//				log.info("aprove stockTransfer fromInventory updateBefore : " + fromWarehouseInventory);
//
//				//源仓库库存减去调拔数
//				fromWarehouseInventory.setStockQuantity(
//						fromWarehouseInventory.getStockQuantity() - stockTransferDetail.getTransferNumber());
//
//				//更新源仓库库存
//				log.info("aprove stockTransfer fromInventory updateAfter: " + fromWarehouseInventory);
//				erpInventoryMapper.updateById(fromWarehouseInventory);
//
//				//新增源仓库库存流水
//				insertInventoryHistory(stockTransfer.getFromWarehouseId(),
//						stockTransfer.getId(),
//						fromWarehouseInventory.getStockQuantity() + stockTransferDetail.getTransferNumber(),
//						fromWarehouseInventory.getStockQuantity(),
//						stockTransferDetail);
//
//				//更新目标仓库
//				toInventoryWrapper = new LambdaQueryWrapper<>();
//
//				toInventoryWrapper.eq(ErpInventory::getWarehouseId, stockTransfer.getToWarehouseId());
//				toInventoryWrapper.eq(ErpInventory::getProductId, stockTransferDetail.getProductId());
//				if (stockTransferDetail.getSkuStockId() != null) {
//					toInventoryWrapper.eq(ErpInventory::getSkuStockId, stockTransferDetail.getSkuStockId());
//				} else {
//					toInventoryWrapper.isNull(ErpInventory::getSkuStockId);
//				}
////				if (stockTransferDetail.getUnitId() != null) {
////					toInventoryWrapper.eq(ErpInventory::getUnitId, stockTransferDetail.getUnitId());
////				} else {
////					toInventoryWrapper.isNull(ErpInventory::getUnitId);
////				}
//
//				toWarehouseInventory = erpInventoryMapper.selectOne(toInventoryWrapper);
//				//增加目标仓库库存数
//				if (toWarehouseInventory == null) {
//					toWarehouseInventory = new ErpInventory();
//					toWarehouseInventory.setWarehouseId(stockTransfer.getToWarehouseId());
//					toWarehouseInventory.setProductId(stockTransferDetail.getProductId());
//					toWarehouseInventory.setSkuStockId(stockTransferDetail.getSkuStockId());
//					toWarehouseInventory.setUnitId(stockTransferDetail.getUnitId());
//					toWarehouseInventory.setStockQuantity(stockTransferDetail.getTransferNumber());
//					toWarehouseInventory.setLastCheckQuantity(0);
//					toWarehouseInventory.setLockQuantity(0);
//					toWarehouseInventory.setProductType(fromWarehouseInventory.getProductType());
//					toWarehouseInventory.setUnitCost(fromWarehouseInventory.getUnitCost());
//					log.info("aprove stockTransfer toInventory update : " + toWarehouseInventory);
//					erpInventoryMapper.insert(toWarehouseInventory);
//				} else {
//					log.info("aprove stockTransfer toInventory updateBefore : " + toWarehouseInventory);
//					//计算移动平均
//					BigDecimal stockQuantity = BigDecimal.valueOf(toWarehouseInventory.getStockQuantity() != null ? toWarehouseInventory.getStockQuantity() : 0);
//					BigDecimal lockQuantity = BigDecimal.valueOf(toWarehouseInventory.getLockQuantity() != null ? toWarehouseInventory.getLockQuantity() : 0);
//					BigDecimal oldUnitCost = toWarehouseInventory.getUnitCost() != null ? toWarehouseInventory.getUnitCost() : BigDecimal.ZERO;
//					BigDecimal inNumber = BigDecimal.valueOf(stockTransferDetail.getTransferNumber()!= null ? stockTransferDetail.getTransferNumber() : 0);
//					BigDecimal inPrice = fromWarehouseInventory.getUnitCost() != null ? fromWarehouseInventory.getUnitCost(): BigDecimal.ZERO;
//					BigDecimal unitCost =(stockQuantity.add(lockQuantity).multiply(oldUnitCost)).add(inNumber.multiply(inPrice))
//							.divide(stockQuantity.add(lockQuantity).add(inNumber), 2, RoundingMode.HALF_UP);
//
//					toWarehouseInventory.setUnitCost(unitCost);
//
//					toWarehouseInventory.setStockQuantity(toWarehouseInventory.getStockQuantity() + stockTransferDetail.getTransferNumber());
//
//					log.info("aprove stockTransfer toInventory updateAfter : " + toWarehouseInventory);
//					erpInventoryMapper.updateById(toWarehouseInventory);
//
//				}
//
//
//				//新增目标仓库入库流水
//				insertInventoryHistory(stockTransfer.getToWarehouseId(),
//						stockTransfer.getId(),
//						toWarehouseInventory.getStockQuantity() - stockTransferDetail.getTransferNumber(),
//						toWarehouseInventory.getStockQuantity(),
//						stockTransferDetail);
//				listInventory.add(toWarehouseInventory);
//
//				//改变子仓库库存以及子仓库流水
//				changeSubInventory(stockTransferDetail,stockTransfer);
//			}
//
//			// 商品移动平均价高于售价时，将商品状态设为下架
////	        stockInService.setProductStatusDown(listInventory);
//
//			stockTransfer.setStatus(StockTransferStatusEnum.COMPLETED.getCode());//set status = 已完成
//			stockTransfer.setCompleteTime(new Date());
//
//			//记录POS机终端号和操作员
//			stockTransfer.setOperator(operatorModel.getId());
//			stockTransfer.setTerminalNumberId(operatorModel.getPosId());
//
//			//更新状态为已完成
//			int updateResult = erpStockTransferMapper.updateById(stockTransfer);
//			if (updateResult < 1) {
//				throw new RuntimeException("调拨失败");
//			}
//		}
//	}

    public void updateInventory(ErpStockTransfer stockTransfer, List<ErpStockTransferDetail> transferDetailList, ShopTakeDeliveryOperatorModel operatorModel) {
        if (!CollectionUtils.isEmpty(transferDetailList)) {
            long fromWarehouseId;
            long toWarehouseId;
            long fromWarehouseSubId;
            long toWarehouseSubId;
            fromWarehouseId = stockTransfer.getFromWarehouseId();
            toWarehouseId = stockTransfer.getToWarehouseId();
            fromWarehouseSubId = stockTransfer.getFromWarehouseSubId();
            toWarehouseSubId = stockTransfer.getToWarehouseSubId();
            if (fromWarehouseId == toWarehouseId && fromWarehouseSubId == toWarehouseSubId) {
                throw new RuntimeException("源子仓库和目标子仓库不能是同一仓库");
            }
            for (ErpStockTransferDetail stockTransferDetail : transferDetailList) {
                if (fromWarehouseId == toWarehouseId) {
                    ErpSubInventory oldsubInventory;
                    oldsubInventory = subInventoryHandler.updateSubInventoryAndCreateHistory(fromWarehouseId, fromWarehouseSubId, stockTransferDetail.getProductId(),
                            stockTransferDetail.getSkuStockId(), ErpInventoryHistorySourceTypeEnum.CHECK_FORM.getCode(), stockTransfer.getId(), "",
                            stockTransferDetail.getUnitId(), 1, -stockTransferDetail.getTransferNumber(), 0, 0);
                    subInventoryHandler.updateSubInventoryAndCreateHistory(toWarehouseId, toWarehouseSubId, stockTransferDetail.getProductId(),
                            stockTransferDetail.getSkuStockId(), ErpInventoryHistorySourceTypeEnum.CHECK_FORM.getCode(), stockTransfer.getId(), "",
                            stockTransferDetail.getUnitId(), oldsubInventory.getProductType(), stockTransferDetail.getTransferNumber(), 0, 0);
                } else {
                    ErpInventory fromInventory = inventoryHandler.updateInventoryAndCreateHistory(fromWarehouseId, fromWarehouseSubId, stockTransferDetail.getProductId(),
                            stockTransferDetail.getSkuStockId(), ErpInventoryHistorySourceTypeEnum.CHECK_FORM.getCode(), stockTransfer.getId(), "",
                            stockTransferDetail.getUnitId(), 1, -stockTransferDetail.getTransferNumber(), 0, 0);
                    inventoryHandler.updateInventoryAndCalCost(toWarehouseId, toWarehouseSubId, stockTransferDetail.getProductId(),
                            stockTransferDetail.getSkuStockId(), ErpInventoryHistorySourceTypeEnum.CHECK_FORM.getCode(), stockTransfer.getId(), "",
                            stockTransferDetail.getUnitId(), fromInventory.getProductType(), stockTransferDetail.getTransferNumber(), 0, fromInventory.getUnitCost());
                }
            }

            // 商品移动平均价高于售价时，将商品状态设为下架
//	        stockInService.setProductStatusDown(listInventory);

            stockTransfer.setStatus(StockTransferStatusEnum.COMPLETED.getCode());//set status = 已完成
            stockTransfer.setCompleteTime(new Date());

            //记录POS机终端号和操作员
            stockTransfer.setOperator(operatorModel.getId());
            stockTransfer.setTerminalNumberId(operatorModel.getPosId());

            //更新状态为已完成
            if (!updateById(stockTransfer)) {
                throw new RuntimeException("调拨失败");
            }
        }
    }
    //更新子仓库以及子仓库流水
//	@DLock(key = __REDACTED_SECRET__)
//	private void changeSubInventory(ErpStockTransferDetail stockTransferDetail,ErpStockTransfer stockTransfer) {
//
//
//
//		ErpSubInventory fromWarehouseInventory = erpSubInventoryService.getSubInventory(stockTransfer.getFromWarehouseId(), stockTransfer.getFromWarehouseSubId(),
//																stockTransferDetail.getProductId(), stockTransferDetail.getSkuStockId());
//		log.info(" fromInventory sub updateBefore : " + fromWarehouseInventory.toString());
//		//检查源仓库商品库存数
//		if (fromWarehouseInventory == null ||
//				fromWarehouseInventory.getStockQuantity() < stockTransferDetail.getTransferNumber()) {
//			throw new RuntimeException("商品库存不足");
//		}
//
//		//源仓库库存减去调拔数
//		fromWarehouseInventory.setStockQuantity(
//				fromWarehouseInventory.getStockQuantity() - stockTransferDetail.getTransferNumber());
//
//		//更新源仓库库存
//		log.info("fromInventory sub updateAfter: " + fromWarehouseInventory);
//		erpSubInventoryMapper.updateById(fromWarehouseInventory);
//
//		//更新子库存流水
//		insertSubInventoryHistory(stockTransfer.getFromWarehouseId(),
//				stockTransfer.getFromWarehouseSubId(),
//				stockTransfer.getId(),
//				fromWarehouseInventory.getStockQuantity() + stockTransferDetail.getTransferNumber(),
//				fromWarehouseInventory.getStockQuantity(),
//				stockTransferDetail
//				);
//
//		//更新目标子仓库
//		ErpSubInventory toWarehouseInventory =  erpSubInventoryService.getSubInventory(stockTransfer.getToWarehouseId(), stockTransfer.getToWarehouseSubId(),
//														stockTransferDetail.getProductId(), stockTransferDetail.getSkuStockId());
//		//增加目标仓库库存数
//		if (toWarehouseInventory == null) {
//			toWarehouseInventory = new ErpSubInventory();
//			toWarehouseInventory.setWarehouseId(stockTransfer.getToWarehouseId());
//			toWarehouseInventory.setWarehouseSubId(stockTransfer.getToWarehouseSubId());
//			toWarehouseInventory.setProductId(stockTransferDetail.getProductId());
//			toWarehouseInventory.setSkuStockId(stockTransferDetail.getSkuStockId());
//			toWarehouseInventory.setUnitId(stockTransferDetail.getUnitId());
//			toWarehouseInventory.setStockQuantity(stockTransferDetail.getTransferNumber());
//			toWarehouseInventory.setLastCheckQuantity(0);
//			toWarehouseInventory.setLockQuantity(0);
//			toWarehouseInventory.setProductType(fromWarehouseInventory.getProductType());
//			toWarehouseInventory.setUnitCost(fromWarehouseInventory.getUnitCost());
//			log.info("sub  toInventory add : " + toWarehouseInventory);
//			erpSubInventoryMapper.insert(toWarehouseInventory);
//		} else {
//			log.info("sub toInventory updateBefore : " + toWarehouseInventory);
//			//计算移动平均
//			BigDecimal stockQuantity = BigDecimal.valueOf(toWarehouseInventory.getStockQuantity() != null ? toWarehouseInventory.getStockQuantity() : 0);
//			BigDecimal lockQuantity = BigDecimal.valueOf(toWarehouseInventory.getLockQuantity() != null ? toWarehouseInventory.getLockQuantity() : 0);
//			BigDecimal oldUnitCost = toWarehouseInventory.getUnitCost() != null ? toWarehouseInventory.getUnitCost() : BigDecimal.ZERO;
//			BigDecimal inNumber = BigDecimal.valueOf(stockTransferDetail.getTransferNumber()!= null ? stockTransferDetail.getTransferNumber() : 0);
//			BigDecimal inPrice = fromWarehouseInventory.getUnitCost() != null ? fromWarehouseInventory.getUnitCost(): BigDecimal.ZERO;
//			BigDecimal unitCost =(stockQuantity.add(lockQuantity).multiply(oldUnitCost)).add(inNumber.multiply(inPrice))
//					.divide(stockQuantity.add(lockQuantity).add(inNumber), 2, RoundingMode.HALF_UP);
//
//			toWarehouseInventory.setUnitCost(unitCost);
//
//			toWarehouseInventory.setStockQuantity(toWarehouseInventory.getStockQuantity() + stockTransferDetail.getTransferNumber());
//
//			log.info("sub toInventory  updateAfter : " + toWarehouseInventory);
//			erpSubInventoryMapper.updateById(toWarehouseInventory);
//
//		}
//		//新增目标仓库入库流水
//		insertSubInventoryHistory(stockTransfer.getToWarehouseId(),
//				stockTransfer.getToWarehouseSubId(),
//				stockTransfer.getId(),
//				toWarehouseInventory.getStockQuantity() - stockTransferDetail.getTransferNumber(),
//				toWarehouseInventory.getStockQuantity(),
//				stockTransferDetail
//		);
//
//		//listInventory.add(toWarehouseInventory);
//	}

    @Override
    public StockTransferPosModel getTransferModel(Long id) {
        return baseMapper.getTransferModel(id);
    }

    @Override
    public List<StockTransferProductModel> getTransferProductList(Long id) {
        return baseMapper.getTransferProductList(id);
    }

}
