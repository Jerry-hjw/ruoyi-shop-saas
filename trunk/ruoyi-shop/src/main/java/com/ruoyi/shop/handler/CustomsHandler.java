package com.ruoyi.shop.handler;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.gson.Gson;
import com.ruoyi.shop.common.enums.ActivityType;
import com.ruoyi.shop.common.enums.RealTimeDataLogStatus;
import com.ruoyi.shop.common.enums.ShopOrderIsPushWarehouse;
import com.ruoyi.shop.customs.dto.*;
import com.ruoyi.shop.domain.ShopMember;
import com.ruoyi.shop.domain.ShopOrder;
import com.ruoyi.shop.domain.ShopOrderItem;
import com.ruoyi.shop.domain.ShopOrderSetting;
import com.ruoyi.shop.service.*;
import com.ruoyi.shop.utils.*;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSession;
import java.io.*;
import java.math.BigDecimal;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@SuppressWarnings("DanglingJavadoc")
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Component
public final class CustomsHandler extends Handler {
	private final Logger logger = LoggerFactory.getLogger(CustomsHandler.class);
	
	private final String WAREHOUSE_URL = "http://api.easycross.com.cn/cainiao/io/ykj/gateway/send";
	private final String SECRET_KEY = "__REDACTED_SECRET__";
	
	private final String PUSH_URL_KEY = "customs.warehouse.push.url";
	private final String TRADE_MODE_KEY = "customs.tradeMode";
	private final String PAY_CODE_KEY = "customs.payCode";
	private final String PAY_NAME_KEY = "customs.payName";
	private final String SECRET_KEY_KEY = "customs.warehouse.secretKey";
	private final String CERT_NO_KEY = "customs.certNo";
	private final String EBP_CODE_KEY = "customs.ebpCode";
	private final String EBP_NAME_KEY = "customs.ebpName";
	private final String RECP_ACCOUNT_KEY = "customs.recpAccount";
	private final String RECP_CODE_KEY = "customs.recpCode";
	private final String RECP_NAME_KEY = "customs.recpName";
	private final String ROOT_URI_KEY = "customs.rootURI";
	private final String SIGN_ADDRESS_KEY = "customs.signAddress";
	private final String REALTIME_POST_URL_KEY = "customs.realtime.post.url";
		
	@Autowired
	private IShopOrderItemService shopOrderItemService;
	
	@Autowired
	private IShopOrderService shopOrderService;
	
	@Autowired
    private IShopMemberService shopMemberService;
	
	@Autowired
	private IShopOrderSettingService shopOrderSettingService;
	
	@Autowired
    private IShopProductService shopProductService;
	
	@Autowired
    private IReaTimeDataLogService reaTimeDataLogService;
	
