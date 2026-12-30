package com.ruoyi.shop.model.api.response.body;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import lombok.Data;

import java.util.List;

@Data
public class GetBankAccountListResponseBody extends ResponseBody {

    private List<GetBankAccountListModel> getBankAccountListModels;
}
