package com.ruoyi.shop.model.api.response.body;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import lombok.Data;

import java.util.List;

@Data
public class GetCommentsListResponseBody extends ResponseBody {

    private Integer totalComments = 0;

    private Integer oneStarComments = 0;

    private Integer twoStarComments = 0;

    private Integer threeStarComments = 0;

    private Integer fourStarComments = 0;

    private Integer fiveStarComments = 0;

    private List<GetCommentsListModel> getCommentsListModels;
}