	/**
	 * 推订单到仓库
	 * 
	 * @param shopOrder
	 * @return 仓库返回结果
	 */
	public WarehouseResponse pushOrder(ShopOrder shopOrder) {
		logger.info("======pushOrder====== " + shopOrder.getOrderSn());
		String rtnData = null;
//		String pushUrl = WAREHOUSE_URL;
//		String tradeMode = "1210";
//		String payCode = "11029609CS";
//		String payName = "联动优势电子商务有限公司";
//		String secretKey = __REDACTED_SECRET__;

		String secretKey = getConifgValueByKey(SECRET_KEY_KEY);
		String payName = getConifgValueByKey(PAY_NAME_KEY);
		String payCode = getConifgValueByKey(PAY_CODE_KEY);
		String tradeMode = getConifgValueByKey(TRADE_MODE_KEY);
		String pushUrl = getConifgValueByKey(PUSH_URL_KEY);

		OrderRequest order = new OrderRequest();
//		order.setOrderNo(shopOrder.getOrderSn());
		order.setOrderNo(shopOrder.getSubOrderId());
		order.setGoodsValue(shopOrder.getTotalAmount() == null ? "" : shopOrder.getTotalAmount().toString());
		order.setFreight(shopOrder.getFreightAmount() == null ? "" : shopOrder.getFreightAmount().toString());
		order.setInsuredFee("0");

		BigDecimal integrationAmount = shopOrder.getIntegrationAmount() == null ? BigDecimal.ZERO
				: shopOrder.getIntegrationAmount();
		BigDecimal couponAmount = shopOrder.getCouponAmount() == null ? BigDecimal.ZERO : shopOrder.getCouponAmount();
		BigDecimal memberDiscountAmout = shopOrder.getMemberDiscountAmount() == null ? BigDecimal.ZERO
				: shopOrder.getMemberDiscountAmount();
		BigDecimal shippingCouponAmount = shopOrder.getShippingCouponAmount() == null ? BigDecimal.ZERO
				: shopOrder.getShippingCouponAmount();
		BigDecimal discount = integrationAmount.add(couponAmount).add(memberDiscountAmout).add(shippingCouponAmount);
		order.setDiscount(discount.toString());

		order.setTaxTotal(shopOrder.getTax() == null ? "" : shopOrder.getTax().toString());
		order.setActuralPaid(shopOrder.getPayAmount() == null ? "" : shopOrder.getPayAmount().toString());

		ShopMember shopMember = shopMemberService.getById(shopOrder.getMemberId());
		if (shopMember != null) {
			order.setBuyerIdNumber(shopMember.getId().toString());
			order.setBuyerTelephone(shopMember.getPhone() == null ? "" : shopMember.getPhone());

			order.setBuyerRegNo(shopMember.getPhone() == null ? "" : shopMember.getPhone());
		} else {
			order.setBuyerIdNumber("");
			order.setBuyerTelephone("");

			order.setBuyerRegNo("");
		}

		order.setBuyerName(shopOrder.getUserName() == null ? "" : shopOrder.getUserName());
		order.setBuyerIdType("1");
		order.setBuyerIdNumber(shopOrder.getIdCardNo() == null ? "" : shopOrder.getIdCardNo());
		order.setPayCode(payCode);
		order.setPayName(payName);
		order.setPayTransactionId(shopOrder.getChannelOrderNo() == null ? "" : shopOrder.getChannelOrderNo());
		order.setConsignee(shopOrder.getReceiverName() == null ? "" : shopOrder.getReceiverName());
		order.setConsigneeTelephone(shopOrder.getReceiverPhone() == null ? "" : shopOrder.getReceiverPhone());

		String province = shopOrder.getReceiverProvince() == null ? "" : shopOrder.getReceiverProvince();
		String city = shopOrder.getReceiverCity() == null ? "" : shopOrder.getReceiverCity();
		String area = shopOrder.getReceiverRegion() == null ? "" : shopOrder.getReceiverRegion();
		String address = shopOrder.getReceiverDetailAddress() == null ? "" : shopOrder.getReceiverDetailAddress();
		address = province + city + area + " " + address;
		order.setConsigneeAddress(address);
		order.setConsigneeProvince(province);
		order.setConsigneeCity(city);
		order.setConsigneeArea(area);
		order.setTradeMode(tradeMode);

		List<ShopOrderItem> shopOrderItems = shopOrderItemService.getOrderItemListByOrderId(shopOrder.getId());

		int gnum = 1;
		List<ItemRequest> listItems = new ArrayList<>();

		for (ShopOrderItem orderItem : shopOrderItems) {
			ItemRequest itemDto = new ItemRequest();
//			itemDto.setOrderNo(orderItem.getOrderSn());
			itemDto.setOrderNo(order.getOrderNo());
			itemDto.setGnum(String.valueOf(gnum++));
			itemDto.setItemNo(orderItem.getProductSn() == null ? "" : orderItem.getProductSn());
			itemDto.setQty(orderItem.getProductQuantity() == null ? "" : orderItem.getProductQuantity().toString());
			itemDto.setPrice(orderItem.getProductPrice() == null ? "" : orderItem.getProductPrice().toString());
			if ((orderItem.getProductPrice() != null) && (orderItem.getProductQuantity() != null)) {
				itemDto.setTotalPrice(orderItem.getProductPrice()
						.multiply(BigDecimal.valueOf(orderItem.getProductQuantity())).toString());
			} else {
				itemDto.setTotalPrice("");
			}

			listItems.add(itemDto);
		}

		order.setItems(listItems);

		String logisticsInterface = JSON.toJSONString(order);
		logger.info("---logisticsInterface--->" + logisticsInterface);

		boolean isPushSuccess = false;
		try {
			String dataDigest = WarehouseDigest.pushDigest(logisticsInterface, secretKey);
			logger.info("---dataDigest--->" + dataDigest);
			String enDataDigest = URLEncoder.encode(dataDigest, "UTF-8");
			String enLogisticsInterface = URLEncoder.encode(logisticsInterface, "UTF-8");

			Map<String, String> map = createRequestParameters();
			map.put("msg_type", "YKJ_ORDERINFO_NOTIFY");
			map.put("msg_id", order.getOrderNo());
			map.put("data_digest", enDataDigest);
			map.put("logistics_interface", enLogisticsInterface);

			rtnData = HttpConnector.doPost(pushUrl, map);
//			rtnData = "{\"success\":\"true\",\"errorCode\":\"\",\"errorMsg\":\"\",\"allowCancel\":\"\",\"data\":null}";
			logger.info("push order ---response data--->" + rtnData);
			if (StringUtils.isNotBlank(rtnData) 
					&& JSONObject.parseObject(rtnData) != null
					&& "true".equals(JSONObject.parseObject(rtnData).getString("success"))) {
				isPushSuccess = true;
			} 
			
		} catch (NoSuchAlgorithmException | UnsupportedEncodingException e) {
			logger.info(e.getMessage(), e);
		} catch (IOException e) {
			logger.info(e.getMessage(), e);
		} finally {
			if (isPushSuccess) {
				shopOrderService.udpateIsPushWarehouse(shopOrder.getId(), ShopOrderIsPushWarehouse.SUCCESS.getCode());
			} else {
				shopOrderService.udpateIsPushWarehouse(shopOrder.getId(), ShopOrderIsPushWarehouse.FAIL.getCode());
			}
		}
		
		return JSON.parseObject(rtnData, WarehouseResponse.class);
		/*
		 * WarehouseResponse wres = new WarehouseResponse(); wres.setSuccess(true);
		 * wres.setErrorCode(""); wres.setErrorMsg(""); wres.setData("");
		 * 
		 * return wres;
		 */
	}

//	/**
//	 * 库存查询
//	 *
//	 * @param items
//	 * @return
//	 */
//	public InventoryItems readInventory(List<InventoryItemRequest> items) {
//
//		String rtnData;
//		InventoryItems reponseItems = null;
//
//		String secretKey = __REDACTED_SECRET__;
//
//		Map<String, Object> secretKeyMap = new HashMap<>();
//		secretKeyMap.put("config_key", SECRET_KEY_KEY);
//		List<ShopOrderSetting> listSecretKey = __REDACTED_SECRET__);
//		if ((listSecretKey != null) && (listSecretKey.size() > 0)) {
//			ShopOrderSetting orderSetting = listSecretKey.get(0);
//			secretKey = __REDACTED_SECRET__);
//		}
//
//		InquireInventoryRequest iiRequest = new InquireInventoryRequest();
//		List<InventoryItemRequest> listItemRequest = new ArrayList<>();
//
//		for (InventoryItemRequest itemRequest : items) {
//			if (StringUtil.isNotEmpty(itemRequest.getItemNo())) {
//				listItemRequest.add(itemRequest);
//			}
//		}
//
//		iiRequest.setInventoryItemRequests(listItemRequest);
//
//		String logisticsInterface = JSON.toJSONString(iiRequest);
//		logger.info("---logisticsInterface--->" + logisticsInterface);
//
//		try {
//			String dataDigest = WarehouseDigest.pushDigest(logisticsInterface, secretKey);
//			logger.info("---dataDigest--->" + dataDigest);
//
//			Map<String, String> map = createRequestParameters();
//			map.put("msg_type", "YKJ_INVENTORYLIST_NOTIFY");
//			map.put("msg_id", String.valueOf(System.currentTimeMillis()));
//			map.put("data_digest", URLEncoder.encode(dataDigest, "UTF-8"));
//			map.put("logistics_interface", URLEncoder.encode(logisticsInterface, "UTF-8"));
//
//			rtnData = HttpConnector.doPost(WAREHOUSE_URL, map);
//
//			logger.info("---rtnData--->" + rtnData);
//			WarehouseResponse responseData = JSON.parseObject(rtnData, WarehouseResponse.class);
//
//			if (responseData.isSuccess()) {
//				reponseItems = JSON.parseObject(responseData.getData(), InventoryItems.class);
//			}
//		} catch (NoSuchAlgorithmException | UnsupportedEncodingException e) {
//			e.printStackTrace();
//		} catch (IOException e) {
//			e.printStackTrace();
//		}
//
//		return reponseItems;
//	}
	
