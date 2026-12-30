package com.ruoyi.shop.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.utils.bean.BeanUtils;
import com.ruoyi.shop.common.enums.ShopChangeExchangeStatusEnums;
import com.ruoyi.shop.domain.ShopChangeExchange;
import com.ruoyi.shop.domain.ShopChangeExchangeDetail;
import com.ruoyi.shop.mapper.ShopChangeExchangeMapper;
import com.ruoyi.shop.model.ShopChangeExchangeModel;
import com.ruoyi.shop.service.IShopChangeExchangeDetailService;
import com.ruoyi.shop.service.IShopChangeExchangeService;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;


/**
 * 汇率变动Service业务层处理
 *
 * @author ruoyi
 * @date 2023-08-30
 */
@Service
public class ShopChangeExchangeServiceImpl extends ServiceImpl<ShopChangeExchangeMapper, ShopChangeExchange> implements IShopChangeExchangeService {

    @Value("${common.platformCurrency}")
    private String platformCurrency;

    @Autowired
    private IShopChangeExchangeDetailService shopChangeExchangeDetailService;

    /**
     * 汇率单新增
     * @param model
     * @return
     */
    @Override
    public boolean saveChangeExchange(ShopChangeExchangeModel model) {
        //判断两个币种是否存在旧数据未审核的数据
        model.setCreateTime(new Date());
        ShopChangeExchange shopChangeExchange = generateShopChangeExchange(model);
        boolean result = save(shopChangeExchange);

        for (ShopChangeExchangeDetail shopChangeExchangeDetail : model.getExchangeRatelist()) {
            shopChangeExchangeDetail.setChangeExchangeId(shopChangeExchange.getId());
            shopChangeExchangeDetail.setCreateTime(new Date());
            shopChangeExchangeDetailService.save(shopChangeExchangeDetail);
        }
        return result;
    }

    /**
     * 修改汇率单
     * @param model
     * @return
     */
    @Override
    public boolean modifyChangeExchange(ShopChangeExchangeModel model) {
        if (!ShopChangeExchangeStatusEnums.PENDING_APPROVAL.getCode().equals(getById(model.getId()).getStatus())) {
            throw new RuntimeException("当前汇率单不支持修改，请刷新后重试！");
        }
        ShopChangeExchange shopChangeExchange = generateShopChangeExchange(model);
        boolean result = updateById(shopChangeExchange);

        for (ShopChangeExchangeDetail shopChangeExchangeDetail : model.getExchangeRatelist()) {
            shopChangeExchangeDetail.setChangeExchangeId(shopChangeExchange.getId());
            shopChangeExchangeDetail.setCreateTime(new Date());
            shopChangeExchangeDetailService.save(shopChangeExchangeDetail);
        }
        return result;
    }

    @Override
    public boolean approvalChangeExchange(ShopChangeExchangeModel model) {
        ShopChangeExchange changeExchange = getById(model.getId());
        if (!ShopChangeExchangeStatusEnums.PENDING_APPROVAL.getCode().equals(changeExchange.getStatus())) {
            throw new RuntimeException("当前汇率单不支持审批，请刷新后重试！");
        }

        changeExchange.setApprover(model.getApprover());
        changeExchange.setApproveTime(new Date());
        Integer status = model.getApproveStatus() == 1 ? ShopChangeExchangeStatusEnums.REJECTED.getCode() : ShopChangeExchangeStatusEnums.PENDING.getCode();
        if (model.getApproveStatus() == 1) {
            changeExchange.setRejectReason(model.getRejectReason());
        }else{
            Integer count = this.lambdaQuery()
                    .in(ShopChangeExchange::getStatus,
                            Arrays.asList(ShopChangeExchangeStatusEnums.PENDING.getCode(),
                                    ShopChangeExchangeStatusEnums.PROCESSING.getCode()))
                    .ne(ShopChangeExchange::getId, model.getId())
                    .count();
            if (count > 0) {
                throw new RuntimeException("还有其他汇率单正在等待处理或者处理中，请等待处理完成后重试！");
            }
        }
        changeExchange.setStatus(status);
        return updateById(changeExchange);
    }

    @Override
    public List<ShopChangeExchangeModel> getListByStatus(String platformCurrency, Integer status) {
       return baseMapper.getPendingList(platformCurrency, status);
    }

    @Override
    public void updateChangeExchange(Long id, Integer code) {
        this.lambdaUpdate()
                .eq(ShopChangeExchange::getId, id)
                .set(ShopChangeExchange::getStatus, code).update();
    }

    @Override
    public ShopChangeExchangeModel getModelById(Long id) {
        ShopChangeExchange changeExchange = this.getById(id);
        ShopChangeExchangeModel model = new ShopChangeExchangeModel();
        BeanUtils.copyProperties(changeExchange, model);
        List<ShopChangeExchangeDetail> detailList = shopChangeExchangeDetailService.getListById(id);
        model.setExchangeRatelist(detailList);
        return model;
    }

    @NotNull
    private ShopChangeExchange generateShopChangeExchange(ShopChangeExchangeModel model) {
        if (CollectionUtil.isEmpty(model.getExchangeRatelist())) {
            throw new RuntimeException("请添加汇率");
        }
        for (ShopChangeExchangeDetail shopChangeExchangeDetail : model.getExchangeRatelist()) {
            if (platformCurrency.equals(shopChangeExchangeDetail.getTargetCurrency())) {
                throw new RuntimeException("目标币种与平台币种相同，请重新选择目标币种");
            }
            if (Objects.isNull(shopChangeExchangeDetail.getTargetCurrency())) {
                throw new RuntimeException("目标币种不允许为空");
            }

            if (shopChangeExchangeDetail.getExchangeRate().compareTo(BigDecimal.ZERO)<=0) {
                throw new RuntimeException("换算汇率不允许小于等于0");
            }
        }
        Integer count = Math.toIntExact(model.getExchangeRatelist().stream().map(item -> item.getTargetCurrency()).distinct().count());
        if (!Objects.equals(count, model.getExchangeRatelist().size())) {
            throw new RuntimeException("目标币种重复，请检查！");
        }
        LambdaQueryWrapper<ShopChangeExchange> lqw = Wrappers.lambdaQuery();
        lqw.eq(ShopChangeExchange::getStatus, ShopChangeExchangeStatusEnums.PENDING_APPROVAL.getCode());
        if (Objects.nonNull(model.getId())) {
            lqw.ne(ShopChangeExchange::getId, model.getId());
        }
        List<ShopChangeExchange> list = this.list(lqw);
        if (!CollectionUtil.isEmpty(list)) {
            list.stream().map(item ->
                    item.setStatus(ShopChangeExchangeStatusEnums.CANCELED.getCode()))
                    .collect(Collectors.toList());
            this.updateBatchById(list);
        }
        ShopChangeExchange shopChangeExchange = new ShopChangeExchange();
        BeanUtils.copyProperties(model, shopChangeExchange);
        shopChangeExchange.setStatus(ShopChangeExchangeStatusEnums.PENDING_APPROVAL.getCode());

        if (Objects.nonNull(model.getId())) {
            LambdaQueryWrapper<ShopChangeExchangeDetail> dlqw = Wrappers.lambdaQuery();
            dlqw.eq(ShopChangeExchangeDetail::getChangeExchangeId, model.getId());
            List<ShopChangeExchangeDetail> detailList = shopChangeExchangeDetailService.list(dlqw);
            if (CollectionUtil.isNotEmpty(detailList)) {
                shopChangeExchangeDetailService.remove(dlqw);
            }
        }
        return shopChangeExchange;
    }

}
