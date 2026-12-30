package com.ruoyi.shop.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.shop.domain.ShopMemberComment;
import com.ruoyi.shop.mapper.ShopMemberCommentMapper;
import com.ruoyi.shop.model.CommentModel;
import com.ruoyi.shop.service.IShopMemberCommentService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 商品评论Service业务层处理
 *
 * @author ruoyi
 * @date 2021-06-02
 */
@Service
public class ShopMemberCommentServiceImpl extends ServiceImpl<ShopMemberCommentMapper, ShopMemberComment> implements IShopMemberCommentService {


    @Override
    public List<ShopMemberComment> getShopMemberComment(ShopMemberComment shopMemberComment) {
        if (shopMemberComment.getEndTime() != null) {
            shopMemberComment.setEndTime(shopMemberComment.getEndTime().replace("00:00:00", "23:59:59"));
        }
        return baseMapper.selectShopMemberCommentList(shopMemberComment);
    }

    @Override
    public List<CommentModel> getCommentModel(Long productId, Integer warehouseType, Integer currentPage, Integer pageSize) {
        Integer currentPageInt = (currentPage - 1) * pageSize;

        return baseMapper.selectCommentModel(productId, warehouseType, currentPageInt, pageSize);
    }

    @Override
    public List<String> getProductArr(Long productId, Integer warehouseType, Long memberId) {
        return baseMapper.selectProductArr(productId, warehouseType, memberId);
    }
}
