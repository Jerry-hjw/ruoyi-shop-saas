package com.ruoyi.shop.model.api.response.body.takeDelivery;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import io.swagger.annotations.ApiModelProperty;

public class CheckVersionResponseBody extends ResponseBody {
    @ApiModelProperty(value = "控制更新")
    private Integer updateType;

    @ApiModelProperty(value = "下载路径")
    private String path;

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public Integer getUpdateType() {
        return updateType;
    }

    public void setUpdateType(Integer updateType) {
        this.updateType = updateType;
    }
}