	private static Map<String, String> createRequestParameters() {	
		Map<String, String> map = new HashMap<>();
		map.put("from_code", "2900106");
		
		return map;
	}
	
	/**
	 * 提交实时数据到海关总署
	 * 
	 * @param subOrderId
	 * @param sessionId
	 * @param serviceTime
	 */
	public void postCustoms(String subOrderId, String sessionId, long serviceTime) {
		logger.info("postCustoms======");

		String certNo = getConifgValueByKey(CERT_NO_KEY);
		String realTimePostUrl = getConifgValueByKey(REALTIME_POST_URL_KEY);

		PayExInfoStr payExInfoStr = new PayExInfoStr();
		payExInfoStr.setSessionID(sessionId);
		payExInfoStr.setServiceTime(serviceTime + "");
		payExInfoStr.setCertNo(certNo);// 证书编号
		
		try {
			ShopOrder shopOrder = shopOrderService.getBySubOrderId(subOrderId);
			if ((shopOrder == null) || (shopOrder.getId() == null)) {
				logger.info("shopOrder.subOrderId Order does note exist-----" + subOrderId);
				return;
			}
			
			logger.info("setPayExchangeInfoHead-----");
			payExInfoStr.setPayExchangeInfoHead(setPayExchangeInfoHeadData(shopOrder));
			
			logger.info("setPayExchangeInfoLists-----");
			payExInfoStr.setPayExchangeInfoLists(setPayExchangeInfoListData(shopOrder));
			
			logger.info("getOriginalText-----");
			String str = getOriginalText(payExInfoStr, certNo);
			
			logger.info("sign-----");
			logger.info(str);
			String signVal = signVal(str, sessionId);
			logger.info("signVal-----" + signVal);
			
			if (StringUtils.isNotBlank(signVal)) {
				payExInfoStr.setSignValue(signVal);
			}
			
			logger.info("---------------------------------payExInfoStr to json------------------------------------");
			String data = JSONObject.toJSONString(payExInfoStr);
			
			logger.info("data-----" + data);

			logger.info("realTimePostUrl------" + realTimePostUrl);
			String result = doPostHttps(realTimePostUrl, payExInfoStr);
//			String result = "{\"code\":\"10000\",\"message\":\"上传成功\",\"total\":0,\"serviceTime\":1629341115016}";
			reaTimeDataLogService.updateStatusBySessionIdOrderNo(RealTimeDataLogStatus.DATA_SENT.getCode(), sessionId, subOrderId, result);
			logger.info("---result---\n" + result);
		} catch (Exception e) {
			reaTimeDataLogService.updateRemarkBySessionIdOrderNo(
					e.getMessage().length() > 2000? e.getMessage().substring(0, 1999) : e.getMessage(), sessionId, subOrderId);
			logger.error("postCustom:", e);
		}
	}

