package com.ruoyi.shop.model.api.response.body;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class GetBankInfoResponseBody extends ResponseBody {

    @ApiModelProperty(value = "借记卡列表")
    private List<BankInfoModel> bankInfoModelsDebit;

    @ApiModelProperty(value = "信用卡列表")
    private List<BankInfoModel> bankInfoModelsCredit;
}
