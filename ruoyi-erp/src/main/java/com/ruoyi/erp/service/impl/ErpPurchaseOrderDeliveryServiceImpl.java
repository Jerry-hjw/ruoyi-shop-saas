package com.ruoyi.erp.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.core.redis.CacheUtil;
import com.ruoyi.common.utils.bean.BeanUtils;
import com.ruoyi.erp.common.constant.CacheKeyConstant;
import com.ruoyi.erp.common.enums.ErpPurchaseOrderDeliveryEnum;
import com.ruoyi.erp.common.enums.ErpPurchaseOrderIsFinishEnum;
import com.ruoyi.erp.common.enums.ErpPurchaseOrderStatusEnum;
import com.ruoyi.model.domain.*;
import com.ruoyi.erp.mapper.ErpPurchaseOrderDeliveryMapper;
import com.ruoyi.model.ErpPurchaseOrderDeliveryDetailModel;
import com.ruoyi.model.ErpPurchaseOrderDeliveryModel;
import com.ruoyi.erp.service.*;
import com.ruoyi.framework.web.service.TokenService;
import com.ruoyi.model.domain.*;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * 【请填写功能名称】Service业务层处理
 *
 * @author ruoyi
 * @date 2022-08-17
 */
@Service
public class ErpPurchaseOrderDeliveryServiceImpl extends ServiceImpl<ErpPurchaseOrderDeliveryMapper, ErpPurchaseOrderDelivery> implements IErpPurchaseOrderDeliveryService {
    private final Logger logger = LoggerFactory.getLogger(ErpPurchaseOrderDeliveryServiceImpl.class);
    @Autowired
    private IErpPurchaseOrderDeliveryDetailService erpPurchaseOrderDeliveryDetailService;
    @Autowired
    private TokenService tokenService;
    @Autowired
    private IErpPurchaseOrderService purchaseOrderService;
    @Autowired
    private IErpPurchaseOrderDetailService erpPurchaseOrderDetailService;
    @Autowired
    private IErpInventoryService inventoryService;
    @Autowired
    private IErpPlatformService erpPlatformService;
    @Override
    public ErpPurchaseOrderDeliveryModel getDetailsById(Long id) {
        ErpPurchaseOrderDelivery erpPurchaseOrderDelivery = this.getById(id);
        ErpPurchaseOrder purchaseOrder = purchaseOrderService.getById(erpPurchaseOrderDelivery.getPurchaseOrderId());
        ErpPurchaseOrderDeliveryModel erpPurchaseOrderDeliveryModel = new ErpPurchaseOrderDeliveryModel();

        List<ErpPurchaseOrderDeliveryDetailModel> list = erpPurchaseOrderDeliveryDetailService.getDeliveryList(erpPurchaseOrderDelivery.getId());
        BeanUtils.copyProperties(erpPurchaseOrderDelivery, erpPurchaseOrderDeliveryModel);
        erpPurchaseOrderDeliveryModel.setPurchaseRate(purchaseOrder.getExchangeRate());
        erpPurchaseOrderDeliveryModel.setErpPurchaseOrderDeliveryDetailList(list);
        return erpPurchaseOrderDeliveryModel;
    }

