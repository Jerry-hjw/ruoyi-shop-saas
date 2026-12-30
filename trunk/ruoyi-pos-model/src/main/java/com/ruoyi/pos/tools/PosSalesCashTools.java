package com.ruoyi.pos.tools;

import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.core.domain.model.ShopTakeDeliveryOperatorModel;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.CommonStatus;
import com.ruoyi.model.exception.ApiException;
import com.ruoyi.model.exception.PosApiErrorCode;
import com.ruoyi.pos.model.PosOrderItemListModel;
import com.ruoyi.pos.model.PosOrderListModel;
import com.ruoyi.pos.model.request.GetOrderCashDetailByPosRequestBody;
import com.ruoyi.pos.model.request.GetOrderCashListByPosRequestBody;
import com.ruoyi.pos.model.request.PayByPosRequestBody;
import com.ruoyi.pos.model.response.GetOrderCashDetailByPosResponseBody;
import com.ruoyi.pos.model.response.GetOrderCashListByPosResponseBody;
import com.ruoyi.shop.common.enums.*;
import com.ruoyi.shop.domain.ShopMember;
import com.ruoyi.shop.domain.ShopOrder;
import com.ruoyi.shop.domain.ShopTakeDeliveryOperator;
import com.ruoyi.shop.domain.ShopTakeDeliveryPos;
import com.ruoyi.shop.handler.PayBackendHandler;
import com.ruoyi.shop.model.ShopOrderModel;
import com.ruoyi.shop.service.IShopMemberService;
import com.ruoyi.shop.service.IShopOrderService;
import com.ruoyi.shop.service.IShopTakeDeliveryOperatorService;
import com.ruoyi.shop.service.IShopTakeDeliveryPosService;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @author
 */
@Component
public class PosSalesCashTools extends PosSalesTools {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

//    private static final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

//    @Autowired
//	private IErpWarehouseService erpWarehouseService;
//	@Autowired
//	private IErpWarehouseProductsService erpWarehouseProductsService;
//	@Autowired
//	private IShopProductService shopProductService;
//	@Autowired
//	private IShopSkuStockService shopSkuStockService;
	@Autowired
	private IShopOrderService shopOrderService;
	@Autowired
	private IShopMemberService shopMemberService;
//	@Autowired
//	private IShopDistributorService shopDistributorService;
//	@Autowired
//	private IShopCartItemService shopCartItemService;
//	@Autowired
//	private IShopMemberLevelService shopMemberLevelService;
//	@Autowired
//	private ISysConfigService sysConfigService;
	@Autowired
	private IShopTakeDeliveryPosService shopTakeDeliveryPosService;
//	@Autowired
//	private PlaceOrderHandler placeOrderHandler;
	@Autowired
	private PayBackendHandler payBackendHandler;
//	@Autowired
//	private IErpStockOutService erpStockOutService;
//	@Autowired
//	private IShopOrderItemService shopOrderItemService;
//	@Autowired
//	private IShopIntegrationChangeHistoryService shopIntegrationChangeHistoryService;
//	@Autowired
//	private ISysUserService sysUserService;
	@Autowired
	private IShopTakeDeliveryOperatorService shopTakeDeliveryOperatorService;
//	@Autowired
//	private IShopProductCombinService shopProductCombinService;
//	@Autowired
//	private PosStockOutTools posStockOutTools;
//	@Autowired
//	private IShopOrderWarehouseProductsService shopOrderWarehouseProductsService;
//	@Autowired
//	private IErpInventoryService erpInventoryService;
//	@Autowired
//	private TakeDeliveryHandler takeDeliveryHandler;
	@Value("${common.platformCurrency:HKD}")
	protected String platformCurrency;
	/**
	 * 线下支付
	 */
	public void handlePayByPos(PayByPosRequestBody requestBody, HttpServletRequest request) {
		// 1. 检查用户是否登录
		ShopTakeDeliveryOperatorModel operatorModel = super.getLoginUser(request);
		//2. 校验数据是否正确
		this.checkPayByPos(requestBody);
		//3. 处理返回数据
		this.setPayByPosResponseBody(requestBody, operatorModel);
	}

	public void checkPayByPos(PayByPosRequestBody requestBody) {
		if(StringUtils.isEmpty(requestBody.getOrderSn())){
			throw new ApiException(PosApiErrorCode.CODE_9007.getCode(),PosApiErrorCode.CODE_9007.getMessage());
		}
		if(requestBody.getPayAmount() == null){
			throw new ApiException(PosApiErrorCode.CODE_9001.getCode(),PosApiErrorCode.CODE_9001.getMessage());
		}
	}

