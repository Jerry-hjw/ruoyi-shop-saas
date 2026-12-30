package com.ruoyi.smc.model.response;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class NoticeDetailResponseBody extends ResponseBody {

    @ApiModelProperty(value = "通知ID",example = "1")
    private Long noticeId;

    @ApiModelProperty(value = "标题",example = "1")
    private String title;

    @ApiModelProperty(value = "内容",example = "1")
    private String content;

    @ApiModelProperty(value = "创建时间",example = "1")
    private String createDateTime;

}
