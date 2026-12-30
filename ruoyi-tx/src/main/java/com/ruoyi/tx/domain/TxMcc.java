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
@TableName("tx_mcc")
@KeySequence(value = "seq_tx_mcc")
public class TxMcc implements Serializable {

private static final long serialVersionUID=1L;


    /** 主键Id */
    private Long id;

    /** Mcc 代码 */
    @Excel(name = "Mcc 代码")
    private String mccCode;

    /** Mcc 名称 */
    @Excel(name = "Mcc 名称")
    private String mccName;

    /** Mcc 英文名称 */
    @Excel(name = "Mcc 英文名称")
    private String mccNameEn;

    /** Mcc 分类 */
    @Excel(name = "Mcc 分类")
    private String mccType;

    /** 创建时间 */
    private Date createTime;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getMccCode() {
        return mccCode;
    }

    public void setMccCode(String mccCode) {
        this.mccCode = mccCode;
    }

    public String getMccName() {
        return mccName;
    }

    public void setMccName(String mccName) {
        this.mccName = mccName;
    }

    public String getMccNameEn() {
        return mccNameEn;
    }

    public void setMccNameEn(String mccNameEn) {
        this.mccNameEn = mccNameEn;
    }

    public String getMccType() {
        return mccType;
    }

    public void setMccType(String mccType) {
        this.mccType = mccType;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }
}
