package com.ruoyi.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.shop.domain.ShopMemberCollection;

/**
 * 商品收藏Service接口
 *
 * @author ruoyi
 * @date 2021-03-17
 */
public interface IShopMemberCollectionService extends IService<ShopMemberCollection> {

    Integer countMemberCollection(Long memberId);

    TableDataInfo getMemberCollectionList(Long memberId, Integer type, Integer pageSize, Integer currentPage);

    Integer countMemberAllCollection(Long memberId);

    boolean deleteCollection(Long[] collectionIdArray);

    boolean deleteCollection(ShopMemberCollection deleteForm);

}
