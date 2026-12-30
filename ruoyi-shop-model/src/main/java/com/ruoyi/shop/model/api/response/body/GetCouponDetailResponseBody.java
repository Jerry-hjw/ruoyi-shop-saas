package com.ruoyi.shop.model.api.response.body;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class GetCouponDetailResponseBody extends ResponseBody {

    @ApiModelProperty(value = "优惠券类型",example = "0")
    private String type;

    @ApiModelProperty(value = "优惠券名称",example = "0")
    private String name;

    @ApiModelProperty(value = "优惠券备注",example = "0")
    private String note;

    @ApiModelProperty(value = "开始使用时间",example = "0")
    private String startTime;

    @ApiModelProperty(value = "结束使用时间",example = "0")
    private String endTime;

    @ApiModelProperty(value = "金额",example = "10")
    private BigDecimal amount;

    @ApiModelProperty(value = "使用门槛；0表示无门槛",example = "100")
    private BigDecimal minPoint;

    @ApiModelProperty(value = "使用状态",example = "0")
    private String useStatus;

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public String getStartTime() {
        return startTime;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public BigDecimal getMinPoint() {
        return minPoint;
    }

    public void setMinPoint(BigDecimal minPoint) {
        this.minPoint = minPoint;
    }

    public String getUseStatus() {
        return useStatus;
    }

    public void setUseStatus(String useStatus) {
        this.useStatus = useStatus;
    }
}