	private PayExchangeInfoHead setPayExchangeInfoHeadData(ShopOrder order) {
		logger.info("setPayExchangeInfoHeadData Begin-----");
		/**
		 * 电商平台代码
		 */
		String ebpCode = getConifgValueByKey(EBP_CODE_KEY);
		
		PayExchangeInfoHead payExchangeInfoHead = new PayExchangeInfoHead();
		payExchangeInfoHead.setGuid(GUIDUtil.generateGUID());
		
		if (order.getInitalRequest() != null) {
			logger.info("----------------------------------InitalRequest--------------------------------------");
			
			String strReq = order.getInitalRequest();
			logger.info(strReq);
			
//			try {
//				strReq = URLEncoder.encode(strReq, "UTF-8");
//			} catch (UnsupportedEncodingException e) {
//				logger.error(e.getMessage());
//				strReq = "";
//			}
//			
//			logger.info(strReq);
			logger.info("InitalRequest replace : " + strReq.replaceAll("\"", "'"));
			payExchangeInfoHead.setInitalRequest(strReq.replaceAll("\"", "'"));
		} else {
			payExchangeInfoHead.setInitalRequest("");
		}
		
		if (order.getInitalResponse() != null) {
			logger.info("----------------------------------InitalResponse--------------------------------------");
			String strRes = order.getInitalResponse();
			logger.info(strRes);
			
//			try {
//				strRes = URLEncoder.encode(strRes, "UTF-8");
//			} catch (UnsupportedEncodingException e) {
//				logger.error(e.getMessage());
//				strRes = "";
//			}
//			
//			logger.info(strRes);
			
			logger.info("InitalRequest replace : " + strRes.replaceAll("\"", "'"));
			payExchangeInfoHead.setInitalResponse(strRes.replaceAll("\"", "'"));
		} else {
			payExchangeInfoHead.setInitalResponse("");	
		}
		
		payExchangeInfoHead.setEbpCode(ebpCode);// 电商平台代码
		payExchangeInfoHead.setPayCode(getConifgValueByKey(PAY_CODE_KEY));//支付企业代码
		
//		if (order.getPayType() != null) {
//			payExchangeInfoHead.setPayCode(order.getPayType().toString());
//		} else {
//			payExchangeInfoHead.setPayCode("");	
//		}
		
		if (order.getChannelOrderNo() != null) {
			payExchangeInfoHead.setPayTransactionId(order.getChannelOrderNo());	
		} else {
			payExchangeInfoHead.setPayTransactionId("");	
		}
		
		if (order.getPayAmount() != null) {
			payExchangeInfoHead.setTotalAmount(order.getPayAmount().doubleValue());
		} else {
			payExchangeInfoHead.setTotalAmount(0);
		}
		
		payExchangeInfoHead.setCurrency("142");//人民币海关编码
		payExchangeInfoHead.setVerDept("3");
		payExchangeInfoHead.setPayType("4");
		
		if (order.getPaymentTime() != null) {
			payExchangeInfoHead.setTradingTime(DateUtil.getStringDate(order.getPaymentTime()));
		} else {
			payExchangeInfoHead.setTradingTime("");	
		}
		
		payExchangeInfoHead.setNote("");
		
		logger.info("setPayExchangeInfoHeadData End-----");
		
		return payExchangeInfoHead;
	}

