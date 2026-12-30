package com.ruoyi.pos.model.response;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;



@Data
public class InitPOSResponseBody extends ResponseBody {

    @ApiModelProperty(value = "是否支持盘点： 0-不支持，1-支持")
    private Integer isSupportInventory;

    @ApiModelProperty(value = "提货点 ID")
    private Long takePointId;

    @ApiModelProperty(value = "提货点名称")
    private String takePointName;

    @ApiModelProperty(value = "销售点 ID")
    private Long salesPointId;

    @ApiModelProperty(value = "销售点名称")
    private String salesPointName;

    @ApiModelProperty(value = "仓库 ID")
    private Long warehouseId;

    @ApiModelProperty(value = "仓库名称")
    private String warehouseName;

    @ApiModelProperty(value = "子仓库(销售点仓库) ID")
    private Long warehouseSubId;

    @ApiModelProperty(value = "子仓库(销售点仓库)名称")
    private String warehouseSubName;

    @ApiModelProperty(value = "销售点类型：1-直营， 2-加盟店")
    private Integer salesPointType;

}
