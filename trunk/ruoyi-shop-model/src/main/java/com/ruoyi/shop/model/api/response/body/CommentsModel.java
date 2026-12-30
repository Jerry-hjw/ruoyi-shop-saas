package com.ruoyi.shop.model.api.response.body;

import lombok.Data;

@Data
public class CommentsModel {

    private Long id;

    private Long productId;

    private Integer warehouseType;

    private String commentContent;

    private Integer commentStar;
}
