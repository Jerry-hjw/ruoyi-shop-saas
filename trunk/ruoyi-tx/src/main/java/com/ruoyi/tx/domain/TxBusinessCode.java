package com.ruoyi.tx.domain;

import com.baomidou.mybatisplus.annotation.KeySequence;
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

/**
 * Mcc行业代码 对象 tx_mcc
 *
 * @author ruoyi
 * @date 2020-08-13
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("tx_business")
@KeySequence(value = "seq_tx_business")
public class TxBusinessCode implements Serializable {

    private static final long serialVersionUID=1L;


    /** 主键Id */
    private Long id;

    /** 业务 代码 */
    @Excel(name = "业务 代码")
    private String busCode;

    /** 业务 代码名称 */
    @Excel(name = "业务代码 名称")
    private String busName;

    @Excel(name = "交易类型")
    private String type;

    /** 创建时间 */
    private Date createTime;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getBusCode() {
        return busCode;
    }

    public void setBusCode(String busCode) {
        this.busCode = busCode;
    }

    public String getBusName() {
        return busName;
    }

    public void setBusName(String busName) {
        this.busName = busName;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }
}
