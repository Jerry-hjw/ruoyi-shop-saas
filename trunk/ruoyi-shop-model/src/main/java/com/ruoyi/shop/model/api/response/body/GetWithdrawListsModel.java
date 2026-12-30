package com.ruoyi.shop.model.api.response.body;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
public class GetWithdrawListsModel {

    private Long id;

    private Integer status;

    private BigDecimal withdrawAmount;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date withdrawTime;
}
