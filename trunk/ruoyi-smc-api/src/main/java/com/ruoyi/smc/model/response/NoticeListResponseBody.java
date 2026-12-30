package com.ruoyi.smc.model.response;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import com.ruoyi.smc.model.SmcNoticeListModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class NoticeListResponseBody extends ResponseBody {

    @ApiModelProperty(value = "通知列表")
    List<SmcNoticeListModel> noticeList;

    @ApiModelProperty(value = "列表总数")
    Long total;
}
