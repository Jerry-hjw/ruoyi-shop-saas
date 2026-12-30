package com.ruoyi.shop.model.api.request.body;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.model.api.v1.request.body.RequestBody;
import lombok.Data;

import java.util.Date;

@Data
public class GetCommissionListRequestBody extends RequestBody {

    private Integer currentPage;

    private Integer pageSize;

//    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private String start;

//    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private String end;

    private Integer status;
}
