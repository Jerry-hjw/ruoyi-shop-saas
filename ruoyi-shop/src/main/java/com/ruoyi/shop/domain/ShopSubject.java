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
 * 专题对象 shop_subject
 * 
 * @author ruoyi
 * @date 2020-12-22
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_subject")
@KeySequence(value = "seq_shop_subject")
public class ShopSubject implements Serializable {

private static final long serialVersionUID=1L;


    /** 主键 */
    @TableId(value = "id")
    private Long id;

    /** 种类ID */
    @Excel(name = "种类ID")
    private Long categoryId;

    /** 标题 */
    @Excel(name = "标题")
    private String title;

    /** 专题主图 */
    @Excel(name = "专题主图")
    private String pic;

    /** 关联产品数量 */
    @Excel(name = "关联产品数量")
    private Long productCount;

    /** 推荐使用状态 */
    @Excel(name = "推荐使用状态")
    private Integer recommendStatus;

    /** 创建时间 */
    private Date createTime;

    /** 收集计数 */
    @Excel(name = "收集计数")
    private Long collectCount;

    /** 阅读计数 */
    @Excel(name = "阅读计数")
    private Long readCount;

    /** 评论计数 */
    @Excel(name = "评论计数")
    private Long commentCount;

    /** 画册图片用逗号分割 */
    @Excel(name = "画册图片用逗号分割")
    private String albumPics;

    /** 描述 */
    @Excel(name = "描述")
    private String description;

    /** 显示状态：0-&gt;不显示；1-&gt;显示 */
    @Excel(name = "显示状态：0-&gt;不显示；1-&gt;显示")
    private Integer showStatus;

    /** 内容 */
    @Excel(name = "内容")
    private String content;

    /** 转发数 */
    @Excel(name = "转发数")
    private Long forwardCount;

    /** 专题分类名称 */
    @Excel(name = "专题分类名称")
    private String categoryName;
}
