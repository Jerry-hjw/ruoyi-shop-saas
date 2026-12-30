package com.ruoyi.model;

import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.annotation.Excel;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 账户流水对象 ErpAccountChangeHistoryModel
 *
 * @author ruoyi
 * @date 2021-04-15
 */
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
public class ErpAccountChangeHistoryModel implements Serializable {

    /**
     * 流水编号
     */
    @Excel(name = "流水编号")
    private String serialNo;

    @Excel(name = "账户名称", width = 30)
    private String accountName;

    /**
     * 子账户类型
     */
    @Excel(name = "子账户类型", readConverterExp = "0=冻结金额,1=可用金额")
    private Integer subAccountType;

    /**
     * 项目
     */
    @Excel(name = "项目", readConverterExp = "0=交易收款,1=交易分润,2=交易税费,3=运费,4=解冻,5=利润提现,6=冻结," +
            "7=货款,8=税费退回,9=分润退回,10=货款退回,11=运费退回,12=提现退回,13=积分抵扣,14=交易退回,15=积分抵扣退回," +
            "16=优惠券抵扣,17=优惠券抵扣退回,18=会员等级抵扣,19=会员等级抵扣退回,20=运费券抵扣,21=运费券抵扣退回,22=加盟商月结清算,23=交易手续费,24=交易手续费退回")
    private Integer project;

    /**
     * 变动前金额
     */
    @Excel(name = "变动前金额")
    private BigDecimal beforeChangeAmount;

    /**
     * 存入金额
     */
    @Excel(name = "存入金额")
    private BigDecimal depositedAmount;

    /**
     * 支出金额
     */
    @Excel(name = "支出金额")
    private BigDecimal withdrawalAmount;

    /**
     * 变动后金额
     */
    @Excel(name = "变动后金额")
    private BigDecimal afterChangeAmount;

    /**
     * 原始单据类型（0=&gt;提现，1=&gt;订单，2=&gt;退款）
     */
    @Excel(name = "原始单据类型", readConverterExp = "0=提现,1=订单,2=退款,3=内部销售")
    private Integer originalOrderType;

    /**
     * 原始单编号
     */
    @Excel(name = "原始单编号")
    private String originalNo;

    /**
     * 创建时间
     */
    @Excel(name = "创建时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /**
     * 账号类型（0=&gt;系统账号，1=&gt;分销商账号）
     */
    private Integer type;

    /**
     * 可用余额
     */
    private BigDecimal availableBalance;

    /**
     * 冻结金额
     */
    private BigDecimal frozenBalance;

    /**
     * ID
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 账号ID
     */
    private Long accountId;

    /**
     * 账号编号
     */
    private String accountNo;

    /**
     * 是否需要解冻（0=>否，1=>是））
     * 满足以下條件才需要解冻
     * 1、類型：分銷商賬戶
     * 2、子賬戶類型：凍結金額
     * 3、項目：交易分潤
     * 4、原始單類型：訂單
     * PS：定时任务会扫描所有需要解冻的流水单，满足以下条件则会进行解冻
     * 当前日期 > 确认收货日期 + 可退款时间
     */
    private Integer isNeedUnfreeze;

    /**
     * 分销商利润状态（0-收入、1-支出）
     */
    private Integer distributorProfitStatus;

    /**
     * 分销商ID
     */
    private Long distributorId;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getAccountId() {
        return accountId;
    }

    public void setAccountId(Long accountId) {
        this.accountId = accountId;
    }

    public String getSerialNo() {
        return serialNo;
    }

    public void setSerialNo(String serialNo) {
        this.serialNo = serialNo;
    }

    public Integer getSubAccountType() {
        return subAccountType;
    }

    public void setSubAccountType(Integer subAccountType) {
        this.subAccountType = subAccountType;
    }

    public Integer getProject() {
        return project;
    }

    public void setProject(Integer project) {
        this.project = project;
    }

    public BigDecimal getBeforeChangeAmount() {
        return beforeChangeAmount;
    }

    public void setBeforeChangeAmount(BigDecimal beforeChangeAmount) {
        this.beforeChangeAmount = beforeChangeAmount;
    }

    public BigDecimal getDepositedAmount() {
        return depositedAmount;
    }

    public void setDepositedAmount(BigDecimal depositedAmount) {
        this.depositedAmount = depositedAmount;
    }

    public BigDecimal getWithdrawalAmount() {
        return withdrawalAmount;
    }

    public void setWithdrawalAmount(BigDecimal withdrawalAmount) {
        this.withdrawalAmount = withdrawalAmount;
    }

    public BigDecimal getAfterChangeAmount() {
        return afterChangeAmount;
    }

    public void setAfterChangeAmount(BigDecimal afterChangeAmount) {
        this.afterChangeAmount = afterChangeAmount;
    }

    public Integer getOriginalOrderType() {
        return originalOrderType;
    }

    public void setOriginalOrderType(Integer originalOrderType) {
        this.originalOrderType = originalOrderType;
    }

    public String getOriginalNo() {
        return originalNo;
    }

    public void setOriginalNo(String originalNo) {
        this.originalNo = originalNo;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public Integer getIsNeedUnfreeze() {
        return isNeedUnfreeze;
    }

    public void setIsNeedUnfreeze(Integer isNeedUnfreeze) {
        this.isNeedUnfreeze = isNeedUnfreeze;
    }

    public Integer getDistributorProfitStatus() {
        return distributorProfitStatus;
    }

    public void setDistributorProfitStatus(Integer distributorProfitStatus) {
        this.distributorProfitStatus = distributorProfitStatus;
    }

    public String getAccountName() {
        return accountName;
    }

    public void setAccountName(String accountName) {
        this.accountName = accountName;
    }

    public String getAccountNo() {
        return accountNo;
    }

    public void setAccountNo(String accountNo) {
        this.accountNo = accountNo;
    }

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public BigDecimal getAvailableBalance() {
        return availableBalance;
    }

    public void setAvailableBalance(BigDecimal availableBalance) {
        this.availableBalance = availableBalance;
    }

    public BigDecimal getFrozenBalance() {
        return frozenBalance;
    }

    public void setFrozenBalance(BigDecimal frozenBalance) {
        this.frozenBalance = frozenBalance;
    }

    public Long getDistributorId() {
        return distributorId;
    }

    public void setDistributorId(Long distributorId) {
        this.distributorId = distributorId;
    }
}
