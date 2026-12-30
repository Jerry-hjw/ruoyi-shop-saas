package com.ruoyi.shop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.shop.common.enums.MemberCollectionType;
import com.ruoyi.shop.domain.ShopMemberCollection;
import com.ruoyi.shop.mapper.ShopMemberCollectionMapper;
import com.ruoyi.shop.model.ShopMemberCollectionModel;
import com.ruoyi.shop.service.IShopMemberCollectionService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 商品收藏Service业务层处理
 *
 * @author ruoyi
 * @date 2021-03-17
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Service
public class ShopMemberCollectionServiceImpl extends ServiceImpl<ShopMemberCollectionMapper, ShopMemberCollection> implements IShopMemberCollectionService {


    @Override
    public Integer countMemberCollection(Long memberId) {
        LambdaQueryWrapper<ShopMemberCollection> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ShopMemberCollection::getMemberId, memberId);
        return super.count(lqw);
    }

    @Override
    public Integer countMemberAllCollection(Long memberId) {
        LambdaQueryWrapper<ShopMemberCollection> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ShopMemberCollection::getMemberId, memberId);
        return super.count(lqw);
    }

    @Override
    public TableDataInfo getMemberCollectionList(Long memberId, Integer type, Integer pageSize, Integer currentPage) {
        if (pageSize != null && currentPage != null) {
            PageHelper.startPage(currentPage, pageSize);
        }

        List<ShopMemberCollectionModel> list = this.baseMapper.selectCollectionModelList(memberId, type);

        TableDataInfo rspData = new TableDataInfo();
        rspData.setRows(list);
        rspData.setTotal(new PageInfo<>(list).getTotal());
        return rspData;
    }

    @Override
    public boolean deleteCollection(Long[] collectionIdArray) {
        boolean isAllDeleteSuccess = false;
        if (collectionIdArray != null) {
            for (Long id : collectionIdArray) {
                isAllDeleteSuccess = super.removeById(id);
            }
        }
        return isAllDeleteSuccess;
    }

    @Override
    public boolean deleteCollection(ShopMemberCollection deleteForm) {

        boolean isDeleteSuccess;

        LambdaQueryWrapper<ShopMemberCollection> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ShopMemberCollection::getMemberId, deleteForm.getMemberId());

        if (deleteForm.getId() != null) {
            isDeleteSuccess = super.removeById(deleteForm.getId());
        } else {
            if (deleteForm.getType() == MemberCollectionType.NORMAL.getCode().intValue()) {
                // 普通商品
                lqw.eq(ShopMemberCollection::getWarehouseType, deleteForm.getWarehouseType());
                lqw.eq(ShopMemberCollection::getProductId, deleteForm.getProductId());
            } else if (deleteForm.getType() == MemberCollectionType.CHOSEN.getCode().intValue()) {
                // 精選活動
                lqw.eq(ShopMemberCollection::getActivityProductId, deleteForm.getActivityProductId());
            } else if (deleteForm.getType() == MemberCollectionType.SECOND_KILL.getCode().intValue()) {
                // 限時搶購
                lqw.eq(ShopMemberCollection::getSeckillProductId, deleteForm.getSeckillProductId());
            }
            isDeleteSuccess = super.remove(lqw);
        }

        return isDeleteSuccess;
    }
}