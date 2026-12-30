package com.ruoyi.shop.model.api.response.body;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

public class CancelCollectionResponseBody extends ResponseBody {

    @ApiModelProperty(value = "是否全刪除成功")
    private Boolean isAllDeleteSuccess;

    public Boolean getAllDeleteSuccess() {
        return isAllDeleteSuccess;
    }

    public void setAllDeleteSuccess(Boolean allDeleteSuccess) {
        isAllDeleteSuccess = allDeleteSuccess;
    }
}
