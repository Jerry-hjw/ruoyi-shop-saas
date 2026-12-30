package com.ruoyi.shop.model.api.response.body;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import io.swagger.annotations.ApiModelProperty;

public class AddCollectionResponseBody extends ResponseBody {

    @ApiModelProperty(value = "是否全新增成功")
    private Boolean isAddSuccess;

    public Boolean getAddSuccess() {
        return isAddSuccess;
    }

    public void setAddSuccess(Boolean addSuccess) {
        isAddSuccess = addSuccess;
    }
}
