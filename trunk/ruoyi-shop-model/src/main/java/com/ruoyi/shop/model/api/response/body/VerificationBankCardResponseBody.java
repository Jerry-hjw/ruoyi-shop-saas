package com.ruoyi.shop.model.api.response.body;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import lombok.Data;

@Data
public class VerificationBankCardResponseBody extends ResponseBody {

    private String transcode;

    private String ordersn;

    private String merchno;

    private String dsorderid;

    private String orderid;

    private String returncode;

    private String errtext;

    private String riskaccttype;

    private String riskinfo;

    private String platformCode;

    private String platformDesc;

    private String sign;

}
