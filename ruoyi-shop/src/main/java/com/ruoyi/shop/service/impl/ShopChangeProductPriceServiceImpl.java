package com.ruoyi.shop.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.erp.service.IErpInventoryService;
import com.ruoyi.erp.service.IErpPurchaseOrderDetailService;
import com.ruoyi.erp.service.IErpWarehouseProductsService;
import com.ruoyi.erp.service.IErpWarehouseService;
import com.ruoyi.model.PurchaseDtlPriceQuery;
import com.ruoyi.model.domain.ErpWarehouse;
import com.ruoyi.shop.common.enums.*;
import com.ruoyi.shop.domain.*;
import com.ruoyi.shop.form.ShopChangeProductPriceForm;
import com.ruoyi.shop.handler.AsyncHandler;
import com.ruoyi.shop.handler.ChangeProductPriceHandler;
import com.ruoyi.shop.handler.InventoryCostAndQty;
import com.ruoyi.shop.mapper.ShopChangeProductPriceMapper;
import com.ruoyi.shop.mapper.ShopProductDetailMapper;
import com.ruoyi.shop.model.*;
import com.ruoyi.shop.service.*;
import com.ruoyi.shop.utils.CommonUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.time.DateUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 改价单Service业务层处理
 *
 * @author ruoyi
 * @date 2022-02-14
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Service
public class ShopChangeProductPriceServiceImpl extends ServiceImpl<ShopChangeProductPriceMapper, ShopChangeProductPrice> implements IShopChangeProductPriceService {
    private final Logger logger = LoggerFactory.getLogger(ShopChangeProductPriceServiceImpl.class);
    private final ChangeProductPriceHandler changeProductPriceHandler;
    private final AsyncHandler asyncHandler;
    private final ShopProductDetailMapper productDetailMapper;
    private final IErpWarehouseService warehouseService;
    private final IErpInventoryService inventoryService;
//    private final IErpWarehouseProductsService erpWarehouseProductsService;
    private final IShopChangeProductPriceDetailService changeProductPriceDetailService;
    private final IShopSkuStockService skuStockService;
    private final IShopDomesticWarehouseService domesticWarehouseService;
    private final IShopOverseasWarehouseService overseasWarehouseService;
    private final IShopBondedWarehouseService bondedWarehouseService;
    private final IShopChangeProductPriceHistoryService changeProductPriceHistoryService;
    private final IShopProductCombinRemovableService iShopProductCombinRemovableService;
    private final IShopChangeProductPriceDetailCompositeService changeProductPriceDetailCompositeService;
    private final IShopChangeProductPriceDetailService shopChangeProductPriceDetailService;
    private final IShopProductService shopProductService;
//    private final ShopProductPricePercentageMapper shopProductPricePercentageMapper;
    private final IShopDistributorPromotionService iShopDistributorPromotionService;
    private final IShopChangeProductPriceHistoryService shopChangeProductPriceHistoryService;
    private final  IErpPurchaseOrderDetailService erpPurchaseOrderDetailService;
    private final ShopProductPricePercentageService percentageService;
    private final IErpWarehouseProductsService erpWarehouseProductsService;
    private final IShopBaseExchangeRateService shopBaseExchangeRateService;

    @Value("${common.platformCurrency}")
    private String platformCurrency;

    @Override
    public List<ShopChangeProductPriceIndexModel> getModelListByForm(ShopChangeProductPriceForm queryForm) {
        if (queryForm.getCreateTimeBegin() != null) {
            // 時間開始
            queryForm.setCreateTimeBegin(DateUtils.truncate(queryForm.getCreateTimeBegin(), Calendar.DATE));
        }
        if (queryForm.getCreateTimeEnd() != null) {
            // 時間結束
            queryForm.setCreateTimeEnd(DateUtils.ceiling(queryForm.getCreateTimeEnd(), Calendar.DATE));
        }
        if (queryForm.getApproveTimeBegin() != null) {
            // 時間開始
            queryForm.setApproveTimeBegin(DateUtils.truncate(queryForm.getApproveTimeBegin(), Calendar.DATE));
        }
        if (queryForm.getApproveTimeEnd() != null) {
            // 時間結束
            queryForm.setApproveTimeEnd(DateUtils.ceiling(queryForm.getApproveTimeEnd(), Calendar.DATE));
        }
        return this.baseMapper.getModelListByForm(queryForm);
    }

    @Override
    public boolean createChangeProductPrice(ShopChangeProductPriceForm form, Long creatorId) {
        boolean isCreateSuccess = false;
        if (form != null) {
            // 保存单
            ShopChangeProductPrice changeProductPrice = new ShopChangeProductPrice();
            changeProductPrice.setStatus(ChangeProductPriceStatusEnum.WAITING_CHECK.getCode());
            changeProductPrice.setRemark(form.getRemark());
            changeProductPrice.setTitle(form.getTitle());
            changeProductPrice.setCreator(creatorId);
            changeProductPrice.setCreateTime(new Date());
            isCreateSuccess = super.save(changeProductPrice);
            // 保存单详情
            if (form.getProductChangePriceModelList() != null && form.getProductChangePriceModelList().size() > 0) {
                ShopChangeProductPriceDetail detail;
                List<ShopChangeProductPriceDetail> shopChangeProductPriceDetailList =new ArrayList<>();
                for (ShopProductChangePriceModel model : form.getProductChangePriceModelList()) {
                    detail = this.createDetail(changeProductPrice.getId(), form.getWarehouseType(), model);

                    DistributorPromotionModel distributorPromotionModel=model.getDistributorPromotion();
                    if (distributorPromotionModel!=null&&distributorPromotionModel.getProductId()!=null&&distributorPromotionModel.getEndTime()!=null){
                        distributorPromotionModel.setCreateTime(new Date());
                        ShopDistributorPromotion shopDistributorPromotion=createDistributorPromotion(
                                form.getWarehouseType(),
                                model.getProductId(),
                                model.getSkuStockId(),
                                creatorId,
                                distributorPromotionModel);
                        iShopDistributorPromotionService.save(shopDistributorPromotion);
                        detail.setDistributorPromotionId(shopDistributorPromotion.getId());
                    }
                    shopChangeProductPriceDetailList.add(detail);
                }

                changeProductPriceDetailService.saveBatch(shopChangeProductPriceDetailList);
            }
        }
        return isCreateSuccess;
    }
    private ShopDistributorPromotion createDistributorPromotion(int warehouseType, long productID, Long skuStockId, long creatorId, DistributorPromotionModel distributorPromotionModel){
        ShopDistributorPromotion shopDistributorPromotion=new ShopDistributorPromotion();
        shopDistributorPromotion.setProductId(productID);
        shopDistributorPromotion.setSkuStockId(skuStockId);
        shopDistributorPromotion.setBeginTime(distributorPromotionModel.getBeginTime());
        shopDistributorPromotion.setEndTime(distributorPromotionModel.getEndTime());
        shopDistributorPromotion.setPromotionType(distributorPromotionModel.getPromotionType());
        shopDistributorPromotion.setWarehouseType(warehouseType);
        if (shopDistributorPromotion.getPromotionType().equals(DistributorPromotionTypeEnum.FIXAMOUNT.getCode())) {
            shopDistributorPromotion.setShareRatio(null);
            shopDistributorPromotion.setShareAmount(distributorPromotionModel.getShareAmount());
        } else {
            shopDistributorPromotion.setShareAmount(null);
            shopDistributorPromotion.setShareRatio(distributorPromotionModel.getShareRatio());
        }
        shopDistributorPromotion.setCreator(creatorId);
        shopDistributorPromotion.setCreateTime(new Date());
        shopDistributorPromotion.setSourceType(1);
        shopDistributorPromotion.setStatus(DistributorPromotionStatusEnum.NOT_STARTED.getCode());
        shopDistributorPromotion.setApprovalStatus(DistributorPromotionApprovalStatusEnum.NOT_APPROVED.getCode());
        return shopDistributorPromotion;
    }

