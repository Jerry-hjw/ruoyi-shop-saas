package com.ruoyi.shop.model.api.response.body;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import io.swagger.annotations.ApiModelProperty;

import java.util.List;

/**
 * PrivacyPolicyResponseBody
 *
 * @author haojun.wu
 */
public class GetCurrentListResponseBody extends ResponseBody {

    @ApiModelProperty(value = "秒杀活动列表信息")
    private List<GetCurrentModel> getCurrentModels;

    public List<GetCurrentModel> getGetCurrentModels() {
        return getCurrentModels;
    }

    public void setGetCurrentModels(List<GetCurrentModel> getCurrentModels) {
        this.getCurrentModels = getCurrentModels;
    }
}
