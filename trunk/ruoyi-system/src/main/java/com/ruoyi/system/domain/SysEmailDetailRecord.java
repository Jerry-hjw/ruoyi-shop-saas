package com.ruoyi.system.domain;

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
 * 【请填写功能名称】对象 sys_email_detail_record
 * 
 * @author ruoyi
 * @date 2021-06-23
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("sys_email_detail_record")
@KeySequence(value = "seq_sys_email_detail_record")
public class SysEmailDetailRecord implements Serializable {

private static final long serialVersionUID=1L;


    /** 主键id */
    @TableId(value = "id")
    private Long id;

    /** 状态 */
    @Excel(name = "状态")
    private Integer status;

    /** 所属邮件id */
    @Excel(name = "所属邮件id")
    private Long emailRecordId;

    /** 收件人邮箱 */
    @Excel(name = "收件人邮箱")
    private String toEmail;

    /** 发送次数 */
    @Excel(name = "发送次数")
    private Integer sendNumber;

    /** 创建时间 */
    private Date createTime;

    /** 最后发送时间 */
    @Excel(name = "最后发送时间" , width = 30, dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date lastSendTime;
}