    private ShopDistributorPromotion updateDistributorPromotion(Long distributorPromotionId, DistributorPromotionModel distributorPromotionModel){
        ShopDistributorPromotion shopDistributorPromotion = iShopDistributorPromotionService.getById(distributorPromotionId);
        if (shopDistributorPromotion == null) {
            throw new RuntimeException("该促销记录不存在");
        }
        shopDistributorPromotion.setBeginTime(distributorPromotionModel.getBeginTime());
        shopDistributorPromotion.setEndTime(distributorPromotionModel.getEndTime());
        shopDistributorPromotion.setPromotionType(distributorPromotionModel.getPromotionType());
        if (shopDistributorPromotion.getPromotionType().equals(DistributorPromotionTypeEnum.FIXAMOUNT.getCode())) {
            shopDistributorPromotion.setShareRatio(null);
            shopDistributorPromotion.setShareAmount(distributorPromotionModel.getShareAmount());
        } else {
            shopDistributorPromotion.setShareAmount(null);
            shopDistributorPromotion.setShareRatio(distributorPromotionModel.getShareRatio());
        }
        return shopDistributorPromotion;
    }

//    public boolean updateChangeProductPrice(ShopChangeProductPriceForm form) {
//
//        ShopChangeProductPrice changeProductPrice = super.getById(form.getId());
//        if (changeProductPrice == null) {
//            throw new RuntimeException("找不到调价单");
//        }
//        if (changeProductPrice.getStatus() != ChangeProductPriceStatusEnum.WAITING_CHECK.getCode().intValue()) {
//            throw new RuntimeException("调价单状态不为待审批");
//        }
//
//        // 删除detail list
//        List<ShopChangeProductPriceDetail> detailList = this.changeProductPriceDetailService.list(new LambdaQueryWrapper<ShopChangeProductPriceDetail>()
//                .eq(ShopChangeProductPriceDetail::getChangeProductPriceId, changeProductPrice.getId()));
//        if (detailList != null && detailList.size() > 0) {
//            List<Long> needRemoveList = new ArrayList<>();
//            for (ShopChangeProductPriceDetail detail : detailList) {
//                needRemoveList.add(detail.getId());
//            }
//            this.changeProductPriceDetailService.removeByIds(needRemoveList);
//        }
//        // 删除复合商品 list
//        List<ShopChangeProductPriceDetailComposite> detailCompositeList = this.changeProductPriceDetailCompositeService.list(new LambdaQueryWrapper<ShopChangeProductPriceDetailComposite>()
//                .eq(ShopChangeProductPriceDetailComposite::getChangeProductPriceId, changeProductPrice.getId()));
//        if (detailCompositeList != null && detailCompositeList.size() > 0) {
//            List<Long> needRemoveList = new ArrayList<>();
//            for (ShopChangeProductPriceDetailComposite detailComposite : detailCompositeList) {
//                needRemoveList.add(detailComposite.getId());
//            }
//            this.changeProductPriceDetailCompositeService.removeByIds(needRemoveList);
//
//        }
//
//        // 重新插入detail list
//        ShopChangeProductPriceDetail detail;
//        for (ShopProductChangePriceModel model : form.getProductChangePriceModelList()) {
//            detail = this.createDetail(changeProductPrice.getId(), form.getWarehouseType(), model);
//            this.changeProductPriceDetailService.save(detail);
//
//            // 保存复合商品
//            if (model.getCompositeModelList() != null && model.getCompositeModelList().size() > 0) {
//                ShopChangeProductPriceDetailComposite composite;
//                for (ShopProductChangePriceCompositeModel o : model.getCompositeModelList()) {
//                    logger.info("ShopProductChangePriceCompositeModel " + o);
////                    productNum = new BigDecimal(o.getProductNum());
////                    composite = new ShopChangeProductPriceDetailComposite();
////                    composite.setCompositeProductId(o.getCompositeProductId());
////                    composite.setProductNum(o.getProductNum());
////                    composite.setChangeProductPriceId(changeProductPrice.getId());
////                    composite.setChangeProductPriceDetailId(detail.getId());
////                    composite.setUnitCost(calculateCompositPrice(o.getUnitCost(), productNum));
////                    composite.setInPrice(calculateCompositPrice(o.getInPrice(), productNum));
//
//                    composite = createDetailComposite(changeProductPrice.getId(), detail.getId(), o);
//
//                    logger.info("save composite " + composite);
//                    this.changeProductPriceDetailCompositeService.save(composite);
//                }
//            }
//        }
//
//        // 修改调价单
//        changeProductPrice.setRemark(form.getRemark());
//        changeProductPrice.setTitle(form.getTitle());
//        return super.updateById(changeProductPrice);
//    }
    @Override
    public boolean updateChangeProductPrice(ShopChangeProductPriceForm form) {

        ShopChangeProductPrice changeProductPrice = super.getById(form.getId());
        if (changeProductPrice == null) {
            throw new RuntimeException("找不到调价单");
        }
        if (changeProductPrice.getStatus() != ChangeProductPriceStatusEnum.WAITING_CHECK.getCode().intValue()) {
            throw new RuntimeException("调价单状态不为待审批");
        }

        List<ShopChangeProductPriceDetail> detailList = this.changeProductPriceDetailService.list(new LambdaQueryWrapper<ShopChangeProductPriceDetail>()
                .eq(ShopChangeProductPriceDetail::getChangeProductPriceId, changeProductPrice.getId()));

//        List<ShopChangeProductPriceDetailComposite> detailCompositeList = this.changeProductPriceDetailCompositeService.list(new LambdaQueryWrapper<ShopChangeProductPriceDetailComposite>()
//                .eq(ShopChangeProductPriceDetailComposite::getChangeProductPriceId, changeProductPrice.getId()));
        ShopChangeProductPriceDetail detail;
        ShopDistributorPromotion shopDistributorPromotion;
        int warehouseType=form.getWarehouseType();
        List<ShopProductChangePriceModel> productChangePriceModelList=form.getProductChangePriceModelList();
        for (ShopProductChangePriceModel shopProductChangePriceModel : productChangePriceModelList) {
           if (shopProductChangePriceModel.getId()==null){
                detail = this.createDetail(changeProductPrice.getId(), warehouseType, shopProductChangePriceModel);
                DistributorPromotionModel distributorPromotionModel=shopProductChangePriceModel.getDistributorPromotion();
                if (distributorPromotionModel!=null&&distributorPromotionModel.getProductId()!=null&&distributorPromotionModel.getEndTime()!=null){
                    shopDistributorPromotion=createDistributorPromotion(warehouseType, shopProductChangePriceModel.getProductId(),
                            shopProductChangePriceModel.getSkuStockId(),changeProductPrice.getCreator(), distributorPromotionModel);
                    iShopDistributorPromotionService.save(shopDistributorPromotion);
                    detail.setDistributorPromotionId(shopDistributorPromotion.getId());
                }
                changeProductPriceDetailService.save(detail);
            }else{
                detail=getPriceDetail(detailList,shopProductChangePriceModel.getId());
                if (detail==null){
                    throw new RuntimeException("系统错误，找不到调价单记录："+shopProductChangePriceModel.getId());
                }

                updateDetail(detail,shopProductChangePriceModel);
                DistributorPromotionModel distributorPromotionModel=shopProductChangePriceModel.getDistributorPromotion();
//                if (distributorPromotionModel==null){
//                    if (detail.getDistributorPromotionId()!=null){
//                        iShopDistributorPromotionService.removeById(detail.getDistributorPromotionId());
//                        detail.setDistributorPromotionId(-1L);
//                    }
//                }else{
               if (distributorPromotionModel!=null){
                    if (detail.getDistributorPromotionId()==null||detail.getDistributorPromotionId()==-1L){
                        shopDistributorPromotion=createDistributorPromotion(warehouseType, shopProductChangePriceModel.getProductId(),
                                shopProductChangePriceModel.getSkuStockId(),changeProductPrice.getCreator(), distributorPromotionModel);
                        iShopDistributorPromotionService.save(shopDistributorPromotion);
                        detail.setDistributorPromotionId(shopDistributorPromotion.getId());
                    }else{
                        if (distributorPromotionModel.getDeleteFlag()==1){
                            iShopDistributorPromotionService.removeById(detail.getDistributorPromotionId());
                            detail.setDistributorPromotionId(-1L);
                        }else{
                            if (distributorPromotionModel.getProductId()!=null&&distributorPromotionModel.getEndTime()!=null){
                                shopDistributorPromotion= updateDistributorPromotion(detail.getDistributorPromotionId(),distributorPromotionModel);
                                iShopDistributorPromotionService.updateById(shopDistributorPromotion);
                            }else{
                                detail.setDistributorPromotionId(-1L);
                            }
                        }

                    }
                }
                changeProductPriceDetailService.updateById(detail);
            }
//            if (shopProductChangePriceModel.getCompositeModelList() != null && shopProductChangePriceModel.getCompositeModelList().size() > 0) {
//                ShopChangeProductPriceDetailComposite composite;
//                for (ShopProductChangePriceCompositeModel shopProductChangePriceComposite : shopProductChangePriceModel.getCompositeModelList()) {
//                    logger.info("ShopProductChangePriceCompositeModel " + shopProductChangePriceComposite);
//                    composite = createDetailComposite(changeProductPrice.getId(), detail.getId(), shopProductChangePriceComposite);
//                    logger.info("save composite " + composite);
//                    this.changeProductPriceDetailCompositeService.save(composite);
//                }
//            }
        }
        boolean isFind;
        Long DistributorPromotionID;
        for (ShopChangeProductPriceDetail shopChangeProductPriceDetail : detailList) {
            isFind=false;
            for (ShopProductChangePriceModel shopProductChangePriceModel : productChangePriceModelList) {
                if (Objects.equals(shopChangeProductPriceDetail.getId(), shopProductChangePriceModel.getId())){
                    isFind=true;
                    break;
                }
            }
           if(!isFind){
               DistributorPromotionID=shopChangeProductPriceDetail.getDistributorPromotionId();
               if (DistributorPromotionID!=null){
                   iShopDistributorPromotionService.removeById(DistributorPromotionID);
               }
               changeProductPriceDetailService.removeById(shopChangeProductPriceDetail);
           }
        }

        // 修改调价单
        changeProductPrice.setRemark(form.getRemark());
        changeProductPrice.setTitle(form.getTitle());
        return super.updateById(changeProductPrice);
    }

    private ShopChangeProductPriceDetail getPriceDetail(List<ShopChangeProductPriceDetail> detailList,long id){
        ShopChangeProductPriceDetail Result=null;
        for (ShopChangeProductPriceDetail shopChangeProductPriceDetail : detailList) {
            if (shopChangeProductPriceDetail.getId()==id){
                Result=shopChangeProductPriceDetail;
                break;
            }
        }
        return Result;
    }

//    /**
//     * 由于前台调的价格是单个，所以复合商品还是需要用单个价格 * 商品数量
//     * @param price
//     * @param productNum
//     * @return
//     */
//    private BigDecimal calculateCompositPrice(BigDecimal price, BigDecimal productNum) {
//        if (price.compareTo(BigDecimal.ZERO) == 0
//            || productNum.compareTo(BigDecimal.ZERO) == 0) {
//            return BigDecimal.ZERO;
//        }
//        return price.multiply(productNum).setScale(0, BigDecimal.ROUND_HALF_UP);
//    }

    //改价单detail

//
//    private ShopChangeProductPriceDetailComposite createDetailComposite(Long changeProductPriceId, Long detailId, ShopProductChangePriceCompositeModel model) {
//
//        ShopChangeProductPriceDetailComposite composite = new ShopChangeProductPriceDetailComposite();
//        composite.setCompositeProductId(model.getCompositeProductId());
//        composite.setProductNum(model.getProductNum());
//        composite.setChangeProductPriceId(changeProductPriceId);
//        composite.setChangeProductPriceDetailId(detailId);
//        composite.setUnitCost(model.getUnitCost());
//        composite.setInPrice(model.getInPrice());
//        composite.setNewPrice(model.getNewPrice());
//        composite.setStock(model.getStock());
//        composite.setType(model.getType());
//        composite.setPrice(model.getPrice());
//        composite.setAgentPrice(model.getAgentPrice());
//        composite.setSecAgentPrice(model.getSecAgentPrice());
//        composite.setRegionalAgentPrice(model.getRegionalAgentPrice());
//        composite.setProvincialAgentPrice(model.getProvincialAgentPrice());
//        composite.setOriginalPrice(model.getOriginalPrice());
//        composite.setTotalProfitPrice(model.getTotalProfitPrice());
//        composite.setTotalProfit(model.getTotalProfit());
//
//        composite.setPriceBefore(model.getPriceBefore());
//        composite.setAgentPriceBefore(model.getAgentPriceBefore());
//        composite.setSecAgentPriceBefore(model.getSecAgentPriceBefore());
//        composite.setRegionalAgentPriceBefore(model.getRegionalAgentPriceBefore());
//        composite.setProvincialAgentPriceBefore(model.getProvincialAgentPriceBefore());
//        composite.setOriginalPriceBefore(model.getOriginalPriceBefore());
//        if (model.getTotalProfitBefore() == null) {
//            composite.setTotalProfitBefore(model.getTotalProfit());
//        } else {
//            composite.setTotalProfitBefore(model.getTotalProfitBefore());
//        }
//        if (model.getTotalProfitPriceBefore() == null) {
//            composite.setTotalProfitPriceBefore(model.getTotalProfitPrice());
//        } else {
//            composite.setTotalProfitPriceBefore(model.getTotalProfitPriceBefore());
//        }
//        return composite;
//    }