	public void setPayByPosResponseBody(PayByPosRequestBody requestBody, ShopTakeDeliveryOperatorModel shopTakeDeliveryOperatorModel) {
		ShopOrder shopOrder = shopOrderService.getByOrderSn(requestBody.getOrderSn());
		if(shopOrder == null){
			throw new ApiException(PosApiErrorCode.CODE_9008.getCode(),PosApiErrorCode.CODE_9008.getMessage());
		}
		if(!IsPayAtTheStoreEnum.Y.getCode().equals(shopOrder.getIsPayAtTheStore())){
			throw new ApiException(PosApiErrorCode.CODE_9011.getCode(),PosApiErrorCode.CODE_9011.getMessage());
		}
		if(PayTypeEnum.MONTHLY.getCode().equals(requestBody.getPayType())){
			ShopMember shopMember = shopMemberService.getById(shopOrder.getMemberId());
			if(CommonStatus.DISABLE.getCode().equals(shopMember.getIsMonthly())){
				throw new ApiException(PosApiErrorCode.CODE_9012.getCode(),PosApiErrorCode.CODE_9012.getMessage());
			}
		}
		shopOrder.setPayType(requestBody.getPayType());
		shopOrder.setNote(requestBody.getNote());
		shopOrder.setOperatorId(shopTakeDeliveryOperatorModel.getId());
		shopOrder.setPosId(shopTakeDeliveryOperatorModel.getPosId());
		shopOrder.setSalespointId(shopTakeDeliveryOperatorModel.getSalespointId());
		shopOrder.setWarehouseSubId(shopTakeDeliveryOperatorModel.getWarehouseSubId());
		shopOrder.setActualReceivedAmount(requestBody.getPayAmount());
		shopOrder.setHkdPrice(requestBody.getHkdPrice());
		shopOrder.setMopPrice(requestBody.getMopPrice());
		shopOrder.setReceiptVoucher(requestBody.getPicUrl());
		shopOrder.setIsDailySettlement(DailySettlementStatusEnum.N.getCode());
		payBackendHandler.handle(shopOrder);
	}

	/**
	 * 获取到店支付销售记录
	 */
	public void handleOrderCashListByPos(GetOrderCashListByPosResponseBody responseBody, GetOrderCashListByPosRequestBody requestBody, HttpServletRequest request) throws Exception {
		// 1. 检查用户是否登录
		ShopTakeDeliveryOperatorModel operatorModel = super.getLoginUser(request);
//		//2. 校验数据是否正确
//		this.checkOrderCashListByPos(requestBody);
		//3. 处理返回数据
		this.setGetOrderCashListByPosResponseBody(responseBody,requestBody, operatorModel);
	}
//
//	public void checkOrderCashListByPos(GetOrderCashListByPosRequestBody requestBody) {
//
//	}

