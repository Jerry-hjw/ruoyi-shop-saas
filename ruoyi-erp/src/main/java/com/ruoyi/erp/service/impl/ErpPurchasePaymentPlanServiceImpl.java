package com.ruoyi.erp.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.erp.common.enums.ErpPurchaseOrderTypeEnum;
import com.ruoyi.erp.common.enums.ErpPurchasePaymentApplyStatusEnums;
import com.ruoyi.erp.common.enums.ErpPurchasePaymentPlanStatusEnums;
import com.ruoyi.erp.service.*;
import com.ruoyi.model.domain.*;
import com.ruoyi.erp.mapper.ErpPurchasePaymentPlanMapper;
import com.ruoyi.model.ErpPurchasePaymentPlanModel;
import com.ruoyi.model.PurchasePaymentDetailsModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;


/**
 * 采购支付计划Service业务层处理
 *
 * @author ruoyi
 * @date 2023-02-15
 */
@Service
public class ErpPurchasePaymentPlanServiceImpl extends ServiceImpl<ErpPurchasePaymentPlanMapper, ErpPurchasePaymentPlan> implements IErpPurchasePaymentPlanService {

    @Autowired
    private IErpPurchaseOrderService erpPurchaseOrderService;
    @Autowired
    private IErpB2bPurchaseOrderService erpB2bPurchaseOrderService;
    @Autowired
    private IErpPurchaseOrderDetailService erpPurchaseOrderDetailService;
    @Autowired
    private IErpB2bPurchaseOrderDetailService erpB2bPurchaseOrderDetailService;
    @Autowired
    private IErpPurchasePaymentApplyService erpPurchasePaymentApplyService;
    @Value("${common.platformCurrency:HKD}")
    protected String platformCurrency;
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean saveOrUpdatePlan(PurchasePaymentDetailsModel model) {
        List<ErpPurchasePaymentPlan> modelList = JSONObject.parseArray(model.getPurchasePaymentPlanListStr(), ErpPurchasePaymentPlan.class);
        if (modelList.size() == 0) {
            throw new RuntimeException("请输入付款计划的明细!");
        }

        if(model.getOrderType().equals(ErpPurchaseOrderTypeEnum.PURCHASE.getCode())){
            ErpPurchaseOrder erpPurchaseOrder = erpPurchaseOrderService.getById(model.getPurchaseOrderId());
            if (erpPurchaseOrder==null){
                throw new RuntimeException("找不到相关的采购单!");
            }
            BigDecimal totalPlanAmount=BigDecimal.ZERO;
            for (ErpPurchasePaymentPlan erpPurchasePaymentPlan : modelList) {
                if (erpPurchasePaymentPlan.getDelFlag()==0){
                    totalPlanAmount=totalPlanAmount.add(erpPurchasePaymentPlan.getPayAmount());
                }
            }
            if (totalPlanAmount.compareTo(erpPurchaseOrder.getPayableAmount())>0){
                throw new RuntimeException("计划付款金额不能大于采购单的应付金额!");
            }
        } else {
            ErpB2bPurchaseOrder erB2bpPurchaseOrder = erpB2bPurchaseOrderService.getById(model.getPurchaseOrderId());
            if (erB2bpPurchaseOrder == null){
                throw new RuntimeException("找不到相关的内部采购单!");
            }
            BigDecimal totalPlanAmount=BigDecimal.ZERO;
            for (ErpPurchasePaymentPlan erpPurchasePaymentPlan : modelList) {
                if (erpPurchasePaymentPlan.getDelFlag()==0){
                    totalPlanAmount=totalPlanAmount.add(erpPurchasePaymentPlan.getPayAmount());
                }
            }
            if (totalPlanAmount.compareTo(erB2bpPurchaseOrder.getPayableAmount())>0){
                throw new RuntimeException("计划付款金额不能大于内部采购单的应付金额!");
            }
        }

        LambdaUpdateWrapper<ErpPurchasePaymentPlan> luw;
        for (ErpPurchasePaymentPlan erpPurchasePaymentPlan : modelList) {
            if (erpPurchasePaymentPlan.getId()==null){
                if (erpPurchasePaymentPlan.getDelFlag()==0){
                    erpPurchasePaymentPlan.setOrderType(model.getOrderType());
                    erpPurchasePaymentPlan.setPurchaseOrderId(model.getPurchaseOrderId());
                    erpPurchasePaymentPlan.setStatus(ErpPurchasePaymentPlanStatusEnums.WAITING_TO_APPROVE.getCode());
                    save(erpPurchasePaymentPlan);
                }
            }else{
                ErpPurchasePaymentPlan planItem=getById(erpPurchasePaymentPlan.getId());
                if (planItem==null){
                    throw new RuntimeException("找不到相关的采购付款计划，请刷新后再进行编辑!");
                }

                if (erpPurchasePaymentPlan.getDelFlag()==0){
                    luw = new LambdaUpdateWrapper<>();
                    luw.set(ErpPurchasePaymentPlan::getPlanPayDate, erpPurchasePaymentPlan.getPlanPayDate());
                    luw.set(ErpPurchasePaymentPlan::getPayAmount, erpPurchasePaymentPlan.getPayAmount());
                    if (planItem.getStatus().equals(ErpPurchasePaymentPlanStatusEnums.PAYING.getCode())) {
                        switch (erpPurchasePaymentPlan.getPayAmount().compareTo(planItem.getPayedAmount())) {
                            case -1:
                                throw new  RuntimeException("本次计划付款金额小于已付款金额！");
                            case 0 :
                                luw.set(ErpPurchasePaymentPlan::getStatus, ErpPurchasePaymentPlanStatusEnums.COMPLETE.getCode());
                            default:
                        }
                    }
                    luw.set(ErpPurchasePaymentPlan::getRemark, erpPurchasePaymentPlan.getRemark());
                    luw.eq(ErpPurchasePaymentPlan::getId, planItem.getId());
                    update(luw);
                }else{
                    if (planItem.getApplyAmount().compareTo(BigDecimal.ZERO)>0){
                        throw new RuntimeException("本项目已经申请付款，所以不能删除!");
                    }
                    removeById(erpPurchasePaymentPlan.getId());
                }
            }
        }
        return true;
    }