    private ShopChangeProductPriceDetail createDetail(Long changeProductPriceId, Integer warehouseType, ShopProductChangePriceModel model) {
        ShopChangeProductPriceDetail detail = new ShopChangeProductPriceDetail();

        detail.setChangeProductPriceId(changeProductPriceId);
        detail.setWarehouseType(warehouseType);
        detail.setProductId(model.getProductId());
        detail.setSkuStockId(model.getSkuStockId());
        detail.setUnitCost(model.getUnitCost());
        detail.setProductType(model.getProductType());
        detail.setInPrice(model.getInPrice());
        detail.setNewPrice(model.getNewPrice());
        detail.setStock(model.getStock());
        detail.setType(model.getType());

        detail.setPrice(model.getPrice());
        detail.setAgentPrice(model.getAgentPrice());
        detail.setSecAgentPrice(model.getSecAgentPrice());
        detail.setRegionalAgentPrice(model.getRegionalAgentPrice());
        detail.setProvincialAgentPrice(model.getProvincialAgentPrice());
        detail.setOriginalPrice(model.getOriginalPrice());
        detail.setTotalProfitPrice(model.getTotalProfitPrice());
        detail.setTotalProfit(model.getTotalProfit());
        detail.setCombinQty(model.getCombinQty());
        detail.setRelateProductId(model.getRelateProductId());
        detail.setRelateSkuStockId(model.getRelateSkuStockId());

//        detail.setPriceBefore(model.getPriceBefore());
//        detail.setAgentPriceBefore(model.getAgentPriceBefore());
//        detail.setSecAgentPriceBefore(model.getSecAgentPriceBefore());
//        detail.setRegionalAgentPriceBefore(model.getRegionalAgentPriceBefore());
//        detail.setProvincialAgentPriceBefore(model.getProvincialAgentPriceBefore());
//        detail.setOriginalPriceBefore(model.getOriginalPriceBefore());
//        if (model.getTotalProfitBefore() == null) {
//            detail.setTotalProfitBefore(BigDecimal.ZERO);
//        } else {
//            detail.setTotalProfitBefore(model.getTotalProfitBefore());
//        }
//        if (model.getTotalProfitPriceBefore() == null) {
//            detail.setTotalProfitPriceBefore(model.getTotalProfitPrice());
//        } else {
//            detail.setTotalProfitPriceBefore(model.getTotalProfitPriceBefore());
//        }
        return detail;
    }

    private void updateDetail(ShopChangeProductPriceDetail detail,  ShopProductChangePriceModel model) {
        detail.setNewPrice(model.getNewPrice());
        detail.setType(model.getType());
        detail.setUnitCost(model.getUnitCost());
        detail.setPrice(model.getPrice());
        detail.setAgentPrice(model.getAgentPrice());
        detail.setSecAgentPrice(model.getSecAgentPrice());
        detail.setRegionalAgentPrice(model.getRegionalAgentPrice());
        detail.setProvincialAgentPrice(model.getProvincialAgentPrice());
        detail.setOriginalPrice(model.getOriginalPrice());
        detail.setTotalProfitPrice(model.getTotalProfitPrice());
        detail.setTotalProfit(model.getTotalProfit());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean checkChangeProductPrice(ShopChangeProductPriceForm form, LoginUser loginUser) {

        if (form.getId() == null || form.getStatus() == null) {
            throw new RuntimeException("请上送调价单号与更新状态");
        }

        Integer warehouseType = null;
        List<ShopChangeProductPriceHistory> historyList = new ArrayList<>();

        ShopChangeProductPrice changeProductPrice = super.getById(form.getId());
        if (Objects.isNull(changeProductPrice)) {
            throw new RuntimeException("找不到调价单");
        }
        Integer changeProductPriceType = changeProductPrice.getType();

        if (changeProductPrice.getStatus() != ChangeProductPriceStatusEnum.WAITING_CHECK.getCode().intValue()) {
            throw new RuntimeException("调价单已审批");
        }
        List<ShopSkuStock> shopSkuStockList = new ArrayList<>();
        //审批拒绝
        if (form.getStatus() == ChangeProductPriceStatusEnum.REJECTED.getCode().intValue()) {
            changeProductPrice.setStatus(ChangeProductPriceStatusEnum.REJECTED.getCode());
            List<ShopChangeProductPriceDetail> detailList = this.changeProductPriceDetailService.list(new LambdaQueryWrapper<ShopChangeProductPriceDetail>()
                    .eq(ShopChangeProductPriceDetail::getChangeProductPriceId, changeProductPrice.getId()));
            if (detailList != null && detailList.size() > 0) {
                for (ShopChangeProductPriceDetail shopChangeProductPriceDetail : detailList) {
                    if (shopChangeProductPriceDetail.getDistributorPromotionId() != null) {
                        iShopDistributorPromotionService.auditPromotion(shopChangeProductPriceDetail.getDistributorPromotionId(), loginUser.getUser().getId(),
                                DistributorPromotionApprovalStatusEnum.AUDIT_REJECT.getCode(), "", false);
                    }
                }
            }

        } else {
            List<ShopChangeProductPriceDetail> detailList = this.changeProductPriceDetailService
                    .list(new LambdaQueryWrapper<ShopChangeProductPriceDetail>()
                            .eq(ShopChangeProductPriceDetail::getChangeProductPriceId, changeProductPrice.getId()));
            if (CollectionUtil.isNotEmpty(detailList)) {
                List<Long> productList = new ArrayList<>();
//                ShopChangeProductPriceHistory history;
                warehouseType = detailList.get(0).getWarehouseType();
                detailList.forEach(detail->{
                    detail.setCompositeModelList(buildCompositeModelList(this.changeProductPriceDetailCompositeService.getModelListById(null, detail.getId())));
                    ShopChangeProductPriceHistory history = new ShopChangeProductPriceHistory();

                    recordOldPrice(detail);
                    ShopProduct product = this.shopProductService.getById(detail.getProductId());
                    if (!Objects.isNull(product)) {
                        boolean isSingProduct = product.getProductType() == ProductType.SINGPRODUCT.getCode().intValue();
                        boolean isExchangeAutoPrice = product.getExchangeAutoPrice() == 1 && changeProductPriceType == 0;
                        boolean hasDistributorPromotionId = detail.getDistributorPromotionId() != null && detail.getDistributorPromotionId() != -1L;

                        if (!isSingProduct) {
                            // 处理非单品商品
                            this.setProductPrice(product, detail, history);
                            this.shopProductService.updateById(product);
                            //异步修改购物车价格
                            asyncHandler.updateCartItemPrice(product, product, loginUser);
                        } else if (isExchangeAutoPrice) {
                            // 处理自动换算价格的单品商品
                            detail.setExchangeCurrency(product.getExchangeCurrency());
                            detail.setExchangeRateBefore(product.getLastExchangeRate());

                            ShopBaseExchangeRate baseExchangeRate = shopBaseExchangeRateService.getOne(platformCurrency, product.getExchangeCurrency());
                            if (baseExchangeRate != null) {
                                detail.setExchangeRateAfter(baseExchangeRate.getExchangeRate());
                            }
                            productList.add(product.getId());
                        }

                        WarehouseTypeEnum warehouseTypeEnum = WarehouseTypeEnum.convert(detail.getWarehouseType());
                        switch (warehouseTypeEnum) {
                            case BONDED:
                                ShopBondedWarehouse bondedWarehouse = this.bondedWarehouseService.getOneByProductId(detail.getProductId());
                                if (bondedWarehouse != null) {
                                    setWarehousePriceAndHistory(shopSkuStockList, history, detail, bondedWarehouse,changeProductPriceType);
                                    this.bondedWarehouseService.updateById(bondedWarehouse);
                                    // 异步修改购物车价格
                                    asyncHandler.updateCartItemPrice(bondedWarehouse, bondedWarehouse, WarehouseTypeEnum.BONDED.getCode(), loginUser);
                                    // ① 修改并更新复合商品价格；② 返回更新历史
                                    historyList.addAll(this.updateCompositeProductPrice(detail, WarehouseTypeEnum.BONDED.getCode(), loginUser, changeProductPriceType));
                                }
                                break;
                            case DOMESTIC:
                                ShopDomesticWarehouse domesticWarehouse = this.domesticWarehouseService.getOneByProductId(detail.getProductId());
                                if (domesticWarehouse != null) {
                                    setWarehousePriceAndHistory(shopSkuStockList, history, detail, domesticWarehouse,changeProductPriceType);
                                    this.domesticWarehouseService.updateById(domesticWarehouse);
                                    // 异步修改购物车价格
                                    asyncHandler.updateCartItemPrice(domesticWarehouse, domesticWarehouse, WarehouseTypeEnum.DOMESTIC.getCode(), loginUser);
                                    // ① 修改并更新复合商品价格；② 返回更新历史
                                    historyList.addAll(this.updateCompositeProductPrice(detail, WarehouseTypeEnum.DOMESTIC.getCode(), loginUser, changeProductPriceType));
                                }
                                break;
                            case OVERSEAS:
                                ShopOverseasWarehouse overseasWarehouse = this.overseasWarehouseService.getOneByProductId(detail.getProductId());
                                if (overseasWarehouse != null) {
                                    setWarehousePriceAndHistory(shopSkuStockList, history, detail, overseasWarehouse,changeProductPriceType);
                                    this.overseasWarehouseService.updateById(overseasWarehouse);
                                    // 异步修改购物车价格
                                    asyncHandler.updateCartItemPrice(overseasWarehouse, overseasWarehouse, WarehouseTypeEnum.OVERSEAS.getCode(), loginUser);
                                    // ① 修改并更新复合商品价格；② 返回更新历史
                                    historyList.addAll(this.updateCompositeProductPrice(detail, WarehouseTypeEnum.OVERSEAS.getCode(), loginUser, changeProductPriceType));
                                }
                                break;
                            default:
                        }
                        historyList.add(history);
                        if (hasDistributorPromotionId) {
                            iShopDistributorPromotionService.auditPromotion(detail.getDistributorPromotionId(), loginUser.getUser().getId(),
                                    DistributorPromotionApprovalStatusEnum.APPROVED.getCode(), "", true);
                        }
                    }
                });
                shopChangeProductPriceDetailService.updateBatchById(detailList);


                if (changeProductPriceType == 1) {
                    shopProductService.batchUpdateRateByChangeProductPriceId(changeProductPrice.getId());
                } else {
                    if (!CollectionUtil.isEmpty(productList)) {
                        shopProductService.batchUpdateRateByCurrency(productList);
                    }
                }
            }
            changeProductPrice.setStatus(ChangeProductPriceStatusEnum.SUCCESS.getCode());
        }

        changeProductPrice.setApprover(loginUser.getUser().getId());
        changeProductPrice.setApproveTime(new Date());

        //异步修改购物车价格
        if (shopSkuStockList.size() > 0) {
            asyncHandler.updateCartItemPrice(shopSkuStockList, loginUser);
        }

        // 插入历史
        if (historyList.size() > 0) {
            for (ShopChangeProductPriceHistory h : historyList) {
                h.setWarehouseType(warehouseType);
                h.setCreator(changeProductPrice.getCreator());
                h.setCreateTime(changeProductPrice.getCreateTime());
                h.setApprover(changeProductPrice.getApprover());
                h.setApproveTime(changeProductPrice.getApproveTime());
                h.setScppId(changeProductPrice.getId());
            }
            this.changeProductPriceHistoryService.saveBatch(historyList);
        }

        return super.updateById(changeProductPrice);
    }

    private void setWarehousePriceAndHistory(List<ShopSkuStock> shopSkuStockList, ShopChangeProductPriceHistory history, ShopChangeProductPriceDetail detail, ShopSuperWarehouse warehouse,Integer changeProductPriceType) {
        if (detail.getSkuStockId() == null) {
            setWarehouseProductPrice(warehouse, detail, history,changeProductPriceType);
        } else {
            ShopSkuStock skuStock = skuStockService.getById(detail.getSkuStockId());
            if (skuStock != null) {
                shopSkuStockList.add(this.updateSkuStockPrice(warehouse,changeProductPriceType, skuStock, detail, history));
            }
        }
    }
    public void recordOldPrice(ShopChangeProductPriceDetail shopChangeProductPriceDetail){
        Long productId=shopChangeProductPriceDetail.getProductId();
        Long skuStockId=shopChangeProductPriceDetail.getSkuStockId();
        BigDecimal price = baseMapper.getPriceByQuery(productId,
                shopChangeProductPriceDetail.getWarehouseType(), shopChangeProductPriceDetail.getSkuStockId());
        price = price == null ? BigDecimal.ZERO : price;
        LambdaQueryWrapper<ShopDistributorPromotion> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ShopDistributorPromotion::getProductId, productId);
        if (skuStockId != null) {
            lqw.eq(ShopDistributorPromotion::getSkuStockId, skuStockId);
        }else{
            lqw.isNull(ShopDistributorPromotion::getSkuStockId);
        }
        lqw.in(ShopDistributorPromotion::getStatus,
                Arrays.asList(DistributorPromotionStatusEnum.NOT_STARTED.getCode(),
                              DistributorPromotionStatusEnum.STARTED.getCode()));
        lqw.eq(ShopDistributorPromotion::getApprovalStatus, DistributorPromotionApprovalStatusEnum.APPROVED.getCode());
        lqw.orderByDesc(ShopDistributorPromotion::getApproveTime);
        List<ShopDistributorPromotion> shopDistributorPromotionList = iShopDistributorPromotionService.list(lqw);
        BigDecimal DistributePrice;
        if (shopDistributorPromotionList.size()>0){
            ShopDistributorPromotion  shopDistributorPromotion=shopDistributorPromotionList.get(0);
            DistributePrice= shopDistributorPromotion.calDistributePrice(price);
            shopChangeProductPriceDetail.setOldDpTime(shopDistributorPromotion.getEndTime());
        }else{
            DistributePrice= price.multiply(new BigDecimal("0.99")). setScale(0,RoundingMode.HALF_UP);
            shopChangeProductPriceDetail.setOldDpTime(null);
        }
        shopChangeProductPriceDetail.setOldDpPrice(DistributePrice);
    }

