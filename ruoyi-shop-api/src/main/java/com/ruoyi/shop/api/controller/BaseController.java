package com.ruoyi.shop.api.controller;


import com.ruoyi.erp.service.IErpUnitService;
import com.ruoyi.framework.web.service.TokenService;
import com.ruoyi.model.api.v1.request.ApiAuthForeignRequest;
import com.ruoyi.model.api.v1.request.ApiAuthRequest;
import com.ruoyi.model.api.v1.request.ApiRequest;
import com.ruoyi.model.api.v1.request.body.RequestBody;
import com.ruoyi.model.api.v1.request.head.RequestAuthHead;
import com.ruoyi.model.api.v1.request.head.RequestHead;
import com.ruoyi.model.domain.ErpUnit;
import com.ruoyi.model.exception.ApiErrorCode;
import com.ruoyi.model.exception.ApiException;
import com.ruoyi.shop.api.controller.core.SuperController;
import com.ruoyi.shop.service.IShopTransportRuleService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import javax.validation.ConstraintViolation;
import java.math.BigDecimal;
import java.text.MessageFormat;

/**
 * 基础控制器.
 *
 * @author Ben.
 */
public class BaseController extends SuperController {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    protected TokenService tokenService;

    @Autowired
    private IShopTransportRuleService shopTransportRuleService;

    @Autowired
    private IErpUnitService erpUnitService;

    @Value("${common.shopType:OVERSEA}")
    protected String shopType;



//    /**
//     * 将对象转换成JSON字符串，并响应回前台
//     *
//     * @param object
//     * @throws IOException
//     */
//    protected void writeJson(HttpServletResponse response, Object object) {
//        try {
//            String json = JSON.toJSONString(object);
//            // logger.info("转换后的JSON字符串：" + json);
//            response.setContentType("text/html;charset=utf-8");
//            response.getWriter().write(json);
//            response.getWriter().flush();
//            response.getWriter().close();
//        } catch (IOException e) {
//            logger.info(this.getClass() + " : " + e.getMessage());
//        }
//    }

    /**
     * 检查参数合法性
     *
     * @param request 请求参数
     */
    protected void checkParams(ApiRequest<? extends RequestBody> request) {
        ConstraintViolation<RequestHead> headViolation = this.validateBeans(request.getHead());
        if (headViolation != null) {
//            String errorMessage = ApiErrorCode.convert(ApiErrorCode.CODE_02.getCode()).getMessage();
//            errorMessage = MessageFormat.format(errorMessage, headViolation.getPropertyPath().toString(),
//                    headViolation.getMessage());
//            throw new ApiException(ApiErrorCode.CODE_02.getCode(), errorMessage);
            throw createParaException(ApiErrorCode.CODE_02.getCode(),headViolation.getPropertyPath().toString(), headViolation.getMessage());
        }
        ConstraintViolation<RequestBody> bodyViolation = this.validateBeans(request.getBody());
        if (bodyViolation != null) {
//            String errorMessage = ApiErrorCode.convert(ApiErrorCode.CODE_02.getCode()).getMessage();
//            errorMessage = MessageFormat.format(errorMessage, bodyViolation.getPropertyPath().toString(),
//                    bodyViolation.getMessage());
//            throw new ApiException(ApiErrorCode.CODE_02.getCode(), errorMessage);
            throw createParaException(ApiErrorCode.CODE_02.getCode(),bodyViolation.getPropertyPath().toString(), bodyViolation.getMessage());
        }
    }
    private ApiException createParaException(String errorCode,String propertyPath,String msg){
        String errorMessage = ApiErrorCode.convert(errorCode).getMessage();
        errorMessage = MessageFormat.format(errorMessage, propertyPath, msg);
        throw new ApiException(errorCode, errorMessage);
    }
    /**
     * 检查参数合法性
     *
     * @param request 请求参数
     */
    protected void checkParams(ApiAuthRequest<? extends RequestBody> request) {
        ConstraintViolation<RequestAuthHead> headViolation = this.validateBeans(request.getHead());
        if (headViolation != null) {
//            String errorMessage = ApiErrorCode.convert(ApiErrorCode.CODE_02.getCode()).getMessage();
//            errorMessage = MessageFormat.format(errorMessage, headViolation.getPropertyPath().toString(),
//                    headViolation.getMessage());
//            throw new ApiException(ApiErrorCode.CODE_02.getCode(), errorMessage);
            throw createParaException(ApiErrorCode.CODE_02.getCode(),headViolation.getPropertyPath().toString(), headViolation.getMessage());

        }
        ConstraintViolation<RequestBody> bodyViolation = this.validateBeans(request.getBody());
        if (bodyViolation != null) {
//            logger.info(bodyViolation.getPropertyPath().toString() + "is null");
//            String errorMessage = ApiErrorCode.convert(ApiErrorCode.CODE_01.getCode()).getMessage();
//            errorMessage = MessageFormat.format(errorMessage, bodyViolation.getMessage());
//            throw new ApiException(ApiErrorCode.CODE_01.getCode(), errorMessage);
            throw createParaException(ApiErrorCode.CODE_01.getCode(),bodyViolation.getPropertyPath().toString(), bodyViolation.getMessage());

        }
    }

    /**
     * 检查参数合法性
     *
     * @param request 请求参数
     */
    protected void checkParams(ApiAuthForeignRequest<? extends RequestBody> request) {
        ConstraintViolation<RequestBody> bodyViolation = this.validateBeans(request.getBody());
        if (bodyViolation != null) {
            logger.info(bodyViolation.getPropertyPath().toString() + "is null");
//            String errorMessage = ApiErrorCode.convert(ApiErrorCode.CODE_01.getCode()).getMessage();
//            errorMessage = MessageFormat.format(errorMessage, bodyViolation.getMessage());
//            throw new ApiException(ApiErrorCode.CODE_01.getCode(), errorMessage);
            throw createParaException(ApiErrorCode.CODE_01.getCode(),bodyViolation.getPropertyPath().toString(), bodyViolation.getMessage());
        }
    }

    //获取运费并比较
    public BigDecimal compareShipPrice(Long temId, String region, BigDecimal price, BigDecimal shipPrice, Long addressId){
        //计算运费
        BigDecimal shipPriceSnap = shopTransportRuleService.getPrice(temId,region,price,addressId);
        if(shipPrice.compareTo(shipPriceSnap) < 0){
            return shipPriceSnap;
        }
        return shipPrice;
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
