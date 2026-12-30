package com.ruoyi.erp.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.erp.common.enums.*;
import com.ruoyi.erp.form.ErpRfidForm;
import com.ruoyi.erp.form.ErpWarehouseProductsForm;
import com.ruoyi.erp.handler.InventoryHandler;
import com.ruoyi.erp.mapper.*;
import com.ruoyi.erp.service.IErpConstituteService;
import com.ruoyi.erp.service.IErpInventoryService;
import com.ruoyi.erp.service.IErpSubInventoryService;
import com.ruoyi.erp.service.IErpWarehouseProductsService;
import com.ruoyi.erp.tools.RfidStatusLogTools;
import com.ruoyi.framework.web.service.TokenService;
import com.ruoyi.model.*;
import com.ruoyi.model.domain.*;
import com.ruoyi.system.service.ISysUserService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 【请填写功能名称】Service业务层处理
 *
 * @author ruoyi
 * @date 2021-04-26
 */
@Service
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class ErpConstituteServiceImpl extends ServiceImpl<ErpConstituteMapper, ErpConstitute> implements IErpConstituteService {

    private static final Logger log = LoggerFactory.getLogger(ErpConstituteServiceImpl.class);

    private final ErpConstituteDetailMapper erpConstituteDetailMapper;
    private final ErpInventoryMapper erpInventoryMapper;
    private final ISysUserService iUserService;
    private final TokenService tokenService;
    //    private final IErpInventoryHistoryService iErpInventoryHistoryService;
//    private final ErpInventoryHistoryMapper erpInventoryHistoryMapper;
    private final ErpWarehouseMapper warehouseMapper;
    private final ErpStockInMapper erpStockInMapper;
    private final IErpWarehouseProductsService warehouseProductsService;
    private final ErpConstituteProductRfidMapper erpConstituteProductRfidMapper;
    private final RfidStatusLogTools rfidStatusLogTools;
    private final IErpSubInventoryService subInventoryService;
    private final IErpInventoryService iErpInventoryService;
    private final InventoryHandler inventoryHandler;
    @Value("${common.platformCurrency:HKD}")
    protected String platformCurrency;
    /**
     * 根据单品RFID 获取组装单
     */
    @Override
    public List<ErpConstitute> getCombineListBySingleRfid(Long warehouseProductsId) {
        return this.baseMapper.selectCombineListBySingleRfid(warehouseProductsId);
    }

    @Override
    public List<ConstituteRfidModel> getListBySetRfid(String setRfid) {
        return this.baseMapper.selectListBySetRfid(setRfid);
    }

    @Override
    public List<ProductCombinModel> getByProductCombin(Integer warehouseType, String productName) {
        return baseMapper.getByProductCombin(warehouseType, productName);
    }

    @Override
    public List<ProductCombinModel> getProductCombinByWarehouseId(Long warehouseId, Long warehouseSubId, String productName) {
        return baseMapper.getProductCombinByWarehouseId(warehouseId, warehouseSubId, productName);
    }

    @Override
    public List<ProductCombinDatailModel> getByProductDatailCombin(Long productMainId, Long warehouseId, Long warehouseSubId, Integer type) {
        BigDecimal price = BigDecimal.ZERO;
        List<ProductCombinDatailModel> productCombinDatailModelList = baseMapper.getByProductDatailCombin(productMainId);
        if (!productCombinDatailModelList.isEmpty()) {
            for (ProductCombinDatailModel productCombinDatailModel : productCombinDatailModelList) {
                if (type == 2) { // 2拆装；1组装
                    productCombinDatailModel.setUnitCost(null);
                }
                ErpWarehouse warehouse;
                if (productCombinDatailModel.getSkuId() != null) {
                    price = erpStockInMapper.getSkuStockPrice(productCombinDatailModel.getProductId(), productCombinDatailModel.getSkuId());
                } else {
                    warehouse = warehouseMapper.selectById(warehouseId);
                    /* 仓库类型：0->国内仓；1->保税仓；2->海外仓 */
                    if (warehouse.getType() == 0) {
                        price = erpStockInMapper.getDomesticWarehousePrice(productCombinDatailModel.getProductId());
                    } else if (warehouse.getType() == 1) {
                        price = erpStockInMapper.getBondedWarehousePrice(productCombinDatailModel.getProductId());
                    } else if (warehouse.getType() == 2) {
                        price = erpStockInMapper.getOverseasWarehousePrice(productCombinDatailModel.getProductId());
                    }
                }
                if (price == null) {
                    price = BigDecimal.ZERO;
                }
                ErpSubInventory erpSubInventory = subInventoryService.getUnitCostAndStockQty(warehouseId, warehouseSubId, productCombinDatailModel.getProductId(), productCombinDatailModel.getSkuId());
                //ErpSubInventory subInventory = subInventoryService.getSubInventory(warehouseId, warehouseSubId, productCombinDatailModel.getProductId(), productCombinDatailModel.getSkuId());
                if (erpSubInventory != null) {
                    Long stockQuantity = erpSubInventory.getStockQuantity() != null ? erpSubInventory.getStockQuantity() : 0L;
                    productCombinDatailModel.setStockQty(stockQuantity);
                    productCombinDatailModel.setUnitCost(erpSubInventory.getUnitCost() == null ? 0D : erpSubInventory.getUnitCost().doubleValue());
                }


             /*   List<ErpInventory> erpInventoryList  = erpInventoryMapper.getInventory(warehouseId,productCombinDatailModel.getProductId(),productCombinDatailModel.getSkuId());
                for (ErpInventory e : erpInventoryList) {
                    if (e != null) {
//                        if (type == 1) { // 组装
                            int stockQuantity = e.getStockQuantity() != null ? e.getStockQuantity() : 0;
                            productCombinDatailModel.setStockQty((long) stockQuantity);
                            productCombinDatailModel.setUnitCost(e.getUnitCost() == null ? 0D : e.getUnitCost().doubleValue());
//                        }
//                        if (type == 2) { // 拆装
//                            int stockQuantity = e.getConstituteQuantity() == null ? 0 : e.getConstituteQuantity();
//                            productCombinDatailModel.setStockQty((long) stockQuantity);
//                            productCombinDatailModel.setUnitCost(e.getUnitCost() == null ? 0D : e.getUnitCost().doubleValue());
//                        }
                    }
                }*/
            }
        }

        return productCombinDatailModelList;
    }


    /**
     * 拒绝
     *
     * @param combinQuery
     * @param request
     */
    @Override
    public void reject(CombinQuery combinQuery, HttpServletRequest request) {
        ErpConstitute erpConstitute = getById(combinQuery.getId());
        erpConstitute.setStatus(ErpConstituteStatusEnums.REFUSE.getCode());
        updateById(erpConstitute);
    }

    @Override
    public void deleteByConstituteId(Long id) {
        baseMapper.deleteByConstituteId(id);
    }


//    /*
//     * 拆装商品
//     * @param combinQuery
//     * @param request
//     * @return
//     */
//    public String destuffingConstitute(CombinQuery combinQuery, HttpServletRequest request) {
//        List<ProductCombinDatailModel> productCombinDatailModelList = erpConstituteMapper.getProduct(combinQuery.getProductId());
//        for (ProductCombinDatailModel productCombinDatailModel : productCombinDatailModelList){
//            List<ErpInventory> erpInventorieList  = erpInventoryMapper.getInventory(combinQuery.getWarehouseId(),erpConstitute.getCombineId(),null);
//        }
//    }

    //    /**
//     * 拆装审批
//     *
//     * @param combinQuery
//     * @param request
//     */
//    public synchronized void destuffingApproval(CombinQuery combinQuery, HttpServletRequest request) throws Exception {
//
//        ErpConstitute erpConstitute = erpConstituteMapper.selectById(combinQuery.getId());
//
//        // 拆装单不是可审批状态
//        if (erpConstitute.getStatus() != ErpConstituteStatusEnums.CREATED.getCode().intValue()) {
//            throw new Exception("此拆装单已被审批或拒绝");
//        }
//
//        // 检查组装商品库存
//        List<ErpInventory> erpInventoryList = erpInventoryMapper.getInventory(erpConstitute.getWarehouseId(), erpConstitute.getCombineId(), null);
//
//        List<ProductCombinDatailModel> productCombinDatailModelList = erpConstituteDetailMapper.getConstituteDetail(combinQuery.getId());
//
//        if (!erpInventoryList.isEmpty()) {
//            ErpInventory erpInventory = erpInventoryList.get(0);
//            if (erpConstitute.getConstituteQty() > erpInventory.getStockQuantity()) {
//                throw new RuntimeException("组装商品库存不足");
//            } else {
//                for (ProductCombinDatailModel productCombinDatailModel : productCombinDatailModelList) {
//                    List<ErpInventory> combinDatailList = erpInventoryMapper.getInventory(erpConstitute.getWarehouseId(), productCombinDatailModel.getProductId(), productCombinDatailModel.getSkuId());
//                    if (!combinDatailList.isEmpty()) {
//                        ErpInventory erpInventory1 = combinDatailList.get(0);
//                        if (productCombinDatailModel.getUnitQty() != null) {
//
//                            //库存流水
//                            ErpInventoryHistory erpInventoryHistory = new ErpInventoryHistory();
//                            erpInventoryHistory.setWarehouseId(erpConstitute.getWarehouseId());
//                            erpInventoryHistory.setProductId(productCombinDatailModel.getProductId());
//                            erpInventoryHistory.setSkuStockId(productCombinDatailModel.getSkuId());
//                            erpInventoryHistory.setSourceId(erpConstitute.getId());//原生单号id
//                            erpInventoryHistory.setCreateTime(new Date());
//                            erpInventoryHistory.setSourceType(6);//类型为组装
//                            if ((productCombinDatailModel.getUnitQty().intValue() * erpConstitute.getConstituteQty().intValue()) != 0) {
//                                erpInventoryHistory.setBeforeQuantity(new Integer(erpInventory1.getStockQuantity()));
//                                erpInventoryHistory.setChangeQuantity((productCombinDatailModel.getUnitQty().intValue() * erpConstitute.getConstituteQty().intValue()));
//                                erpInventoryHistory.setAfterQuantity(erpInventoryHistory.getBeforeQuantity() + (productCombinDatailModel.getUnitQty().intValue() * erpConstitute.getConstituteQty().intValue()));
//                            }
//                            erpInventoryHistory.setUnitId(productCombinDatailModel.getErpUnitId());
//
//                            // 套装相关
//                            int changeConstituteStockQuantity = productCombinDatailModel.getUnitQty().intValue() * erpConstitute.getConstituteQty().intValue();
//                            int currentConstituteStockQuantity = erpInventory1.getConstituteQuantity() == null ? 0 : erpInventory1.getConstituteQuantity();
//                            if (changeConstituteStockQuantity != 0) {
//                                erpInventoryHistory.setConstituteBeforeQuantity(currentConstituteStockQuantity);
//                                erpInventoryHistory.setConstituteChangeQuantity(-changeConstituteStockQuantity);
//                                erpInventoryHistory.setConstituteAfterQuantity(currentConstituteStockQuantity - changeConstituteStockQuantity);
//                            }
//                            erpInventory1.setStockQuantity(erpInventory1.getStockQuantity() + changeConstituteStockQuantity);
//                            erpInventory1.setConstituteQuantity(currentConstituteStockQuantity - changeConstituteStockQuantity);
//
//                            erpInventoryHistoryMapper.insert(erpInventoryHistory);
//                            erpInventoryMapper.updateById(erpInventory1);
//                        }
//                    } else {
//                        // 找不到拆装单抛错
//                        throw new RuntimeException("找不到拆装单");
//                    }
//                }
//
//                //减去套装数
//                if (erpConstitute.getConstituteQty() != null) {
//                    //库存流水
//                    ErpInventoryHistory erpInventoryHistory = new ErpInventoryHistory();
//                    erpInventoryHistory.setWarehouseId(erpConstitute.getWarehouseId());
//                    erpInventoryHistory.setProductId(erpConstitute.getCombineId());
//                    erpInventoryHistory.setSourceId(erpConstitute.getId());//原生单号id
//                    erpInventoryHistory.setSourceType(6);//类型为组装
//                    erpInventoryHistory.setCreateTime(new Date());
//                    if (erpConstitute.getConstituteQty() != null && erpConstitute.getConstituteQty().intValue() != 0) {
//                        erpInventoryHistory.setBeforeQuantity(erpInventory.getStockQuantity());
//                        erpInventoryHistory.setChangeQuantity(-erpConstitute.getConstituteQty().intValue());
//                        erpInventoryHistory.setAfterQuantity(erpInventoryHistory.getBeforeQuantity() + erpInventoryHistory.getChangeQuantity());
//                    }
//                    erpInventoryHistory.setUnitId(erpConstitute.getUintId());
//                    erpInventoryHistoryMapper.insert(erpInventoryHistory);
//                    erpInventory.setStockQuantity(erpInventory.getStockQuantity() - erpConstitute.getConstituteQty().intValue());
//                    erpInventoryMapper.updateById(erpInventory);
//                }
//
//            }
//        } else {
//            throw new RuntimeException("套装商品不存在库存");
//        }
//        erpConstitute.setStatus(ErpConstituteStatusEnums.APPROVED.getCode());
//        erpConstituteMapper.updateById(erpConstitute);
//
//        destuffingApprovalUpdateRfid(erpConstitute, productCombinDatailModelList);
//
//    }
    @Override
    @Transactional
    public synchronized void destuffingApproval(CombinQuery combinQuery, HttpServletRequest request) throws Exception {

        ErpConstitute erpConstitute = getById(combinQuery.getId());

        // 拆装单不是可审批状态
        if (erpConstitute.getStatus() != ErpConstituteStatusEnums.CREATED.getCode().intValue()) {
            throw new Exception("此拆装单已被审批或拒绝");
        }

        List<ProductCombinDatailModel> productCombinDatailModelList = erpConstituteDetailMapper.getConstituteDetail(combinQuery.getId());

        int intQty;
        for (ProductCombinDatailModel productCombinDatailModel : productCombinDatailModelList) {
            if (productCombinDatailModel.getUnitQty() != null) {
                intQty = productCombinDatailModel.getUnitQty().intValue() * erpConstitute.getConstituteQty().intValue();
                //库存流水
                inventoryHandler.updateInventoryAndCreateHistory(erpConstitute.getWarehouseId(), erpConstitute.getWarehouseSubId(),
                        productCombinDatailModel.getProductId(), productCombinDatailModel.getSkuId(), ErpInventoryHistorySourceTypeEnum.DISASSEMBLY_FORM.getCode(),
                        erpConstitute.getId(), "", productCombinDatailModel.getErpUnitId(), 1, intQty, 0, -intQty);
            }
        }

        //减去套装数
        if (erpConstitute.getConstituteQty() != null) {
            //库存流水
            int stockQuantity = erpConstitute.getConstituteQty().intValue();
            inventoryHandler.updateInventoryAndCreateHistory(erpConstitute.getWarehouseId(), erpConstitute.getWarehouseSubId(),
                    erpConstitute.getCombineId(), null, ErpInventoryHistorySourceTypeEnum.DISASSEMBLY_FORM.getCode(), erpConstitute.getId(), "", erpConstitute.getUintId(),
                    1, -stockQuantity, 0, 0);
        }
        destuffingApprovalUpdateRfid(erpConstitute, productCombinDatailModelList);
        erpConstitute.setStatus(ErpConstituteStatusEnums.APPROVED.getCode());
        updateById(erpConstitute);


    }

    /**
     * 拆装后，更新单品商品的类型（更新为普通商品）和是否已组装状态（更新为未组装）
     * 套装商品RFID 更新状态为"已报损"
     *
     * @param erpConstitute
     * @param productCombinDatailModelList
     */
    public void destuffingApprovalUpdateRfid(ErpConstitute erpConstitute, List<ProductCombinDatailModel> productCombinDatailModelList) throws Exception {
        Date now = new Date();
        ErpWarehouseProductsForm queryForm = new ErpWarehouseProductsForm();
        queryForm.setWarehouseId(erpConstitute.getWarehouseId());
        queryForm.setProductId(erpConstitute.getCombineId());
        queryForm.setStatus(WarehouseProductsStatusEnum.TO_SALE.getCode());
        queryForm.setWarehouseProductType(WarehouseProductTypeEnum.COMMON.getCode());
        queryForm.setOrderField("idAsc");
        /*
         *  获取被拆装商品的RFID记录
         */
        List<ErpWarehouseProducts> constituteRfidList = warehouseProductsService.getListByForm(queryForm);

        if (constituteRfidList == null
                || constituteRfidList.size() < erpConstitute.getConstituteQty()) {
            throw new Exception("拆装数量比RFID记录数量多");
        }

        List<ErpConstituteProductRfid> erpConstituteProductRfidList = new ArrayList<>();
        ErpConstituteProductRfid erpConstituteProductRfid;

        /*
         * 只操作对应拆装数量的套装RFID记录
         */
        //被组装的单品商品RFID
        List<ErpWarehouseProducts> updateConstituteRfidList = new ArrayList<>();
        List<ErpWarehouseProducts> productRfidList = new ArrayList<>();
        List<ErpWarehouseProducts> listTemp;
        for (int i = 0; i < erpConstitute.getConstituteQty(); i++) {
            listTemp = warehouseProductsService.getListByConstituteRfid(constituteRfidList.get(i).getId());
            updateConstituteRfidList.add(constituteRfidList.get(i));
            productRfidList.addAll(listTemp);
            for (ErpWarehouseProducts productRfid : listTemp) {
                erpConstituteProductRfid = new ErpConstituteProductRfid();
                erpConstituteProductRfid.setType(ConstituteTypeEnums.RESOLUTION.getCode());
                erpConstituteProductRfid.setWarehouseProductId(productRfid.getId());
                erpConstituteProductRfid.setSetWarehouseProductId(constituteRfidList.get(i).getId());
                erpConstituteProductRfid.setConstituteId(erpConstitute.getId());
                for (ProductCombinDatailModel combinDetail : productCombinDatailModelList) {
                    if (productRfid.getProductId().compareTo(combinDetail.getProductId()) == 0
                            || ((productRfid.getSkuStockId() == null && combinDetail.getSkuId() == null)
                            || (productRfid.getSkuStockId() != null && combinDetail.getSkuId() != null
                            && productRfid.getSkuStockId().compareTo(combinDetail.getSkuId()) == 0))) {
                        erpConstituteProductRfid.setConstituteDetailId(combinDetail.getId());
                        break;
                    }
                }

                erpConstituteProductRfidList.add(erpConstituteProductRfid);
            }
        }

        //将套装商品状态改为已报损
        for (ErpWarehouseProducts productRfid : updateConstituteRfidList) {
            warehouseProductsService.lambdaUpdate().eq(ErpWarehouseProducts::getId, productRfid.getId())
                    .set(ErpWarehouseProducts::getStatus, WarehouseProductsStatusEnum.ERROR.getCode())
                    .set(ErpWarehouseProducts::getUpdateTime, now)
                    .set(ErpWarehouseProducts::getAssemblyOrDisassemblyTime, now)
                    .update();
        }


        //更新组装单品RFID，将其设为未被组装，普通商品
        for (ErpWarehouseProducts productRfid : productRfidList) {

            warehouseProductsService.lambdaUpdate().eq(ErpWarehouseProducts::getId, productRfid.getId())
                    .set(ErpWarehouseProducts::getWarehouseProductType, WarehouseProductTypeEnum.COMMON.getCode())
                    .set(ErpWarehouseProducts::getStatus, WarehouseProductsStatusEnum.TO_SALE.getCode())
                    .set(ErpWarehouseProducts::getIsAssembled, WarehouseProductsIsAssembledEnum.NO.getCode())
                    .set(ErpWarehouseProducts::getLiquidationStatus, WarehouseProductsLiquidationStatusEnum.PENDING.getCode())
                    .set(ErpWarehouseProducts::getUpdateTime, now)
                    .update();
        }

        /*
         * 插入拆装套装商品与单品商品的关联
         */
        for (ErpConstituteProductRfid newRecord : erpConstituteProductRfidList) {
            erpConstituteProductRfidMapper.insert(newRecord);
        }


    }
//
//    /**
//     * 审批（组装）
//     *
//     * @param combinQuery
//     * @param request
//     */
//    @Override
//    @Transactional
//    public synchronized void approval(CombinQuery combinQuery, HttpServletRequest request) throws Exception{
//
//        ErpConstitute erpConstitute = erpConstituteMapper.selectById(combinQuery.getId());
//
//        // 此组装单已被审批或拒绝
//		if (erpConstitute.getStatus() != ErpConstituteStatusEnums.CREATED.getCode().intValue()) {
//			throw new Exception("此组装单已被审批或拒绝");
//        }
//
//        erpConstitute.setStatus(ErpConstituteStatusEnums.APPROVED.getCode());
//
//        // 检查套装商品库存表
//		List<ErpInventory> erpInventorieList = erpInventoryMapper.getInventory(erpConstitute.getWarehouseId(), erpConstitute.getCombineId(), null);
//        // 移动平均价有变化的组装商品库存记录
//        List<ErpInventory> operateInventoryList = new ArrayList<ErpInventory>();
//
//        List<ProductCombinDatailModel> productCombinDatailModelList = erpConstituteDetailMapper.getConstituteDetail(combinQuery.getId());
//
//		if (!erpInventorieList.isEmpty()) {
//
//			for (ProductCombinDatailModel productCombinDatailModel : productCombinDatailModelList) {
//				log.info("productCombinDatailModel : " + productCombinDatailModel.toString());
////                List<ErpInventory> combinDatailList  = erpInventoryMapper.getInventory(erpConstitute.getWarehouseId(),productCombinDatailModel.getProductId(),productCombinDatailModel.getSkuId());
//				//查找套装明细库存
//				ErpInventory erpInventory = getInventory(erpConstitute.getWarehouseId(), productCombinDatailModel.getProductId(), productCombinDatailModel.getSkuId());
//				if (erpInventory != null) {
//					log.info("get inventory  : " + erpInventory.toString());
//					if (erpInventory.getStockQuantity() >= (productCombinDatailModel.getUnitQty().intValue() * erpConstitute.getConstituteQty().intValue())) {
//                        //添加套装商品库存流水
//                        ErpInventoryHistory erpInventoryHistory = new ErpInventoryHistory();
//                        erpInventoryHistory.setWarehouseId(erpConstitute.getWarehouseId());
//                        erpInventoryHistory.setProductId(productCombinDatailModel.getProductId());
//                        erpInventoryHistory.setSkuStockId(productCombinDatailModel.getSkuId());
//                        erpInventoryHistory.setSourceId(erpConstitute.getId());//原生单号id
//                        erpInventoryHistory.setSourceType(5);//类型为组装
//                        erpInventoryHistory.setCreateTime(new Date());
//                        if (productCombinDatailModel.getUnitQty()!= null || productCombinDatailModel.getUnitQty() != 0){
//                            erpInventoryHistory.setBeforeQuantity(erpInventory.getStockQuantity());
//                            erpInventoryHistory.setChangeQuantity(-(productCombinDatailModel.getUnitQty().intValue()*erpConstitute.getConstituteQty().intValue()));
//                            erpInventoryHistory.setAfterQuantity(erpInventoryHistory.getBeforeQuantity() + erpInventoryHistory.getChangeQuantity());
//                        }
//                        erpInventoryHistory.setUnitId(productCombinDatailModel.getErpUnitId());
//
//                        int changeConstituteStockQuantity = productCombinDatailModel.getUnitQty().intValue() * erpConstitute.getConstituteQty().intValue();
//                        int currentConstituteStockQuantity = erpInventory.getConstituteQuantity() == null ? 0 : erpInventory.getConstituteQuantity();
//                        if (changeConstituteStockQuantity != 0) {
//                            erpInventoryHistory.setConstituteBeforeQuantity(currentConstituteStockQuantity);
//                            erpInventoryHistory.setConstituteChangeQuantity(changeConstituteStockQuantity);
//                            erpInventoryHistory.setConstituteAfterQuantity(currentConstituteStockQuantity + changeConstituteStockQuantity);
//                        }
//                        erpInventory.setStockQuantity(erpInventory.getStockQuantity() - changeConstituteStockQuantity);
//                        erpInventory.setConstituteQuantity(currentConstituteStockQuantity + changeConstituteStockQuantity);
//
//                        iErpInventoryHistoryService.save(erpInventoryHistory);
//                        erpInventoryMapper.updateById(erpInventory);
//                    }else{
//                        throw new Exception("商品名称为:["+productCombinDatailModel.getProductName()+"]的商品，库存不足");
//                    }
//
//                }else {
//                    throw new Exception("商品名称为:["+productCombinDatailModel.getProductName()+"]的商品，库存不存在");
//                }
//            }
//
//			/**
//			 * 更新套装商品库存
//			 */
//            ErpInventoryHistory erpInventoryHistory = new ErpInventoryHistory();
//			for (ErpInventory erpInventory : erpInventorieList) {
//				log.info("get combine inventory  : " + erpInventory.toString());
//                if (erpConstitute.getConstituteQty()!= null){
//                    if (erpConstitute.getConstituteQty()!= null || erpConstitute.getConstituteQty() != 0){
//                        erpInventoryHistory.setBeforeQuantity(erpInventory.getStockQuantity());
//                    }
//                    //计算移动平均
//					BigDecimal stockQuantity = erpInventory.getStockQuantity() != null
//							? BigDecimal.valueOf(erpInventory.getStockQuantity()) : BigDecimal.ZERO;
//					BigDecimal oldUnitCost = erpInventory.getUnitCost() != null
//							? erpInventory.getUnitCost() : BigDecimal.ZERO;
//					BigDecimal inNumber = erpConstitute.getConstituteQty() != null
//							? BigDecimal.valueOf(erpConstitute.getConstituteQty()) : BigDecimal.ZERO;
//					BigDecimal price = erpConstitute.getUnitCost() != null ? erpConstitute.getUnitCost() : BigDecimal.ZERO;
//                    BigDecimal unitCost;
//                    if (stockQuantity.add(inNumber).compareTo(BigDecimal.ZERO) == 0){
////                        unitCost = ((stockQuantity) * oldUnitCost + inNumber * price);
//                    	unitCost = stockQuantity.multiply(oldUnitCost).add(inNumber.multiply(price));
//                    }else{
////                        unitCost =((stockQuantity) * oldUnitCost + inNumber * price) / ((stockQuantity) + inNumber);
//                    	unitCost = (stockQuantity.multiply(oldUnitCost).add(inNumber.multiply(price))).divide(stockQuantity.add(inNumber), 2, RoundingMode.HALF_UP);
//                    }
//                    erpInventory.setStockQuantity(erpInventory.getStockQuantity() + erpConstitute.getConstituteQty().intValue() );
//                    erpInventory.setUnitCost(unitCost);
//                }
//                erpInventory.setProductType(1);//套装商品
//                operateInventoryList.add(erpInventory);
//                erpInventoryMapper.updateById(erpInventory);
//            }
//            //组装单套装商品库存流水
//            erpInventoryHistory.setWarehouseId(erpConstitute.getWarehouseId());
//            erpInventoryHistory.setProductId(erpConstitute.getCombineId());
//            erpInventoryHistory.setSourceId(erpConstitute.getId());//原生单号id
//            erpInventoryHistory.setSourceType(5);//类型为组装
//            erpInventoryHistory.setCreateTime(new Date());
//            erpInventoryHistory.setUnitId(erpConstitute.getUintId());
//            if (erpConstitute.getConstituteQty()!= null || erpConstitute.getConstituteQty() != 0){
//                erpInventoryHistory.setChangeQuantity(erpConstitute.getConstituteQty().intValue());
//                erpInventoryHistory.setAfterQuantity(erpInventoryHistory.getBeforeQuantity() + erpInventoryHistory.getChangeQuantity());
//            }
////            if (combinQuery.getErpUnitId() != null){
////                erpInventoryHistory.setUnitId(combinQuery.getErpUnitId().longValue());
////            }
//            log.info("add iventory history   : " + erpInventoryHistory.toString());
//            iErpInventoryHistoryService.save(erpInventoryHistory);
//
//        } else {
//
//			for (ProductCombinDatailModel productCombinDatailModel : productCombinDatailModelList) {
//				//获取明细商品库存
//            	ErpInventory erpInventory = getInventory(erpConstitute.getWarehouseId(),productCombinDatailModel.getProductId(),
//                																	productCombinDatailModel.getSkuId());
//
//				if (erpInventory != null) {
//					log.info("add detail inventory    : " + erpInventory.toString());
//                    if (erpInventory.getStockQuantity() >= (productCombinDatailModel.getUnitQty().intValue()*erpConstitute.getConstituteQty().intValue())){
//                        //添加库存流水
//                        ErpInventoryHistory erpInventoryHistory = new ErpInventoryHistory();
//                        erpInventoryHistory.setWarehouseId(erpConstitute.getWarehouseId());
//                        erpInventoryHistory.setProductId(productCombinDatailModel.getProductId());
//                        erpInventoryHistory.setSkuStockId(productCombinDatailModel.getSkuId());
//                        erpInventoryHistory.setSourceId(erpConstitute.getId());//原生单号id
//                        erpInventoryHistory.setSourceType(5);//类型为组装
//                        erpInventoryHistory.setCreateTime(new Date());
//                        if (productCombinDatailModel.getUnitQty()!= null || productCombinDatailModel.getUnitQty() != 0){
//                            erpInventoryHistory.setBeforeQuantity(erpInventory.getStockQuantity());
//                            erpInventoryHistory.setChangeQuantity(-(productCombinDatailModel.getUnitQty().intValue()*erpConstitute.getConstituteQty().intValue()));
//                            erpInventoryHistory.setAfterQuantity(erpInventoryHistory.getBeforeQuantity() + erpInventoryHistory.getChangeQuantity());
//                        }
//
//                        erpInventoryHistory.setUnitId(productCombinDatailModel.getErpUnitId());
//                        iErpInventoryHistoryService.save(erpInventoryHistory);
//
//                        int changeConstituteStockQuantity = productCombinDatailModel.getUnitQty().intValue() * erpConstitute.getConstituteQty().intValue();
//                        int currentConstituteStockQuantity = erpInventory.getConstituteQuantity() == null ? 0 : erpInventory.getConstituteQuantity();
//                        erpInventory.setStockQuantity(erpInventory.getStockQuantity() - changeConstituteStockQuantity);
//                        erpInventory.setConstituteQuantity(currentConstituteStockQuantity + changeConstituteStockQuantity);
//
//                        erpInventoryMapper.updateById(erpInventory);
//                    }else{
//                        throw new Exception("商品名称为:["+productCombinDatailModel.getProductName()+"]的商品，库存不足");
//                    }
//
//                }else {
//                    throw new Exception("商品名称为:["+productCombinDatailModel.getProductName()+"]的商品，库存不存在");
//                }
//            }
//
//
//            //如果库存不存在则新增一条
//            ErpInventory erpInventory = new ErpInventory();
//            erpInventory.setProductType(1);//套装商品
//            if (erpConstitute.getConstituteQty()!=null){
//                erpInventory.setStockQuantity(erpConstitute.getConstituteQty().intValue());
//                erpInventory.setLockQuantity(0);
//                erpInventory.setConstituteQuantity(0);
//                erpInventory.setLastCheckQuantity(0);
//                erpInventory.setLastCheckLockQuantity(0);
//                erpInventory.setLastCheckConstituteQuantity(0);
//                erpInventory.setWarehouseId(erpConstitute.getWarehouseId());
//                erpInventory.setUnitId(erpConstitute.getUintId());
//                erpInventory.setProductId(erpConstitute.getCombineId());
//            }
//
//            //计算移动平均
//            Integer stockQuantity = erpInventory.getStockQuantity() != null ? erpInventory.getStockQuantity():0;
//            Double oldUnitCost = 0D;
//            Integer inNumber  = erpConstitute.getConstituteQty() != null ?  erpConstitute.getConstituteQty().intValue():0;
//            BigDecimal price = erpConstitute.getUnitCost() != null ? erpConstitute.getUnitCost()  : BigDecimal.ZERO;
////            Double unitCost;
////            if (((stockQuantity) + inNumber) == 0){
////                unitCost = ((stockQuantity) * oldUnitCost + inNumber * price);
////            }else{
////                unitCost =((stockQuantity) * oldUnitCost + inNumber * price) / ((stockQuantity) + inNumber);
////            }
//            erpInventory.setUnitCost(erpConstitute.getUnitCost());
//            operateInventoryList.add(erpInventory);
//
//            log.info("add new iventory : " + erpInventory);
//            erpInventoryMapper.insert(erpInventory);
//
//            //添加库存流水
//            ErpInventoryHistory erpInventoryHistory = new ErpInventoryHistory();
//            erpInventoryHistory.setWarehouseId(erpConstitute.getWarehouseId());
//            erpInventoryHistory.setProductId(erpConstitute.getCombineId());
//            erpInventoryHistory.setSourceId(erpConstitute.getId());//原生单号id
//            erpInventoryHistory.setSourceType(5);//类型为组装
//            erpInventoryHistory.setCreateTime(new Date());
//            if (erpConstitute.getConstituteQty()!= null || erpConstitute.getConstituteQty() != 0){
//                erpInventoryHistory.setBeforeQuantity(0);
//                erpInventoryHistory.setChangeQuantity(erpConstitute.getConstituteQty().intValue());
//                erpInventoryHistory.setAfterQuantity(erpInventoryHistory.getBeforeQuantity() + erpInventoryHistory.getChangeQuantity());
//            }
////            if (combinQuery.getErpUnitId() != null){
////                erpInventoryHistory.setUnitId(combinQuery.getErpUnitId().longValue());
////            }
//            erpInventoryHistory.setUnitId(erpConstitute.getUintId());
//
//            log.info("add new iventory history : " + erpInventoryHistory);
//            iErpInventoryHistoryService.save(erpInventoryHistory);
//        }
//        erpConstituteMapper.updateById(erpConstitute);
//
//        // 商品移动平均价高于售价时，将商品状态设为下架
////        stockInService.setProductStatusDown(operateInventoryList);
//
//        //创建并更新RFID相关记录
//        approveUpdateRfidInfo(erpConstitute, productCombinDatailModelList);
//
//    }
    public synchronized void approval(CombinQuery combinQuery, HttpServletRequest request) throws Exception {

        ErpConstitute erpConstitute = getById(combinQuery.getId());

        // 此组装单已被审批或拒绝
        if (erpConstitute.getStatus() != ErpConstituteStatusEnums.CREATED.getCode().intValue()) {
            throw new Exception("此组装单已被审批或拒绝");
        }

        erpConstitute.setStatus(ErpConstituteStatusEnums.APPROVED.getCode());
        List<ProductCombinDatailModel> productCombinDatailModelList = erpConstituteDetailMapper.getConstituteDetail(combinQuery.getId());


        for (ProductCombinDatailModel productCombinDatailModel : productCombinDatailModelList) {
            log.info("productCombinDatailModel : " + productCombinDatailModel.toString());
            int intQty = productCombinDatailModel.getUnitQty().intValue() * erpConstitute.getConstituteQty().intValue();
            //查找套装明细库存
            inventoryHandler.updateInventoryAndCreateHistory(erpConstitute.getWarehouseId(), erpConstitute.getWarehouseSubId(),
                    productCombinDatailModel.getProductId(), productCombinDatailModel.getSkuId(), 5, erpConstitute.getId(),
                    "", productCombinDatailModel.getErpUnitId(), 1, -intQty, 0, intQty);

        }

        /*
          更新套装商品库存
         */
        int stockQuantity = erpConstitute.getConstituteQty().intValue();
        inventoryHandler.updateInventoryAndCalCost(erpConstitute.getWarehouseId(), erpConstitute.getWarehouseSubId(),
                erpConstitute.getCombineId(), null, 5, erpConstitute.getId(), "", erpConstitute.getUintId(),
                1, stockQuantity, 0, erpConstitute.getUnitCost());


        updateById(erpConstitute);

        // 商品移动平均价高于售价时，将商品状态设为下架
//        stockInService.setProductStatusDown(operateInventoryList);

        //创建并更新RFID相关记录
        approveUpdateRfidInfo(erpConstitute, productCombinDatailModelList);

    }

//    /**
//     * 生成套装商品的RFID 记录，并关联单品商品的RFID
//     *
//     * @param erpConstitute
//     * @param detailModelList
//     */
//    @DLock(key = __REDACTED_SECRET__)
//    public void approveUpdateRfidInfo(ErpConstitute erpConstitute, List<ProductCombinDatailModel> detailModelList) {
//    	ErpWarehouseProducts constituteRfid = new ErpWarehouseProducts();
//        ErpWarehouse warehouse = warehouseMapper.selectById(erpConstitute.getWarehouseId());
//        constituteRfid.setWarehouseId(erpConstitute.getWarehouseId());
//    	constituteRfid.setStockInTime(new Date());
//    	/**
//    	 * 进仓时间，进仓单号，填的是组装单号和组装单审批时间
//    	 */
//    	constituteRfid.setStockInId(erpConstitute.getId());
//    	constituteRfid.setProductId(erpConstitute.getCombineId());
//    	constituteRfid.setSkuStockId(null);
//    	constituteRfid.setSkuDesc(null);
//    	constituteRfid.setUnitId(erpConstitute.getUintId());
//    	constituteRfid.setCreateTime(constituteRfid.getStockInTime());
//    	constituteRfid.setUpdateTime(constituteRfid.getStockInTime());
//    	constituteRfid.setStatus(WarehouseProductsStatusEnum.TO_SALE.getCode());
//    	constituteRfid.setLiquidationStatus(WarehouseProductsLiquidationStatusEnum.PENDING.getCode());
//    	constituteRfid.setIsAssembled(WarehouseProductsIsAssembledEnum.NO.getCode());
//    	constituteRfid.setWarehouseProductType(WarehouseProductTypeEnum.COMMON.getCode());
//
//    	/**
//    	 * RFID商品进货价格和商品成本价格都设为套状商品的单位成本价格
//    	 */
//    	constituteRfid.setInPrice(erpConstitute.getUnitCost());
//    	constituteRfid.setCostPrice(erpConstitute.getUnitCost());
//
//    	if (WarehouseTypeEnum.OVERSEAS.getCode().equals(warehouse.getType())) {
//    		constituteRfid.setInCurrency("HKD");
//    		constituteRfid.setCostPriceCurrency("HKD");
//    	} else {
//    		constituteRfid.setInCurrency("CNY");
//    		constituteRfid.setCostPriceCurrency("CNY");
//    	}
//
//    	//套装商品RFID 列表
//    	List<ErpWarehouseProducts> rifidNewList = new ArrayList<>();
//    	ErpWarehouseProducts rfidNew;
//    	for (int i = 0; i < erpConstitute.getConstituteQty().intValue(); i++) {
//    		rfidNew = new ErpWarehouseProducts();
//    		BeanUtils.copyProperties(constituteRfid, rfidNew);
//    		rfidNew.setRfid("SET-"+ erpConstitute.getId()+ "-" + erpConstitute.getWarehouseId() +"-" +erpConstitute.getCombineId() + "-" + String.format("%05d", i));
//    		rfidNew.setProductCode("SET-"+ erpConstitute.getId()+ "-" + erpConstitute.getWarehouseId() +"-" +erpConstitute.getCombineId() + "-" + String.format("%05d", i));
//    		rfidNew.setAssemblyOrDisassemblyTime(constituteRfid.getStockInTime());
//    		log.info("new add set RFID : " + rfidNew.toString());
//    		rifidNewList.add(rfidNew);
//    	}
//    	/**
//    	 * 新增套装商品的RFID 记录
//    	 */
//    	warehouseProductsService.saveBatch(rifidNewList);
//
//    	//套装商品与单品的RFID 关联表
//    	List<ErpConstituteProductRfid> erpConstituteProductRfidList = new ArrayList<>();
//    	ErpConstituteProductRfid erpConstituteProductRfid ;
//
//    	//被组装的单品商品对应的RFID 列表
//    	List<ErpWarehouseProducts> productLsit;
//    	List<Long> usedRfidList = new ArrayList<>();//已被使用的RFID LIST
//    	//此次被组装的RFID
//    	List<ErpWarehouseProducts> constituteProductLsit = new ArrayList<>();
//
//    	ErpWarehouseProductsForm queryForm = new ErpWarehouseProductsForm();
//    	queryForm.setWarehouseId(erpConstitute.getWarehouseId());
//    	queryForm.setIsAssembled(WarehouseProductsIsAssembledEnum.NO.getCode());
//    	queryForm.setWarehouseProductType(WarehouseProductTypeEnum.COMMON.getCode());
//    	queryForm.setStatus(WarehouseProductsStatusEnum.TO_SALE.getCode());
//    	Map<String, Long> usedRfidMap = new HashMap<>();
//    	ErpWarehouseProducts rfidRecordTemp;
//    	//循环每一个套装商品的RFID
//    	for (ErpWarehouseProducts constituteRfidRecord : rifidNewList) {
//    		//循环每一个套装中每一种商品
//        	for (ProductCombinDatailModel combinDetail : detailModelList) {
//        		queryForm.setProductId(combinDetail.getProductId());
//            	queryForm.setSkuStockId(combinDetail.getSkuId());
//            	productLsit = warehouseProductsService.getListByForm(queryForm);
//
//            	if (CollectionUtils.isEmpty(productLsit)) {
//            		throw new RuntimeException("找不到可进行组装的单品RFID: " + queryForm.toString());
//            	}
//            	//循环每一种商单品品的组装数量
//                int unitQty=combinDetail.getUnitQty().intValue();
//            	for (int productIdx = 0; productIdx <unitQty ; productIdx++ ) {
//            		rfidRecordTemp = productLsit.get(productIdx);
//            		rfidRecordTemp = getOther(rfidRecordTemp, productLsit, usedRfidList);
////            		if (usedRfidMap.containsKey(rfidRecordTemp.getRfid())) {
////            			//找到未用过的单品RFID进行组装
////            			for (ErpWarehouseProducts temp : productLsit) {
////            				if (usedRfidMap.containsKey(temp.getRfid())) {
////            					continue;
////            				}
////            				rfidRecordTemp = temp;
////            				break;
////            			}
////            		} else {
////            			usedRfidMap.put(rfidRecordTemp.getRfid(), rfidRecordTemp.getId());
////            		}
//
//
//            		erpConstituteProductRfid = new ErpConstituteProductRfid();
//            		erpConstituteProductRfid.setType(ConstituteTypeEnums.ASSEMBLE.getCode());
//            		erpConstituteProductRfid.setSetWarehouseProductId(constituteRfidRecord.getId());
//            		erpConstituteProductRfid.setWarehouseProductId(rfidRecordTemp.getId());
//            		erpConstituteProductRfid.setConstituteId(erpConstitute.getId());
//            		erpConstituteProductRfid.setConstituteDetailId(combinDetail.getId());
//            		erpConstituteProductRfidList.add(erpConstituteProductRfid);
//            		usedRfidList.add(rfidRecordTemp.getId());
//            		log.info("add : erpConstituteProductRfid " + erpConstituteProductRfid.toString());
//            		constituteProductLsit.add(rfidRecordTemp);
//            	}
//        	}
//    	}
//
//
//    	/**
//    	 * 更新被组装的单品商品RFID记录
//    	 */
//    	Date now = new Date();
//    	for (ErpWarehouseProducts rfidRecord : constituteProductLsit) {
//            Long logId = this.rfidStatusLogTools.save(rfidRecord,"组装(原)", RfidStatusLogOperateTypeEnum.ASSEMBLY_OR_DISASSEMBLY.getCode(),erpConstitute.getId().toString());
//    		rfidRecord.setIsAssembled(WarehouseProductsIsAssembledEnum.YES.getCode());
//    		rfidRecord.setWarehouseProductType(WarehouseProductTypeEnum.COMBIN.getCode());
//    		rfidRecord.setStatus(WarehouseProductsStatusEnum.ASSEMBLED.getCode());
//    		rfidRecord.setUpdateTime(now);
//    		log.info("update RFID in RFID : " + rfidRecord.toString());
//            this.rfidStatusLogTools.save(rfidRecord,"组装(新)", RfidStatusLogOperateTypeEnum.ASSEMBLY_OR_DISASSEMBLY.getCode(),erpConstitute.getId().toString(),logId);
//    	}
//    	warehouseProductsService.updateBatchById(constituteProductLsit);
//
//    	/**
//    	 * 插入套状商品与单品商品的关联
//    	 */
//    	for (ErpConstituteProductRfid newRecord : erpConstituteProductRfidList) {
//    		erpConstituteProductRfidMapper.insert(newRecord);
//    	}
//
//
//    }
    private void approveUpdateRfidInfo(ErpConstitute erpConstitute, List<ProductCombinDatailModel> detailModelList) {
        ErpWarehouseProducts constituteRfid = new ErpWarehouseProducts();
        constituteRfid.setWarehouseId(erpConstitute.getWarehouseId());
        constituteRfid.setWarehouseSubId(erpConstitute.getWarehouseSubId());
        constituteRfid.setStockInTime(new Date());
        /*
          进仓时间，进仓单号，填的是组装单号和组装单审批时间
         */
        constituteRfid.setStockInId(erpConstitute.getId());
        constituteRfid.setProductId(erpConstitute.getCombineId());
        constituteRfid.setSkuStockId(null);
        constituteRfid.setSkuDesc(null);
        constituteRfid.setUnitId(erpConstitute.getUintId());
        constituteRfid.setCreateTime(constituteRfid.getStockInTime());
        constituteRfid.setUpdateTime(constituteRfid.getStockInTime());
        constituteRfid.setStatus(WarehouseProductsStatusEnum.TO_SALE.getCode());
        constituteRfid.setLiquidationStatus(WarehouseProductsLiquidationStatusEnum.PENDING.getCode());
        constituteRfid.setIsAssembled(WarehouseProductsIsAssembledEnum.NO.getCode());
        constituteRfid.setWarehouseProductType(WarehouseProductTypeEnum.COMMON.getCode());

        /*
          RFID商品进货价格和商品成本价格都设为套状商品的单位成本价格
         */
        constituteRfid.setInPrice(erpConstitute.getUnitCost());
        constituteRfid.setCostPrice(erpConstitute.getUnitCost());

//        if (WarehouseTypeEnum.OVERSEAS.getCode().equals(warehouse.getType())) {
//            constituteRfid.setInCurrency(ErpCommonUtil.HKD);
//            constituteRfid.setCostPriceCurrency(ErpCommonUtil.HKD);
//        } else {
//            constituteRfid.setInCurrency(ErpCommonUtil.CNY);
//            constituteRfid.setCostPriceCurrency(ErpCommonUtil.CNY);
//        }
        constituteRfid.setInCurrency(platformCurrency);
        constituteRfid.setCostPriceCurrency(platformCurrency);
        //套装商品RFID 列表
        List<ErpWarehouseProducts> rifidNewList = new ArrayList<>();
        ErpWarehouseProducts rfidNew;
        int ConstituteQty = erpConstitute.getConstituteQty().intValue();
        for (int i = 0; i < ConstituteQty; i++) {
            rfidNew = new ErpWarehouseProducts();
            BeanUtils.copyProperties(constituteRfid, rfidNew);
            rfidNew.setRfid("SET-" + erpConstitute.getId() + "-" + erpConstitute.getWarehouseId() + "-" + erpConstitute.getCombineId() + "-" + String.format("%05d", i));
            rfidNew.setProductCode("SET-" + erpConstitute.getId() + "-" + erpConstitute.getWarehouseId() + "-" + erpConstitute.getCombineId() + "-" + String.format("%05d", i));
            rfidNew.setAssemblyOrDisassemblyTime(constituteRfid.getStockInTime());
            log.info("new add set RFID : " + rfidNew);
            rifidNewList.add(rfidNew);
        }
        /*
          新增套装商品的RFID 记录
         */
        warehouseProductsService.saveBatch(rifidNewList);

        //套装商品与单品的RFID 关联表
        List<ErpConstituteProductRfid> erpConstituteProductRfidList = new ArrayList<>();
        ErpConstituteProductRfid erpConstituteProductRfid;

        //被组装的单品商品对应的RFID 列表
        List<ErpWarehouseProducts> productLsit;
        //此次被组装的RFID
        List<ErpWarehouseProducts> constituteProductLsit = new ArrayList<>();

        ErpWarehouseProductsForm queryForm = new ErpWarehouseProductsForm();
        queryForm.setWarehouseId(erpConstitute.getWarehouseId());
        queryForm.setWarehouseSubId(erpConstitute.getWarehouseSubId());
        queryForm.setIsAssembled(WarehouseProductsIsAssembledEnum.NO.getCode());
        queryForm.setWarehouseProductType(WarehouseProductTypeEnum.COMMON.getCode());
        queryForm.setStatus(WarehouseProductsStatusEnum.TO_SALE.getCode());
        ErpWarehouseProducts rfidRecordTemp;
        Date now = new Date();
        //循环每一个套装中每一种商品
        for (ProductCombinDatailModel combinDetail : detailModelList) {
            int unitQty = combinDetail.getUnitQty().intValue();
            int totalQty = ConstituteQty * unitQty;
            queryForm.setProductId(combinDetail.getProductId());
            queryForm.setSkuStockId(combinDetail.getSkuId());
            productLsit = warehouseProductsService.getListByForm(queryForm);

            if (CollectionUtils.isEmpty(productLsit)) {
                throw new RuntimeException("找不到可进行组装的单品RFID: " + queryForm);
            }
            if (productLsit.size() < totalQty) {
                throw new RuntimeException("可进行组装的单品: " + combinDetail.getProductId() + "数量不足");
            }
            //循环每一种商单品品的组装数量
            int combinProductIndex = -1;
            for (int productIdx = 0; productIdx < totalQty; productIdx++) {
                rfidRecordTemp = productLsit.get(productIdx);
                if (productIdx % unitQty == 0) {
                    combinProductIndex++;
                }
                rfidNew = rifidNewList.get(combinProductIndex);
                erpConstituteProductRfid = new ErpConstituteProductRfid();
                erpConstituteProductRfid.setType(ConstituteTypeEnums.ASSEMBLE.getCode());
                erpConstituteProductRfid.setSetWarehouseProductId(rfidNew.getId());
                erpConstituteProductRfid.setWarehouseProductId(rfidRecordTemp.getId());
                erpConstituteProductRfid.setConstituteId(erpConstitute.getId());
                erpConstituteProductRfid.setConstituteDetailId(combinDetail.getId());
                erpConstituteProductRfidList.add(erpConstituteProductRfid);
                log.info("add : erpConstituteProductRfid " + erpConstituteProductRfid);

                Long logId = this.rfidStatusLogTools.save(rfidRecordTemp, "组装(原)", RfidStatusLogOperateTypeEnum.ASSEMBLY_OR_DISASSEMBLY.getCode(), erpConstitute.getId().toString());
                rfidRecordTemp.setIsAssembled(WarehouseProductsIsAssembledEnum.YES.getCode());
                rfidRecordTemp.setWarehouseProductType(WarehouseProductTypeEnum.COMBIN.getCode());
                rfidRecordTemp.setStatus(WarehouseProductsStatusEnum.ASSEMBLED.getCode());
                rfidRecordTemp.setUpdateTime(now);
                this.rfidStatusLogTools.save(rfidRecordTemp, "组装(新)", RfidStatusLogOperateTypeEnum.ASSEMBLY_OR_DISASSEMBLY.getCode(), erpConstitute.getId().toString(), logId);

                constituteProductLsit.add(rfidRecordTemp);

            }
        }
//        /**
//         * 更新被组装的单品商品RFID记录
//         */
//
//        for (ErpWarehouseProducts rfidRecord : constituteProductLsit) {
//            Long logId = this.rfidStatusLogTools.save(rfidRecord,"组装(原)", RfidStatusLogOperateTypeEnum.ASSEMBLY_OR_DISASSEMBLY.getCode(),erpConstitute.getId().toString());
//            rfidRecord.setIsAssembled(WarehouseProductsIsAssembledEnum.YES.getCode());
//            rfidRecord.setWarehouseProductType(WarehouseProductTypeEnum.COMBIN.getCode());
//            rfidRecord.setStatus(WarehouseProductsStatusEnum.ASSEMBLED.getCode());
//            rfidRecord.setUpdateTime(now);
//            log.info("update RFID in RFID : " + rfidRecord.toString());
//            this.rfidStatusLogTools.save(rfidRecord,"组装(新)", RfidStatusLogOperateTypeEnum.ASSEMBLY_OR_DISASSEMBLY.getCode(),erpConstitute.getId().toString(),logId);
//        }
        warehouseProductsService.updateBatchById(constituteProductLsit);

        /*
          插入套状商品与单品商品的关联
         */
        for (ErpConstituteProductRfid newRecord : erpConstituteProductRfidList) {
            erpConstituteProductRfidMapper.insert(newRecord);
        }

    }

//    private ErpWarehouseProducts getOther(ErpWarehouseProducts curRfid,
//    		List<ErpWarehouseProducts> productList,
//    		List<Long> usedRfidList) {
//    	if (CollectionUtils.isEmpty(usedRfidList)) {
//    		return curRfid;
//    	}
//
//
//		for (ErpWarehouseProducts rfid : productList) {
//			if (!usedRfidList.contains(rfid.getId())) {
//				return rfid;
//			}
//    	}
//
//
//
//    	return curRfid;
//    }

    /**
     * 修改
     *
     * @param combinQuery
     * @param request
     */
    @Override
    public void updateCombin(CombinQuery combinQuery, HttpServletRequest request) {
        ErpConstitute erpConstitute = getById(combinQuery.getId());
//        erpConstitute.setWarehouseId(combinQuery.getWarehouseId());
//        erpConstitute.setWarehouseSubId(combinQuery.getWarehouseSubId());
        erpConstitute.setCombineId(combinQuery.getProductId());
        erpConstitute.setConstituteQty(Long.valueOf(combinQuery.getStock()));
        if (combinQuery.getErpUnitId() != null) {
            erpConstitute.setUintId(combinQuery.getErpUnitId().longValue());
        }
        erpConstitute.setUnitCost(BigDecimal.valueOf(combinQuery.getUnitCost()));

        if (erpConstitute.getType() == ConstituteTypeEnums.RESOLUTION.getCode().intValue()) {//拆装单
            List<ErpInventory> erpInventorieList = erpInventoryMapper.getInventory(erpConstitute.getWarehouseId(), erpConstitute.getCombineId(), null);
            if (CollectionUtils.isEmpty(erpInventorieList) ||
                    erpConstitute.getConstituteQty() > erpInventorieList.get(0).getStockQuantity()) {
                throw new RuntimeException("组装商品库存不足");
            }
        }

//        this.ErpConstituteCopy(erpConstitute,combinQuery,request);
        updateById(erpConstitute);
//        //保存组装详情

        baseMapper.deleteByConstituteId(combinQuery.getId());

        //1、序列化进货单详细内容
//            List<ProductCombinDatailModel> productCombinDatailModelList = JSON.parseObject(combinQuery.getProductCombinDatailModel(),new TypeReference<List<ProductCombinDatailModel>>(){});
        List<ProductCombinDatailModel> productCombinDatailModelList = combinQuery.getDetailList();

        //保存组装详情
        this.ErpConstituteDetailCopy(productCombinDatailModelList, erpConstitute);


    }

    /**
     * 组装详情【查看】2021 10 13查看隐藏，用不到此方法
     */
    @Override
    public List<ProductCombinDatailModel> getConstituteDetail(Long productMainId, Long warehouseId) {
        List<ProductCombinDatailModel> productCombinDatailModelList = erpConstituteDetailMapper.getConstituteDetail(productMainId);
        if (!productCombinDatailModelList.isEmpty()) {
            for (ProductCombinDatailModel o : productCombinDatailModelList) {
                o.setStockQty(o.getUnitQty() * o.getTotalQuantity());
            }
        }
        return productCombinDatailModelList;
    }

    /**
     * 组装详情【修改】
     *
     * @param type 1组装 2拆装
     */
    @Override
    public List<ProductCombinDatailModel> getChangeConstituteDetail(Long productMainId, Long warehouseId, Long warehouseSubId, Integer type) {
        List<ProductCombinDatailModel> productCombinDatailModelList = erpConstituteDetailMapper.getConstituteDetail(productMainId);
        ErpConstitute erpConstitute = getById(productMainId);
        if (!productCombinDatailModelList.isEmpty()) {
            for (ProductCombinDatailModel productCombinDatailModel : productCombinDatailModelList) {
                LambdaQueryWrapper<ErpInventory> lqw = new LambdaQueryWrapper<>();

                lqw.eq(ErpInventory::getWarehouseId, erpConstitute.getWarehouseId())
                        .eq(ErpInventory::getProductId, productCombinDatailModel.getProductId());
                if (productCombinDatailModel.getSkuId() == null) {
                    lqw.isNull(ErpInventory::getSkuStockId);
                } else {
                    lqw.eq(ErpInventory::getSkuStockId, productCombinDatailModel.getSkuId());
                }
                ErpInventory erpInventory = iErpInventoryService.getOne(lqw);
                if (erpInventory != null) {
                    productCombinDatailModel.setUnitCost(erpInventory.getUnitCost() == null ? 0D : erpInventory.getUnitCost().doubleValue());
                }


                ErpSubInventory subInventory = subInventoryService.getSubInventory(erpConstitute.getWarehouseId(), warehouseSubId, productCombinDatailModel.getProductId(), productCombinDatailModel.getSkuId());
                if (subInventory != null) {
                    Long stockQty = subInventory.getStockQuantity() == null ? 0L : subInventory.getStockQuantity();
                    productCombinDatailModel.setStockQty(stockQty);

                }

               /* List<ErpInventory> erpInventoryList = erpInventoryMapper.getInventory(erpConstitute.getWarehouseId(), productCombinDatailModel.getProductId(), productCombinDatailModel.getSkuId());
                for (ErpInventory e : erpInventoryList) {
                    if (e != null) {
//                        if (type == 1) { // 组装
                            int stockQuantity = e.getStockQuantity() != null ? e.getStockQuantity() : 0;
                            productCombinDatailModel.setStockQty((long) stockQuantity);
                            productCombinDatailModel.setUnitCost(e.getUnitCost() == null ? 0D : e.getUnitCost().doubleValue());
//                        }
//                        if (type == 2) { // 拆装
//                            int stockQuantity = e.getConstituteQuantity() == null ? 0 : e.getConstituteQuantity();
//                            productCombinDatailModel.setStockQty((long) stockQuantity);
//                            productCombinDatailModel.setUnitCost(e.getUnitCost() == null ? 0D : e.getUnitCost().doubleValue());
//                        }
                    }
                }*/
            }
        }
        return productCombinDatailModelList;
    }

    /**
     * 保存组装信息
     */
    @Override
    public void addCombin(CombinQuery combinQuery, HttpServletRequest request) {
        if (combinQuery.getType() == ConstituteTypeEnums.ASSEMBLE.getCode().intValue()) {
            for (ProductCombinDatailModel model : combinQuery.getDetailList()) {
                ErpSubInventory subInventory = subInventoryService.getSubInventory(combinQuery.getWarehouseId(), combinQuery.getWarehouseSubId(), model.getProductId(), model.getSkuId());
//                if (combinQuery.getType() == ConstituteTypeEnums.RESOLUTION.getCode().intValue() &&
//                        (subInventory != null || Long.valueOf(combinQuery.getStock()) > subInventory.getStockQuantity())) {
//                    throw new RuntimeException("组装商品库存不足");
//                }
                if (subInventory == null || Long.valueOf(combinQuery.getStock()) > subInventory.getStockQuantity()) {
                    throw new RuntimeException("组装商品库存不足");
                }
            }
        }

            /*List<ErpInventory> erpInventorieList  = erpInventoryMapper.getInventory(combinQuery.getWarehouseId(),combinQuery.getProductId(),null);

        //拆装时，检查组装商品库存是否足够
        if (combinQuery.getType() == ConstituteTypeEnums.RESOLUTION.getCode().intValue() &&
        		(CollectionUtils.isEmpty(erpInventorieList) || Long.valueOf(combinQuery.getStock()) > erpInventorieList.get(0).getStockQuantity())){
            throw new RuntimeException("组装商品库存不足");
        }*/

        ErpConstitute erpConstitute = new ErpConstitute();
        this.ErpConstituteCopy(erpConstitute, combinQuery);
        erpConstitute.setConstituteTime(new Date());
        LoginUser loginUser = this.tokenService.getLoginUser(request);
        erpConstitute.setCreateOpt(loginUser.getUser().getId());
        save(erpConstitute);

        //1、序列化进货单详细内容
//        List<ProductCombinDatailModel> productCombinDatailModelList = JSON.parseObject(combinQuery.getProductCombinDatailModel(),new TypeReference<List<ProductCombinDatailModel>>(){});

        List<ProductCombinDatailModel> productCombinDatailModelList = combinQuery.getDetailList();

        //保存组装详情
        this.ErpConstituteDetailCopy(productCombinDatailModelList, erpConstitute);

    }

    @Override
    public List<CombinModel> getConstitute(CombinQuery combinQuery) {

        List<CombinModel> combinModels = baseMapper.getConstitute(combinQuery);
        for (CombinModel combinModel : combinModels) {
            SysUser user = iUserService.selectUserById(combinModel.getCreateOpt());
            if (user != null) {
                combinModel.setCreateName(user.getUserName());
            }
        }
        return combinModels;
    }

    //复制CombinQuery 的属性值到 ErpConstituteDetail
    public void ErpConstituteDetailCopy(List<ProductCombinDatailModel> productCombinDatailModelList, ErpConstitute erpConstitute) {
        if (!productCombinDatailModelList.isEmpty()) {
            for (ProductCombinDatailModel p : productCombinDatailModelList) {
                ErpConstituteDetail erpConstituteDetail = new ErpConstituteDetail();
                erpConstituteDetail.setConstituteId(erpConstitute.getId());
                erpConstituteDetail.setProductId(p.getProductId());
                erpConstituteDetail.setModelNo(p.getSkuId());
                if (p.getStockQty() != null) {
                    erpConstituteDetail.setStockQty(p.getStockQty());
                }
                erpConstituteDetail.setTotalQty(erpConstitute.getConstituteQty());
                erpConstituteDetail.setUnitQty(p.getUnitQty());
                erpConstituteDetail.setUnitId(p.getErpUnitId());
                if (p.getStockQty() != null) {
                    if (erpConstituteDetail.getUnitQty() <= erpConstituteDetail.getStockQty()) {
                        erpConstituteDetail.setIsEnough(1);//库存足够
                    } else {
                        erpConstituteDetail.setIsEnough(0);//库存不足
                    }
                }
                if (p.getUnitCost() != null) {
                    erpConstituteDetail.setUnitCost(BigDecimal.valueOf(p.getUnitCost()));
                }
                erpConstituteDetailMapper.insert(erpConstituteDetail);
            }
        }
    }

    //复制CombinQuery 的属性值到 ErpConstitute
    public void ErpConstituteCopy(ErpConstitute erpConstitute, CombinQuery combinQuery) {
        erpConstitute.setType(combinQuery.getType());//组装
        erpConstitute.setWarehouseId(combinQuery.getWarehouseId());
        erpConstitute.setWarehouseSubId(combinQuery.getWarehouseSubId());
        erpConstitute.setCombineId(combinQuery.getProductId());
        erpConstitute.setConstituteQty(Long.valueOf(combinQuery.getStock()));
        if (combinQuery.getErpUnitId() != null) {
            erpConstitute.setUintId(combinQuery.getErpUnitId().longValue());
        }
        erpConstitute.setUnitCost(BigDecimal.valueOf(combinQuery.getUnitCost()));
    }

//
//	private ErpInventory getInventory(Long warehouseId, Long ProductId, Long skuStockId) {
//		LambdaQueryWrapper<ErpInventory> lqw = new LambdaQueryWrapper<>();
//		lqw.eq(ErpInventory::getWarehouseId, warehouseId);
//		lqw.eq(ErpInventory::getProductId, ProductId);
//		if (skuStockId == null) {
//			lqw.isNull(ErpInventory::getSkuStockId);
//		} else {
//			lqw.eq(ErpInventory::getSkuStockId, skuStockId);
//		}
//
//        return erpInventoryMapper.selectOne(lqw);
//	}


    @Override
    @Transactional
    public void doStockInRfid(Long warehouseProuductsId, Integer stockInType) throws Exception {
        log.info("do constitute doStockInRfid..." + warehouseProuductsId);
        //套装RFID
        ErpWarehouseProducts constituteRfid = warehouseProductsService.getById(warehouseProuductsId);
        //套装单品RFID列表
        List<ErpWarehouseProducts> detailList = warehouseProductsService.getListByConstituteRfid(warehouseProuductsId);

        if (CollectionUtils.isEmpty(detailList)) {
            throw new Exception("can not fhoud the detail rfid of constitute Rfid : " + constituteRfid.getId());
        }

        List<ErpWarehouseProducts> errorList = new ArrayList<>();
        detailList.forEach(detailRfid -> {
            if (StockInTypeEnum.RETURN.getCode() == stockInType
                    || StockInTypeEnum.SELF_WITHDRAWAL.getCode() == stockInType) {
                if (WarehouseProductsStatusEnum.OUT.getCode().intValue() != detailRfid.getStatus()) {
                    log.info("被组装的单品RFID状不是已出货状态，不能进仓: " +
                            WarehouseProductsStatusEnum.convert(detailRfid.getStatus()).getInfo() + " " + detailRfid.getRfid());
                    errorList.add(detailRfid);
                }
            }
        });

        if (!CollectionUtils.isEmpty(errorList) &&
                (StockInTypeEnum.RETURN.getCode() == stockInType
                        || StockInTypeEnum.SELF_WITHDRAWAL.getCode() == stockInType)) {
            throw new Exception("被组装的单品RFID状不是已出货状态，不能进仓: " +
                    WarehouseProductsStatusEnum.convert(errorList.get(0).getStatus()).getInfo() + " " + errorList.get(0).getRfid());
        }
        Date now = new Date();
        detailList.forEach(detailRfid -> {
            Long logId = this.rfidStatusLogTools.save(detailRfid, "组装进仓(原)", RfidStatusLogOperateTypeEnum.ASSEMBLY_OR_DISASSEMBLY.getCode(), constituteRfid.getId().toString());
            log.info("constitute detail rfid update to ASSEMBLED : " + detailRfid.getRfid());
            detailRfid.setUpdateTime(now);
            //进仓的被组装单品状态更新为已被组装。
            detailRfid.setStatus(WarehouseProductsStatusEnum.ASSEMBLED.getCode());
            detailRfid.setWarehouseProductType(WarehouseProductTypeEnum.COMBIN.getCode());
            detailRfid.setLiquidationStatus(WarehouseProductsLiquidationStatusEnum.PENDING.getCode());
            detailRfid.setWarehouseId(constituteRfid.getWarehouseId());
            detailRfid.setStockInTime(constituteRfid.getStockInTime());
            detailRfid.setIsAssembled(WarehouseProductsIsAssembledEnum.YES.getCode());
            detailRfid.setSupplierId(constituteRfid.getSupplierId());
            this.rfidStatusLogTools.save(detailRfid, "组装进仓(新)", RfidStatusLogOperateTypeEnum.ASSEMBLY_OR_DISASSEMBLY.getCode(), constituteRfid.getId().toString(), logId);
        });

        warehouseProductsService.updateBatchById(detailList, 100);


    }


    @Override
    @Transactional
    public void doStockOutRfid(Long warehouseProuductsId, Integer stockOutType) throws Exception {
        log.info("do constitute doStockOutRfid..." + warehouseProuductsId);
        //套装RFID
        ErpWarehouseProducts constituteRfid = warehouseProductsService.getById(warehouseProuductsId);
        //套装单品RFID列表
        List<ErpWarehouseProducts> detailList = warehouseProductsService.getListByConstituteRfid(warehouseProuductsId);

        if (CollectionUtils.isEmpty(detailList)) {
            throw new Exception("can not fhoud the detail rfid of constitute Rfid : " + constituteRfid.getId());
        }

        List<ErpWarehouseProducts> errorList = new ArrayList<>();
        detailList.forEach(detailRfid -> {
            if (WarehouseProductsStatusEnum.ASSEMBLED.getCode().intValue() != detailRfid.getStatus()) {
                log.info("被组装的单品RFID状不是已被组装状态，不能出仓: " +
                        WarehouseProductsStatusEnum.convert(detailRfid.getStatus()).getInfo() + " " + detailRfid.getRfid());
                errorList.add(detailRfid);
            }

        });

        if (!CollectionUtils.isEmpty(errorList)) {
            throw new Exception("被组装的单品RFID状不是已被组装状态，不能出仓: " +
                    WarehouseProductsStatusEnum.convert(errorList.get(0).getStatus()).getInfo() + " " + errorList.get(0).getRfid());
        }

        Date now = new Date();
        detailList.forEach(detailRfid -> {
            Long logId = this.rfidStatusLogTools.save(detailRfid, "组装出仓(原)", RfidStatusLogOperateTypeEnum.ASSEMBLY_OR_DISASSEMBLY.getCode(), constituteRfid.getId().toString());
            log.info("constitute detail rfid update to OUT : " + detailRfid.getRfid());
            detailRfid.setUpdateTime(now);
            //进仓的被组装单品状态更新为已出货
            detailRfid.setStatus(WarehouseProductsStatusEnum.OUT.getCode());
            detailRfid.setWarehouseProductType(WarehouseProductTypeEnum.COMBIN.getCode());
            detailRfid.setLiquidationStatus(WarehouseProductsLiquidationStatusEnum.READY.getCode());
            detailRfid.setWarehouseId(constituteRfid.getWarehouseId());
            detailRfid.setStockInTime(constituteRfid.getStockInTime());
            detailRfid.setIsAssembled(WarehouseProductsIsAssembledEnum.YES.getCode());
            detailRfid.setSupplierId(constituteRfid.getSupplierId());
            this.rfidStatusLogTools.save(detailRfid, "组装出仓(新)", RfidStatusLogOperateTypeEnum.ASSEMBLY_OR_DISASSEMBLY.getCode(), constituteRfid.getId().toString(), logId);
        });

        warehouseProductsService.updateBatchById(detailList, 100);


    }

    @Override
    public List<ProductRfidModel> getProductRfidModelList(ErpRfidForm rfidForm, String type) {
        if ("product".equals(type)) {
            return this.baseMapper.selectProductRfidModelList(rfidForm);
        } else {
            return this.baseMapper.selectConstituteRfidModelList(rfidForm);
        }
    }

}
