package com.ruoyi.model.domain;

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
 * 多平台数据同步对象 erp_sync_data
 *
 * @author ruoyi
 * @date 2023-04-21
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("erp_sync_data")
@KeySequence(value = "seq_erp_sync_data")
public class ErpSyncData implements Serializable {

private static final long serialVersionUID=1L;


    /** $column.columnComment */
    @TableId(value = "id")
    private Long id;

    /** 0:新增会员 1：修改会员； */
    @Excel(name = "0:新增会员 1：修改会员；")
    private Integer syncType;

    /** 需同步的平台id */
    @Excel(name = "需同步的平台id")
    private Long platformId;

    /** 0:待同步；1：同步中；2：已同步； */
    @Excel(name = "0:待同步；1：同步中；2：已同步；")
    private Integer status;

    /** 同步对象id */
    @Excel(name = "同步对象id")
    private Long syncDataId;

    /** 修改时间 */
    @Excel(name = "修改时间" , width = 30, dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date changeTime;

    /** 同步时间 */
    @Excel(name = "同步时间" , width = 30, dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date syncTime;
}