	private List<PayExchangeInfoList> setPayExchangeInfoListData(ShopOrder order) throws UnsupportedEncodingException {
		/**
		 * 收款账号
		 */
		String recpAccount = getConifgValueByKey(RECP_ACCOUNT_KEY);
		
		/**
		 * 收款企业代码
		 */
		String recpCode = getConifgValueByKey(RECP_CODE_KEY);
		
		/**
		 * 收款企业名称
		 */
		String recpName = getConifgValueByKey(RECP_NAME_KEY);
		
		String rootURI = getConifgValueByKey(ROOT_URI_KEY);
		
		logger.info("setPayExchangeInfoListData Begin-----");
		List<PayExchangeInfoList> list = new ArrayList<>();
		PayExchangeInfoList payExchangeInfoList = new PayExchangeInfoList();
		List<GoodsInfo> goodsInfo = new ArrayList<>();
		
		payExchangeInfoList.setOrderNo(order.getSubOrderId());

		List<ShopOrderItem> orderItemList = shopOrderItemService.getOrderItemListByOrderId(order.getId());
//		ShopProduct product = null;
		for (ShopOrderItem orderItem : orderItemList) {
			GoodsInfo gInfo = new GoodsInfo();
			
			if (StringUtils.isNotBlank(orderItem.getProductName())) {
//				gInfo.setGname(URLEncoder.encode(orderItem.getProductName(), "UTF-8"));
				gInfo.setGname(orderItem.getProductName());
			} else {
				gInfo.setGname(" ");
			}
			
//			product = shopProductService.getById(orderItem.getProductId());
			
			
			
//			gInfo.setItemLink(rootURI + "/shop-app/profile/getFile?path="+product.getPic());
			
			if (ActivityType.COMMON.getCode().equals(orderItem.getActivityType())) {
				
				gInfo.setItemLink(rootURI + "/productDetails/" + orderItem.getWarehouseType() +"/" + orderItem.getProductId());
			} else if (ActivityType.ACTIVITY.getCode().equals(orderItem.getActivityType())) {
				gInfo.setItemLink(rootURI + "/productDetailsActivity/" + orderItem.getActivityProductId());
			} else if (ActivityType.SECKILL.getCode().equals(orderItem.getActivityType())) {
				gInfo.setItemLink(rootURI + "/productDetailsSeckill/" + orderItem.getSeckillProductId());
			} else {
				gInfo.setItemLink(rootURI + "/productDetails/" + orderItem.getWarehouseType() +"/" + orderItem.getProductId());
			}

			goodsInfo.add(gInfo);
		}

		payExchangeInfoList.setGoodsInfo(goodsInfo);
		payExchangeInfoList.setRecpAccount(recpAccount);
		payExchangeInfoList.setRecpCode(recpCode);
		payExchangeInfoList.setRecpName(recpName);
		list.add(payExchangeInfoList);
		
		logger.info("setPayExchangeInfoListData End-----");
		
		return list;
	}
	
