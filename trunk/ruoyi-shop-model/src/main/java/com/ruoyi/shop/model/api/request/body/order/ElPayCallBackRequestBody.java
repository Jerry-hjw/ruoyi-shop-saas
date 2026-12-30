package com.ruoyi.shop.model.api.request.body.order;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import lombok.Data;
import org.hibernate.validator.constraints.NotEmpty;

/**
 * GetContentRequestBody
 *
 * @author ruoyi
 */
@Data
public class ElPayCallBackRequestBody extends RequestBody {

    /**
     * 賬單編號
     */
    protected String paymentId;

    /**
     * 交易狀態
     */
    protected String status;

    /**
     * 響應碼
     */
    protected String respCode;

    /**
     * 響應碼描述
     */
    protected String respMsg;

    /**
     * 清算匯率
     */
    protected String exchangeRate;

    /**
     * 清算日期
     */
    protected String settleDate;

    /**
     * 清算幣種
     */
    protected String settleCurrency;

    /**
     * 清算金額
     */
    protected String settleAmount;

    /**
     * 訂單幣種
     */
    protected String orderCurrency;

    /**
     * 訂單金額
     */
    protected String orderAmount;

    /**
     * 保留域
     */
    protected String reserved;
}
