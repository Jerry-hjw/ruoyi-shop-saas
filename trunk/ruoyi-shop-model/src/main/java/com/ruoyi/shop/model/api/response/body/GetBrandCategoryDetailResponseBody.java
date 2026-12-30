package com.ruoyi.shop.model.api.response.body;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.util.List;

@ApiModel
@Data
public class GetBrandCategoryDetailResponseBody extends ResponseBody {

    private List<GetBrandCategoryDetailModel> getBrandCategoryDetail;
}
