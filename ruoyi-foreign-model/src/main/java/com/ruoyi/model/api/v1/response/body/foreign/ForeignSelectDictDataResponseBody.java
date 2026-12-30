package com.ruoyi.model.api.v1.response.body.foreign;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class ForeignSelectDictDataResponseBody extends ResponseBody {


    @ApiModelProperty(value = "")
    private List<ForeignSysDictData> list;

}
