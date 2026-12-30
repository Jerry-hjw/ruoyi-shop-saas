package com.ruoyi.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.shop.domain.ShopMemberComment;
import com.ruoyi.shop.model.CommentModel;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 商品评论Mapper接口
 *
 * @author ruoyi
 * @date 2021-06-02
 */
public interface ShopMemberCommentMapper extends BaseMapper<ShopMemberComment> {

    List<ShopMemberComment> selectShopMemberCommentList(ShopMemberComment shopMemberComment);

    List<CommentModel> selectCommentModel(@Param("productId") Long productId, @Param("warehouseType") Integer warehouseType,@Param("currentPage") Integer currentPage,@Param("pageSize") Integer pageSize);

    List<String> selectProductArr(@Param("productId") Long productId, @Param("warehouseType") Integer warehouseType,@Param("memberId") Long memberId);
}
