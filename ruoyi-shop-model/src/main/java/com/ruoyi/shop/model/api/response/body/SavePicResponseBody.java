package com.ruoyi.shop.model.api.response.body;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import lombok.Data;

@Data
public class SavePicResponseBody extends ResponseBody {

    private boolean success;

    private String picUrl;
}
