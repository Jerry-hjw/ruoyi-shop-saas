package com.ruoyi.shop.model.api.response.body;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import lombok.Data;

@Data
public class GetImageCodeResponseBody extends ResponseBody {

    private String img;

    private String uuid;
}
