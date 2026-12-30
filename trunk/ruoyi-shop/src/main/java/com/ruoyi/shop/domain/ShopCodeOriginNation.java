package com.ruoyi.shop.domain;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.annotation.Excel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 编码表对象 shop_code_origin_nation
 *
 * @author ruoyi
 * @date 2021-09-27
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_code_origin_nation")
@KeySequence(value = "seq_shop_code_origin_nation")
public class ShopCodeOriginNation implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 国家代码
     */
    @Excel(name = "国家代码")
    private String code;

    /**
     * 国家名称
     */
    @Excel(name = "国家名称")
    private String name;

}

