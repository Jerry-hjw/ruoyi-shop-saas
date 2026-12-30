package com.ruoyi.pay.sdk.umfDomestic.model.response;

import com.google.gson.annotations.SerializedName;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.pay.sdk.umf.enums.UmfRetCodeEnum;
import lombok.Data;

/**
 * @author ruoyi
 */
@Data
public class UmfDomesticRefundResponse extends UmfDomesticBaseResponse {

    @SerializedName("refund_no")
    private String refundNo;

    @SerializedName("order_id")
    private String orderId;

    @SerializedName("mer_date")
    private String merDate;

    private String amount;

    @SerializedName("refund_state")
    private String refundState;

    @SerializedName("refund_amt")
    private String refundAmt;

    public boolean isSuccess(){
        if(StringUtils.isNotEmpty(this.getRetCode()) && (UmfRetCodeEnum.CODE_0000.getCode().equals(this.getRetCode()) || UmfRetCodeEnum.CODE_00060861.getCode().equals(this.getRetCode()))){
            return true;
        }else{
            return false;
        }
    }

}
