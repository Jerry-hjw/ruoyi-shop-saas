package com.ruoyi.model.api.v1;


import com.ruoyi.common.annotation.Signature;
import com.ruoyi.model.api.v1.response.head.ResponseAuthHead;
import com.ruoyi.model.api.v1.response.head.ResponseHead;
import com.ruoyi.model.enums.ApiVersion;
import com.ruoyi.model.exception.ApiErrorCode;
import com.ruoyi.model.websocket.api.v1.response.head.WebSocketResponseAuthHead;
import com.ruoyi.model.websocket.api.v1.response.head.WebSocketResponseHead;
import io.swagger.annotations.ApiModelProperty;

/**
 * 基础头信息
 *
 * @author Ben.
 */
public class Head {
    /**
     * 请求id
     */
    @Signature
    @ApiModelProperty(value = "请求ID，匹配响应", required = true, example = "5E5AAB77-65FF-4E39-B96B-8B89A92F79F5")
    protected String requestId;

    /**
     * 版本号
     */
    @Signature
    @ApiModelProperty(value = "版本号", required = true, example = "1.0.0")
    protected String version;

    /**
     * 构建成功消息响应头
     *
     * @param requestId 请求id
     * @return 成功消息响应头
     */
    public static ResponseHead buildSuccessResponseHead(String requestId) {
        return buildResponseHead(requestId, ApiErrorCode.CODE_00.getCode(), ApiErrorCode.CODE_00.getMessage());
    }

    public static ResponseHead buildTokenFailResponseHead(String requestId) {
        return buildResponseHead(requestId, ApiErrorCode.CODE_401.getCode(), ApiErrorCode.CODE_401.getMessage());
    }

    public static ResponseHead buildMemberFailResponseHead(String requestId) {
        return buildResponseHead(requestId, ApiErrorCode.CODE_03.getCode(), ApiErrorCode.CODE_03.getMessage());
    }

    /**
     * 构建成功消息响应头(自定义响应消息)
     *
     * @param requestId 请求id
     * @param message   自定义响应消息
     * @return 成功消息响应头
     */
    public static ResponseHead buildSuccessResponseHead(String requestId, String message) {
        return buildResponseHead(requestId, ApiErrorCode.CODE_00.getCode(), message);
    }

    /**
     * 构建系统内部错误消息响应头
     *
     * @param requestId 请求id
     * @return 系统内部错误消息响应头
     */
    public static ResponseHead buildSystemErrorResponseHead(String requestId) {
        return buildResponseHead(requestId, ApiErrorCode.CODE_500.getCode(), ApiErrorCode.CODE_500.getMessage());
    }

    /**
     * 构建消息响应头
     *
     * @param requestId  请求id
     * @param code    响应码
     * @param message 响应信息
     * @return
     */
    public static ResponseHead buildResponseHead(String requestId, String code, String message) {
        ResponseHead head = new ResponseHead();
        head.setRequestId(requestId);
        head.setVersion(ApiVersion.VERSION_1_0_0.getCode());
        head.setCode(code);
        head.setMessage(message);
        return head;
    }

    /**
     * 构建成功消息响应头(带认证token)
     *
     * @param requestId 请求id
     * @param token     认证token
     * @return 成功消息响应头(带认证token)
     */
    public static ResponseAuthHead buildSuccessResponseAuthHead(String requestId, String token) {
        return buildResponseAuthHead(requestId, token, ApiErrorCode.CODE_00.getCode(),
                ApiErrorCode.CODE_00.getMessage());
    }

    /**
     * 构建成功消息响应头(带认证token)(自定义响应消息)
     *
     * @param requestId 请求id
     * @param token     认证token
     * @param message   自定义响应消息
     * @return 成功消息响应头(带认证token)
     */
    public static ResponseAuthHead buildSuccessResponseAuthHead(String requestId, String token, String message) {
        return buildResponseAuthHead(requestId, token, ApiErrorCode.CODE_00.getCode(), message);
    }

    /**
     * 构建系统内部错误消息响应头(带认证token)
     *
     * @param requestId 请求id
     * @param token     认证token
     * @return 系统内部错误消息响应头(带认证token)
     */
    public static ResponseAuthHead buildSystemErrorResponseAuthHead(String requestId, String token) {
        return buildResponseAuthHead(requestId, token, ApiErrorCode.CODE_500.getCode(),
                ApiErrorCode.CODE_500.getMessage());
    }