    @Override
    public List<ErpPurchasePaymentPlanModel> getPurchasePlanList(ErpPurchasePaymentPlanModel queryForm) {
        return baseMapper.getPurchasePlanList(queryForm);
    }

    @Override
    public ErpPurchasePaymentPlanModel getDetailById(Long purchaseId, Integer orderType) {
        return baseMapper.getDetailByPurchaseId(purchaseId, orderType);
    }


    @Override
    public PurchasePaymentDetailsModel getPurchasePaymentDetailsById(Long id, Integer type) {
        PurchasePaymentDetailsModel model = new PurchasePaymentDetailsModel();
        BigDecimal totalAmount = BigDecimal.ZERO;
        if(ErpPurchaseOrderTypeEnum.PURCHASE.getCode().equals(type)){
            ErpPurchaseOrder erpPurchaseOrder = erpPurchaseOrderService.getById(id);
            model.setPurchaseOrderId(id);
            model.setCurrency(erpPurchaseOrder.getCurrency());
            //总交易金额
            List<ErpPurchaseOrderDetail> detailList = erpPurchaseOrderDetailService.getPurchaseDetail(id);
            totalAmount = detailList.stream().map(i ->
                            i.getPurchasePrice().multiply(new BigDecimal(i.getPurchaseQuantity())).setScale(2, RoundingMode.HALF_UP))
                    .reduce(BigDecimal.ZERO,BigDecimal::add);
            model.setTotalAmount(totalAmount);
        } else {
            ErpB2bPurchaseOrder erpB2bPurchaseOrder = erpB2bPurchaseOrderService.getById(id);
            model.setPurchaseOrderId(id);
            model.setCurrency(erpB2bPurchaseOrder.getCurrency());
            //总交易金额
            List<ErpB2bPurchaseOrderDetail> detailList = erpB2bPurchaseOrderDetailService.getPurchaseDetail(id);
            totalAmount = detailList.stream().map(i ->
                            i.getPrice().multiply(new BigDecimal(i.getPurchaseQuantity())).setScale(2, RoundingMode.HALF_UP))
                    .reduce(BigDecimal.ZERO,BigDecimal::add);
            model.setTotalAmount(totalAmount);
        }
        //已计划付款金额
        LambdaQueryWrapper<ErpPurchasePaymentPlan> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ErpPurchasePaymentPlan::getPurchaseOrderId, id);
        lqw.eq(ErpPurchasePaymentPlan::getOrderType, type);
        lqw.orderByDesc(ErpPurchasePaymentPlan::getPlanPayDate);
        List<ErpPurchasePaymentPlanModel> planList = baseMapper.getList(id, type);

        BigDecimal paymentAmountPlan = planList.stream().map(ErpPurchasePaymentPlan::getPayAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        model.setPaymentAmountPlan(paymentAmountPlan);
        //未计划付款金额
        model.setUnPaymentAmountPlan(totalAmount.subtract(paymentAmountPlan).setScale(2, RoundingMode.HALF_UP));

        planList = planList.stream()
                .peek(item -> item.setIfExists(ifExists(item.getId()) ? 1 : 0))
                .collect(Collectors.toList());
        model.setPlanList(planList);
        return model;
    }

    private Boolean ifExists(Long paymentPlanId) {
        LambdaQueryWrapper<ErpPurchasePaymentApply> lqw = new LambdaQueryWrapper<>();
        lqw.notIn(ErpPurchasePaymentApply::getStatus, Arrays.asList(
                ErpPurchasePaymentApplyStatusEnums.REJECTED.getCode(),
                ErpPurchasePaymentApplyStatusEnums.CANCEL.getCode()));
        lqw.eq(ErpPurchasePaymentApply::getPaymentPlanId, paymentPlanId);

        return  erpPurchasePaymentApplyService.count(lqw)>0;
    }

