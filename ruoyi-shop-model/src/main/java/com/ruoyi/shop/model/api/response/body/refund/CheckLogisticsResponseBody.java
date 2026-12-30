package com.ruoyi.shop.model.api.response.body.refund;

import com.ruoyi.kuaidi100.model.KuaidiResponse;
import com.ruoyi.model.api.v1.response.body.ResponseBody;
import io.swagger.annotations.ApiModelProperty;

import java.util.List;

public class CheckLogisticsResponseBody extends ResponseBody {
    @ApiModelProperty(value = "物流信息")
    private List<KuaidiResponse> logistics;

    public List<KuaidiResponse> getLogistics() {
        return logistics;
    }

    public void setLogistics(List<KuaidiResponse> logistics) {
        this.logistics = logistics;
    }
}
