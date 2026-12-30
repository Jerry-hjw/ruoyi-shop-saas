package com.ruoyi.shop.model.api.response.body.common;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * PrivacyPolicyResponseBody
 *
 * @author ruoyi
 */
@Data
public class GetEnumModel extends ResponseBody {

    private Integer code;

    private String name;

}
