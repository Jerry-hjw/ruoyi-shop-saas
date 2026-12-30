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
 * 【请填写功能名称】对象 cms_poster_news
 * 
 * @author ruoyi
 * @date 2020-09-17
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("cms_poster_news")
@KeySequence("seq_cms_poster_news")
public class CmsPosterNews implements Serializable {

private static final long serialVersionUID=1L;


    /** 主键id */
    @TableId(value = "id")
    private Long id;

    /** 海报保存地址 */
    @Excel(name = "海报保存地址")
    private String filePath;

    /** 消息内容 */
    @Excel(name = "消息内容")
    private String message;

    /** $column.columnComment */
    @Excel(name = "消息内容")
    private Integer sequence;

    /** 消息状态（0 发布， 1 下架） */
    @Excel(name = "消息状态" , readConverterExp = "0=发布，,1=下架")
    private String status;

    /** 最後修改時間 */
    private Date createTime;

    /** 创建时间 */
    private Date updateTime;

    /** 最後修改人 */
    private String updateBy;

    /** 发布时间 */
    @Excel(name = "发布时间" , width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date beginTime;

    /** 下架时间 */
    @Excel(name = "下架时间" , width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date endTime;
}
