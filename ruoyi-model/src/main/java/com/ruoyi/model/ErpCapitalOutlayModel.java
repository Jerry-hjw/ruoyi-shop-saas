package com.ruoyi.model;

import com.baomidou.mybatisplus.annotation.TableId;
import com.ruoyi.common.annotation.Excel;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @description:
 * @author: genlin.Li
 * @create: 2023-03-30 17:18
 **/

@Data
public class ErpCapitalOutlayModel implements Serializable {

    @TableId(value = "id")
    @Excel(name = "提现编号",sort = 0)
    private Long id;

    @Excel(name = "账号名称",sort = 10)
    private String accountName;

    @Excel(name = "银行名称",sort = 20)
    private String bankName;

    @Excel(name = "银行账号",sort = 30)
    private String accountNo;

    @Excel(name = "币别",sort = 40)
    private String currency;

    @Excel(name = "支出金额",sort = 50)
    private BigDecimal amount;

    @Excel(name = "状态",readConverterExp = "0=待提交,1=待审批,2=待上传,3=待复核,4=已完成,5=已拒绝,6=已中止",sort = 60)
    private Integer status;


    @Excel(name = "申请人",sort = 70)
    private String creatorName;

    @Excel(name = "申请时间 ", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss",sort = 80)
    private Date createTime;

}
