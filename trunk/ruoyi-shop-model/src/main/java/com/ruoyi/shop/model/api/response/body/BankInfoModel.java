package com.ruoyi.shop.model.api.response.body;

import com.baomidou.mybatisplus.annotation.TableId;
import com.ruoyi.common.annotation.Excel;
import lombok.Data;

import java.util.Date;

@Data
public class BankInfoModel {

    /** ID */
    private Long id;

    /** 银行代码 */
    private String code;

    /** 银行名称（英文） */
    private String nameEn;

    /** 银行名称（中文） */
    private String name;

    /** 创建时间 */
    private Date createTime;
}
