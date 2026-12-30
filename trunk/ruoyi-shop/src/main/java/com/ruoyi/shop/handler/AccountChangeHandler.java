package com.ruoyi.shop.handler;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.ruoyi.common.annotation.DLock;
import com.ruoyi.common.core.redis.CacheUtil;
import com.ruoyi.common.enums.*;
import com.ruoyi.erp.common.constant.CacheKeyConstant;
import com.ruoyi.model.domain.ErpAccount;
import com.ruoyi.model.domain.ErpAccountChangeHistory;
import com.ruoyi.erp.service.IErpAccountChangeHistoryService;
import com.ruoyi.erp.service.IErpAccountService;
import com.ruoyi.shop.common.enums.SourceTypeEnum;
import com.ruoyi.shop.domain.ShopDistributor;
import com.ruoyi.shop.domain.ShopFranchisee;
import com.ruoyi.shop.domain.ShopOrder;
import com.ruoyi.shop.domain.ShopOrderReturnApply;
import com.ruoyi.shop.model.Profit;
import com.ruoyi.shop.model.Profit2;
import com.ruoyi.shop.model.ReturnAgentProfit;
import com.ruoyi.shop.service.IShopDistributorService;
import com.ruoyi.shop.service.IShopFranchiseeService;
import com.ruoyi.shop.service.IShopOrderService;
import com.ruoyi.shop.tools.CouponTools;
import com.ruoyi.shop.utils.CommonUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.*;

