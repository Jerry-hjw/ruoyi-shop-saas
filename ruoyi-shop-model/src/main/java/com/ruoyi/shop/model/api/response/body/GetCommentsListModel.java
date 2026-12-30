package com.ruoyi.shop.model.api.response.body;

import lombok.Data;

@Data
public class GetCommentsListModel {

//    private Integer totalComments;
//
//    private Integer oneStarComments;
//
//    private Integer twoStarComments;
//
//    private Integer threeStarComments;
//
//    private Integer fourStarComments;
//
//    private Integer fiveStarComments;

    private Long memberId;

    private String memberName;

    private String commentContent;

    private String icon;

    private Integer commentStar;

    private String sku;
}
