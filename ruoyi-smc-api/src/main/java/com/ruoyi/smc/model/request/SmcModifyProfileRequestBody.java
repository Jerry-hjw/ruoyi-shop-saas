package com.ruoyi.smc.model.request;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class SmcModifyProfileRequestBody extends RequestBody {

    /** 用户名 */
    @ApiModelProperty(value = "用户名",example = "__REDACTED_NAME__")
    private String username;

    /** 性别：0->未知；1->男；2->女 */
    @ApiModelProperty(value = "性别",example = "0->未知；1->男；2->女")
    private Integer gender;

    /** 生日 */
    @ApiModelProperty(value = "生日",example = "2020-02-28")
    private String birthday;

    @ApiModelProperty(value = "图片")
    private String icon;

}
