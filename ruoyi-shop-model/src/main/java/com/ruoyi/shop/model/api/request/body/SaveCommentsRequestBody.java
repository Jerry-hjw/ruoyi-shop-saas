package com.ruoyi.shop.model.api.request.body;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import com.ruoyi.shop.model.api.response.body.CommentsModel;
import lombok.Data;

import java.util.List;

@Data
public class SaveCommentsRequestBody extends RequestBody {

    private List<CommentsModel> comments;
}
