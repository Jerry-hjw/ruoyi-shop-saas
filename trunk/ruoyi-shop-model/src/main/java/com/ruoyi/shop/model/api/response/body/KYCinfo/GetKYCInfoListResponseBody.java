package com.ruoyi.shop.model.api.response.body.KYCinfo;

import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.model.api.v1.response.body.ResponseBody;
import com.ruoyi.shop.model.api.response.body.KYCInfoModel;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * 实名验证响应体
 */
@Data
public class GetKYCInfoListResponseBody extends ResponseBody {
    @ApiModelProperty(value = "验证信息集合")
    List<KYCInfoModel> getKYCInfoList;
}
