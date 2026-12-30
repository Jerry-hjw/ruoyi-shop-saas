package com.ruoyi.shop.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.ruoyi.common.constant.Constants;
import com.ruoyi.common.constant.HttpStatus;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.core.page.PageDomain;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.core.page.TableSupport;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.ServletUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.erp.common.enums.*;
import com.ruoyi.erp.service.*;
import com.ruoyi.erp.util.ErpCommonUtil;
import com.ruoyi.framework.web.service.TokenService;
import com.ruoyi.model.*;
import com.ruoyi.model.domain.*;
import com.ruoyi.model.exception.ApiErrorCode;
import com.ruoyi.model.exception.ApiException;
import com.ruoyi.shop.common.enums.WarehouseTypeEnum;
import com.ruoyi.shop.common.enums.*;
import com.ruoyi.shop.domain.ShopProductAttributeValue;
import com.ruoyi.shop.domain.*;
import com.ruoyi.shop.form.ShopProductForm;
import com.ruoyi.shop.form.SupplierCompareForm;
import com.ruoyi.shop.handler.AsyncHandler;
import com.ruoyi.shop.handler.ChangeProductPriceHandler;
import com.ruoyi.shop.handler.InventoryCostAndQty;
import com.ruoyi.shop.mapper.*;
import com.ruoyi.shop.model.*;
import com.ruoyi.shop.service.*;
import com.ruoyi.shop.tools.NotifyMessageTools;
import com.ruoyi.shop.tools.ProductTools;
import com.ruoyi.shop.utils.CommonUtils;
import com.ruoyi.system.service.ISysConfigService;
import com.ruoyi.system.service.ISysDictDataService;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/**
 * 商品信息Service业务层处理
 *
 * @author ruoyi
 * @date 2020-12-21
 */
@Service
public class ShopProductServiceImpl extends ServiceImpl<ShopProductMapper, ShopProduct> implements IShopProductService {

    private static final Logger logger = LoggerFactory.getLogger(ShopProductServiceImpl.class);
    @Value("${common.platformCurrency:HKD}")
    protected String platformCurrency;
    @Value("${common.shopType}")
    protected String shopType;
    @Autowired
    private IShopMemberPriceService shopMemberPriceService;
    @Autowired
    private IShopProductLadderService shopProductLadderService;
    @Autowired
    private IShopProductFullReductionService shopProductFullReductionService;
    @Autowired
    private IShopSkuStockService shopSkuStockService;
    @Autowired
    private IShopSubjectProductRelationService shopSubjectProductRelationService;
    @Autowired
    private IShopPrefrenceAreaProductRelationService shopPrefrenceAreaProductRelationService;
    @Autowired
    private ShopProductLadderMapper shopProductLadderMapper;
    @Autowired
    private ShopProductFullReductionMapper shopProductFullReductionMapper;
    @Autowired
    private IShopProductAttributeValueService shopProductAttributeValueService;
    @Autowired
    private ShopSubjectProductRelationMapper shopSubjectProductRelationMapper;
    @Autowired
    private ShopPrefrenceAreaProductRelationMapper shopPrefrenceAreaProductRelationMapper;
    @Autowired
    private ISysConfigService sysConfigService;
    @Autowired
    private IShopProductCombinService shopProductCombinService;
    @Autowired
    private IShopProductCombinRemovableService shopProductCombinRemovableService;
    @Autowired
    @Lazy
    private AsyncHandler asyncHandler;
    @Autowired
    private IShopCouponProductRelationService couponProductRelationService;
    @Autowired
    private IShopHomeRecommendProductService iShopHomeRecommendProductService;
    @Autowired
    private IShopHomeNewProductService iShopHomeNewProductService;
    @Autowired
    private IErpInventoryService iErpInventoryService;
    @Autowired
    private IShopBondedWarehouseService iShopBondedWarehouseService;
    @Autowired
    private IShopDomesticWarehouseService iShopDomesticWarehouseService;
    @Autowired
    private IShopOverseasWarehouseService iShopOverseasWarehouseService;
    @Autowired
    private IErpWarehouseService warehouseSevice;
    @Autowired
    private IErpStockInDetailService iErpStockInDetailService;
    @Autowired
    private IErpStockInService erpStockInService;
    @Autowired
    private IErpUnitService erpUnitService;
    @Autowired
    private IErpPurchaseOrderDetailService erpPurchaseOrderDetailService;
    @Autowired
    private IErpWarehouseProductsService erpWarehouseProductsService;
    @Autowired
    private IShopProductCategoryService shopProductCategoryService;
    @Autowired
    private IShopProductAttributeCategoryService shopProductAttributeCategoryService;
    @Autowired
    private ProductTools productTools;
    @Autowired
    private IShopCodeOriginWineryService codeOriginWineryService;
    @Autowired
    private TokenService tokenService;
    @Autowired
    private IShopProductAssociationService shopProductAssociationService;
    @Autowired
    private IShopChangeProductPriceHistoryService shopChangeProductPriceHistoryService;
    @Autowired
    private NotifyMessageTools messageTools;
    @Autowired
    private ChangeProductPriceHandler changeProductPriceHandler;
    @Autowired
    private IErpPlatformService erpPlatformService;
    @Autowired
    private ISysDictDataService sysDictDataService;
    @Autowired
    private IShopProductAttributeService shopProductAttributeService;
    @Autowired
    private IShopCodeOriginWineryService shopCodeOriginWineryService;
    @Autowired
    private IShopBrandService shopBrandService;
    @Autowired
    private IErpB2bPurchaseOrderDetailService erpB2bPurchaseOrderDetailService;
    @Autowired
    private ShopProductPricePercentageService shopProductPricePercentageService;
    @Autowired
    private IShopBaseExchangeRateService iShopBaseExchangeRateService;
    @Autowired
    private IShopChangeExchangeService shopChangeExchangeService;
    @Autowired
    private IShopChangeProductPriceService iShopChangeProductPriceService;




