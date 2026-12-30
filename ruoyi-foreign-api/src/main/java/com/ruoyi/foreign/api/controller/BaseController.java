package com.ruoyi.foreign.api.controller;
import com.ruoyi.model.api.v1.request.ApiAuthForeignRequest;
import com.ruoyi.foreign.api.controller.core.SuperController;
import com.ruoyi.model.api.v1.request.body.RequestBody;
import com.ruoyi.model.exception.ApiErrorCode;
import com.ruoyi.model.exception.ApiException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import javax.validation.ConstraintViolation;
import java.text.MessageFormat;

/**
 * 基础控制器.
 *
 * @author Ben.
 */
public class BaseController extends SuperController {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Value("${common.shopType:OVERSEA}")
    protected String shopType;

    /**
     * 检查参数合法性
     *
     * @param request 请求参数
     */
    protected void checkParams(ApiAuthForeignRequest<? extends RequestBody> request) {
        ConstraintViolation<RequestBody> bodyViolation = this.validateBeans(request.getBody());
        if (bodyViolation != null) {
            logger.info(bodyViolation.getPropertyPath().toString() + "is null");
            String errorMessage = ApiErrorCode.convert(ApiErrorCode.CODE_01.getCode()).getMessage();
            errorMessage = MessageFormat.format(errorMessage, bodyViolation.getMessage());
            throw new ApiException(ApiErrorCode.CODE_01.getCode(), errorMessage);
        }
    }


}
