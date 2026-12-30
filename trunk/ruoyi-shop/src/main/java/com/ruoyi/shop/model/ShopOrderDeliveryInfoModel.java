package com.ruoyi.shop.model;

import com.alibaba.fastjson.JSONArray;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
public class ShopOrderDeliveryInfoModel implements Serializable {

    @ApiModelProperty("物流公司")
    private String id;
    @ApiModelProperty("物流单号")
    private String deliverySn;

    @ApiModelProperty("打包图片")
    private JSONArray pic;

    @ApiModelProperty("图片名称")
    private JSONArray picNameList;

}