    @Override
    public List<ShopProductChangePriceDetailExport> getExportChangeProductPrice(Long changePriceId) {
        List<ShopProductChangePriceDetailExport> list = baseMapper.getExportChangeProductPrice(changePriceId);
        list.forEach(item->item.setSkuName(CommonUtils.getSpecName(item.getSpData())));
        return list;
    }

    /**
     * 【套装】价格
     */
    private void setProductPrice(ShopProduct product, ShopChangeProductPriceDetail detail, ShopChangeProductPriceHistory history) {
        BigDecimal newPrice = detail.getPrice() == null ? BigDecimal.ZERO : detail.getPrice();
        BigDecimal newAgentPrice = detail.getAgentPrice() == null ? BigDecimal.ZERO : detail.getAgentPrice();
        BigDecimal newSecAgentPrice = detail.getSecAgentPrice() == null ? BigDecimal.ZERO : detail.getSecAgentPrice();
        BigDecimal newRegionalAgentPrice = detail.getRegionalAgentPrice() == null ? BigDecimal.ZERO : detail.getRegionalAgentPrice();
        BigDecimal newProvincialAgentPrice = detail.getProvincialAgentPrice() == null ? BigDecimal.ZERO : detail.getProvincialAgentPrice();
        BigDecimal newOriginalPrice = detail.getOriginalPrice() == null ? BigDecimal.ZERO : detail.getOriginalPrice();
        BigDecimal newTotalProfitPrice = detail.getTotalProfitPrice() == null ? BigDecimal.ZERO : detail.getTotalProfitPrice();
        BigDecimal newTotalProfit = detail.getTotalProfit() == null ? BigDecimal.ZERO : detail.getTotalProfit();

        BigDecimal oldPrice = product.getPrice() == null ? BigDecimal.ZERO : product.getPrice();
        BigDecimal oldAgentPrice = product.getAgentPrice() == null ? BigDecimal.ZERO : product.getAgentPrice();
        BigDecimal oldSecAgentPrice = product.getSecAgentPrice() == null ? BigDecimal.ZERO : product.getSecAgentPrice();
        BigDecimal oldRegionalAgentPrice = product.getRegionalAgentPrice() == null ? BigDecimal.ZERO : product.getRegionalAgentPrice();
        BigDecimal oldProvincialAgentPrice = product.getProvincialAgentPrice() == null ? BigDecimal.ZERO : product.getProvincialAgentPrice();
        BigDecimal oldOriginalPrice = product.getOriginalPrice() == null ? BigDecimal.ZERO : product.getOriginalPrice();
//        BigDecimal oldTotalProfitPrice = detail.getTotalProfitPriceBefore() == null ? BigDecimal.ZERO : detail.getTotalProfitPriceBefore();
//        BigDecimal oldTotalProfit = detail.getTotalProfitBefore() == null ? BigDecimal.ZERO : detail.getTotalProfitBefore();
        BigDecimal oldTotalProfitPrice;
        BigDecimal oldTotalProfit;
        ShopChangeProductPriceHistory shopChangeProductPriceHistory=shopChangeProductPriceHistoryService.getOneNewestByProduct(detail.getProductId(), detail.getSkuStockId(), detail.getWarehouseType());
        if (shopChangeProductPriceHistory==null){
            oldTotalProfitPrice=BigDecimal.ZERO;
            oldTotalProfit=BigDecimal.ZERO;
        }else{
            oldTotalProfitPrice=shopChangeProductPriceHistory.getTotalProfitPriceAfter();
            oldTotalProfit=shopChangeProductPriceHistory.getTotalProfit();
        }
        product.setPrice(newPrice);
        product.setAgentPrice(newAgentPrice);
        product.setSecAgentPrice(newSecAgentPrice);
        product.setRegionalAgentPrice(newRegionalAgentPrice);
        product.setProvincialAgentPrice(newProvincialAgentPrice);
        product.setOriginalPrice(newOriginalPrice);

        // 设置历史
        updateChangePriceHis(history,product.getId(),null,newPrice,newAgentPrice,newSecAgentPrice,newRegionalAgentPrice,newProvincialAgentPrice,
                newOriginalPrice,newTotalProfitPrice,newTotalProfit,oldPrice,oldAgentPrice,oldSecAgentPrice,oldRegionalAgentPrice,oldProvincialAgentPrice,
                oldOriginalPrice,oldTotalProfitPrice,oldTotalProfit,
                0,
                detail.getExchangeCurrency(),
                detail.getExchangeRateBefore(),
                detail.getExchangeRateAfter());
    }

