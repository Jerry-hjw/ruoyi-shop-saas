package com.ruoyi.cms.domain;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.Accessors;
import com.ruoyi.common.annotation.Excel;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serializable;
import java.util.Date;

/**
 * 文章对象 cms_article
 *
 * @author ruoyi
 * @date 2021-04-13
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("cms_article")
@KeySequence(value = "seq_cms_article")
public class CmsArticle implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键id
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 状态（0 发布， 1 下架）
     */
    @Excel(name = "状态", readConverterExp = "0发布，1下架")
    private Integer status;

    /**
     * 类型（0 链接， 1 文章）
     */
    @Excel(name = "类型", readConverterExp = "0链接，1文章")
    private Integer type;

    /**
     * 文章分类id
     */
    @Excel(name = "文章分类id")
    private Long articleCategoryId;

    /**
     * 标题（中）
     */
    @Excel(name = "标题", readConverterExp = "标题（中）")
    private String title;

    /**
     * 标题（英）
     */
    @Excel(name = "标题", readConverterExp = "标题（英）")
    private String titleEn;

    /**
     * 内容（中）
     */
    @Excel(name = "内容", readConverterExp = "内容（中）")
    private String content;

    /**
     * 内容（英）
     */
    @Excel(name = "内容", readConverterExp = "内容（英）")
    private String contentEn;

    /**
     * 链接
     */
    @Excel(name = "链接", readConverterExp = "链接")
    private String link;

    /**
     * 图片
     */
    private String picture;

    /**
     * 更新人
     */
    private String updateBy;

    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;
}
