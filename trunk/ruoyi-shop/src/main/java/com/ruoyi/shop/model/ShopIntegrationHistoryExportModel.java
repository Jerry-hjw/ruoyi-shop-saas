package com.ruoyi.shop.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.annotation.Excel;
import lombok.Data;

import java.util.Date;

@Data
public class ShopIntegrationHistoryExportModel {

    @Excel(name = "会员名")
    private String memberUsername;

    @Excel(name = "变动前积分")
    private String beforeIntegration;

    @Excel(name = "存入积分")
    private String saveChangeCount;

    @Excel(name = "支出积分")
    private String expenditureChangeCount;

    @Excel(name = "变动后积分")
    private String afterIntegration;

    @Excel(name = "积分类型" , readConverterExp = "0=登录,1=评论,2=注册,3=兑换,4=购物赠送,5=退货回退,6=退货扣除,-1=管理员修改")
    private Integer sourceType;

    @Excel(name = "操作管理员")
    private String operateMan;

    @Excel(name = "时间" , dateFormat = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    @Excel(name = "备注",width = 35)
    private String operateNote;
}
