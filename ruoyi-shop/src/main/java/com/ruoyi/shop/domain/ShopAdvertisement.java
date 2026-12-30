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
 * 商城广告对象 shop_advertisement
 *
 * @author ruoyi
 * @date 2021-02-25
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_advertisement")
@KeySequence(value = "seq_shop_advertisement")
public class ShopAdvertisement implements Serializable {

private static final long serialVersionUID=1L;


    /** 广告的id */
    @TableId(value = "id")
    private Long id;

    /** 名称 */
    @Excel(name = "名称")
    private String name;

    /** 位置 */
    @Excel(name = "位置")
    private String position;

    /** 开始时间 */
    @Excel(name = "开始时间" , width = 30, dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date beginTime;

    /** 结束时间 */
    @Excel(name = "结束时间" , width = 30, dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date endTime;

    /** 状态 */
    @Excel(name = "状态")
    private String status;

    /** 图片 */
    @Excel(name = "图片")
    private String picture;

    /**
     * PC图片 【已无用 2021-12-09】
     */
    @Excel(name = "PC图片")
    private String pcPicture;

    /** 排序 */
    @Excel(name = "排序")
    private Integer sort;

    /** 种类 */
    @Excel(name = "种类")
    private String type;

    /** 内容 */
    @Excel(name = "内容")
    private String typeContent;

    /** 备注 */
    @Excel(name = "备注")
    private String remark;

    /** 创建时间 */
    private Date createTime;

    /** 点击数 */
    @Excel(name = "点击数")
    private Integer clickNum;

    /** 生成订单 */
    @Excel(name = "生成订单")
    private Integer orderNum;
}