	private String getOriginalText(PayExInfoStr payExInfoStr, String certNo) {
		String originalText;

		Gson gsonData = new Gson();
		String data = gsonData.toJson(payExInfoStr);
		logger.info("--------------------------------------gson-----------------------------------------");
		logger.info(data);

        originalText = data;
        logger.info("--------------------------------------originalText-----------------------------------------");
        logger.info(originalText);

		originalText = originalText.replace(",\"certNo\":\"" + certNo + "\"", "");//证书编号
		originalText = originalText.replace(",\"payExchangeInfoHead\":", "||\"payExchangeInfoHead\":\"");
		originalText = originalText.replace(",\"payExchangeInfoLists\":", "\"||\"payExchangeInfoLists\":\"");
		originalText = originalText.replace(",\"serviceTime", "\"||\"serviceTime");
		originalText = originalText.substring(1, originalText.length() - 1);

        logger.info("--------------------------------------replaceText-----------------------------------------");
        logger.info(originalText);
        
		return originalText;
	}
	
	/**
	 * Get the message signature for customs API
	 * 
	 * @param signMessage
	 * @param signKey
	 * @return
	 */
	public String signVal(String signMessage, String signKey) {
		String signAddress = getConifgValueByKey(SIGN_ADDRESS_KEY);
		String strSignDelay = "2000";
		
		String signVal = "";
		String signUrl = signAddress + "/CustomSign/sign";
		String signValueUrl = signAddress + "/CustomSign/signValue";
		String strSendData = "{\"_method\":\"cus-sec_SpcSignDataAsPEM\",\"_id\":1,\"args\":{\"inData\":\"" + signMessage.replace("\"", "\\\"") + "\",\"passwd\":\"88888888\"}}";
		logger.info("strSendData==" + strSendData);

		Map<String, String> signMap = new HashMap<>();
		signMap.put("signKey", signKey);
		signMap.put("signMessage", strSendData);
		logger.info("strSendData==" + strSendData);

		try {
			String result = HttpConnector.doPost(signUrl, signMap);
			long signDelay = Long.parseLong(strSignDelay);
					
			if ("10000".equals(result)) {
				Thread.sleep(signDelay);
				Map<String, String> valueMap = new HashMap<>();
				valueMap.put("signKey", signKey);

				signVal = HttpConnector.doPost(signValueUrl, valueMap);
				if ("10010".equals(signVal)) {
					Thread.sleep(signDelay);
					signVal = HttpConnector.doPost(signValueUrl, valueMap);
				}
				
				logger.info("--value->" + signVal);
			}

		} catch (IOException e) {
			logger.error("signVal:", e);
		} catch (InterruptedException e) {
			logger.error("signVal:", e);
		}
		
		return signVal;
	}
	
