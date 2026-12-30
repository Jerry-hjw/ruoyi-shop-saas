package com.ruoyi.shop.model.api.response.body;

import com.ruoyi.model.api.v1.response.body.ResponseBody;

import java.util.List;

public class GetCategoryListResponseBody extends ResponseBody {

    List<GetCategoryListModel> productCateGoryModelList;

    public List<GetCategoryListModel> getProductCateGoryModelList() {
        return productCateGoryModelList;
    }

    public void setProductCateGoryModelList(List<GetCategoryListModel> productCateGoryModelList) {
        this.productCateGoryModelList = productCateGoryModelList;
    }
}
