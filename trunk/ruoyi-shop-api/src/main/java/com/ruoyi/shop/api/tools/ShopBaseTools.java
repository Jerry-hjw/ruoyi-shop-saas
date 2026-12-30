package com.ruoyi.shop.api.tools;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.github.kevinsawicki.http.HttpRequest;
import com.ruoyi.common.core.cache.SystemCacheManager;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.core.domain.model.ShopMemberModel;
import com.ruoyi.common.enums.OrderSettingEnums;
import com.ruoyi.model.domain.ErpUnit;
import com.ruoyi.erp.service.*;
import com.ruoyi.framework.web.service.TokenService;
import com.ruoyi.model.enums.LanguageEnum;
import com.ruoyi.model.exception.ApiErrorCode;
import com.ruoyi.model.exception.ApiException;
import com.ruoyi.shop.domain.ShopMember;
import com.ruoyi.shop.domain.ShopOrder;
import com.ruoyi.shop.handler.*;
import com.ruoyi.shop.model.SkuSpdataModel;
import com.ruoyi.shop.service.*;
import com.ruoyi.shop.tools.CouponTools;
import com.ruoyi.shop.tools.ProductTools;
import com.ruoyi.system.service.ISysConfigService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * @author zhengyu
 */
@Component
public class ShopBaseTools {

	protected final Logger logger = LoggerFactory.getLogger(this.getClass());
	private static final int HTTP_CONNECT_TIME_OUT = 60;
	private static final int HTTP_READ_TIME_OUT = 60;
	@Autowired
	protected TokenService tokenService;
	@Autowired
	protected IShopOrderService shopOrderService;
	@Autowired
	protected IShopCartItemService shopCartItemService;
	@Autowired
	protected IShopMemberReceiveAddressService shopMemberReceiveAddressService;
	@Autowired
	protected IShopKycInfoService shopKycInfoService;
	@Autowired
	protected IShopProductService shopProductService;
	@Autowired
	protected SystemCacheManager systemCacheManager;
	@Autowired
	protected PayBackendHandler payBackendHandler;
	@Autowired
	protected IShopRateService shopRateService;
	@Autowired
	protected IShopMemberService shopMemberService;
	@Autowired
	protected IErpAreaService erpAreaService;
	@Autowired
	protected IErpWarehouseService erpWarehouseService;
	@Autowired
	protected IErpInventoryService erpInventoryService;
	@Autowired
	protected CancelOrderHandler cancelOrderHandler;
	@Autowired
	protected IShopActivitySkuService shopActivitySkuService;
	@Autowired
	protected IShopActivityService shopActivityService;
	@Autowired
	protected IShopActivitySkuWarehouseService shopActivitySkuWarehouseService;
	@Autowired
	protected IShopSeckillActivityTimeSkuService shopSeckillActivityTimeSkuService;
	@Autowired
	protected IShopSecondkillActivityTimeService shopSecondkillActivityTimeService;
	@Autowired
	protected IShopSecondkillActivityService shopSecondkillActivityService;
	@Autowired
	protected IShopSeckillTimeSkuWarehouseService shopSeckillTimeSkuWarehouseService;
	@Autowired
	protected KuaidiHandler kuaidiHandler;
	@Autowired
	protected IShopIntegrationChangeHistoryService shopIntegrationChangeHistoryService;
	@Autowired
	protected ISysConfigService sysConfigService;
	@Autowired
	protected PayHandle payHandle;
	@Autowired
	protected IShopOrderReturnApplyService shopOrderReturnApplyService;
	@Autowired
	protected IShopPayTypeStatusService shopPayTypeStatusService;
	@Autowired
	protected IErpTakeAreaService erpTakeAreaService;
	@Autowired
	protected IErpWarehouseAreaIntermService erpWarehouseAreaIntermService;
	@Autowired
	protected IShopOrderItemService shopOrderItemService;
	@Autowired
	protected IShopTakeDeliveryRecordService shopTakeDeliveryRecordService;
	@Autowired
	protected CouponTools couponTools;
	@Autowired
	protected IShopCouponHistoryService shopCouponHistoryService;
	@Autowired
	protected IShopMemberLevelService shopMemberLevelService;
	@Autowired
	protected IShopDistributorService shopDistributorService;
	@Autowired
	protected IShopTakeDeliveryItemService shopTakeDeliveryItemService;
	@Autowired
	protected QueryOrderHandle queryOrderHandle;
	@Autowired
	protected IShopPortionReturnProductService shopPortionReturnProductService;
	@Autowired
	protected IShopTransportRuleService shopTransportRuleService;
	@Autowired
	protected IShopProductDetailService shopProductDetailService;
	@Autowired
	protected IShopFranchiseeService shopFranchiseeService;
	@Autowired
	protected ProductTools productTools;
	@Autowired
	protected IShopHotKeywordsService shopHotKewordsService;
	@Autowired
	protected IShopProductAttributeService shopProductAttributeService;
	@Autowired
	protected IShopProductCategoryService shopProductCategoryService;
	@Autowired
	protected IErpUnitService erpUnitService;
	@Autowired
	protected IShopBrandService shopBrandService;
	@Autowired
	protected IShopProductAssociationService shopProductAssociationService;
	@Autowired
	protected IShopSkuStockService shopSkuStockService;
	@Autowired
	protected AsyncHandler asyncHandler;
	@Autowired
	protected IShopMemberService memberService;
	@Autowired
	protected IShopOverseasWarehouseService shopOverseasWarehouseService;
	@Autowired
	protected IShopDomesticWarehouseService shopDomesticWarehouseService;
	@Autowired
	protected IShopBondedWarehouseService shopBondedWarehouseService;

