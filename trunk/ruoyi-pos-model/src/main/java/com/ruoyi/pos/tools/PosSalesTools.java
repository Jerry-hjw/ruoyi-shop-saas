package com.ruoyi.pos.tools;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.constant.SystemConfigConstant;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.core.domain.model.ShopTakeDeliveryOperatorModel;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.core.redis.CacheUtil;
import com.ruoyi.common.enums.CommonStatus;
import com.ruoyi.common.enums.DistributorStatus;
import com.ruoyi.common.enums.MessageTypeEnum;
import com.ruoyi.erp.common.constant.CacheKeyConstant;
import com.ruoyi.erp.common.enums.*;
import com.ruoyi.model.domain.ErpStockOut;
import com.ruoyi.model.domain.ErpWarehouseProducts;
import com.ruoyi.model.StockOutDetailModel;
import com.ruoyi.model.StockOutModel;
import com.ruoyi.erp.service.IErpInventoryService;
import com.ruoyi.erp.service.IErpStockOutService;
import com.ruoyi.erp.service.IErpSubInventoryService;
import com.ruoyi.erp.service.IErpWarehouseProductsService;
import com.ruoyi.model.exception.ApiException;
import com.ruoyi.model.exception.PosApiErrorCode;
import com.ruoyi.pos.model.*;
import com.ruoyi.pos.model.request.*;
import com.ruoyi.pos.model.response.*;
import com.ruoyi.pos.utils.PosCommonUtil;
import com.ruoyi.shop.common.enums.*;
import com.ruoyi.shop.domain.*;
import com.ruoyi.shop.handler.OfflineDailySettleHandler;
import com.ruoyi.shop.handler.PayBackendHandler;
import com.ruoyi.shop.handler.PlaceOrderHandler;
import com.ruoyi.shop.model.*;
import com.ruoyi.shop.model.coupon.ShopCouponHistoryModel;
import com.ruoyi.shop.service.*;
import com.ruoyi.shop.tools.CouponTools;
import com.ruoyi.shop.tools.NotifyMessageTools;
import com.ruoyi.shop.utils.CommonUtils;
import com.ruoyi.system.service.ISysConfigService;
import com.ruoyi.system.service.ISysUserService;
import org.apache.commons.lang3.RandomStringUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronizationAdapter;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.util.CollectionUtils;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

/**
 * @author
 */
@Component
public class PosSalesTools extends PosBaseTools {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

//    private static final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

//    @Autowired
//	private IErpWarehouseService erpWarehouseService;
	@Autowired
	private IErpWarehouseProductsService erpWarehouseProductsService;
	@Autowired
	private IShopProductService shopProductService;
	@Autowired
	private IShopSkuStockService shopSkuStockService;
	@Autowired
	private IShopOrderService shopOrderService;
	@Autowired
	private IShopMemberService shopMemberService;
	@Autowired
	private IShopDistributorService shopDistributorService;
	@Autowired
	private IShopPromoterService shopPromoterService;
	@Autowired
	private IShopFranchiseeService shopFranchiseeService;
	@Autowired
	private IShopCartItemService shopCartItemService;
	@Autowired
	private IShopMemberLevelService shopMemberLevelService;
	@Autowired
	private ISysConfigService sysConfigService;
	@Autowired
	private IShopTakeDeliveryPosService shopTakeDeliveryPosService;
	@Autowired
	private PlaceOrderHandler placeOrderHandler;
	@Autowired
	private PayBackendHandler payBackendHandler;
	@Autowired
	private IErpStockOutService erpStockOutService;
	@Autowired
	private IShopOrderItemService shopOrderItemService;
	@Autowired
	private IShopIntegrationChangeHistoryService shopIntegrationChangeHistoryService;
	@Autowired
	private ISysUserService sysUserService;
	@Autowired
	private IShopTakeDeliveryOperatorService shopTakeDeliveryOperatorService;
	@Autowired
	private IShopProductCombinService shopProductCombinService;
	@Autowired
	private PosStockOutTools posStockOutTools;
	@Autowired
	private IShopOrderWarehouseProductsService shopOrderWarehouseProductsService;
	@Autowired
	private IErpInventoryService erpInventoryService;
	@Autowired
	private IErpSubInventoryService erpSubInventoryService;
	@Autowired
	private IShopTakeDeliverySalespointService shopTakeDeliverySalespointService;
	@Autowired
	private IShopProductDetailService shopProductDetailService;
	@Autowired
	private OfflineDailySettleHandler offlineDailySettleHandler;
//	@Autowired
//	private IShopCouponService shopCouponService;
	@Autowired
	private IShopCouponHistoryService shopCouponHistoryService;
	@Autowired
	protected CouponTools couponTools;

	@Autowired
	private NotifyMessageTools messageTools;

	@Value("${common.platformCurrency:HKD}")
	protected String platformCurrency;
	/**
	 * 获取商品详情
	 */
	public void handleProductDetailByPos(GetProductDetailByPosResponseBody responseBody,GetProductDetailByPosRequestBody requestBody,HttpServletRequest request){
		// 1. 检查用户是否登录
		ShopTakeDeliveryOperatorModel operatorModel = super.getLoginUser(request);
		//2. 校验数据是否正确
		this.checkProductDetailByPos(requestBody);
		//3. 处理返回数据
		this.setPosProductList(requestBody.getRfids(),operatorModel, responseBody);
	}

	public void checkProductDetailByPos(GetProductDetailByPosRequestBody requestBody) {
		if(requestBody.getRfids() == null || requestBody.getRfids().length < 1){
			throw new ApiException(PosApiErrorCode.CODE_0013.getCode(),PosApiErrorCode.CODE_0013.getMessage());
		}
	}

	public void setPosProductList(String[] rfids, ShopTakeDeliveryOperatorModel shopTakeDeliveryOperatorModel, GetProductDetailByPosResponseBody responseBody){
		List<PosProductListModel> posProductListModelList = new ArrayList<>();
//		List<PosProductListModel> posProductListModelCombinList = new ArrayList<>();
		PosProductListModel posProductListModel ;
		Map<Long,List<ErpWarehouseProducts>> map = new HashMap<>();
		Map<Long,ErpWarehouseProducts> mapCombin = new HashMap<>();
		for(String rfid:rfids){
			posProductListModel = new PosProductListModel();
			ErpWarehouseProducts erpWarehouseProducts = erpWarehouseProductsService.getByRfid(rfid);
			if(WarehouseProductsStatusEnum.ASSEMBLED.getCode().equals(erpWarehouseProducts.getStatus())){
				ErpWarehouseProducts erpWarehouseProductsCombin = erpWarehouseProductsService.getSetRfidBySingelRfid(erpWarehouseProducts.getRfid());
				ErpWarehouseProducts obj = mapCombin.get(erpWarehouseProductsCombin.getId());
				if(obj == null){
					mapCombin.put(erpWarehouseProductsCombin.getId(),erpWarehouseProductsCombin);
				}
			}else{
				if(!this.checkSingleProduct(posProductListModelList,erpWarehouseProducts)){
					continue;
				}
				ShopProduct shopProduct = shopProductService.getById(erpWarehouseProducts.getProductId());
				posProductListModel.setProductSn(erpWarehouseProducts.getProductCode());
				posProductListModel.setProductId(erpWarehouseProducts.getProductId());
				posProductListModel.setLogo(CommonUtils.getFullPath(shopProduct.getPic()));
				posProductListModel.setName(shopProduct.getName());
				posProductListModel.setProductType(shopProduct.getProductType());
				if(SpecTypeEnum.NOTNULL.getCode().equals(shopProduct.getSpecType()) && erpWarehouseProducts.getSkuStockId() != null){
					ShopSkuStock shopSkuStock = shopSkuStockService.getById(erpWarehouseProducts.getSkuStockId());
					posProductListModel.setSku(PosCommonUtil.getSpecStringBySpData(shopSkuStock.getSpData()));
					posProductListModel.setPrice(shopSkuStock.getPrice());
					posProductListModel.setAgentPrice(shopSkuStock.getAgentPrice());
					posProductListModel.setSecAgentPrice(shopSkuStock.getSecAgentPrice());
					posProductListModel.setRegionalAgentPrice(shopSkuStock.getRegionalAgentPrice());
					posProductListModel.setProvincialAgentPrice(shopSkuStock.getProvincialAgentPrice());
					posProductListModel.setSpecId(shopSkuStock.getId());
				}else{
					ShopSuperWarehouse shopSuperWarehouse = shopProductService.getShopSuperWarehouse(shopProduct.getId(),shopTakeDeliveryOperatorModel.getWarehouseType());
					posProductListModel.setPrice(shopSuperWarehouse.getPrice());
					posProductListModel.setAgentPrice(shopSuperWarehouse.getAgentPrice());
					posProductListModel.setSecAgentPrice(shopSuperWarehouse.getSecAgentPrice());
					posProductListModel.setRegionalAgentPrice(shopSuperWarehouse.getRegionalAgentPrice());
					posProductListModel.setProvincialAgentPrice(shopSuperWarehouse.getProvincialAgentPrice());
				}
				posProductListModel.setProductType(shopProduct.getProductType());
//				posProductListModel.setCurrency(PosCommonUtil.getCurrency(shopTakeDeliveryOperatorModel.getWarehouseType()));
				posProductListModel.setCurrency(platformCurrency);
				posProductListModelList.add(posProductListModel);
			}

		}
		if(!mapCombin.isEmpty()){
			for (Map.Entry<Long, ErpWarehouseProducts> entry : mapCombin.entrySet()) {
				ErpWarehouseProducts erpWarehouseProducts = entry.getValue();
				List<ErpWarehouseProducts> erpWarehouseProductsList = map.get(erpWarehouseProducts.getProductId());
				if(erpWarehouseProductsList == null){
					erpWarehouseProductsList = new ArrayList<>();
				}
				erpWarehouseProductsList.add(erpWarehouseProducts);
				map.put(erpWarehouseProducts.getProductId(),erpWarehouseProductsList);
			}
		}
		if(!map.isEmpty()){
			for (Map.Entry<Long, List<ErpWarehouseProducts>> entry : map.entrySet()) {
				List<ErpWarehouseProducts> erpWarehouseProductsList = entry.getValue();
				ShopProduct shopProduct = shopProductService.getById(entry.getKey());
				posProductListModel = new PosProductListModel();
				posProductListModel.setProductId(shopProduct.getId());
				posProductListModel.setLogo(CommonUtils.getFullPath(shopProduct.getPic()));
				posProductListModel.setName(shopProduct.getName());
				posProductListModel.setProductType(shopProduct.getProductType());
				posProductListModel.setPrice(shopProduct.getPrice());
				posProductListModel.setAgentPrice(shopProduct.getAgentPrice());
				posProductListModel.setSecAgentPrice(shopProduct.getSecAgentPrice());
				posProductListModel.setRegionalAgentPrice(shopProduct.getRegionalAgentPrice());
				posProductListModel.setProvincialAgentPrice(shopProduct.getProvincialAgentPrice());
//				posProductListModel.setCurrency(PosCommonUtil.getCurrency(shopTakeDeliveryOperatorModel.getWarehouseType()));
				posProductListModel.setCurrency(platformCurrency);
				posProductListModel.setProductType(shopProduct.getProductType());
				posProductListModel.setPosCombinRfidModelList(this.setCombinItemList(erpWarehouseProductsList));
				posProductListModelList.add(posProductListModel);
			}
		}
//		posProductListModelList.addAll(posProductListModelCombinList);
		responseBody.setPosProductListModelList(posProductListModelList);
	}

