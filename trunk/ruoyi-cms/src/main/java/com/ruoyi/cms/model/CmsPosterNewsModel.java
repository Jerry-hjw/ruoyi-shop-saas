package com.ruoyi.cms.model;

import com.baomidou.mybatisplus.annotation.IdType;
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
public class CmsPosterNewsModel implements Serializable {

private static final long serialVersionUID=1L;


    /** 主键id */
    private String idStr;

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
    @Excel(name = "消息状态" , readConverterExp = "0=,发=布，,1=,下=架")
    private String status;

    /** 创建时间 */
    private Date createTime;

    /** 发布时间 */
    @Excel(name = "发布时间" , width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date beginTime;

    /** 下架时间 */
    @Excel(name = "下架时间" , width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date endTime;

    /** 发布时间 */
    @Excel(name = "发布时间" , width = 30, dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date releaseTime;

    private String releaseTimeBegin;

    private String releaseTimeEnd;

    /** 下架时间 */
    @Excel(name = "下架时间" , width = 30, dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date offShelfTime;

    private String offShelfTimeBegin;

    private String offShelfTimeEnd;
}
