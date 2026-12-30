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

/**
 * 【请填写功能名称】对象 cms_friend_link
 * 
 * @author ruoyi
 * @date 2020-10-21
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("cms_friend_link")
@KeySequence(value = "seq_cms_friend_link")
public class CmsFriendLink implements Serializable {

private static final long serialVersionUID=1L;


    /** 主鍵id */
    @TableId(value = "id")
    private Long id;

    /** 网站名称 */
    @Excel(name = "网站名称")
    private String name;

    /** 网站链接 */
    @Excel(name = "网站链接")
    private String link;

    /** 网站描述 */
    @Excel(name = "网站描述")
    private String description;

    /** 网站logo */
    @Excel(name = "网站logo")
    private String logo;

    /** 状态 */
    @Excel(name = "状态")
    private String status;;

    /** 排序 */
    private Integer sort;
}