    /**
     * 【无规格】价格
     */
    private void setWarehouseProductPrice(ShopSuperWarehouse warehouse, ShopChangeProductPriceDetail detail, ShopChangeProductPriceHistory history,Integer changeProductPriceType) {

        BigDecimal newPrice = detail.getPrice() == null ? BigDecimal.ZERO : detail.getPrice();
        BigDecimal newAgentPrice = detail.getAgentPrice() == null ? BigDecimal.ZERO : detail.getAgentPrice();
        BigDecimal newSecAgentPrice = detail.getSecAgentPrice() == null ? BigDecimal.ZERO : detail.getSecAgentPrice();
        BigDecimal newRegionalAgentPrice = detail.getRegionalAgentPrice() == null ? BigDecimal.ZERO : detail.getRegionalAgentPrice();
        BigDecimal newProvincialAgentPrice = detail.getProvincialAgentPrice() == null ? BigDecimal.ZERO : detail.getProvincialAgentPrice();
        BigDecimal newOriginalPrice = detail.getOriginalPrice() == null ? BigDecimal.ZERO : detail.getOriginalPrice();
        BigDecimal newTotalProfitPrice = detail.getTotalProfitPrice() == null ? BigDecimal.ZERO : detail.getTotalProfitPrice();
        BigDecimal newTotalProfit = detail.getTotalProfit() == null ? BigDecimal.ZERO : detail.getTotalProfit();

        BigDecimal oldPrice = warehouse.getPrice() == null ? BigDecimal.ZERO : warehouse.getPrice();
        BigDecimal oldAgentPrice = warehouse.getAgentPrice() == null ? BigDecimal.ZERO : warehouse.getAgentPrice();
        BigDecimal oldSecAgentPrice = warehouse.getSecAgentPrice() == null ? BigDecimal.ZERO : warehouse.getSecAgentPrice();
        BigDecimal oldRegionalAgentPrice = warehouse.getRegionalAgentPrice() == null ? BigDecimal.ZERO : warehouse.getRegionalAgentPrice();
        BigDecimal oldProvincialAgentPrice = warehouse.getProvincialAgentPrice() == null ? BigDecimal.ZERO : warehouse.getProvincialAgentPrice();
        BigDecimal oldOriginalPrice = warehouse.getOriginalPrice() == null ? BigDecimal.ZERO : warehouse.getOriginalPrice();
//        BigDecimal oldTotalProfitPrice = detail.getTotalProfitPriceBefore() == null ? BigDecimal.ZERO : detail.getTotalProfitPriceBefore();
//        BigDecimal oldTotalProfit = detail.getTotalProfitBefore() == null ? BigDecimal.ZERO : detail.getTotalProfitBefore();
        BigDecimal oldTotalProfitPrice;
        BigDecimal oldTotalProfit;
        ShopChangeProductPriceHistory shopChangeProductPriceHistory=shopChangeProductPriceHistoryService.getOneNewestByProduct(detail.getProductId(), detail.getSkuStockId(), detail.getWarehouseType());
        if (shopChangeProductPriceHistory==null){
            oldTotalProfitPrice=BigDecimal.ZERO;
            oldTotalProfit=BigDecimal.ZERO;
        }else{
            oldTotalProfitPrice=shopChangeProductPriceHistory.getTotalProfitPriceAfter();
            oldTotalProfit=shopChangeProductPriceHistory.getTotalProfit();
        }
        warehouse.setPrice(newPrice);
        warehouse.setAgentPrice(newAgentPrice);
        warehouse.setSecAgentPrice(newSecAgentPrice);
        warehouse.setRegionalAgentPrice(newRegionalAgentPrice);
        warehouse.setProvincialAgentPrice(newProvincialAgentPrice);
        warehouse.setOriginalPrice(detail.getOriginalPrice());

        // 设置历史
        updateChangePriceHis(history,warehouse.getProductId(),null,newPrice,newAgentPrice,newSecAgentPrice,newRegionalAgentPrice,newProvincialAgentPrice,
                newOriginalPrice,newTotalProfitPrice,newTotalProfit,oldPrice,oldAgentPrice,oldSecAgentPrice,oldRegionalAgentPrice,oldProvincialAgentPrice,
                oldOriginalPrice,oldTotalProfitPrice,oldTotalProfit,
                changeProductPriceType,
                detail.getExchangeCurrency(),
                detail.getExchangeRateBefore(),
                detail.getExchangeRateAfter());

    }
    /**
     * 【多规格】价格
     */
    private ShopSkuStock updateSkuStockPrice(ShopSuperWarehouse warehouse,Integer type, ShopSkuStock skuStock, ShopChangeProductPriceDetail detail, ShopChangeProductPriceHistory history) {
        BigDecimal newPrice = detail.getPrice() == null ? BigDecimal.ZERO : detail.getPrice();
        BigDecimal newAgentPrice = detail.getAgentPrice() == null ? BigDecimal.ZERO : detail.getAgentPrice();
        BigDecimal newSecAgentPrice = detail.getSecAgentPrice() == null ? BigDecimal.ZERO : detail.getSecAgentPrice();
        BigDecimal newRegionalAgentPrice = detail.getRegionalAgentPrice() == null ? BigDecimal.ZERO : detail.getRegionalAgentPrice();
        BigDecimal newProvincialAgentPrice = detail.getProvincialAgentPrice() == null ? BigDecimal.ZERO : detail.getProvincialAgentPrice();
        BigDecimal newOriginalPrice = detail.getOriginalPrice() == null ? BigDecimal.ZERO : detail.getOriginalPrice();
        BigDecimal newTotalProfitPrice = detail.getTotalProfitPrice() == null ? BigDecimal.ZERO : detail.getTotalProfitPrice();
        BigDecimal newTotalProfit = detail.getTotalProfit() == null ? BigDecimal.ZERO : detail.getTotalProfit();

        BigDecimal oldPrice = skuStock.getPrice() == null ? BigDecimal.ZERO : skuStock.getPrice();
        BigDecimal oldAgentPrice = skuStock.getAgentPrice() == null ? BigDecimal.ZERO : skuStock.getAgentPrice();
        BigDecimal oldSecAgentPrice = skuStock.getSecAgentPrice() == null ? BigDecimal.ZERO : skuStock.getSecAgentPrice();
        BigDecimal oldRegionalAgentPrice = skuStock.getRegionalAgentPrice() == null ? BigDecimal.ZERO : skuStock.getRegionalAgentPrice();
        BigDecimal oldProvincialAgentPrice = skuStock.getProvincialAgentPrice() == null ? BigDecimal.ZERO : skuStock.getProvincialAgentPrice();
        BigDecimal oldOriginalPrice = warehouse.getOriginalPrice() == null ? BigDecimal.ZERO : warehouse.getOriginalPrice();
//        BigDecimal oldTotalProfitPrice = detail.getTotalProfitPriceBefore() == null ? BigDecimal.ZERO : detail.getTotalProfitPriceBefore();
//        BigDecimal oldTotalProfit = detail.getTotalProfitBefore() == null ? BigDecimal.ZERO : detail.getTotalProfitBefore();
        BigDecimal oldTotalProfitPrice;
        BigDecimal oldTotalProfit;
        ShopChangeProductPriceHistory shopChangeProductPriceHistory=shopChangeProductPriceHistoryService.getOneNewestByProduct(detail.getProductId(), detail.getSkuStockId(), detail.getWarehouseType());
        if (shopChangeProductPriceHistory==null){
            oldTotalProfitPrice=BigDecimal.ZERO;
            oldTotalProfit=BigDecimal.ZERO;
        }else{
            oldTotalProfitPrice=shopChangeProductPriceHistory.getTotalProfitPriceAfter();
            oldTotalProfit=shopChangeProductPriceHistory.getTotalProfit();
        }
        skuStock.setPrice(newPrice);
        skuStock.setAgentPrice(newAgentPrice);
        skuStock.setSecAgentPrice(newSecAgentPrice);
        skuStock.setRegionalAgentPrice(newRegionalAgentPrice);
        skuStock.setProvincialAgentPrice(newProvincialAgentPrice);
        this.skuStockService.updateById(skuStock);
        warehouse.setOriginalPrice(newOriginalPrice);
        warehouse.setPrice(newPrice);
        warehouse.setAgentPrice(newAgentPrice);
        warehouse.setSecAgentPrice(newSecAgentPrice);
        warehouse.setRegionalAgentPrice(newRegionalAgentPrice);
        warehouse.setProvincialAgentPrice(newProvincialAgentPrice);
        // 设置历史
        updateChangePriceHis(history, warehouse.getProductId(), detail.getSkuStockId(), newPrice, newAgentPrice, newSecAgentPrice, newRegionalAgentPrice, newProvincialAgentPrice,
                newOriginalPrice, newTotalProfitPrice, newTotalProfit, oldPrice, oldAgentPrice, oldSecAgentPrice, oldRegionalAgentPrice, oldProvincialAgentPrice,
                oldOriginalPrice, oldTotalProfitPrice, oldTotalProfit,
                type,
                detail.getExchangeCurrency(),
                detail.getExchangeRateBefore(),
                detail.getExchangeRateAfter());
//        history.setProductId(skuStock.getProductId());
//        history.setSkuStockId(skuStock.getId());
//        history.setPriceBefore(oldPrice);
//        history.setPriceAfter(newPrice);
//        history.setAgentPriceBefore(oldAgentPrice);
//        history.setAgentPriceAfter(newAgentPrice);
//        history.setSecAgentPriceBefore(oldSecAgentPrice);
//        history.setSecAgentPriceAfter(newSecAgentPrice);
//        history.setRegionalAgentPriceBefore(oldRegionalAgentPrice);
//        history.setRegionalAgentPriceAfter(newRegionalAgentPrice);
//        history.setProvincialAgentPriceBefore(oldProvincialAgentPrice);
//        history.setProvincialAgentPriceAfter(newProvincialAgentPrice);
//        history.setOriginalPriceBefore(oldOriginalPrice);
//        history.setOriginalPriceAfter(newOriginalPrice);
//        history.setTotalProfitPriceBefore(oldTotalProfitPrice);
//        history.setTotalProfitPriceAfter(newTotalProfitPrice);
//        history.setTotalProfit(newTotalProfit);
//        history.setTotalProfitBefore(oldTotalProfit);

        return skuStock;
    }
    private void updateChangePriceHis(ShopChangeProductPriceHistory history,Long ProductID,Long skuStockId, BigDecimal newPrice,BigDecimal newAgentPrice,BigDecimal newSecAgentPrice,
                                      BigDecimal newRegionalAgentPrice, BigDecimal newProvincialAgentPrice, BigDecimal newOriginalPrice, BigDecimal newTotalProfitPrice,
                                      BigDecimal newTotalProfit,  BigDecimal oldPrice, BigDecimal oldAgentPrice, BigDecimal oldSecAgentPrice,
                                      BigDecimal oldRegionalAgentPrice, BigDecimal oldProvincialAgentPrice, BigDecimal oldOriginalPrice, BigDecimal oldTotalProfitPrice,
                                      BigDecimal oldTotalProfit,
                                      Integer type ,
                                      String exchangeCurrency,
                                      BigDecimal exchangeRateBefore,
                                      BigDecimal exchangeRateAfter
                                      ){
        history.setProductId(ProductID);
        history.setSkuStockId(skuStockId);
        history.setPriceBefore(oldPrice);
        history.setPriceAfter(newPrice);
        history.setAgentPriceBefore(oldAgentPrice);
        history.setAgentPriceAfter(newAgentPrice);
        history.setSecAgentPriceBefore(oldSecAgentPrice);
        history.setSecAgentPriceAfter(newSecAgentPrice);
        history.setRegionalAgentPriceBefore(oldRegionalAgentPrice);
        history.setRegionalAgentPriceAfter(newRegionalAgentPrice);
        history.setProvincialAgentPriceBefore(oldProvincialAgentPrice);
        history.setProvincialAgentPriceAfter(newProvincialAgentPrice);
        history.setOriginalPriceBefore(oldOriginalPrice);
        history.setOriginalPriceAfter(newOriginalPrice);
        history.setTotalProfitPriceBefore(oldTotalProfitPrice);
        history.setTotalProfitPriceAfter(newTotalProfitPrice);
        history.setTotalProfit(newTotalProfit);
        history.setTotalProfitBefore(oldTotalProfit);
        history.setType(type);
        history.setExchangeCurrency(exchangeCurrency);
        history.setExchangeRateBefore(exchangeRateBefore);
        history.setExchangeRateAfter(exchangeRateAfter);
    }


    private ShopProductChangePriceCompositeModel createProductChangePriceCompositeModel(ShopChangeProductPriceDetailComposite o) {
        ShopProductChangePriceCompositeModel model = new ShopProductChangePriceCompositeModel();

        model.setProductNum(o.getProductNum());
        model.setCompositeProductId(o.getCompositeProductId());
        model.setProductName(o.getProductName());

        model.setUnitCost(o.getUnitCost());
        model.setInPrice(o.getInPrice());
        model.setNewPrice(o.getNewPrice());
        model.setStock(o.getStock());
        model.setType(o.getType());

        model.setPrice(o.getPrice());
        model.setPriceBefore(o.getPriceBefore());
        model.setOriginalPrice(o.getOriginalPrice());
        model.setOriginalPriceBefore(o.getOriginalPriceBefore());
        model.setAgentPrice(o.getAgentPrice());
        model.setAgentPriceBefore(o.getAgentPriceBefore());
        model.setSecAgentPrice(o.getSecAgentPrice());
        model.setSecAgentPriceBefore(o.getSecAgentPriceBefore());
        model.setRegionalAgentPrice(o.getRegionalAgentPrice());
        model.setRegionalAgentPriceBefore(o.getRegionalAgentPriceBefore());
        model.setProvincialAgentPrice(o.getProvincialAgentPrice());
        model.setProvincialAgentPriceBefore(o.getProvincialAgentPriceBefore());
        model.setTotalProfitPrice(o.getTotalProfitPrice());
        model.setTotalProfitPriceBefore(o.getTotalProfitPriceBefore());
        model.setTotalProfit(o.getTotalProfit());
        model.setTotalProfitBefore(o.getTotalProfitBefore());

        return model;
    }