	private String doPostHttps(String url, PayExInfoStr payExInfoStr) {
		String strRet = "20000";
		String ctype = "application/x-www-form-urlencoded";
		
		try {
            SSLContext sc = SSLUtils.createSslContext();
            
            Gson gson = new Gson();
            String data = gson.toJson(payExInfoStr);
            logger.info("-------------------------------gsonData----------------------------------");
            logger.info(data);
            
            URL requestUrl = new URL(url);

            HttpsURLConnection conn = (HttpsURLConnection)requestUrl.openConnection();
            conn.setSSLSocketFactory(sc.getSocketFactory());
            
            conn.setHostnameVerifier(new HostnameVerifier() {
            	@Override
            	public boolean verify(String s, SSLSession sslSession) {
            		return true;
            	}
            });
            
            conn.setDoInput(true);
            conn.setDoOutput(true);
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", ctype);
            conn.connect();
            DataOutputStream out = new DataOutputStream(conn.getOutputStream());
            if (data != null){
            	String str = "payExInfoStr=" + URLEncoder.encode(data, "UTF-8");
//            	String str = "payExInfoStr=" + data;
            	logger.info("======================================post str========================================");
            	logger.info(str);

            	System.out.println("--str length->" + str.length());
            	byte[] content = str.getBytes(StandardCharsets.UTF_8);

				logger.info("------------------content is not null--------------------");
				out.write(content);
			}
            
            out.flush();
            out.close();
            StringBuilder result = new StringBuilder();
            try (BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while (null != (line = br.readLine())) {
                    result.append(line).append("\n");
                }
            }
            conn.disconnect();
            
            strRet = result.toString();
        }catch (Exception e){
		    e.printStackTrace();
        }
		
		logger.info("strRet===" + strRet);
		
        return strRet;
	}
	