	public void setGetOrderCashListByPosResponseBody(GetOrderCashListByPosResponseBody responseBody, GetOrderCashListByPosRequestBody requestBody, ShopTakeDeliveryOperatorModel shopTakeDeliveryOperatorModel) throws Exception {
		ShopOrderModel shopOrderForm = new ShopOrderModel();
		shopOrderForm.setIsPayAtTheStore(IsPayAtTheStoreEnum.Y.getCode());
		if(StringUtils.isNotEmpty(requestBody.getOrderSn())){
			shopOrderForm.setOrderSn(requestBody.getOrderSn());
		}
		if(requestBody.getPayType() != null){
			shopOrderForm.setPayType(requestBody.getPayType());
		}
		if(OrderStatusEnum.PENDING_PAYMENT.getCode().equals(requestBody.getOrderStatus())){
			shopOrderForm.setKeyword(requestBody.getKeyword());
			shopOrderForm.setStatuss(new Integer[]{
					OrderStatusEnum.PENDING_PAYMENT.getCode()
			});
			if(StringUtils.isNotEmpty(requestBody.getSaleDate())){
				shopOrderForm.setBeginTime(DateUtils.parseDate(requestBody.getSaleDate(),"yyyy-MM-dd"));
				shopOrderForm.setEndTime(DateUtils.parseDate(requestBody.getSaleDate(),"yyyy-MM-dd"));
			}

		}else{
			shopOrderForm.setStatuss(new Integer[]{
					OrderStatusEnum.PAYMENTED.getCode(),
					OrderStatusEnum.RECEIVED.getCode(),
					OrderStatusEnum.SUCCESS.getCode(),
					OrderStatusEnum.REFUNDED_MONEY.getCode()
			});
			shopOrderForm.setOrderBy("o.payment_time");
			if(StringUtils.isNotEmpty(requestBody.getSaleDate())){
				shopOrderForm.setBeginPayTime(DateUtils.parseDate(requestBody.getSaleDate(),"yyyy-MM-dd"));
				shopOrderForm.setEndPayTime(DateUtils.parseDate(requestBody.getSaleDate(),"yyyy-MM-dd"));
			}

			shopOrderForm.setSalesPointId(shopTakeDeliveryOperatorModel.getSalespointId());
			logger.info("shopOrderForm  " + shopOrderForm);
		}
		shopOrderForm.setSourceTypes(new Integer[]{
				SourceTypeEnum.PC.getCode(),
				SourceTypeEnum.APP.getCode()
		});


		TableDataInfo tableDataInfo = this.shopOrderService.getModelListByPos(shopOrderForm,requestBody.getPageSize(),requestBody.getCurrentPage());
		responseBody.setTotal(tableDataInfo.getTotal());
		List<ShopOrderModel> shopOrderModelList = (List<ShopOrderModel>) tableDataInfo.getRows();
		List<PosOrderListModel> models = new ArrayList<>();
		PosOrderListModel model;
//		String currency = PosCommonUtil.getCurrency(shopTakeDeliveryOperatorModel.getWarehouseType());
		for(ShopOrderModel shopOrderModel:shopOrderModelList){
			model = new PosOrderListModel();
			model.setOrderSn(shopOrderModel.getOrderSn());
			if(OrderStatusEnum.PENDING_PAYMENT.getCode().equals(requestBody.getOrderStatus())){
				model.setSaleTime(DateFormatUtils.format(shopOrderModel.getCreateTime(),"yyyy-MM-dd HH:mm:ss"));
			}else{
				model.setSaleTime(DateFormatUtils.format(shopOrderModel.getPaymentTime(),"yyyy-MM-dd HH:mm:ss"));
			}
			model.setProductCount(shopOrderModel.getProductCount());
			model.setTotalAmount(shopOrderModel.getTotalAmount());
			model.setPayAmount(shopOrderModel.getPayAmount());
			model.setMopPrice(shopOrderModel.getMopPrice());
			model.setHkdPrice(shopOrderModel.getHkdPrice());
			model.setCurrency(platformCurrency);
			model.setOrderStatus(shopOrderModel.getStatus());
			model.setPayType(shopOrderModel.getPayType());
			models.add(model);
		}
		responseBody.setPosOrderListModelList(models);
	}

	/**
	 * 获取销售详情
	 */
	public void handleOrderCashDetailByPos(GetOrderCashDetailByPosResponseBody responseBody, GetOrderCashDetailByPosRequestBody requestBody, HttpServletRequest request) {
		// 1. 检查用户是否登录
		super.getLoginUser(request);
		//2. 校验数据是否正确
		this.checkOrderCashDetailByPos(requestBody);
		//3. 处理返回数据
		this.setGetOrderCashDetailByPosResponseBody(responseBody,requestBody);
	}

	public void checkOrderCashDetailByPos(GetOrderCashDetailByPosRequestBody requestBody) {
		if(StringUtils.isEmpty(requestBody.getOrderSn())){
			throw new ApiException(PosApiErrorCode.CODE_9007.getCode(),PosApiErrorCode.CODE_9007.getMessage());
		}
	}

	public void setGetOrderCashDetailByPosResponseBody(GetOrderCashDetailByPosResponseBody responseBody, GetOrderCashDetailByPosRequestBody requestBody){
		ShopOrder shopOrder = shopOrderService.getByOrderSn(requestBody.getOrderSn());
		if(shopOrder == null){
			throw new ApiException(PosApiErrorCode.CODE_9008.getCode(),PosApiErrorCode.CODE_9008.getMessage());
		}
//		String currency = PosCommonUtil.getCurrency(shopTakeDeliveryOperatorModel.getWarehouseType());
		responseBody.setOrderSn(shopOrder.getOrderSn());
		responseBody.setOrderStatus(shopOrder.getStatus());
		responseBody.setSaleTime(DateFormatUtils.format(shopOrder.getPaymentTime(),"yyyy-MM-dd HH:mm:ss"));
		responseBody.setPayType(shopOrder.getPayType());
		responseBody.setTotalAmount(shopOrder.getTotalAmount());
		responseBody.setPayAmount(shopOrder.getPayAmount());
		responseBody.setIntegrationAmount(shopOrder.getIntegrationAmount());
		responseBody.setCouponAmount(shopOrder.getCouponAmount());
		responseBody.setMemberDiscountAmount(shopOrder.getMemberDiscountAmount());
		responseBody.setMopPrice(shopOrder.getMopPrice());
		responseBody.setHkdPrice(shopOrder.getHkdPrice());
		responseBody.setIsMonthlySettlement(shopOrder.getIsMonthlySettlement());
		responseBody.setCurrency(platformCurrency);
		responseBody.setIsMonthly(shopMemberService.getById(shopOrder.getMemberId()).getIsMonthly());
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

}