    private List<ShopProductChangePriceCompositeModel> buildCompositeModelList(List<ShopChangeProductPriceDetailComposite> compositeList) {
        List<ShopProductChangePriceCompositeModel> compositeModelList = new ArrayList<>();

        for (ShopChangeProductPriceDetailComposite o : compositeList) {
            compositeModelList.add(createProductChangePriceCompositeModel(o));
        }

        return compositeModelList;
    }

//    @Override
//    public ShopAloneProductChangePriceDetailModel getDetailModelByQuery(ShopChangeProductPriceForm query) {
//        Integer warehouseType = query.getWarehouseType();
//        Long productId = query.getProductId();
//        Long skuStockId = query.getSkuStockId();
//        ShopAloneProductChangePriceDetailModel model = this.baseMapper.getDetailModelByQuery(productId, warehouseType,skuStockId);
//        if (model != null) {
//            //查询出商品以及规格以及价格
//            //总部利润
//            BigDecimal totalProfit ;
//            ShopChangeProductPriceHistory shopChangeProductPriceHistory=shopChangeProductPriceHistoryService.getOneNewestByProduct(productId, skuStockId, warehouseType);
//            if (shopChangeProductPriceHistory==null){
//                totalProfit=BigDecimal.ZERO;
//            }else{
//                totalProfit=shopChangeProductPriceHistory.getTotalProfit();
//            }
//            model.setTotalProfit(totalProfit);
//            //成本价  仓库id
//            List<ErpWarehouse> warehouseList = this.warehouseService.list(new LambdaQueryWrapper<ErpWarehouse>()
//                    .eq(ErpWarehouse::getType, warehouseType)
//                    .eq(ErpWarehouse::getStatus, 1));
//            /*BigDecimal unitCost = changeProductPriceHandler.getUnitCost(warehouseList, productId, skuStockId);
//            if (unitCost == null) {
//                unitCost = BigDecimal.ZERO;
//            }
//            model.setUnitCost(unitCost);*/
//
//            //获取当前库存数
//            ErpInventory inventory;
//            LambdaQueryWrapper<ErpInventory> lqw=new LambdaQueryWrapper<>();
//            lqw.eq(ErpInventory::getProductId, productId);
//            lqw.in(ErpInventory::getWarehouseId, warehouseList);
//            if (skuStockId == null) {
//                lqw.isNull(ErpInventory::getSkuStockId);
//            }else {
//                lqw.eq(ErpInventory::getSkuStockId,skuStockId);
//            }
//            inventory = this.inventoryService.getOne(lqw);
//            long stock;
//            long stockQuantity ;
//            long cockQuantity ;
//            long constituteQuantity;
//            BigDecimal unitCost;
//            if (inventory == null) {
//                stock = 0L;
//                unitCost = BigDecimal.ZERO;
//            }else {
//                 stockQuantity = inventory.getStockQuantity().longValue();
//                 cockQuantity = inventory.getLockQuantity().longValue();
//                 constituteQuantity = inventory.getConstituteQuantity().longValue();
//                unitCost = inventory.getUnitCost();
////                if (stockQuantity == null) {
////                    stockQuantity = 0L;
////                }
////                if (cockQuantity == null) {
////                    cockQuantity = 0L;
////                }
////                if (constituteQuantity == null) {
////                    constituteQuantity = 0L;
////                }
//                stock = stockQuantity + cockQuantity + constituteQuantity;
//            }
//            model.setUnitCost(unitCost);
//            model.setStock(stock);
//
//            //总部利润价
//            model.setTotalProfitPrice(unitCost.add(totalProfit));
//            //model
//            PurchaseDtlPriceQuery purchaseDtlPriceQuery=erpPurchaseOrderDetailService.QueryMaxAndLastPric(model.getProductId(), model.getSkuStockId());
//            model.setInPrice(purchaseDtlPriceQuery.getMaxPrice());
//            //最新进货价
//            model.setNewPrice(purchaseDtlPriceQuery.getLastPrice());
//
//            //查询最新的改价百分比
//
//            List<ShopProductPricePercentage> list = this.shopProductPricePercentageMapper.selectList(new LambdaQueryWrapper<ShopProductPricePercentage>().orderByDesc(ShopProductPricePercentage::getCreateTime));
//            ShopProductPricePercentage percentage;
//            if (list.size() > 0) {
//                     percentage = list.get(0);
//                model.setOriginalPricePercentage(percentage.getOriginalPricePercentage());
//                model.setRegionalAgentPricePercentage(percentage.getRegionalAgentPricePercentage());
//                model.setPricePercentage(percentage.getPricePercentage());
//                model.setSecAgentPricePercentage(percentage.getSecAgentPricePercentage());
//                model.setAgentPricePercentage(percentage.getAgentPricePercentage());
//                model.setProvincialAgentPricePercentage(percentage.getProvincialAgentPricePercentage());
//            }
//
//        }
//        return model;
//
//    }
//

    @Override
    public ShopProductChangePriceReturnModel importProductPriceExcel(MultipartFile file, Integer warehouseType) {

        ShopProductChangePriceReturnModel returnModel = new ShopProductChangePriceReturnModel();

        Long beginTime = System.currentTimeMillis();

        try {
            // 检查
            if (file == null || file.isEmpty()) {
                throw new RuntimeException("上传文件不能为空");
            }
            if (warehouseType == null) {
                throw new RuntimeException("仓库类型不能为空");
            }

            // 将文件转化为modelList
            ExcelUtil<ShopChangeProductPriceImportModel> util = new ExcelUtil<>(ShopChangeProductPriceImportModel.class);
            List<ShopChangeProductPriceImportModel> importModelList = util.importExcel(file.getInputStream());

            List<ShopProductChangePriceFinalModel> productModelFinalList = new ArrayList<>();
            List<ShopChangeProductPriceImportModel> compositeProductList = new ArrayList<>();

            if (importModelList != null && importModelList.size() > 0) {
                List<ErpWarehouse> erpwarehouseList = this.warehouseService.list(new LambdaQueryWrapper<ErpWarehouse>()
                        .eq(ErpWarehouse::getType, warehouseType)
                        .eq(ErpWarehouse::getStatus, 1));
                List<Long> warehouseList=new ArrayList<>();
                for (ErpWarehouse erpWarehouse : erpwarehouseList) {
                    warehouseList.add(erpWarehouse.getId());
                }
//                Map<String, ErpInventory> inventoryMap = this.getInventoryMap();
                Map<String, ShopProductDetailModel> productDetailMap = this.getProductDetailMap();

                ShopProductChangePriceFinalModel productModelFinal;
                for (ShopChangeProductPriceImportModel importModel : importModelList) {
                    if (importModel.getWarehouseType() == warehouseType.intValue()) {
                        ShopProductDetailModel productDetailModel = productDetailMap.get(this.getProductDetailMapKey(importModel.getWarehouseType(), importModel.getProductId()));
                        if (productDetailModel != null) {
                            if (this.isNeedReturn(productDetailModel, importModel)) {
                                // 0 ：非复合商品
                                if (productDetailModel.getIsRemovable() == 0) {

                                    productModelFinal = new ShopProductChangePriceFinalModel();
                                    productModelFinal.setProductId(importModel.getProductId());
                                    productModelFinal.setProductSn(importModel.getProductSn());
                                    productModelFinal.setProductName(importModel.getName());
                                    productModelFinal.setPrice(importModel.getPrice() == null ? BigDecimal.ONE : importModel.getPrice().setScale(0, RoundingMode.HALF_UP));
                                    productModelFinal.setOriginalPrice(importModel.getOriginalPrice() == null ? BigDecimal.ONE : importModel.getOriginalPrice().setScale(0, RoundingMode.HALF_UP));
                                    productModelFinal.setAgentPrice(importModel.getAgentPrice() == null ? BigDecimal.ONE : importModel.getAgentPrice().setScale(0, RoundingMode.HALF_UP));
                                    productModelFinal.setSecAgentPrice(importModel.getSecAgentPrice() == null ? BigDecimal.ONE : importModel.getSecAgentPrice().setScale(0, RoundingMode.HALF_UP));
                                    productModelFinal.setRegionalAgentPrice(importModel.getRegionalAgentPrice() == null ? BigDecimal.ONE : importModel.getRegionalAgentPrice().setScale(0, RoundingMode.HALF_UP));
                                    productModelFinal.setProvincialAgentPrice(importModel.getProvincialAgentPrice() == null ? BigDecimal.ONE : importModel.getProvincialAgentPrice().setScale(0, RoundingMode.HALF_UP));
                                    PurchaseDtlPriceQuery purchaseDtlPriceQuery=erpPurchaseOrderDetailService.QueryMaxAndLastPric(importModel.getProductId(), null);
                                    productModelFinal.setInPrice(purchaseDtlPriceQuery.getMaxPrice());
                                    //最新进货价
                                    productModelFinal.setNewPrice(purchaseDtlPriceQuery.getLastPrice());
                                    InventoryCostAndQty inventoryCostAndQty=this.changeProductPriceHandler.getUnitCostAndStock(warehouseList, importModel.getProductId(), null);
                                    productModelFinal.setUnitCost(inventoryCostAndQty.getUnitCost());

                                    // 设置变动前价格
                                    productModelFinal.setPriceBefore(productDetailModel.getPrice());
                                    productModelFinal.setOriginalPriceBefore(productDetailModel.getOriginalPrice());
                                    productModelFinal.setAgentPriceBefore(productDetailModel.getAgentPrice());
                                    productModelFinal.setSecAgentPriceBefore(productDetailModel.getSecAgentPrice());
                                    productModelFinal.setRegionalAgentPriceBefore(productDetailModel.getRegionalAgentPrice());
                                    productModelFinal.setProvincialAgentPriceBefore(productDetailModel.getProvincialAgentPrice());

                                    // 设置复合商品
                                    List<ShopProductCombinRemovableModel> combinRemovableList = this.iShopProductCombinRemovableService.getModelListByProductCombinId(importModel.getProductId());
                                    if (combinRemovableList != null && combinRemovableList.size() > 0) {
                                        List<ShopProductChangePriceCompositeModel> compositeModelList = new ArrayList<>();
                                        ShopProductChangePriceCompositeModel model;
                                        for (ShopProductCombinRemovableModel o : combinRemovableList) {
                                            model = new ShopProductChangePriceCompositeModel();
                                            model.setProductName(o.getProductMainName());
                                            model.setProductNum(o.getProductCombinStock());
                                            model.setCompositeProductId(o.getProductMainId());
                                            purchaseDtlPriceQuery=erpPurchaseOrderDetailService.QueryMaxAndLastPric(o.getProductMainId(), null);
                                            model.setInPrice(purchaseDtlPriceQuery.getMaxPrice());
                                            inventoryCostAndQty=this.changeProductPriceHandler.getUnitCostAndStock(warehouseList, o.getProductMainId(), null);
                                            model.setUnitCost(inventoryCostAndQty.getUnitCost());
                                            compositeModelList.add(model);
                                        }
                                        productModelFinal.setCompositeModelList(compositeModelList);
                                    }

                                    productModelFinalList.add(productModelFinal);
                                } else {
                                    compositeProductList.add(importModel);
                                }
                            }
                        }
                    } else {
                        throw new RuntimeException("导入商品仓库类型与所选仓库类型不一致");
                    }
                }
            }

            Long endTime = System.currentTimeMillis();
            logger.info("调价导入总耗时：" + ((endTime - beginTime) / 1000));

            returnModel.setProductModelFinalList(productModelFinalList);
            returnModel.setCompositeProductList(compositeProductList);
            return returnModel;
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }

    @Override
    public List<ShopAloneProductChangePriceDetailModel> getDataByQuery(ShopChangeProductPriceForm queryForm) {
        List<ShopAloneProductChangePriceDetailModel> result = this.baseMapper.getChangePriceRecord(queryForm);
        for(ShopAloneProductChangePriceDetailModel model : result) {
            if (model.getExchangeRateBefore() != null && model.getExchangeRateAfter() != null && model.getExchangeRateBefore().compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal ratio = (model.getExchangeRateAfter().subtract(model.getExchangeRateBefore())).divide(model.getExchangeRateBefore(), 4, BigDecimal.ROUND_HALF_UP).multiply(BigDecimal.valueOf(100));
                model.setExchangeRateRatio(String.format("%.2f", ratio) + "%");
            } else {
                model.setExchangeRateRatio("0.00%");
            }
        }
        return result;
    }

    /**
     * 获取加权平均成本价
     * @param warehouseType
     * @param productId
     * @param skuStockId
     * @return
     */
    @Override
    public BigDecimal getUnitCost(Integer warehouseType,Long productId,Long skuStockId) {
        LambdaQueryWrapper<ErpWarehouse> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ErpWarehouse::getType, warehouseType);
        lqw.eq(ErpWarehouse::getStatus, 1);
        List<ErpWarehouse> list = warehouseService.list(lqw);
        List<Long> warehouseList = list.stream().map(ErpWarehouse::getId).collect(Collectors.toList());
        InventoryCostAndQty inventoryCostAndQty  = changeProductPriceHandler.getUnitCostAndStock(warehouseList,productId, skuStockId);
        BigDecimal unitCost = null;
        if (inventoryCostAndQty != null) {
            unitCost = inventoryCostAndQty.getUnitCost();
        }
        return unitCost ;
    }

