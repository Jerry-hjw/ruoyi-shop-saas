package com.ruoyi.shop.model.api.response.body.takeDelivery;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import io.swagger.annotations.ApiModelProperty;

public class ChangeDetailAreaResponseBody extends ResponseBody {
    @ApiModelProperty(value = "具体提货地址")
    private String detailArea;

    @ApiModelProperty(value = "地址地图路径")
    private String mapPath;

    public String getDetailArea() {
        return detailArea;
    }

    public void setDetailArea(String detailArea) {
        this.detailArea = detailArea;
    }

    public String getMapPath() {
        return mapPath;
    }

    public void setMapPath(String mapPath) {
        this.mapPath = mapPath;
    }
}
