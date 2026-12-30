package com.ruoyi.shop.model.api.response.body;

import com.baomidou.mybatisplus.annotation.TableId;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.model.api.v1.response.body.ResponseBody;
import lombok.Data;

import java.util.Date;

@Data
public class GetBankCardBinResponseBody extends ResponseBody {

    private UpopCardBinInfoModel upopCardBinInfoModel;
}
