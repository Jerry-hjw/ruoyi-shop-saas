package com.ruoyi.model.domain;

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

/**
 * 盘点缺失RFID对象 erp_check_lack_adjust_rfid
 *
 * @author ruoyi
 * @date 2021-10-26
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("erp_check_lack_adjust_rfid")
@KeySequence(value = "seq_erp_check_lack_adjust_rfid")
public class ErpCheckLackAdjustRfid implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 调节单ID
     */
    @Excel(name = "调节单ID")
    private Long stockAdjustId;

    /**
     * RFID
     */
    @Excel(name = "RFID")
    private String rfid;

}
