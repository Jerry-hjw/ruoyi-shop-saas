package com.ruoyi.smc.model.request;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ApplyJoinRequestBody extends RequestBody {

    @ApiModelProperty(value = "分销商类型")
    private Integer distributeType;

    @ApiModelProperty(value = "单位名称")
    private String name;

    @ApiModelProperty(value = "联系人")
    private String contactsPerson;

    @ApiModelProperty(value = "联系电话")
    private String contactsPhone;

    @ApiModelProperty(value = "电子邮箱")
    private String email;

}
