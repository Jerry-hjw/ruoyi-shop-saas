package com.ruoyi.shop.model.api.request.body.order;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import lombok.Data;

import java.math.BigDecimal;

/**
 * GetContentRequestBody
 *
 * @author ruoyi
 */
@Data
public class UploadCertificateRequestBody extends RequestBody {

    private Long id;

    private String remittanceOrderNo;

    private String remittanceBankAccount;

    private BigDecimal remittanceAmount;

    private String remittanceCertificate;

}