	public boolean checkSingleProduct(List<PosProductListModel> posProductListModelList,ErpWarehouseProducts erpWarehouseProducts){
		for(PosProductListModel posProductListModel:posProductListModelList){
			if(erpWarehouseProducts.getSkuStockId() != null){
				if(posProductListModel.getProductId().equals(erpWarehouseProducts.getProductId()) && erpWarehouseProducts.getSkuStockId().equals(posProductListModel.getSpecId())){
					return false;
				}
			}else{
				if(posProductListModel.getProductId().equals(erpWarehouseProducts.getProductId())){
					return false;
				}
			}
		}
		return true;
	}

//	public List<PosRfidModel> setRfidsByCombin(ErpWarehouseProducts erpWarehouseProductsCombin){
//		List<PosRfidModel> rfids = new ArrayList<>();
//		List<ErpWarehouseProducts> erpWarehouseProductsList = erpWarehouseProductsService.getListBySetId(erpWarehouseProductsCombin.getId());
//		for(ErpWarehouseProducts erpWarehouseProducts:erpWarehouseProductsList){
//			rfids.add(new PosRfidModel(erpWarehouseProducts.getRfid(),erpWarehouseProducts.getStockInTime() != null ? DateFormatUtils.format(erpWarehouseProducts.getStockInTime(),"yyyy-MM-dd HH:mm:ss"):""));
//		}
//		return rfids;
//	}

	/**
	 * 同步商品表
	 */
	public void handleNewProductList(GetNewProductListByPosResponseBody responseBody,GetNewProductListByPosRequestBody requestBody,HttpServletRequest request) throws Exception {
		// 1. 检查用户是否登录
		super.getLoginUser(request);
		//2. 校验数据是否正确
//		this.checkNewProductList(requestBody);
		//3. 处理返回数据
		this.setGetNewProductListByPosResponseBody(responseBody,requestBody);
	}

	public void setGetNewProductListByPosResponseBody(GetNewProductListByPosResponseBody responseBody, GetNewProductListByPosRequestBody requestBody) throws Exception{
		TableDataInfo tableDataInfo = this.shopProductService.getProductListByPos(requestBody.getPageSize(),requestBody.getCurrentPage(),requestBody.getPosUpdateTime());
		responseBody.setTotal(tableDataInfo.getTotal());
		List<ShopProduct> shopProductList = (List<ShopProduct>) tableDataInfo.getRows();
		List<PosNewProductModel> models = new ArrayList<>();
		PosNewProductModel model;
		for(ShopProduct shopProduct:shopProductList){
			model = new PosNewProductModel();
			model.setProductId(shopProduct.getId());
			model.setProductName(shopProduct.getName());
			model.setDeleteStatus(shopProduct.getDeleteStatus());
			model.setProductPic(CommonUtils.getFullPath(shopProduct.getPic()));
			if(shopProduct.getPosUpdateTime() != null){
				model.setPosUpdateTime(DateFormatUtils.format(shopProduct.getPosUpdateTime(),"yyyy-MM-dd HH:mm:ss"));
			}
			models.add(model);
		}
		responseBody.setPosNewProductModelList(models);
	}

	/**
	 * 同步套装商品rfid数据
	 */
	public void handleCombinProductList(GetCombinProductListByPosResponseBody responseBody,GetCombinProductListByPosRequestBody requestBody,HttpServletRequest request) throws Exception {
		// 1. 检查用户是否登录
		super.getLoginUser(request);
		//2. 校验数据是否正确
//		this.checkCombinProductList(requestBody);
		//3. 处理返回数据
		this.setGetCombinProductListByPosResponseBody(responseBody,requestBody);
	}

//	public void checkCombinProductList(GetCombinProductListByPosRequestBody requestBody) {
//
//	}

	public void setGetCombinProductListByPosResponseBody(GetCombinProductListByPosResponseBody responseBody,GetCombinProductListByPosRequestBody requestBody) throws Exception{
		Date time = null;
		if(StringUtils.isNotEmpty(requestBody.getAssemblyOrDisassemblyTime())){
			time = DateUtils.parseDate(requestBody.getAssemblyOrDisassemblyTime(),"yyyy-MM-dd HH:mm:ss");
		}
		responseBody.setTotal(shopProductService.getWpModelCount(time).longValue());
		List<CombinProductWpModel> combinProductWpModelList = shopProductService.getWpModel(time,requestBody.getCurrentPage(),requestBody.getPageSize());
		List<PosCombinProductModel> posCombinProductModelList = new ArrayList<>();
		for(CombinProductWpModel combinProductWpModel:combinProductWpModelList){
			PosCombinProductModel posCombinProductModel = new PosCombinProductModel();
			posCombinProductModel.setProductId(combinProductWpModel.getId());
			List<PosCombinProductRfidModel> posCombinProductRfidModelList = new ArrayList<>();
			for(CombinProductWpRfidModel combinProductWpRfidModel : combinProductWpModel.getCombinProductWpRfidModelList()){
				PosCombinProductRfidModel posCombinProductRfidModel = new PosCombinProductRfidModel();
				posCombinProductRfidModel.setWarehouseProductId(combinProductWpRfidModel.getId());
				if(combinProductWpRfidModel.getStatus().equals(WarehouseProductsStatusEnum.ERROR.getCode())){
					posCombinProductRfidModel.setType("Disassembly");
				}else{
					if(combinProductWpRfidModel.getAssemblyOrDisassemblyTime() != null){
						if(combinProductWpRfidModel.getAssemblyOrDisassemblyTime().compareTo(combinProductWpRfidModel.getStockInTime()) != 0){
							posCombinProductRfidModel.setType("Replace");
						}else{
							posCombinProductRfidModel.setType("Assembly");
						}
					}
				}
				if(combinProductWpRfidModel.getAssemblyOrDisassemblyTime() != null){
					posCombinProductRfidModel.setAssemblyOrDisassemblyTime(DateFormatUtils.format(combinProductWpRfidModel.getAssemblyOrDisassemblyTime(),"yyyy-MM-dd HH:mm:ss"));

				}
				posCombinProductRfidModel.setPosSingleProductRfidModelList(this.setPosSingleProductRfidModelList(combinProductWpRfidModel.getId(),combinProductWpRfidModel.getStatus()));
				posCombinProductRfidModelList.add(posCombinProductRfidModel);
			}
			posCombinProductModel.setPosCombinProductRfidModelList(posCombinProductRfidModelList);
			posCombinProductModelList.add(posCombinProductModel);
		}
		responseBody.setPosCombinProductModelList(posCombinProductModelList);
	}

	public List<PosSingleProductRfidModel> setPosSingleProductRfidModelList(Long id,Integer status){
		Map<String,Object> map = new HashMap<>();
		List<PosSingleProductRfidModel> posSingleProductRfidModelList = new ArrayList<>();
		List<ErpWarehouseProducts> erpWarehouseProductsList = erpWarehouseProductsService.getListBySetIdAndType(id,status.equals(WarehouseProductsStatusEnum.ERROR.getCode()) ? ConstituteTypeEnums.RESOLUTION.getCode():ConstituteTypeEnums.ASSEMBLE.getCode());
		List<ErpWarehouseProducts> warehouseProductsList;
		if(CollectionUtils.isEmpty(erpWarehouseProductsList)){
			return posSingleProductRfidModelList;
		}
		for(ErpWarehouseProducts erpWarehouseProducts:erpWarehouseProductsList){

			Object obj = map.get(erpWarehouseProducts.getProductId().toString() + "," + erpWarehouseProducts.getSkuStockId());
			if(obj == null){
				warehouseProductsList = new ArrayList<>();
				warehouseProductsList.add(erpWarehouseProducts);
				map.put(erpWarehouseProducts.getProductId().toString() + "," + erpWarehouseProducts.getSkuStockId(),warehouseProductsList);
			}else{
				warehouseProductsList = (List<ErpWarehouseProducts>) obj;
				warehouseProductsList.add(erpWarehouseProducts);
				map.put(erpWarehouseProducts.getProductId().toString() + "," + erpWarehouseProducts.getSkuStockId(),warehouseProductsList);
			}
		}
		for (Map.Entry<String, Object> entry : map.entrySet()) {
			warehouseProductsList = (List<ErpWarehouseProducts>) entry.getValue();
			PosSingleProductRfidModel posSingleProductRfidModel = new PosSingleProductRfidModel();
			posSingleProductRfidModel.setProductId(warehouseProductsList.get(0).getProductId());
			posSingleProductRfidModel.setSkuStockId(warehouseProductsList.get(0).getSkuStockId());
			List<String> rfidList = new ArrayList<>();
			for(ErpWarehouseProducts erpWarehouseProducts:warehouseProductsList){
				rfidList.add(erpWarehouseProducts.getRfid());
			}
			posSingleProductRfidModel.setRfidList(rfidList);
			posSingleProductRfidModelList.add(posSingleProductRfidModel);
		}
		return posSingleProductRfidModelList;
	}

