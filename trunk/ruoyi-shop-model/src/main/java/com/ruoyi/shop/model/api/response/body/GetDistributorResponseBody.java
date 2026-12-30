package com.ruoyi.shop.model.api.response.body;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import lombok.Data;

@Data
public class GetDistributorResponseBody extends ResponseBody {

    private Long id;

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

    private Integer auditStatus;

}
