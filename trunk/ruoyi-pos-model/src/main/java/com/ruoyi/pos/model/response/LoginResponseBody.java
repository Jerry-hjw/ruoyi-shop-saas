package com.ruoyi.pos.model.response;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class LoginResponseBody extends ResponseBody {

    @ApiModelProperty(value = "token", example = "SAD45646ASDAD")
    private String token;

//    @ApiModelProperty(value = "取货点ID")
//    private Long takePointId;
//
//    @ApiModelProperty(value = "取货点名称", example = "酒微倉酒文化展廳")
//    private String takePointName;
//
//    @ApiModelProperty(value = "仓库ID")
//    private Long warehouseId;
//
//    @ApiModelProperty(value = "仓库名称", example = "海外仓")
//    private String warehouseName;
//
//    @ApiModelProperty(value = "是否支持销售功能", example = "0=否；1=是")
//    private Integer isSupportSalesFunction;
//
//    @ApiModelProperty(value = "是否支持盘点功能", example = "0=否；1=是")
//    private Integer isSupportInventory;


}
