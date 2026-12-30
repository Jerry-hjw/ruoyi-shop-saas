package com.ruoyi.shop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.shop.domain.ShopPortionReturnProductRfid;
import com.ruoyi.shop.mapper.ShopPortionReturnProductRfidMapper;
import com.ruoyi.shop.service.IShopPortionReturnProductRfidService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 退货商品Service业务层处理
 *
 * @author ruoyi
 * @date 2021-09-23
 */
@Service
public class ShopPortionReturnProductRfidServiceImpl extends ServiceImpl<ShopPortionReturnProductRfidMapper, ShopPortionReturnProductRfid> implements IShopPortionReturnProductRfidService {

    @Override
    public boolean saveByRfid(Long portionReturnProductId, String rfid) {
        ShopPortionReturnProductRfid shopPortionReturnProductRfid = new ShopPortionReturnProductRfid();
        shopPortionReturnProductRfid.setPortionReturnProductId(portionReturnProductId);
        shopPortionReturnProductRfid.setRfid(rfid);
        return this.save(shopPortionReturnProductRfid);
    }

    @Override
    public List<String> getByReturnProductId(Long returnProductId) {

        LambdaQueryWrapper<ShopPortionReturnProductRfid> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.select(ShopPortionReturnProductRfid::getRfid)
                .eq(ShopPortionReturnProductRfid::getPortionReturnProductId, returnProductId);

        List<ShopPortionReturnProductRfid> list = this.list(queryWrapper);

        if (list == null || list.isEmpty()) {
            return null;
        }
        List<String> rfidList = new ArrayList<>();
        for (ShopPortionReturnProductRfid record : list) {
            rfidList.add(record.getRfid());
        }
        return rfidList;
    }
}