    @Override
    public ShopProductChangePriceModel getChangePriceFormData(ShopChangeProductPriceForm queryForm) {
        Long productId = queryForm.getProductId();
        Integer warehouseType = queryForm.getWarehouseType();
        Long skuStockId = null;
//        Long changePriceDetailId = null;
        ShopChangeProductPriceDetail detail ;
        ShopChangeProductPrice changeProductPrice = null;
        if (queryForm.getChangePriceDetailId()!=null) {
            detail = shopChangeProductPriceDetailService.getById(queryForm.getChangePriceDetailId());
            changeProductPrice = getById(detail.getChangeProductPriceId());
        } else {
            detail = new ShopChangeProductPriceDetail();
        }
        ShopProductChangePriceModel shopProductChangePriceModel = new ShopProductChangePriceModel();
        BeanUtils.copyProperties(detail, shopProductChangePriceModel);
        if (queryForm.getSkuStockId()!=null) {
            skuStockId = queryForm.getSkuStockId();
        }
        //查询会员价
        BigDecimal price = baseMapper.getPriceByQuery(productId, warehouseType, skuStockId);
        price = price == null ? BigDecimal.ZERO : price;
        //最高进货价
        shopProductChangePriceModel.setInPrice(erpWarehouseProductsService.getMaxInPrice(queryForm.getWarehouseType(), queryForm.getProductId(), queryForm.getSkuStockId()));
        //最新进货价
        shopProductChangePriceModel.setNewPrice(erpWarehouseProductsService.getNewInPrice(queryForm.getWarehouseType(), queryForm.getProductId(), queryForm.getSkuStockId()));
        //最高进货价
//        PurchaseDtlPriceQuery purchaseDtlPriceQuery = erpPurchaseOrderDetailService.QueryMaxAndLastPric(productId, skuStockId);
//        shopProductChangePriceModel.setInPrice(purchaseDtlPriceQuery.getMaxPrice());
//        //最新进货价
//        shopProductChangePriceModel.setNewPrice(purchaseDtlPriceQuery.getLastPrice());
        //设置采购价 最高 最低 最新
        Map<String, BigDecimal> priceMap = erpPurchaseOrderDetailService.getPurchasePrice(productId, skuStockId);
        shopProductChangePriceModel.setPurchasePriceMax(priceMap.get("purchasePriceMax"));
        shopProductChangePriceModel.setPurchasePriceMin(priceMap.get("purchasePriceMin"));
        shopProductChangePriceModel.setPurchasePriceNew(priceMap.get("purchasePriceNew"));

        shopProductChangePriceModel.setStock(inventoryService.getSumStock(null, warehouseType, productId, skuStockId));
        //获取本次调价的高佣信息
        Long distributorPromotionId = shopProductChangePriceModel.getDistributorPromotionId();
        ShopDistributorPromotion shopDistributorPromotion;
        if (distributorPromotionId != null) {
            shopDistributorPromotion = iShopDistributorPromotionService.getById(distributorPromotionId);
            if (shopDistributorPromotion != null) {
                DistributorPromotionModel distributorPromotionModel = new DistributorPromotionModel();
                BeanUtils.copyProperties(shopDistributorPromotion, distributorPromotionModel);
                shopProductChangePriceModel.setDistributorPromotion(distributorPromotionModel);
            }else{
                shopProductChangePriceModel.setDistributorPromotionId(null);
            }
        }

        //||
//        boolean statusCompareTo =false;
//        if (changeProductPrice != null) {
//            statusCompareTo = changeProductPrice.getStatus().equals(ChangeProductPriceStatusEnum.WAITING_CHECK.getCode());
//        }
//        Boolean result =  changeProductPrice == null || statusCompareTo;
        //获取原分销价
        if (changeProductPrice==null ||changeProductPrice.getStatus().equals(ChangeProductPriceStatusEnum.WAITING_CHECK.getCode())){
            LambdaQueryWrapper<ShopDistributorPromotion> lqw = new LambdaQueryWrapper<>();
            lqw.eq(ShopDistributorPromotion::getProductId, productId);
            if (skuStockId != null) {
                lqw.eq(ShopDistributorPromotion::getSkuStockId, skuStockId);
            }else{
                lqw.isNull(ShopDistributorPromotion::getSkuStockId);
            }
            lqw.in(ShopDistributorPromotion::getStatus,
                    Arrays.asList(DistributorPromotionStatusEnum.NOT_STARTED.getCode(),
                            DistributorPromotionStatusEnum.STARTED.getCode()));
            lqw.eq(ShopDistributorPromotion::getApprovalStatus, DistributorPromotionApprovalStatusEnum.APPROVED.getCode());
            lqw.orderByDesc(ShopDistributorPromotion::getApproveTime);
            List<ShopDistributorPromotion> shopDistributorPromotionList = iShopDistributorPromotionService.list(lqw);
            BigDecimal DistributePrice;
            if (shopDistributorPromotionList.size()>0){
                shopDistributorPromotion=shopDistributorPromotionList.get(0);
                DistributePrice= shopDistributorPromotion.calDistributePrice(price);
                shopProductChangePriceModel.setOldDpTime(shopDistributorPromotion.getEndTime());
                DistributorPromotionModel distributorPromotionModel = new DistributorPromotionModel();
                BeanUtils.copyProperties(shopDistributorPromotion,distributorPromotionModel);
                shopProductChangePriceModel.setOldDistributorPromotion(distributorPromotionModel);
            }else{
                DistributePrice= price.multiply(new BigDecimal("0.99")). setScale(0,RoundingMode.HALF_UP);
                shopProductChangePriceModel.setOldDpTime(null);
            }
            shopProductChangePriceModel.setOldDpPrice(DistributePrice);
        }


        //获取商品成本价
        BigDecimal unitCost=getUnitCost(warehouseType, productId, skuStockId);
        if (unitCost!=null && unitCost.compareTo(BigDecimal.ZERO)>0){
            shopProductChangePriceModel.setUnitCost(unitCost);
        }/*else{
            shopProductChangePriceModel.setUnitCost(BigDecimal.ZERO);
        }*/
        //获取价格百分比
        ShopProductPricePercentage shopProductPricePercentage = percentageService.list(new LambdaQueryWrapper<ShopProductPricePercentage>().orderByDesc(ShopProductPricePercentage::getCreateTime)).get(0);
        shopProductChangePriceModel.setPercentage(shopProductPricePercentage);
        return shopProductChangePriceModel;
    }

