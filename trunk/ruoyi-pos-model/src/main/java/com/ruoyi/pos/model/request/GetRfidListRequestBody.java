package com.ruoyi.pos.model.request;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 *  同步RFID
 *
 * @author zhengyu
 */
@Data
public class GetRfidListRequestBody extends RequestBody {
	
    @ApiModelProperty(value = "每页数量", example = "10", required = true)
    private Integer pageSize;

    @ApiModelProperty(value = "当前页码", example = "1", required = true)
    private Integer currentPage;
    

    @ApiModelProperty(value = "仓库ID", example = "65", required = true)
    private Long warehouseId;

    @ApiModelProperty(value = "子仓库ID", example = "3", required = true)
    private Long warehouseSubId;

    @ApiModelProperty(value = "更新时间", example = "YYYY-MM-DD HH:mm:ss", required = true)
    private String updateTime;
}