	/**
	 * 获取优惠券
	 */
	public void handleGetCouponListByPos(GetCouponListByPosResponseBody responseBody,GetCouponListByPosRequestBody requestBody,HttpServletRequest request) {
		// 1. 检查用户是否登录
		ShopTakeDeliveryOperatorModel shopTakeDeliveryOperatorModel = super.getLoginUser(request);
		//2. 校验数据是否正确
		this.checkParamsGetCouponListByPos(requestBody);

		List<PosCouponModel> cList = new ArrayList<>();
		List<PosCouponModel> iList = new ArrayList<>();
		ShopMember shopMember = shopMemberService.login(requestBody.getPhone(),requestBody.getAreaCode());
		if(shopMember != null){
			//获取商品信息及价格
			List<PosProductInfoModel> productList = new ArrayList<>();
			BigDecimal totalPrice = BigDecimal.ZERO;
			for(String rfid:requestBody.getRfidList()){
				PosProductInfoModel product = new PosProductInfoModel();
				ErpWarehouseProducts erpWarehouseProducts = erpWarehouseProductsService.getByRfid(rfid);
				if(erpWarehouseProducts != null) {
					boolean isExist = false;//商品信息是否存在
					for (PosProductInfoModel obj : productList) {
						if (obj.getProductId().equals(erpWarehouseProducts.getProductId()) && (obj.getSkuId() != null && obj.getSkuId().equals(erpWarehouseProducts.getSkuStockId()))) {
							obj.setQty(obj.getQty() + 1);
							totalPrice = totalPrice.add(obj.getPrice());
							isExist = true;
							break;
						}
					}
					if (isExist) {
						continue;
					}
					if (WarehouseProductsStatusEnum.ASSEMBLED.getCode().equals(erpWarehouseProducts.getStatus())) {
						ErpWarehouseProducts suit = erpWarehouseProductsService.getSetRfidBySingelRfid(erpWarehouseProducts.getRfid());
						ShopProduct shopProduct = shopProductService.getById(suit.getProductId());
						product.setProductId(shopProduct.getId());
						product.setSkuId(suit.getSkuStockId());
						product.setBrandId(shopProduct.getBrandId());
						product.setCategoryId(shopProduct.getProductCategoryId());
						product.setQty(1);
						product.setPrice(shopProduct.getPrice());
					} else {
						ShopProduct shopProduct = shopProductService.getById(erpWarehouseProducts.getProductId());
						if (SpecTypeEnum.NOTNULL.getCode().equals(shopProduct.getSpecType()) && erpWarehouseProducts.getSkuStockId() != null) {
							ShopSkuStock shopSkuStock = shopSkuStockService.getById(erpWarehouseProducts.getSkuStockId());
							product.setProductId(shopProduct.getId());
							product.setSkuId(erpWarehouseProducts.getSkuStockId());
							product.setBrandId(shopProduct.getBrandId());
							product.setCategoryId(shopProduct.getProductCategoryId());
							product.setQty(1);
							product.setPrice(shopSkuStock.getPrice());
						} else {
							ShopSuperWarehouse shopSuperWarehouse = shopProductService.getShopSuperWarehouse(shopProduct.getId(), shopTakeDeliveryOperatorModel.getWarehouseType());
							product.setProductId(shopProduct.getId());
							product.setSkuId(erpWarehouseProducts.getSkuStockId());
							product.setBrandId(shopProduct.getBrandId());
							product.setCategoryId(shopProduct.getProductCategoryId());
							product.setQty(1);
							product.setPrice(shopSuperWarehouse.getPrice());
						}
					}
					totalPrice = totalPrice.add(product.getPrice());
					productList.add(product);
				}
			}

			//获取有效的优惠券
			List<ShopCouponHistoryModel> couponList = shopCouponHistoryService.getCouponByStatusAndType(shopMember.getId(),CouponUseStatus.UNUSED.getCode(), CouponTypeEnum.NORMAL.getCode());
			for(ShopCouponHistoryModel coupon : couponList){
					PosCouponModel model = new PosCouponModel();
					ShopCouponModel cModel = coupon.getShopCouponModel();
					model.setId(coupon.getId());
					model.setCouponId(cModel.getId());
					model.setAmount(cModel.getAmount());
					model.setName(cModel.getName());
					model.setStartTime(cModel.getStartTime());
					model.setEndTime(cModel.getEndTime());
					model.setMinPoint(cModel.getMinPoint());
					model.setUseType(cModel.getUseType());
					model.setDiscountType(cModel.getDiscountType());
					model.setNote(cModel.getNote());
					BigDecimal discountAmount = couponTools.checkItBeUsedByPos(productList, totalPrice, coupon.getShopCouponModel());
					model.setDiscountAmount(discountAmount);
					String message = couponTools.getDetailMessage(cModel);
					if (model.getUseType().equals(CouponUseTypeEnum.SPECIFIC_CATEGORY.getCode())) {
						if (StringUtils.isNotBlank(message)) {
							message = "限分类：" + message.substring(1) + "可用。";
						} else {
							message = "限分类：仅限指定分类可用。";
						}
					} else if (model.getUseType().equals(CouponUseTypeEnum.SPECIFIC_PRODUCT.getCode())) {
						if (StringUtils.isNotBlank(message)) {
							message = "限商品：" + message.substring(1) + "可用。";
						} else {
							message = "限商品：仅限指定商品可用。";
						}
					} else if (model.getUseType().equals(CouponUseTypeEnum.SPECIFIC_BRAND.getCode())) {
						if (StringUtils.isNotBlank(message)) {
							message = "限品牌：" + message.substring(1) + "可用。";
						} else {
							message = "限品牌：仅限指定品牌可用。";
						}
					} else {
						message = "全场通用。";
					}
					model.setDetails(message);
					if(discountAmount.compareTo(BigDecimal.ZERO) <= 0){
						iList.add(model);
					}else {
						cList.add(model);
					}
				}
		}
		responseBody.setCouponList(cList);
		responseBody.setInvalidCouponList(iList);
	}


	/**
	 * 销售
	 */
	@Transactional(rollbackFor = Exception.class)
	public void handlePlaceOrderByPos(PlaceOrderByPosResponseBody responseBody, PlaceOrderByPosRequestBody requestBody, HttpServletRequest request) throws Exception {
		// 1. 检查用户是否登录
		ShopTakeDeliveryOperatorModel operatorModel = super.getLoginUser(request);
		// 2. 校验该仓库是否存在盘点中状态的单
		super.isHaveChecking(request);
		// 3. 校验数据是否正确
		this.checkParamsPlaceOrderByPos(requestBody);
		// 4. 提交订单
		ShopOrder order = this.setPlaceOrderByPosResponseBody(responseBody, requestBody, operatorModel);
//			// 4.5. 扣除积分跟优惠券
//			this.changeIntegrationAndCoupon(requestBody, order, this.shopTakeDeliveryOperatorModel);

		// 6. 支付回调
		this.payBackendHandler.handle(order);
		// 7. 将订单收货变为已完成
		this.updateOrder(order);
		// 8.绑定RFID
		placeOrderHandler.updateRefidRelated(order);

		List<ShopOrderItem> items = shopOrderItemService.getOrderItemListByOrderId(order.getId());
		ShopTakeDeliverySalespoint salesPoint = shopTakeDeliverySalespointService.getById(order.getSalespointId());
        // 9. 冻结库存，生成库存流水
        placeOrderHandler.handleOrderInventory(salesPoint, order.getWarehouseId(), order.getWarehouseSubId(), items);

        // 10 创建出仓单
		this.createStockOut(order, requestBody, operatorModel.getSalesPointType());

		responseBody.setOrderSn(order.getOrderSn());
	}

	public void checkParamsGetCouponListByPos(GetCouponListByPosRequestBody requestBody) {
		if(requestBody.getRfidList() == null || requestBody.getRfidList().length < 1){
			throw new ApiException(PosApiErrorCode.CODE_0013.getCode(),PosApiErrorCode.CODE_0013.getMessage());
		}
		if(requestBody.getAreaCode() == null){
			throw new ApiException(PosApiErrorCode.CODE_10001.getCode(),PosApiErrorCode.CODE_10001.getMessage());
		}
		if(requestBody.getPhone() == null){
			throw new ApiException(PosApiErrorCode.CODE_10002.getCode(),PosApiErrorCode.CODE_10002.getMessage());
		}
	}


	public void checkParamsPlaceOrderByPos(PlaceOrderByPosRequestBody requestBody) {
		if(requestBody.getRfids() == null || requestBody.getRfids().length < 1){
			throw new ApiException(PosApiErrorCode.CODE_0013.getCode(),PosApiErrorCode.CODE_0013.getMessage());
		}
		if(requestBody.getPayAmount() == null){
			throw new ApiException(PosApiErrorCode.CODE_9001.getCode(),PosApiErrorCode.CODE_9001.getMessage());
		}
		if(requestBody.getPayType() == null){
			throw new ApiException(PosApiErrorCode.CODE_9002.getCode(),PosApiErrorCode.CODE_9002.getMessage());
		}
	}

