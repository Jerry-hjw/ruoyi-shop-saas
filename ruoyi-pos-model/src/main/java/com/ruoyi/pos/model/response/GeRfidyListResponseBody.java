package com.ruoyi.pos.model.response;

import java.util.List;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import com.ruoyi.pos.model.PosRfidRecordModel;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 同步库存
 *
 * @author zhengyu
 */
@Data
public class GeRfidyListResponseBody extends ResponseBody {

    @ApiModelProperty(value = "RFID列表")
    private List<PosRfidRecordModel> rfidList;

    @ApiModelProperty(value = "记录总条数")
    private Long total;

}
