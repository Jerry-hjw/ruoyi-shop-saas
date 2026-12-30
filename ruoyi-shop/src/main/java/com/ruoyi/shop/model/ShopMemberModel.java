package com.ruoyi.shop.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.shop.domain.ShopMember;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;

@Data
public class ShopMemberModel extends ShopMember implements Serializable {

    //促销员推荐码
    private String promoterCode;

    //促销员推荐码
    private String distributorCode;




    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date beginTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date endTime;
}
