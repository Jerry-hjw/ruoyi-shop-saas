package com.ruoyi.shop.domain;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.annotation.Excel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * 商城產品品牌对象 shop_brand
 *
 * @author ruoyi
 * @date 2020-12-11
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_brand")
@KeySequence(value = "seq_shop_brand")
public class ShopBrand implements Serializable {

private static final long serialVersionUID=1L;


    /** ID */
    @TableId(value = "id")
    private Long id;

    /** 首字母 */
    @Excel(name = "首字母")
    private String firstLetter;

    /** LOGO */
    @Excel(name = "LOGO")
    private String logo;

    /** 專區大圖 */
    @Excel(name = "專區大圖")
    private String bigPic;

    /** PC大圖 */
    @Excel(name = "PC大圖")
    private String pcBigPic;

    /** 故事 */
    @Excel(name = "故事")
    private String brandStory;

    /** 排序 */
    @Excel(name = "排序")
    private Long sort;

    /** 顯示（1：展示 0：不展示） */
    @Excel(name = "顯示" , readConverterExp = "1=：展示,0=：不展示")
    private String showStatus;

    /** 製造商（1：是製造商 0：不是製造商） */
    @Excel(name = "製造商" , readConverterExp = "1=：是製造商,0=：不是製造商")
    private String factoryStatus;

    /** 創建時間 */
    private Date createTime;

    /** 更新時間 */
    private Date updateTime;

    /** 名字 */
    @Excel(name = "名字")
    private String name;

    /** 數量 */
    @Excel(name = "數量")
    private Long productCount;

    /** 評價數 */
    @Excel(name = "評價數")
    private Long productCommentCount;
}