    @Override
    @Transactional(rollbackFor = RuntimeException.class)
    public void applyPayAmount(Long id,BigDecimal payAmount) {
        ErpPurchasePaymentPlan erpPurchasePaymentPlan= getById(id);
        if (erpPurchasePaymentPlan==null){
            throw  new RuntimeException("系统错误，找不到相关数据，请和系统管理员联系！");
        }
        erpPurchasePaymentPlan.setApplyAmount(erpPurchasePaymentPlan.getApplyAmount().add(payAmount));
        if(erpPurchasePaymentPlan.getApplyAmount().compareTo(erpPurchasePaymentPlan.getPayAmount())>0){
            throw  new RuntimeException("系统数据错误，请和系统管理员联系！");
        }

        updateById(erpPurchasePaymentPlan);
    }

    @Override
    @Transactional(rollbackFor = RuntimeException.class)
    public void cancelPayAmount(Long id, BigDecimal payAmount) {
        ErpPurchasePaymentPlan erpPurchasePaymentPlan= getById(id);
        if (erpPurchasePaymentPlan==null){
            throw  new RuntimeException("系统错误，找不到相关数据，请和系统管理员联系！");
        }
        erpPurchasePaymentPlan.setApplyAmount(erpPurchasePaymentPlan.getApplyAmount().subtract(payAmount));
        if(erpPurchasePaymentPlan.getApplyAmount().compareTo(BigDecimal.ZERO)<0){
            throw  new RuntimeException("系统数据错误，请和系统管理员联系！");
        }
        updateById(erpPurchasePaymentPlan);
    }

    @Override
    public void payAmountFinish(Long id, String Currency,BigDecimal payAmount,BigDecimal exchangeRate_HKD,BigDecimal Amount_HKD) {
        ErpPurchasePaymentPlan erpPurchasePaymentPlan= getById(id);
        if (erpPurchasePaymentPlan==null){
            throw  new RuntimeException("系统错误，找不到相关数据，请和系统管理员联系！");
        }
        erpPurchasePaymentPlan.setAmountHkd(erpPurchasePaymentPlan.getAmountHkd().add(Amount_HKD));
        BigDecimal oldAmount=erpPurchasePaymentPlan.getPayedAmount();
        BigDecimal newAmount=oldAmount.add(payAmount);
        BigDecimal exchangeRateHKD;
        if (Currency.equals(platformCurrency)){
            exchangeRateHKD=BigDecimal.ONE;
        }else{
            exchangeRateHKD=oldAmount.multiply(erpPurchasePaymentPlan.getExchangeHkd()).add(exchangeRate_HKD.multiply(payAmount));
            exchangeRateHKD=exchangeRateHKD.divide(newAmount,6,RoundingMode.HALF_UP);
        }
        erpPurchasePaymentPlan.setPayedAmount(newAmount);
        erpPurchasePaymentPlan.setExchangeHkd(exchangeRateHKD);
        switch (erpPurchasePaymentPlan.getPayedAmount().compareTo(erpPurchasePaymentPlan.getPayAmount())){
            case -1:
                erpPurchasePaymentPlan.setStatus(ErpPurchasePaymentPlanStatusEnums.PAYING.getCode());
                break;
            case 0:
                erpPurchasePaymentPlan.setStatus(ErpPurchasePaymentPlanStatusEnums.COMPLETE.getCode());
                break;
            case 1:
                throw  new RuntimeException("系统数据错误，请和系统管理员联系！");
            default:
        }
        if (erpPurchasePaymentPlan.getOrderType().equals(ErpPurchaseOrderTypeEnum.PURCHASE.getCode())) {
            erpPurchaseOrderService.paymentPurchaseAmount(erpPurchasePaymentPlan.getPurchaseOrderId(), payAmount, exchangeRate_HKD, Amount_HKD);
        } else {
            erpB2bPurchaseOrderService.paymentPurchaseAmount(erpPurchasePaymentPlan.getPurchaseOrderId(), payAmount, exchangeRate_HKD, Amount_HKD);
        }
        updateById(erpPurchasePaymentPlan);
    }

    @Override
    public List<ErpPurchasePaymentPlan> getListByPurchaseID(Long purchaseID, Integer orderType){
        LambdaQueryWrapper<ErpPurchasePaymentPlan> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ErpPurchasePaymentPlan::getPurchaseOrderId, purchaseID);
        lqw.eq(ErpPurchasePaymentPlan::getOrderType, orderType);
        return list(lqw);
    }

    @Override
    public void resetPaymentPlan(Long purchaseID, Integer orderType) {
        baseMapper.resetPaymentPlan(purchaseID, orderType);
    }
}