	public ShopOrder setPlaceOrderByPosResponseBody(PlaceOrderByPosResponseBody responseBody, PlaceOrderByPosRequestBody requestBody,ShopTakeDeliveryOperatorModel shopTakeDeliveryOperatorModel) throws Exception {
		if(shopTakeDeliveryOperatorModel.getSalespointId() == null) {
			throw new ApiException(PosApiErrorCode.CODE_9022.getCode(),PosApiErrorCode.CODE_9022.getMessage());
		}

		List<InvalidRfidModel> invalidRfidModelList = new ArrayList<>();
		InvalidRfidModel invalidRfidModel ;
		List<ErpWarehouseProducts> erpWarehouseProductsList = erpWarehouseProductsService.list(new LambdaQueryWrapper<ErpWarehouseProducts>().in(ErpWarehouseProducts::getRfid,requestBody.getRfids()));
		Map<String,Object> map = new HashMap<>();
		Map<Long,Object> mapCombin = new HashMap<>();
		List<ErpWarehouseProducts> warehouseProductsList ;
		ShopTakeDeliveryPos shopTakeDeliveryPos = shopTakeDeliveryPosService.getById(shopTakeDeliveryOperatorModel.getPosId());

		for(ErpWarehouseProducts erpWarehouseProducts:erpWarehouseProductsList){
			if((SalesPointTypeEnum.FRANCHISE.getCode().equals(shopTakeDeliveryOperatorModel.getSalesPointType())
					&& !WarehouseProductsStatusEnum.TO_SALE.getCode().equals(erpWarehouseProducts.getStatus()))
					//加盟店不做冻结替换，直营店做所以多了LOCKED、TO_OUT
					|| (SalesPointTypeEnum.OWNED_STORE.getCode().equals(shopTakeDeliveryOperatorModel.getSalesPointType())
					&& !WarehouseProductsStatusEnum.TO_SALE.getCode().equals(erpWarehouseProducts.getStatus())
					&& !WarehouseProductsStatusEnum.LOCKED.getCode().equals(erpWarehouseProducts.getStatus())
					&& !WarehouseProductsStatusEnum.TO_OUT.getCode().equals(erpWarehouseProducts.getStatus()))){

				if(WarehouseProductsStatusEnum.ASSEMBLED.getCode().equals(erpWarehouseProducts.getStatus())){
					ErpWarehouseProducts erpWarehouseProductsCombin = erpWarehouseProductsService.getSetRfidBySingelRfid(erpWarehouseProducts.getRfid());
					//加盟商卖冻结且不被下单的，直营卖待销售的
					if(SalesPointTypeEnum.OWNED_STORE.getCode().equals(shopTakeDeliveryOperatorModel.getSalesPointType()) && WarehouseProductsStatusEnum.LOCKED.getCode().equals(erpWarehouseProductsCombin.getStatus())){
						if(shopOrderWarehouseProductsService.checkWarehouseProducts(erpWarehouseProductsCombin.getId())){
							invalidRfidModel = new InvalidRfidModel(erpWarehouseProducts.getRfid(),erpWarehouseProducts.getStatus(),erpWarehouseProducts.getProductCode());
							invalidRfidModelList.add(invalidRfidModel);
						}
					}else if(!(SalesPointTypeEnum.FRANCHISE.getCode().equals(shopTakeDeliveryOperatorModel.getSalesPointType()) && WarehouseProductsStatusEnum.TO_SALE.getCode().equals(erpWarehouseProductsCombin.getStatus()))){
						invalidRfidModel = new InvalidRfidModel(erpWarehouseProducts.getRfid(),erpWarehouseProducts.getStatus(),erpWarehouseProducts.getProductCode());
						invalidRfidModelList.add(invalidRfidModel);
					}
					Object objCombin = mapCombin.get(erpWarehouseProductsCombin.getId());
					if(objCombin == null){
						warehouseProductsList = new ArrayList<>();
						warehouseProductsList.add(erpWarehouseProducts);
						mapCombin.put(erpWarehouseProductsCombin.getId(),warehouseProductsList);
					}else{
						warehouseProductsList = (List<ErpWarehouseProducts>) objCombin;
						warehouseProductsList.add(erpWarehouseProducts);
						mapCombin.put(erpWarehouseProductsCombin.getId(),warehouseProductsList);
					}
				}else{
					invalidRfidModel = new InvalidRfidModel(erpWarehouseProducts.getRfid(),erpWarehouseProducts.getStatus(),erpWarehouseProducts.getProductCode());
					invalidRfidModelList.add(invalidRfidModel);
				}
			}else if(WarehouseProductReplaceEnum.YES_REPLACE.getCode().equals(erpWarehouseProducts.getIsReplace())){
				//将该商品分组
				Object obj = map.get(erpWarehouseProducts.getProductId().toString() + "," + erpWarehouseProducts.getSkuStockId());
				if(obj == null){
					warehouseProductsList = new ArrayList<>();
					warehouseProductsList.add(erpWarehouseProducts);
					map.put(erpWarehouseProducts.getProductId().toString() + "," + erpWarehouseProducts.getSkuStockId(),warehouseProductsList);
				}else{
					warehouseProductsList = (List<ErpWarehouseProducts>) obj;
					warehouseProductsList.add(erpWarehouseProducts);
					map.put(erpWarehouseProducts.getProductId().toString() + "," + erpWarehouseProducts.getSkuStockId(),warehouseProductsList);
				}
			}else {
				invalidRfidModel = new InvalidRfidModel(erpWarehouseProducts.getRfid(),erpWarehouseProducts.getStatus(),erpWarehouseProducts.getProductCode());
				invalidRfidModelList.add(invalidRfidModel);
			}

			if(!erpWarehouseProducts.getWarehouseSubId().equals(shopTakeDeliveryOperatorModel.getWarehouseSubId())){
				throw new ApiException(PosApiErrorCode.CODE_9004.getCode(),PosApiErrorCode.CODE_9004.getMessage() + ": " + erpWarehouseProducts.getRfid());
			}

		}
		if(!mapCombin.isEmpty()){
			for (Map.Entry<Long, Object> entry : mapCombin.entrySet()) {
				warehouseProductsList = (List<ErpWarehouseProducts>) entry.getValue();
				Integer size = erpWarehouseProductsService.getCountBySetId(entry.getKey());
				if(size.equals(warehouseProductsList.size())){
					ErpWarehouseProducts erpWarehouseProducts = erpWarehouseProductsService.getById(entry.getKey());
					//将商品分组
					Object obj = map.get(erpWarehouseProducts.getProductId().toString() + "," + erpWarehouseProducts.getSkuStockId());
					if(obj == null){
						warehouseProductsList = new ArrayList<>();
						warehouseProductsList.add(erpWarehouseProducts);
						map.put(erpWarehouseProducts.getProductId().toString() + "," + erpWarehouseProducts.getSkuStockId(),warehouseProductsList);
					}else{
						warehouseProductsList = (List<ErpWarehouseProducts>) obj;
						warehouseProductsList.add(erpWarehouseProducts);
						map.put(erpWarehouseProducts.getProductId().toString() + "," + erpWarehouseProducts.getSkuStockId(),warehouseProductsList);
					}
				}else{
					for(ErpWarehouseProducts erpWarehouseProducts:warehouseProductsList){
						invalidRfidModel = new InvalidRfidModel(erpWarehouseProducts.getRfid(),erpWarehouseProducts.getStatus(),erpWarehouseProducts.getProductCode());
						invalidRfidModelList.add(invalidRfidModel);
					}
				}
			}
		}
		if(invalidRfidModelList.size()>0){
			responseBody.setInvalidRfidModelList(invalidRfidModelList);
			throw new ApiException(PosApiErrorCode.CODE_0010.getCode(),PosApiErrorCode.CODE_0010.getMessage());
		}

		ShopOrder order = new ShopOrder();
		order.setMemberUsername(requestBody.getMemberUsername());
		order.setSalespointId(shopTakeDeliveryOperatorModel.getSalespointId());
		order.setSalesPointType(shopTakeDeliveryOperatorModel.getSalesPointType());
		order.setWarehouseSubId(shopTakeDeliveryOperatorModel.getWarehouseSubId());
		Long memberId = null;
		ShopMemberLevel shopMemberLevel = null;
		Integer franchiseeType = -1;
		ShopMember shopMember = null;
		if(StringUtils.isNotEmpty(requestBody.getAreaCode()) && StringUtils.isNotEmpty(requestBody.getPhone())){
			shopMember = shopMemberService.login(requestBody.getPhone(),requestBody.getAreaCode());
			if(shopMember != null){
				memberId = shopMember.getId();
				order.setMemberId(shopMember.getId());
				order.setMemberUsername(shopMember.getUsername());
				order.setUserName(shopMember.getRealName());
				order.setIdCardNo(shopMember.getCardNumber());
				order.setCardType(shopMember.getCardType());
				//绑定分销商
				shopOrderService.setDistributorAndPromoter(order,memberId, shopMember.getBelongPromoterId());
				//绑定加盟商
				shopOrderService.setAlliance(order,memberId, shopMember.getBelongPromoterId());
				shopMemberLevel = shopMemberLevelService.getById(shopMember.getMemberLevelId());
				//
				if(shopMember.getFranchiseeId() != null){
					ShopFranchisee shopFranchisee = shopFranchiseeService.getById(shopMember.getFranchiseeId());
					if(DistributorStatus.APPROVED.getCode().equals(shopFranchisee.getAuditStatus())){
						if(CommonStatus.DISABLE.getCode().equals(shopFranchisee.getStatus())){
							throw new ApiException(PosApiErrorCode.CODE_9013.getCode(),PosApiErrorCode.CODE_9013.getMessage());
						}
						if(DeleteStatus.N.getCode().equals(shopFranchisee.getDeleteStatus())){
							franchiseeType = shopFranchisee.getType();
						}
					}
				}
			}
		}
		//判断该会员是否支持月结支付
		if(PayTypeEnum.MONTHLY.getCode().equals(requestBody.getPayType())){
			if(shopMember == null || CommonStatus.DISABLE.getCode().equals(shopMember.getIsMonthly())){
				throw new ApiException(PosApiErrorCode.CODE_9012.getCode(),PosApiErrorCode.CODE_9012.getMessage());
			}
		}
		List<ShopCartItem> shopCartItemList = new ArrayList<>();
		BigDecimal totalAmount = BigDecimal.ZERO;
		BigDecimal memberDiscountAmount = BigDecimal.ZERO;
		ShopCartItem shopCartItem;
		for (Map.Entry<String, Object> entry : map.entrySet()) {
			warehouseProductsList = (List<ErpWarehouseProducts>) entry.getValue();
			ShopProduct shopProduct = shopProductService.getById(warehouseProductsList.get(0).getProductId());
			ShopProductDetail shopProductDetail = shopProductDetailService.getByProductId(warehouseProductsList.get(0).getProductId(), shopTakeDeliveryOperatorModel.getWarehouseType());
			//如果商品未上架则返回
			if(!ProductPublishStatus.ON_SALE.getCode().equals(shopProductDetail.getStatus())){
				for(ErpWarehouseProducts erpWarehouseProducts:warehouseProductsList){
					if(ProductType.COMBINPRODUCT.getCode().equals(shopProduct.getProductType())){
						for(ErpWarehouseProducts warehouseProductsSingle:(List<ErpWarehouseProducts>)mapCombin.get(erpWarehouseProducts.getId())){
							invalidRfidModel = new InvalidRfidModel(warehouseProductsSingle.getRfid(),warehouseProductsSingle.getStatus(),warehouseProductsSingle.getProductCode());
							invalidRfidModelList.add(invalidRfidModel);
						}
					}else{
						invalidRfidModel = new InvalidRfidModel(erpWarehouseProducts.getRfid(),erpWarehouseProducts.getStatus(),erpWarehouseProducts.getProductCode());
						invalidRfidModelList.add(invalidRfidModel);
					}
				}
				responseBody.setInvalidRfidModelList(invalidRfidModelList);
				throw new ApiException(PosApiErrorCode.CODE_9003.getCode(),PosApiErrorCode.CODE_9003.getMessage());
			}

			shopCartItem = shopCartItemService.getShopCartItemBuyNow(warehouseProductsList.get(0).getSkuStockId(),
					warehouseProductsList.get(0).getProductId(),
					shopTakeDeliveryOperatorModel.getWarehouseType(),memberId, (long) warehouseProductsList.size(), ActivityType.COMMON.getCode(),null,franchiseeType);
			//商品价格为0时不可售
			if(shopCartItem.getPrice().compareTo(BigDecimal.ZERO) <= 0){
				for(ErpWarehouseProducts erpWarehouseProducts:warehouseProductsList){
					if(ProductType.COMBINPRODUCT.getCode().equals(shopProduct.getProductType())){
						for(ErpWarehouseProducts warehouseProductsSingle:(List<ErpWarehouseProducts>)mapCombin.get(erpWarehouseProducts.getId())){
							invalidRfidModel = new InvalidRfidModel(warehouseProductsSingle.getRfid(),warehouseProductsSingle.getStatus(),warehouseProductsSingle.getProductCode());
							invalidRfidModelList.add(invalidRfidModel);
						}
					}else{
						invalidRfidModel = new InvalidRfidModel(erpWarehouseProducts.getRfid(),erpWarehouseProducts.getStatus(),erpWarehouseProducts.getProductCode());
						invalidRfidModelList.add(invalidRfidModel);
					}
				}
				responseBody.setInvalidRfidModelList(invalidRfidModelList);
				throw new ApiException(PosApiErrorCode.CODE_9023.getCode(),PosApiErrorCode.CODE_9023.getMessage());
			}

			//加盟店需检查子仓库可用库存，直营店跟回线上销售库存
			Integer count;
			//套装
			if(WarehouseProductTypeEnum.COMBIN.getCode().equals(warehouseProductsList.get(0).getWarehouseProductType())){
				if (SalesPointTypeEnum.FRANCHISE.getCode().equals(shopTakeDeliveryOperatorModel.getSalesPointType())) {
					count = erpSubInventoryService.getAvailableStock(shopTakeDeliveryOperatorModel.getWarehouseSubId(),Long.parseLong(entry.getKey().substring(0,entry.getKey().length()-5)),warehouseProductsList.get(0).getSkuStockId());
				}else {
					count = erpInventoryService.getSaleStock(warehouseProductsList.get(0).getWarehouseId(),Long.parseLong(entry.getKey().substring(0,entry.getKey().length()-5)),warehouseProductsList.get(0).getSkuStockId());
				}
			} else {
				if (SalesPointTypeEnum.FRANCHISE.getCode().equals(shopTakeDeliveryOperatorModel.getSalesPointType())) {
					count = erpSubInventoryService.getAvailableStock(shopTakeDeliveryOperatorModel.getWarehouseSubId(),warehouseProductsList.get(0).getProductId(),warehouseProductsList.get(0).getSkuStockId());
				}else {
					count = erpInventoryService.getSaleStock(warehouseProductsList.get(0).getWarehouseId(),warehouseProductsList.get(0).getProductId(),warehouseProductsList.get(0).getSkuStockId());
				}
			}
			if(count < warehouseProductsList.size()){
				if(WarehouseProductTypeEnum.COMBIN.getCode().equals(warehouseProductsList.get(0).getWarehouseProductType())){
					invalidRfidModelList.add(new InvalidRfidModel(Long.parseLong(entry.getKey().substring(0,entry.getKey().length()-5)),count.longValue()));
				}else{
					for(ErpWarehouseProducts erpWarehouseProducts:warehouseProductsList){
						if(!(WarehouseProductsStatusEnum.LOCKED.getCode().equals(erpWarehouseProducts.getStatus())
								&& !shopOrderWarehouseProductsService.checkWarehouseProducts(erpWarehouseProducts.getId())
								&& WarehouseProductTypeEnum.COMMON.getCode().equals(erpWarehouseProducts.getWarehouseProductType()))){
							invalidRfidModel = new InvalidRfidModel(erpWarehouseProducts.getRfid(),erpWarehouseProducts.getStatus(),count.longValue());
							invalidRfidModelList.add(invalidRfidModel);
						}
					}
				}
			}

			shopCartItem.setErpWarehouseProductsList(warehouseProductsList);
			shopCartItemList.add(shopCartItem);
			totalAmount = totalAmount.add(shopCartItem.getPrice().multiply(new BigDecimal(shopCartItem.getQuantity())));
		}
		if(invalidRfidModelList.size()>0){
			responseBody.setInvalidRfidModelList(invalidRfidModelList);
			throw new ApiException(PosApiErrorCode.CODE_9006.getCode(),PosApiErrorCode.CODE_9006.getMessage());
		}
		if(shopMemberLevel != null && franchiseeType == -1){
			memberDiscountAmount = totalAmount.multiply(shopMemberLevel.getDiscountRate().multiply(new BigDecimal("0.01"))).setScale(2, RoundingMode.HALF_UP);
		}
		if(totalAmount.subtract(memberDiscountAmount).compareTo(requestBody.getPayAmount()) != 0){
			throw new ApiException(PosApiErrorCode.CODE_9005.getCode(),PosApiErrorCode.CODE_9005.getMessage());
		}
		order.setMopPrice(requestBody.getMopPrice());
		order.setHkdPrice(requestBody.getHkdPrice());
		order.setMemberDiscountAmount(memberDiscountAmount);
		order.setPayAmount(requestBody.getPayAmount());
		order.setPayType(requestBody.getPayType());
		order.setTotalAmount(totalAmount);
		if (shopMember != null) {
			ShopDistributor offlineShopDistributor = shopDistributorService.getByEffectiveMemberId(shopMember.getId());
			ShopPromoter promoter = shopPromoterService.getValidPromoter(shopMember.getId());
			if(offlineShopDistributor==null && promoter == null) {
				order.setGainIntegration(this.calculateGainIntegration(order,shopMemberLevel));
			}
		}
		BigDecimal zero = BigDecimal.ZERO;
		order.setFreightAmount(zero);
		order.setCouponAmount(zero);
		order.setShippingCouponAmount(zero);
		order.setIntegration(0L);
		order.setIntegrationAmount(zero);
		//订单编号
		order.setOrderSn(DateFormatUtils.format(new Date(), "yyyyMMddHHmmss") + RandomStringUtils.randomNumeric(3));
		order.setCreateTime(new Date());
		//添加售后默认值
		order.setIsAfterSaleServiceProcessing(0);
		//添加佣金结算状态默认值
		order.setSettlementStatus(OrderSettlementStatusEnum.WAITING_SETTLE.getCode());
		order.setWarehouseType(shopTakeDeliveryOperatorModel.getWarehouseType());
		order.setSourceType(SourceTypeEnum.OFFLINE.getCode());
		order.setStatus(OrderStatusEnum.PENDING_PAYMENT.getCode());
		order.setOrderType(OrderTypeEnum.COMMON.getCode());
		order.setConfirmStatus(ConfirmStatusEnum.N.getCode());
		order.setDeleteStatus(DeleteStatus.N.getCode());
		order.setReceiptPic(requestBody.getPicUrl());
		order.setActualReceivedAmount(requestBody.getPayAmount());
		order.setWarehouseId(shopTakeDeliveryPos.getWarehouseId());
		order.setOperatorId(shopTakeDeliveryOperatorModel.getId());
		order.setPosId(shopTakeDeliveryOperatorModel.getPosId());
		order.setIsDailySettlement(DailySettlementStatusEnum.N.getCode());
		order.setNote(requestBody.getNote());
		order.setIsPayAtTheStore(IsPayAtTheStoreEnum.N.getCode());
		//保存订单
		shopOrderService.saveOrderByPos(order,shopCartItemList);
		return order;
	}