    @Override
    public int create(ShopProductModel model, Integer productType) {
        int count;
        String projectName = sysConfigService.getConfigValueByConfigKey("file.server.project.name");
        //创建商品
        //将图片自带的项目名去掉
        if (StringUtils.isNotEmpty(model.getPic())) {
            model.setPic(model.getPic().replaceAll(projectName, ""));
        }
        if (StringUtils.isNotEmpty(model.getAlbumPics())) {
            model.setAlbumPics(model.getAlbumPics().replaceAll(projectName, ""));
        }
        if (StringUtils.isNotEmpty(model.getDetailHtml())) {
            model.setDetailHtml(model.getDetailHtml().replaceAll(projectName.substring(1), ""));
        }
        if (StringUtils.isNotEmpty(model.getDetailMobileHtml())) {
            model.setDetailMobileHtml(model.getDetailMobileHtml().replaceAll(projectName.substring(1), ""));
        }
        model.setProductType(productType);
        model.setCreateTime(new Date());
        model.setPosUpdateTime(new Date());
        model.setId(null);
        model.setSale(0L);
        if (ProductType.COMBINPRODUCT.getCode().equals(productType)) {
            model.setBelongWarehouse(String.valueOf(model.getWarehouseType()));
        } else {
            model.setBelongWarehouse(this.sortBelongWarehouse(model.getWarehouseTypes()));
        }
        //生成商品编码
        this.setProductCode(model, model);
        // 判断product_sn是否为空
        QueryWrapper<ShopProduct> qw = new QueryWrapper<>();
        qw.eq("product_sn", model.getProductSn());
        qw.eq("delete_status", DeleteStatus.N.getCode());
        Integer re = baseMapper.selectCount(qw);
        if (re > 0) {
            return -1;
        }

        if (model.getProductType() == ProductType.SINGPRODUCT.getCode().intValue()) {
            if (model.getExchangeAutoPrice() == 0) {
                model.setExchangeFloatingRatio(null);
                model.setExchangeMaxFloatingRatio(null);
                model.setExchangeMinProfit(null);
                model.setExchangeCurrency(null);
            } else {
                model.setExchangeFloatingRatio(model.getExchangeFloatingRatio().divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP));
                model.setExchangeMaxFloatingRatio(model.getExchangeMaxFloatingRatio().divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP));
            }
            model.setLastExchangeRate(null);
            baseMapper.insertSelective4Single(model);
        } else {
            baseMapper.insertSelective(model);
        }
        //根据促销类型设置价格：会员价格、阶梯价格、满减价格
        Long productId = model.getId();
        // updateEnPrimeurPrice(model);
        //会员价格
        relateAndInsertList(shopMemberPriceService, model.getMemberPriceList(), productId);
        //阶梯价格
        relateAndInsertList(shopProductLadderService, model.getProductLadderList(), productId);
        //满减价格
        relateAndInsertList(shopProductFullReductionService, model.getProductFullReductionList(), productId);
        if (ProductType.COMBINPRODUCT.getCode().equals(productType)) {

            if (model.getPublishStatus().equals(ProductPublishStatus.ON_SALE.getCode())) {
                throw new RuntimeException("商品尚未调价，不可上架");
            }

            //添加套装单品
            shopProductCombinService.create(model.getCombinProductList(), productId);
            //绑定关联套装商品
            if (model.getCombinToCombinList() != null && model.getCombinToCombinList().size() > 0) {
                shopProductCombinService.insertCombinToCombins(model.getCombinToCombinList(), productId);
            }
        } else {
            if (ProductIsRemovableEnum.Y.getCode().equals(model.getIsRemovable())) {
                shopProductCombinRemovableService.create(model.getCombinProductList(), productId);
            }
            //处理sku的编码
//            handleSkuStockCode(model.getSkuStockList(),productId,projectName);
//            handleSkuStockCode(model.getSkuStockBondedList(),productId,projectName);
//            handleSkuStockCode(model.getSkuStockDomesticList(),productId,projectName);
//            handleSkuStockCode(model.getSkuStockOverseasList(),productId,projectName);
            //添加sku库存信息
//            relateAndInsertList(shopSkuStockService, model.getSkuStockList(), productId);
            //添加保税仓信息
            if (model.getBelongWarehouse().contains("0")) {
                model.getBondedWarehouse().setSale(0L);
                saveProductWarehouse(model.getBondedWarehouse(), model, model.getSkuStockBondedList(), model.getProductAttributeValueBondedList(), WarehouseTypeEnum.BONDED.getCode(), projectName, model.getSpecType(), model.getName());
            }
            //添加国内仓信息
            if (model.getBelongWarehouse().contains("1")) {
                model.getDomesticWarehouse().setSale(0L);
                saveProductWarehouse(model.getDomesticWarehouse(), model, model.getSkuStockDomesticList(), model.getProductAttributeValueDomesticList(), WarehouseTypeEnum.DOMESTIC.getCode(), projectName, model.getSpecType(), model.getName());
            }
            //添加海外仓信息
            if (model.getBelongWarehouse().contains("2")) {
                model.getOverseasWarehouse().setSale(0L);
                saveProductWarehouse(model.getOverseasWarehouse(), model, model.getSkuStockOverseasList(), model.getProductAttributeValueOverseasList(), WarehouseTypeEnum.OVERSEAS.getCode(), projectName, model.getSpecType(), model.getName());
            }

        }
        //添加商品参数,添加自定义商品规格
        relateAndInsertList(shopProductAttributeValueService, model.getProductAttributeValueList(), productId);
        //关联专题
        relateAndInsertList(shopSubjectProductRelationService, model.getSubjectProductRelationList(), productId);
        //关联优选
        relateAndInsertList(shopPrefrenceAreaProductRelationService, model.getPrefrenceAreaProductRelationList(), productId);
        //添加商品关联关系
        if (model.getSelectAssociateProductList() != null && model.getSelectAssociateProductList().size() > 0) {
            this.saveAssociationProduct(model, false);
        }
        count = 1;
        return count;
    }


    private String sortBelongWarehouse(String belongWarehouse) {
        if (StringUtils.isBlank(belongWarehouse)) {
            return null;
        }

        String[] strArr = belongWarehouse.split(",");
        for (int i = 0; i < strArr.length - 1; i++) {
            for (int j = 0; j < strArr.length - 1 - i; j++) {
                if (Integer.parseInt(strArr[j]) > Integer.parseInt(strArr[j + 1])) {        // 相邻元素两两对比
                    String temp = strArr[j + 1];        // 元素交换
                    strArr[j + 1] = strArr[j];
                    strArr[j] = temp;
                }
            }
        }

        StringBuilder resultStr = new StringBuilder();
        for (int x = 0; x < strArr.length; x++) {
            if (x == strArr.length - 1) {
                resultStr.append(strArr[x]);
            } else {
                resultStr.append(strArr[x]).append(",");
            }
        }
        return resultStr.toString();
    }

    @Override
    public ShopProductResult getUpdateInfo(Long id, Integer productType) {
        String projectName = sysConfigService.getConfigValueByConfigKey("file.server.project.name");
//        String isOpenErpStock = sysConfigService.getConfigValueByConfigKey("shop.erp.stock.isOpen");
        ShopProductResult shopProductResult = baseMapper.getUpdateInfo(id, projectName);
        if (StringUtils.isNotEmpty(shopProductResult.getDetailHtml())) {
            shopProductResult.setDetailHtml(shopProductResult.getDetailHtml().replaceAll(Constants.RESOURCE_PREFIX, projectName + Constants.RESOURCE_PREFIX));
        }
        if (StringUtils.isNotEmpty(shopProductResult.getDetailMobileHtml())) {
            shopProductResult.setDetailMobileHtml(shopProductResult.getDetailMobileHtml().replaceAll(Constants.RESOURCE_PREFIX, projectName + Constants.RESOURCE_PREFIX));
        }
        if (StringUtils.isNotEmpty(shopProductResult.getPic())) {
            shopProductResult.setPic(shopProductResult.getPic().replaceAll(Constants.RESOURCE_PREFIX, projectName + Constants.RESOURCE_PREFIX));
        }
        if (StringUtils.isNotEmpty(shopProductResult.getAlbumPics())) {
            shopProductResult.setAlbumPics(shopProductResult.getAlbumPics().replaceAll(Constants.RESOURCE_PREFIX, projectName + Constants.RESOURCE_PREFIX));
        }
        //当设置库存为erp控制时
//        if("true".equals(isOpenErpStock)){
//            setSkuStockErp(shopProductResult);
//        }
        //当该商品为套装时添加所绑定单品的属性进去
        if (ProductType.COMBINPRODUCT.getCode().equals(productType)) {
            shopProductResult.setCombinProductList(shopProductCombinService.getCombinProductModel(id));
            shopProductResult.setCombinToCombinList(shopProductCombinService.getCombinToCombin(id));
        }
        if (ProductIsRemovableEnum.Y.getCode().equals(shopProductResult.getIsRemovable())) {
            shopProductResult.setCombinProductList(shopProductCombinRemovableService.getCombinProductModel(id));
        }

        LambdaQueryWrapper<ShopProductPricePercentage> lqw = new LambdaQueryWrapper<>();
        lqw.orderByDesc(ShopProductPricePercentage::getCreateTime);
        List<ShopProductPricePercentage> list = this.shopProductPricePercentageService.list(lqw);
        if (ProductType.SINGPRODUCT.getCode().equals(shopProductResult.getProductType())) {
            if (shopProductResult.getExchangeFloatingRatio() == null && list != null && list.size() > 0) {
                shopProductResult.setExchangeFloatingRatio(list.get(0).getExchangeFloatingRatio());
            }
            if (shopProductResult.getExchangeMaxFloatingRatio() == null && list != null && list.size() > 0) {
                shopProductResult.setExchangeMaxFloatingRatio(list.get(0).getExchangeMaxFloatingRatio());
            }
            if (shopProductResult.getExchangeMinProfit() == null && list != null && list.size() > 0) {
                shopProductResult.setExchangeMinProfit(list.get(0).getExchangeMinProfit());
            }
        }

        //添加仓库信息
        setShopWarehouseAndSkuList(shopProductResult);
        shopProductResult.setSelectAssociateProductList(shopProductAssociationService.getProductByMainId(shopProductResult.getId(), null));
        this.setUnitCostAndInPrice(shopProductResult);
        return shopProductResult;
    }

    //添加预计成本价或最高成本价显示
    public void setUnitCostAndInPrice(ShopProductResult shopProductResult) {
        if (ProductType.COMBINPRODUCT.getCode().equals(shopProductResult.getProductType())) {
            InventoryCostAndQty inventoryCostAndQty = changeProductPriceHandler.getUnitCostAndStock(shopProductResult.getWarehouseType(), shopProductResult.getId(), null);
            shopProductResult.setUnitCostPrice(inventoryCostAndQty.getUnitCost());
            PurchaseDtlPriceQuery purchaseDtlPriceQuery = erpPurchaseOrderDetailService.QueryMaxAndLastPric(shopProductResult.getId(), null);
            ErpB2bPurchaseOrderDetail purchaseOrderDetail = erpB2bPurchaseOrderDetailService.getPurchaseOrder(shopProductResult.getId(), null);
            BigDecimal maxInPrice = purchaseDtlPriceQuery.getMaxPrice().compareTo(purchaseOrderDetail.getHighPurchaseUniPrice()) > 0 ? purchaseDtlPriceQuery.getMaxPrice() : purchaseOrderDetail.getHighPurchaseUniPrice();
            shopProductResult.setMaxInPrice(maxInPrice);
            //shopProductResult.setMaxInPrice(purchaseDtlPriceQuery.getMaxPrice());
            return;
        }
        Integer specType = shopProductResult.getSpecType();
        if (shopProductResult.getBelongWarehouse().contains(WarehouseTypeEnum.BONDED.getCode().toString())) {
            this.setUnitCostAndInPrice(specType, shopProductResult.getBondedWarehouse(), shopProductResult.getSkuStockBondedList(), WarehouseTypeEnum.BONDED.getCode());
        }
        if (shopProductResult.getBelongWarehouse().contains(WarehouseTypeEnum.DOMESTIC.getCode().toString())) {
            this.setUnitCostAndInPrice(specType, shopProductResult.getDomesticWarehouse(), shopProductResult.getSkuStockDomesticList(), WarehouseTypeEnum.DOMESTIC.getCode());
        }
        if (shopProductResult.getBelongWarehouse().contains(WarehouseTypeEnum.OVERSEAS.getCode().toString())) {
            this.setUnitCostAndInPrice(specType, shopProductResult.getOverseasWarehouse(), shopProductResult.getSkuStockOverseasList(), WarehouseTypeEnum.OVERSEAS.getCode());
        }
    }

    public void setUnitCostAndInPrice(Integer specType, ShopSuperWarehouse shopSuperWarehouse, List<ShopSkuStock> shopSkuStockList, Integer warehouseType) {
        InventoryCostAndQty inventoryCostAndQty;
        PurchaseDtlPriceQuery purchaseDtlPriceQuery;
        if (SpecTypeEnum.NULL.getCode().equals(specType)) {
            inventoryCostAndQty = changeProductPriceHandler.getUnitCostAndStock(warehouseType, shopSuperWarehouse.getProductId(), null);
            if (inventoryCostAndQty != null) {
                shopSuperWarehouse.setUnitCostPrice(inventoryCostAndQty.getUnitCost());
            }
            purchaseDtlPriceQuery = erpPurchaseOrderDetailService.QueryMaxAndLastPric(shopSuperWarehouse.getProductId(), null);
            ErpB2bPurchaseOrderDetail purchaseOrderDetail = erpB2bPurchaseOrderDetailService.getPurchaseOrder(shopSuperWarehouse.getProductId(), null);
            BigDecimal maxInPrice = purchaseDtlPriceQuery.getMaxPrice().compareTo(purchaseOrderDetail.getHighPurchaseUniPrice()) > 0 ? purchaseDtlPriceQuery.getMaxPrice() : purchaseOrderDetail.getHighPurchaseUniPrice();
            shopSuperWarehouse.setMaxInPrice(maxInPrice);
//            shopSuperWarehouse.setMaxInPrice(purchaseDtlPriceQuery.getMaxPrice());
        } else {
            for (ShopSkuStock shopSkuStock : shopSkuStockList) {
                inventoryCostAndQty = changeProductPriceHandler.getUnitCostAndStock(warehouseType, shopSuperWarehouse.getProductId(), shopSkuStock.getId());
                if (inventoryCostAndQty != null) {
                    shopSkuStock.setUnitCostPrice(inventoryCostAndQty.getUnitCost());
                }
                purchaseDtlPriceQuery = erpPurchaseOrderDetailService.QueryMaxAndLastPric(shopSuperWarehouse.getProductId(), shopSkuStock.getId());
                ErpB2bPurchaseOrderDetail purchaseOrderDetail = erpB2bPurchaseOrderDetailService.getPurchaseOrder(shopSuperWarehouse.getProductId(), shopSkuStock.getId());
                BigDecimal maxInPrice = purchaseDtlPriceQuery.getMaxPrice().compareTo(purchaseOrderDetail.getHighPurchaseUniPrice()) > 0 ? purchaseDtlPriceQuery.getMaxPrice() : purchaseOrderDetail.getHighPurchaseUniPrice();
                shopSkuStock.setMaxInPrice(maxInPrice);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateOne(Long id, ShopProductModel model, Integer productType) {
        LoginUser loginUser = tokenService.getLoginUser(ServletUtils.getRequest());
        String projectName = sysConfigService.getConfigValueByConfigKey("file.server.project.name");
        boolean isOpenPrice = Boolean.parseBoolean((sysConfigService.getConfigValueByConfigKey("shop.price.adjustment.isOpen")));
        int count;
        //更新商品信息
        ShopProduct shopProductOld = this.getById(id);
        //将图片自带的项目名去掉
        if (StringUtils.isNotEmpty(model.getPic())) {
            model.setPic(model.getPic().replaceAll(projectName, ""));
        }
        if (StringUtils.isNotEmpty(model.getAlbumPics())) {
            model.setAlbumPics(model.getAlbumPics().replaceAll(projectName, ""));
        }
        if (StringUtils.isNotEmpty(model.getDetailHtml())) {
            model.setDetailHtml(model.getDetailHtml().replaceAll(projectName.substring(1), ""));
        }
        if (StringUtils.isNotEmpty(model.getDetailMobileHtml())) {
            model.setDetailMobileHtml(model.getDetailMobileHtml().replaceAll(projectName.substring(1), ""));
        }
        model.setId(id);
        model.setBelongWarehouse(this.sortBelongWarehouse(model.getWarehouseTypes()));
        if (this.checkPosUpdateTime(model)) {
            model.setPosUpdateTime(new Date());
        }
        if (ProductType.COMBINPRODUCT.getCode().equals(productType)) {
            QueryWrapper<ShopProduct> qw = new QueryWrapper<>();
            qw.eq("product_sn", model.getProductSn());
            qw.eq("delete_status", DeleteStatus.N.getCode());
            qw.ne("id", model.getId());
            Integer re = baseMapper.selectCount(qw);
            if (re > 0) {
                return -1;
            }
        }
        List<ShopProduct> combinRemovableList = new ArrayList<>();
        if (model.getProductType() == ProductType.SINGPRODUCT.getCode().intValue()) {
            BigDecimal exchangeFloatingRatio = model.getExchangeFloatingRatio().divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            BigDecimal exchangeMaxFloatingRatio = model.getExchangeMaxFloatingRatio().divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            model.setExchangeFloatingRatio(exchangeFloatingRatio);
            model.setExchangeMaxFloatingRatio(exchangeMaxFloatingRatio);

            combinRemovableList = shopProductCombinRemovableService.getShopProductCombinRemovableList(id);

            //编辑商品时修改了锚定币种并且已调过价，需要修改汇率
            int size = shopChangeProductPriceHistoryService.getHistoryList(model.getId()).size();
            if (!Objects.equals(model.getExchangeCurrency(), shopProductOld.getExchangeCurrency())) {
                ShopBaseExchangeRate baseRate = iShopBaseExchangeRateService.getOne(platformCurrency, model.getExchangeCurrency());
                BigDecimal baseRateExchangeRate = BigDecimal.ZERO;
                if (baseRate != null) {
                    baseRateExchangeRate = baseRate.getExchangeRate();
                }
                if (size > 0) {
                        model.setLastExchangeRate(baseRateExchangeRate);
                        //判断复合商品有没有调价
                        judgeCombinRemovePriceChange(model, combinRemovableList,baseRateExchangeRate);

                } else {
                    judgeCombinRemovePriceChange(model, combinRemovableList,baseRateExchangeRate);
                }

            }
            //同步修改单品关联的复合商品的汇率浮动自动调价 最低百分比 最高百分比 最低利润金额
            if (CollectionUtil.isNotEmpty(combinRemovableList)) {
                if (!model.getExchangeAutoPrice().equals(shopProductOld.getExchangeAutoPrice())) {
                    updateCombinRemovableProperties(combinRemovableList,item->{
                        item.setExchangeAutoPrice(model.getExchangeAutoPrice());
                    });
                }


                if (model.getExchangeAutoPrice() == 1 ) {
                    updateCombinRemovableProperties(combinRemovableList,item->{
                        item.setExchangeFloatingRatio(exchangeFloatingRatio);
                        item.setExchangeMaxFloatingRatio(exchangeMaxFloatingRatio);
                        item.setExchangeMinProfit(model.getExchangeMinProfit());
                    });
                }

            }
        }

        //生成商品编码
//        this.setProductCode(product,model);
        baseMapper.updateByPrimaryKeySelective(model);

        //更新复合商品的期酒价
        updateEnPrimeurPrice(model);

        if (!CollectionUtils.isEmpty(combinRemovableList)) {
//            this.updateBatchById(combinRemovableList);
            combinRemovableList.forEach(item->{
                LambdaUpdateWrapper<ShopProduct> luw = new LambdaUpdateWrapper<>();
                luw.set(ShopProduct::getExchangeAutoPrice, item.getExchangeAutoPrice())
                        .set(ShopProduct::getExchangeCurrency, item.getExchangeCurrency())
                        .set(ShopProduct::getLastExchangeRate, item.getLastExchangeRate())
                        .set(ShopProduct::getExchangeFloatingRatio, item.getExchangeFloatingRatio())
                        .set(ShopProduct::getExchangeMaxFloatingRatio, item.getExchangeMaxFloatingRatio())
                        .set(ShopProduct::getExchangeMinProfit, item.getExchangeMinProfit())
                        .eq(ShopProduct::getId, item.getId());
                update(null, luw);
            });
        }

        //会员价格
        ShopMemberPriceExample pmsMemberPriceExample = new ShopMemberPriceExample();
        pmsMemberPriceExample.createCriteria().andProductIdEqualTo(id);
        shopMemberPriceService.deleteByExample(pmsMemberPriceExample);
        relateAndInsertList(shopMemberPriceService, model.getMemberPriceList(), id);
        //阶梯价格
        ShopProductLadderExample ladderExample = new ShopProductLadderExample();
        ladderExample.createCriteria().andProductIdEqualTo(id);
        shopProductLadderMapper.deleteByExample(ladderExample);
        relateAndInsertList(shopProductLadderService, model.getProductLadderList(), id);
        //满减价格
        ShopProductFullReductionExample fullReductionExample = new ShopProductFullReductionExample();
        fullReductionExample.createCriteria().andProductIdEqualTo(id);
        shopProductFullReductionMapper.deleteByExample(fullReductionExample);
        relateAndInsertList(shopProductFullReductionService, model.getProductFullReductionList(), id);
        //修改商品参数,添加自定义商品规格
        ShopProductAttributeValueExample productAttributeValueExample = new ShopProductAttributeValueExample();
        productAttributeValueExample.createCriteria().andProductIdEqualTo(id);
        shopProductAttributeValueService.deleteByExample(productAttributeValueExample);

        if (ProductType.COMBINPRODUCT.getCode().equals(productType)) {
            if (model.getPublishStatus().equals(ProductPublishStatus.ON_SALE.getCode())) {
                Boolean changePriceResult = shopChangeProductPriceHistoryService.getProductChangePriceWhether(id, null, model.getWarehouseType());
                if (!changePriceResult) {
                    throw new RuntimeException("商品尚未调价，不可上架");
                }
            } else {
                //商品下架时，判断是否为活动进行中商品
                Boolean offSaleValue = this.getProductActivityStatus(id, null, model.getWarehouseType());
                if (offSaleValue) {
                    throw new RuntimeException("活动进行中商品，不可以下架");
                }
            }


            relateAndInsertList(shopProductAttributeValueService, model.getProductAttributeValueList(), id);
            //先删除原来套装单品
            shopProductCombinService.delete(id);
//            //添加关联套装单品
            shopProductCombinService.create(model.getCombinProductList(), id);
//            //删除关联的组合商品
//            shopProductCombinService.deleteCombinToCombins(id);
//            //添加关联的组合商品
//            if(model.getCombinToCombinList() != null && model.getCombinToCombinList().size() > 0){
//                shopProductCombinService.insertCombinToCombins(model.getCombinToCombinList(),id);
//            }
            //更新购物车商品价格
            if (!isOpenPrice) {
                asyncHandler.updateCartItemPrice(model, shopProductOld, loginUser);
            }
        } else {
            //修改sku库存信息
//            handleUpdateSkuStockList(id, model,projectName);
            //商品上架发送通知对象

            if (StringUtils.isEmpty(model.getBelongWarehouse())) {
                model.setBelongWarehouse(this.getById(model.getId()).getBelongWarehouse());
            }
            if (model.getBelongWarehouse().contains(WarehouseTypeEnum.BONDED.getCode().toString()) && model.getBondedWarehouse() != null) {
                if (model.getBondedWarehouse().getId() != null) {
                    ShopBondedWarehouse shopBondedWarehouse = iShopBondedWarehouseService.getById(model.getBondedWarehouse().getId());
                    //上下架状态
                    this.checkPublishStatus(
                            model.getBondedWarehouse().getStatus(),
                            shopBondedWarehouse.getProductId(),
                            WarehouseTypeEnum.BONDED.getCode(),
                            model.getSkuStockBondedList());

                    iShopBondedWarehouseService.updateById(model.getBondedWarehouse());
                    if (SpecTypeEnum.NOTNULL.getCode().equals(model.getSpecType())) {
                        handleUpdateSkuStockList(id, model.getSkuStockBondedList(), projectName, model.getBondedWarehouse().getId(), WarehouseTypeEnum.BONDED.getCode(), isOpenPrice);
                    } else {
                        if (!isOpenPrice) {
                            asyncHandler.updateCartItemPrice(model.getBondedWarehouse(), shopBondedWarehouse, WarehouseTypeEnum.BONDED.getCode(), loginUser);
                        }
                    }
                    shopProductAttributeValueService.saveList(id, model.getBondedWarehouse().getId(), WarehouseTypeEnum.BONDED.getCode(), model.getProductAttributeValueBondedList());

                    //商品上架发送通知
                    if (!shopBondedWarehouse.getStatus().equals(model.getBondedWarehouse().getStatus()) && model.getBondedWarehouse().getStatus() == 1) {
                        messageTools.sendProductAddMessage(WarehouseTypeEnum.BONDED.getCode(), model.getName(), model.getId());
                    }

                } else {
                    saveProductWarehouse(model.getBondedWarehouse(), model, model.getSkuStockBondedList(), model.getProductAttributeValueBondedList(), WarehouseTypeEnum.BONDED.getCode(), projectName, model.getSpecType(), model.getName());
                }
            }
            if (model.getBelongWarehouse().contains(WarehouseTypeEnum.DOMESTIC.getCode().toString()) && model.getDomesticWarehouse() != null) {
                if (model.getDomesticWarehouse().getId() != null) {
                    ShopDomesticWarehouse shopDomesticWarehouse = iShopDomesticWarehouseService.getById(model.getDomesticWarehouse().getId());
                    this.checkPublishStatus(
                            model.getDomesticWarehouse().getStatus(),
                            shopDomesticWarehouse.getProductId(),
                            WarehouseTypeEnum.DOMESTIC.getCode(),
                            model.getSkuStockDomesticList());


                    iShopDomesticWarehouseService.updateById(model.getDomesticWarehouse());
                    if (SpecTypeEnum.NOTNULL.getCode().equals(model.getSpecType())) {
                        handleUpdateSkuStockList(id, model.getSkuStockDomesticList(), projectName, model.getDomesticWarehouse().getId(), WarehouseTypeEnum.DOMESTIC.getCode(), isOpenPrice);
                    } else {
                        if (!isOpenPrice) {
                            asyncHandler.updateCartItemPrice(model.getDomesticWarehouse(), shopDomesticWarehouse, WarehouseTypeEnum.DOMESTIC.getCode(), loginUser);

                        }
                    }
                    shopProductAttributeValueService.saveList(id, model.getDomesticWarehouse().getId(), WarehouseTypeEnum.DOMESTIC.getCode(), model.getProductAttributeValueDomesticList());
                    //商品上架发送通知
                    if (!shopDomesticWarehouse.getStatus().equals(model.getDomesticWarehouse().getStatus()) && model.getDomesticWarehouse().getStatus() == 1) {
                        messageTools.sendProductAddMessage(WarehouseTypeEnum.DOMESTIC.getCode(), model.getName(), model.getId());
                    }

                } else {
                    saveProductWarehouse(model.getDomesticWarehouse(), model, model.getSkuStockDomesticList(), model.getProductAttributeValueDomesticList(), WarehouseTypeEnum.DOMESTIC.getCode(), projectName, model.getSpecType(), model.getName());
                }
            }
            if (model.getBelongWarehouse().contains(WarehouseTypeEnum.OVERSEAS.getCode().toString()) && model.getOverseasWarehouse() != null) {
                if (model.getOverseasWarehouse().getId() != null) {
                    ShopOverseasWarehouse shopOverseasWarehouse = iShopOverseasWarehouseService.getById(model.getOverseasWarehouse().getId());
                    this.checkPublishStatus(
                            model.getOverseasWarehouse().getStatus(),
                            shopOverseasWarehouse.getProductId(),
                            WarehouseTypeEnum.OVERSEAS.getCode(),
                            model.getSkuStockOverseasList());
                    iShopOverseasWarehouseService.updateById(model.getOverseasWarehouse());
                    if (SpecTypeEnum.NOTNULL.getCode().equals(model.getSpecType())) {
                        handleUpdateSkuStockList(id, model.getSkuStockOverseasList(), projectName, model.getOverseasWarehouse().getId(), WarehouseTypeEnum.OVERSEAS.getCode(), isOpenPrice);
                    } else {
                        if (!isOpenPrice) {
                            asyncHandler.updateCartItemPrice(model.getOverseasWarehouse(), shopOverseasWarehouse, WarehouseTypeEnum.OVERSEAS.getCode(), loginUser);
                        }
                    }
                    shopProductAttributeValueService.saveList(id, model.getOverseasWarehouse().getId(), WarehouseTypeEnum.OVERSEAS.getCode(), model.getProductAttributeValueOverseasList());
                    //商品上架发送通知
                    if (!shopOverseasWarehouse.getStatus().equals(model.getOverseasWarehouse().getStatus()) && model.getOverseasWarehouse().getStatus() == 1) {
                        messageTools.sendProductAddMessage(WarehouseTypeEnum.OVERSEAS.getCode(), model.getName(), model.getId());
                    }

                } else {
                    saveProductWarehouse(model.getOverseasWarehouse(), model, model.getSkuStockOverseasList(), model.getProductAttributeValueOverseasList(), WarehouseTypeEnum.OVERSEAS.getCode(), projectName, model.getSpecType(), model.getName());
                }

            }
        }
        //关联专题
        ShopSubjectProductRelationExample subjectProductRelationExample = new ShopSubjectProductRelationExample();
        subjectProductRelationExample.createCriteria().andProductIdEqualTo(id);
        shopSubjectProductRelationMapper.deleteByExample(subjectProductRelationExample);
        relateAndInsertList(shopSubjectProductRelationService, model.getSubjectProductRelationList(), id);
        //关联优选
        ShopPrefrenceAreaProductRelationExample prefrenceAreaExample = new ShopPrefrenceAreaProductRelationExample();
        prefrenceAreaExample.createCriteria().andProductIdEqualTo(id);
        shopPrefrenceAreaProductRelationMapper.deleteByExample(prefrenceAreaExample);
        relateAndInsertList(shopPrefrenceAreaProductRelationService, model.getPrefrenceAreaProductRelationList(), id);
        //关连人气推荐修改对应的商品名称
        List<ShopHomeRecommendProduct> shopHomeRecommendProductList = iShopHomeRecommendProductService.getRecommendProductByProductId(model.getId());
        if (!shopHomeRecommendProductList.isEmpty()) {
            for (ShopHomeRecommendProduct shopHomeRecommendProduct : shopHomeRecommendProductList) {
                shopHomeRecommendProduct.setProductName(model.getName());
                iShopHomeRecommendProductService.updateById(shopHomeRecommendProduct);
            }
        }
        //关联新品推荐修改对应的商品名称
        List<ShopHomeNewProduct> shopHomeNewProductList = iShopHomeNewProductService.getNewProductByProductId(model.getId());
        if (!shopHomeNewProductList.isEmpty()) {
            for (ShopHomeNewProduct shopHomeNewProduct : shopHomeNewProductList) {
                shopHomeNewProduct.setProductName(model.getName());
                iShopHomeNewProductService.updateById(shopHomeNewProduct);
            }
        }
        // 更新优惠券关联商品
        List<ShopCouponProductRelation> couponProductRelationList = this.couponProductRelationService.getListByProductId(model.getId());
        for (ShopCouponProductRelation obj : couponProductRelationList) {
            obj.setProductName(model.getName());
            obj.setProductSn(model.getProductSn());
            this.couponProductRelationService.updateById(obj);
        }
        //添加商品关联关系
        this.saveAssociationProduct(model, true);
        count = 1;
        return count;
    }

    private void judgeCombinRemovePriceChange(ShopProductModel model, List<ShopProduct> combinRemovableList,BigDecimal baseRateExchangeRate) {
        if (CollectionUtil.isNotEmpty(combinRemovableList)) {
            List<ShopProduct> updateList1 = new ArrayList<>();
            List<ShopProduct> updateList2 = new ArrayList<>();
            combinRemovableList.forEach(item->{
                int combinRemovableCount = shopChangeProductPriceHistoryService.getHistoryList(item.getId()).size();
                if (combinRemovableCount > 0) {
                    updateList1.add(item);
                }else{
                    updateList2.add(item);
                }
            });
            if (CollectionUtil.isNotEmpty(updateList1)) {
                updateCombinRemovableProperties(updateList1,item->{
                    item.setLastExchangeRate(baseRateExchangeRate);
                    item.setExchangeCurrency(model.getExchangeCurrency());
                });
            }

            if (CollectionUtil.isNotEmpty(updateList2)) {
                updateCombinRemovableProperties(updateList2,item->{
                    item.setExchangeCurrency(model.getExchangeCurrency());
                });
            }
        }
    }

    private void updateCombinRemovableProperties(List<ShopProduct> combinRemovableList, Consumer<ShopProduct> consumer) {
        if (CollectionUtil.isNotEmpty(combinRemovableList)) {
            combinRemovableList.forEach(consumer);
        }
    }

    private Boolean getProductActivityList(Long productId, Integer warehouseType, List<ShopSkuStock> skuStockList) {
        Boolean resultFinal;
        //无规格
        if (CollectionUtils.isEmpty(skuStockList)) {
            resultFinal = getProductActivityStatus(productId, null, warehouseType);
        } else {
            Boolean result;
            List<Integer> results = new ArrayList<>();
            for (ShopSkuStock shopSkuStock : skuStockList) {
                if (shopSkuStock.getStatus().equals(ProductPublishStatus.OFF_SALE.getCode())) {
                    result = getProductActivityStatus(productId, shopSkuStock.getId(), warehouseType);
                    results.add(result ? 1 : 0);
                }
            }
            // 1 0
            resultFinal = results.contains(1);
        }
        return resultFinal;
    }

    public Boolean getProductActivityStatus(Long productId, Long skuId, Integer warehouseType) {
        return baseMapper.getProductActivityQty(productId, skuId, warehouseType) > 0;
    }

    /**
     * 判断上架的商品会员价是否为0
     *
     * @return
     */
    private Boolean getChangePriceResult(Long productId, Integer warehouseType, List<ShopSkuStock> skuStockList) {
        Boolean changePriceResult = true;
        //无规格
        if (CollectionUtils.isEmpty(skuStockList)) {
            changePriceResult = shopChangeProductPriceHistoryService.getProductChangePriceWhether(productId, null, warehouseType);
        } else {
            //多规格商品
            Boolean result;
            List<Integer> results = new ArrayList<>();
            for (ShopSkuStock shopSkuStock : skuStockList) {
                //多个商品都点上架，一个调价，一个未调价 ,必须全部调价完成才允许上架
                if (shopSkuStock.getStatus().equals(ProductPublishStatus.ON_SALE.getCode())) {
                    result = shopChangeProductPriceHistoryService.getProductChangePriceWhether(productId, shopSkuStock.getId(), warehouseType);
                    results.add(result ? 1 : 0);
                }
            }
            // 1 1 0
            if (results.contains(0)) {
                changePriceResult = false;
            }
        }
        return changePriceResult;

    }

    public void checkPublishStatus(Integer publishStatus, Long productId, Integer warehouseType, List<ShopSkuStock> skuStockList) {
        if (publishStatus.equals(ProductPublishStatus.ON_SALE.getCode())) {
            Boolean result1 = getChangePriceResult(productId, warehouseType, skuStockList);
            if (!result1) {
                throw new RuntimeException("商品尚未调价，不可上架");
            }
        } else {
            Boolean result2 = getProductActivityList(productId, warehouseType, skuStockList);
            if (result2) {
                throw new RuntimeException("活动进行中商品，不可以下架");
            }
        }

    }

    //更新复合商品期酒价
    //model.getEnPrimeurPrice().compareTo(product.getEnPrimeurPrice())!=0
    private void updateEnPrimeurPrice(ShopProductModel model) {
        ShopProduct product = this.getById(model.getId());
        if (product.getIsRemovable().equals(ProductType.SINGPRODUCT.getCode())) {
            LambdaQueryWrapper<ShopProductCombinRemovable> lqw = new LambdaQueryWrapper<>();
            lqw.eq(ShopProductCombinRemovable::getProductCombinId, model.getId());
            List<ShopProductCombinRemovable> combinRemovableList = shopProductCombinRemovableService.list(lqw);
            if (combinRemovableList != null && combinRemovableList.size() > 0) {
                for (ShopProductCombinRemovable removable : combinRemovableList) {
                    ShopProduct shopProductRemovable = this.getById(removable.getProductMainId());
                    LambdaUpdateWrapper<ShopProduct> luw = new LambdaUpdateWrapper<>();
                    if (model.getEnPrimeurPrice() == null) {
                        luw.set(ShopProduct::getEnPrimeurPrice, null);
                    } else {
                        BigDecimal enPrimeurPrice = model.getEnPrimeurPrice().multiply(BigDecimal.valueOf(removable.getProductCombinStock()));
                        luw.set(ShopProduct::getEnPrimeurPrice, enPrimeurPrice);
                    }
                    luw.eq(ShopProduct::getId, shopProductRemovable.getId());
                    update(null, luw);
                }

            }

        }
    }

    public void saveAssociationProduct(ShopProductModel model, boolean isEdit) {
        if (model.getSelectAssociateProductList() == null) {
            return;
        }
        List<ShopProductAssociation> shopProductAssociationList = new ArrayList<>();
        for (ShopProduct shopProduct : model.getSelectAssociateProductList()) {
            this.setShopProductAssociation(model, shopProduct, shopProductAssociationList);
        }
        if (isEdit) {
            shopProductAssociationService.deleteByMainId(model.getId(), null);
        }
        shopProductAssociationService.saveBatch(shopProductAssociationList);
    }

    public void setShopProductAssociation(ShopProductModel model, ShopProduct shopProduct, List<ShopProductAssociation> shopProductAssociationList) {
        String[] warehouseTypss = model.getWarehouseTypes().split(",");
        for (String warehouseType : warehouseTypss) {
            if (shopProduct.getBelongWarehouse().contains(warehouseType)) {
                ShopProductAssociation shopProductAssociation = new ShopProductAssociation();
                shopProductAssociation.setProductId(model.getId());
                shopProductAssociation.setBundledProductId(shopProduct.getId());
                shopProductAssociation.setWarehouseType(Integer.parseInt(warehouseType));
                shopProductAssociationList.add(shopProductAssociation);
            }
        }
    }

    public boolean checkPosUpdateTime(ShopProduct shopProduct) {
        ShopProduct shopProductOld = this.getById(shopProduct.getId());
        if (StringUtils.isNotEmpty(shopProductOld.getPic()) && !shopProductOld.getPic().equals(shopProduct.getPic())) {
            return true;
        }
        if (StringUtils.isNotEmpty(shopProductOld.getAlbumPics()) && !shopProductOld.getAlbumPics().equals(shopProduct.getAlbumPics())) {
            return true;
        }
        return !shopProductOld.getName().equals(shopProduct.getName());
    }

    @Override
    public List<ShopProductSearchModel> search(ShopProductQueryParam productQueryParam) {
        if (productQueryParam.getWarehouseStatusType() != null) {
            if (productQueryParam.getWarehouseStatusType().equals(0)) {
                productQueryParam.setDomesticStatus(ProductPublishStatus.ON_SALE.getCode());
            } else if (productQueryParam.getWarehouseStatusType().equals(1)) {
                productQueryParam.setDomesticStatus(ProductPublishStatus.OFF_SALE.getCode());
            } else if (productQueryParam.getWarehouseStatusType().equals(2)) {
                productQueryParam.setOverseasStatus(ProductPublishStatus.ON_SALE.getCode());
            } else if (productQueryParam.getWarehouseStatusType().equals(3)) {
                productQueryParam.setOverseasStatus(ProductPublishStatus.OFF_SALE.getCode());
            } else if (productQueryParam.getWarehouseStatusType().equals(4)) {
                productQueryParam.setBondedStatus(ProductPublishStatus.ON_SALE.getCode());
            } else if (productQueryParam.getWarehouseStatusType().equals(5)) {
                productQueryParam.setBondedStatus(ProductPublishStatus.OFF_SALE.getCode());
            }
        }
        return this.baseMapper.search(productQueryParam);
    }

    @Override
    public List<ProductExportModel> getExProductModel(ShopProductQueryParam productQueryParam) {
        return baseMapper.getExProductModel(productQueryParam);
    }

    @Override
    public boolean updateDeleteStatus(List<Long> ids, Integer deleteStatus) {
        boolean flag;
        ShopProduct shopProduct;
        for (Long id : ids) {
            shopProduct = this.getById(id);
            shopProduct.setPosUpdateTime(new Date());
            shopProduct.setDeleteStatus(deleteStatus);
            flag = this.updateById(shopProduct);
            if (!flag) {
                throw new RuntimeException();
            }
            iShopHomeNewProductService.deleteByProductId(id);
            iShopHomeRecommendProductService.deleteByProductId(id);
        }
        return true;
    }

    @Override
    public boolean updatePublishStatus(List<Long> ids, Integer publishStatus) {
        boolean flag;
        ShopProduct shopProduct;
        for (Long id : ids) {
            shopProduct = this.getById(id);
            shopProduct.setPublishStatus(publishStatus);
            flag = this.updateById(shopProduct);
            if (!flag) {
                throw new RuntimeException();
            }
        }
        return true;
    }

    @Override
    public boolean updateNewStatus(List<Long> ids, Integer newStatus) {
        boolean flag;
        ShopProduct shopProduct;
        for (Long id : ids) {
            shopProduct = this.getById(id);
            shopProduct.setNewStatus(newStatus);
            flag = this.updateById(shopProduct);
            if (!flag) {
                throw new RuntimeException();
            }
        }
        return true;
    }

    @Override
    public boolean updateRecommendStatus(List<Long> ids, Integer recommendStatus) {
        boolean flag;
        ShopProduct shopProduct;
        for (Long id : ids) {
            shopProduct = this.getById(id);
            shopProduct.setRecommandStatus(recommendStatus);
            flag = this.updateById(shopProduct);
            if (!flag) {
                throw new RuntimeException();
            }
        }
        return true;
    }

    private void handleSkuStockCode(List<ShopSkuStock> skuStockList, Long productId, String projectName) {
        if (CollectionUtils.isEmpty(skuStockList)) {
            return;
        }
        for (int i = 0; i < skuStockList.size(); i++) {
            ShopSkuStock skuStock = skuStockList.get(i);
            if (StringUtils.isEmpty(skuStock.getSkuCode())) {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
                //日期
                String sb = sdf.format(new Date()) +
                        //四位商品id
                        String.format("%04d", productId) +
                        //三位索引id
                        String.format("%03d", i + 1);
                skuStock.setSkuCode(sb);
            }
            //删除图片项目名
            if (StringUtils.isNotEmpty(skuStock.getPic())) {
                skuStock.setPic(skuStock.getPic().replaceAll(projectName, ""));
            }
        }
    }


    private void handleUpdateSkuStockList(Long id, List<ShopSkuStock> currSkuList, String projectName, Long productWarehouseId, Integer warehouseType, boolean isOpenPrice) {
        //当前没有sku直接删除
        if (CollUtil.isEmpty(currSkuList)) {
            ShopSkuStockExample skuStockExample = new ShopSkuStockExample();
            skuStockExample.createCriteria().andProductIdEqualTo(id);
            shopSkuStockService.deleteByExample(skuStockExample);
            return;
        }

        //获取初始sku信息
        ShopSkuStockExample skuStockExample = new ShopSkuStockExample();
        skuStockExample.createCriteria().andProductIdEqualTo(id);
//        List<ShopSkuStock> oriStuList = shopSkuStockMapper.selectByExample(skuStockExample);
        List<ShopSkuStock> oriStuList = shopSkuStockService.getListByProductWarehouseId(productWarehouseId, warehouseType);
        //获取新增sku信息
        List<ShopSkuStock> insertSkuList = currSkuList.stream().filter(item -> item.getId() == null).collect(Collectors.toList());
        //获取需要更新的sku信息
        List<ShopSkuStock> updateSkuList = currSkuList.stream().filter(item -> item.getId() != null).collect(Collectors.toList());
        List<Long> updateSkuIds = updateSkuList.stream().map(ShopSkuStock::getId).collect(Collectors.toList());
        //获取需要删除的sku信息
        List<ShopSkuStock> removeSkuList = oriStuList.stream().filter(item -> !updateSkuIds.contains(item.getId())).collect(Collectors.toList());
        handleSkuStockCode(insertSkuList, id, projectName);
        handleSkuStockCode(updateSkuList, id, projectName);

        long count = insertSkuList.stream().filter(item -> item.getStatus().equals(ProductPublishStatus.ON_SALE.getCode())).count();
        if (count > 0) {
            throw new RuntimeException("商品尚未调价，不可上架");
        }
        //多规格商品,未上架可以不用管，但只要一个上架，就必须价格不能为0
        Boolean result;
        Boolean offSaleResult;
        List<Integer> results = new ArrayList<>();
        List<Integer> offSaleResults = new ArrayList<>();

        for (ShopSkuStock shopSkuStock : updateSkuList) {
            //多个商品都点上架，一个调价，一个未调价 ,必须全部调价完成才允许上架
            if (shopSkuStock.getStatus().equals(ProductPublishStatus.ON_SALE.getCode())) {
                result = shopChangeProductPriceHistoryService.getProductChangePriceWhether(shopSkuStock.getProductId(), shopSkuStock.getId(), warehouseType);
                results.add(result ? 1 : 0);
            } else {
                offSaleResult = getProductActivityStatus(shopSkuStock.getProductId(), shopSkuStock.getId(), warehouseType);
                offSaleResults.add(offSaleResult ? 1 : 0);
            }
        }
        if (results.contains(0)) {
            throw new RuntimeException("商品尚未调价，不可上架");
        }

        if (offSaleResults.contains(1)) {
            throw new RuntimeException("活动进行中商品，不可以下架");
        }

        //新增sku
        if (CollUtil.isNotEmpty(insertSkuList)) {
            for (ShopSkuStock shopSkuStock : insertSkuList) {
                shopSkuStock.setWarehouseType(warehouseType);
                shopSkuStock.setProductWarehouseId(productWarehouseId);
            }
            relateAndInsertList(shopSkuStockService, insertSkuList, id);
        }
        //删除sku
        if (CollUtil.isNotEmpty(removeSkuList)) {
            List<Long> removeSkuIds = removeSkuList.stream().map(ShopSkuStock::getId).collect(Collectors.toList());
            ShopSkuStockExample removeExample = new ShopSkuStockExample();
            removeExample.createCriteria().andIdIn(removeSkuIds);
            shopSkuStockService.deleteByExample(removeExample);
        }
        //修改sku
        if (CollUtil.isNotEmpty(updateSkuList)) {
            for (ShopSkuStock shopSkuStock : updateSkuList) {
                ShopSkuStock old = shopSkuStockService.getById(shopSkuStock.getId());
                shopSkuStock.setPriceOld(old.getPrice());
                shopSkuStock.setAgentPriceOld(old.getAgentPrice());
                shopSkuStock.setSecAgentPriceOld(old.getSecAgentPrice());
                shopSkuStock.setRegionalAgentPriceOld(old.getRegionalAgentPrice());
                shopSkuStock.setProvincialAgentPriceOld(old.getProvincialAgentPrice());
                shopSkuStock.setPriceOld(old.getPrice());
                shopSkuStockService.updateByPrimaryKeySelective(shopSkuStock);
            }
            if (!isOpenPrice) {
                asyncHandler.updateCartItemPrice(updateSkuList, tokenService.getLoginUser(ServletUtils.getRequest()));
            }
        }
        //更新默认价格
        updateShowPriceId(currSkuList, productWarehouseId, warehouseType);

    }

    public void updateShowPriceId(List<ShopSkuStock> shopSkuStockList, Long productWarehouseId, Integer warehouseType) {
        if (shopSkuStockList == null) {
            return;
        }
        for (ShopSkuStock shopSkuStock : shopSkuStockList) {
            if ("1".equals(shopSkuStock.getShowPriceSkuStatus())) {
                updateShowPriceId(productWarehouseId, shopSkuStock.getId(), warehouseType);
            }
        }
    }

    public void updateShowPriceId(Long productWarehouseId, Long skuId, Integer warehouseType) {
        if (WarehouseTypeEnum.BONDED.getCode().equals(warehouseType)) {
            iShopBondedWarehouseService.updateShowPriceId(productWarehouseId, skuId);
        } else if (WarehouseTypeEnum.DOMESTIC.getCode().equals(warehouseType)) {
            iShopDomesticWarehouseService.updateShowPriceId(productWarehouseId, skuId);
        } else {
            iShopOverseasWarehouseService.updateShowPriceId(productWarehouseId, skuId);
        }
    }


    /**
     * 建立和插入关系表操作
     *
     * @param service   可以操作的dao
     * @param dataList  要插入的数据
     * @param productId 建立关系的id
     */
    private void relateAndInsertList(IService service, List dataList, Long productId) {
        try {
            if (CollectionUtils.isEmpty(dataList)) {
                return;
            }
            for (Object item : dataList) {
                Method setId = item.getClass().getMethod("setId", Long.class);
                setId.invoke(item, (Long) null);
                Method setProductId = item.getClass().getMethod("setProductId", Long.class);
                setProductId.invoke(item, productId);
            }
            service.saveBatch(dataList);
        } catch (Exception e) {
            logger.error("创建产品出错:{}", ExceptionUtils.getStackTrace(e));
            throw new RuntimeException(e.getMessage());
        }
    }


    @Override
    public List<ShopProduct> getRecommendList(Integer pageSize, Integer currentPage, Long parentId) {
        if (StringUtils.isNotNull(pageSize) && StringUtils.isNotNull(currentPage)) {
            PageHelper.startPage(currentPage, pageSize);
        }
        return baseMapper.selectRecommendProduct(parentId);
    }


    @Override
    public List<ShopProductInventoryWarnModel> getProductInventoryWarnList(ShopProductInventoryWarnModel queryParams) {
        return initSpec(this.baseMapper.selectInventoryWarnList(queryParams));
    }


    @Override
    public TableDataInfo getProductListByWarehouseTypeAndFormNew(ShopProductForm queryParams) {
        if (queryParams.getWarehouseType() == null) {
            return null;
        }

        if (queryParams.getPageSize() != null && queryParams.getCurrentPage() != null) {
            PageHelper.startPage(queryParams.getCurrentPage(), queryParams.getPageSize());
        }

        List<ShopProductChangePriceModel> productModelList = this.baseMapper.getWarehouseProductListNew(queryParams);
        List<ShopProductChangePriceFinalModel> productModelFinalList = new ArrayList<>();
        Calendar cal = Calendar.getInstance();
        cal.setTime(new Date());
        cal.add(Calendar.YEAR, 50);
        if (productModelList.size() > 0) {
            ShopProductChangePriceFinalModel productModelFinal;
            for (ShopProductChangePriceModel productModel : productModelList) {
                productModelFinal = new ShopProductChangePriceFinalModel();
                productModelFinal.setProductId(productModel.getProductId());
                productModelFinal.setProductSn(productModel.getProductSn());
                productModelFinal.setProductName(productModel.getProductName());
                productModelFinal.setProductUnit(productModel.getProductUnit());
                productModelFinal.setSkuStockId(productModel.getSkuStockId());
                productModelFinal.setIsRemovable(productModel.getIsRemovable());
                productModelFinal.setWarehouseType(productModel.getWarehouseType());

                if (productModel.getProductType().equals(ProductType.SINGPRODUCT.getCode())) {
                    if (productModel.getIsRemovable().equals(ProductIsRemovableEnum.Y.getCode())) {
                        ShopProductCombinRemovableModel shopProduct = baseMapper.getProduct(productModel.getProductId(), queryParams.getWarehouseType());
                        productModelFinal.setProductType(ProductType.COMPOSITEPRODUCT.getCode());
                        productModelFinal.setRelateProductId(shopProduct.getProductCombinId());
                        productModelFinal.setRelateSkuStockId(shopProduct.getProductCombinSkuId());
                        productModelFinal.setCombinQty(shopProduct.getProductCombinStock());
                    } else {
                        productModelFinal.setProductType(ProductType.SINGPRODUCT.getCode());
                    }
                } else {
                    productModelFinal.setProductType(ProductType.COMBINPRODUCT.getCode());
                }

                if (StringUtils.isNotBlank(productModel.getSpData())) {
                    productModelFinal.setSkuName(CommonUtils.getSpecName(productModel.getSpData()));
                }

                if (productModel.getSkuStockId() == null) {
                    productModelFinal.setPrice(productModel.getPrice());
                    productModelFinal.setAgentPrice(productModel.getAgentPrice());
                    productModelFinal.setSecAgentPrice(productModel.getSecAgentPrice());
                    productModelFinal.setRegionalAgentPrice(productModel.getRegionalAgentPrice());
                    productModelFinal.setProvincialAgentPrice(productModel.getProvincialAgentPrice());
                } else {
                    productModelFinal.setPrice(productModel.getSkuPrice());
                    productModelFinal.setAgentPrice(productModel.getSkuAgentPrice());
                    productModelFinal.setSecAgentPrice(productModel.getSkuSecAgentPrice());
                    productModelFinal.setRegionalAgentPrice(productModel.getSkuRegionalAgentPrice());
                    productModelFinal.setProvincialAgentPrice(productModel.getSkuProvincialAgentPrice());
                    productModelFinal.setRelateSkuStockId(productModel.getSkuStockId());
                }
                productModelFinal.setOriginalPrice(productModel.getOriginalPrice()); // 只有一个市场价 多规格单规格一样

                BigDecimal totalProfitPrice;
                BigDecimal totalProfit;
                ShopChangeProductPriceHistory shopChangeProductPriceHistory = shopChangeProductPriceHistoryService.getOneNewestByProduct(productModel.getProductId(), productModel.getSkuStockId(), queryParams.getWarehouseType());
                if (shopChangeProductPriceHistory == null) {
                    totalProfitPrice = BigDecimal.ZERO;
                    totalProfit = BigDecimal.ZERO;
                } else {
                    totalProfitPrice = shopChangeProductPriceHistory.getTotalProfitPriceAfter() == null ? BigDecimal.ZERO : shopChangeProductPriceHistory.getTotalProfitPriceAfter();
                    totalProfit = shopChangeProductPriceHistory.getTotalProfit() == null ? BigDecimal.ZERO : shopChangeProductPriceHistory.getTotalProfit();
                }

                //总部利润价
                productModelFinal.setTotalProfitPrice(totalProfitPrice);
                //总部利润
                productModelFinal.setTotalProfit(totalProfit);


                if (StringUtils.isNotBlank(productModel.getSpData())) {
                    productModel.setSkuName(CommonUtils.getSpecName(productModel.getSpData()));
                }

                productModelFinalList.add(productModelFinal);
            }
        }

        TableDataInfo rspData = new TableDataInfo();
        rspData.setRows(productModelFinalList);
        rspData.setTotal(new PageInfo<>(productModelList).getTotal());
        rspData.setCode(200);
        rspData.setMsg("成功");
        return rspData;
    }


    private List<ShopProductInventoryWarnModel> initSpec(List<ShopProductInventoryWarnModel> list) {
        for (ShopProductInventoryWarnModel obj : list) {
            if (obj.getSkuSpData() != null) {
                List<ShopMapping> specMappingList = JSON.parseArray(obj.getSkuSpData(), ShopMapping.class);
                StringBuilder spec = new StringBuilder();
                for (int x = 0; x < specMappingList.size(); x++) {
                    if (x == specMappingList.size() - 1) {
                        spec.append(specMappingList.get(x).getKey()).append("：").append(specMappingList.get(x).getValue());
                    } else {
                        spec.append(specMappingList.get(x).getKey()).append("：").append(specMappingList.get(x).getValue()).append("，");
                    }
                }
                obj.setSpec(spec.toString());
            }
        }
        return list;
    }

    @Override
    public TableDataInfo getSinglProductModelList(String name, Integer warehouseType, Integer productType, String belongWarehouse) {
        String projectName = sysConfigService.getConfigValueByConfigKey("file.server.project.name");
        List<SinglProductModel> models = new ArrayList<>();
        SinglProductModel model;
        ShopProductQueryParam param = new ShopProductQueryParam(name, warehouseType, productType);
        if (StringUtils.isNotEmpty(belongWarehouse)) {
            param.setBelongWarehouse(this.sortBelongWarehouse(belongWarehouse));
            param.setWarehouseType(null);
            param.setSpecType(SpecTypeEnum.NULL.getCode());
        }
        param.setIsRemovable(ProductIsRemovableEnum.N.getCode());
        PageDomain pageDomain = TableSupport.buildPageRequest();
        int pageNum = pageDomain.getPageNum() == null ? 1 : pageDomain.getPageNum();
        int pageSize = pageDomain.getPageSize() == null ? 5 : pageDomain.getPageSize();
        PageHelper.startPage(pageNum, pageSize);
        List<ShopProductSearchModel> shopProducts = this.search(param);
        TableDataInfo rspData = new TableDataInfo();
        rspData.setCode(HttpStatus.SUCCESS);
        rspData.setMsg("查询成功");
        rspData.setTotal(new PageInfo<>(shopProducts).getTotal());
        for (ShopProductSearchModel shopProduct : shopProducts) {
            model = new SinglProductModel();
            BeanUtils.copyProperties(shopProduct, model);
            model.setId(shopProduct.getId());
            model.setName(shopProduct.getName());
            if (StringUtils.isNotEmpty(model.getPic())) {
                model.setPic(shopProduct.getPic().replaceAll(Constants.RESOURCE_PREFIX, projectName + Constants.RESOURCE_PREFIX));
            }
            if (warehouseType != null) {
                if (WarehouseTypeEnum.BONDED.getCode().intValue() == warehouseType) {
                    model.setPrice(shopProduct.getBondPrice());
                } else if (WarehouseTypeEnum.DOMESTIC.getCode().intValue() == warehouseType) {
                    model.setPrice(shopProduct.getDomesticPrice());
                } else {
                    model.setPrice(shopProduct.getOverseasPrice());
                }
            }
            model.setCostPrice(shopProduct.getCostPrice());
            model.setEnPrimeurPrice(shopProduct.getEnPrimeurPrice());
            model.setExchangeAutoPrice(shopProduct.getExchangeAutoPrice());
            model.setExchangeFloatingRatio(shopProduct.getExchangeFloatingRatio());
            model.setExchangeMaxFloatingRatio(shopProduct.getExchangeMaxFloatingRatio());
            model.setExchangeCurrency(shopProduct.getExchangeCurrency());
            model.setExchangeMinProfit(shopProduct.getExchangeMinProfit());
            model.setLastExchangeRate(shopProduct.getLastExchangeRate());
            models.add(model);
        }
        rspData.setRows(models);
        return rspData;
    }

    @Override
    public SinglProductSkuModel getSinglProductDetail(Long id) {
        String projectName = sysConfigService.getConfigValueByConfigKey("file.server.project.name");
        SinglProductSkuModel singlProductSkuModel = new SinglProductSkuModel();
        List<SinglProductSkuDetailModel> singlProductSkuDetailModels = new ArrayList<>();
        SinglProductSkuDetailModel singlProductSkuDetailModel;
        ShopProductSkuModel shopProductSkuModel = baseMapper.getSinglProductDetail(id);
        singlProductSkuModel.setId(shopProductSkuModel.getId());
        singlProductSkuModel.setName(shopProductSkuModel.getName());
        singlProductSkuModel.setOriginalPrice(shopProductSkuModel.getOriginalPrice());
        singlProductSkuModel.setUnit(shopProductSkuModel.getUnit());
        if (shopProductSkuModel.getShopSkuStockList().size() > 0) {
            for (ShopSkuStock shopSkuStock : shopProductSkuModel.getShopSkuStockList()) {
                singlProductSkuDetailModel = new SinglProductSkuDetailModel();
                singlProductSkuDetailModel.setId(shopSkuStock.getId());
                singlProductSkuDetailModel.setCostPrice(shopSkuStock.getCostPrice());
                singlProductSkuDetailModel.setSkuCode(shopSkuStock.getSkuCode());
                if (StringUtils.isNotEmpty(shopSkuStock.getPic())) {
                    singlProductSkuDetailModel.setPic(shopSkuStock.getPic().replaceAll(Constants.RESOURCE_PREFIX, projectName + Constants.RESOURCE_PREFIX));
                } else {
                    singlProductSkuDetailModel.setPic(shopProductSkuModel.getPic().replaceAll(Constants.RESOURCE_PREFIX, projectName + Constants.RESOURCE_PREFIX));
                }
                singlProductSkuDetailModel.setPrice(shopSkuStock.getPrice());
                singlProductSkuDetailModel.setStock(shopSkuStock.getStock());
                singlProductSkuDetailModel.setSpDataName(jsonToStr(shopSkuStock.getSpData()));
                singlProductSkuDetailModels.add(singlProductSkuDetailModel);
            }
        } else {
            singlProductSkuDetailModel = new SinglProductSkuDetailModel();
            singlProductSkuDetailModel.setCostPrice(shopProductSkuModel.getCostPrice());
            singlProductSkuDetailModel.setPic(shopProductSkuModel.getPic().replaceAll(Constants.RESOURCE_PREFIX, projectName + Constants.RESOURCE_PREFIX));
            singlProductSkuDetailModel.setPrice(shopProductSkuModel.getPrice());
            singlProductSkuDetailModel.setStock(shopProductSkuModel.getStock());
            singlProductSkuDetailModel.setSpDataName("无");
            singlProductSkuDetailModels.add(singlProductSkuDetailModel);
        }
        singlProductSkuModel.setSinglProductSkuDetailModels(singlProductSkuDetailModels);
        return singlProductSkuModel;
    }

    @Override
    public SinglProductSkuModel getWarehouseTypeSingleProductDetail(Long id, Integer warehouseType) {
        if (warehouseType == null || warehouseType < 0) {
            warehouseType = null;
        }
        String projectName = sysConfigService.getConfigValueByConfigKey("file.server.project.name");
        SinglProductSkuModel singlProductSkuModel = new SinglProductSkuModel();
        List<SinglProductSkuDetailModel> singlProductSkuDetailModels = new ArrayList<>();
        SinglProductSkuDetailModel singlProductSkuDetailModel;
        ShopProduct shopProduct = this.getById(id);
        ShopProductCategory productCategory = shopProductCategoryService.getById(shopProduct.getProductCategoryId());
        singlProductSkuModel.setId(shopProduct.getId());
        singlProductSkuModel.setSpecType(shopProduct.getSpecType());
        singlProductSkuModel.setName(shopProduct.getName());
        singlProductSkuModel.setUnit(String.valueOf(shopProduct.getErpUnitId()));
        singlProductSkuModel.setCostPrice(shopProduct.getCostPrice());

        if (productCategory != null) {
            //如果商品是酒类
            if (StringUtils.isNotEmpty(productCategory.getAlcoholStatus())
                    && productCategory.getAlcoholStatus().equals("1")) {
                if (StringUtils.isEmpty(shopProduct.getSelectedAttrParamIds())
                        || shopProduct.getCodeOriginWineryId() == null
                        || StringUtils.isEmpty(shopProduct.getCodeOriginWineryCode())) {
                    singlProductSkuModel.setIsRegenerateCode(1);//需要重新生成商品编码
                }
            }
        }
        ShopSuperWarehouse shopSuperWarehouse = this.getShopSuperWarehouse(shopProduct.getId(), warehouseType);
        singlProductSkuModel.setOriginalPrice(shopSuperWarehouse.getOriginalPrice());

        if (SpecTypeEnum.NOTNULL.getCode().equals(shopProduct.getSpecType())) {
            ShopProductSkuModel shopProductSkuModel = baseMapper.getWarehouseTypeSingleProductDetail(id, warehouseType);
            for (ShopSkuStock shopSkuStock : shopProductSkuModel.getShopSkuStockList()) {
                singlProductSkuDetailModel = new SinglProductSkuDetailModel();
                singlProductSkuDetailModel.setId(shopSkuStock.getId());
                singlProductSkuDetailModel.setCostPrice(shopSkuStock.getCostPrice());
                singlProductSkuDetailModel.setSkuCode(shopSkuStock.getSkuCode());
                if (StringUtils.isNotEmpty(shopSkuStock.getPic())) {
                    singlProductSkuDetailModel.setPic(shopSkuStock.getPic().replaceAll(Constants.RESOURCE_PREFIX, projectName + Constants.RESOURCE_PREFIX));
                } else {
                    singlProductSkuDetailModel.setPic(shopProductSkuModel.getPic().replaceAll(Constants.RESOURCE_PREFIX, projectName + Constants.RESOURCE_PREFIX));
                }
                singlProductSkuDetailModel.setPrice(shopSkuStock.getPrice());
                singlProductSkuDetailModel.setStock(shopSkuStock.getStock());
                singlProductSkuDetailModel.setSpDataName(jsonToStr(shopSkuStock.getSpData()));
                singlProductSkuDetailModel.setEnPrimeurPrice(shopSkuStock.getEnPrimeurPrice());
                singlProductSkuDetailModels.add(singlProductSkuDetailModel);
            }
        } else {
            if (warehouseType != null) {
                singlProductSkuDetailModel = new SinglProductSkuDetailModel();
                singlProductSkuDetailModel.setCostPrice(shopSuperWarehouse.getPrice());
                singlProductSkuDetailModel.setPic(shopProduct.getPic().replaceAll(Constants.RESOURCE_PREFIX, projectName + Constants.RESOURCE_PREFIX));
                singlProductSkuDetailModel.setPrice(shopSuperWarehouse.getPrice());
                singlProductSkuDetailModel.setStock(iErpInventoryService.getStockByProductIdAndWarehouseType(shopProduct.getId(), warehouseType));
                singlProductSkuDetailModel.setSpDataName("无");
                singlProductSkuDetailModel.setEnPrimeurPrice(shopProduct.getEnPrimeurPrice());
                singlProductSkuDetailModels.add(singlProductSkuDetailModel);
            }
        }
        singlProductSkuModel.setSinglProductSkuDetailModels(singlProductSkuDetailModels);
        return singlProductSkuModel;
    }

    @Override
    public TableDataInfo getSinglProductModelList2(String name, Integer warehouseType, Integer productType) {
        String projectName = sysConfigService.getConfigValueByConfigKey("file.server.project.name");
        List<SinglProductModel> models = new ArrayList<>();
        SinglProductModel model;
        ShopProductQueryParam param = new ShopProductQueryParam(name, warehouseType, productType);
        PageDomain pageDomain = TableSupport.buildPageRequest();
        int pageNum = pageDomain.getPageNum() == null ? 1 : pageDomain.getPageNum();
        int pageSize = pageDomain.getPageSize() == null ? 5 : pageDomain.getPageSize();
        PageHelper.startPage(pageNum, pageSize);
        List<ShopProductSearchModel> shopProducts = this.search(param);
        TableDataInfo rspData = new TableDataInfo();
        rspData.setCode(HttpStatus.SUCCESS);
        rspData.setMsg("查询成功");
        rspData.setTotal(new PageInfo<>(shopProducts).getTotal());
        for (ShopProductSearchModel shopProduct : shopProducts) {
            model = new SinglProductModel();
            model.setId(shopProduct.getId());
            model.setName(shopProduct.getName());
            model.setCostPrice(shopProduct.getCostPrice());
            model.setPic(shopProduct.getPic().replaceAll(Constants.RESOURCE_PREFIX, projectName + Constants.RESOURCE_PREFIX));
            if (warehouseType.equals(WarehouseTypeEnum.BONDED.getCode())) {
                model.setPrice(shopProduct.getBondPrice());
            } else if (warehouseType.equals(WarehouseTypeEnum.DOMESTIC.getCode())) {
                model.setPrice(shopProduct.getDomesticPrice());
            } else {
                model.setPrice(shopProduct.getOverseasPrice());
            }
            models.add(model);
        }
        rspData.setRows(models);
        return rspData;
    }

    @Override
    public ShopSuperWarehouse getShopSuperWarehouse(Long productId, Integer warehouseType) {
        ShopSuperWarehouse shopSuperWarehouse;
        if (WarehouseTypeEnum.BONDED.getCode().equals(warehouseType)) {
            shopSuperWarehouse = iShopBondedWarehouseService.getOneByProductId(productId);
        } else if (WarehouseTypeEnum.DOMESTIC.getCode().equals(warehouseType)) {
            shopSuperWarehouse = iShopDomesticWarehouseService.getOneByProductId(productId);
        } else {
            shopSuperWarehouse = iShopOverseasWarehouseService.getOneByProductId(productId);
        }
        return shopSuperWarehouse;
    }

    @Override
    public boolean updateWarehouseById(ShopSuperWarehouse shopSuperWarehouse, Integer warehouseType) {
        if (WarehouseTypeEnum.BONDED.getCode().equals(warehouseType)) {
            return iShopBondedWarehouseService.updateByProductId(shopSuperWarehouse);
        } else if (WarehouseTypeEnum.DOMESTIC.getCode().equals(warehouseType)) {
            return iShopDomesticWarehouseService.updateByProductId(shopSuperWarehouse);
        } else {
            return iShopOverseasWarehouseService.updateByProductId(shopSuperWarehouse);
        }
    }

    @Override
    public boolean addSale(Long id, Long count) {
        return baseMapper.addSale(id, count) > 0;
    }

    @Override
    public boolean updateShowSkuPrice(Long id, Integer warehouseType) {
        return baseMapper.updateShowSkuPrice(id, warehouseType) > 0;
    }

    //保存商品仓库信息
    private void saveProductWarehouse(Object obj, ShopProduct product, List<ShopSkuStock> shopSkuStockList, List<ShopProductAttributeValue> shopProductAttributeValueList, Integer warehouseType, String projectName, Integer specType, String productName) {
        if (obj == null) {
            return;
        }
        long id;
        //处理sku的编码
        handleSkuStockCode(shopSkuStockList, product.getId(), projectName);
        if (WarehouseTypeEnum.BONDED.getCode().equals(warehouseType)) {
            ShopBondedWarehouse warehouse = (ShopBondedWarehouse) obj;
            if (warehouse.getStatus().equals(ProductPublishStatus.ON_SALE.getCode())) {
                throw new RuntimeException("商品尚未调价，不可上架");
            }
            warehouse.setProductId(product.getId());
            warehouse.setCreateTime(new Date());
            warehouse.setDeleteStatus(0);
            iShopBondedWarehouseService.save(warehouse);
            id = warehouse.getId();
            if (SpecTypeEnum.NOTNULL.getCode().equals(specType)) {
                shopSkuStockService.saveList(product.getId(), warehouse.getId(), warehouseType, shopSkuStockList);
            }
            shopProductAttributeValueService.saveList(product.getId(), warehouse.getId(), warehouseType, shopProductAttributeValueList);
            if (warehouse.getStatus() == 1) {
                //商品上架发送通知
                messageTools.sendProductAddMessage(WarehouseTypeEnum.BONDED.getCode(), productName, product.getId());
            }
        } else if (WarehouseTypeEnum.OVERSEAS.getCode().equals(warehouseType)) {
            ShopOverseasWarehouse warehouse = (ShopOverseasWarehouse) obj;
            if (warehouse.getStatus().equals(ProductPublishStatus.ON_SALE.getCode())) {
                throw new RuntimeException("商品尚未调价，不可上架");
            }
            warehouse.setProductId(product.getId());
            warehouse.setCreateTime(new Date());
            warehouse.setDeleteStatus(0);
            iShopOverseasWarehouseService.save(warehouse);
            id = warehouse.getId();
            if (SpecTypeEnum.NOTNULL.getCode().equals(specType)) {
                shopSkuStockService.saveList(product.getId(), warehouse.getId(), warehouseType, shopSkuStockList);
            }
            shopProductAttributeValueService.saveList(product.getId(), warehouse.getId(), warehouseType, shopProductAttributeValueList);
            if (warehouse.getStatus() == 1) {
                //商品上架发送通知
                messageTools.sendProductAddMessage(WarehouseTypeEnum.OVERSEAS.getCode(), productName, product.getId());
            }
        } else {
            ShopDomesticWarehouse warehouse = (ShopDomesticWarehouse) obj;
            if (warehouse.getStatus().equals(ProductPublishStatus.ON_SALE.getCode())) {
                throw new RuntimeException("商品尚未调价，不可上架");
            }
            warehouse.setProductId(product.getId());
            warehouse.setCreateTime(new Date());
            warehouse.setDeleteStatus(0);
            iShopDomesticWarehouseService.save(warehouse);
            id = warehouse.getId();
            if (SpecTypeEnum.NOTNULL.getCode().equals(specType)) {
                shopSkuStockService.saveList(product.getId(), warehouse.getId(), warehouseType, shopSkuStockList);
            }
            shopProductAttributeValueService.saveList(product.getId(), warehouse.getId(), warehouseType, shopProductAttributeValueList);
            if (warehouse.getStatus() == 1) {
                //商品上架发送通知
                messageTools.sendProductAddMessage(WarehouseTypeEnum.DOMESTIC.getCode(), productName, product.getId());
            }
        }
        //更新默认价格
        updateShowPriceId(shopSkuStockList, id, warehouseType);
        syncShopWarehouse(product, warehouseType);
    }

    public void setShopWarehouseAndSkuList(ShopProductResult shopProductResult) {
        String isOpenErpStock = sysConfigService.getConfigValueByConfigKey("shop.erp.stock.isOpen");
        Long productId = shopProductResult.getId();
        ShopBondedWarehouse bondedWarehouse = iShopBondedWarehouseService.getOneByProductId(productId);
        if (bondedWarehouse != null) {
            shopProductResult.setBondedWarehouse(bondedWarehouse);
            shopProductResult.setSkuStockBondedList(shopSkuStockService.getListByProductWarehouseId(bondedWarehouse.getId(), WarehouseTypeEnum.BONDED.getCode()));
            shopProductResult.setProductAttributeValueBondedList(shopProductAttributeValueService.getListByProductWarehouseId(bondedWarehouse.getId(), WarehouseTypeEnum.BONDED.getCode()));
        }
        ShopDomesticWarehouse domesticWarehouse = iShopDomesticWarehouseService.getOneByProductId(productId);
        if (domesticWarehouse != null) {
            shopProductResult.setDomesticWarehouse(domesticWarehouse);
            shopProductResult.setSkuStockDomesticList(shopSkuStockService.getListByProductWarehouseId(domesticWarehouse.getId(), WarehouseTypeEnum.DOMESTIC.getCode()));
            shopProductResult.setProductAttributeValueDomesticList(shopProductAttributeValueService.getListByProductWarehouseId(domesticWarehouse.getId(), WarehouseTypeEnum.DOMESTIC.getCode()));
        }
        ShopOverseasWarehouse overseasWarehouse = iShopOverseasWarehouseService.getOneByProductId(productId);
        if (overseasWarehouse != null) {
            shopProductResult.setOverseasWarehouse(overseasWarehouse);
            shopProductResult.setSkuStockOverseasList(shopSkuStockService.getListByProductWarehouseId(overseasWarehouse.getId(), WarehouseTypeEnum.OVERSEAS.getCode()));
            shopProductResult.setProductAttributeValueOverseasList(shopProductAttributeValueService.getListByProductWarehouseId(overseasWarehouse.getId(), WarehouseTypeEnum.OVERSEAS.getCode()));
        }
        if ("true".equals(isOpenErpStock)) {
            shopProductResult.setStock(0L);
            if (shopProductResult.getSkuStockBondedList() != null && shopProductResult.getSkuStockBondedList().size() > 0) {
                shopProductResult.setStock(shopProductResult.getStock() + sumStock(shopProductResult.getSkuStockBondedList()));
            }
            if (shopProductResult.getSkuStockDomesticList() != null && shopProductResult.getSkuStockDomesticList().size() > 0) {
                shopProductResult.setStock(shopProductResult.getStock() + sumStock(shopProductResult.getSkuStockDomesticList()));
            }
            if (shopProductResult.getSkuStockOverseasList() != null && shopProductResult.getSkuStockOverseasList().size() > 0) {
                shopProductResult.setStock(shopProductResult.getStock() + sumStock(shopProductResult.getSkuStockOverseasList()));
            }
        }
    }

    public long sumStock(List<ShopSkuStock> shopSkuStockList) {
        long stock = 0L;
        for (ShopSkuStock shopSkuStock : shopSkuStockList) {
            if (shopSkuStock.getStock() != null) {
                stock = stock + shopSkuStock.getStock();
            }
        }
        return stock;
    }

    public String jsonToStr(String json) {
        StringBuilder s = new StringBuilder();
        List<JSONObject> maps = JSONObject.parseArray(json, JSONObject.class);
        for (JSONObject object : maps) {
            for (String key : object.keySet()) {
                if (!"value".equals(key)) {
                    continue;
                }
                s.append("\t");
                s.append(object.get(key));
            }
        }
        return s.toString();
    }

    @Override
    public void updateProductPrice(Long id) {
        ShopProduct shopProduct = this.getById(id);
        BigDecimal price = new BigDecimal("9999999999");
        ShopSuperWarehouse bond = this.getShopSuperWarehouse(id, WarehouseTypeEnum.BONDED.getCode());
        if (bond != null) {
            if (price.compareTo(bond.getPrice()) > 0) {
                price = bond.getPrice();
            }
        }
        ShopSuperWarehouse domestic = this.getShopSuperWarehouse(id, WarehouseTypeEnum.DOMESTIC.getCode());
        if (domestic != null) {
            if (price.compareTo(domestic.getPrice()) > 0) {
                price = domestic.getPrice();
            }
        }
        ShopSuperWarehouse overseas = this.getShopSuperWarehouse(id, WarehouseTypeEnum.OVERSEAS.getCode());
        if (overseas != null) {
            if (price.compareTo(overseas.getPrice()) > 0) {
                price = overseas.getPrice();
            }
        }
        if (!price.equals(shopProduct.getPrice())) {
            shopProduct.setPrice(price);
            this.updateById(shopProduct);
        }

    }

    private void updateBelongWarehouse(Long id, String belong) {
        LambdaUpdateWrapper<ShopProduct> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.set(ShopProduct::getBelongWarehouse, belong);
        updateWrapper.eq(ShopProduct::getId, id);
        this.update(updateWrapper);
    }

    @Override
    public TableDataInfo getProductListByPos(Integer pageSize, Integer currentPage, String posUpdateTime) throws Exception {
        if (StringUtils.isNotNull(pageSize) && StringUtils.isNotNull(currentPage)) {
            PageHelper.startPage(currentPage, pageSize);
        }
        LambdaQueryWrapper<ShopProduct> queryWrapper = new LambdaQueryWrapper<>();
        if (StringUtils.isNotEmpty(posUpdateTime)) {
            queryWrapper.gt(ShopProduct::getPosUpdateTime, DateUtils.parseDate(posUpdateTime, "yyyy-MM-dd HH:mm:ss"));
        }
        queryWrapper.orderByAsc(ShopProduct::getId);
        List<ShopProduct> list = this.list(queryWrapper);
        TableDataInfo rspData = new TableDataInfo();
        rspData.setRows(list);
        rspData.setTotal(new PageInfo<>(list).getTotal());
        return rspData;
    }

    @Override
    public List<ShopProduct> getShopProductDetail(String productName) {
        return baseMapper.getShopProductDetail(productName);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createStockIn(StockInModel stockInModel) {
        ErpWarehouse warehouse = warehouseSevice.getById(stockInModel.getWarehouseID());

        if (com.ruoyi.erp.common.enums.WarehouseTypeEnum.BONDED.getCode().equals(warehouse.getType())
                && (stockInModel.getInType() == StockInTypeEnum.OTHER.getCode()
                || stockInModel.getInType() == StockInTypeEnum.PURCHASE.getCode()
                || stockInModel.getInType() == StockInTypeEnum.RETURN.getCode()
                || stockInModel.getInType() == StockInTypeEnum.SELF_WITHDRAWAL.getCode())) {
            throw new RuntimeException("保税仓只能通过内部销售入仓的方式进仓，其他方式不允许");
        }


        logger.info("create stockIn : " + stockInModel);
        ErpStockIn erpStockIn = new ErpStockIn();
        erpStockIn.setStatus(0);
        erpStockIn.setCreateTime(new Date());
        erpStockIn.setTitle(stockInModel.getTitle());
        erpStockIn.setInTime(erpStockIn.getCreateTime());
        erpStockIn.setCreator(stockInModel.getCreator());
        erpStockIn.setWarehouseId(stockInModel.getWarehouseID());
        erpStockIn.setDeliveryInBillNumber(stockInModel.getDnid());
        erpStockIn.setInType(stockInModel.getInType());
        erpStockIn.setRemark(stockInModel.getRemark());
        erpStockIn.setSupplierId(stockInModel.getSupplierId());
        erpStockIn.setWarehouseSubId(stockInModel.getWarehouseSubId());
        if (stockInModel.getInType() == StockInTypeEnum.INNER_SALE.getCode()) {
            erpStockIn.setInnerPlatformId(stockInModel.getInnerPlatformId());
            erpStockIn.setSlaveStockOutId(stockInModel.getSlaveStockOutId());
        }

        if (erpStockIn.getInType() == StockInTypeEnum.SELF_WITHDRAWAL.getCode()) {
            LambdaQueryWrapper<ErpStockIn> lqw = new LambdaQueryWrapper<>();
            lqw.eq(ErpStockIn::getDeliveryInBillNumber, erpStockIn.getDeliveryInBillNumber());
            lqw.in(ErpStockIn::getStatus, Arrays.asList(0, 1));
            List<ErpStockIn> tempList = erpStockInService.list(lqw);
            if (!CollectionUtils.isEmpty(tempList)) {
                logger.info("create stockIn fail : the deliveryInBillNumber exist. ");
                throw new RuntimeException("此提货单编号(" + erpStockIn.getDeliveryInBillNumber() + ")己存在对应的入仓单(入仓单编号：" + tempList.get(0).getId() + ")");
            }
        }

        erpStockInService.save(erpStockIn);
        if (stockInModel.getInType() == StockInTypeEnum.INNER_SALE.getCode()) {
            logger.info("create stockIn  :  " + erpStockIn.getId());
            if (!CollectionUtils.isEmpty(stockInModel.getStockInDetailList())) {
                saveB2bOrderStockInDetail(erpStockIn, stockInModel.getStockInDetailList(), warehouse);
                logger.info("create stockIn  :  " + erpStockIn.getId() + "  success");
            }
        } else if (stockInModel.getInType() == StockInTypeEnum.PURCHASE.getCode()) {
            logger.info("create stockIn  :  " + erpStockIn.getId());
            if (!CollectionUtils.isEmpty(stockInModel.getStockInDetailList())) {
                savePurchaseOrderStockInDetail(erpStockIn, stockInModel.getStockInDetailList());
                logger.info("create stockIn  :  " + erpStockIn.getId() + "  success");
            }
        } else {
            logger.info("create stockIn  :  " + erpStockIn.getId());
            if (!CollectionUtils.isEmpty(stockInModel.getStockInDetailList())) {//退货
                for (StockInDetailModel detailModel : stockInModel.getStockInDetailList()) {
                    if (detailModel.getProductId() == null) {
                        continue;
                    }
                    saveStockInDetail(erpStockIn, null, detailModel);
                }
            }
            logger.info("create stockIn  :  " + erpStockIn.getId() + "  success");
        }
    }

    @Override
    public List<CombinProductWpModel> getWpModel(Date assemblyOrDisassemblyTime, Integer currentPage, Integer pageSize) {
        currentPage = currentPage == null ? 1 : currentPage;
        pageSize = pageSize == null ? 10 : pageSize;
        int offset = (currentPage - 1) * pageSize;
        return baseMapper.getWpModel(assemblyOrDisassemblyTime, offset, pageSize);
    }

    @Override
    public Integer getWpModelCount(Date assemblyOrDisassemblyTime) {
        return baseMapper.getWpModelCount(assemblyOrDisassemblyTime);
    }


    private void saveB2bOrderStockInDetail(ErpStockIn stockIn, List<StockInDetailModel> stockInDetailList, ErpWarehouse warehouse) {
        ShopProduct product;
        for (StockInDetailModel detailModel : stockInDetailList) {
            List<ShopProduct> shopProductList = getListBySn(detailModel.getProductSn());
            product = shopProductList.get(0);
            saveStockInDetail(stockIn, product, detailModel);
            saveWarehouseProducts(stockIn, product, detailModel, warehouse);
        }
    }

    public List<ShopProduct> getListBySn(String productSn) {
        LambdaQueryWrapper<ShopProduct> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ShopProduct::getProductSn, productSn);
        lqw.eq(ShopProduct::getDeleteStatus, 0);
        return this.list(lqw);
    }


    /**
     * 内部销售创建商品
     */
    public void createB2bProduct(ErpB2bPurchaseOrderDetailModel detailModel, Integer warehouseType, Long formPlatformId) {
        InnerSaleProductModel mainProduct = new InnerSaleProductModel();
        BeanUtils.copyProperties(detailModel, mainProduct);
        ShopProduct shopMainProduct = createB2bProduct(mainProduct, warehouseType, formPlatformId);

        //根据名字回查询填ID
        detailModel.setProductId(shopMainProduct.getId());
        detailModel.setUnitId(shopMainProduct.getErpUnitId());
        ShopSkuStock skuStock = shopSkuStockService.getSkuStock(shopMainProduct.getId(), detailModel.getSpData());
        if (skuStock != null) {
            detailModel.setProductSkuId(skuStock.getId());
        }

        //如果是复合商品
        if (ProductIsRemovableEnum.Y.getCode().equals(detailModel.getIsRemovable())) {
            if (detailModel.getProductCombin() != null && StringUtils.isNotEmpty(detailModel.getProductCombin().getProductSn())) {
                ShopProduct shopCombinProduct = null;
                List<ShopProduct> shopProductList = getListBySn(detailModel.getProductCombin().getProductSn());
                if (shopProductList.size() > 1) {
                    throw new RuntimeException("系统错误，商品：" + detailModel.getProductCombin().getProductSn() + " 在系统中有多条记录！");
                } else if (shopProductList.isEmpty()) {
                    shopCombinProduct = createB2bProduct(detailModel.getProductCombin(), warehouseType, formPlatformId);
                } else {
                    shopCombinProduct = shopProductList.get(0);
                }
                ShopProductCombinRemovable combinRemovable = new ShopProductCombinRemovable();
                combinRemovable.setCreateTime(new Date());
                combinRemovable.setDeleteStatus(0);
                combinRemovable.setProductCombinId(shopCombinProduct.getId());
                combinRemovable.setProductCombinStock(detailModel.getProductCombin().getCombinStock());
                combinRemovable.setProductMainId(shopMainProduct.getId());
                combinRemovable.setProductMainStock(0);
                shopProductCombinRemovableService.save(combinRemovable);
            }
        }
        syncShopWarehouse(shopMainProduct, warehouseType);
    }

    private ShopProduct createB2bProduct(InnerSaleProductModel productModel, Integer warehouseType, Long formPlatformId) {
        ShopProduct shopProduct = new ShopProduct();

        ShopProductAttributeCategory productAttributeCategory = shopProductAttributeCategoryService.getByName(productModel.getProductAttributeCategory());
        if (productAttributeCategory == null) {
            throw new ApiException(ApiErrorCode.CODE_01.getCode(),"商品类型：" + productModel.getProductAttributeCategory() + "不存在");
        }
        ShopBrand productBrand = shopBrandService.getByName(productModel.getBrandName());
        if (productBrand == null) {
            throw new ApiException(ApiErrorCode.CODE_01.getCode(),"商品品牌：" + productModel.getBrandName() + "不存在");
        }
        ShopProductCategory productCategory = shopProductCategoryService.getOne(new LambdaQueryWrapper<ShopProductCategory>()
                .eq(ShopProductCategory::getName, productModel.getProductCategory()));
        if (productCategory == null) {
            throw new ApiException(ApiErrorCode.CODE_01.getCode(),"商品分类：" + productModel.getProductCategory() + "不存在");
        }
        List<ShopProductAttributeValue> attributeValueList = new ArrayList<>();
        if ("酒类".equals(shopProductCategoryService.getById(productCategory.getParentId()).getName())) {
            //容量
            if (StringUtils.isEmpty(sysDictDataService.selectDictValue("capacity_enum", productModel.getCapacity()))) {
                throw new ApiException(ApiErrorCode.CODE_01.getCode(),"商品容量：" + productModel.getCapacity() + "不存在");
            }
            if (StringUtils.isEmpty(sysDictDataService.selectDictValue("capacity_code_enum", productModel.getCapacity()))) {
                throw new ApiException(ApiErrorCode.CODE_01.getCode(),"商品容量：" + productModel.getCapacity() + "不存在");
            }
            ShopProductAttribute capacityAttribute = shopProductAttributeService.getByNameAndType(productAttributeCategory.getId(), "容量", 1);
            if (capacityAttribute == null || !capacityAttribute.getInputList().contains(productModel.getCapacity())) {
                throw new ApiException(ApiErrorCode.CODE_01.getCode(),"商品参数容量：" + productModel.getCapacity() + "不存在");
            }
            ShopProductAttributeValue capacityAttributeValue = new ShopProductAttributeValue();
            capacityAttributeValue.setValue(productModel.getCapacity());
            capacityAttributeValue.setProductAttributeId(capacityAttribute.getId());
            attributeValueList.add(capacityAttributeValue);
            //年份
            ShopProductAttribute yearAttribute = shopProductAttributeService.getByNameAndType(productAttributeCategory.getId(), "年份", 1);
            if (yearAttribute == null || !yearAttribute.getInputList().contains(productModel.getYear())) {
                throw new ApiException(ApiErrorCode.CODE_01.getCode(),"商品参数年份：" + productModel.getYear() + "不存在");
            }
            ShopProductAttributeValue yearAttributeValue = new ShopProductAttributeValue();
            yearAttributeValue.setValue(productModel.getYear());
            yearAttributeValue.setProductAttributeId(yearAttribute.getId());
            attributeValueList.add(yearAttributeValue);

            shopProduct.setSelectedAttrParamIds(capacityAttribute.getId() + "," + yearAttribute.getId());
        }

        if (StringUtils.isNotEmpty(productModel.getCodeOriginWineryUuid())) {
            //酒庄
            ShopCodeOriginWinery codeOriginWinery = shopCodeOriginWineryService.getByUuid(productModel.getCodeOriginWineryUuid());
            if (codeOriginWinery == null) {
                throw new ApiException(ApiErrorCode.CODE_01.getCode(),"商品生产酒庄：" + productModel.getCodeOriginWineryName() + "不存在");
            }
            shopProduct.setCodeOriginWineryId(codeOriginWinery.getId());
            shopProduct.setCodeOriginWineryCode(productModel.getCodeOriginWineryCode());
        }

        shopProduct.setCreateTime(new Date());
        shopProduct.setProductAttributeCategoryId(productAttributeCategory.getId());
        shopProduct.setProductCategoryId(productCategory.getId());
        shopProduct.setProductCategoryName(productCategory.getName());
        shopProduct.setProductSn(productModel.getProductSn());
        shopProduct.setName(productModel.getProductName());
        shopProduct.setSubTitle(productModel.getSubTitle());
        shopProduct.setIsRemovable(productModel.getIsRemovable());
        shopProduct.setIsCollection(productModel.getIsCollection());
        shopProduct.setBrandId(productBrand.getId());
        shopProduct.setBrandName(productBrand.getName());
        shopProduct.setRfId(productModel.getProductRfid());
        shopProduct.setSpecType(productModel.getSpecType() == null ? SpecTypeEnum.NULL.getCode() : productModel.getSpecType());

        shopProduct.setRecommandStatus(0);
        shopProduct.setVerifyStatus(0);
        shopProduct.setSort(0L);
        shopProduct.setPrice(BigDecimal.ZERO);
        shopProduct.setUsePointLimit(0L);
        shopProduct.setOriginalPrice(BigDecimal.ZERO);
        shopProduct.setStock(0L);
        shopProduct.setLowStock(0L);
        shopProduct.setUnit("");
        shopProduct.setWeight(BigDecimal.ZERO);
        shopProduct.setPreviewStatus(0);
        shopProduct.setAlbumPics("");
        shopProduct.setPic("");
        shopProduct.setPromotionPerLimit(0L);
        shopProduct.setPromotionType(0);
        shopProduct.setCostPrice(BigDecimal.ZERO);
        shopProduct.setShipPrice(BigDecimal.ZERO);
        shopProduct.setAgentPrice(BigDecimal.ZERO);
        shopProduct.setSecAgentPrice(BigDecimal.ZERO);
        shopProduct.setRegionalAgentPrice(BigDecimal.ZERO);
        shopProduct.setEnPrimeurPrice(BigDecimal.ZERO);
        shopProduct.setProvincialAgentPrice(BigDecimal.ZERO);
        shopProduct.setPosUpdateTime(new Date());
        shopProduct.setDeleteStatus(DeleteStatus.N.getCode());
        shopProduct.setPublishStatus(ProductPublishStatus.ON_SALE.getCode());
        shopProduct.setProductType(ProductType.SINGPRODUCT.getCode());
        shopProduct.setBelongWarehouse(String.valueOf(warehouseType));
        shopProduct.setSale(0L);
        shopProduct.setFeightTemplateId(0L);
        shopProduct.setWarehouseType(warehouseType);
        shopProduct.setExchangeAutoPrice(0);

        LambdaQueryWrapper<ErpPlatform> lqw1 = new LambdaQueryWrapper<>();
        lqw1.eq(ErpPlatform::getId, formPlatformId);
        ErpPlatform erpPlatform = erpPlatformService.getOne(lqw1);
        if (erpPlatform != null) {
            shopProduct.setExchangeCurrency(erpPlatform.getCurrency());
        }

        LambdaQueryWrapper<ShopProductPricePercentage> lqw = new LambdaQueryWrapper<>();
        lqw.orderByDesc(ShopProductPricePercentage::getCreateTime);
        List<ShopProductPricePercentage> list = this.shopProductPricePercentageService.list(lqw);
        if (list != null && list.size() > 0) {
            shopProduct.setExchangeFloatingRatio(list.get(0).getExchangeFloatingRatio());
            shopProduct.setExchangeMaxFloatingRatio(list.get(0).getExchangeMaxFloatingRatio());
            shopProduct.setExchangeMinProfit(list.get(0).getExchangeMinProfit());
        }
        if (StringUtils.isNotEmpty(productModel.getUnitName())) {
            ErpUnit unit = erpUnitService.getOne(new LambdaQueryWrapper<ErpUnit>().eq(ErpUnit::getName, productModel.getUnitName()));
            if (unit != null) {
                shopProduct.setErpUnitId(unit.getId());
            }
        }
        baseMapper.insertSelective4Single(shopProduct);
        checkAndCreateProductWarehouse(shopProduct, warehouseType, attributeValueList);
        return shopProduct;
    }

    private void saveStockInDetail(ErpStockIn erpStockIn, ShopProduct product, StockInDetailModel detailModel) {
        ErpStockInDetail detail = new ErpStockInDetail();
        if (product != null) {
            detail.setStockInId(erpStockIn.getId());
            detail.setProductId(product.getId());
            detail.setUnitId(product.getErpUnitId());
            detail.setInNumber(detailModel.getInNumber());
            detail.setPrice(detailModel.getPrice());
            detail.setInCostPrice(detailModel.getInCostPrice());
            if (SpecTypeEnum.NOTNULL.getCode().equals(detailModel.getSpecType()) && StringUtils.isNotEmpty(detailModel.getSpData())) {
                ShopSkuStock shopSkuStock = shopSkuStockService.getSkuStock(product.getId(), detailModel.getSpData());
                detail.setSkuStockId(shopSkuStock.getId());
            }
        } else {
            detail.setStockInId(erpStockIn.getId());
            detail.setProductId(detailModel.getProductId());
            detail.setSkuStockId(detailModel.getSkuStockId());
            detail.setUnitId(detailModel.getUnitId());
            detail.setInNumber(detailModel.getInNumber());
            detail.setPrice(detailModel.getPrice());
            detail.setInCostPrice(detailModel.getInCostPrice());
        }
        iErpStockInDetailService.save(detail);
    }

    @Override
    public void syncShopWarehouse(ShopProduct shopProduct, Integer code) {
        //检查复合商品、单品有没对应仓库类型，没有的话同时修改两个商品仓库类型以一致

        if (ProductIsRemovableEnum.Y.getCode().equals(shopProduct.getIsRemovable())) {
            ShopProductCombinRemovable removable = shopProductCombinRemovableService.getByMainProduct(shopProduct.getId());
            ShopProduct singleProduct = this.getById(removable.getProductCombinId());
            if (!shopProduct.getBelongWarehouse().equals(singleProduct.getBelongWarehouse())) {
                Set<String> allTypes = new HashSet<>();
                allTypes.addAll(Arrays.asList(shopProduct.getBelongWarehouse().split(",")));
                allTypes.addAll(Arrays.asList(singleProduct.getBelongWarehouse().split(",")));
                List<ShopProductAttributeValue> singleAttributeValueList = shopProductAttributeValueService.getListByProductId(singleProduct.getId(), code);
                for (String wType : allTypes) {
                    checkAndCreateProductWarehouse(singleProduct, Integer.valueOf(wType), singleAttributeValueList);
                }
                StringBuffer sb = new StringBuffer();
                allTypes.forEach(str -> {
                    sb.append(str).append(",");
                });
                sb.deleteCharAt(sb.length() - 1);
                String belong = this.sortBelongWarehouse(sb.toString());
                singleProduct.setBelongWarehouse(belong);
                this.updateBelongWarehouse(singleProduct.getId(), belong);
                updateCombinProductList(singleProduct, code);
            }
        } else {
            if (!shopProduct.getBelongWarehouse().contains(String.valueOf(code))) {
                shopProduct.setBelongWarehouse(this.sortBelongWarehouse(shopProduct.getBelongWarehouse() + "," + code));
            }
            List<ShopProductAttributeValue> attributeValueList = shopProductAttributeValueService.getListByProductId(shopProduct.getId(), code);
            checkAndCreateProductWarehouse(shopProduct, code, attributeValueList);
            this.updateBelongWarehouse(shopProduct.getId(), shopProduct.getBelongWarehouse());
            updateCombinProductList(shopProduct, code);
        }
    }

    private void updateCombinProductList(ShopProduct shopProduct, Integer code) {
        //更新复合商品
        List<ShopProductCombinRemovableModel> combinList = shopProductCombinRemovableService.getModelListByProductCombinId(shopProduct.getId());
        String[] types = shopProduct.getBelongWarehouse().split(",");
        for (ShopProductCombinRemovableModel model : combinList) {
            ShopProduct combinProduct = this.getById(model.getProductMainId());
            List<ShopProductAttributeValue> combinAttributeValueList = shopProductAttributeValueService.getListByProductId(combinProduct.getId(), code);
            for (String wType : types) {
                checkAndCreateProductWarehouse(combinProduct, Integer.valueOf(wType), combinAttributeValueList);
            }
            this.updateBelongWarehouse(combinProduct.getId(), shopProduct.getBelongWarehouse());
        }
    }


    private void checkAndCreateProductWarehouse(ShopProduct shopProduct, Integer code, List<ShopProductAttributeValue> attributeValueList) {
        if (WarehouseTypeEnum.OVERSEAS.getCode().equals(code)) {
            ShopOverseasWarehouse overseas = iShopOverseasWarehouseService.getOneByProductId(shopProduct.getId());
            if (overseas == null) {
                createShopWarehouse(new ShopOverseasWarehouse(), shopProduct, code, attributeValueList);
            }
        } else if (WarehouseTypeEnum.DOMESTIC.getCode().equals(code)) {
            ShopDomesticWarehouse domestic = iShopDomesticWarehouseService.getOneByProductId(shopProduct.getId());
            if (domestic == null) {
                createShopWarehouse(new ShopDomesticWarehouse(), shopProduct, code, attributeValueList);
            }
        } else if (WarehouseTypeEnum.BONDED.getCode().equals(code)) {
            ShopBondedWarehouse bonded = iShopBondedWarehouseService.getOneByProductId(shopProduct.getId());
            if (bonded == null) {
                createShopWarehouse(new ShopBondedWarehouse(), shopProduct, code, attributeValueList);
            }
        }
    }

    private void createShopWarehouse(ShopSuperWarehouse shopWarehouse, ShopProduct shopProduct, Integer code, List<ShopProductAttributeValue> attributeValueList) {
        shopWarehouse.setProductId(shopProduct.getId());
        shopWarehouse.setTransFee(TransFeeType.FREE.getCode());
        shopWarehouse.setPrice(shopProduct.getPrice());
        shopWarehouse.setOriginalPrice(shopProduct.getPrice());
        shopWarehouse.setStatus(ProductPublishStatus.OFF_SALE.getCode());
        shopWarehouse.setNewStatus(0);
        shopWarehouse.setRecommandStatus(0);
        shopWarehouse.setSale(0L);
        shopWarehouse.setPrice(BigDecimal.ZERO);
        shopWarehouse.setOriginalPrice(BigDecimal.ZERO);
        shopWarehouse.setAgentPrice(BigDecimal.ZERO);
        shopWarehouse.setSecAgentPrice(BigDecimal.ZERO);
        shopWarehouse.setRegionalAgentPrice(BigDecimal.ZERO);
        shopWarehouse.setProvincialAgentPrice(BigDecimal.ZERO);
        shopWarehouse.setDeleteStatus(DeleteStatus.N.getCode());
        shopWarehouse.setCreateTime(new Date());
        if (WarehouseTypeEnum.BONDED.getCode().equals(code)) {
            iShopBondedWarehouseService.save((ShopBondedWarehouse) shopWarehouse);
        } else if (WarehouseTypeEnum.DOMESTIC.getCode().equals(code)) {
            iShopDomesticWarehouseService.save((ShopDomesticWarehouse) shopWarehouse);
        } else if (WarehouseTypeEnum.OVERSEAS.getCode().equals(code)) {
            iShopOverseasWarehouseService.save((ShopOverseasWarehouse) shopWarehouse);
        }
        for (ShopProductAttributeValue attributeValue : attributeValueList) {
            ShopProductAttributeValue attribute = new ShopProductAttributeValue();
            attribute.setProductId(shopProduct.getId());
            attribute.setProductAttributeId(attributeValue.getProductAttributeId());
            attribute.setValue(attributeValue.getValue());
            attribute.setCreateTime(new Date());
            attribute.setWarehouseType(code);
            attribute.setProductWarehouseId(shopWarehouse.getId());
            shopProductAttributeValueService.save(attribute);
        }
    }


    private void saveWarehouseProducts(ErpStockIn stockIn, ShopProduct shopProduct, StockInDetailModel detailModel, ErpWarehouse warehouse) {
        ShopSkuStock shopSkuStock = null;
        if (SpecTypeEnum.NOTNULL.getCode().equals(detailModel.getSpecType()) && StringUtils.isNotEmpty(detailModel.getSpData())) {
            shopSkuStock = shopSkuStockService.getSkuStock(shopProduct.getId(), detailModel.getSpData());
        }
        int beginIndex;
        QueryWrapper<ErpWarehouseProducts> qw = new QueryWrapper<>();
        qw.eq("product_id", shopProduct.getId())
                .orderByDesc("id")
                .last("limit 1");
        ErpWarehouseProducts oneWarehouseProducts = this.erpWarehouseProductsService.getOne(qw);
        beginIndex = oneWarehouseProducts == null ? 1 : Integer.parseInt(oneWarehouseProducts.getProductCode().substring(oneWarehouseProducts.getProductCode().length() - 5)) + 1;
        List<ErpWarehouseProducts> newWarehouseProductList = new ArrayList<>();
        for (ErpStockOutDetailRfid detailRfid : detailModel.getRfidList()) {
            ErpWarehouseProducts warehouseProducts = new ErpWarehouseProducts();
            warehouseProducts.setStockInId(stockIn.getId());
            if (shopSkuStock != null) {
                warehouseProducts.setSkuStockId(shopSkuStock.getId());
                warehouseProducts.setSkuDesc(ErpCommonUtil.getSpecStringBySpData(shopSkuStock.getSpData()));
            }
            warehouseProducts.setWarehouseId(stockIn.getWarehouseId());
            warehouseProducts.setWarehouseSubId(stockIn.getWarehouseSubId());
            warehouseProducts.setProductId(shopProduct.getId());
            warehouseProducts.setUnitId(shopProduct.getErpUnitId());
            warehouseProducts.setRfid(detailRfid.getRfid());
            warehouseProducts.setCreateTime(new Date());
            warehouseProducts.setUpdateTime(new Date());
            warehouseProducts.setSupplierType(0);
            warehouseProducts.setSupplierId(stockIn.getSupplierId());
            warehouseProducts.setInPrice(detailModel.getInCostPrice());
            warehouseProducts.setInCurrency(platformCurrency);
            warehouseProducts.setCostPriceCurrency(platformCurrency);
            warehouseProducts.setIsAssembled(WarehouseProductsIsAssembledEnum.NO.getCode());
            warehouseProducts.setStatus(WarehouseProductsStatusEnum.NOT_IN.getCode());
            warehouseProducts.setSalesTime(null);
            warehouseProducts.setLiquidationStatus(WarehouseProductsLiquidationStatusEnum.PENDING.getCode());
            warehouseProducts.setWarehouseProductType(WarehouseProductTypeEnum.COMMON.getCode());
            warehouseProducts.setProductCode(createRfid(shopProduct.getProductSn(), beginIndex++));
            while (erpWarehouseProductsService.list(new QueryWrapper<ErpWarehouseProducts>().eq("product_code", warehouseProducts.getProductCode())).size() != 0) {
                warehouseProducts.setProductCode(createRfid(shopProduct.getProductSn(), beginIndex++));
            }
            warehouseProducts.setRetypeTime(new Date());
            warehouseProducts.setPrintStatus(RfidPrintStatusEnum.PRINTING_SUCCEEDED.getCode());//已打印
            newWarehouseProductList.add(warehouseProducts);
        }
        if (newWarehouseProductList.size() > 0) {
            erpWarehouseProductsService.saveBatch(newWarehouseProductList);
        }

    }

    private String createRfid(String productSn, int index) {
        String str = String.format("%05d", index);
        return productSn + str;
    }

    public void setProductCode(ShopProduct product, ShopProductModel model) {
        ShopProductCategory shopProductCategory = shopProductCategoryService.getById(product.getProductCategoryId());
        if (shopProductCategory == null || !"1".equals(shopProductCategory.getAlcoholStatus())) {
            return;
        }
        //生成商品编码
        ShopProductCategory productCategoryById = this.shopProductCategoryService.getById(product.getProductCategoryId());
        if (product.getProductType().equals(ProductType.SINGPRODUCT.getCode())) {
            if (model.getProductAttributeValueOverseasList() != null && model.getProductAttributeValueOverseasList().size() > 0) {
                product.setProductSn(productTools.assembleProductSn(product.getProductCategoryId(), product.getCodeOriginWineryId(), product.getCodeOriginWineryCode(), model.getProductAttributeValueOverseasList()));
                //生成商品基础rfid
                if ("1".equals(productCategoryById.getAlcoholStatus())) {
                    product.setRfId(productTools.buildAlcoholProductRFID(product.getProductCategoryId(), product.getCodeOriginWineryId(), product.getCodeOriginWineryCode(), model.getProductAttributeValueOverseasList()));
                }
            } else if (model.getProductAttributeValueDomesticList() != null && model.getProductAttributeValueDomesticList().size() > 0) {
                product.setProductSn(productTools.assembleProductSn(product.getProductCategoryId(), product.getCodeOriginWineryId(), product.getCodeOriginWineryCode(), model.getProductAttributeValueDomesticList()));
                //生成商品基础rfid
                if ("1".equals(productCategoryById.getAlcoholStatus())) {
                    product.setRfId(productTools.buildAlcoholProductRFID(product.getProductCategoryId(), product.getCodeOriginWineryId(), product.getCodeOriginWineryCode(), model.getProductAttributeValueDomesticList()));
                }
            } else if (model.getProductAttributeValueBondedList() != null && model.getProductAttributeValueBondedList().size() > 0) {
                product.setProductSn(productTools.assembleProductSn(product.getProductCategoryId(), product.getCodeOriginWineryId(), product.getCodeOriginWineryCode(), model.getProductAttributeValueBondedList()));
                //生成商品基础rfid
                if ("1".equals(productCategoryById.getAlcoholStatus())) {
                    product.setRfId(productTools.buildAlcoholProductRFID(product.getProductCategoryId(), product.getCodeOriginWineryId(), product.getCodeOriginWineryCode(), model.getProductAttributeValueBondedList()));
                }
            }
        }
    }

    private void savePurchaseOrderStockInDetail(ErpStockIn erpStockIn, List<StockInDetailModel> stockInDetailList) {
        List<ErpStockInDetail> updateList = new ArrayList<>();
        for (StockInDetailModel detailModel : stockInDetailList) {
            if (detailModel.getInNumber() != 0) {
                ErpStockInDetail detail = new ErpStockInDetail();
                detail.setStockInId(erpStockIn.getId());
                detail.setProductId(detailModel.getProductId());
                detail.setSkuStockId(detailModel.getSkuStockId());
                detail.setUnitId(detailModel.getUnitId());
                detail.setInNumber(detailModel.getInNumber());
                updateList.add(detail);
            }
        }
        if (updateList.size() > 0) {
            iErpStockInDetailService.saveBatch(updateList);
        }
    }

    @Override
    public AjaxResult rebuildProductCode(Long id) {
        ShopProduct shopProduct = this.getById(id);
        if (shopProduct == null) {
            return AjaxResult.error("该商品已经不存在,请刷新后重试!");
        }

        ShopProductCategoryModel productCategory = this.shopProductCategoryService.getProductCategoryModelById(shopProduct.getProductCategoryId());
        if (productCategory == null || "0".equals(productCategory.getAlcoholStatus())) {
            return AjaxResult.error("该商品不是酒类,不能重新生成编码!");
        }
        ShopProductResult productResult = this.getUpdateInfo(id, ProductType.SINGPRODUCT.getCode());
        if (ProductType.COMBINPRODUCT.getCode().equals(shopProduct.getProductType())) {
            return AjaxResult.error("套装商品不能重新生成编码!");
        }
        ShopCodeOriginWinery shopCodeOriginWinery = this.codeOriginWineryService.getById(shopProduct.getCodeOriginWineryId());
        if (shopCodeOriginWinery == null || !StringUtils.isNotEmpty(shopCodeOriginWinery.getCode())) {
            return AjaxResult.error("生产酒庄未填写,不能重新生成编码!");
        }
        if (!StringUtils.isNotEmpty(shopProduct.getCodeOriginWineryCode())) {
            return AjaxResult.error("自定义编码未填写,不能重新生成编码!");
        }
        ShopProductModel model = new ShopProductModel();
        BeanUtils.copyProperties(productResult, model);
        try {
            setProductCode(shopProduct, model);
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            return AjaxResult.error("商品规格未填写,不能重新生成编码!");
        }
        QueryWrapper<ShopProduct> qw = new QueryWrapper<>();
        qw.eq("product_sn", shopProduct.getProductSn());
        qw.eq("delete_status", DeleteStatus.N.getCode());
        qw.ne("id", shopProduct.getId());
        Integer count = baseMapper.selectCount(qw);
        if (count > 0) {
            return AjaxResult.error("生成商品货号重复，请更改修改商品信息后重试");
        }
        this.update(shopProduct, new QueryWrapper<ShopProduct>().eq("id", shopProduct.getId()));
        return AjaxResult.success();
    }

    @Override
    public TableDataInfo getProductModelList(ShopProductQueryParam shopProductQueryParam) {
        String projectName = sysConfigService.getConfigValueByConfigKey("file.server.project.name");
        List<SinglProductModel> models = new ArrayList<>();
        SinglProductModel model;
        List<ShopProductSearchModel> shopProducts = this.search(shopProductQueryParam);
        TableDataInfo rspData = new TableDataInfo();
        rspData.setCode(HttpStatus.SUCCESS);
        rspData.setMsg("查询成功");
        rspData.setTotal(new PageInfo<>(shopProducts).getTotal());
        for (ShopProduct shopProduct : shopProducts) {
            model = new SinglProductModel();
            model.setId(shopProduct.getId());
            model.setName(shopProduct.getName());
            model.setPrice(shopProduct.getPrice());
            model.setProductSn(shopProduct.getProductSn());
            if (shopProduct.getPic() != null) {
                model.setPic(shopProduct.getPic().replaceAll(Constants.RESOURCE_PREFIX, projectName + Constants.RESOURCE_PREFIX));
            } else {
                model.setPic("");
            }
            models.add(model);
        }
        rspData.setRows(models);
        return rspData;
    }

    @Override
    public PurchaseOrderProductInfoModel getProductDetailByProductIdAndWarehouseType(Long id, Integer warehouseType) {
        if (warehouseType == null || warehouseType < 0) {
            warehouseType = null;
        }
        PurchaseOrderProductInfoModel model = new PurchaseOrderProductInfoModel();
        List<SinglProductSkuDetailModel> singlProductSkuDetailModels = new ArrayList<>();
        SinglProductSkuDetailModel singlProductSkuDetailModel;
        ShopProduct shopProduct = this.getById(id);
        ShopProductCategory productCategory = shopProductCategoryService.getById(shopProduct.getProductCategoryId());
        model.setId(shopProduct.getId());
        model.setProductSn(shopProduct.getProductSn());
        model.setSpecType(shopProduct.getSpecType());
        model.setName(shopProduct.getName());
        model.setProductType(shopProduct.getProductType());
        model.setProductIsRemovable(shopProduct.getIsRemovable());
        model.setUnit(String.valueOf(shopProduct.getErpUnitId()));
        if (productCategory != null) {
            //如果商品是酒类
            if (StringUtils.isNotEmpty(productCategory.getAlcoholStatus())
                    && productCategory.getAlcoholStatus().equals("1")) {
                if (StringUtils.isEmpty(shopProduct.getSelectedAttrParamIds())
                        || shopProduct.getCodeOriginWineryId() == null
                        || StringUtils.isEmpty(shopProduct.getCodeOriginWineryCode())) {
                    model.setIsRegenerateCode(1);//需要重新生成商品编码
                }
            }
        }
        BigDecimal unitCost = BigDecimal.ZERO;
        Long warehouseId = erpPlatformService.getDefaultWarehouseID(warehouseType);
        LambdaQueryWrapper<ErpInventory> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ErpInventory::getWarehouseId, warehouseId);
        lqw.eq(ErpInventory::getProductId, shopProduct.getId());

        ErpPurchaseOrderDetail erpPurchaseOrder;
        PurchaseOrderProductDetailModel purchaseOrderModel;
        if (SpecTypeEnum.NOTNULL.getCode().equals(shopProduct.getSpecType())) {
            ShopProductSkuModel shopProductSkuModel = baseMapper.getWarehouseTypeSingleProductDetail(id, null);
            for (ShopSkuStock shopSkuStock : shopProductSkuModel.getShopSkuStockList()) {
                singlProductSkuDetailModel = new SinglProductSkuDetailModel();
                singlProductSkuDetailModel.setId(shopSkuStock.getId());
                singlProductSkuDetailModel.setSkuCode(shopSkuStock.getSkuCode());
                purchaseOrderModel = baseMapper.getProductDetailById(shopProduct.getId(), warehouseType, shopSkuStock.getId());
                //包装数量
                if (ProductIsRemovableEnum.Y.getCode().equals(shopProduct.getIsRemovable())) {
                    model.setPackingQty(purchaseOrderModel.getPackingQty() == 0 ? 1 : purchaseOrderModel.getPackingQty());
                } else {
                    model.setPackingQty(1);
                }
                singlProductSkuDetailModel.setSpDataName(jsonToStr(shopSkuStock.getSpData()));

                //期酒价
                singlProductSkuDetailModel.setEnPrimeurPrice(shopSkuStock.getEnPrimeurPrice());
                lqw.eq(ErpInventory::getSkuStockId, shopSkuStock.getId());
                ErpInventory inventory = iErpInventoryService.getOne(lqw);
                if (inventory != null) {
                    unitCost = inventory.getUnitCost() == null ? new BigDecimal(0) : inventory.getUnitCost();
                }

                //当前库存总数
                singlProductSkuDetailModel.setStockCountQty(purchaseOrderModel.getStockCountQty());
                //设置采购数和在途数
                singlProductSkuDetailModel.setPurchaseQty(purchaseOrderModel.getPurchaseQty());
                singlProductSkuDetailModel.setToPurchaseQty(purchaseOrderModel.getDeliveryQty());
                //移动平均价
                singlProductSkuDetailModel.setUnitCost(unitCost);
                //最低采购价
                erpPurchaseOrder = erpPurchaseOrderDetailService.getPurchaseOrder(shopProduct.getId(), shopSkuStock.getId());
                singlProductSkuDetailModel.setLowPurchaseUniPrice(erpPurchaseOrder.getLowPurchaseUniPrice());
                //最高采购价
                singlProductSkuDetailModel.setHighPurchaseUniPrice(erpPurchaseOrder.getHighPurchaseUniPrice());


                singlProductSkuDetailModels.add(singlProductSkuDetailModel);

            }
        } else {
            if (warehouseType != null) {
                singlProductSkuDetailModel = new SinglProductSkuDetailModel();
                purchaseOrderModel = baseMapper.getProductDetailById(shopProduct.getId(), warehouseType, null);
                //包装数量
                if (ProductIsRemovableEnum.Y.getCode().equals(shopProduct.getIsRemovable())) {
                    model.setPackingQty(purchaseOrderModel.getPackingQty() == 0 ? 1 : purchaseOrderModel.getPackingQty());
                } else {
                    model.setPackingQty(1);
                }
                //期酒价
                singlProductSkuDetailModel.setEnPrimeurPrice(shopProduct.getEnPrimeurPrice());
                lqw.isNull(ErpInventory::getSkuStockId);
                ErpInventory inventory = iErpInventoryService.getOne(lqw);
                if (inventory != null) {
                    unitCost = inventory.getUnitCost() == null ? new BigDecimal(0) : inventory.getUnitCost();
                }
                //当前库存总数
                singlProductSkuDetailModel.setStockCountQty(purchaseOrderModel.getStockCountQty());

                //设置采购数和在途数
                singlProductSkuDetailModel.setPurchaseQty(purchaseOrderModel.getPurchaseQty());
                singlProductSkuDetailModel.setToPurchaseQty(purchaseOrderModel.getDeliveryQty());
                //移动平均价
                singlProductSkuDetailModel.setUnitCost(unitCost);
                //最低采购价
                erpPurchaseOrder = erpPurchaseOrderDetailService.getPurchaseOrder(shopProduct.getId(), null);
                singlProductSkuDetailModel.setLowPurchaseUniPrice(erpPurchaseOrder.getLowPurchaseUniPrice());
                //最高采购价
                singlProductSkuDetailModel.setHighPurchaseUniPrice(erpPurchaseOrder.getHighPurchaseUniPrice());
                singlProductSkuDetailModels.add(singlProductSkuDetailModel);
            }
        }
        model.setSinglProductSkuDetailModels(singlProductSkuDetailModels);
        return model;

    }

    @Override
    public PurchaseOrderProductDetailModel getProductInfo(PurchaseOrderProductDetailModel queryForm) {
        //获取成本价，规格
        PurchaseOrderProductDetailModel model = baseMapper.getProductDetailById(queryForm.getId(), queryForm.getWarehouseType(), queryForm.getProductSkuId());
        ShopProduct shopProduct = this.getById(queryForm.getId());
        model.setId(shopProduct.getId());
        model.setProductSn(shopProduct.getProductSn());
        model.setSpecType(shopProduct.getSpecType());
        model.setName(shopProduct.getName());
        model.setUnit(String.valueOf(shopProduct.getErpUnitId()));
        model.setProductIsRemovable(shopProduct.getIsRemovable());
        if (StringUtils.isNotEmpty(model.getSpData())) {
            model.setSpDataName(jsonToStr(model.getSpData()));
        } else {
            model.setEnPrimeurPrice(shopProduct.getEnPrimeurPrice());
        }
        Long warehouseId = erpPlatformService.getDefaultWarehouseID(queryForm.getWarehouseType());
        LambdaQueryWrapper<ErpInventory> iLqw = new LambdaQueryWrapper<>();
        iLqw.eq(ErpInventory::getWarehouseId, warehouseId);
        iLqw.eq(ErpInventory::getProductId, queryForm.getId());
        if (queryForm.getProductSkuId() != null) {
            iLqw.eq(ErpInventory::getSkuStockId, queryForm.getProductSkuId());
        } else {
            iLqw.isNull(ErpInventory::getSkuStockId);
        }
        ErpInventory inventory = iErpInventoryService.getOne(iLqw);
        BigDecimal unitCost = BigDecimal.ZERO;
        if (inventory != null) {
            unitCost = inventory.getUnitCost() == null ? new BigDecimal(0) : inventory.getUnitCost();
        }
        model.setUnitCost(unitCost);
        //包装数量
        if (ProductIsRemovableEnum.Y.getCode().equals(shopProduct.getIsRemovable())) {
            model.setPackingQty(model.getPackingQty() == 0 ? 1 : model.getPackingQty());
        } else {
            model.setPackingQty(1);
        }
        //当前库存总数
        model.setStockCountQty(model.getStockCountQty() == null ? 0 : model.getStockCountQty());

        //设置采购数和在途数
        model.setPurchaseQty(model.getPurchaseQty());
        model.setToPurchaseQty(model.getDeliveryQty());

        if (queryForm.getPurchaseType() == 0) {
            ErpPurchaseOrderDetail erpPurchaseOrder = erpPurchaseOrderDetailService.getPurchaseOrder(shopProduct.getId(), queryForm.getProductSkuId());
            //最低采购价
            model.setLowPurchaseUniPrice(erpPurchaseOrder.getLowPurchaseUniPrice());
            //最高采购价
            model.setHighPurchaseUniPrice(erpPurchaseOrder.getHighPurchaseUniPrice());

            LambdaQueryWrapper<ErpPurchaseOrderDetail> lqw = new LambdaQueryWrapper<>();
            lqw.eq(ErpPurchaseOrderDetail::getPurchaseId, queryForm.getPurchaseOrderId())
                    .eq(ErpPurchaseOrderDetail::getProductId, queryForm.getId());
            if (queryForm.getProductSkuId() == null) {
                lqw.isNull(ErpPurchaseOrderDetail::getSkuStockId);
            } else {
                lqw.eq(ErpPurchaseOrderDetail::getSkuStockId, queryForm.getProductSkuId());
            }

            ErpPurchaseOrderDetail purchaseOrderDetail = erpPurchaseOrderDetailService.getOne(lqw);
            if (purchaseOrderDetail != null) {
                model.setDeliveryQuantity(purchaseOrderDetail.getDeliveryQuantity());
                model.setCompleteQuantity(purchaseOrderDetail.getCompleteQuantity());
            } else {
                model.setDeliveryQuantity(0);
                model.setCompleteQuantity(0);
            }
        } else {
            ErpB2bPurchaseOrderDetail erpPurchaseOrder = erpB2bPurchaseOrderDetailService.getPurchaseOrder(shopProduct.getId(), queryForm.getProductSkuId());
            //最低采购价
            model.setLowPurchaseUniPrice(erpPurchaseOrder.getLowPurchaseUniPrice());
            //最高采购价
            model.setHighPurchaseUniPrice(erpPurchaseOrder.getHighPurchaseUniPrice());
        }
        return model;

    }

    @Override
    public TableDataInfo getSupplierCompareProductList(ShopProductForm queryParams) {
        if (queryParams.getWarehouseType() == null) {
            return null;
        }
        if (queryParams.getPageSize() != null && queryParams.getCurrentPage() != null) {
            PageHelper.startPage(queryParams.getCurrentPage(), queryParams.getPageSize());
        }

        List<ShopProductChangePriceModel> productModelList = baseMapper.getProductList(queryParams);
        List<ShopProductChangePriceFinalModel> productModelFinalList = new ArrayList<>();
        if (productModelList.size() > 0) {
            ShopProductChangePriceFinalModel productModelFinal;
            for (ShopProductChangePriceModel productModel : productModelList) {
                productModelFinal = new ShopProductChangePriceFinalModel();
                productModelFinal.setProductId(productModel.getProductId());
                productModelFinal.setProductSn(productModel.getProductSn());
                productModelFinal.setProductName(productModel.getProductName());
                productModelFinal.setProductUnit(productModel.getProductUnit());
                productModelFinal.setSkuStockId(productModel.getSkuStockId());
                productModelFinal.setIsRemovable(productModel.getIsRemovable());

                if (StringUtils.isNotBlank(productModel.getSpData())) {
                    productModelFinal.setSkuName(CommonUtils.getSpecName(productModel.getSpData()));
                }
                productModelFinalList.add(productModelFinal);
            }
        }
        TableDataInfo rspData = new TableDataInfo();
        rspData.setRows(productModelFinalList);
        rspData.setTotal(new PageInfo<>(productModelList).getTotal());
        rspData.setCode(200);
        rspData.setMsg("成功");
        return rspData;
    }

    @Override
    public SupplierCompareModel getSupplierCompareProductDetail(SupplierCompareForm queryParams) {
        if (queryParams.getWarehouseType() == null) {
            return null;
        }
        if (queryParams.getPageSize() != null && queryParams.getCurrentPage() != null) {
            PageHelper.startPage(queryParams.getCurrentPage(), queryParams.getPageSize());
        }
        Long warehouseId = erpPlatformService.getDefaultWarehouseID(queryParams.getWarehouseType());

        SupplierCompareModel detail = baseMapper.getSupplierCompareProductDetail(queryParams);
        if (detail == null) {
            throw new RuntimeException("找不到该商品的报价记录");
        }
        if (StringUtils.isNotBlank(detail.getSpData())) {
            detail.setSpData(jsonToStr(detail.getSpData()));
        }

        List<QuotationModel> quotationList = baseMapper.getQuotationList(queryParams);
        if (quotationList == null || quotationList.size() == 0) {
            throw new RuntimeException("该商品的报价记录为空");
        }
        detail.setQuotationList(quotationList);
        SupplierCompareModel priceModel = baseMapper.getErpInventor(queryParams.getProductId(), queryParams.getWarehouseType(), queryParams.getSkuStockId());
        Integer stockCountQty = 0;
        Integer purchaseQty = 0;
        Integer deliveryQty = 0;

        if (priceModel != null) {
            stockCountQty = priceModel.getStockCountQty();

            purchaseQty = priceModel.getPurchaseQty();

            deliveryQty = priceModel.getDeliveryQty();
        }
        BigDecimal unitCost = BigDecimal.ZERO;
        LambdaQueryWrapper<ErpInventory> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ErpInventory::getWarehouseId, warehouseId);
        lqw.eq(ErpInventory::getProductId, queryParams.getProductId());
        ErpPurchaseOrderDetail erpPurchaseOrder;

        if (queryParams.getSkuStockId() != null) {
            lqw.eq(ErpInventory::getSkuStockId, queryParams.getSkuStockId());
            erpPurchaseOrder = erpPurchaseOrderDetailService.getPurchaseOrder(queryParams.getProductId(), queryParams.getSkuStockId());
        } else {
            erpPurchaseOrder = erpPurchaseOrderDetailService.getPurchaseOrder(queryParams.getProductId(), null);
        }
        lqw.isNull(ErpInventory::getSkuStockId);
        ErpInventory inventory = iErpInventoryService.getOne(lqw);
        if (inventory != null) {
            unitCost = inventory.getUnitCost() == null ? new BigDecimal(0) : inventory.getUnitCost();
        }

        //移动平均价
        detail.setUnitCost(unitCost);
        //最低采购价
        detail.setMinPrice(erpPurchaseOrder.getLowPurchaseUniPrice());
        //最高采购价
        detail.setMaxPrice(erpPurchaseOrder.getHighPurchaseUniPrice());
        detail.setStockCountQty(stockCountQty);
        detail.setPurchaseQty(purchaseQty);
        detail.setDeliveryQty(deliveryQty);
        return detail;
    }

    @Override
    public List<ShopProductChangePriceFinalModel> getCombinProductList(ShopProductForm queryParams) {
        if (queryParams.getWarehouseType() == null) {
            return null;
        }
        List<Long> productIdList = new ArrayList<>();
        LambdaQueryWrapper<ShopProductCombinRemovable> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ShopProductCombinRemovable::getProductCombinId, queryParams.getId());
        String warehouseType = queryParams.getWarehouseType().toString();
        List<ShopProductCombinRemovable> combinRemovableList = shopProductCombinRemovableService.list(lqw);
        if (combinRemovableList == null || combinRemovableList.size() == 0) {
            return null;
        } else {
            productIdList.add(queryParams.getId());
            ShopProduct shopProduct;
            String warehouseListString;
            String[] warehouseArray;
            List<String> warehouseList;
            for (ShopProductCombinRemovable removable : combinRemovableList) {
                shopProduct = this.getById(removable.getProductMainId());
                if (shopProduct.getDeleteStatus() != 1) {
                    warehouseListString = shopProduct.getBelongWarehouse();
                    warehouseArray = warehouseListString.split(",");
                    warehouseList = Arrays.asList(warehouseArray);
                    for (String s : warehouseList) {
                        if (Objects.equals(s, warehouseType)) {
                            productIdList.add(removable.getProductMainId());
                            break;
                        }
                    }

                }
            }
        }
        List<ShopProductChangePriceFinalModel> productModelFinalList = new ArrayList<>();
        for (Long productId : productIdList) {
            productModelFinalList.add(returnProduct(productId, queryParams.getWarehouseType()));
        }

        return productModelFinalList;
    }

    @Override
    public List<Map<String, Object>> selectActivityProduct(Long activityId) {
        return baseMapper.selectActivityProduct(activityId);
    }

    @Override
    public List<Map<String, Object>> selectExistenceActivitySku(Long id) {
        return baseMapper.selectExistenceActivitySku(id);
    }

    @Override
    public Integer getProductPricesCount(Integer warehouseType, List<String> currencyList) {
        return baseMapper.getProductPricesCount(warehouseType, currencyList);
    }

    @Override
    public List<ShopChangeExchangeTaskModel> getProductPrices(Integer currenPage,Integer pageSize,Integer warehouseType,List<String> currencyList) {
        return baseMapper.getProductPrices(currenPage, pageSize,warehouseType, currencyList);
    }

    private ShopProductChangePriceFinalModel returnProduct(Long productId, Integer warehouseType) {
        ShopProductChangePriceModel productModel = baseMapper.getProductDetail(productId, warehouseType);
        ShopProductChangePriceFinalModel productModelFinal = new ShopProductChangePriceFinalModel();
        productModelFinal.setProductId(productModel.getProductId());
        productModelFinal.setProductSn(productModel.getProductSn());
        productModelFinal.setProductName(productModel.getProductName());
        productModelFinal.setProductUnit(productModel.getProductUnit());
        productModelFinal.setSkuStockId(productModel.getSkuStockId());
        productModelFinal.setIsRemovable(productModel.getIsRemovable());
        productModelFinal.setWarehouseType(productModel.getWarehouseType());

        if (productModel.getProductType().equals(ProductType.SINGPRODUCT.getCode())) {
            if (productModel.getIsRemovable().equals(ProductIsRemovableEnum.Y.getCode())) {
                ShopProductCombinRemovableModel shopProduct = baseMapper.getProduct(productModel.getProductId(), warehouseType);
                productModelFinal.setProductType(ProductType.COMPOSITEPRODUCT.getCode());
                productModelFinal.setRelateProductId(shopProduct.getProductCombinId());
                productModelFinal.setRelateSkuStockId(shopProduct.getProductCombinSkuId());
                productModelFinal.setCombinQty(shopProduct.getProductCombinStock());
            } else {
                productModelFinal.setProductType(ProductType.SINGPRODUCT.getCode());
            }

        } else {
            productModelFinal.setProductType(ProductType.COMBINPRODUCT.getCode());
        }
        if (StringUtils.isNotBlank(productModel.getSpData())) {
            productModelFinal.setSkuName(CommonUtils.getSpecName(productModel.getSpData()));
        }
        if (productModel.getSkuStockId() == null) {

            productModelFinal.setPrice(productModel.getPrice());
            productModelFinal.setOriginalPrice(productModel.getOriginalPrice()); // 只有一个市场价 多规格单规格一样
            productModelFinal.setAgentPrice(productModel.getAgentPrice());
            productModelFinal.setSecAgentPrice(productModel.getSecAgentPrice());
            productModelFinal.setRegionalAgentPrice(productModel.getRegionalAgentPrice());
            productModelFinal.setProvincialAgentPrice(productModel.getProvincialAgentPrice());

        } else {
            productModelFinal.setPrice(productModel.getSkuPrice());
            productModelFinal.setOriginalPrice(productModel.getOriginalPrice());
            productModelFinal.setAgentPrice(productModel.getSkuAgentPrice());
            productModelFinal.setSecAgentPrice(productModel.getSkuSecAgentPrice());
            productModelFinal.setRegionalAgentPrice(productModel.getSkuRegionalAgentPrice());
            productModelFinal.setProvincialAgentPrice(productModel.getSkuProvincialAgentPrice());
            productModelFinal.setRelateSkuStockId(productModel.getSkuStockId());

        }

        BigDecimal totalProfitPrice;
        BigDecimal totalProfit;
        ShopChangeProductPriceHistory shopChangeProductPriceHistory = shopChangeProductPriceHistoryService.getOneNewestByProduct(productModel.getProductId(), productModel.getSkuStockId(), warehouseType);
        if (shopChangeProductPriceHistory == null) {
            totalProfitPrice = BigDecimal.ZERO;
            totalProfit = BigDecimal.ZERO;
        } else {
            totalProfitPrice = shopChangeProductPriceHistory.getTotalProfitPriceAfter();
            totalProfit = shopChangeProductPriceHistory.getTotalProfit();
        }
        productModelFinal.setTotalProfitPrice(totalProfitPrice);
        productModelFinal.setTotalProfit(totalProfit);


        if (StringUtils.isNotBlank(productModel.getSpData())) {
            productModel.setSkuName(CommonUtils.getSpecName(productModel.getSpData()));
        }
        return productModelFinal;
    }


    public  BigDecimal getUnitCost(Integer warehouseType, Long productId, Long skuStockId) {
        BigDecimal unitCost = BigDecimal.ZERO;
        Long warehouseId = erpPlatformService.getDefaultWarehouseID(warehouseType);
        LambdaQueryWrapper<ErpInventory> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ErpInventory::getWarehouseId, warehouseId);
        lqw.eq(ErpInventory::getProductId, productId);
        if (skuStockId != null) {
            lqw.eq(ErpInventory::getSkuStockId, skuStockId);
        } else {
            lqw.isNull(ErpInventory::getSkuStockId);
        }
        ErpInventory inventory = iErpInventoryService.getOne(lqw);
        if (inventory != null) {
            unitCost = inventory.getUnitCost() == null ? new BigDecimal(0) : inventory.getUnitCost();
        }
        return unitCost;
    }

    @Override
    public void batchUpdateRateByCurrency(List<Long> productList) {
        baseMapper.batchUpdateRateByCurrency(productList);
    }


    @Override
    public void batchUpdateRateByChangeProductPriceId(Long changeProductPriceId) {
    baseMapper.batchUpdateRateByChangeProductPriceId(changeProductPriceId);
    }
}

