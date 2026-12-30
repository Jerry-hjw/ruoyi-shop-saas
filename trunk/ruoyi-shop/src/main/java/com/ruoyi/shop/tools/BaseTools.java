package com.ruoyi.shop.tools;

import com.github.kevinsawicki.http.HttpRequest;
import com.ruoyi.common.core.domain.model.ShopTakeDeliveryOperatorModel;
import com.ruoyi.erp.service.IErpStockCheckService;
import com.ruoyi.framework.web.service.TokenService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author zhengyu
 */
@Component
public class BaseTools {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	private static final int HTTP_CONNECT_TIME_OUT = 60;
	private static final int HTTP_READ_TIME_OUT = 60;

	@Autowired
	protected TokenService tokenService;

	protected ShopTakeDeliveryOperatorModel shopTakeDeliveryOperatorModel;

	@Autowired
	protected IErpStockCheckService erpStockCheckService;


//	public LoginUser getLoginUser(HttpServletRequest request){
//		//2.验证是否已经登陆
//		String language = LanguageEnum.CHINESE.getCode();
//		LoginUser loginUser = this.tokenService.getPosLoginUser(request);
//		if (loginUser != null && loginUser.getOperatorModel() != null) {
//        } else {
//			throw new ApiException(ApiErrorCode.CODE_401.getCode(),ApiErrorCode.CODE_401.getMessage());
//		}
//		this.shopTakeDeliveryOperatorModel = loginUser.getOperatorModel();
//		return loginUser;
//	}
//
//	/**
//	 * 2022-07
//	 *  检查同一子仓库下是否有正在盘点的单
//	 * @param request
//	 */
//	public void isHaveChecking(HttpServletRequest request) {
//		ShopTakeDeliveryOperatorModel operatorModel = this.tokenService.getPosLoginUser(request).getOperatorModel();
//		if (ShopTakeDeliveryPosTypeEnum.WAREHOUSE.getCode().equals(operatorModel.getPosType())) {
//			List<ErpStockCheck> stockChecks = erpStockCheckService.list(new LambdaQueryWrapper<ErpStockCheck>()
//					.eq(ErpStockCheck :: getWarehouseId, operatorModel.getWarehouseId())
//					.eq(ErpStockCheck :: getStatus, ErpStockCheckStatusEnum.CHECKING.getCode()));
//			if (stockChecks != null && stockChecks.size() > 0) {
//				throw new ApiException(PosApiErrorCode.CODE_8003.getCode(), PosApiErrorCode.CODE_8003.getMessage());
//			}
//		} else {
//			List<ErpStockCheck> stockChecks = erpStockCheckService.list(new LambdaQueryWrapper<ErpStockCheck>()
//					.eq(ErpStockCheck :: getWarehouseId, operatorModel.getWarehouseId())
//					.eq(ErpStockCheck :: getWarehouseSubId, operatorModel.getWarehouseSubId())
//					.eq(ErpStockCheck :: getStatus, ErpStockCheckStatusEnum.CHECKING.getCode()));
//			if (stockChecks != null && stockChecks.size() > 0) {
//				throw new ApiException(PosApiErrorCode.CODE_8003.getCode(), PosApiErrorCode.CODE_8003.getMessage());
//			}
//		}
//	}

	public String postToCenter(String url, String data) {
		logger.info("---------------postToCenter request url:" + url);
		logger.info("---------------postToCenter request parameter:" + data);
		String resp;
		try {
			resp = HttpRequest.post(url).contentType(HttpRequest.CONTENT_TYPE_JSON, HttpRequest.CHARSET_UTF8)
					.trustAllCerts().trustAllHosts().send(data)
					.connectTimeout(HTTP_CONNECT_TIME_OUT * 1000)
					.readTimeout(HTTP_READ_TIME_OUT * 1000).body();
			logger.info("---------------postToCenter response parameter:" + resp);


		} catch (Exception e) {
			logger.error(e.getMessage(), e);
			throw new RuntimeException("连接中心服务器失败");
		}
		return resp;
	}
}