	private long calculateGainIntegration(ShopOrder order,ShopMemberLevel shopMemberLevel) {
		if(shopMemberLevel == null){
			return 0L;
		}
		BigDecimal levelDiscountRate;
		if (shopMemberLevel.getReturnTimes() != null) {
			levelDiscountRate = shopMemberLevel.getReturnTimes();
		} else {
			levelDiscountRate = BigDecimal.ONE;
		}
		BigDecimal gainIntegration = order.getPayAmount().multiply(levelDiscountRate);
		gainIntegration = new BigDecimal(CommonUtils.calculateGainIntegration(gainIntegration, sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.ORDER_CHANGE_INTEGRATION)));
		return gainIntegration.longValue();
	}

	public void createStockOut(ShopOrder order,PlaceOrderByPosRequestBody requestBody, Integer salePointType) throws Exception {
		SysUser sysUser = sysUserService.selectUserByUserName("admin");
		Date now = new Date();
		StockOutModel stockOutModel = new StockOutModel();
		stockOutModel.setCreator(sysUser.getId());
		stockOutModel.setCreateTime(now);
		stockOutModel.setStatus(StockOutStatusEnum.CAREATED.getCode());//创建
		stockOutModel.setStockOutType(StockOutTypeEnum.OFFLINE_SALES.getCode());//销售类型
		stockOutModel.setWarehouseId(order.getWarehouseId());
		stockOutModel.setWarehouseSubId(order.getWarehouseSubId());
		stockOutModel.setWarehouseSubId(order.getWarehouseSubId());
		stockOutModel.setDeliveryOutBillNumber(order.getOrderSn());
		List<StockOutDetailModel> stockOutDetailModelList = new ArrayList<>();
		StockOutDetailModel stockOutDetailModel;
		List<ShopOrderItem> orderItemList = shopOrderItemService.getOrderItemListByOrderId(order.getId());
		for(ShopOrderItem shopOrderItem:orderItemList){
			stockOutDetailModel = new StockOutDetailModel();
			stockOutDetailModel.setProductId(shopOrderItem.getProductId());
			stockOutDetailModel.setProductName(shopOrderItem.getProductName());
			stockOutDetailModel.setSkuStockId(shopOrderItem.getProductSkuId());
			stockOutDetailModel.setSpData(shopOrderItem.getProductAttr());
			stockOutDetailModel.setOutQty(shopOrderItem.getProductQuantity().intValue());
			stockOutDetailModel.setUnitId(shopOrderItem.getErpUnitId());
			stockOutDetailModel.setLockQty(shopOrderItem.getProductQuantity().intValue());
			stockOutDetailModelList.add(stockOutDetailModel);
		}
		stockOutModel.setStockOutDetailList(stockOutDetailModelList);
		stockOutModel.setDetailListJson(JSONObject.toJSONString(stockOutDetailModelList));
		ErpStockOut erpStockOut = erpStockOutService.createStockOut(stockOutModel);
		stockOutModel.setApprover(sysUser.getId());
		stockOutModel.setStatus(ErpStockOutStatusEnum.APPROVED.getCode());//已批准
		stockOutModel.setId(erpStockOut.getId());
		//将出仓单改成审批通过
		erpStockOutService.approveStockOut(stockOutModel, salePointType);
		//调用pos机的出仓接口
		StockOutDoStockOutRequestBody stockOutDoStockOutRequestBody = new StockOutDoStockOutRequestBody();
		stockOutDoStockOutRequestBody.setStockOutId(erpStockOut.getId());
		stockOutDoStockOutRequestBody.setRfidList(requestBody.getRfids());
		StockOutDoStockOutResponseBody responseBody2 = posStockOutTools.doStockOut(stockOutDoStockOutRequestBody, salePointType);
		// 如果有不匹配的RFID记录则返回5002响应码，表示上送的RFID列表中有不匹配的RFID
		if (!CollectionUtils.isEmpty(responseBody2.getInvalidRfidModelList())) {
			throw new Exception();
		}
	}

	public void updateOrder(ShopOrder order){
		order.setSignStatus(OrderSignStatusEnum.FINISH.getCode());
		Date now = new Date();
		order.setReceiveTime(now);
		order.setModifyTime(now);
		order.setCompleteTime(now);
		order.setStatus(OrderStatusEnum.SUCCESS.getCode());
		order.setConfirmStatus(ConfirmStatusEnum.Y.getCode());
		shopOrderService.updateById(order);
		// 添加积分
		shopIntegrationChangeHistoryService.shopRebate(order);

		//发送通知
		messageTools.sendOrderMessage(order, MessageTypeEnum.ORDER_COMPLETE.getCode());
	}


	/**
	 * 获取销售记录
	 */
	public void handleOrderListByPos(GetOrderListByPosResponseBody responseBody, GetOrderListByPosRequestBody requestBody, HttpServletRequest request) throws Exception {
		// 1. 检查用户是否登录
		ShopTakeDeliveryOperatorModel operatorModel = super.getLoginUser(request);
		//2. 校验数据是否正确
//		this.checkOrderListByPos(requestBody);
		//3. 处理返回数据
		this.setGetOrderListByPosResponseBody(responseBody,requestBody, operatorModel);
	}


	public void setGetOrderListByPosResponseBody(GetOrderListByPosResponseBody responseBody, GetOrderListByPosRequestBody requestBody, ShopTakeDeliveryOperatorModel operatorModel) throws Exception {

		ShopOrderModel shopOrderForm = new ShopOrderModel();
		shopOrderForm.setOrderSn(requestBody.getOrderSn());
		shopOrderForm.setSalesPointId(operatorModel.getSalespointId());
		if(requestBody.getPayType() != null){
			shopOrderForm.setPayType(requestBody.getPayType());
		}
		shopOrderForm.setSourceType(SourceTypeEnum.OFFLINE.getCode());
		if(StringUtils.isNotEmpty(requestBody.getSaleDate())){
			shopOrderForm.setBeginTime(DateUtils.parseDate(requestBody.getSaleDate(),"yyyy-MM-dd"));
			shopOrderForm.setEndTime(DateUtils.parseDate(requestBody.getSaleDate(),"yyyy-MM-dd"));
		}
		TableDataInfo tableDataInfo = this.shopOrderService
				.getModelListByPos(shopOrderForm,
						requestBody.getPageSize(),
						requestBody.getCurrentPage());
		responseBody.setTotal(tableDataInfo.getTotal());
		List<ShopOrderModel> shopOrderModelList = (List<ShopOrderModel>) tableDataInfo.getRows();
		List<PosOrderListModel> models = new ArrayList<>();
		PosOrderListModel model;
//		String currency = PosCommonUtil.getCurrency(shopTakeDeliveryOperatorModel.getWarehouseType());
		for(ShopOrderModel shopOrderModel:shopOrderModelList){
			model = new PosOrderListModel();
			model.setOrderSn(shopOrderModel.getOrderSn());
			model.setSaleTime(DateFormatUtils.format(shopOrderModel.getCreateTime(),"yyyy-MM-dd HH:mm:ss"));
			model.setProductCount(shopOrderModel.getProductCount());
			model.setTotalAmount(shopOrderModel.getTotalAmount());
			model.setPayAmount(shopOrderModel.getPayAmount());
			model.setMopPrice(shopOrderModel.getMopPrice());
			model.setHkdPrice(shopOrderModel.getHkdPrice());
			model.setCurrency(platformCurrency);
			models.add(model);
		}
		responseBody.setPosOrderListModelList(models);
	}

	/**
	 * 获取销售详情
	 */
	public void handleOrderDetailByPos(GetOrderDetailByPosResponseBody responseBody, GetOrderDetailByPosRequestBody requestBody, HttpServletRequest request) {
		// 1. 检查用户是否登录
		super.getLoginUser(request);
		//2. 校验数据是否正确
		this.checkOrderDetailByPos(requestBody);
		//3. 处理返回数据
		this.setGetOrderDetailByPosResponseBody(responseBody,requestBody);
	}

	public void checkOrderDetailByPos(GetOrderDetailByPosRequestBody requestBody) {
		if(StringUtils.isEmpty(requestBody.getOrderSn())){
			throw new ApiException(PosApiErrorCode.CODE_9007.getCode(),PosApiErrorCode.CODE_9007.getMessage());
		}
	}

	public void setGetOrderDetailByPosResponseBody(GetOrderDetailByPosResponseBody responseBody, GetOrderDetailByPosRequestBody requestBody){
		ShopOrder shopOrder = shopOrderService.getByOrderSn(requestBody.getOrderSn());
		if(shopOrder == null){
			throw new ApiException(PosApiErrorCode.CODE_9008.getCode(),PosApiErrorCode.CODE_9008.getMessage());
		}
//		String currency = PosCommonUtil.getCurrency(shopTakeDeliveryOperatorModel.getWarehouseType());
		responseBody.setOrderSn(shopOrder.getOrderSn());
		responseBody.setSaleTime(DateFormatUtils.format(shopOrder.getCreateTime(),"yyyy-MM-dd HH:mm:ss"));
		responseBody.setPayType(shopOrder.getPayType());
		responseBody.setTotalAmount(shopOrder.getTotalAmount());
		responseBody.setPayAmount(shopOrder.getPayAmount());
		responseBody.setIntegrationAmount(shopOrder.getIntegrationAmount());
		responseBody.setCouponAmount(shopOrder.getCouponAmount());
		responseBody.setMemberDiscountAmount(shopOrder.getMemberDiscountAmount());
		responseBody.setMopPrice(shopOrder.getMopPrice());
		responseBody.setHkdPrice(shopOrder.getHkdPrice());
		responseBody.setCurrency(platformCurrency);
		Map<String,Object> map = this.getPosOrderItemListModelByOrderId(shopOrder.getId());
		responseBody.setPosOrderItemListModelList((List<PosOrderItemListModel>) map.get("posOrderItemListModelList"));
		responseBody.setProductCount((Long) map.get("productCount"));
		if(shopOrder.getOperatorId() != null){
			ShopTakeDeliveryOperator shopTakeDeliveryOperator = shopTakeDeliveryOperatorService.getById(shopOrder.getOperatorId());
			if(shopTakeDeliveryOperator!=null){
				responseBody.setOperatorName(shopTakeDeliveryOperator.getOperatorName());
			}
		}
		if(shopOrder.getPosId() != null){
			ShopTakeDeliveryPos shopTakeDeliveryPos = shopTakeDeliveryPosService.getById(shopOrder.getPosId());
			if(shopTakeDeliveryPos!=null){
				responseBody.setTerminalNumber(shopTakeDeliveryPos.getTerminalNumber());
			}
		}
	}

	public List<PosOrderRfidModel> getPosOrderRfidModelList(ShopOrderItem shopOrderItem){
		List<ErpWarehouseProducts> erpWarehouseProductsList = erpWarehouseProductsService.getListByOrderItemId(shopOrderItem.getOrderId(),shopOrderItem.getId());
		List<PosOrderRfidModel> posOrderRfidModelList = new ArrayList<>();
		PosOrderRfidModel posOrderRfidModel;
		for(ErpWarehouseProducts erpWarehouseProducts:erpWarehouseProductsList){
			posOrderRfidModel = new PosOrderRfidModel();
			posOrderRfidModel.setRfid(erpWarehouseProducts.getRfid());
			posOrderRfidModel.setProductSn(erpWarehouseProducts.getProductCode());
			posOrderRfidModel.setStockInTime(DateFormatUtils.format(erpWarehouseProducts.getStockInTime(),"yyyy-MM-dd HH:mm:ss"));
			posOrderRfidModel.setItemNo(erpWarehouseProducts.getItemNo());
			posOrderRfidModelList.add(posOrderRfidModel);
		}
		return posOrderRfidModelList;
	}

	/**
	 * 销售日结
	 */
	@Transactional(rollbackFor=RuntimeException.class)
	public void handleDailySettlement(DailySettlementRequestBody requestBody, HttpServletRequest request) {
		try{
			// 1. 检查用户是否登录
			ShopTakeDeliveryOperatorModel operatorModel = super.getLoginUser(request);
			//2. 执行日结
			this.dailySettlement(operatorModel);
		}catch (ApiException e){
			throw new ApiException(e.getCode(),e.getMessage());
		}catch (Exception e){
			logger.error(ExceptionUtils.getStackTrace(e));
			throw new RuntimeException("回滚事务");
		}

	}

	@Transactional(rollbackFor = Exception.class)
	public void dailySettlement(ShopTakeDeliveryOperatorModel operatorModel){

		if (!ShopTakeDeliveryPosTypeEnum.SALES_POINT.getCode().equals(operatorModel.getPosType())) {
			throw new RuntimeException("只有销售点的POS机(用户)才能做日结");
		}

		Date now = new Date();
		ShopTakeDeliveryPos shopTakeDeliveryPos = shopTakeDeliveryPosService.getById(operatorModel.getPosId());
		Date dailySettlementTime;
		dailySettlementTime = shopTakeDeliveryPos.getDailySettlementTime();
		if(dailySettlementTime != null && DateUtils.truncate(now, Calendar.DATE).compareTo(dailySettlementTime) == -1){
			throw new ApiException(PosApiErrorCode.CODE_9009.getCode(),PosApiErrorCode.CODE_9009.getMessage());
		}

		Integer statusN = DailySettlementStatusEnum.N.getCode();
		List<ShopOrder> shopOrderList = new ArrayList<>();

		//线下销售订单
		shopOrderList.addAll(shopOrderService.getListByPosId(shopTakeDeliveryPos.getId(), statusN, SaleSettleTypeEnum.OFFLINE.getCode()));
		//线下支付订单
		shopOrderList.addAll(shopOrderService.getListByPosId(shopTakeDeliveryPos.getId(), statusN, SaleSettleTypeEnum.CASH.getCode()));
		shopTakeDeliveryPos.setDailySettlementTime(now);
		shopTakeDeliveryPos.setDailySettlementCashTime(now);

		//更新订单
		if(shopOrderList.size()>0){
			//将订单全部日结
			for(ShopOrder shopOrder : shopOrderList){
				shopOrder.setIsDailySettlement(DailySettlementStatusEnum.Y.getCode());
				shopOrder.setDailySettlementTime(now);
			}
			shopOrderService.updateBatchById(shopOrderList);
		}
		
		//最后更新pos机
		shopTakeDeliveryPosService.updateById(shopTakeDeliveryPos);
		//执行日结统计任务
		offlineDailySettleHandler.settle(0, operatorModel.getSalespointId());
	}

