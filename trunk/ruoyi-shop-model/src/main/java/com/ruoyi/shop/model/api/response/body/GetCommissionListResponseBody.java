package com.ruoyi.shop.model.api.response.body;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import lombok.Data;

import java.util.List;

@Data
public class GetCommissionListResponseBody extends ResponseBody {

    private List<GetCommissionListModel> getCommissionListModels;

    private Long total;

}
