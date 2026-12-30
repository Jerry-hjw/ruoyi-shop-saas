package com.ruoyi.shop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.utils.DateGetUtil;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.shop.domain.ShopHotKeywords;
import com.ruoyi.shop.mapper.ShopHotKeywordsMapper;
import com.ruoyi.shop.service.IShopHotKeywordsService;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 商品搜索关键字Service业务层处理
 *
 * @author ruoyi
 * @date 2021-05-08
 */
@Service
public class ShopHotKeywordsServiceImpl extends ServiceImpl<ShopHotKeywordsMapper, ShopHotKeywords> implements IShopHotKeywordsService {

    @Override
    public void handleHotKeywords(String keyword) {
        if (StringUtils.isEmpty(keyword)) {
            return;
        }
        // 热门关键字今日查询数量与总量 + 1, 时间更新为当前
        ShopHotKeywords hotKeywords = this.getByKeyword(keyword);
        // 如果为空，则往数据库添加
        if (hotKeywords == null) {
            hotKeywords = new ShopHotKeywords();
            Date now = new Date();
            hotKeywords.setCreateTime(now);
            hotKeywords.setNow(now);
            hotKeywords.setKeyword(keyword);
            hotKeywords.setTodayNum(1L);
            hotKeywords.setTotalNum(1L);
            this.save(hotKeywords);
        } else {
            // 否则更新信息
            hotKeywords.setTotalNum(hotKeywords.getTotalNum() + 1);
            // 如果 now 不为今天，清空 todayNum
            if (!DateGetUtil.getDayOfMonth().equals(DateGetUtil.getDayOfMonth(hotKeywords.getNow()))) {
                hotKeywords.setTodayNum(1L);
            } else {
                hotKeywords.setTodayNum(hotKeywords.getTodayNum() + 1);
            }
            hotKeywords.setNow(new Date());
            this.updateById(hotKeywords);
        }
    }

    @Override
    public ShopHotKeywords getByKeyword(String keyword) {
        LambdaQueryWrapper<ShopHotKeywords> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ShopHotKeywords::getKeyword, keyword);
        return this.getOne(queryWrapper);
    }

    @Override
    public List<String> getKeywords(Integer num, String orderByName) {
        return baseMapper.getKeywords(num, orderByName);
    }
}
