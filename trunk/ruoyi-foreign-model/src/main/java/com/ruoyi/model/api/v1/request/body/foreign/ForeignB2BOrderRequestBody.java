package com.ruoyi.model.api.v1.request.body.foreign;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.annotation.Signature;
import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @description: 内部销售单请求
 * @author: genlin.Li
 * @create: 2023-05-05 11:22
 **/
@Data
public class ForeignB2BOrderRequestBody extends RequestBody {

    /**
     *    pageNum: 1,
     *   pageSize: 10,
     *   b2bOrderStockOutId: null,
     *   createBeginTime: null,
     *   createEndTime: null,
     *   slaveWarehouseId: null,
     *   id: null,

     *   status
     *   isStockOut
     *   stockInStatus
     *  slaveWarehouseId
     *   createBeginTime: null,
     *    createEndTime: null,
     */


    /**
     * 内部销售单id
     */
    @Signature
    @ApiModelProperty(value = "b2bOrderId")
    private Long b2bOrderId;

    @Signature
    @ApiModelProperty(value = "pageNum")
    private Long pageNum;


    @Signature
    @ApiModelProperty(value = "pageSize")
    private Long pageSize;


    @Signature
    @ApiModelProperty(value = "createBeginTime")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createBeginTime;

    @Signature
    @ApiModelProperty(value = "createEndTime")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createEndTime;

    @Signature
    @ApiModelProperty(value = "slaveWarehouseId")
    private Long slaveWarehouseId;


    @Signature
    @ApiModelProperty(value = "status")
    private Long status;


    @Signature
    @ApiModelProperty(value = "isStockOut")
    private Long isStockOut;


    @Signature
    @ApiModelProperty(value = "stockInStatus")
    private Long stockInStatus;

}
