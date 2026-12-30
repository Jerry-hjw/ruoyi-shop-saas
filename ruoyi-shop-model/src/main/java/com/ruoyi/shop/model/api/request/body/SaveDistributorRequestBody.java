package com.ruoyi.shop.model.api.request.body;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import lombok.Data;

@Data
public class SaveDistributorRequestBody extends RequestBody {

    private Integer distributorType;

    private String name;

    private Integer companyType;

    private String certificatesNo;

    private String certificatesPic;

    private String contactsPerson;

    private String contactsPhone;

    private String email;

    private String identityPicPositive;

    private String identityPicNegative;

    private Integer certificatesType;

    private String bankName;

    private String accountNo;

    private String accountName;
}