/**
 * 账户变动处理组件
 *
 * @author Ben.
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Component
public class AccountChangeHandler extends Handler {

    private final Logger logger = LoggerFactory.getLogger(AccountChangeHandler.class);
    private final IErpAccountService erpAccountService;
    private final IErpAccountChangeHistoryService erpAccountChangeHistoryService;
    private final IShopOrderService orderService;
    private final ProfitHandler profitHandler;
    private final CouponTools couponTools;
    private final IShopDistributorService shopDistributorService;
    private final IShopFranchiseeService franchiseeService;
    /**
     * 生成支付单流水
     * ① 清算户            进   交易收款         -->（消费者-   清算户+）
     * ② 积分户            出   积分抵扣         -->（积分户-   清算户+）
     * ③ 优惠券户          出   优惠券抵扣       -->（优惠券户-   清算户+）
     * ④ 优惠券户          出   邮费券抵扣       -->（优惠券户-   清算户+）
     * ⑤ 会员等级抵扣户   出    会员等级抵扣    -->（会员等级抵扣户-   清算户+）
     * ⑥ 货款户            进   货款              -->（清算户-   货款户+）
     * ⑦ 税费户            进   税费              -->（清算户-   税费户+）
     * ⑧ 运费户            进   邮费              -->（清算户-   运费户+）
     * ⑨ 平台利润户        进   平台利润         -->（清算户-   平台利润户+）
     * ⑩ 分销商账户        进   利润分成         -->（平台利润户-   分销商账户+）
     * 11 二级分销商账户    进   利润分成         -->（平台利润户-   二级分销商账户+）
     *
     */
    @DLock(key = CacheKeyConstant.ACCOUNT_CHANGE)
    public synchronized void generatePayAccountChangeHistory(ShopOrder shopOrder) {

        CacheUtil.getLock(CacheKeyConstant.GENERATED_FLOW_SHEET + shopOrder.getOrderSn());
        logger.info("====生成流水加锁======="+CacheKeyConstant.GENERATED_FLOW_SHEET + shopOrder.getOrderSn());
        try{
            // 判断是否已经生成账户流水，如果已生成则不需要重新生成
            int count = this.erpAccountChangeHistoryService.count(new LambdaQueryWrapper<ErpAccountChangeHistory>()
                    .eq(ErpAccountChangeHistory::getOriginalNo, shopOrder.getOrderSn())
                    .ne(ErpAccountChangeHistory::getOriginalOrderType, OriginalOrderTypeEnum.B2B_ORDER.getCode()));
            if (count > 0) {
               return;
            }

            // 统计利润
            Profit profit = this.profitHandler.profitAll(shopOrder);

            // 流水记录 list, 计算完成后该 list 里流水记录实体按照顺序持久化到数据库
            List<ErpAccountChangeHistory> recordList = new ArrayList<>();
            HashSet<ErpAccount> accountList = new HashSet<>();
            ErpAccountChangeHistory record;

            // 平台清算户（平台收款户）
            ErpAccount platformCollectionAccount = this.erpAccountService.getSystemAccountByAccountNo(SystemAccountEnum.PLATFORM_COLLECTION_ACCOUNT.getCode());
            // 积分户
            ErpAccount platformIntegrationAccount = this.erpAccountService.getSystemAccountByAccountNo(SystemAccountEnum.PLATFORM_INTEGRATION_ACCOUNT.getCode());
            // 优惠券户
            ErpAccount platformCouponAccount = this.erpAccountService.getSystemAccountByAccountNo(SystemAccountEnum.PLATFORM_COUPON_ACCOUNT.getCode());
            // 会员等级折扣户
            ErpAccount platformMemberDiscountAccount = this.erpAccountService.getSystemAccountByAccountNo(SystemAccountEnum.PLATFORM_MEMBER_DISCOUNT_ACCOUNT.getCode());
            // 货款户
            ErpAccount paymentForGoodsAccount = this.erpAccountService.getSystemAccountByAccountNo(SystemAccountEnum.PLATFORM_PAYMENT_FOR_GOODS_ACCOUNT.getCode());
            // 税费户
            ErpAccount taxAccount = this.erpAccountService.getSystemAccountByAccountNo(SystemAccountEnum.TAX_ACCOUNT.getCode());
            // 邮费户
            ErpAccount postageAccount = this.erpAccountService.getSystemAccountByAccountNo(SystemAccountEnum.POSTAGE_ACCOUNT.getCode());
            // 平台利润户
            ErpAccount platformProfitAccount = this.erpAccountService.getSystemAccountByAccountNo(SystemAccountEnum.PLATFORM_PROFIT_ACCOUNT.getCode());
            // 分销商户
            ErpAccount distributorAccount = shopOrder.getDistributorId() == null ? null : this.erpAccountService.getDistributorAccountById(shopOrder.getDistributorId());

            // 二级分销商户
            ErpAccount secondDistributorAccount = shopOrder.getSecDistributorId() == null ? null : this.erpAccountService.getDistributorAccountById(shopOrder.getSecDistributorId());

            // 2022/3/23 加盟商利润计算
            //判断自己是否分销商
            ShopDistributor isShopDistributor = shopDistributorService.getByEffectiveMemberId(shopOrder.getMemberId());

            //判断自己是否加盟商
            ShopFranchisee isShopFranchisee =  franchiseeService.getByMemberId(shopOrder.getMemberId());



            //加盟商等级
            ShopFranchisee shopFranchisee ;
            Integer shopFranchiseeLGrade = null;


            //  一个账号的情况下 既是加盟商又是分销商

            // 既是加盟商又是分销商
            boolean isDistributorAndFranchisee = false;
            // 加盟商自己
            boolean isFranchiseeSelf = false;
            logger.info("orderSn:"+ shopOrder.getOrderSn());

            if(distributorAccount!=null && distributorAccount.getFranchiseeId()!=null) {
                shopFranchisee = franchiseeService.getById(distributorAccount.getFranchiseeId());
                if(!shopFranchisee.getStatus().equals(1) || !shopFranchisee.getAuditStatus().equals(1)) {
                    distributorAccount.setFranchiseeId(null);
                }
            }
            if(distributorAccount!=null && distributorAccount.getFranchiseeId()!=null &&
                    distributorAccount.getFranchiseeId()>0 &&
                    distributorAccount.getDistributorId()!=null &&
                    distributorAccount.getDistributorId()>0 ) {
                logger.info("一级分销商是否: 加盟商ID:"+ distributorAccount.getFranchiseeId());
                logger.info("一级分销商ID:"+ distributorAccount.getDistributorId());
                //判断是否同一人 member_id一致 既是分销商又是加盟商
                ShopDistributor shopDistributor = shopDistributorService.getById(distributorAccount.getDistributorId());
                shopFranchisee = franchiseeService.getById(distributorAccount.getFranchiseeId());
                shopFranchiseeLGrade = shopFranchisee.getType();
                if(shopDistributor.getMemberId().longValue()==shopFranchisee.getMemberId().longValue() && shopFranchisee.getStatus().equals(1) && shopFranchisee.getAuditStatus().equals(1)) {
                    //既是加盟商又是分销商
                    isDistributorAndFranchisee = true;
                }
                if(shopOrder.getMemberId().longValue()==shopFranchisee.getMemberId().longValue() && shopFranchisee.getStatus().equals(1) && shopFranchisee.getAuditStatus().equals(1)) {
                    //加盟商自己购买
                    isFranchiseeSelf = true;
                }
            }

            // 二级分销商
            //二级加盟商等级
            ShopFranchisee shopFranchiseeSec;
            Integer shopFranchiseeLGradeSec = null;
//
//            // 既是加盟商又是分销商
//            Boolean isDistributorAndFranchiseeSec = false;
//            // 加盟商自己
//            Boolean isFranchiseeSelfSec = false;
            if(secondDistributorAccount!=null && secondDistributorAccount.getFranchiseeId()!=null &&
                    secondDistributorAccount.getFranchiseeId()>0 &&
                    secondDistributorAccount.getDistributorId()!=null &&
                    secondDistributorAccount.getDistributorId()>0 ) {
                logger.info("二级分销商是否: 加盟商ID:"+ secondDistributorAccount.getFranchiseeId());
                logger.info("二级分销商ID:"+ secondDistributorAccount.getDistributorId());
                //判断是否同一人 member_id一致 既是分销商又是加盟商
//                ShopDistributor shopDistributorSec = shopDistributorService.getById(secondDistributorAccount.getDistributorId());
                shopFranchiseeSec = franchiseeService.getById(secondDistributorAccount.getFranchiseeId());
                shopFranchiseeLGradeSec = shopFranchiseeSec.getType();
            }


            // ① 清算户            进   交易收款         -->（消费者-   清算户+）
            record = this.createSystemAccountChangeHistory(platformCollectionAccount, shopOrder.getPayAmount(), ProjectEnum.TRADE_COLLECTION, OriginalOrderTypeEnum.ORDER, shopOrder.getOrderSn());
            recordList.add(record);
            accountList.add(platformCollectionAccount);

            // ② 积分户            出   积分抵扣         -->（积分户-   清算户+）
            BigDecimal integrationAmount = profit.getIntegrationAmount();
            if (integrationAmount.signum() > 0) {
                // (1).生成一条 平台积分户 ‘出金’ 记录
                record = this.createSystemAccountChangeHistory(platformIntegrationAccount, integrationAmount.negate(), ProjectEnum.INTEGRATION_DEDUCT, OriginalOrderTypeEnum.ORDER, shopOrder.getOrderSn());
                recordList.add(record);
                // (2).生成一条 平台清算户 ‘入金’ 记录
                record = this.createSystemAccountChangeHistory(platformCollectionAccount, integrationAmount, ProjectEnum.INTEGRATION_DEDUCT, OriginalOrderTypeEnum.ORDER, shopOrder.getOrderSn());
                recordList.add(record);
                // (3).更新平台积分户
                accountList.add(platformIntegrationAccount);
            }

            // ③ 优惠券户          出   优惠券抵扣       -->（优惠券户-   清算户+）
            BigDecimal couponAmount = profit.getCouponAmount();
            if (couponAmount.signum() > 0) {
                // (1).优惠券户 '出金'
                record = this.createSystemAccountChangeHistory(platformCouponAccount, couponAmount.negate(), ProjectEnum.COUPON_DEDUCT, OriginalOrderTypeEnum.ORDER, shopOrder.getOrderSn());
                recordList.add(record);
                // (2).清算户 '入金'
                record = this.createSystemAccountChangeHistory(platformCollectionAccount, couponAmount, ProjectEnum.COUPON_DEDUCT, OriginalOrderTypeEnum.ORDER, shopOrder.getOrderSn());
                recordList.add(record);
                accountList.add(platformCouponAccount);
            }

            // ④ 优惠券户          出   邮费券抵扣       -->（优惠券户-   清算户+）
            BigDecimal shipAmount = profit.getShippingProfit();
            BigDecimal shippingCouponAmount = profit.getShippingCouponAmount();
            if (shipAmount.signum() > 0 && shippingCouponAmount.signum() > 0) {
                record = this.createSystemAccountChangeHistory(platformCouponAccount, shippingCouponAmount.negate(), ProjectEnum.SHIPPING_COUPON_DEDUCT, OriginalOrderTypeEnum.ORDER, shopOrder.getOrderSn());
                recordList.add(record);
                record = this.createSystemAccountChangeHistory(platformCollectionAccount, shippingCouponAmount, ProjectEnum.SHIPPING_COUPON_DEDUCT, OriginalOrderTypeEnum.ORDER, shopOrder.getOrderSn());
                recordList.add(record);
            }

            // ⑤ 会员等级抵扣户   出    会员等级抵扣    -->（会员等级抵扣户-   清算户+）
            BigDecimal memberDiscountAmount = profit.getMemberDiscountAmount();
            if (memberDiscountAmount.signum() > 0) {
                // (1).会员等级抵扣户 '出金'
                record = this.createSystemAccountChangeHistory(platformMemberDiscountAccount, memberDiscountAmount.negate(), ProjectEnum.MEMBER_DISCOUNT, OriginalOrderTypeEnum.ORDER, shopOrder.getOrderSn());
                recordList.add(record);
                // (2).清算户 '入金'
                record = this.createSystemAccountChangeHistory(platformCollectionAccount, memberDiscountAmount, ProjectEnum.MEMBER_DISCOUNT, OriginalOrderTypeEnum.ORDER, shopOrder.getOrderSn());
                recordList.add(record);
                accountList.add(platformMemberDiscountAccount);
            }

            // ⑥ 货款户            进   货款              -->（清算户-   货款户+）
            // (1).生成一条 平台清算户 出金 记录，金额为进货款
            BigDecimal paymentForGoodsAmount = profit.getPaymentForGoods();  // 获取总货款
            record = this.createSystemAccountChangeHistory(platformCollectionAccount, paymentForGoodsAmount.negate(), ProjectEnum.TRADE_GOODS_MONEY, OriginalOrderTypeEnum.ORDER, shopOrder.getOrderSn());
            recordList.add(record);
            // (2). 生成一条 平台货款户 入金 记录，金额为进货款
            record = this.createSystemAccountChangeHistory(paymentForGoodsAccount, paymentForGoodsAmount, ProjectEnum.TRADE_GOODS_MONEY, OriginalOrderTypeEnum.ORDER, shopOrder.getOrderSn());
            recordList.add(record);
            accountList.add(paymentForGoodsAccount);

            // ⑦ 税费户            进   税费              -->（清算户-   税费户+）
            BigDecimal totalTax = profit.getTotalTax();
            // (1).生成一条平台清算户支出金额记录，金额为税费
            if (totalTax.signum() > 0) {
                record = this.createSystemAccountChangeHistory(platformCollectionAccount, totalTax.negate(), ProjectEnum.TRADE_TAX, OriginalOrderTypeEnum.ORDER, shopOrder.getOrderSn());
                recordList.add(record);
                // (2).生成一条税费专用户存入金额记录, 金额为税费
                record = this.createSystemAccountChangeHistory(taxAccount, totalTax, ProjectEnum.TRADE_TAX, OriginalOrderTypeEnum.ORDER, shopOrder.getOrderSn());
                recordList.add(record);
                accountList.add(taxAccount);
            }

            // ⑧ 运费户            进   邮费              -->（清算户-   运费户+）
            boolean isFreeShipping = profit.isFreeShipping(); //  包邮，目前写死不包邮
            if (!isFreeShipping) {
                if (shipAmount.signum() > 0) {
                    // (1).生成一条平台清算户支出金额记录，金额为平台清算户的剩余金额
                    record = this.createSystemAccountChangeHistory(platformCollectionAccount, shipAmount.negate(), ProjectEnum.POSTAGE, OriginalOrderTypeEnum.ORDER, shopOrder.getOrderSn());
                    recordList.add(record);
                    // (2).生成一条邮费专用户存入金额记录，金额为平台清算户的剩余金额
                    record = this.createSystemAccountChangeHistory(postageAccount, shipAmount, ProjectEnum.POSTAGE, OriginalOrderTypeEnum.ORDER, shopOrder.getOrderSn());
                    recordList.add(record);
                    accountList.add(postageAccount);
                }
            }

            // ⑨ 平台利润户        进   平台利润         -->（清算户-   平台利润户+）
            int totalProfit = profit.getTotalProfit().signum();
            logger.info("~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~ 平台利润户 开始【OrderSn : " + shopOrder.getOrderSn() + "】");
            logger.info("~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~ 利润 signum : " + totalProfit);
            logger.info("~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~ 利润" + profit.getTotalProfit());
            if (totalProfit > 0) {
                logger.info("~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~ 正流水 开始");
                // (1).生成一条平台清算户支出金额记录，金额为总利润
                record = this.createSystemAccountChangeHistory(platformCollectionAccount, profit.getTotalProfit().abs().negate(), ProjectEnum.TRADE_PROFIT, OriginalOrderTypeEnum.ORDER, shopOrder.getOrderSn());
                recordList.add(record);
                // (2).生成一条平台利润户存入金额记录，金额为总利润，如果为负则生成的是：平台利润户支出记录
                record = this.createSystemAccountChangeHistory(platformProfitAccount, profit.getTotalProfit(), ProjectEnum.TRADE_PROFIT, OriginalOrderTypeEnum.ORDER, shopOrder.getOrderSn());
                recordList.add(record);
                accountList.add(platformProfitAccount);
                logger.info("~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~ 正流水 结束");
            } else if (totalProfit < 0) {
                logger.info("~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~ 负流水 开始");
                // 1、平台利润户 出
                record = this.createSystemAccountChangeHistory(platformProfitAccount, profit.getTotalProfit(), ProjectEnum.TRADE_PROFIT, OriginalOrderTypeEnum.ORDER, shopOrder.getOrderSn());
                recordList.add(record);
                accountList.add(platformProfitAccount);
                // 2、平台收款户 进
                record = this.createSystemAccountChangeHistory(platformCollectionAccount, profit.getTotalProfit().abs(), ProjectEnum.TRADE_PROFIT, OriginalOrderTypeEnum.ORDER, shopOrder.getOrderSn());
                recordList.add(record);
                logger.info("~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~ 负流水 开始");
            }
            logger.info("~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~ 平台利润户 结束");

            // ⑩ 分销商账户      进   利润分成         -->（平台利润户-   分销商利账户+）
            // 若存在分销商，生成分销商 利润 流水记录

            logger.info("~~~~~~~~~~~~~~~~~~~~~~~~分销商&加盟商分成计算~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~");
            logger.info("订单OrderSn: "+shopOrder.getOrderSn());

            // 2022/4/15  10:19 所有二级加盟商或二级分销商 只能获取二级分佣
            if(secondDistributorAccount!=null) {
                ReturnAgentProfit returnSecondAgentProfitResult = this.membershipPriceSubFranchisePriceOrDivided(profit,shopFranchiseeLGradeSec,DividedIntoeNnum.ORDERD_IVIDEDINTO.getCode(),DividedIntoeNnum.SECONDARY.getCode(),shopOrder);

                if (returnSecondAgentProfitResult.getAgentProfit().signum() != 0) {
                    // (1).利润户    出，金额为 二级分销商分润
                    record = this.createSystemAccountChangeHistory(platformProfitAccount, returnSecondAgentProfitResult.getAgentProfit().negate(), ProjectEnum.TRADE_PROFIT, OriginalOrderTypeEnum.ORDER, shopOrder.getOrderSn());
                    recordList.add(record);
                    // (2).分销商户 进 ，金额为 二级分销商利润
                    record = this.createDistributorAccountChangeHistory(secondDistributorAccount, returnSecondAgentProfitResult.getAgentProfit(), SubAccountTypeEnum.FROZEN_BALANCE, ProjectEnum.TRADE_PROFIT, OriginalOrderTypeEnum.ORDER, shopOrder.getOrderSn(),returnSecondAgentProfitResult.getDistributorAmount(),returnSecondAgentProfitResult.getFranchiseAmount());
                    recordList.add(record);
                    accountList.add(secondDistributorAccount);

                    // 设置二级分销商利润
                    shopOrder.setSecondDistributorProfit(returnSecondAgentProfitResult.getAgentProfit());
                    this.orderService.updateById(shopOrder);
                }
            }



            // 2022/3/29 一级新逻辑
            //加盟商A逻辑  如果（一级是加盟商+分销商 一级是自己）
            if(isDistributorAndFranchisee && isFranchiseeSelf && secondDistributorAccount == null) {
                //如果（一级是加盟商 一级是自己） 没有二级 没有分成
                    //  2022/3/29   没有分成
                    logger.info("======加盟商A逻辑: 没有分成=====");
                    // 持久化到数据库
                    this.erpAccountService.updateBatchById(accountList);
                    this.erpAccountChangeHistoryService.saveBatch(recordList);
                    return;
            }

            //  2022/3/29  会员B 的流程 一级是加盟商+分销商  如果一级只是分销商呢？
            //会员B  如果（一级是加盟商+分销商  并且一级不是自己）
            if(isDistributorAndFranchisee  && !isFranchiseeSelf) {
                //如果自己不是加盟商并且不是分销商并且没有二级
                if(isShopDistributor==null  && isShopFranchisee==null && secondDistributorAccount == null) {
                    //一级 （会员价-加盟价）
                    //2022/3/29  11:05 bo   一级 （会员价-加盟价）
                        logger.info("======会员B逻辑: 一级 （会员价-加盟价）=====");
                        ReturnAgentProfit returnAgentProfitResult =  this.membershipPriceSubFranchisePriceOrDivided(profit,shopFranchiseeLGrade,DividedIntoeNnum.MEMBERPRICE_MINUS_AFFILIATEPRICE.getCode(),DividedIntoeNnum.PRIMARY.getCode(),shopOrder);
                        // (1).利润户 出，金额为 分销商利润
                        record = this.createSystemAccountChangeHistory(platformProfitAccount, returnAgentProfitResult.getAgentProfit().negate(), ProjectEnum.TRADE_PROFIT, OriginalOrderTypeEnum.ORDER, shopOrder.getOrderSn());
                        recordList.add(record);
                        // (2).分销商户 进 ，金额为 分销商利润
                        record = this.createDistributorAccountChangeHistory(distributorAccount, returnAgentProfitResult.getAgentProfit(), SubAccountTypeEnum.FROZEN_BALANCE, ProjectEnum.TRADE_PROFIT, OriginalOrderTypeEnum.ORDER, shopOrder.getOrderSn(),returnAgentProfitResult.getDistributorAmount(),returnAgentProfitResult.getFranchiseAmount());
                        recordList.add(record);
                        accountList.add(distributorAccount);

                        // 设置分销商利润
                        shopOrder.setDistributorProfit(returnAgentProfitResult.getAgentProfit());
                        this.orderService.updateById(shopOrder);
                        // 持久化到数据库
                        this.erpAccountService.updateBatchById(accountList);
                        this.erpAccountChangeHistoryService.saveBatch(recordList);
                        return;
                }
            }
            // 2022/3/29  17:11 bo 分销商C逻辑
            //分销商C  如果（一级是分销商 不是加盟商 ）
            if(distributorAccount!=null && distributorAccount.getDistributorId()!=null && distributorAccount.getFranchiseeId()==null) {
                //如果一级是自己
                if(isShopDistributor!=null && isShopDistributor.getId().equals(distributorAccount.getDistributorId())) {
                    //一级获得订单分成比例
                        logger.info("======分销商C逻辑 一级是自己: 一级 （订单分成比例）=====");
                        ReturnAgentProfit returnAgentProfitResult =  this.membershipPriceSubFranchisePriceOrDivided(profit,shopFranchiseeLGrade,DividedIntoeNnum.ORDERD_IVIDEDINTO.getCode(),DividedIntoeNnum.PRIMARY.getCode(),shopOrder);
                        // (1).利润户 出，金额为 分销商利润
                        record = this.createSystemAccountChangeHistory(platformProfitAccount, returnAgentProfitResult.getAgentProfit().negate(), ProjectEnum.TRADE_PROFIT, OriginalOrderTypeEnum.ORDER, shopOrder.getOrderSn());
                        recordList.add(record);
                        // (2).分销商户 进 ，金额为 分销商利润
                        record = this.createDistributorAccountChangeHistory(distributorAccount, returnAgentProfitResult.getAgentProfit(), SubAccountTypeEnum.FROZEN_BALANCE, ProjectEnum.TRADE_PROFIT, OriginalOrderTypeEnum.ORDER, shopOrder.getOrderSn(),returnAgentProfitResult.getDistributorAmount(),returnAgentProfitResult.getFranchiseAmount());
                        recordList.add(record);
                        accountList.add(distributorAccount);
                        // 设置分销商利润
                        shopOrder.setDistributorProfit(returnAgentProfitResult.getAgentProfit());
                        this.orderService.updateById(shopOrder);

                        // 持久化到数据库
                        this.erpAccountService.updateBatchById(accountList);
                        this.erpAccountChangeHistoryService.saveBatch(recordList);
                        return;

                }
                // : 2022/3/29  分销商C流程 分销商自己购买
                //如果一级不是自己
                if(isShopDistributor!=null && !isShopDistributor.getId().equals(distributorAccount.getDistributorId())) {
                    //一级获得订单分成比例
                        logger.info("======分销商C逻辑 一级不是自己: 一级 （订单分成比例）=====");
                        ReturnAgentProfit returnAgentProfitResult =  this.membershipPriceSubFranchisePriceOrDivided(profit,shopFranchiseeLGrade,DividedIntoeNnum.ORDERD_IVIDEDINTO.getCode(),DividedIntoeNnum.PRIMARY.getCode(),shopOrder);
                        // (1).利润户 出，金额为 分销商利润
                        record = this.createSystemAccountChangeHistory(platformProfitAccount, returnAgentProfitResult.getAgentProfit().negate(), ProjectEnum.TRADE_PROFIT, OriginalOrderTypeEnum.ORDER, shopOrder.getOrderSn());
                        recordList.add(record);
                        // (2).分销商户 进 ，金额为 分销商利润
                        record = this.createDistributorAccountChangeHistory(distributorAccount, returnAgentProfitResult.getAgentProfit(), SubAccountTypeEnum.FROZEN_BALANCE, ProjectEnum.TRADE_PROFIT, OriginalOrderTypeEnum.ORDER, shopOrder.getOrderSn(),returnAgentProfitResult.getDistributorAmount(),returnAgentProfitResult.getFranchiseAmount());
                        recordList.add(record);
                        accountList.add(distributorAccount);

                        // 设置分销商利润
                        shopOrder.setDistributorProfit(returnAgentProfitResult.getAgentProfit());
                        this.orderService.updateById(shopOrder);

                        // 持久化到数据库
                        this.erpAccountService.updateBatchById(accountList);
                        this.erpAccountChangeHistoryService.saveBatch(recordList);
                        return;
                }

                // : 2022/3/29  分销商C流程 会员购买
                if(isShopDistributor==null && isShopFranchisee==null) {
                    //一级获得订单分成比例
                    logger.info("======分销商C逻辑 一级不是自己: 一级 （订单分成比例）=====");
                    ReturnAgentProfit returnAgentProfitResult =  this.membershipPriceSubFranchisePriceOrDivided(profit,shopFranchiseeLGrade,DividedIntoeNnum.ORDERD_IVIDEDINTO.getCode(),DividedIntoeNnum.PRIMARY.getCode(),shopOrder);
                    // (1).利润户 出，金额为 分销商利润
                    record = this.createSystemAccountChangeHistory(platformProfitAccount, returnAgentProfitResult.getAgentProfit().negate(), ProjectEnum.TRADE_PROFIT, OriginalOrderTypeEnum.ORDER, shopOrder.getOrderSn());
                    recordList.add(record);
                    // (2).分销商户 进 ，金额为 分销商利润
                    record = this.createDistributorAccountChangeHistory(distributorAccount, returnAgentProfitResult.getAgentProfit(), SubAccountTypeEnum.FROZEN_BALANCE, ProjectEnum.TRADE_PROFIT, OriginalOrderTypeEnum.ORDER, shopOrder.getOrderSn(),returnAgentProfitResult.getDistributorAmount(),returnAgentProfitResult.getFranchiseAmount());
                    recordList.add(record);
                    accountList.add(distributorAccount);

                    // 设置分销商利润
                    shopOrder.setDistributorProfit(returnAgentProfitResult.getAgentProfit());
                    this.orderService.updateById(shopOrder);

                    // 持久化到数据库
                    this.erpAccountService.updateBatchById(accountList);
                    this.erpAccountChangeHistoryService.saveBatch(recordList);
                    return;
                }
            }


            //加盟商E
            //不是自己在购买 （自己不是一级 并且没有二级）
            if(isDistributorAndFranchisee && !isFranchiseeSelf && secondDistributorAccount == null) {
               // 一级  （分成比例）
                logger.info("======加盟商E 逻辑 是自己在购买 （自己不是一级 并且没有二级）: 一级 （分成比例））=====");
                ReturnAgentProfit returnAgentProfitResult =  this.membershipPriceSubFranchisePriceOrDivided(profit,shopFranchiseeLGrade,DividedIntoeNnum.ORDERD_IVIDEDINTO.getCode(),DividedIntoeNnum.PRIMARY.getCode(),shopOrder);
                // (1).利润户 出，金额为 分销商利润
                record = this.createSystemAccountChangeHistory(platformProfitAccount, returnAgentProfitResult.getAgentProfit().negate(), ProjectEnum.TRADE_PROFIT, OriginalOrderTypeEnum.ORDER, shopOrder.getOrderSn());
                recordList.add(record);
                // (2).分销商户 进 ，金额为 分销商利润
                record = this.createDistributorAccountChangeHistory(distributorAccount, returnAgentProfitResult.getAgentProfit(), SubAccountTypeEnum.FROZEN_BALANCE, ProjectEnum.TRADE_PROFIT, OriginalOrderTypeEnum.ORDER, shopOrder.getOrderSn(),returnAgentProfitResult.getDistributorAmount(),returnAgentProfitResult.getFranchiseAmount());
                recordList.add(record);
                accountList.add(distributorAccount);

                // 设置分销商利润
                shopOrder.setDistributorProfit(returnAgentProfitResult.getAgentProfit());
                this.orderService.updateById(shopOrder);
                // 持久化到数据库
                this.erpAccountService.updateBatchById(accountList);
                this.erpAccountChangeHistoryService.saveBatch(recordList);
                return;
            }

            //加盟商E
            //不是自己在购买 （自己是一级 并且有二级）
            if(isDistributorAndFranchisee && !isFranchiseeSelf && secondDistributorAccount != null) {
                //一级 （会员价-加盟价）
                    logger.info("======加盟商E 逻辑 不是自己在购买: 一级 （会员价-加盟价）=====");
                    ReturnAgentProfit returnAgentProfitResult =  this.membershipPriceSubFranchisePriceOrDivided(profit,shopFranchiseeLGrade,DividedIntoeNnum.MEMBERPRICE_MINUS_AFFILIATEPRICE.getCode(), DividedIntoeNnum.PRIMARY.getCode(),shopOrder);
                    // (1).利润户 出，金额为 分销商利润
                    record = this.createSystemAccountChangeHistory(platformProfitAccount, returnAgentProfitResult.getAgentProfit().negate(), ProjectEnum.TRADE_PROFIT, OriginalOrderTypeEnum.ORDER, shopOrder.getOrderSn());
                    recordList.add(record);
                    // (2).分销商户 进 ，金额为 分销商利润
                    record = this.createDistributorAccountChangeHistory(distributorAccount, returnAgentProfitResult.getAgentProfit(), SubAccountTypeEnum.FROZEN_BALANCE, ProjectEnum.TRADE_PROFIT, OriginalOrderTypeEnum.ORDER, shopOrder.getOrderSn(),returnAgentProfitResult.getDistributorAmount(),returnAgentProfitResult.getFranchiseAmount());
                    recordList.add(record);
                    accountList.add(distributorAccount);

                    // 设置分销商利润
                    shopOrder.setDistributorProfit(returnAgentProfitResult.getAgentProfit());
                    this.orderService.updateById(shopOrder);

                    // 持久化到数据库
                    this.erpAccountService.updateBatchById(accountList);
                    this.erpAccountChangeHistoryService.saveBatch(recordList);
                    return;
            }

            this.erpAccountService.updateBatchById(accountList);
            this.erpAccountChangeHistoryService.saveBatch(recordList);

        } catch (Exception e) {
            logger.info("====生成流水报错=====");
            logger.error(ExceptionUtils.getStackTrace(e));
            throw new RuntimeException(e);
        } finally {
            logger.info("====生成流水解锁====="+CacheKeyConstant.GENERATED_FLOW_SHEET + shopOrder.getOrderSn());
            CacheUtil.unlock(CacheKeyConstant.GENERATED_FLOW_SHEET + shopOrder.getOrderSn());
        }

    }


    @DLock(key = CacheKeyConstant.ACCOUNT_CHANGE)
    public synchronized void generatePayAccountChangeHistory2(ShopOrder shopOrder) {

        CacheUtil.getLock(CacheKeyConstant.GENERATED_FLOW_SHEET + shopOrder.getOrderSn());
        logger.info("====生成流水加锁======="+CacheKeyConstant.GENERATED_FLOW_SHEET + shopOrder.getOrderSn());
        try{
            // 判断是否已经生成账户流水，如果已生成则不需要重新生成
            int count = this.erpAccountChangeHistoryService.count(new LambdaQueryWrapper<ErpAccountChangeHistory>()
                    .eq(ErpAccountChangeHistory::getOriginalNo, shopOrder.getOrderSn())
                    .ne(ErpAccountChangeHistory::getOriginalOrderType, OriginalOrderTypeEnum.B2B_ORDER.getCode()));
            if (count > 0) {
                return;
            }

            // 统计利润
            Profit2 profit = this.profitHandler.profitAll2(shopOrder);

            // 流水记录 list, 计算完成后该 list 里流水记录实体按照顺序持久化到数据库
            List<ErpAccountChangeHistory> recordList = new ArrayList<>();
            HashSet<ErpAccount> accountList = new HashSet<>();
            ErpAccountChangeHistory record;

            // 平台清算户（平台收款户）
            ErpAccount platformCollectionAccount = this.erpAccountService.getSystemAccountByAccountNo(SystemAccountEnum.PLATFORM_COLLECTION_ACCOUNT.getCode());
            // 积分户
            ErpAccount platformIntegrationAccount = this.erpAccountService.getSystemAccountByAccountNo(SystemAccountEnum.PLATFORM_INTEGRATION_ACCOUNT.getCode());
            // 渠道手续费户
            ErpAccount platformChargeAccount = this.erpAccountService.getSystemAccountByAccountNo(SystemAccountEnum.PLATFORM_CHARGE_ACCOUNT.getCode());
            // 优惠券户
            ErpAccount platformCouponAccount = this.erpAccountService.getSystemAccountByAccountNo(SystemAccountEnum.PLATFORM_COUPON_ACCOUNT.getCode());
            // 会员等级折扣户
            ErpAccount platformMemberDiscountAccount = this.erpAccountService.getSystemAccountByAccountNo(SystemAccountEnum.PLATFORM_MEMBER_DISCOUNT_ACCOUNT.getCode());
            // 货款户
            ErpAccount paymentForGoodsAccount = this.erpAccountService.getSystemAccountByAccountNo(SystemAccountEnum.PLATFORM_PAYMENT_FOR_GOODS_ACCOUNT.getCode());
            // 税费户
            ErpAccount taxAccount = this.erpAccountService.getSystemAccountByAccountNo(SystemAccountEnum.TAX_ACCOUNT.getCode());
            // 邮费户
            ErpAccount postageAccount = this.erpAccountService.getSystemAccountByAccountNo(SystemAccountEnum.POSTAGE_ACCOUNT.getCode());
            // 平台利润户
            ErpAccount platformProfitAccount = this.erpAccountService.getSystemAccountByAccountNo(SystemAccountEnum.PLATFORM_PROFIT_ACCOUNT.getCode());

            logger.info("orderSn:"+ shopOrder.getOrderSn());

            // ① 清算户            进   交易收款         -->（消费者-   清算户+）
            record = this.createSystemAccountChangeHistory(platformCollectionAccount, shopOrder.getPayAmount(), ProjectEnum.TRADE_COLLECTION, OriginalOrderTypeEnum.ORDER, shopOrder.getOrderSn());
            recordList.add(record);
            accountList.add(platformCollectionAccount);

            // ② 积分户            出   积分抵扣         -->（积分户-   清算户+）
            BigDecimal integrationAmount = profit.getIntegrationAmount();
            if (integrationAmount.signum() > 0) {
                // (1).生成一条 平台积分户 ‘出金’ 记录
                record = this.createSystemAccountChangeHistory(platformIntegrationAccount, integrationAmount.negate(), ProjectEnum.INTEGRATION_DEDUCT, OriginalOrderTypeEnum.ORDER, shopOrder.getOrderSn());
                recordList.add(record);
                // (2).生成一条 平台清算户 ‘入金’ 记录
                record = this.createSystemAccountChangeHistory(platformCollectionAccount, integrationAmount, ProjectEnum.INTEGRATION_DEDUCT, OriginalOrderTypeEnum.ORDER, shopOrder.getOrderSn());
                recordList.add(record);
                // (3).更新平台积分户
                accountList.add(platformIntegrationAccount);
            }


            // ② 渠道手续费户    出   手续费         -->（手续费户-   清算户+）
            BigDecimal chargeAmount = profit.getChargeAmount();
            if (chargeAmount.signum() > 0){
                record = this.createSystemAccountChangeHistory(platformCollectionAccount, chargeAmount.negate(), ProjectEnum.CHARGE, OriginalOrderTypeEnum.ORDER, shopOrder.getOrderSn());
                recordList.add(record);
                record = this.createSystemAccountChangeHistory(platformChargeAccount, chargeAmount, ProjectEnum.CHARGE, OriginalOrderTypeEnum.ORDER, shopOrder.getOrderSn());
                recordList.add(record);
                // (3).更新平台积分户
                accountList.add(platformChargeAccount);
            }


            // ③ 优惠券户          出   优惠券抵扣       -->（优惠券户-   清算户+）
            BigDecimal couponAmount = profit.getCouponAmount();
            if (couponAmount.signum() > 0) {
                // (1).优惠券户 '出金'
                record = this.createSystemAccountChangeHistory(platformCouponAccount, couponAmount.negate(), ProjectEnum.COUPON_DEDUCT, OriginalOrderTypeEnum.ORDER, shopOrder.getOrderSn());
                recordList.add(record);
                // (2).清算户 '入金'
                record = this.createSystemAccountChangeHistory(platformCollectionAccount, couponAmount, ProjectEnum.COUPON_DEDUCT, OriginalOrderTypeEnum.ORDER, shopOrder.getOrderSn());
                recordList.add(record);
                accountList.add(platformCouponAccount);
            }

            // ④ 优惠券户          出   邮费券抵扣       -->（优惠券户-   清算户+）
            BigDecimal shipAmount = profit.getShippingProfit();
            BigDecimal shippingCouponAmount = profit.getShippingCouponAmount();
            if (shipAmount.signum() > 0 && shippingCouponAmount.signum() > 0) {
                record = this.createSystemAccountChangeHistory(platformCouponAccount, shippingCouponAmount.negate(), ProjectEnum.SHIPPING_COUPON_DEDUCT, OriginalOrderTypeEnum.ORDER, shopOrder.getOrderSn());
                recordList.add(record);
                record = this.createSystemAccountChangeHistory(platformCollectionAccount, shippingCouponAmount, ProjectEnum.SHIPPING_COUPON_DEDUCT, OriginalOrderTypeEnum.ORDER, shopOrder.getOrderSn());
                recordList.add(record);
            }

            // ⑤ 会员等级抵扣户   出    会员等级抵扣    -->（会员等级抵扣户-   清算户+）
            BigDecimal memberDiscountAmount = profit.getMemberDiscountAmount();
            if (memberDiscountAmount.signum() > 0) {
                // (1).会员等级抵扣户 '出金'
                record = this.createSystemAccountChangeHistory(platformMemberDiscountAccount, memberDiscountAmount.negate(), ProjectEnum.MEMBER_DISCOUNT, OriginalOrderTypeEnum.ORDER, shopOrder.getOrderSn());
                recordList.add(record);
                // (2).清算户 '入金'
                record = this.createSystemAccountChangeHistory(platformCollectionAccount, memberDiscountAmount, ProjectEnum.MEMBER_DISCOUNT, OriginalOrderTypeEnum.ORDER, shopOrder.getOrderSn());
                recordList.add(record);
                accountList.add(platformMemberDiscountAccount);
            }

            // ⑥ 货款户            进   货款              -->（清算户-   货款户+）
            // (1).生成一条 平台清算户 出金 记录，金额为进货款
            BigDecimal paymentForGoodsAmount = profit.getPaymentForGoods();  // 获取总货款
            record = this.createSystemAccountChangeHistory(platformCollectionAccount, paymentForGoodsAmount.negate(), ProjectEnum.TRADE_GOODS_MONEY, OriginalOrderTypeEnum.ORDER, shopOrder.getOrderSn());
            recordList.add(record);
            // (2). 生成一条 平台货款户 入金 记录，金额为进货款
            record = this.createSystemAccountChangeHistory(paymentForGoodsAccount, paymentForGoodsAmount, ProjectEnum.TRADE_GOODS_MONEY, OriginalOrderTypeEnum.ORDER, shopOrder.getOrderSn());
            recordList.add(record);
            accountList.add(paymentForGoodsAccount);

            // ⑦ 税费户            进   税费              -->（清算户-   税费户+）
            BigDecimal totalTax = profit.getTotalTax();
            // (1).生成一条平台清算户支出金额记录，金额为税费
            if (totalTax.signum() > 0) {
                record = this.createSystemAccountChangeHistory(platformCollectionAccount, totalTax.negate(), ProjectEnum.TRADE_TAX, OriginalOrderTypeEnum.ORDER, shopOrder.getOrderSn());
                recordList.add(record);
                // (2).生成一条税费专用户存入金额记录, 金额为税费
                record = this.createSystemAccountChangeHistory(taxAccount, totalTax, ProjectEnum.TRADE_TAX, OriginalOrderTypeEnum.ORDER, shopOrder.getOrderSn());
                recordList.add(record);
                accountList.add(taxAccount);
            }

            // ⑧ 运费户            进   邮费              -->（清算户-   运费户+）
            boolean isFreeShipping = profit.isFreeShipping(); //  包邮，目前写死不包邮
            if (!isFreeShipping) {
                if (shipAmount.signum() > 0) {
                    // (1).生成一条平台清算户支出金额记录，金额为平台清算户的剩余金额
                    record = this.createSystemAccountChangeHistory(platformCollectionAccount, shipAmount.negate(), ProjectEnum.POSTAGE, OriginalOrderTypeEnum.ORDER, shopOrder.getOrderSn());
                    recordList.add(record);
                    // (2).生成一条邮费专用户存入金额记录，金额为平台清算户的剩余金额
                    record = this.createSystemAccountChangeHistory(postageAccount, shipAmount, ProjectEnum.POSTAGE, OriginalOrderTypeEnum.ORDER, shopOrder.getOrderSn());
                    recordList.add(record);
                    accountList.add(postageAccount);
                }
            }

            // ⑨ 平台利润户        进   平台利润         -->（清算户-   平台利润户+）
            int totalProfit = profit.getTotalProfit().signum();
            logger.info("~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~ 平台利润户 开始【OrderSn : " + shopOrder.getOrderSn() + "】");
            logger.info("~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~ 利润 signum : " + totalProfit);
            logger.info("~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~ 利润" + profit.getTotalProfit());
            if (totalProfit > 0) {
                logger.info("~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~ 正流水 开始");
                // (1).生成一条平台清算户支出金额记录，金额为总利润
                record = this.createSystemAccountChangeHistory(platformCollectionAccount, profit.getTotalProfit().abs().negate(), ProjectEnum.TRADE_PROFIT, OriginalOrderTypeEnum.ORDER, shopOrder.getOrderSn());
                recordList.add(record);
                // (2).生成一条平台利润户存入金额记录，金额为总利润，如果为负则生成的是：平台利润户支出记录
                record = this.createSystemAccountChangeHistory(platformProfitAccount, profit.getTotalProfit(), ProjectEnum.TRADE_PROFIT, OriginalOrderTypeEnum.ORDER, shopOrder.getOrderSn());
                recordList.add(record);
                accountList.add(platformProfitAccount);
                logger.info("~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~ 正流水 结束");
            } else if (totalProfit < 0) {
                logger.info("~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~ 负流水 开始");
                // 1、平台利润户 出
                record = this.createSystemAccountChangeHistory(platformProfitAccount, profit.getTotalProfit(), ProjectEnum.TRADE_PROFIT, OriginalOrderTypeEnum.ORDER, shopOrder.getOrderSn());
                recordList.add(record);
                accountList.add(platformProfitAccount);
                // 2、平台收款户 进
                record = this.createSystemAccountChangeHistory(platformCollectionAccount, profit.getTotalProfit().abs(), ProjectEnum.TRADE_PROFIT, OriginalOrderTypeEnum.ORDER, shopOrder.getOrderSn());
                recordList.add(record);
                logger.info("~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~ 负流水 开始");
            }
            logger.info("~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~ 平台利润户 结束");

            // ⑩ 分销商账户      进   利润分成         -->（平台利润户-   分销商利账户+）
            // 若存在分销商，生成分销商 利润 流水记录

            logger.info("~~~~~~~~~~~~~~~~~~~~~~~~分销商&加盟商分成计算~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~");
            logger.info("订单OrderSn: "+shopOrder.getOrderSn());

            // 分销商户
            ErpAccount distributorAccount = null;
            if(shopOrder.getDistributorId() != null){
                if(shopDistributorService.getValidById(shopOrder.getDistributorId()) != null){
                    distributorAccount = this.erpAccountService.getDistributorAccountById(shopOrder.getDistributorId());
                }
            }

            // 二级分销商户
            ErpAccount secondDistributorAccount = null;
            if(shopOrder.getSecDistributorId() != null) {
                if(shopDistributorService.getValidById(shopOrder.getSecDistributorId()) != null) {
                    secondDistributorAccount = this.erpAccountService.getDistributorAccountById(shopOrder.getSecDistributorId());
                }
            }

            if(distributorAccount != null){
                if (profit.getAgentProfit().signum() != 0) {
                    // (1).利润户    出，金额为一级分销商/加盟商利润
                    record = this.createSystemAccountChangeHistory(platformProfitAccount, profit.getAgentProfit().negate(), ProjectEnum.TRADE_PROFIT, OriginalOrderTypeEnum.ORDER, shopOrder.getOrderSn());
                    recordList.add(record);
                    // (2).分销商户  进 ，金额为 分一级分销商/加盟商利润
                    record = this.createDistributorAccountChangeHistory(distributorAccount, profit.getAgentProfit(), SubAccountTypeEnum.FROZEN_BALANCE, ProjectEnum.TRADE_PROFIT, OriginalOrderTypeEnum.ORDER, shopOrder.getOrderSn(), profit.getAgentProfit(), profit.getAgentProfit());
                    recordList.add(record);
                    accountList.add(distributorAccount);
                }

                // 设置一级分销商/加盟商利润
                shopOrder.setDistributorProfit(profit.getAgentProfit());
                this.orderService.updateById(shopOrder);
            }

            if(secondDistributorAccount!=null) {
                if (profit.getSecondAgentProfit().signum() != 0) {
                    // (1).利润户    出，金额为 二级分销商分润
                    record = this.createSystemAccountChangeHistory(platformProfitAccount, profit.getSecondAgentProfit().negate(), ProjectEnum.TRADE_PROFIT, OriginalOrderTypeEnum.ORDER, shopOrder.getOrderSn());
                    recordList.add(record);
                    // (2).分销商户  进 ，金额为 二级分销商利润
                    record = this.createDistributorAccountChangeHistory(secondDistributorAccount, profit.getSecondAgentProfit(), SubAccountTypeEnum.FROZEN_BALANCE, ProjectEnum.TRADE_PROFIT, OriginalOrderTypeEnum.ORDER, shopOrder.getOrderSn(),profit.getSecondAgentProfit(),profit.getSecondAgentProfit());
                    recordList.add(record);
                    accountList.add(secondDistributorAccount);

                    // 设置二级分销商利润
                    shopOrder.setSecondDistributorProfit(profit.getSecondAgentProfit());
                    this.orderService.updateById(shopOrder);
                }
            }

            this.erpAccountService.updateBatchById(accountList);
            this.erpAccountChangeHistoryService.saveBatch(recordList);

        } catch (Exception e) {
            logger.info("====生成流水报错=====");
            logger.error(ExceptionUtils.getStackTrace(e));
            throw new RuntimeException(e);
        } finally {
            logger.info("====生成流水解锁====="+CacheKeyConstant.GENERATED_FLOW_SHEET + shopOrder.getOrderSn());
            CacheUtil.unlock(CacheKeyConstant.GENERATED_FLOW_SHEET + shopOrder.getOrderSn());
        }

    }
    /**
     * 一级/二级 会员价-加密价 or 订单分成
     */
    private ReturnAgentProfit membershipPriceSubFranchisePriceOrDivided(Profit profit,Integer grad,Integer type,Integer level,ShopOrder shopOrder) {

        logger.info("========分销等级: "+level);
        //分销商的分润 distributorAmount
        BigDecimal distributorAmount = BigDecimal.ZERO;
        BigDecimal franchiseePrice =  BigDecimal.ZERO;

        //处理金额  或分销商分成金额或加盟商返佣金
        BigDecimal agentProfit = BigDecimal.ZERO;

        if(type==DividedIntoeNnum.MEMBERPRICE_MINUS_AFFILIATEPRICE.getCode() && grad != null) {
            //会员价-加盟价

            franchiseePrice = this.getFranchiseeType(grad,profit);
            logger.info("订单: "+shopOrder.getOrderSn());
            logger.info("订单总金额: "+shopOrder.getTotalAmount());
            logger.info("加盟商的等级可以获得分成金额: "+franchiseePrice);

            if(franchiseePrice.compareTo(BigDecimal.ZERO)>-1) {
                agentProfit = new BigDecimal(String.valueOf(franchiseePrice));
            }else{
                //会员价-加盟价<=0
                logger.info("=====会员价-加盟价<=0 ======");
            }
        }
        //按分成比例
        if(type==DividedIntoeNnum.ORDERD_IVIDEDINTO.getCode()) {
            if(level==DividedIntoeNnum.PRIMARY.getCode()) {
                agentProfit = profit.getAgentProfit();
            } else if(level==DividedIntoeNnum.SECONDARY.getCode()) {
                agentProfit = profit.getSecondAgentProfit();
            }
        }
        logger.info("订单: "+shopOrder.getOrderSn() + " 最终获得分成："+agentProfit);
        ReturnAgentProfit returnAgentProfit = new ReturnAgentProfit();
        returnAgentProfit.setAgentProfit(agentProfit);
        returnAgentProfit.setFranchiseAmount(franchiseePrice);
        returnAgentProfit.setDistributorAmount(distributorAmount);
        return returnAgentProfit;
    }



    /**
     * 订单退款完成后，生成账户流水记录
     * 0  二级分销商户   退 利润 --> 利润户（a.二级分销商户-    b.利润户+）
     * ① 分销商户   退 利润               --> 利润户（a.分销商户-    b.利润户+）
     * ② 利润户     退 利润               --> 清算户（a.利润户-      b.清算户+）
     * ③ 运费户     退 邮费               --> 清算户（a.运费户-      b.清算户+）
     * ④ 税费户     退 税费               --> 清算户（a.税费户-      b.清算户+）
     * ⑤ 货款户     退 货款               --> 清算户（a.货款户-      b.清算户+）
     * ⑥ 清算户     退 会员等级抵扣       --> 会员等级抵扣（a.清算户-   b.会员抵扣户+）
     * ⑦ 清算户     退 邮费券券抵扣       --> 优惠券户（a.清算户-    b.优惠券户+）
     * ⑧ 清算户     退 优惠券抵扣         --> 优惠券户（a.清算户-    b.优惠券户+）
     * ⑨ 清算户     退 积分抵扣           --> 积分户（a.清算户-      b.积分户+）
     * ⑩ 清算户     退 交易收款           --> 消费者
     *
     * @param shopOrder 订单
     */
    @DLock(key = CacheKeyConstant.ACCOUNT_CHANGE)
    public void orderRefundErpAccountChangeHistory(ShopOrder shopOrder, boolean isReturnFreight) {
        try {

            this.beforeRefundHandle(false, shopOrder, null);

            // 获取：平台清算户
            ErpAccount platformSettleAccount = this.erpAccountService.getSystemAccountByAccountNo(SystemAccountEnum.PLATFORM_COLLECTION_ACCOUNT.getCode());
            // 获取：平台利润户
            ErpAccount platformProfitAccount = this.erpAccountService.getSystemAccountByAccountNo(SystemAccountEnum.PLATFORM_PROFIT_ACCOUNT.getCode());
            // 获取：平台运费户
            ErpAccount postageAccount = this.erpAccountService.getSystemAccountByAccountNo(SystemAccountEnum.POSTAGE_ACCOUNT.getCode());
            // 获取：平台税费户
            ErpAccount taxAccount = this.erpAccountService.getSystemAccountByAccountNo(SystemAccountEnum.TAX_ACCOUNT.getCode());
            // 获取：平台货款户
            ErpAccount platformPaymentForGoodsAccount = this.erpAccountService.getSystemAccountByAccountNo(SystemAccountEnum.PLATFORM_PAYMENT_FOR_GOODS_ACCOUNT.getCode());
            // 获取：平台积分户
            ErpAccount platformIntegrationAccount = this.erpAccountService.getSystemAccountByAccountNo(SystemAccountEnum.PLATFORM_INTEGRATION_ACCOUNT.getCode());
            // 获取：渠道手续费户
            ErpAccount platformChargeAccount = this.erpAccountService.getSystemAccountByAccountNo(SystemAccountEnum.PLATFORM_CHARGE_ACCOUNT.getCode());
            // 获取：平台优惠券户
            ErpAccount platformCouponAccount = this.erpAccountService.getSystemAccountByAccountNo(SystemAccountEnum.PLATFORM_COUPON_ACCOUNT.getCode());
            // 获取：平台会员抵扣户
            ErpAccount platformMemberDiscountAccount = this.erpAccountService.getSystemAccountByAccountNo(SystemAccountEnum.PLATFORM_MEMBER_DISCOUNT_ACCOUNT.getCode());

            // 流水记录 list    计算完成后该 list 里流水记录实体按照顺序持久化到数据库
            LinkedList<ErpAccountChangeHistory> recordList = new LinkedList<>();
            ErpAccountChangeHistory record;

            // 0  二级分销商户   退 利润 --> 利润户（a.二级分销商户-    b.利润户+）
            Long secDistributorId = shopOrder.getSecDistributorId();
            ErpAccount secondDistributorAccount = secDistributorId == null ? null : this.erpAccountService.getDistributorAccountById(secDistributorId);
            if (secondDistributorAccount != null) {
                List<ErpAccountChangeHistory> secDistributorProfitRecordList = this.getErpAccountChangeHistoryList(shopOrder.getOrderSn(), OriginalOrderTypeEnum.ORDER.getCode(), secondDistributorAccount.getId(), ProjectEnum.TRADE_PROFIT.getCode(), SubAccountTypeEnum.FROZEN_BALANCE.getCode());
                if (secDistributorProfitRecordList != null && secDistributorProfitRecordList.size() > 0) {
                    ErpAccountChangeHistory secDistributorProfitRecord = secDistributorProfitRecordList.get(0);
                    if (secDistributorProfitRecord != null) {
                        secDistributorProfitRecord.setDepositedAmount(secDistributorProfitRecord.getDepositedAmount() != null ? secDistributorProfitRecord.getDepositedAmount() : BigDecimal.ZERO);
                        record = createRecord(secondDistributorAccount, secDistributorProfitRecord.getDepositedAmount().negate(), SubAccountTypeEnum.FROZEN_BALANCE.getCode(), ProjectEnum.TRADE_PROFIT_REFUND.getCode(), OriginalOrderTypeEnum.REFUND.getCode(), shopOrder.getOrderSn(), NeedUnFreezeEnum.NOT_NEED.getCode());
                        recordList.add(record);
                        this.erpAccountService.updateById(secondDistributorAccount);
                        record = createSystemAndUpdate(platformProfitAccount, secDistributorProfitRecord.getDepositedAmount(), ProjectEnum.TRADE_PROFIT_REFUND.getCode(), OriginalOrderTypeEnum.REFUND.getCode(), shopOrder.getOrderSn());
                        recordList.add(record);
                        secDistributorProfitRecord.setIsNeedUnfreeze(NeedUnFreezeEnum.NOT_NEED.getCode());
                        erpAccountChangeHistoryService.updateById(secDistributorProfitRecord);
                    }
                }
            }

            // ① 分销商户   退 利润 --> 利润户（a.分销商户-    b.利润户+）
            Long distributorId = shopOrder.getDistributorId();
            ErpAccount distributorAccount = distributorId == null ? null : this.erpAccountService.getDistributorAccountById(distributorId);
            if (distributorAccount != null) {
                List<ErpAccountChangeHistory> distributorProfitRecordList = this.getErpAccountChangeHistoryList(shopOrder.getOrderSn(), OriginalOrderTypeEnum.ORDER.getCode(), distributorAccount.getId(), ProjectEnum.TRADE_PROFIT.getCode(), SubAccountTypeEnum.FROZEN_BALANCE.getCode());
                if (distributorProfitRecordList != null && distributorProfitRecordList.size() > 0) {
                    ErpAccountChangeHistory distributorProfitRecord = distributorProfitRecordList.get(0);
                    if (distributorProfitRecord != null) {
                        distributorProfitRecord.setDepositedAmount(distributorProfitRecord.getDepositedAmount() != null ? distributorProfitRecord.getDepositedAmount() : BigDecimal.ZERO);
                        record = createRecord(distributorAccount, distributorProfitRecord.getDepositedAmount().negate(), SubAccountTypeEnum.FROZEN_BALANCE.getCode(), ProjectEnum.TRADE_PROFIT_REFUND.getCode(), OriginalOrderTypeEnum.REFUND.getCode(), shopOrder.getOrderSn(), NeedUnFreezeEnum.NOT_NEED.getCode());
                        recordList.add(record);
                        this.erpAccountService.updateById(distributorAccount);
                        record = createSystemAndUpdate(platformProfitAccount, distributorProfitRecord.getDepositedAmount(), ProjectEnum.TRADE_PROFIT_REFUND.getCode(), OriginalOrderTypeEnum.REFUND.getCode(), shopOrder.getOrderSn());
                        recordList.add(record);
                        distributorProfitRecord.setIsNeedUnfreeze(NeedUnFreezeEnum.NOT_NEED.getCode());
                        erpAccountChangeHistoryService.updateById(distributorProfitRecord);
                    }
                }
            }

            // ② 利润户     退 利润 --> 清算户（a.利润户-  b.清算户+）
            // 获取：清算户 存入 利润户 流水
            List<ErpAccountChangeHistory> platformProfitRecordList = this.getErpAccountChangeHistoryList(shopOrder.getOrderSn(), OriginalOrderTypeEnum.ORDER.getCode(), platformSettleAccount.getId(), ProjectEnum.TRADE_PROFIT.getCode(), null);
            if (platformProfitRecordList != null && platformProfitRecordList.size() > 0) {
                ErpAccountChangeHistory platformProfitRecord = platformProfitRecordList.get(0);
                if (platformProfitRecord != null) {
                    // DepositedAmount 不为空时  利润为 负
                    if (platformProfitRecord.getDepositedAmount() != null) {
                        // 利润户 出
                        record = createSystemAndUpdate(platformSettleAccount, platformProfitRecord.getDepositedAmount().negate(), ProjectEnum.TRADE_PROFIT_REFUND.getCode(), OriginalOrderTypeEnum.REFUND.getCode(), shopOrder.getOrderSn());
                        recordList.add(record);
                        // 收款户 入
                        record = createSystemAndUpdate(platformProfitAccount, platformProfitRecord.getDepositedAmount(), ProjectEnum.TRADE_PROFIT_REFUND.getCode(), OriginalOrderTypeEnum.REFUND.getCode(), shopOrder.getOrderSn());
                        recordList.add(record);
                    }
                    // WithdrawalAmount 不为空时  利润为 正
                    if (platformProfitRecord.getWithdrawalAmount() != null) {
                        record = createSystemAndUpdate(platformProfitAccount, platformProfitRecord.getWithdrawalAmount(), ProjectEnum.TRADE_PROFIT_REFUND.getCode(), OriginalOrderTypeEnum.REFUND.getCode(), shopOrder.getOrderSn());
                        recordList.add(record);
                        record = createSystemAndUpdate(platformSettleAccount, platformProfitRecord.getWithdrawalAmount().negate(), ProjectEnum.TRADE_PROFIT_REFUND.getCode(), OriginalOrderTypeEnum.REFUND.getCode(), shopOrder.getOrderSn());
                        recordList.add(record);
                    }
                }
            }

            // ③ 运费户     退 邮费 --> 清算户（a.运费户-  b.清算户+）
            ErpAccountChangeHistory postageRecord;
            BigDecimal shippingAmount = BigDecimal.ZERO;
            List<ErpAccountChangeHistory> postageRecordList = this.getErpAccountChangeHistoryList(shopOrder.getOrderSn(), OriginalOrderTypeEnum.ORDER.getCode(), postageAccount.getId(), ProjectEnum.POSTAGE.getCode(), null);
            if (postageRecordList != null && postageRecordList.size() > 0) {
                postageRecord = postageRecordList.get(0);
                shippingAmount = postageRecord.getDepositedAmount();
            } else {
                logger.warn("~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~未到找到邮费流水，原始订单号为：" + shopOrder.getOrderSn());
            }
            if (isReturnFreight && shippingAmount.signum() > 0) {
                record = createSystemAndUpdate(postageAccount, shippingAmount.negate(), ProjectEnum.POSTAGE_REFUND.getCode(), OriginalOrderTypeEnum.REFUND.getCode(), shopOrder.getOrderSn());
                recordList.add(record);
                record = createSystemAndUpdate(platformSettleAccount, shippingAmount, ProjectEnum.POSTAGE_REFUND.getCode(), OriginalOrderTypeEnum.REFUND.getCode(), shopOrder.getOrderSn());
                recordList.add(record);
            }

            // ④ 税费户     退 税费 --> 清算户（a.税费户-  b.清算户+）
            List<ErpAccountChangeHistory> taxRecordList = this.getErpAccountChangeHistoryList(shopOrder.getOrderSn(), OriginalOrderTypeEnum.ORDER.getCode(), taxAccount.getId(), ProjectEnum.TRADE_TAX.getCode(), null);
            if (taxRecordList != null && taxRecordList.size() > 0) {
                ErpAccountChangeHistory taxRecord = taxRecordList.get(0);
                record = createSystemAndUpdate(taxAccount, taxRecord.getDepositedAmount().negate(), ProjectEnum.TRADE_TAX_REFUND.getCode(), OriginalOrderTypeEnum.REFUND.getCode(), shopOrder.getOrderSn());
                recordList.add(record);
                record = createSystemAndUpdate(platformSettleAccount, taxRecord.getDepositedAmount(), ProjectEnum.TRADE_TAX_REFUND.getCode(), OriginalOrderTypeEnum.REFUND.getCode(), shopOrder.getOrderSn());
                recordList.add(record);
            }

            // ⑤ 货款户     退 货款 --> 清算户（a.货款户-  b.清算户+）
            List<ErpAccountChangeHistory> platformGoodsRecordList = this.getErpAccountChangeHistoryList(shopOrder.getOrderSn(), OriginalOrderTypeEnum.ORDER.getCode(), platformPaymentForGoodsAccount.getId(), ProjectEnum.TRADE_GOODS_MONEY.getCode(), null);
            if (platformGoodsRecordList != null && platformGoodsRecordList.size() > 0) {
                ErpAccountChangeHistory platformGoodsRecord = platformGoodsRecordList.get(0);
                if (platformGoodsRecord != null) {
                    record = createSystemAndUpdate(platformPaymentForGoodsAccount, platformGoodsRecord.getDepositedAmount().negate(), ProjectEnum.TRADE_GOODS_MONEY_REFUND.getCode(), OriginalOrderTypeEnum.REFUND.getCode(), shopOrder.getOrderSn());
                    recordList.add(record);
                    record = createSystemAndUpdate(platformSettleAccount, platformGoodsRecord.getDepositedAmount(), ProjectEnum.TRADE_GOODS_MONEY_REFUND.getCode(), OriginalOrderTypeEnum.REFUND.getCode(), shopOrder.getOrderSn());
                    recordList.add(record);
                }
            }

            // ⑥ 清算户     退 会员等级抵扣       --> 会员等级抵扣（a.清算户-   b.会员抵扣户+）
            if (shopOrder.getMemberDiscountAmount() != null && shopOrder.getMemberDiscountAmount().signum() > 0) {
                List<ErpAccountChangeHistory> memberDiscountRecordList = this.getErpAccountChangeHistoryList(shopOrder.getOrderSn(), OriginalOrderTypeEnum.ORDER.getCode(), platformMemberDiscountAccount.getId(), ProjectEnum.MEMBER_DISCOUNT.getCode(), null);
                if (memberDiscountRecordList != null && memberDiscountRecordList.size() > 0) {
                    ErpAccountChangeHistory memberDiscountRecord = memberDiscountRecordList.get(0);
                    record = createSystemAndUpdate(platformSettleAccount, memberDiscountRecord.getWithdrawalAmount(), ProjectEnum.MEMBER_DISCOUNT_REFUND.getCode(), OriginalOrderTypeEnum.REFUND.getCode(), shopOrder.getOrderSn());
                    recordList.add(record);
                    record = createSystemAndUpdate(platformMemberDiscountAccount, memberDiscountRecord.getWithdrawalAmount().negate(), ProjectEnum.MEMBER_DISCOUNT_REFUND.getCode(), OriginalOrderTypeEnum.REFUND.getCode(), shopOrder.getOrderSn());
                    recordList.add(record);
                }
            }

            // ⑦ 清算户     退 邮费券券抵扣       --> 优惠券户（a.清算户-    b.优惠券户+）
            if (shopOrder.getShippingCouponAmount() != null && shopOrder.getShippingCouponAmount().signum() > 0) {
                List<ErpAccountChangeHistory> shippingCouponDeductRecordList = this.getErpAccountChangeHistoryList(shopOrder.getOrderSn(), OriginalOrderTypeEnum.ORDER.getCode(), platformCouponAccount.getId(), ProjectEnum.SHIPPING_COUPON_DEDUCT.getCode(), null);
                if (shippingCouponDeductRecordList != null && shippingCouponDeductRecordList.size() > 0) {
                    ErpAccountChangeHistory shippingCouponDeductRecord = shippingCouponDeductRecordList.get(0);
                    record = createSystemAndUpdate(platformSettleAccount, shippingCouponDeductRecord.getWithdrawalAmount(), ProjectEnum.SHIPPING_COUPON_DEDUCT_REFUND.getCode(), OriginalOrderTypeEnum.REFUND.getCode(), shopOrder.getOrderSn());
                    recordList.add(record);
                    record = createSystemAndUpdate(platformCouponAccount, shippingCouponDeductRecord.getWithdrawalAmount().negate(), ProjectEnum.SHIPPING_COUPON_DEDUCT_REFUND.getCode(), OriginalOrderTypeEnum.REFUND.getCode(), shopOrder.getOrderSn());
                    recordList.add(record);
                }
            }

            // ⑧ 清算户     退 优惠券抵扣         --> 优惠券户（a.清算户-    b.优惠券户+）
            if (shopOrder.getCouponAmount() != null && shopOrder.getCouponAmount().signum() > 0) {
                List<ErpAccountChangeHistory> couponDeductRecordList = this.getErpAccountChangeHistoryList(shopOrder.getOrderSn(), OriginalOrderTypeEnum.ORDER.getCode(), platformCouponAccount.getId(), ProjectEnum.COUPON_DEDUCT.getCode(), null);
                if (couponDeductRecordList != null && couponDeductRecordList.size() > 0) {
                    ErpAccountChangeHistory couponDeductRecord = couponDeductRecordList.get(0);
                    record = createSystemAndUpdate(platformSettleAccount, couponDeductRecord.getWithdrawalAmount(), ProjectEnum.COUPON_DEDUCT_REFUND.getCode(), OriginalOrderTypeEnum.REFUND.getCode(), shopOrder.getOrderSn());
                    recordList.add(record);
                    record = createSystemAndUpdate(platformCouponAccount, couponDeductRecord.getWithdrawalAmount().negate(), ProjectEnum.COUPON_DEDUCT_REFUND.getCode(), OriginalOrderTypeEnum.REFUND.getCode(), shopOrder.getOrderSn());
                    recordList.add(record);
                }
            }

            // ⑨ 清算户     退 积分抵扣           --> 积分户（a.清算户-      b.积分户+）
            if (shopOrder.getIntegrationAmount() != null && shopOrder.getIntegrationAmount().signum() > 0) {
                List<ErpAccountChangeHistory> integrationRecordList = this.getErpAccountChangeHistoryList(shopOrder.getOrderSn(), OriginalOrderTypeEnum.ORDER.getCode(), platformIntegrationAccount.getId(), ProjectEnum.INTEGRATION_DEDUCT.getCode(), null);
                if (integrationRecordList != null && integrationRecordList.size() > 0) {
                    ErpAccountChangeHistory integrationRecord = integrationRecordList.get(0);
                    if (integrationRecord != null) {
                        record = createSystemAndUpdate(platformSettleAccount, integrationRecord.getWithdrawalAmount(), ProjectEnum.INTEGRATION_DEDUCT_REFUND.getCode(), OriginalOrderTypeEnum.REFUND.getCode(), shopOrder.getOrderSn());
                        recordList.add(record);
                        record = createSystemAndUpdate(platformIntegrationAccount, integrationRecord.getWithdrawalAmount().negate(), ProjectEnum.INTEGRATION_DEDUCT_REFUND.getCode(), OriginalOrderTypeEnum.REFUND.getCode(), shopOrder.getOrderSn());
                        recordList.add(record);
                    }
                }
            }

            // ⑨ 清算户     退 手续费           --> 手续费户（a.清算户-      b.手续费户+）
            if (shopOrder.getChargeAmount() != null && shopOrder.getChargeAmount().signum() > 0) {
                List<ErpAccountChangeHistory> chargeRecordList = this.getErpAccountChangeHistoryList(shopOrder.getOrderSn(), OriginalOrderTypeEnum.ORDER.getCode(), platformChargeAccount.getId(), ProjectEnum.CHARGE.getCode(), null);
                if (chargeRecordList != null && !chargeRecordList.isEmpty()) {
                    ErpAccountChangeHistory chargeRecord = chargeRecordList.get(0);
                    if (chargeRecord != null) {
                        record = createSystemAndUpdate(platformChargeAccount, chargeRecord.getDepositedAmount().negate(), ProjectEnum.CHARGE_REFUND.getCode(), OriginalOrderTypeEnum.REFUND.getCode(), shopOrder.getOrderSn());
                        recordList.add(record);
                        record = createSystemAndUpdate(platformSettleAccount, chargeRecord.getDepositedAmount(), ProjectEnum.CHARGE_REFUND.getCode(), OriginalOrderTypeEnum.REFUND.getCode(), shopOrder.getOrderSn());
                        recordList.add(record);
                    }
                }
            }

            // ⑩ 清算户     退 交易收款   --> 消费者
            List<ErpAccountChangeHistory> platformIncomeRecordList = this.getErpAccountChangeHistoryList(shopOrder.getOrderSn(), OriginalOrderTypeEnum.ORDER.getCode(), platformSettleAccount.getId(), ProjectEnum.TRADE_COLLECTION.getCode(), null);
            if (platformIncomeRecordList != null && platformIncomeRecordList.size() > 0) {
                ErpAccountChangeHistory platformIncomeRecord = platformIncomeRecordList.get(0);

                BigDecimal refundAmount;

                if (isReturnFreight) {
                    refundAmount = platformIncomeRecord.getDepositedAmount();
                } else {
                    refundAmount = platformIncomeRecord.getDepositedAmount().subtract(shippingAmount);
                }

                record = createSystemAndUpdate(platformSettleAccount, refundAmount.negate(), ProjectEnum.TRADE_COLLECTION_REFUND.getCode(), OriginalOrderTypeEnum.REFUND.getCode(), shopOrder.getOrderSn());
                recordList.add(record);
            }

            // 持久化到数据库
            this.erpAccountChangeHistoryService.saveBatch(recordList);
            this.orderService.updateById(shopOrder);

        } catch (Exception e) {
            logger.info("====生成退货流水报错=====");
            logger.error(ExceptionUtils.getStackTrace(e));
            throw new RuntimeException(e);
        }
    }

    /**
     * 部分退（不退运费券，无运费券退回流水）
     * 0   二级分销商户   退 利润 --> 利润户（a.二级分销商户-    b.利润户+）
     * ① 分销商户   退 利润               --> 利润户（a.分销商户-    b.利润户+）
     * ② 利润户     退 利润               --> 清算户（a.利润户-      b.清算户+）
     * ③ 运费户     退 邮费               --> 清算户（a.运费户-      b.清算户+）
     * ④ 税费户     退 税费               --> 清算户（a.税费户-      b.清算户+）
     * ⑤ 货款户     退 货款               --> 清算户（a.货款户-      b.清算户+）
     * ⑥ 清算户     退 会员等级抵扣       --> 会员等级抵扣（a.清算户-   b.会员抵扣户+）
     * ⑦ 清算户     退 优惠券抵扣         --> 优惠券抵扣（a.清算户-   b.优惠券户+）
     * ⑧ 清算户     退 积分抵扣           --> 积分户（a.清算户-      b.积分户+）
     * ⑨ 清算户     退 交易收款           --> 消费者
     *
     */
    @DLock(key = CacheKeyConstant.ACCOUNT_CHANGE)
    public void orderPartRefundErpAccountChangeHistory(ShopOrder shopOrder, ShopOrderReturnApply returnApply, boolean isReturnFreight) {
        try {

            this.beforeRefundHandle(true, shopOrder, returnApply);

            // 获取平台运费户
            ErpAccount postageAccount = this.erpAccountService.getSystemAccountByAccountNo(SystemAccountEnum.POSTAGE_ACCOUNT.getCode());
            // 获取平台税费户
            ErpAccount taxAccount = this.erpAccountService.getSystemAccountByAccountNo(SystemAccountEnum.TAX_ACCOUNT.getCode());
            // 获取平台清算户
            ErpAccount platformSettleAccount = this.erpAccountService.getSystemAccountByAccountNo(SystemAccountEnum.PLATFORM_COLLECTION_ACCOUNT.getCode());
            // 获取平台货款户
            ErpAccount platformPaymentForGoodsAccount = this.erpAccountService.getSystemAccountByAccountNo(SystemAccountEnum.PLATFORM_PAYMENT_FOR_GOODS_ACCOUNT.getCode());
            // 获取平台利润户
            ErpAccount platformProfitAccount = this.erpAccountService.getSystemAccountByAccountNo(SystemAccountEnum.PLATFORM_PROFIT_ACCOUNT.getCode());
            // 获取平台积分户
            ErpAccount platformIntegrationAccount = this.erpAccountService.getSystemAccountByAccountNo(SystemAccountEnum.PLATFORM_INTEGRATION_ACCOUNT.getCode());
            // 获取：渠道手续费户
            ErpAccount platformChargeAccount = this.erpAccountService.getSystemAccountByAccountNo(SystemAccountEnum.PLATFORM_CHARGE_ACCOUNT.getCode());
            // 获取：平台优惠券户
            ErpAccount platformCouponAccount = this.erpAccountService.getSystemAccountByAccountNo(SystemAccountEnum.PLATFORM_COUPON_ACCOUNT.getCode());
            // 获取：平台会员抵扣户
            ErpAccount platformMemberDiscountAccount = this.erpAccountService.getSystemAccountByAccountNo(SystemAccountEnum.PLATFORM_MEMBER_DISCOUNT_ACCOUNT.getCode());

            // 流水记录 list, 计算完成后该 list 里流水记录实体按照顺序持久化到数据库
            LinkedList<ErpAccountChangeHistory> recordList = new LinkedList<>();
            ErpAccountChangeHistory record;

            Profit returnProfit = profitHandler.refundProfit(shopOrder, returnApply);

            // 0 二级分销商户   退 利润 --> 利润户（a.二级分销商户-    b.利润户+）
            Long secDistributorId = shopOrder.getSecDistributorId();
            ErpAccount secondDistributorAccount = secDistributorId == null ? null : this.erpAccountService.getDistributorAccountById(secDistributorId);
            if (secondDistributorAccount != null) {
                if (returnProfit.getSecondAgentProfit().signum() != 0) {
                    record = createRecord(secondDistributorAccount, returnProfit.getSecondAgentProfit().negate(), SubAccountTypeEnum.FROZEN_BALANCE.getCode(), ProjectEnum.TRADE_PROFIT_REFUND.getCode(), OriginalOrderTypeEnum.REFUND.getCode(), shopOrder.getOrderSn(), NeedUnFreezeEnum.NEED.getCode());
                    recordList.add(record);
                    this.erpAccountService.updateById(secondDistributorAccount);
                    record = createSystemAndUpdate(platformProfitAccount, returnProfit.getSecondAgentProfit(), ProjectEnum.TRADE_PROFIT_REFUND.getCode(), OriginalOrderTypeEnum.REFUND.getCode(), shopOrder.getOrderSn());
                    recordList.add(record);
                }
            }

            // ① 分销商户   退 利润 --> 利润户（a.分销商户-    b.利润户+）
            Long distributorId = shopOrder.getDistributorId();
            ErpAccount distributorAccount = distributorId == null ? null : this.erpAccountService.getDistributorAccountById(distributorId);
            if (distributorAccount != null) {
                if (returnProfit.getAgentProfit().signum() != 0) {
                    record = createRecord(distributorAccount, returnProfit.getAgentProfit().negate(), SubAccountTypeEnum.FROZEN_BALANCE.getCode(), ProjectEnum.TRADE_PROFIT_REFUND.getCode(), OriginalOrderTypeEnum.REFUND.getCode(), shopOrder.getOrderSn(), NeedUnFreezeEnum.NEED.getCode());
                    recordList.add(record);
                    this.erpAccountService.updateById(distributorAccount);
                    record = createSystemAndUpdate(platformProfitAccount, returnProfit.getAgentProfit(), ProjectEnum.TRADE_PROFIT_REFUND.getCode(), OriginalOrderTypeEnum.REFUND.getCode(), shopOrder.getOrderSn());
                    recordList.add(record);
                }
            }

            // ② 利润户     退 利润 --> 清算户（a.利润户-  b.清算户+）
            if (returnProfit.getPlatformProfit().signum() > 0) {
                record = createSystemAndUpdate(platformProfitAccount, returnProfit.getPlatformProfit().negate(), ProjectEnum.TRADE_PROFIT_REFUND.getCode(), OriginalOrderTypeEnum.REFUND.getCode(), shopOrder.getOrderSn());
                recordList.add(record);
                record = createSystemAndUpdate(platformSettleAccount, returnProfit.getPlatformProfit(), ProjectEnum.TRADE_PROFIT_REFUND.getCode(), OriginalOrderTypeEnum.REFUND.getCode(), shopOrder.getOrderSn());
                recordList.add(record);
            } else if (returnProfit.getPlatformProfit().signum() < 0) {
                record = createSystemAndUpdate(platformSettleAccount, returnProfit.getPlatformProfit(), ProjectEnum.TRADE_PROFIT_REFUND.getCode(), OriginalOrderTypeEnum.REFUND.getCode(), shopOrder.getOrderSn());
                recordList.add(record);
                record = createSystemAndUpdate(platformProfitAccount, returnProfit.getPlatformProfit().negate(), ProjectEnum.TRADE_PROFIT_REFUND.getCode(), OriginalOrderTypeEnum.REFUND.getCode(), shopOrder.getOrderSn());
                recordList.add(record);
            }

            // ③ 运费户     退 邮费 --> 清算户（a.运费户-  b.清算户+）
            BigDecimal shippingProfit = returnProfit.getShippingProfit();
            if (isReturnFreight && shippingProfit.signum() > 0) {
                record = createSystemAndUpdate(postageAccount, returnProfit.getShippingProfit().negate(), ProjectEnum.POSTAGE_REFUND.getCode(), OriginalOrderTypeEnum.REFUND.getCode(), shopOrder.getOrderSn());
                recordList.add(record);
                record = createSystemAndUpdate(platformSettleAccount, returnProfit.getShippingProfit(), ProjectEnum.POSTAGE_REFUND.getCode(), OriginalOrderTypeEnum.REFUND.getCode(), shopOrder.getOrderSn());
                recordList.add(record);
            }

            // ④ 税费户     退 税费 --> 清算户（a.税费户-  b.清算户+）
            if (returnProfit.getTotalTax().signum() > 0) {
                record = createSystemAndUpdate(taxAccount, returnProfit.getTotalTax().negate(), ProjectEnum.TRADE_TAX_REFUND.getCode(), OriginalOrderTypeEnum.REFUND.getCode(), shopOrder.getOrderSn());
                recordList.add(record);
                record = createSystemAndUpdate(platformSettleAccount, returnProfit.getTotalTax(), ProjectEnum.TRADE_TAX_REFUND.getCode(), OriginalOrderTypeEnum.REFUND.getCode(), shopOrder.getOrderSn());
                recordList.add(record);
            }

            // ⑤ 货款户     退 货款 --> 清算户（a.货款户-  b.清算户+）
            record = createSystemAndUpdate(platformPaymentForGoodsAccount, returnProfit.getPaymentForGoods().negate(), ProjectEnum.TRADE_GOODS_MONEY_REFUND.getCode(), OriginalOrderTypeEnum.REFUND.getCode(), shopOrder.getOrderSn());
            recordList.add(record);
            record = createSystemAndUpdate(platformSettleAccount, returnProfit.getPaymentForGoods(), ProjectEnum.TRADE_GOODS_MONEY_REFUND.getCode(), OriginalOrderTypeEnum.REFUND.getCode(), shopOrder.getOrderSn());
            recordList.add(record);

            // ⑥ 清算户     退 会员等级抵扣       --> 会员等级抵扣（a.清算户-   b.会员抵扣户+）
            if (shopOrder.getMemberDiscountAmount() != null && shopOrder.getMemberDiscountAmount().signum() > 0) {
                record = createSystemAndUpdate(platformSettleAccount, returnProfit.getMemberDiscountAmount().negate(), ProjectEnum.MEMBER_DISCOUNT_REFUND.getCode(), OriginalOrderTypeEnum.REFUND.getCode(), shopOrder.getOrderSn());
                recordList.add(record);
                record = createSystemAndUpdate(platformMemberDiscountAccount, returnProfit.getMemberDiscountAmount(), ProjectEnum.MEMBER_DISCOUNT_REFUND.getCode(), OriginalOrderTypeEnum.REFUND.getCode(), shopOrder.getOrderSn());
                recordList.add(record);
            }

            // ⑦ 清算户     退 优惠券抵扣         --> 优惠券户（a.清算户-    b.优惠券户+）
            if (returnProfit.getCouponAmount().signum() > 0) {
                record = createSystemAndUpdate(platformSettleAccount, returnProfit.getCouponAmount().negate(), ProjectEnum.COUPON_DEDUCT_REFUND.getCode(), OriginalOrderTypeEnum.REFUND.getCode(), shopOrder.getOrderSn());
                recordList.add(record);
                record = createSystemAndUpdate(platformCouponAccount, returnProfit.getCouponAmount(), ProjectEnum.COUPON_DEDUCT_REFUND.getCode(), OriginalOrderTypeEnum.REFUND.getCode(), shopOrder.getOrderSn());
                recordList.add(record);
            }

            // ⑧ 清算户     退 积分抵扣   --> 积分户（a.清算户-  b.积分户+）
            if (shopOrder.getIntegrationAmount() != null && shopOrder.getIntegrationAmount().signum() > 0) {
                record = createSystemAndUpdate(platformSettleAccount, returnProfit.getIntegrationAmount().negate(), ProjectEnum.INTEGRATION_DEDUCT_REFUND.getCode(), OriginalOrderTypeEnum.REFUND.getCode(), shopOrder.getOrderSn());
                recordList.add(record);
                record = createSystemAndUpdate(platformIntegrationAccount, returnProfit.getIntegrationAmount(), ProjectEnum.INTEGRATION_DEDUCT_REFUND.getCode(), OriginalOrderTypeEnum.REFUND.getCode(), shopOrder.getOrderSn());
                recordList.add(record);
            }

            // ⑧ 清算户     退 手续费扣   --> 手续费户（a.清算户-  b.手续费户+）
            if (shopOrder.getChargeAmount() != null && shopOrder.getChargeAmount().signum() > 0) {
                record = createSystemAndUpdate(platformChargeAccount, returnProfit.getChargeAmount().negate(), ProjectEnum.CHARGE_REFUND.getCode(), OriginalOrderTypeEnum.REFUND.getCode(), shopOrder.getOrderSn());
                recordList.add(record);
                record = createSystemAndUpdate(platformSettleAccount, returnProfit.getChargeAmount(), ProjectEnum.CHARGE_REFUND.getCode(), OriginalOrderTypeEnum.REFUND.getCode(), shopOrder.getOrderSn());
                recordList.add(record);
            }


            // ⑨ 清算户     退 交易收款   --> 消费者
            BigDecimal refundAmount;
            if (isReturnFreight) {
                refundAmount = returnApply.getReturnAmount().add(returnProfit.getShippingProfit());
            } else {
                refundAmount = returnApply.getReturnAmount();
            }
            record = createSystemAndUpdate(platformSettleAccount, refundAmount.negate(), ProjectEnum.TRADE_COLLECTION_REFUND.getCode(), OriginalOrderTypeEnum.REFUND.getCode(), shopOrder.getOrderSn());
            recordList.add(record);

            // 持久化到数据库
            this.erpAccountChangeHistoryService.saveBatch(recordList);
            this.orderService.updateById(shopOrder);

        } catch (Exception e) {
            logger.info("====生成部分退货流水报错=====");
            logger.error(ExceptionUtils.getStackTrace(e));
            throw new RuntimeException(e);
        }
    }

    /**
     * 退款前置处理
     */
    private void beforeRefundHandle(boolean isPartRefund, ShopOrder shopOrder, ShopOrderReturnApply returnApply) {
        if (isPartRefund) {

            // ① 根据退款比例，重新计算此订单可获得的积分
            shopOrder.setGainIntegration(CommonUtils.calculateGainIntegration(shopOrder.getGainIntegration(), returnApply.getRefundPercent()));

        } else {

            if(!shopOrder.getSourceType().equals(SourceTypeEnum.OFFLINE.getCode())) {
                // ① 清空此订单可获得的积分
                shopOrder.setGainIntegration(0L);
            }

            // ② 将此订单用的 优惠券、运费券 退回给用户
            couponTools.refundCoupon(shopOrder);
        }
    }

    private List<ErpAccountChangeHistory> getErpAccountChangeHistoryList(String originalNo, Integer originalOrderType, Long accountId, Integer project, Integer subAccountType) {
        ErpAccountChangeHistory params = new ErpAccountChangeHistory();
        params.setOriginalNo(originalNo);
        params.setOriginalOrderType(originalOrderType);
        params.setProject(project);
        params.setAccountId(accountId);
        params.setSubAccountType(subAccountType);
        return this.erpAccountChangeHistoryService.getErpAccountChangeHistoryList(params);
    }

    /**
     * 创建系统账户流水记录
     * 如果变动金额为负，则做支出记录
     *
     * @param systemAccount 系统账户
     * @param amount        变动金额(分)
     * @return AccountSerialRecord
     */
    public ErpAccountChangeHistory createSystemAndUpdate(ErpAccount systemAccount, BigDecimal amount,
                                                         Integer project, Integer originalOrderType,
                                                         String originalNo) {
        // 系统账户都是可用金额
        ErpAccountChangeHistory record = new ErpAccountChangeHistory();
        record.setAccountId(systemAccount.getId());
        record.setSubAccountType(SubAccountTypeEnum.AVAILABLE_BALANCE.getCode());
        record.setProject(project);
        record.setOriginalOrderType(originalOrderType);
        record.setOriginalNo(originalNo);

        // 流水号
        record.setSerialNo(String.valueOf(IdWorker.getId()));

        // 变动前金额 - 拿系统账户的可用余额
        record.setBeforeChangeAmount(systemAccount.getAvailableBalance());
        if (amount.signum() > -1) {
            // 存入金额
            record.setDepositedAmount(amount);
        } else {
            // 支出金额
            record.setWithdrawalAmount(amount);
        }

        // 变动后金额
        record.setAfterChangeAmount(systemAccount.getAvailableBalance().add(amount));

        // 更新系统账户可用余额
        systemAccount.setAvailableBalance(record.getAfterChangeAmount());
        this.erpAccountService.updateById(systemAccount);

        record.setCreateTime(new Date());

        return record;
    }

    /**
     * 创建系统账户流水记录
     * 如果变动金额为负，则做支出记录
     *
     * @param systemAccount 系统账户
     * @param amount        变动金额(分)
     * @return ErpAccountChangeHistory
     */
    public ErpAccountChangeHistory createSystemAccountChangeHistory(ErpAccount systemAccount, BigDecimal amount,
                                                                    ProjectEnum project, OriginalOrderTypeEnum originalOrderType, String orderSn) {
        // 系统账户都是可用金额
        ErpAccountChangeHistory record = new ErpAccountChangeHistory();
        record.setAccountId(systemAccount.getId());
        record.setSubAccountType(SubAccountTypeEnum.AVAILABLE_BALANCE.getCode());
        record.setProject(project.getCode());
        record.setOriginalOrderType(originalOrderType.getCode());
        record.setOriginalNo(orderSn);
        // 流水号
        record.setSerialNo(String.valueOf(IdWorker.getId()));
        // 变动前金额 - 拿系统账户的可用余额
        record.setBeforeChangeAmount(systemAccount.getAvailableBalance());
        if (amount.doubleValue() > 0) {
            // 存入金额
            record.setDepositedAmount(amount);
        } else {
            // 支出金额
            record.setWithdrawalAmount(amount);
        }
        // 变动后金额
        record.setAfterChangeAmount(systemAccount.getAvailableBalance().add(amount));
        // 更新系统账户可用余额
        systemAccount.setAvailableBalance(record.getAfterChangeAmount());
        record.setCreateTime(new Date());

        record.setIsNeedUnfreeze(NeedUnFreezeEnum.NOT_NEED.getCode());
        return record;
    }

    /**
     * 创建分销商账户流水记录
     * 如果变动金额为负，则做支出记录
     *
     * @param distributorAccount 分销商账户
     * @param amount             变动金额(分)
     * @return ErpAccountChangeHistory
     */
    public ErpAccountChangeHistory createDistributorAccountChangeHistory(ErpAccount distributorAccount, BigDecimal amount,
                                                                         SubAccountTypeEnum subAccountType, ProjectEnum project,
                                                                         OriginalOrderTypeEnum originalOrderType, String orderSn,
                                                                         BigDecimal distributorAmount,BigDecimal franchiseAmount) {
        ErpAccountChangeHistory record = new ErpAccountChangeHistory();
        if(franchiseAmount!=null) {
            record.setDistributorAmount(distributorAmount);
            record.setFranchiseAmount(franchiseAmount);
        }
        record.setAccountId(distributorAccount.getId());
        record.setSubAccountType(subAccountType.getCode());
        record.setProject(project.getCode());
        record.setOriginalOrderType(originalOrderType.getCode());
        record.setOriginalNo(orderSn);
        // 流水号
        record.setSerialNo(String.valueOf(IdWorker.getId()));
        // 变动前金额：分销商账户的凍結餘額
        record.setBeforeChangeAmount(distributorAccount.getFrozenBalance());
        if (amount.doubleValue() > 0) {
            // 存入金额
            record.setDepositedAmount(amount);
        } else {
            // 支出金额
            record.setWithdrawalAmount(amount);
        }
        // 变动后金额
        record.setAfterChangeAmount(distributorAccount.getFrozenBalance().add(amount));
        // 更新分销商账户冻结余额
        distributorAccount.setFrozenBalance(record.getAfterChangeAmount());

        record.setIsNeedUnfreeze(NeedUnFreezeEnum.NEED.getCode());
        record.setCreateTime(new Date());
        return record;
    }

    /**
     * 创建一条流水记录
     *
     * @param account           流水记录对应的账户
     * @param amount            变动金额(分)
     * @param subAccountType    子账户类型
     * @param project           项目
     * @param originalOrderType 原交易类型
     * @param originalNo        原始单编号
     * @return AccountSerialRecord
     */
    public ErpAccountChangeHistory createRecord(ErpAccount account, BigDecimal amount, Integer subAccountType, Integer project, Integer originalOrderType, String originalNo, Integer isNeedUnfreeze) {
        return this.handleCreateRecord(account, amount, subAccountType, project, originalOrderType, originalNo, isNeedUnfreeze, null);
    }

    public ErpAccountChangeHistory createRecord(ErpAccount account, BigDecimal amount, Integer subAccountType, Integer project, Integer originalOrderType, String originalNo, Integer isNeedUnfreeze, Integer distributorProfitStatus) {
        return this.handleCreateRecord(account, amount, subAccountType, project, originalOrderType, originalNo, isNeedUnfreeze, distributorProfitStatus);
    }

    private ErpAccountChangeHistory handleCreateRecord(ErpAccount account, BigDecimal amount, Integer subAccountType, Integer project, Integer originalOrderType, String originalNo, Integer isNeedUnfreeze, Integer distributorProfitStatus) {
        ErpAccountChangeHistory record = new ErpAccountChangeHistory();
        record.setAccountId(account.getId());
        record.setSubAccountType(subAccountType);
        record.setProject(project);
        record.setOriginalOrderType(originalOrderType);
        record.setOriginalNo(originalNo);
        record.setIsNeedUnfreeze(isNeedUnfreeze);
        record.setSerialNo(String.valueOf(IdWorker.getId()));
        record.setCreateTime(new Date());
        record.setDistributorProfitStatus(distributorProfitStatus);
        handleUpdateAccountAmount(account, record, amount);
        return record;
    }

    private void handleUpdateAccountAmount(ErpAccount account, ErpAccountChangeHistory record, BigDecimal amount) {
        // 可用余额
        if (record.getSubAccountType() == SubAccountTypeEnum.AVAILABLE_BALANCE.getCode().intValue()) {
            handleRecordAmount(record, account.getAvailableBalance(), amount);
            record.setBeforeChangeAmount(account.getAvailableBalance());
            account.setAvailableBalance(record.getAfterChangeAmount());
        } else {
            // 冻结金额
            handleRecordAmount(record, account.getFrozenBalance(), amount);
            record.setBeforeChangeAmount(account.getFrozenBalance());
            account.setFrozenBalance(record.getAfterChangeAmount());
        }
    }

    /**
     * 处理流水记录里金额
     *
     * @param record             流水记录
     * @param beforeChangeAmount 修改前金额
     * @param changeAmount       变动金额
     */
    private void handleRecordAmount(ErpAccountChangeHistory record, BigDecimal beforeChangeAmount, BigDecimal changeAmount) {
        if (changeAmount.signum() > -1) {
            // 存入金额
            record.setDepositedAmount(changeAmount);
        } else {
            // 支出金额
            record.setWithdrawalAmount(changeAmount);
        }
        // 变动后金额
        record.setAfterChangeAmount(beforeChangeAmount.add(changeAmount));
    }

    /**
     * 解冻
     */
    @DLock(key = CacheKeyConstant.ACCOUNT_CHANGE)
    public void unfreeze(ErpAccountChangeHistory record, boolean isPartRefund) {

        ErpAccount account = this.erpAccountService.getById(record.getAccountId());
        BigDecimal frozenBalance = this.getFrozenBalance(record, isPartRefund);

        // ① 分销商账户 解冻 支出流水
        ErpAccountChangeHistory unfreezeDisburseRecord = this.createRecord(account, frozenBalance.negate(),
                SubAccountTypeEnum.FROZEN_BALANCE.getCode(), ProjectEnum.UNFREEZE.getCode(), OriginalOrderTypeEnum.ORDER.getCode(),
                record.getOriginalNo(), NeedUnFreezeEnum.NOT_NEED.getCode());
        this.erpAccountChangeHistoryService.save(unfreezeDisburseRecord);

        // ② 分销商账户 解冻 存入流水
        ErpAccountChangeHistory unfreezeDepositRecord = this.createRecord(account, frozenBalance,
                SubAccountTypeEnum.AVAILABLE_BALANCE.getCode(), ProjectEnum.UNFREEZE.getCode(), OriginalOrderTypeEnum.ORDER.getCode(),
                record.getOriginalNo(), NeedUnFreezeEnum.NOT_NEED.getCode(), DistributorProfitStatusEnum.INCOME.getCode());
        this.erpAccountChangeHistoryService.save(unfreezeDepositRecord);

        // ③ 解冻后将 record 设为不需要再解冻
        record.setIsNeedUnfreeze(NeedUnFreezeEnum.NOT_NEED.getCode());

        // ④ 保存/更新
        this.erpAccountChangeHistoryService.updateById(record);
        this.erpAccountService.updateById(account);

    }

    /**
     * 冻结金额
     * <p>
     * ① 无退款：订单交易分润
     * ② 部分退：订单交易分润 - 退款交易分润
     */
    private BigDecimal getFrozenBalance(ErpAccountChangeHistory record, boolean isPartRefund) {
        BigDecimal frozenBalance;
        if (isPartRefund) {
            ErpAccountChangeHistory beforeRefundTradeProfitHistory = this.erpAccountChangeHistoryService.getOne(new LambdaQueryWrapper<ErpAccountChangeHistory>()
                    .eq(ErpAccountChangeHistory::getAccountId, record.getAccountId())
                    .eq(ErpAccountChangeHistory::getSubAccountType, SubAccountTypeEnum.FROZEN_BALANCE.getCode())
                    .eq(ErpAccountChangeHistory::getProject, ProjectEnum.TRADE_PROFIT.getCode())
                    .eq(ErpAccountChangeHistory::getOriginalOrderType, OriginalOrderTypeEnum.ORDER.getCode())
                    .eq(ErpAccountChangeHistory::getOriginalNo, record.getOriginalNo())
            );
            frozenBalance = beforeRefundTradeProfitHistory.getDepositedAmount().subtract(record.getWithdrawalAmount().negate());
        } else {
            frozenBalance = record.getAfterChangeAmount().subtract(record.getBeforeChangeAmount());
        }
        return frozenBalance;
    }

    /**
     * 生成账户提现流水记录(提现失败)
     *
     * @param account 账户
     * @param amount  提现金额（分）
     */
    @DLock(key = CacheKeyConstant.ACCOUNT_CHANGE)
    public void withdrawDepositFail(ErpAccount account, BigDecimal amount, String originalNo) {
        try {
            if (amount.signum() < 1) {
                logger.error("---------------------------- 提现金额错误");
                return;
            }

            // 提现失败,将冻结余额退回可用余额账户
            // ① 生成冻结余额 支出 流水
            this.erpAccountChangeHistoryService.save(this.createRecord(account, amount.negate(),
                    SubAccountTypeEnum.FROZEN_BALANCE.getCode(), ProjectEnum.WITHDRAW_DEPOSIT_BACK.getCode(),
                    OriginalOrderTypeEnum.WITHDRAW.getCode(), originalNo,
                    NeedUnFreezeEnum.NOT_NEED.getCode())
            );

            // ② 可用余额账户加 退回 的提现金额
            this.erpAccountChangeHistoryService.save(createRecord(account, amount,
                    SubAccountTypeEnum.AVAILABLE_BALANCE.getCode(), ProjectEnum.WITHDRAW_DEPOSIT_BACK.getCode(),
                    OriginalOrderTypeEnum.WITHDRAW.getCode(), originalNo,
                    NeedUnFreezeEnum.NOT_NEED.getCode()));

            // ③ 更新账户
            this.erpAccountService.updateById(account);

        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
        }
    }

    /**
     * 生成账户提现流水记录(提现处理中)
     *
     * @param account 账户
     * @param amount  提现金额（分）
     */
    @DLock(key = CacheKeyConstant.ACCOUNT_CHANGE)
    public void withdrawDepositProcess(ErpAccount account, BigDecimal amount, String originalNo) {
        try {
            if (amount.signum() < 1) {
                logger.error("---------------------------- 提现金额错误");
                return;
            }
            if (account.getAvailableBalance().compareTo(amount) < 0) {
                logger.error("---------------------------- 账户可用余额不足");
                return;
            }
            // 用户提交提现申请，则将提现金额从可用放至冻结
            // ① 从可用余额账户中 转出 提现金额
            this.erpAccountChangeHistoryService.save(createRecord(account, amount.negate(),
                    SubAccountTypeEnum.AVAILABLE_BALANCE.getCode(), ProjectEnum.FREEZE.getCode(),
                    OriginalOrderTypeEnum.WITHDRAW.getCode(), originalNo, NeedUnFreezeEnum.NOT_NEED.getCode()));

            // ② 将提现金额 转入 冻结账户
            this.erpAccountChangeHistoryService.save(createRecord(account, amount,
                    SubAccountTypeEnum.FROZEN_BALANCE.getCode(), ProjectEnum.FREEZE.getCode(),
                    OriginalOrderTypeEnum.WITHDRAW.getCode(), originalNo, NeedUnFreezeEnum.NOT_NEED.getCode()));

            // ③ 更新账户
            this.erpAccountService.updateById(account);

        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
        }

    }

    /**
     * 生成账户提现流水记录(提现成功)
     *
     * @param account 账户
     * @param amount  提现金额（分）
     */
    @DLock(key = CacheKeyConstant.ACCOUNT_CHANGE)
    public void withdrawDepositSuccess(ErpAccount account, BigDecimal amount, String originalNo) {
        try {
            if (amount.signum() < 1) {
                logger.error("---------------------------- 提现金额错误");
                return;
            }

            // 提现成功,冻结账户支出冻结月
            // ① 生成冻结余额 支出 流水
            this.erpAccountChangeHistoryService.save(
                    createRecord(
                            account,
                            amount.negate(),
                            SubAccountTypeEnum.FROZEN_BALANCE.getCode(),
                            ProjectEnum.WITHDRAW_DEPOSIT.getCode(),
                            OriginalOrderTypeEnum.WITHDRAW.getCode(),
                            originalNo,
                            NeedUnFreezeEnum.NOT_NEED.getCode(),
                            DistributorProfitStatusEnum.EXPEND.getCode()));

            // ② 更新账户
            this.erpAccountService.updateById(account);

        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
        }

    }

