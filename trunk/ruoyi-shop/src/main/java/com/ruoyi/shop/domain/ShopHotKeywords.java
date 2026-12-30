package com.ruoyi.shop.domain;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.annotation.Excel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * 商品搜索关键字对象 shop_hot_keywords
 *
 * @author ruoyi
 * @date 2021-05-08
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_hot_keywords")
@KeySequence(value = "seq_shop_hot_keywords")
public class ShopHotKeywords implements Serializable {

private static final long serialVersionUID=1L;


    /** $column.columnComment */
    @TableId(value = "id")
    private Long id;

    /** 创建时间 */
    private Date createTime;

    /** 关键词 */
    @Excel(name = "关键词")
    private String keyword;

    /** 总搜索次数 */
    @Excel(name = "总搜索次数")
    private Long totalNum;

    /** 现在 */
    @Excel(name = "现在" , width = 30, dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date now;

    /** 今天搜索次数 */
    @Excel(name = "今天搜索次数")
    private Long todayNum;
}
