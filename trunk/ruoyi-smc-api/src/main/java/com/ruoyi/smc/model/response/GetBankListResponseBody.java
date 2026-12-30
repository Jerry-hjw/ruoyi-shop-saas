package com.ruoyi.smc.model.response;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import com.ruoyi.smc.model.SmcBankListModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * GetBankListResponseBody
 */
@Data
public class GetBankListResponseBody extends ResponseBody {

    @ApiModelProperty(value = "银行卡列表信息")
    private List<SmcBankListModel> BankListModels;
}