	@Value("${common.shopType:OVERSEA}")
	protected String shopType;

	public ShopMemberModel getLoginUser(HttpServletRequest request){
		//2.验证是否已经登陆
		LoginUser loginUser = this.tokenService.getLoginUser(request);
		if (loginUser != null && loginUser.getShopMemberModel() != null) {
			ShopMember member = memberService.getById(loginUser.getShopMemberModel().getId());
			if(member == null){
				throw new ApiException(ApiErrorCode.CODE_401.getCode(),"用户不存在");
			}else if(member.getStatus() == 1){
				return loginUser.getShopMemberModel();
			}else {
				throw new ApiException(ApiErrorCode.CODE_401.getCode(),"用户已被禁用");
			}
		} else {
			throw new ApiException(ApiErrorCode.CODE_401.getCode(),ApiErrorCode.CODE_401.getMessage());
		}
	}

	public String spDataName(String attr) {
		StringBuffer spdata = new StringBuffer();
		List<SkuSpdataModel> skuSpdataModelList = JSONArray.parseArray(attr, SkuSpdataModel.class);
		for (SkuSpdataModel skuSpdataModel : skuSpdataModelList) {
			spdata.append(skuSpdataModel.getValue());
			spdata.append("\t");
		}
		return spdata.toString();
	}

	public String jsonFormat(String json) {
		List<Map<String, Object>> list = (List<Map<String, Object>>) JSON.parse(json);
		String str = "";
		if ((com.ruoyi.common.utils.StringUtils.isNotNull(list))) {
			for (int i = 0; i < list.size(); i++) {
				Map<String, Object> map = list.get(i);
				String key = String.valueOf(map.get("key"));
				String value = String.valueOf(map.get("value"));
				str += key + ":" + value;
				if (i != list.size() - 1) {
					str += ",";
				}
			}
		}
		return str;
	}

	//获取运费并比较
	public BigDecimal compareShipPrice(Long temId, String region, BigDecimal price, BigDecimal shipPrice, Long addressId){
		//计算运费
		BigDecimal shipPriceSnap = shopTransportRuleService.getPrice(temId,region,price,addressId);
		if(shipPrice.compareTo(shipPriceSnap) == -1){
			return shipPriceSnap;
		}
		return shipPrice;
	}

	//获取订单剩余支付时间（即订单还能支付的时间倒数）
	public Long getCancelTimeOut(ShopOrder shopOrder){
		Long timeOut = Long.parseLong(sysConfigService.getConfigValueByConfigKey(OrderSettingEnums.NORMAL.getCode()))*60*1000;
		Long now = System.currentTimeMillis();
		return shopOrder.getCreateTime().getTime() + timeOut - now;
	}

	//获取计量单位
	public String getUnitName(Long id){
		if(id != null){
			ErpUnit erpUnit = erpUnitService.getById(id);
			if(erpUnit != null){
				return erpUnit.getName();
			}
		}
		return null;
	}

}
