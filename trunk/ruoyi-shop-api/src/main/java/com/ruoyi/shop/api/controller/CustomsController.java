package com.ruoyi.shop.api.controller;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.erp.common.enums.DeliveryEnums;
import com.ruoyi.erp.service.IErpInventoryService;
import com.ruoyi.shop.common.enums.*;
import com.ruoyi.shop.customs.dto.WarehouseResponse;
import com.ruoyi.shop.domain.*;
import com.ruoyi.shop.handler.CustomsHandler;
import com.ruoyi.shop.service.*;
import com.ruoyi.shop.utils.StringUtil;
import com.ruoyi.shop.utils.WarehouseDigest;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.AsyncResult;
import org.springframework.web.bind.annotation.*;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.security.NoSuchAlgorithmException;
import java.util.*;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;

/**
 * 海关相关接口
 *
 * @author brandon.zhang
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/customs")
public class CustomsController extends BaseController {
	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	private final String MSG_TYPE = "msg_type";
	private final String DATA_DIGEST = "data_digest";
	private final String lOGISTICS_INTERFACE = "logistics_interface";
	private final String YKJ_LOGISTICSNO_CALLBACK = "YKJ_LOGISTICSNO_CALLBACK";
	private final String YKJ_ORDER_WAREHOUSE_STATES_CALLBACK = "YKJ_ORDER_WAREHOUSE_STATES_CALLBACK";
	private final String SECRET_KEY = "__REDACTED_SECRET__";//"__REDACTED_SECRET__"

	private final String SECRET_KEY_KEY = "customs.warehouse.secretKey";

	@Autowired
	private final IShopOrderService shopOrderService;
	
	@Autowired
	private final IShopOrderItemService shopOrderItemService;
	
	@Autowired
	private final IShopOrderDeliveryService shopOrderDeliveryService;
	
	@Autowired
	private final IShopExpressCompanyService shopExpressCompanyService;
	
	@Autowired
	private final CustomsHandler customsHandler;
	
	@Autowired
	private IShopOrderSettingService shopOrderSettingService;
	
	@Autowired
	private IErpInventoryService erpInventoryService;
	
	@Autowired
	private IReaTimeDataLogService  reaTimeDataLogService;
	
	@PostMapping("/warehouse")
	public JSONObject warehouse(@RequestParam Map<String, String> params) {
		logger.info("msg_type===" + params.get(MSG_TYPE));
		logger.info("data_digest===" + params.get(DATA_DIGEST));
		logger.info("logistics_interface===" + params.get(lOGISTICS_INTERFACE));
		
		String secretKey = SECRET_KEY;
		List<Map> listOrder;
		JSONObject jsonObj = new JSONObject();
		List<Map<String, String>> callbackList = new ArrayList<Map<String, String>>();
		
		try {
			Map<String, Object> secretKeyMap = new HashMap<String, Object>();
			secretKeyMap.put("config_key", SECRET_KEY_KEY);
			List<ShopOrderSetting> listSecretKey = shopOrderSettingService.listByMap(secretKeyMap);
			if ((listSecretKey != null) && (listSecretKey.size() > 0)) {
				ShopOrderSetting orderSetting = listSecretKey.get(0);
				secretKey = orderSetting.getConfigValue();
			}
			
			if ((params != null) && (params.get(MSG_TYPE) != null)) {
				String data = params.get(lOGISTICS_INTERFACE);
				if (StringUtil.isNotEmpty(data)) {
					data = URLDecoder.decode(data, "UTF-8");
					logger.info("data===" + data);
					
					String dataDigest = params.get(DATA_DIGEST);
					String deDataDigest = URLDecoder.decode(dataDigest, "UTF-8");
					logger.info("deDataDigest===" + deDataDigest);
					
					String warehosueDigest = WarehouseDigest.callBackDigest(data, secretKey);
					logger.info("warehosueDigest===" + warehosueDigest);
					if (!warehosueDigest.equals(dataDigest) && !warehosueDigest.equals(deDataDigest)) {
						return responseException(false, CustomsEnum.MSG_20003.getCode(), CustomsEnum.MSG_20003.getName(), "");
					}
					
					Map mapList = JSON.parseObject(data, Map.class);
					if (mapList.get("orders") != null) {
						listOrder = JSON.parseArray(String.valueOf(mapList.get("orders")), Map.class);
					} else {
						return responseException(false, CustomsEnum.MSG_20004.getCode(), CustomsEnum.MSG_20004.getName(), "");
					}
				} else {
					return responseException(false, CustomsEnum.MSG_20002.getCode(), CustomsEnum.MSG_20002.getName(), "");
				}
				
				if (YKJ_LOGISTICSNO_CALLBACK.equals(params.get(MSG_TYPE))) {	
					if (listOrder != null) {
						for (Map orderMap : listOrder) {
							logger.info(orderMap.get("logisticsNo") + " | " + orderMap.get("orderNo") + " | " + orderMap.get("expressType"));
							
							String logisticsNo = orderMap.get("logisticsNo") == null ? "" : String.valueOf(orderMap.get("logisticsNo"));
							String orderNo = orderMap.get("orderNo") == null ? "" : String.valueOf(orderMap.get("orderNo"));
							String expressType = orderMap.get("expressType") == null ? "" :String.valueOf(orderMap.get("expressType"));
							
							callbackList.add(updateLogisticsNo(orderNo, logisticsNo, expressType));
						}
					} else {
						return responseException(false, CustomsEnum.MSG_20004.getCode(), CustomsEnum.MSG_20004.getName(), "");
					}
				} else if (YKJ_ORDER_WAREHOUSE_STATES_CALLBACK.equals(params.get(MSG_TYPE))) {
					if (listOrder != null) {
						for (Map orderMap : listOrder) {
							logger.info(orderMap.get("orderNo") + " | " + orderMap.get("states") + " | " + orderMap.get("statesMsg"));
							
							String orderNo = orderMap.get("orderNo") == null ? "" : String.valueOf(orderMap.get("orderNo"));
							String states = orderMap.get("states") == null ? "" : String.valueOf(orderMap.get("states"));
							String statesMsg = orderMap.get("statesMsg") == null ? "" : String.valueOf(orderMap.get("statesMsg"));
							
							callbackList.add(updateOrderState(orderNo, states, statesMsg));
						}
					} else {
						return responseException(false, CustomsEnum.MSG_20004.getCode(), CustomsEnum.MSG_20004.getName(), "");
					}
				} else {
					return responseException(false, CustomsEnum.MSG_20001.getCode(), CustomsEnum.MSG_20001.getName(), "");
				}
			} else {
				return responseException(false, CustomsEnum.MSG_20001.getCode(), CustomsEnum.MSG_20001.getName(), "");
			}
			
			jsonObj.put("orders", JSONArray.parseArray(JSON.toJSONString(callbackList)));
		} catch (Exception e) {
			logger.info(e.getMessage());
			return responseException(false, CustomsEnum.MSG_20099.getCode(), CustomsEnum.MSG_20099.getName(), "");
		}
		
		return jsonObj;
	}

	@PostMapping("/testpush")
	@ResponseBody
	public JSONObject testPush(@RequestParam Map<String, String> params) {
		String order_no = params.get("order_no");
		logger.info("order_no===" + order_no);
		if (order_no != null) {
			ShopOrder shopOrder = shopOrderService.getByOrderSn(order_no);
			
			
			if (shopOrder != null) {
				if (ShopOrderIsPushWarehouse.SUCCESS.getCode().equals(shopOrder.getIsPushWarehouse())) {
					return JSONObject.parseObject(JSON.toJSONString(responseMessage(true, 90001, "订单已经推送成功了，请勿重复推送。", "")));
				}
				
				if (!ApplyToCustomsEnum.APPLY_TO_CUSTOMS_SUCCESS.getCode().equals(shopOrder.getApplyToCustomsState())) {
					return JSONObject.parseObject(JSON.toJSONString(responseMessage(true, 90001, "订单报关未成功", "")));
				}
				
				if (StringUtils.isBlank(shopOrder.getSubOrderId())) {
					return JSONObject.parseObject(JSON.toJSONString(responseMessage(true, 90001, "订单号(subOrderId)为空", "")));
				}
				
				if (StringUtils.isBlank(shopOrder.getChannelOrderNo())) {
					return JSONObject.parseObject(JSON.toJSONString(responseMessage(true, 90001, "渠道交易号(channelOrderNo)为空", "")));
				}
				
				WarehouseResponse warehouseRes = customsHandler.pushOrder(shopOrder);
				
				return JSONObject.parseObject(JSON.toJSONString(warehouseRes));
				//return JSON.toJSONString(warehouseRes);
			} else {
				return JSONObject.parseObject(JSON.toJSONString(responseMessage(true, 90002, "订单不存在", order_no)));
			}
		} else {
			return JSONObject.parseObject(JSON.toJSONString(responseMessage(true, 90001, "订单号为空", "")));
		}
	}
	
	private Map<String, String> updateLogisticsNo(String subOrderId, String logisticsNo, String expressType) throws Exception {
//		ShopOrder order = shopOrderService.getByOrderSn(orderNo);
		
		ShopOrder order = shopOrderService.getBySubOrderId(subOrderId);
		
		if (order != null) {
			List<ShopOrderDelivery> listOrderDelivery = shopOrderDeliveryService.getByOrderId(order.getId());
			List<ShopExpressCompany> listExpressCompany = shopExpressCompanyService.getByCompanyShortName(expressType);
			
			if ((listExpressCompany != null) && (listExpressCompany.size() > 0)) {
				if ((listOrderDelivery != null) && (listOrderDelivery.size() > 0)) {
					ShopOrderDelivery orderDelivery = listOrderDelivery.get(0);
					ShopExpressCompany expressCompany = listExpressCompany.get(0);
					
					List<Map<String, String>> logisticsList = new ArrayList<Map<String, String>>();
					Map<String, String> logisticsMap = new HashMap<String, String>();
					logisticsMap.put("id", String.valueOf(expressCompany.getId()));
					logisticsMap.put("deliverySn", logisticsNo);
					
					logisticsList.add(logisticsMap);
					
					orderDelivery.setWaybillNumber(JSON.toJSONString(logisticsList));
					
					shopOrderDeliveryService.updateById(orderDelivery);
				} else {
					return responseMessage(false, CustomsEnum.MSG_20007.getCode(), CustomsEnum.MSG_20007.getName(), subOrderId);
				}
			} else {
				return responseMessage(false, CustomsEnum.MSG_20005.getCode(), CustomsEnum.MSG_20005.getName(), subOrderId);
			}
		} else {
			return responseMessage(false, CustomsEnum.MSG_20004.getCode(), CustomsEnum.MSG_20004.getName(), subOrderId);
		}
		
		return responseMessage(true, 0, "", subOrderId);
	}
	
	private Map<String, String> updateOrderState(String subOrderId, String state, String stateMsg) throws Exception{
//		ShopOrder order = shopOrderService.getByOrderSn(orderNo);
		ShopOrder order = shopOrderService.getBySubOrderId(subOrderId);

		if (order != null) {
			List<ShopOrderDelivery> listOrderDelivery = shopOrderDeliveryService.getByOrderId(order.getId());
			if ((listOrderDelivery != null) && (listOrderDelivery.size() > 0)) {
				ShopOrderDelivery orderDeliviery = listOrderDelivery.get(0);
				if ("picked".equalsIgnoreCase(state)) {
					orderDeliviery.setDeliveryStatus(DeliveryEnums.PICKED.getCode());
					shopOrderDeliveryService.updateById(orderDeliviery);
				} else if ("packing".equalsIgnoreCase(state)) {
					orderDeliviery.setDeliveryStatus(DeliveryEnums.PACKING.getCode());
					shopOrderDeliveryService.updateById(orderDeliviery);
				} else if ("loading".equalsIgnoreCase(state)) {
					orderDeliviery.setDeliveryStatus(DeliveryEnums.LOADING.getCode());
					shopOrderDeliveryService.updateById(orderDeliviery);

					shopOrderService.updateOrderStatus(order.getId(), OrderStatusEnum.SHIPPED.getCode());
					//减去冻结库存,并更新订单对应的RFID状态为已出仓
					updateInventory(order);
					
				} else {
					return responseMessage(false, CustomsEnum.MSG_20006.getCode(), CustomsEnum.MSG_20006.getName(), subOrderId);
				}

				
			} else {
				return responseMessage(false, CustomsEnum.MSG_20007.getCode(), CustomsEnum.MSG_20007.getName(), subOrderId);
			}
		} else {
			return responseMessage(false, CustomsEnum.MSG_20004.getCode(), CustomsEnum.MSG_20004.getName(), subOrderId);
		}

		return responseMessage(true, 0, "", subOrderId);
	}
	
	private void updateInventory(ShopOrder shopOrder) {
		
		List<Map<String, Object>> inventryList = new ArrayList<>();
 		List<ShopOrderItem> shopOrderItemList = shopOrderItemService.getOrderItemListByOrderId(shopOrder.getId());
 		
 		for (ShopOrderItem item : shopOrderItemList) {
 			Map<String, Object> dataMap = new HashMap<>();
 			dataMap.put("productId", item.getProductId());
 			dataMap.put("productSkuId", item.getProductSkuId());
 			dataMap.put("qty", item.getProductQuantity());
 			dataMap.put("warehouseId", item.getWarehouseId());
 			inventryList.add(dataMap);
 		};
		
 		this.erpInventoryService.doStockOutForOrderShipped(shopOrder.getId(), inventryList);
	}
	
	private Map<String, String> responseMessage(boolean success, Integer errorCode, String errorMsg, String orderNo) {
		Map<String, String> resMap = new HashMap<String, String>();
		resMap.put("success", String.valueOf(success));
		resMap.put("errorCode", String.valueOf(errorCode));
		resMap.put("errorMsg", errorMsg);
		resMap.put("orderNo", orderNo);
		
		return resMap;
	}
	
	private JSONObject responseException(boolean success, Integer errorCode, String errorMsg, String orderNo) {
		List<Map<String, String>> listMap = new ArrayList<Map<String, String>>();
		Map<String, String> resMap = new HashMap<String, String>();
		resMap.put("success", String.valueOf(success));
		resMap.put("errorCode", String.valueOf(errorCode));
		resMap.put("errorMsg", errorMsg);
		resMap.put("orderNo", orderNo);
		
		listMap.add(resMap);

		JSONObject jsonObj = new JSONObject();
		jsonObj.put("orders", JSONArray.parseArray(JSON.toJSONString(listMap)));
		
		return jsonObj;
	}
	
	public static void main(String[] args) {
		String secretKey = "__REDACTED_SECRET__";
		//String str = "{\"orders\": [{\"orderNo\": '20210524173323470',\"states\": 'Picked',\"statesMsg\": '已捡货'},{\"orderNo\": '20210524175617888',\"states\": 'loading',\"statesMsg\": '已发运'}]}";
		//String str = "{\"orders\": [{\"logisticsNo\": 'SBJ2103110001',\"orderNo\": '20210524101229233',\"expressType\":'ZT'},{\"logisticsNo\": 'SBJ2103110002',\"orderNo\": '20210524101457580',\"expressType\":'ZT'}]}";
		//String str ="{\"orders\": [{\"orderNo\": '20210524173323474',\"states\": 'Picked',\"statesMsg\": '已捡货'},{\"orderNo\": '20210524175617888',\"states\": 'loading',\"statesMsg\": '已发运'}]}";
		String str = "{\"orders\":[{\"orderNo\":\"20210913163110661\",\"states\":\"picked\",\"statesMsg\":\"\"},{\"orderNo\":\"20210609091836116\",\"states\":\"picked\",\"statesMsg\":\"\"},{\"orderNo\":\"20210609102254345\",\"states\":\"picked\",\"statesMsg\":\"\"},{\"orderNo\":\"20210607160106072\",\"states\":\"loading\",\"statesMsg\":\"\"},{\"orderNo\":\"20210609090514263\",\"states\":\"loading\",\"statesMsg\":\"\"},{\"orderNo\":\"20210609091836116\",\"states\":\"loading\",\"statesMsg\":\"\"},{\"orderNo\":\"20210609102254345\",\"states\":\"loading\",\"statesMsg\":\"\"}]}";
		String str2 = "{\"orders\":[{\"orderNo\":\"20210913163110661\",\"states\":\"loading\",\"statesMsg\":\"\"}]}";
		//String str = "{\"orders\":[{\"orderNo\":\"20210609090514263\",\"states\":\"picked\",\"statesMsg\":\"\"},{\"orderNo\":\"20210609102254345\",\"states\":\"loading\",\"statesMsg\":\"\"}]}";
		String realtime = "{\"orderNo\":\"1422032578025623553\",\"sessionID\": \"fe2374-8fnejf98-20211120\",\"serviceTime\":" + String.valueOf(System.currentTimeMillis()) + "}";
		String gName = "+%E5%BC%A0%E8%A3%95+%E7%89%B9%E9%80%89%E7%BA%A7%EF%BC%88%E5%9C%86%E7%AD%92%EF%BC%89%E5%B9%B2%E7%BA%A2%E8%91%A1%E8%90%84%E9%85%92+750ml*6%E7%93%B6+%E6%95%B4%E7%AE%B1%E8%A3%85";
		try {
			System.out.println("--->" + System.currentTimeMillis());
			System.out.println(URLEncoder.encode(realtime, "UTF-8"));
			System.out.println(URLDecoder.decode(gName, "UTF-8"));
			String enCode = URLEncoder.encode(str, "UTF-8");
			System.out.println(enCode);
			System.out.println(URLDecoder.decode(enCode, "UTF-8"));
//			System.out.println(WarehouseDigest.callBackDigest(str, secretKey));
			System.out.println("callBackDigest: " + WarehouseDigest.callBackDigest(str2, secretKey));
			
		} catch (NoSuchAlgorithmException | UnsupportedEncodingException e) {
			e.printStackTrace();
		}
		/*
		List<Map<String, String>> logisticsList = new ArrayList<Map<String, String>>();
		Map<String, String> logisticsMap = new HashMap<String, String>();
		logisticsMap.put("id", "1");
		logisticsMap.put("deliverySn", "SF1980776973624");
		
		logisticsList.add(logisticsMap);
		System.out.println("------>" + JSON.toJSON(logisticsList));
		*/
		/*
		String str = "{\"orders\": [{ \"orderNo\": \"8939328282718\",\"states\": 'Picked',\"statesMsg\": '已捡货'}]}";
		Map mapList = JSON.parseObject(str, Map.class);
		if (mapList.get("orders") != null) {
			List<Map> mapData = JSON.parseArray(String.valueOf(mapList.get("orders")), Map.class);
			for (Map data : mapData) {
				System.out.println(data.get("orderNo") + " | " + data.get("states") + " | " + data.get("statesMsg"));
			}
		}
		*/
		//System.out.println(mapType.get("orders"));
		//List<Map<String, String>> listMap = JSON.parseObject(str,Map.class);
		
		//String str = "[{\"id\":1,\"deliverySn\":\"SF1980776973624\"},{\"id\":1,\"deliverySn\":\"SF1980776973624\"},{\"id\":1,\"deliverySn\":\"4324\"},{\"deliverySn\":\"24324\",\"id\":2},{\"id\":1,\"deliverySn\":\"432423\"}]";
	}
	
	/**
	 * 海关实时获取跨境电商平台企业支付相关原始数据
	 * 
	 * @param param
	 * @return
	 */
	@PostMapping(value = "/realTimeData")
	@ResponseBody
	public JSONObject realTimeData(@RequestBody String param) {
		logger.info("====================customs apiPost====================");
		logger.info(param);
		int offset = "openReq".length() + 1;
		
		JSONObject errResult = new JSONObject();
		errResult.put("code", "20000");
		errResult.put("message", "");
		errResult.put("serviceTime", System.currentTimeMillis());
		String sessionID = null;
		String orderNo = null;
		try {
			
			
			String openReq = param.substring(param.indexOf("openReq=") + offset);
			logger.info(openReq);

			String body = URLDecoder.decode(openReq, "UTF-8");
			logger.info(body);
			
			JSONObject reqParam = JSONObject.parseObject(body);
			
			orderNo = reqParam.getString("orderNo");
			sessionID = reqParam.getString("sessionID");
			String serviceTime = reqParam.getString("serviceTime");
			
			logger.info("--orderNo(subOrderId)->" + orderNo);
			logger.info("--sessionID->" + sessionID);
			logger.info("--serviceTime->" + serviceTime);
			
			RealTimeDataLog realTimeDataLog = new RealTimeDataLog();
			realTimeDataLog.setSessionId(sessionID);
			realTimeDataLog.setOrderNo(orderNo);
			realTimeDataLog.setCreateTime(new Date());
			realTimeDataLog.setParam(param);
			realTimeDataLog.setStatus(RealTimeDataLogStatus.PARAM_GOT.getCode());
			reaTimeDataLogService.save(realTimeDataLog);

			Future<String> futr = asyncInvokeReturnFuture(orderNo, sessionID, Long.valueOf(serviceTime));
			logger.info("Future=====" + futr.get());

			JSONObject succResult = new JSONObject();
			succResult.put("code", "10000");
			succResult.put("message", "");
			succResult.put("serviceTime", System.currentTimeMillis());
						
			return succResult;
		} catch (UnsupportedEncodingException e) {
			reaTimeDataLogService.updateRemarkBySessionIdOrderNo(
					e.getMessage().length() > 2000? e.getMessage().substring(0, 1999) : e.getMessage(), sessionID, orderNo);
			logger.error("apiPost-UnsupportedEncoding", e);
			e.printStackTrace();
		} catch (InterruptedException e) {
			reaTimeDataLogService.updateRemarkBySessionIdOrderNo(
					e.getMessage().length() > 2000? e.getMessage().substring(0, 1999) : e.getMessage(), sessionID, orderNo);
			logger.error("apiPost-Interrupted", e);
			e.printStackTrace();
		} catch (ExecutionException e) {
			reaTimeDataLogService.updateRemarkBySessionIdOrderNo(
					e.getMessage().length() > 2000? e.getMessage().substring(0, 1999) : e.getMessage(), sessionID, orderNo);
			logger.error("apiPost-Execution", e);
			e.printStackTrace();
		}
		
		return errResult;
	}
	
	@Async
	public Future<String> asyncInvokeReturnFuture(String orderNo, String sessionId, long serviceTime) {
		logger.info("asyncInvokeReturnFuture, parementer={}", serviceTime);
		Future<String> future;
		
		try {
			Thread.sleep(1000);
			future = new AsyncResult<String>("success:" + serviceTime+ "==" + orderNo);
			
			customsHandler.postCustoms(orderNo, sessionId, serviceTime);
		} catch (InterruptedException e) {
			logger.error("asyncInvokeReturnFuture", e);
			e.printStackTrace();
			future = new AsyncResult<String>("error");
		}

		return future;
	}
}
