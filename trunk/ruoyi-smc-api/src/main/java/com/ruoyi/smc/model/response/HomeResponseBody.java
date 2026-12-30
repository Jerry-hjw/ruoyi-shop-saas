package com.ruoyi.smc.model.response;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import com.ruoyi.smc.model.SmcActivityModel;
import com.ruoyi.smc.model.SmcAdvertisementModel;
import com.ruoyi.smc.model.SmcProductListModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class HomeResponseBody extends ResponseBody {

    @ApiModelProperty(value = "佣金")
    BigDecimal commission;

    @ApiModelProperty(value = "进行中的订单佣金总合")
    BigDecimal progressCommission;

    @ApiModelProperty(value = "本月完成的订单佣金总合")
    BigDecimal MonthlyCommission;

    @ApiModelProperty(value = "本月拓展的会员数")
    Integer MonthlyMemberQty;

    @ApiModelProperty(value = "广告列表")
    List<SmcAdvertisementModel> AdvertisingList;

    @ApiModelProperty(value = "高佣商品列表")
    List<SmcProductListModel> highCommissionList;

    @ApiModelProperty(value = "精选活动列表")
    List<SmcActivityModel> activityList;

    @ApiModelProperty(value = "热销商品列表")
    List<SmcProductListModel> hotProductList;

}
