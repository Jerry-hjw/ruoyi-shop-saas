package com.ruoyi.shop.model.api.response.body.order;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class GetCertificateResponseBody extends ResponseBody {
    @ApiModelProperty(value = "订单id")
    private Long id;

    @ApiModelProperty(value = "汇款单号")
    private String remittanceOrderNo;

    @ApiModelProperty(value = "汇款银行账户")
    private String remittanceBankAccount;

    @ApiModelProperty(value = "汇款金额")
    private BigDecimal remittanceAmount;

    @ApiModelProperty(value = "凭证路径")
    private String remittanceCertificate;

    @ApiModelProperty(value = "订单状态")
    private Integer status;

    @ApiModelProperty(value = "支付类型")
    private Integer payType;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getRemittanceOrderNo() {
        return remittanceOrderNo;
    }

    public void setRemittanceOrderNo(String remittanceOrderNo) {
        this.remittanceOrderNo = remittanceOrderNo;
    }

    public String getRemittanceBankAccount() {
        return remittanceBankAccount;
    }

    public void setRemittanceBankAccount(String remittanceBankAccount) {
        this.remittanceBankAccount = remittanceBankAccount;
    }

    public BigDecimal getRemittanceAmount() {
        return remittanceAmount;
    }

    public void setRemittanceAmount(BigDecimal remittanceAmount) {
        this.remittanceAmount = remittanceAmount;
    }

    public String getRemittanceCertificate() {
        return remittanceCertificate;
    }

    public void setRemittanceCertificate(String remittanceCertificate) {
        this.remittanceCertificate = remittanceCertificate;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }
}