//	public void settleOrder(List<ShopOrder> shopOrderList){
//
//		if(shopOrderList != null && shopOrderList.size()>0){
//			shopOrderService.updateBatchById(shopOrderList);
//		}
//	}

	/**
	 * 获取销售日结详细
	 */
	public void handleDailySettlementDetail(GetDailySettlementDetailResponseBody responseBody, GetDailySettlementDetailRequestBody requestBody, HttpServletRequest request) throws Exception {
		// 1. 检查用户是否登录
		ShopTakeDeliveryOperatorModel operatorModel = super.getLoginUser(request);
		//2. 校验数据是否正确
		this.checkDailySettlementDetail(requestBody);
		//3. 处理返回数据
		this.setGetDailySettlementDetailResponseBody(responseBody,requestBody, operatorModel);
	}

	public void checkDailySettlementDetail(GetDailySettlementDetailRequestBody requestBody) {
		if(StringUtils.isEmpty(requestBody.getSettleDate())){
			throw new ApiException(PosApiErrorCode.CODE_9010.getCode(),PosApiErrorCode.CODE_9010.getMessage());
		}
	}

	public void setGetDailySettlementDetailResponseBody(GetDailySettlementDetailResponseBody responseBody, GetDailySettlementDetailRequestBody requestBody, ShopTakeDeliveryOperatorModel operatorModel) throws Exception {
		List<ShopOrder> shopOrderList = shopOrderService.getListBySettleDate(requestBody.getSettleDate(), operatorModel.getSalespointId(),SaleSettleTypeEnum.OFFLINE.getCode());
		shopOrderList.addAll(shopOrderService.getListBySettleDate(requestBody.getSettleDate(), operatorModel.getSalespointId(),SaleSettleTypeEnum.CASH.getCode()));
		BigDecimal totalAmount = BigDecimal.ZERO;
		BigDecimal payAmount = BigDecimal.ZERO;
		List<PosOrderItemListModel> posOrderItemListModelList = new ArrayList<>();
		List<PosPayTypeSettlementModel> posPayTypeSettlementModelList = this.initPosPayTypeSettlementModelList();
		for(ShopOrder shopOrder:shopOrderList){

			if (ShopTakeDeliveryPosTypeEnum.SALES_POINT.getCode().equals(operatorModel.getPosType())
					&& operatorModel.getSalespointId() != null
					&& !operatorModel.getSalespointId().equals(shopOrder.getSalespointId())) {
				continue; //销售点的POS机，只能查该销售点的交易信息
			}
//			if(!SaleSettleTypeEnum.CASH.getCode().equals(requestBody.getSettleType())){
				totalAmount = totalAmount.add(shopOrder.getTotalAmount());
				payAmount = payAmount.add(shopOrder.getPayAmount());
//			}
			for(PosPayTypeSettlementModel payTypeSettlementModel:posPayTypeSettlementModelList){
				if(payTypeSettlementModel.getPayType().equals(shopOrder.getPayType())){
					payTypeSettlementModel.setTotalCount(payTypeSettlementModel.getTotalCount()+1);
					payTypeSettlementModel.setTotalAmount(payTypeSettlementModel.getTotalAmount().add(shopOrder.getPayAmount()));
//					if(PayTypeEnum.CASH.getCode().equals(shopOrder.getPayType())){
						payTypeSettlementModel.setTotalAmountMop(payTypeSettlementModel.getTotalAmountMop().add(shopOrder.getMopPrice() == null ? BigDecimal.ZERO:shopOrder.getMopPrice()));
						payTypeSettlementModel.setTotalAmountHkd(payTypeSettlementModel.getTotalAmountHkd().add(shopOrder.getHkdPrice() == null ? BigDecimal.ZERO:shopOrder.getHkdPrice()));
//					}
//					if(SaleSettleTypeEnum.CASH.getCode().equals(requestBody.getSettleType())){
//						totalAmount = totalAmount.add(shopOrder.getTotalAmount());
//						payAmount = payAmount.add(shopOrder.getPayAmount());
//					}
				}
			}
			posOrderItemListModelList.addAll((List<PosOrderItemListModel>)this.getPosOrderItemListModelByOrderId(shopOrder.getId()).get("posOrderItemListModelList"));
		}
		responseBody.setPosPayTypeSettlementModelList(posPayTypeSettlementModelList);
		responseBody.setTotalAmount(totalAmount);
		responseBody.setPayAmount(payAmount);
//		responseBody.setCurrency(PosCommonUtil.getCurrency(shopTakeDeliveryOperatorModel.getWarehouseType()));
		responseBody.setCurrency(platformCurrency);
		responseBody.setTerminalNumber(operatorModel.getTerminalNumber());
		responseBody.setOperatorName(shopTakeDeliveryOperatorService.getById(operatorModel.getId()).getOperatorName());
		responseBody.setPosOrderItemListModelList(posOrderItemListModelList);
		ShopTakeDeliveryPos shopTakeDeliveryPos = shopTakeDeliveryPosService.getById(operatorModel.getPosId());
//		responseBody.setSettleDate(DateFormatUtils.format(shopTakeDeliveryPos.getDailySettlementTime(),"yyyy-MM-dd HH:mm:ss"));
		responseBody.setSettleDate(requestBody.getSettleDate());
		Date time = DateUtils.parseDate(requestBody.getSettleDate(),"yyyy-MM-dd");
		Date dailySettlementTime = shopTakeDeliveryPos.getDailySettlementTime();
		if(time.compareTo(dailySettlementTime) == -1){
			responseBody.setIsDailySettlement(DailySettlementStatusEnum.Y.getCode());
		}else{
			responseBody.setIsDailySettlement(DailySettlementStatusEnum.N.getCode());
		}
	}

	public List<PosPayTypeSettlementModel> initPosPayTypeSettlementModelList(){
		List<PosPayTypeSettlementModel> posPayTypeSettlementModelList = new ArrayList<>();
		PosPayTypeSettlementModel model ;
		for(PayTypeEnum payTypeEnum:PayTypeEnum.values()){
			model = new PosPayTypeSettlementModel();
			model.setPayType(payTypeEnum.getCode());
			model.setPayTypeName(payTypeEnum.getName());
			model.setTotalAmount(BigDecimal.ZERO);
			model.setTotalAmountMop(BigDecimal.ZERO);
			model.setTotalAmountHkd(BigDecimal.ZERO);
			model.setTotalCount(0L);
			posPayTypeSettlementModelList.add(model);
		}
		return posPayTypeSettlementModelList;
	}

	public Map<String,Object> getPosOrderItemListModelByOrderId(Long orderId){
		Map<String,Object> map = new HashMap<>();
		List<ShopOrderItem> shopOrderItemList = shopOrderItemService.getOrderItemListByOrderId(orderId);
		List<PosOrderItemListModel> posOrderItemListModelList = new ArrayList<>();
		PosOrderItemListModel model ;
		long productCount = 0L;
		for(ShopOrderItem shopOrderItem:shopOrderItemList){
			model = new PosOrderItemListModel();
			model.setId(shopOrderItem.getProductId());
			model.setName(shopOrderItem.getProductName());
			model.setSku(PosCommonUtil.getSpecStringBySpData(shopOrderItem.getProductAttr()));
			model.setPrice(shopOrderItem.getProductPrice());
//			model.setCurrency(PosCommonUtil.getCurrency(shopOrderItem.getWarehouseType()));
			model.setCurrency(platformCurrency);
			model.setLogo(CommonUtils.getFullPath(shopOrderItem.getProductPic()));
			model.setProductType(shopOrderItem.getProductType());
			model.setPosOrderRfidModelList(this.getPosOrderRfidModelList(shopOrderItem));
			model.setProductQuantity(shopOrderItem.getProductQuantity());
			if(ProductType.COMBINPRODUCT.getCode().equals(shopOrderItem.getProductType())){
				model.setPosCombinRfidModelList(this.setCombinItemList(shopOrderItem));
			}
			posOrderItemListModelList.add(model);
			productCount = productCount + shopOrderItem.getProductQuantity();
		}
		map.put("posOrderItemListModelList",posOrderItemListModelList);
		map.put("productCount",productCount);
		return map;
	}

	public List<PosCombinRfidModel> setCombinItemList(ShopOrderItem shopOrderItem){
		List<PosCombinRfidModel> combinRfidModelList = new ArrayList<>();
		List<ErpWarehouseProducts> erpWarehouseProductsList = erpWarehouseProductsService.getListByOrderItemId(shopOrderItem.getOrderId(),shopOrderItem.getId());
		for(ErpWarehouseProducts erpWarehouseProducts : erpWarehouseProductsList){
			PosCombinRfidModel posCombinRfidModel = new PosCombinRfidModel();
			posCombinRfidModel.setWarehouseProductId(erpWarehouseProducts.getId());
			posCombinRfidModel.setSingleItemList(this.setSingleItem(erpWarehouseProducts));
			combinRfidModelList.add(posCombinRfidModel);
		}
		return combinRfidModelList;
	}

	public List<PosCombinRfidModel> setCombinItemList(List<ErpWarehouseProducts> erpWarehouseProductsList){
		List<PosCombinRfidModel> combinRfidModelList = new ArrayList<>();
		for(ErpWarehouseProducts erpWarehouseProducts : erpWarehouseProductsList){
			PosCombinRfidModel posCombinRfidModel = new PosCombinRfidModel();
			posCombinRfidModel.setWarehouseProductId(erpWarehouseProducts.getId());
			posCombinRfidModel.setSingleItemList(this.setSingleItem(erpWarehouseProducts));
			combinRfidModelList.add(posCombinRfidModel);
		}
		return combinRfidModelList;
	}

	public List<PosOrderItemListModel> setSingleItem(ErpWarehouseProducts erpWarehouseProducts){
		List<PosOrderItemListModel> posOrderItemListModelList = new ArrayList<>();
		List<ErpWarehouseProducts> warehouseProductsList ;
		Map<String,Object> map = this.productClassify(erpWarehouseProducts);
//		ShopProduct shopProductMain = shopProductService.getById(erpWarehouseProducts.getProductId());
		for (Map.Entry<String, Object> entry : map.entrySet()) {
			warehouseProductsList = (List<ErpWarehouseProducts>) entry.getValue();
			PosOrderItemListModel posOrderItemListModel = new PosOrderItemListModel();
			ShopProduct shopProduct = shopProductService.getById(warehouseProductsList.get(0).getProductId());
			ShopProductCombin shopProductCombin = shopProductCombinService.getOneBySingleDetail(erpWarehouseProducts.getProductId(),shopProduct.getId(),warehouseProductsList.get(0).getSkuStockId());
			posOrderItemListModel.setId(shopProduct.getId());
			posOrderItemListModel.setName(shopProduct.getName());
			posOrderItemListModel.setCombinStock(shopProductCombin.getProductCombinStock());
			if(warehouseProductsList.get(0).getSkuStockId() != null){
				ShopSkuStock shopSkuStock = shopSkuStockService.getById(warehouseProductsList.get(0).getSkuStockId());
				posOrderItemListModel.setSku(PosCommonUtil.getSpecStringBySpData(shopSkuStock.getSpData()));
				posOrderItemListModel.setSpecId(shopSkuStock.getId());
				if(StringUtils.isNotEmpty(shopSkuStock.getPic())){
					posOrderItemListModel.setLogo(CommonUtils.getFullPath(shopSkuStock.getPic()));
				}else{
					posOrderItemListModel.setLogo(CommonUtils.getFullPath(shopProduct.getPic()));
				}
			}else{
				posOrderItemListModel.setLogo(CommonUtils.getFullPath(shopProduct.getPic()));
			}
			posOrderItemListModel.setPosOrderRfidModelList(this.setRfidList(warehouseProductsList));
			posOrderItemListModelList.add(posOrderItemListModel);
		}
		return posOrderItemListModelList;
	}

	public List<PosOrderRfidModel> setRfidList(List<ErpWarehouseProducts> erpWarehouseProductsList){
		List<PosOrderRfidModel> posOrderRfidModelList = new ArrayList<>();
		for(ErpWarehouseProducts erpWarehouseProductsSingle:erpWarehouseProductsList){
			PosOrderRfidModel posOrderRfidModel = new PosOrderRfidModel();
			posOrderRfidModel.setRfid(erpWarehouseProductsSingle.getRfid());
			posOrderRfidModel.setProductSn(erpWarehouseProductsSingle.getProductCode());
			posOrderRfidModel.setStockInTime(DateFormatUtils.format(erpWarehouseProductsSingle.getStockInTime(),"yyyy-MM-dd HH:mm:ss"));
			posOrderRfidModelList.add(posOrderRfidModel);
		}
		return posOrderRfidModelList;
	}

	/**
	 * 给套装商品的单品通过商品ID和规格ID归类
	 */
	public Map<String,Object> productClassify(ErpWarehouseProducts erpWarehouseProductsCombin){
		List<ErpWarehouseProducts> erpWarehouseProductsList = erpWarehouseProductsService.getListBySetId(erpWarehouseProductsCombin.getId());
		Map<String,Object> map = new HashMap<>();
		List<ErpWarehouseProducts> warehouseProductsList;
		for(ErpWarehouseProducts erpWarehouseProducts:erpWarehouseProductsList){
			//将该商品改为已销售状态
			Object obj = map.get(erpWarehouseProducts.getProductId().toString() + "," + erpWarehouseProducts.getSkuStockId());
			if(obj == null){
				warehouseProductsList = new ArrayList<>();
				warehouseProductsList.add(erpWarehouseProducts);
				map.put(erpWarehouseProducts.getProductId().toString() + "," + erpWarehouseProducts.getSkuStockId(),warehouseProductsList);
			}else{
				warehouseProductsList = (List<ErpWarehouseProducts>) obj;
				warehouseProductsList.add(erpWarehouseProducts);
				map.put(erpWarehouseProducts.getProductId().toString() + "," + erpWarehouseProducts.getSkuStockId(),warehouseProductsList);
			}
		}
		return map;
	}

//	public static void main (String[] args) {
//		 Long aa = 8L;
//		Long dd = 8L;
//		System.out.println(aa.equals(dd));
//
//		Integer ee = new Integer(8);
//		Integer rr = new Integer(8);
//		System.out.println(ee.equals(rr));
//	}
}
