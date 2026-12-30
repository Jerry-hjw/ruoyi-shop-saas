package com.ruoyi.shop.model.api.response.body.common;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * PrivacyPolicyResponseBody
 *
 * @author ruoyi
 */
@Data
public class GetEnumResponseBody extends ResponseBody {

    private List<GetEnumModel> getEnumModelList;

}
