package com.ruoyi.shop.model;

import com.ruoyi.common.annotation.Excel;
import lombok.Data;

@Data
public class ExpressCompanyModel {

    /**快递单号*/
    @Excel(name = "快递单号")
    private String deliverySn;

    /** 名称 */
    @Excel(name = "名称")
    private Long id;
}
