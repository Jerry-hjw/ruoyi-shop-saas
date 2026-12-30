package com.ruoyi.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.shop.domain.ShopMemberComment;
import com.ruoyi.shop.model.CommentModel;

import java.util.List;

/**
 * 商品评论Service接口
 *
 * @author ruoyi
 * @date 2021-06-02
 */
public interface IShopMemberCommentService extends IService<ShopMemberComment> {

    List<ShopMemberComment> getShopMemberComment(ShopMemberComment shopMemberComment);

    List<CommentModel> getCommentModel(Long productId, Integer warehouseType,Integer currentPage,Integer pageSize);

    List<String> getProductArr(Long productId,Integer warehouseType,Long memberId);
}