//    /**
//     * 是否需要退回分销商利润
//     * 判定条件：
//     * 有分销商分润流水 则退利润
//     */
//    private boolean isNeedRefundDistributorProfit(ShopOrder order) {
//        Long distributorId = order.getDistributorId();
//        ErpAccount distributorAccount = this.erpAccountService.getDistributorAccountById(distributorId);
//        if (distributorId == null || distributorAccount == null) {
//            return false;
//        }
//
//        List<ErpAccountChangeHistory> distributorProfitRecordList = this.getErpAccountChangeHistoryList(order.getOrderSn(),
//                OriginalOrderTypeEnum.ORDER.getCode(), distributorAccount.getId(), ProjectEnum.TRADE_PROFIT.getCode(), SubAccountTypeEnum.FROZEN_BALANCE.getCode());
//        return distributorProfitRecordList != null && distributorProfitRecordList.size() > 0;
//    }



    /**
     * 加盟商类型（0==初级加盟商；1==高级加盟商；2==区域加盟商；3==省级加盟商）
     * @param type
     * @param profit
     * @return
     */
      private BigDecimal getFranchiseeType(Integer type,Profit profit) {
          BigDecimal returnData = BigDecimal.ZERO;
          switch(type) {
              case 0:
                  returnData = profit.getTmpPrice().getTotalAgentPrice();
                  break;
              case 1:
                  returnData = profit.getTmpPrice().getTotalSecAgentPrice();
                  break;
              case 2:
                  returnData = profit.getTmpPrice().getTotalRegionalAgentPrice();
                  break;
              case 3:
                  returnData = profit.getTmpPrice().getTotalProvincialAgentPrice();
                  break;
          }
        return returnData;
      }

}




