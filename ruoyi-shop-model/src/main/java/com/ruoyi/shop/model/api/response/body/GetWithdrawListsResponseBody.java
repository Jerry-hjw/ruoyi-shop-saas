package com.ruoyi.shop.model.api.response.body;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.model.api.v1.response.body.ResponseBody;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Data
public class GetWithdrawListsResponseBody extends ResponseBody {

   List<GetWithdrawListsModel> getWithdrawListsModelList;
}