    /**
     * 构建消息响应头(带认证token)
     *
     * @param requestId 请求id
     * @param token     认证token
     * @return 消息响应头(带认证token)
     */
    public static ResponseAuthHead buildResponseAuthHead(String requestId, String token, String code,
                                                         String message) {
        ResponseAuthHead head = new ResponseAuthHead();
        head.setRequestId(requestId);
        head.setVersion(ApiVersion.VERSION_1_0_0.getCode());
        head.setCode(code);
        head.setMessage(message);
        head.setToken(token);
        return head;
    }

    /**
     * 构建websocket成功消息响应头
     *
     * @param requestId 请求id
     * @param type      接口类型
     * @return 成功消息响应头
     */
    public static WebSocketResponseHead buildSuccessWsResponseHead(String requestId, String type) {
        return buildWsResponseHead(requestId, type, ApiErrorCode.CODE_00.getCode(), ApiErrorCode.CODE_00.getMessage());
    }

    /**
     * 构建websocket成功消息响应头(自定义响应消息)
     *
     * @param requestId 请求id
     * @param type      接口类型
     * @param message   自定义响应消息
     * @return 成功消息响应头
     */
    public static WebSocketResponseHead buildSuccessWsResponseHead(String requestId, String type, String message) {
        return buildWsResponseHead(requestId, type, ApiErrorCode.CODE_00.getCode(), message);
    }

    /**
     * 构建websocket系统内部错误消息响应头
     *
     * @param requestId 请求id
     * @param type      接口类型
     * @return 系统内部错误消息响应头
     */
    public static WebSocketResponseHead buildSystemErrorWsResponseHead(String requestId, String type) {
        return buildWsResponseHead(requestId, type, ApiErrorCode.CODE_500.getCode(),
                ApiErrorCode.CODE_500.getMessage());
    }

    /**
     * 构建websocket消息响应头
     *
     * @param requestId  请求id
     * @param type       接口类型
     * @param code    响应码
     * @param message 响应信息
     * @return
     */
    public static WebSocketResponseHead buildWsResponseHead(String requestId, String type, String code,
                                                            String message) {
        WebSocketResponseHead head = new WebSocketResponseHead();
        head.setRequestId(requestId);
        head.setVersion(ApiVersion.VERSION_1_0_0.getCode());
        head.setType(type);
        head.setCode(code);
        head.setMessage(message);
        return head;
    }

    /**
     * 构建websocket成功消息响应头(带认证token)
     *
     * @param requestId 请求id
     * @param type      接口类型
     * @param token     认证token
     * @return 成功消息响应头(带认证token)
     */
    public static WebSocketResponseAuthHead buildSuccessWsResponseAuthHead(String requestId, String token,
                                                                           String type) {
        return buildWsResponseAuthHead(requestId, token, type, ApiErrorCode.CODE_00.getCode(),
                ApiErrorCode.CODE_00.getMessage());
    }

    /**
     * 构建websocket成功消息响应头(带认证token)(自定义响应消息)
     *
     * @param requestId 请求id
     * @param type      接口类型
     * @param token     认证token
     * @param message   自定义响应消息
     * @return 成功消息响应头(带认证token)
     */
    public static WebSocketResponseAuthHead buildSuccessWsResponseAuthHead(String requestId, String token, String type,
                                                                           String message) {
        return buildWsResponseAuthHead(requestId, token, type, ApiErrorCode.CODE_00.getCode(), message);
    }

    /**
     * 构建websocket系统内部错误消息响应头(带认证token)
     *
     * @param requestId 请求id
     * @param token     认证token
     * @return 系统内部错误消息响应头(带认证token)
     */
    public static WebSocketResponseAuthHead buildSystemErrorWsResponseAuthHead(String requestId, String token,
                                                                               String type) {
        return buildWsResponseAuthHead(requestId, token, type, ApiErrorCode.CODE_500.getCode(),
                ApiErrorCode.CODE_500.getMessage());
    }


    public static ResponseHead buildVerifyFailResponseHead(String requestId,String message) {
        return buildResponseHead(requestId, ApiErrorCode.CODE_02.getCode(), message);
    }

    /**
     * 构建websocket消息响应头(带认证token)
     *
     * @param requestId 请求id
     * @param type      接口类型
     * @param token     认证token
     * @return 消息响应头(带认证token)
     */
    public static WebSocketResponseAuthHead buildWsResponseAuthHead(String requestId, String token, String type,
                                                                    String code, String message) {
        WebSocketResponseAuthHead head = new WebSocketResponseAuthHead();
        head.setRequestId(requestId);
        head.setVersion(ApiVersion.VERSION_1_0_0.getCode());
        head.setType(type);
        head.setCode(code);
        head.setMessage(message);
        head.setToken(token);
        return head;
    }

    public String getRequestId() {
        return requestId;
    }

    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    @Override
    public String toString() {
        return "Head [requestId=" + requestId + ", version=" + version + "]";
    }

}
