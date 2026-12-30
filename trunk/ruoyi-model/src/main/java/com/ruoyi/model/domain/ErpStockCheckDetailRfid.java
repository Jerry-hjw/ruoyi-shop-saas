package com.ruoyi.model.domain;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * 调节单详情对象 erp_stock_adjust_detail
 *
 * @author ruoyi
 * @date 2021-04-14
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("erp_stock_check_detail_rfid")
@KeySequence(value = "seq_erp_stock_check_detail_rfid")
public class ErpStockCheckDetailRfid implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主鍵id
     */
    @TableId(value = "id")
    private Long id;

    private Long stockCheckDetailId;

    private String rfid;

    private Integer checkStatus;

    private Date updateTime;

}