	private String getConifgValueByKey(String configKey) {
		String configValue = "";
		
		Map<String, Object> keyMap = new HashMap<>();
		keyMap.put("config_key", configKey);
		
		List<ShopOrderSetting> listPayName = shopOrderSettingService.listByMap(keyMap);
		
		if ((listPayName != null) && (listPayName.size() > 0)) {
			ShopOrderSetting orderSetting = listPayName.get(0);
			configValue = orderSetting.getConfigValue();
			
			logger.info("---SysConfig--->" + orderSetting.getConfigKey() + " | " + orderSetting.getConfigValue());
		}
		
		return configValue;
	}
	public static void main(String[] args) {
		
		
		String pushUrl = "http://api.easycross.com.cn/cainiao/io/ykj/gateway/send";
		String secretKey = "__REDACTED_SECRET__";
		
		
		InquireInventoryRequest iiRequest = new InquireInventoryRequest();
		List<InventoryItemRequest> listItemRequest = new ArrayList<>();
		
		InventoryItemRequest itemRequest1 = new InventoryItemRequest();
		itemRequest1.setItemNo("WFRLPCA0212E");
		itemRequest1.setBarCode("");
		listItemRequest.add(itemRequest1);
		
		InventoryItemRequest itemRequest2 = new InventoryItemRequest();
		itemRequest2.setItemNo("WFRLPCA0216E");
		itemRequest2.setBarCode("");
		listItemRequest.add(itemRequest2);

		iiRequest.setInventoryItemRequests(listItemRequest);
		
		String logisticsInterface = JSON.toJSONString(iiRequest);
		System.out.println("---logisticsInterface--->" + logisticsInterface);
		
		try {
			String dataDigest = WarehouseDigest.pushDigest(logisticsInterface, secretKey);
			System.out.println("---dataDigest--->" + dataDigest);
			
			Map<String, String> map = createRequestParameters();
			map.put("msg_type", "YKJ_INVENTORYLIST_NOTIFY");
			map.put("msg_id", String.valueOf(System.currentTimeMillis()));
			map.put("data_digest", URLEncoder.encode(dataDigest, "UTF-8"));
			map.put("logistics_interface", URLEncoder.encode(logisticsInterface, "UTF-8"));
			
			String rtnData = HttpConnector.doPost(pushUrl, map);
			
			System.out.println("---rtnData--->" + rtnData);
			WarehouseResponse responseData = JSON.parseObject(rtnData, WarehouseResponse.class);
			
			if (responseData.isSuccess()) {
				InventoryItems reponseItems = JSON.parseObject(responseData.getData(), InventoryItems.class);
				
				if (reponseItems != null) {
					for (InventoryItemResponse item : reponseItems.getItems()) {
						System.out.println(item.getItemNo() + " | " + item.getQty());
					}
				} else {
					System.out.println("---库存数据不正确---");
				}
			}
			
		} catch (NoSuchAlgorithmException | UnsupportedEncodingException e) {
			e.printStackTrace();
		} catch (IOException e) {
			e.printStackTrace();
		}

		/*
		OrderRequest order = new OrderRequest();
		order.setOrderNo("20210609102254345");
		order.setGoodsValue("4072.54");
		order.setFreight("10");
		order.setInsuredFee("0");
		order.setDiscount("0");
		order.setTaxTotal("11.27");
		order.setActuralPaid("4093.81");
		order.setBuyerIdNumber("__REDACTED_ID_CARD__");
		order.setBuyerName("__REDACTED_NAME__");
		order.setBuyerTelephone("__REDACTED_PHONE__");
		order.setBuyerIdType("1");
		order.setBuyerIdNumber("__REDACTED_ID_CARD__");
		order.setPayCode("11029609CS");
		order.setPayName("联动优势电子商务有限公司");
		order.setPayTransactionId("20210609102254345");
		order.setConsignee("__REDACTED_NAME__");
		order.setConsigneeTelephone("__REDACTED_PHONE__");
		order.setConsigneeAddress("__REDACTED_ADDRESS__");
		order.setConsigneeProvince("广东省");
		order.setConsigneeCity("珠海市");
		order.setConsigneeArea("香洲区");
		order.setTradeMode("1210");
		
		List<ItemRequest> listItems = new ArrayList<ItemRequest>();
		
		ItemRequest item1 = new ItemRequest();
		item1.setOrderNo("20210609102254345");
		item1.setGnum("1");
		item1.setItemNo("WFRLPCA0217E");
		item1.setQty("1");
		item1.setPrice("1320.7");
		item1.setTotalPrice("1320.7");
		listItems.add(item1);
		
		ItemRequest item2 = new ItemRequest();
		item2.setOrderNo("20210609102254345");
		item2.setGnum("2");
		item2.setItemNo("WFRLPCA0212E");
		item2.setQty("1");
		item2.setPrice("2751.84");
		item2.setTotalPrice("2751.84");
		listItems.add(item2);
		
		order.setItems(listItems);
		
		String logisticsInterface = JSON.toJSONString(order);
		System.out.println("---logisticsInterface--->" + logisticsInterface);
		
		try {
			String dataDigest = WarehouseDigest.pushDigest(logisticsInterface, secretKey);
			System.out.println("---dataDigest--->" + dataDigest);
			
			Map<String, String> map = createRequestParameters();
			map.put("msg_type", "YKJ_ORDERINFO_NOTIFY");
			map.put("msg_id", order.getOrderNo());
			map.put("data_digest", dataDigest);
			map.put("logistics_interface", logisticsInterface);
			
			String rtnData = HttpConnector.doPost(pushUrl, map);
			
			System.out.println("---rtnData--->" + rtnData);
			
		} catch (NoSuchAlgorithmException | UnsupportedEncodingException e) {
			e.printStackTrace();
		} catch (IOException e) {
			e.printStackTrace();
		}
		*/
		/*
		String rtnData = "{\"success\":\"true\",\"errorCode\":\"\",\"errorMsg\":\"\",\"allowCancel\":\"\",\"data\":\"\"}";
		OrderResponse responseData = JSON.parseObject(rtnData, OrderResponse.class);
		System.out.println("---success--->" + responseData.isSuccess());
		*/

	}
}
