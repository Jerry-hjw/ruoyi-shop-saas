package com.ruoyi.shop.model;

import lombok.Data;

@Data
public class CommentModel {

    private Integer totalComments;

    private Integer oneStarComments;

    private Integer twoStarComments;

    private Integer threeStarComments;

    private Integer fourStarComments;

    private Integer fiveStarComments;

    private String memberName;

    private String commentContent;

    private String icon;

    private Integer commentStar;

    private Long memberId;
}
