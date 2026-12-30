package com.ruoyi.shop.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.shop.domain.ShopArea;
import com.ruoyi.shop.mapper.ShopAreaMapper;
import com.ruoyi.shop.model.ShopProvinceAreaModel;
import com.ruoyi.shop.service.IShopAreaService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 商城地区Service业务层处理
 *
 * @author ruoyi
 * @date 2021-03-19
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Service
public class ShopAreaServiceImpl extends ServiceImpl<ShopAreaMapper, ShopArea> implements IShopAreaService {

    private final ShopAreaMapper shopAreaMapper;

    @Override
    public List<ShopProvinceAreaModel> getArea() {
        //        List<ShopProvinceAreaModel> shopProvinceAreaModel = new ArrayList<>();
//        for (int i = 0; i < shopProvinceAreaModelList.size() + 1; i++) {
//            if (i == 0){
//                ShopProvinceAreaModel area = new ShopProvinceAreaModel();
//                area.setId(-1l);
//                area.setLabel("全国配送");
//                area.setChildren(new ArrayList<>());
//                shopProvinceAreaModel.add(area);
//            }else {
//                shopProvinceAreaModel.add(shopProvinceAreaModelList.get(i - 1));
//            }
//        }
        return shopAreaMapper.selectAreaLevel();
    }
}
