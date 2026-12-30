package com.ruoyi.smc.api.controller;

import com.ruoyi.framework.web.service.TokenService;
import com.ruoyi.model.api.v1.request.ApiAuthRequest;
import com.ruoyi.model.api.v1.request.ApiRequest;
import com.ruoyi.model.api.v1.request.body.RequestBody;
import com.ruoyi.model.api.v1.request.head.RequestAuthHead;
import com.ruoyi.model.api.v1.request.head.RequestHead;
import com.ruoyi.model.exception.ApiErrorCode;
import com.ruoyi.model.exception.ApiException;
import com.ruoyi.smc.api.controller.core.SuperController;
import com.ruoyi.smc.api.tools.SmcBaseTools;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import javax.validation.ConstraintViolation;
import java.text.MessageFormat;

public class SmcBaseController extends SuperController {
    protected final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    protected TokenService tokenService;
    /**
     * 检查参数合法性
     *
     * @param request 请求参数
     */
    protected void checkParams(ApiRequest<? extends RequestBody> request) {
        ConstraintViolation<RequestHead> headViolation = this.validateBeans(request.getHead());
        if (headViolation != null) {
            String errorMessage = ApiErrorCode.convert(ApiErrorCode.CODE_02.getCode()).getMessage();
            errorMessage = MessageFormat.format(errorMessage, headViolation.getPropertyPath().toString(),
                    headViolation.getMessage());
            throw new ApiException(ApiErrorCode.CODE_02.getCode(), errorMessage);
        }
        ConstraintViolation<RequestBody> bodyViolation = this.validateBeans(request.getBody());
        if (bodyViolation != null) {
            String errorMessage = ApiErrorCode.convert(ApiErrorCode.CODE_02.getCode()).getMessage();
            errorMessage = MessageFormat.format(errorMessage, bodyViolation.getPropertyPath().toString(),
                    bodyViolation.getMessage());
            throw new ApiException(ApiErrorCode.CODE_02.getCode(), errorMessage);
        }
    }

    /**
     * 检查参数合法性
     *
     * @param request 请求参数
     */
    protected void checkParams(ApiAuthRequest<? extends RequestBody> request) {
        ConstraintViolation<RequestAuthHead> headViolation = this.validateBeans(request.getHead());
        if (headViolation != null) {
            String errorMessage = ApiErrorCode.convert(ApiErrorCode.CODE_02.getCode()).getMessage();
            errorMessage = MessageFormat.format(errorMessage, headViolation.getPropertyPath().toString(),
                    headViolation.getMessage());
            throw new ApiException(ApiErrorCode.CODE_02.getCode(), errorMessage);
        }
        ConstraintViolation<RequestBody> bodyViolation = this.validateBeans(request.getBody());
        if (bodyViolation != null) {
            logger.info(bodyViolation.getPropertyPath().toString() + "is null");
            String errorMessage = ApiErrorCode.convert(ApiErrorCode.CODE_01.getCode()).getMessage();
            errorMessage = MessageFormat.format(errorMessage, bodyViolation.getMessage());
            throw new ApiException(ApiErrorCode.CODE_01.getCode(), errorMessage);
        }
    }

}
