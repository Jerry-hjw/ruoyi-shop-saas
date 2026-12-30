package com.ruoyi.shop.model.api.response.body;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import io.swagger.annotations.ApiModelProperty;

public class JudgeProductCollectionResponseBody extends ResponseBody {

    @ApiModelProperty(value = "是否已收藏")
    private Boolean isCollected;

    public Boolean getCollected() {
        return isCollected;
    }

    public void setCollected(Boolean collected) {
        isCollected = collected;
    }
}
