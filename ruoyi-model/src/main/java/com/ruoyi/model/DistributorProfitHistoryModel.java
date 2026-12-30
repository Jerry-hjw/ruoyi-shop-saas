package com.ruoyi.model;

import com.baomidou.mybatisplus.annotation.TableField;

import java.math.BigDecimal;
import java.util.Date;

public class DistributorProfitHistoryModel {

    private Long historyId;

    private Long distributorId;

    private Date createTime;

    private BigDecimal depositedAmount;

    private BigDecimal withdrawAmount;

    private Integer distributorProfitStatus;

    private Integer project;

    @TableField(exist = false)
    private String originalNo;
    @TableField(exist = false)
    private String remark;
    @TableField(exist = false)
    private Date approveTime;

    public Date getApproveTime() {
        return approveTime;
    }

    public void setApproveTime(Date approveTime) {
        this.approveTime = approveTime;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public String getOriginalNo() {
        return originalNo;
    }

    public void setOriginalNo(String originalNo) {
        this.originalNo = originalNo;
    }

    public Integer getProject() {
        return project;
    }

    public void setProject(Integer project) {
        this.project = project;
    }

    public Long getHistoryId() {
        return historyId;
    }

    public void setHistoryId(Long historyId) {
        this.historyId = historyId;
    }

    public Long getDistributorId() {
        return distributorId;
    }

    public void setDistributorId(Long distributorId) {
        this.distributorId = distributorId;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public BigDecimal getDepositedAmount() {
        return depositedAmount;
    }

    public void setDepositedAmount(BigDecimal depositedAmount) {
        this.depositedAmount = depositedAmount;
    }

    public BigDecimal getWithdrawAmount() {
        return withdrawAmount;
    }

    public void setWithdrawAmount(BigDecimal withdrawAmount) {
        this.withdrawAmount = withdrawAmount;
    }

    public Integer getDistributorProfitStatus() {
        return distributorProfitStatus;
    }

    public void setDistributorProfitStatus(Integer distributorProfitStatus) {
        this.distributorProfitStatus = distributorProfitStatus;
    }
}
