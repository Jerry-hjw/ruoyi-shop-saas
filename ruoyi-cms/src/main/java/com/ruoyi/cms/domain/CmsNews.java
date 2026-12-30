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
import com.baomidou.mybatisplus.annotation.IdType;
import java.io.Serializable;
import java.util.Date;
import java.math.BigDecimal;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 【请填写功能名称】对象 cms_news
 *
 * @author ruoyi
 * @date 2020-11-05
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("cms_news")
@KeySequence(value = "seq_cms_news")
public class CmsNews implements Serializable {

private static final long serialVersionUID=1L;


    /** 主键id */
    @TableId(value = "id")
    private Long id;

    /** 消息内容 */
    @Excel(name = "消息内容")
    private String message;

    /** 消息状态（0 发布， 1 下架） */
    @Excel(name = "消息状态" , readConverterExp = "0=,发=布，,1=,下=架")
    private String status;

    /** 创建时间 */
    private Date createTime;

    /** 发布时间 */
    @Excel(name = "发布时间" , width = 30, dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date beginTime;

    /** 下架时间 */
    @Excel(name = "下架时间" , width = 30, dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date endTime;

    /** 消息标题 */
    @Excel(name = "消息标题")
    private String title;

    /** 所属街市 */
    @Excel(name = "所属街市")
    private String streetId;

    /** 修改时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    /**  最后修改人 */
    @Excel(name = " 最后修改人")
    private String updateBy;

    /** 内容(英文) */
    @Excel(name = "内容(英文)")
    private String messageEn;

    /** 内容(葡文) */
    @Excel(name = "内容(葡文)")
    private String messagePt;

    /** 标题(英文) */
    @Excel(name = "标题(英文)")
    private String titleEn;

    /** 标题(葡文) */
    @Excel(name = "标题(葡文)")
    private String titlePt;
}
