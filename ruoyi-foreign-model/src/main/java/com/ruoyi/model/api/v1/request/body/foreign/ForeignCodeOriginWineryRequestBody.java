package com.ruoyi.model.api.v1.request.body.foreign;

import com.ruoyi.common.annotation.Signature;
import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @description:
 * @author: genlin.Li
 * @create: 2023-04-27 17:36
 **/
@Data
public class ForeignCodeOriginWineryRequestBody extends RequestBody {


    @Signature
    @ApiModelProperty(value = "code")
    private String code;

    @Signature
    @ApiModelProperty(value = "codeUuid")
    private String codeUuid;

    @Signature
    @ApiModelProperty(value = "parentUuid")
    private String parentUuid;

    @Signature
    @ApiModelProperty(value = "name")
    private String name;

    @Signature
    @ApiModelProperty(value = "englishName")
    private String englishName;

    @Signature
    @ApiModelProperty(value = "level")
    private Integer level;

}
