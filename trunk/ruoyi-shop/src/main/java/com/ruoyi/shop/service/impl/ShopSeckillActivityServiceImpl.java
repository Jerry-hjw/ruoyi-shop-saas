package com.ruoyi.shop.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.shop.domain.ShopSeckillActivity;
import com.ruoyi.shop.mapper.ShopSeckillActivityMapper;
import com.ruoyi.shop.service.IShopSeckillActivityService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * seckillActivityService业务层处理
 *
 * @author ruoyi
 * @date 2020-12-14
 */
@Service
public class ShopSeckillActivityServiceImpl extends ServiceImpl<ShopSeckillActivityMapper, ShopSeckillActivity> implements IShopSeckillActivityService {

    @Override
    public List<ShopSeckillActivity> getCurrentList(String pageSize, String currentPage) {
        int pageSizeIn = 8;
        int currentPageIn = 0;
        if (StringUtils.isNotEmpty(pageSize)) {
            pageSizeIn = Integer.parseInt(pageSize);
        }
        if (StringUtils.isNotEmpty(currentPage)) {
            currentPageIn = (Integer.parseInt(currentPage) - 1) * pageSizeIn;
        }
        return baseMapper.getCurrentList(pageSizeIn, currentPageIn);
    }
}