    private boolean isNeedReturn(ShopProductDetailModel productDetail, ShopChangeProductPriceImportModel importModel) {
        boolean result=false;
        BigDecimal newPrice = importModel.getPrice() == null ? BigDecimal.ZERO : importModel.getPrice();
        BigDecimal newAgentPrice = importModel.getAgentPrice() == null ? BigDecimal.ZERO : importModel.getAgentPrice();
        BigDecimal newSecAgentPrice = importModel.getSecAgentPrice() == null ? BigDecimal.ZERO : importModel.getSecAgentPrice();
        BigDecimal newRegionalAgentPrice = importModel.getRegionalAgentPrice() == null ? BigDecimal.ZERO : importModel.getRegionalAgentPrice();
        BigDecimal newProvincialAgentPrice = importModel.getProvincialAgentPrice() == null ? BigDecimal.ZERO : importModel.getProvincialAgentPrice();
        BigDecimal newOriginalPrice = importModel.getOriginalPrice() == null ? BigDecimal.ZERO : importModel.getOriginalPrice();

        BigDecimal oldPrice = productDetail.getPrice() == null ? BigDecimal.ZERO : productDetail.getPrice();
        BigDecimal oldAgentPrice = productDetail.getAgentPrice() == null ? BigDecimal.ZERO : productDetail.getAgentPrice();
        BigDecimal oldSecAgentPrice = productDetail.getSecAgentPrice() == null ? BigDecimal.ZERO : productDetail.getSecAgentPrice();
        BigDecimal oldRegionalAgentPrice = productDetail.getRegionalAgentPrice() == null ? BigDecimal.ZERO : productDetail.getRegionalAgentPrice();
        BigDecimal oldProvincialAgentPrice = productDetail.getProvincialAgentPrice() == null ? BigDecimal.ZERO : productDetail.getProvincialAgentPrice();
        BigDecimal oldOriginalPrice = productDetail.getOriginalPrice() == null ? BigDecimal.ZERO : productDetail.getOriginalPrice();

        if (newPrice.compareTo(oldPrice) != 0) {
            result= true;
        } else if (newAgentPrice.compareTo(oldAgentPrice) != 0) {
            result= true;
        } else if (newSecAgentPrice.compareTo(oldSecAgentPrice) != 0) {
            result= true;
        } else if (newRegionalAgentPrice.compareTo(oldRegionalAgentPrice) != 0) {
            result= true;
        } else if (newProvincialAgentPrice.compareTo(oldProvincialAgentPrice) != 0) {
            result= true;
        } else if (newOriginalPrice.compareTo(oldOriginalPrice) != 0) {
            result= true;
        }
        return result;
    }

//    private Map<String, ErpInventory> getInventoryMap() {
//        List<ErpInventory> inventoryList = this.inventoryService.list();
//        Map<String, ErpInventory> inventoryMap = new HashMap<>(inventoryList.size());
//        for (ErpInventory i : inventoryList) {
//            inventoryMap.put(this.changeProductPriceHandler.getInventoryMapKey(i.getWarehouseId(), i.getProductId(), i.getSkuStockId()), i);
//        }
//        return inventoryMap;
//    }

    private Map<String, ShopProductDetailModel> getProductDetailMap() {
        List<ShopProductDetailModel> productDetailList = this.productDetailMapper.getShopProductDetailModelList(null);
        Map<String, ShopProductDetailModel> productDetailMap = new HashMap<>(productDetailList.size());
        for (ShopProductDetailModel d : productDetailList) {
            productDetailMap.put(this.getProductDetailMapKey(d.getWarehouseType(), d.getProductId()), d);
        }
        return productDetailMap;
    }

    private String getProductDetailMapKey(Integer warehouseType, Long productId) {
        return warehouseType + "_" + productId;
    }



    /**
     * ① 修改并更新复合商品价格
     * ② 返回更新历史
     * 3, 同步购物车中复合商品的价格
     */
    private List<ShopChangeProductPriceHistory> updateCompositeProductPrice(ShopChangeProductPriceDetail detail, Integer warehouseType, LoginUser loginUser,Integer changeProductPriceType) {
        List<ShopChangeProductPriceHistory> historyList = new ArrayList<>();
        List<ShopProductCombinRemovable> combineRemovableList = this.iShopProductCombinRemovableService.list(new LambdaQueryWrapper<ShopProductCombinRemovable>()
                .eq(ShopProductCombinRemovable::getProductCombinId, detail.getProductId()));
        if (combineRemovableList == null || combineRemovableList.isEmpty()) {
            return historyList;
        }
        ShopChangeProductPriceHistory history;
        ShopProductChangePriceCompositeModel tempModel = null;
        for (ShopProductCombinRemovable c : combineRemovableList) {

            if (detail.getCompositeModelList() != null) {
                for (ShopProductChangePriceCompositeModel compositeModel : detail.getCompositeModelList()) {
                    if (compositeModel.getCompositeProductId().compareTo(c.getProductMainId()) == 0) {
                        tempModel = compositeModel;
                    }
                }
            }
            if (tempModel == null) {
                continue;
                //throw new RuntimeException("can not find the shop_change_product_price_detail_composite record with composite_product_id : " + c.getProductCombinId());
            }

            ShopProduct shopProduct = shopProductService.getById(c.getProductMainId());
            if (DeleteStatus.Y.getCode().equals(shopProduct.getDeleteStatus())) {
                continue;
            }
            history = new ShopChangeProductPriceHistory();
            history.setType(changeProductPriceType);
            history.setExchangeCurrency(detail.getExchangeCurrency());
            history.setExchangeRateBefore(detail.getExchangeRateBefore());
            history.setExchangeRateAfter(detail.getExchangeRateAfter());

            if (warehouseType == WarehouseTypeEnum.DOMESTIC.getCode().intValue()) {
                ShopDomesticWarehouse w = this.domesticWarehouseService.getOneByProductId(c.getProductMainId());
                if (w != null ) {
                    // 设置【复合商品价格】与【流水】
                    this.setCompositeProductPrice(w, tempModel, history);
                    this.domesticWarehouseService.updateById(w);
                    historyList.add(history);
                }
                // 异步修改购物车价格
                asyncHandler.updateCartItemPrice(w, w, WarehouseTypeEnum.DOMESTIC.getCode(), loginUser);
            } else if (warehouseType == WarehouseTypeEnum.BONDED.getCode().intValue()) {
                ShopBondedWarehouse w = this.bondedWarehouseService.getOneByProductId(c.getProductMainId());
                if (w != null ) {
                    // 设置【复合商品价格】与【流水】
                    this.setCompositeProductPrice(w, tempModel, history);
                    this.bondedWarehouseService.updateById(w);
                    historyList.add(history);
                }
                // 异步修改购物车价格
                asyncHandler.updateCartItemPrice(w, w, WarehouseTypeEnum.BONDED.getCode(), loginUser);
            } else {
                ShopOverseasWarehouse w = this.overseasWarehouseService.getOneByProductId(c.getProductMainId());
                if (w != null ) {
                    // 设置【复合商品价格】与【流水】
                    this.setCompositeProductPrice(w, tempModel, history);
                    this.overseasWarehouseService.updateById(w);
                    historyList.add(history);
                }
                // 异步修改购物车价格
                asyncHandler.updateCartItemPrice(w, w, WarehouseTypeEnum.OVERSEAS.getCode(), loginUser);
            }


        }
        return historyList;
    }

    /**
     * 【复合商品】价格
     */
    private void setCompositeProductPrice(ShopSuperWarehouse warehouse, ShopProductChangePriceCompositeModel tempModel, ShopChangeProductPriceHistory history) {

        BigDecimal newPrice = tempModel.getPrice() == null ? BigDecimal.ZERO : tempModel.getPrice();
        BigDecimal newAgentPrice = tempModel.getAgentPrice() == null ? BigDecimal.ZERO : tempModel.getAgentPrice();
        BigDecimal newSecAgentPrice = tempModel.getSecAgentPrice() == null ? BigDecimal.ZERO : tempModel.getSecAgentPrice();
        BigDecimal newRegionalAgentPrice = tempModel.getRegionalAgentPrice() == null ? BigDecimal.ZERO : tempModel.getRegionalAgentPrice();
        BigDecimal newProvincialAgentPrice = tempModel.getProvincialAgentPrice() == null ? BigDecimal.ZERO : tempModel.getProvincialAgentPrice();
        BigDecimal newOriginalPrice = tempModel.getOriginalPrice() == null ? BigDecimal.ZERO : tempModel.getOriginalPrice();
        BigDecimal newTotalProfitPrice = tempModel.getTotalProfitPrice() == null ? BigDecimal.ZERO : tempModel.getTotalProfitPrice();
        BigDecimal newTotalProfit = tempModel.getTotalProfit() == null ? BigDecimal.ZERO : tempModel.getTotalProfit();

        BigDecimal oldPrice = warehouse.getPrice() == null ? BigDecimal.ZERO : warehouse.getPrice();
        BigDecimal oldAgentPrice = warehouse.getAgentPrice() == null ? BigDecimal.ZERO : warehouse.getAgentPrice();
        BigDecimal oldSecAgentPrice = warehouse.getSecAgentPrice() == null ? BigDecimal.ZERO : warehouse.getSecAgentPrice();
        BigDecimal oldRegionalAgentPrice = warehouse.getRegionalAgentPrice() == null ? BigDecimal.ZERO : warehouse.getRegionalAgentPrice();
        BigDecimal oldProvincialAgentPrice = warehouse.getProvincialAgentPrice() == null ? BigDecimal.ZERO : warehouse.getProvincialAgentPrice();
        BigDecimal oldOriginalPrice = warehouse.getOriginalPrice() == null ? BigDecimal.ZERO : warehouse.getOriginalPrice();
        BigDecimal oldTotalProfitPrice = tempModel.getTotalProfitPriceBefore() == null ? BigDecimal.ZERO : tempModel.getTotalProfitPriceBefore();
        BigDecimal oldTotalProfit = tempModel.getTotalProfitBefore() == null ? BigDecimal.ZERO : tempModel.getTotalProfitBefore();

        warehouse.setPrice(newPrice);
        warehouse.setAgentPrice(newAgentPrice);
        warehouse.setSecAgentPrice(newSecAgentPrice);
        warehouse.setRegionalAgentPrice(newRegionalAgentPrice);
        warehouse.setProvincialAgentPrice(newProvincialAgentPrice);
        warehouse.setOriginalPrice(newOriginalPrice);

        // 设置历史
        history.setProductId(warehouse.getProductId());
        history.setPriceBefore(oldPrice);
        history.setPriceAfter(newPrice);
        history.setAgentPriceBefore(oldAgentPrice);
        history.setAgentPriceAfter(newAgentPrice);
        history.setSecAgentPriceBefore(oldSecAgentPrice);
        history.setSecAgentPriceAfter(newSecAgentPrice);
        history.setRegionalAgentPriceBefore(oldRegionalAgentPrice);
        history.setRegionalAgentPriceAfter(newRegionalAgentPrice);
        history.setProvincialAgentPriceBefore(oldProvincialAgentPrice);
        history.setProvincialAgentPriceAfter(newProvincialAgentPrice);
        history.setOriginalPriceBefore(oldOriginalPrice);
        history.setOriginalPriceAfter(newOriginalPrice);
        history.setTotalProfitPriceBefore(oldTotalProfitPrice);
        history.setTotalProfitPriceAfter(newTotalProfitPrice);
        history.setTotalProfit(newTotalProfit);
        history.setTotalProfitBefore(oldTotalProfit);
        /*history.setExchangeCurrency(tempModel.getExchangeCurrency());
        history.setExchangeRateBefore(tempModel.getExchangeRateBefore());
        history.setExchangeRateAfter(tempModel.getExchangeRateAfter());*/

    }

    @Override
    public BigDecimal getPriceByQuery(Long productId, Integer warehouseType, Long skuStockId) {
        return baseMapper.getPriceByQuery(productId,warehouseType,skuStockId);
    }
}