    @Override
    public void addAndUpdateErpPurchaseOrderDelivery(ErpPurchaseOrderDeliveryModel model, HttpServletRequest request) {
        if (StringUtils.isBlank(model.getPurchaseOrderDetailListJson())) {
            throw new RuntimeException("该采购送货单商品信息为空");
        }
        List<ErpPurchaseOrderDeliveryDetailModel> modelList = JSON.parseArray(model.getPurchaseOrderDetailListJson(), ErpPurchaseOrderDeliveryDetailModel.class);
        if (modelList == null || modelList.size() == 0) {
            throw new RuntimeException("采购送货单商品信息为空");
        }
        ErpPurchaseOrderDelivery erpPurchaseOrderDelivery;
        LoginUser loginUser = tokenService.getLoginUser(request);
        if (model.getId() == null) {
            erpPurchaseOrderDelivery = new ErpPurchaseOrderDelivery();
            erpPurchaseOrderDelivery.setPurchaseOrderId(model.getPurchaseOrderId());
            erpPurchaseOrderDelivery.setTitle(model.getTitle());
            erpPurchaseOrderDelivery.setExchangeRate(model.getExchangeRate());
            erpPurchaseOrderDelivery.setSupplierId(model.getSupplierId());
            erpPurchaseOrderDelivery.setAttachmentPath(model.getAttachmentPath());
            //erpPurchaseOrderDelivery.setRemark(model.getRemark());
            erpPurchaseOrderDelivery.setCreateTime(new Date());
            erpPurchaseOrderDelivery.setCreateBy(loginUser.getUser().getId());
            erpPurchaseOrderDelivery.setStatus(ErpPurchaseOrderDeliveryEnum.CREATED.getCode());
            super.save(erpPurchaseOrderDelivery);
        } else {
            erpPurchaseOrderDelivery = this.getById(model.getId());
            if (!erpPurchaseOrderDelivery.getStatus().equals(ErpPurchaseOrderDeliveryEnum.CREATED.getCode())) {
                throw new RuntimeException("该采购送货单不处于可修改状态");
            }
            erpPurchaseOrderDelivery.setTitle(model.getTitle());
            erpPurchaseOrderDelivery.setExchangeRate(model.getExchangeRate());
            erpPurchaseOrderDelivery.setUpdateTime(new Date());
            erpPurchaseOrderDelivery.setUpdateBy(loginUser.getUser().getId());
            erpPurchaseOrderDelivery.setAttachmentPath(model.getAttachmentPath());
            super.updateById(erpPurchaseOrderDelivery);
            erpPurchaseOrderDeliveryDetailService.remove(new LambdaQueryWrapper<ErpPurchaseOrderDeliveryDetail>()
                    .eq(ErpPurchaseOrderDeliveryDetail::getPurchaseOrderDeliveryId, model.getId()));
        }
        erpPurchaseOrderDeliveryDetailService.saveErpPurchaseOrderDeliveryDetail(erpPurchaseOrderDelivery, modelList);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean approvePurchaseDeliveryOrder(ErpPurchaseOrderDeliveryModel model, HttpServletRequest request) {
        boolean result = false;
        try {
            CacheUtil.getLock(CacheKeyConstant.STOCK_LOCK);
            LoginUser loginUser = tokenService.getLoginUser(request);
            ErpPurchaseOrderDelivery purchaseOrderDelivery = super.getById(model.getId());
            if (purchaseOrderDelivery == null) {
                throw new RuntimeException("该采购送货单不存在");
            }
            if (!ErpPurchaseOrderDeliveryEnum.CREATED.getCode().equals(purchaseOrderDelivery.getStatus())) {
                throw new RuntimeException("该采购送货单处于不可修改状态");
            }
            purchaseOrderDelivery.setApproveBy(loginUser.getUser().getId());
            purchaseOrderDelivery.setApproveTime(new Date());

            if (ErpPurchaseOrderDeliveryEnum.APPROVED.getCode().equals(model.getApproveStatus())) {
                purchaseOrderDelivery.setStatus(ErpPurchaseOrderStatusEnum.APPROVED.getCode());
                long purchaseOrderID = purchaseOrderDelivery.getPurchaseOrderId();
                ErpPurchaseOrder purchaseOrder = purchaseOrderService.getById(purchaseOrderID);
                if (purchaseOrder == null) {
                    throw new RuntimeException("该采购单：" + purchaseOrderID + "不存在");
                }
                long warehouseID = erpPlatformService.getDefaultWarehouseID(purchaseOrder.getWarehouseType());
                List<ErpPurchaseOrderDeliveryDetailModel> erpPurDeliveryDetailList = erpPurchaseOrderDeliveryDetailService.getDeliveryList(purchaseOrderDelivery.getId());
                List<ErpPurchaseOrderDetail> purchaseOrderDetailList = erpPurchaseOrderDetailService.getPurchaseDetail(purchaseOrderDelivery.getPurchaseOrderId());
                ErpPurchaseOrderDetail erpPurchaseOrderDetail;
                List<ErpPurchaseOrderDetail> purchaseOrderDetailUpdateList = new ArrayList<>();
                ErpInventory inventory;
                for (ErpPurchaseOrderDeliveryDetailModel erpPurchaseOrderDeliveryDetail : erpPurDeliveryDetailList) {
                    erpPurchaseOrderDetail = getPurchaseOrderItem(purchaseOrderDetailList, erpPurchaseOrderDeliveryDetail);
                    if (erpPurchaseOrderDetail == null) {
                        throw new RuntimeException("系统错误，产品编号：" + erpPurchaseOrderDeliveryDetail.getProductId() + "找不到对应的采购单明细");
                    }

                    erpPurchaseOrderDetail.setDeliveryQuantity((erpPurchaseOrderDetail.getDeliveryQuantity() != null ? erpPurchaseOrderDetail.getDeliveryQuantity() : 0) + erpPurchaseOrderDeliveryDetail.getDeliveryQty());
                    if (erpPurchaseOrderDetail.getPurchaseQuantity() < erpPurchaseOrderDetail.getDeliveryQuantity()) {
                        throw new RuntimeException("产品编号：" + erpPurchaseOrderDeliveryDetail.getProductId() + "送货数量不能大于采购数量");
                    }
                    purchaseOrderDetailUpdateList.add(erpPurchaseOrderDetail);

                    inventory = getInventory(warehouseID, erpPurchaseOrderDetail.getProductId(), erpPurchaseOrderDetail.getSkuStockId());
                    if (inventory == null) {
//                        throw new RuntimeException("系统错误，产品编号：" + erpPurchaseOrderDeliveryDetail.getProductId() + "找不到对应的库存记录");
                        //由于旧数据造成没有库存记录，所以先写这段码解决没有库存记录的这个问题
                        inventory = new ErpInventory(warehouseID, erpPurchaseOrderDetail.getProductId(), erpPurchaseOrderDetail.getSkuStockId(),
                                erpPurchaseOrderDetail.getUnitId(), erpPurchaseOrderDetail.getProductType());
                        inventory.setPurchaseQuantity(erpPurchaseOrderDetail.getPurchaseQuantity() - erpPurchaseOrderDetail.getCompleteQuantity());
                    }
                    int DeliQty = erpPurchaseOrderDeliveryDetail.getDeliveryQty();
                    inventory.setPurchaseQuantity(inventory.getPurchaseQuantity() - DeliQty);
                    inventory.setDeliveryQuantity(inventory.getDeliveryQuantity() + DeliQty);

//                    inventoryService.updateById(inventory);
                    if (inventory.getId() == null) {
                        inventoryService.save(inventory);
                    } else {
                        inventoryService.updateById(inventory);
                    }

                }
                boolean isFinishDeli = true;
                for (ErpPurchaseOrderDetail purchaseOrderDetail : purchaseOrderDetailList) {
                    if (purchaseOrderDetail.getPurchaseQuantity() > purchaseOrderDetail.getDeliveryQuantity()) {
                        isFinishDeli = false;
                        break;
                    }
                }
                if (isFinishDeli) {
                    purchaseOrder.setIsFinish(ErpPurchaseOrderIsFinishEnum.IS_FINISH.getCode());
                    purchaseOrderService.updateById(purchaseOrder);
                }
                if (purchaseOrderDetailUpdateList.size() > 0) {
                    erpPurchaseOrderDetailService.updateBatchById(purchaseOrderDetailUpdateList);
                }

            } else {
                purchaseOrderDelivery.setRejectReason(model.getRejectReason());
                purchaseOrderDelivery.setStatus(ErpPurchaseOrderStatusEnum.REFUSE.getCode());
            }
            result = updateById(purchaseOrderDelivery);
        } catch (RuntimeException e) {
            logger.info(e.getMessage(), e);
            throw e;
        } catch (Exception e) {
            logger.info(e.getMessage(), e);
        } finally {
            CacheUtil.unlock(CacheKeyConstant.STOCK_LOCK);
            logger.info("返回解锁:" + CacheKeyConstant.STOCK_LOCK);
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean cancelById(Long dnID) {
        boolean result = false;
        try {
            CacheUtil.getLock(CacheKeyConstant.STOCK_LOCK);
            ErpPurchaseOrderDelivery purchaseOrderDelivery = super.getById(dnID);
            if (purchaseOrderDelivery == null) {
                throw new RuntimeException("该采购送货单不存在");
            }
            if (!ErpPurchaseOrderDeliveryEnum.APPROVED.getCode().equals(purchaseOrderDelivery.getStatus())) {
                throw new RuntimeException("该采购送货单处于不可取消状态");
            }
            List<ErpPurchaseOrderDeliveryDetailModel> erpPurDeliveryDetailList = erpPurchaseOrderDeliveryDetailService.getDeliveryList(purchaseOrderDelivery.getId());
            for (ErpPurchaseOrderDeliveryDetailModel erpPurchaseOrderDeliveryDetailModel : erpPurDeliveryDetailList) {
                if (erpPurchaseOrderDeliveryDetailModel.getInStockQuantity() > 0) {
                    throw new RuntimeException("该采购送货单已经开始进仓了，请取消进仓单后再进行本项操作");
                }
            }
            purchaseOrderDelivery.setStatus(ErpPurchaseOrderStatusEnum.CANCELLED.getCode());
            long purchaseOrderID = purchaseOrderDelivery.getPurchaseOrderId();
            ErpPurchaseOrder purchaseOrder = purchaseOrderService.getById(purchaseOrderID);
            if (purchaseOrder == null) {
                throw new RuntimeException("该采购单：" + purchaseOrderID + "不存在");
            }
            long warehouseID = erpPlatformService.getDefaultWarehouseID(purchaseOrder.getWarehouseType());
            List<ErpPurchaseOrderDetail> purchaseOrderDetailList = erpPurchaseOrderDetailService.getPurchaseDetail(purchaseOrderDelivery.getPurchaseOrderId());
            ErpPurchaseOrderDetail erpPurchaseOrderDetail;
            List<ErpPurchaseOrderDetail> purchaseOrderDetailUpdateList = new ArrayList<>();
            ErpInventory inventory;
            for (ErpPurchaseOrderDeliveryDetailModel erpPurchaseOrderDeliveryDetail : erpPurDeliveryDetailList) {
                erpPurchaseOrderDetail = getPurchaseOrderItem(purchaseOrderDetailList, erpPurchaseOrderDeliveryDetail);
                if (erpPurchaseOrderDetail == null) {
                    throw new RuntimeException("系统错误，产品编号：" + erpPurchaseOrderDeliveryDetail.getProductId() + "找不到对应的采购单明细");
                }

                erpPurchaseOrderDetail.setDeliveryQuantity((erpPurchaseOrderDetail.getDeliveryQuantity() != null ? erpPurchaseOrderDetail.getDeliveryQuantity() : 0) - erpPurchaseOrderDeliveryDetail.getDeliveryQty());
                if (erpPurchaseOrderDetail.getDeliveryQuantity() < 0) {
                    throw new RuntimeException("产品编号：" + erpPurchaseOrderDeliveryDetail.getProductId() + "送货数量不能小于0");
                }
                purchaseOrderDetailUpdateList.add(erpPurchaseOrderDetail);

                inventory = getInventory(warehouseID, erpPurchaseOrderDetail.getProductId(), erpPurchaseOrderDetail.getSkuStockId());
                if (inventory == null) {
                    throw new RuntimeException("系统错误，产品编号：" + erpPurchaseOrderDeliveryDetail.getProductId() + "找不到对应的库存记录");
                }
                int DeliQty = erpPurchaseOrderDeliveryDetail.getDeliveryQty();
                inventory.setPurchaseQuantity(inventory.getPurchaseQuantity() + DeliQty);
                inventory.setDeliveryQuantity(inventory.getDeliveryQuantity() - DeliQty);

                if (inventory.getId() == null) {
                    inventoryService.save(inventory);
                } else {
                    inventoryService.updateById(inventory);
                }

            }

            if (Objects.equals(purchaseOrder.getIsFinish(), ErpPurchaseOrderIsFinishEnum.IS_FINISH.getCode())) {
                purchaseOrder.setIsFinish(ErpPurchaseOrderIsFinishEnum.NO_FINISH.getCode());
                purchaseOrderService.updateById(purchaseOrder);
            }
            if (purchaseOrderDetailUpdateList.size() > 0) {
                erpPurchaseOrderDetailService.updateBatchById(purchaseOrderDetailUpdateList);
            }
            result = updateById(purchaseOrderDelivery);
        } catch (RuntimeException e) {
            logger.info(e.getMessage(), e);
            throw e;
        } catch (Exception e) {
            logger.info(e.getMessage(), e);
        } finally {
            CacheUtil.unlock(CacheKeyConstant.STOCK_LOCK);
            logger.info("返回解锁:" + CacheKeyConstant.STOCK_LOCK);
        }
        return result;
    }

    private ErpPurchaseOrderDetail getPurchaseOrderItem(List<ErpPurchaseOrderDetail> purchaseOrderDetailList, ErpPurchaseOrderDeliveryDetailModel erpPurchaseOrderDeliveryDetail) {
        ErpPurchaseOrderDetail result = null;
        long productId = erpPurchaseOrderDeliveryDetail.getProductId();
        Long skuId = erpPurchaseOrderDeliveryDetail.getProductSkuId();
        for (ErpPurchaseOrderDetail erpPurchaseOrderDetail : purchaseOrderDetailList) {
            if (erpPurchaseOrderDetail.getProductId() == productId &&
                    Objects.equals(skuId, erpPurchaseOrderDetail.getSkuStockId())) {
                result = erpPurchaseOrderDetail;
            }
        }
        return result;
    }

    private ErpInventory getInventory(Long warehouseId, Long productId, Long skuStockId) {
        LambdaQueryWrapper<ErpInventory> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ErpInventory::getWarehouseId, warehouseId);
        lqw.eq(ErpInventory::getProductId, productId);
        if (skuStockId != null) {
            lqw.eq(ErpInventory::getSkuStockId, skuStockId);
        }
        return this.inventoryService.getOne(lqw);
    }
}
