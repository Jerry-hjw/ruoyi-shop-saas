package com.ruoyi.shop.model.api.response.body.refund;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import io.swagger.annotations.ApiModelProperty;

public class CheckIsPickUpResponseBody extends ResponseBody {

    @ApiModelProperty(value = "信息码")
    private String code;

    @ApiModelProperty(value = "信息内容")
    private String message;

    @ApiModelProperty(value = "是否可进行退货 1--可进行退货 0--不可进行退货")
    private Integer isCanRefund;


    public Integer getIsCanRefund() {
        return isCanRefund;
    }

    public void setIsCanRefund(Integer isCanRefund) {
        this.isCanRefund = isCanRefund;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
