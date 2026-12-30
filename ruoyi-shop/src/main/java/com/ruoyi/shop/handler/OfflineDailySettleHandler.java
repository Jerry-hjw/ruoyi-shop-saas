package com.ruoyi.shop.handler;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.constant.Constants;
import com.ruoyi.common.constant.SystemConfigConstant;
import com.ruoyi.erp.util.ErpCommonUtil;
import com.ruoyi.shop.common.enums.PayTypeEnum;
import com.ruoyi.shop.domain.ShopOfflineDailySettle;
import com.ruoyi.shop.domain.ShopOfflineDailySettleDetail;
import com.ruoyi.shop.domain.ShopTakeDeliverySalespoint;
import com.ruoyi.shop.model.ShopPayTypeModel;
import com.ruoyi.shop.model.ShopPayTypeReportModel;
import com.ruoyi.shop.model.ex.ShopOrderProductExModel;
import com.ruoyi.shop.service.IShopOfflineDailySettleDetailService;
import com.ruoyi.shop.service.IShopOfflineDailySettleService;
import com.ruoyi.shop.service.IShopOrderService;
import com.ruoyi.shop.service.IShopTakeDeliverySalespointService;
import com.ruoyi.system.service.ISysConfigService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.RandomStringUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Component
public class OfflineDailySettleHandler extends Handler {

    private static final Logger log = LoggerFactory.getLogger(OfflineDailySettleHandler.class);
    private final IShopOrderService shopOrderService;
    private final IShopOfflineDailySettleService shopOfflineDailySettleService;
    private final IShopOfflineDailySettleDetailService shopOfflineDailySettleDetailService;
    private final ISysConfigService sysConfigService;
    private final IShopTakeDeliverySalespointService shopTakeDeliverySalespointService;
    @Value("${common.platformCurrency:HKD}")
    protected String platformCurrency;
    @Value("${common.shopType:OVERSEA}")
    private String shopType;

    /**
     * type =1 表示是定时任务做的日结 ,
     * type =  0 表示是在系统叫点手动结算或是在POS机上做结算
     *
     * @param type 结算类型
     */
    public void settle(Integer type, Long salesPointId) {
        int offset = Integer.parseInt(sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.TIME_OFFSET));
        if (type == 0) {
            offset = 0;
        }

        Date now = DateUtils.addDays(new Date(), offset);
        List<ShopOfflineDailySettle> dailySettleList;
        if (salesPointId == null) {
            dailySettleList = shopOfflineDailySettleService.list(new LambdaQueryWrapper<ShopOfflineDailySettle>()
                    .eq(ShopOfflineDailySettle::getSettleTime, DateUtils.truncate(now, Calendar.DATE)));
        } else {
            dailySettleList = shopOfflineDailySettleService.list(new LambdaQueryWrapper<ShopOfflineDailySettle>()
                    .eq(ShopOfflineDailySettle::getSettleTime, DateUtils.truncate(now, Calendar.DATE))
                    .eq(ShopOfflineDailySettle::getSalespointId, salesPointId));
        }

        if (type == 0 && salesPointId != null && !CollectionUtils.isEmpty(dailySettleList)) {
            // POS做线下销售日结时，如果已日结过，则退出
            log.info("This salesPoint have been settled " + salesPointId);
            return;
        }

        List<String> ignoreSalesPointIdList = new ArrayList<>();
        if (salesPointId == null && !CollectionUtils.isEmpty(dailySettleList)) {
            for (ShopOfflineDailySettle record : dailySettleList) {
                if (!ignoreSalesPointIdList.contains(String.valueOf(record.getSalespointId()))) {
                    log.info("ignore salesPoineId " + record.getSalespointId());
                    ignoreSalesPointIdList.add(String.valueOf(record.getSalespointId()));
                }
            }
        }


        List<ShopOrderProductExModel> offlineOrderList = shopOrderService.getOfflineList(type);
        log.info("=============offlineOrderList size:" + offlineOrderList.size() + "===========");
        List<ShopOrderProductExModel> cashOrderList = shopOrderService.getCashOrderList(type);
        log.info("=============cashOrderList size:" + cashOrderList.size() + "===========");
        List<ShopPayTypeReportModel> offlinePayTypeList = shopOrderService.getOfflinePayTypeList(type);
        log.info("=============offlinePayTypeList size:" + offlinePayTypeList.size() + "===========");
        List<ShopPayTypeReportModel> cashOrderPayTypeList = shopOrderService.getCashOrderPayTypeList(type);
        log.info("=============cashOrderPayTypeList size:" + cashOrderPayTypeList.size() + "===========");
        saveOfflineDailySettle(offlineOrderList, cashOrderList, offlinePayTypeList, cashOrderPayTypeList, type, salesPointId, ignoreSalesPointIdList);


    }

    private void saveOfflineDailySettle(List<ShopOrderProductExModel> offlineOrderList, List<ShopOrderProductExModel> cashOrderList,
                                        List<ShopPayTypeReportModel> offlinePayTypeList, List<ShopPayTypeReportModel> cashOrderPayTypeList, Integer type,
                                        Long salesPointId, List<String> ignoreSalesPointIdList) {

        Map<Long, List<ShopOfflineDailySettleDetail>> settleDetailMap = new HashMap<>();
        List<ShopOfflineDailySettleDetail> shopOfflineDailySettleDetails = new ArrayList<>();
        List<ShopOfflineDailySettleDetail> shopOfflineDailySettleDetailsTemp ;
        List<ShopOfflineDailySettleDetail> shopOfflineDailySettleDetailList;

        ShopPayTypeModel mopShopPayTypeModel = new ShopPayTypeModel();
        ShopPayTypeModel hkdShopPayTypeModel = new ShopPayTypeModel();
        Map<Long, ShopPayTypeModel> mopShopPayTypeModelMap = new HashMap<>();
        Map<Long, ShopPayTypeModel> hkdShopPayTypeModelMap = new HashMap<>();
        initShopPayTypeModel(mopShopPayTypeModel, BigDecimal.ZERO);
//        initShopPayTypeModel(hkdShopPayTypeModel, new BigDecimal(-1));
        initShopPayTypeModel(hkdShopPayTypeModel, BigDecimal.ZERO);

        Map<Long, BigDecimal> tradeAmountTotalMap = new HashMap<>();
        BigDecimal tradeAmountTotal = BigDecimal.ZERO;
        BigDecimal dailyActualSettleAmountHkd = BigDecimal.ZERO;
        BigDecimal dailyActualSettleAmountMop = BigDecimal.ZERO;
        BigDecimal monthlyActualSettleAmount = BigDecimal.ZERO;


        if (offlineOrderList != null && offlineOrderList.size() > 0) {
            for (ShopOrderProductExModel model : offlineOrderList) {
                ShopOfflineDailySettleDetail settleDetail = buildSettleDetail(model);
                shopOfflineDailySettleDetails.add(settleDetail);
                shopOfflineDailySettleDetailList=settleDetailMap.get(model.getSalespointId());
                if ( shopOfflineDailySettleDetailList== null) {
                    shopOfflineDailySettleDetailList = new ArrayList<>();
                    shopOfflineDailySettleDetailList.add(settleDetail);
                    settleDetailMap.put(model.getSalespointId(), shopOfflineDailySettleDetailList);
                } else {
                    shopOfflineDailySettleDetailList.add(settleDetail);
                }

                tradeAmountTotal = tradeAmountTotal.add(model.getRealAmount());

                tradeAmountTotalMap.merge(model.getSalespointId(), model.getRealAmount(), BigDecimal::add);
            }
        }


        if (cashOrderList != null && cashOrderList.size() > 0) {
            for (ShopOrderProductExModel model : cashOrderList) {
                ShopOfflineDailySettleDetail settleDetail = buildSettleDetail(model);
                shopOfflineDailySettleDetails.add(settleDetail);
                tradeAmountTotal = tradeAmountTotal.add(model.getRealAmount());

                tradeAmountTotalMap.merge(model.getSalespointId(), model.getRealAmount(), BigDecimal::add);

                if (settleDetailMap.get(model.getSalespointId()) == null) {
                    shopOfflineDailySettleDetailsTemp = new ArrayList<>();
                    shopOfflineDailySettleDetailsTemp.add(settleDetail);
                    settleDetailMap.put(model.getSalespointId(), shopOfflineDailySettleDetailsTemp);
                } else {
                    settleDetailMap.get(model.getSalespointId()).add(settleDetail);
                }


            }
        }
        Map<Long, Map<String, BigDecimal>> payTypeMap = new HashMap<>();
        if (offlinePayTypeList != null && offlinePayTypeList.size() > 0) {
            Map<String, BigDecimal> tempMap;
            for (ShopPayTypeReportModel reportModel : offlinePayTypeList) {

                if (mopShopPayTypeModelMap.get(reportModel.getSalespointId()) == null) {
                    mopShopPayTypeModel = new ShopPayTypeModel();
                    mopShopPayTypeModel.setCurrency(ErpCommonUtil.MOP);
                    initShopPayTypeModel(mopShopPayTypeModel, BigDecimal.ZERO);
                    mopShopPayTypeModelMap.put(reportModel.getSalespointId(), mopShopPayTypeModel);
                } else {
                    mopShopPayTypeModel = mopShopPayTypeModelMap.get(reportModel.getSalespointId());
                }

                if (hkdShopPayTypeModelMap.get(reportModel.getSalespointId()) == null) {
                    hkdShopPayTypeModel = new ShopPayTypeModel();
                    hkdShopPayTypeModel.setCurrency(ErpCommonUtil.HKD);
                    initShopPayTypeModel(hkdShopPayTypeModel, BigDecimal.ZERO);
                    hkdShopPayTypeModelMap.put(reportModel.getSalespointId(), hkdShopPayTypeModel);
                } else {
                    hkdShopPayTypeModel = hkdShopPayTypeModelMap.get(reportModel.getSalespointId());
                }

                Map<String, BigDecimal> map = buildMap(mopShopPayTypeModel, hkdShopPayTypeModel, reportModel);
                dailyActualSettleAmountMop = dailyActualSettleAmountMop.add(map.get("dailyActualSettleAmountMop"));
                dailyActualSettleAmountHkd = dailyActualSettleAmountHkd.add(map.get("dailyActualSettleAmountHkd"));
                monthlyActualSettleAmount = monthlyActualSettleAmount.add(map.get("monthlyActualSettleAmount"));

                if (payTypeMap.get(reportModel.getSalespointId()) == null) {
                    payTypeMap.put(reportModel.getSalespointId(), map);
                } else {
                    tempMap = payTypeMap.get(reportModel.getSalespointId());
                    tempMap.put("dailyActualSettleAmountMop", tempMap.get("dailyActualSettleAmountMop").add(map.get("dailyActualSettleAmountMop")));
                    tempMap.put("dailyActualSettleAmountHkd", tempMap.get("dailyActualSettleAmountHkd").add(map.get("dailyActualSettleAmountHkd")));
                    tempMap.put("monthlyActualSettleAmount", tempMap.get("monthlyActualSettleAmount").add(map.get("monthlyActualSettleAmount")));
                    payTypeMap.put(reportModel.getSalespointId(), tempMap);
                }
            }
        }

        if (cashOrderPayTypeList != null && cashOrderPayTypeList.size() > 0) {
            Map<String, BigDecimal> tempMap;
            for (ShopPayTypeReportModel reportModel : cashOrderPayTypeList) {

                if (mopShopPayTypeModelMap.get(reportModel.getSalespointId()) == null) {
                    mopShopPayTypeModel = new ShopPayTypeModel();
                    mopShopPayTypeModel.setCurrency(ErpCommonUtil.MOP);
                    initShopPayTypeModel(mopShopPayTypeModel, BigDecimal.ZERO);
                    mopShopPayTypeModelMap.put(reportModel.getSalespointId(), mopShopPayTypeModel);
                } else {
                    mopShopPayTypeModel = mopShopPayTypeModelMap.get(reportModel.getSalespointId());
                }

                if (hkdShopPayTypeModelMap.get(reportModel.getSalespointId()) == null) {
                    hkdShopPayTypeModel = new ShopPayTypeModel();
                    hkdShopPayTypeModel.setCurrency(ErpCommonUtil.HKD);
                    initShopPayTypeModel(hkdShopPayTypeModel, BigDecimal.ZERO);
                    hkdShopPayTypeModelMap.put(reportModel.getSalespointId(), hkdShopPayTypeModel);
                } else {
                    hkdShopPayTypeModel = hkdShopPayTypeModelMap.get(reportModel.getSalespointId());
                }

                Map<String, BigDecimal> map = buildMap(mopShopPayTypeModel, hkdShopPayTypeModel, reportModel);
                dailyActualSettleAmountMop = dailyActualSettleAmountMop.add(map.get("dailyActualSettleAmountMop"));
                dailyActualSettleAmountHkd = dailyActualSettleAmountHkd.add(map.get("dailyActualSettleAmountHkd"));
                monthlyActualSettleAmount = monthlyActualSettleAmount.add(map.get("monthlyActualSettleAmount"));

                if (payTypeMap.get(reportModel.getSalespointId()) == null) {
                    payTypeMap.put(reportModel.getSalespointId(), map);
                } else {
                    tempMap = payTypeMap.get(reportModel.getSalespointId());
                    tempMap.put("dailyActualSettleAmountMop", tempMap.get("dailyActualSettleAmountMop").add(map.get("dailyActualSettleAmountMop")));
                    tempMap.put("dailyActualSettleAmountHkd", tempMap.get("dailyActualSettleAmountHkd").add(map.get("dailyActualSettleAmountHkd")));
                    tempMap.put("monthlyActualSettleAmount", tempMap.get("monthlyActualSettleAmount").add(map.get("monthlyActualSettleAmount")));
                    payTypeMap.put(reportModel.getSalespointId(), tempMap);
                }
            }
        }
//        mopShopPayTypeModel.setCurrency("MOP");
//        hkdShopPayTypeModel.setCurrency("HKD");
//        shopPayTypeModels.add(mopShopPayTypeModel);
//        shopPayTypeModels.add(hkdShopPayTypeModel);
        log.info("=============shopOfflineDailySettleDetails size:" + shopOfflineDailySettleDetails.size() + "===========");


        List<ShopPayTypeModel> shopPayTypeModels;
        List<ShopTakeDeliverySalespoint> listSalespoints = shopTakeDeliverySalespointService.list();

        for (ShopTakeDeliverySalespoint salesPoint : listSalespoints) {
            //POS机做日结时，必须输入销售点。只做这个销售点的日结
            if (type == 0 && salesPoint != null && salesPoint.getId().compareTo(salesPointId) != 0) {
                continue;
            }
            //日结所有销售点时，忽略已日结过的销售点
            if (salesPointId == null && !CollectionUtils.isEmpty(ignoreSalesPointIdList)
                    && ignoreSalesPointIdList.contains(String.valueOf(salesPoint.getId()))) {
                continue;
            }

            ShopOfflineDailySettle dailySettle = new ShopOfflineDailySettle();
            dailySettle.setSalespointId(salesPoint.getId());
            dailySettle.setSaleLocation(salesPoint.getPointName());

            Date now = DateUtils.truncate(new Date(), Calendar.DATE);
            dailySettle.setSettleSn(DateFormatUtils.format(new Date(), "yyyyMMddHHmmss") + RandomStringUtils.randomNumeric(3));
            dailySettle.setTradeAmountTotalHkd(tradeAmountTotalMap.get(salesPoint.getId()) != null ? tradeAmountTotalMap.get(salesPoint.getId()) : BigDecimal.ZERO);


            dailySettle.setDailyActualSettleAmountHkd(getPayTypeMapAmount(payTypeMap, "dailyActualSettleAmountHkd", salesPoint.getId()));
            dailySettle.setDailyActualSettleAmountMop(getPayTypeMapAmount(payTypeMap, "dailyActualSettleAmountMop", salesPoint.getId()));
            dailySettle.setMonthlyActualSettleAmountHkd(getPayTypeMapAmount(payTypeMap, "monthlyActualSettleAmount", salesPoint.getId()));

            dailySettle.setStatus(0);//待审批
            int offset = Integer.parseInt(sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.TIME_OFFSET));
            if (type == 0) {
                offset = 0;
            }
            Date settleTime = DateUtils.addDays(new Date(), offset);
            dailySettle.setSettleTime(DateUtils.truncate(settleTime, Calendar.DATE));
            dailySettle.setCreateTime(now);

            shopPayTypeModels = new ArrayList<>(2);
            shopPayTypeModels.add(mopShopPayTypeModelMap.get(salesPoint.getId()) != null ? mopShopPayTypeModelMap.get(salesPoint.getId()) : new ShopPayTypeModel());
            shopPayTypeModels.add(hkdShopPayTypeModelMap.get(salesPoint.getId()) != null ? hkdShopPayTypeModelMap.get(salesPoint.getId()) : new ShopPayTypeModel());
            dailySettle.setAllPayType(JSONObject.toJSONString(shopPayTypeModels));

            shopOfflineDailySettleService.save(dailySettle);
//            shopOfflineDailySettleDetails.forEach(shopOfflineDailySettleDetail -> {
//                shopOfflineDailySettleDetail.setOfflineDailySettleId(dailySettle.getId());
//            });

            shopOfflineDailySettleDetailList= settleDetailMap.get(salesPoint.getId());
            if (shopOfflineDailySettleDetailList != null && shopOfflineDailySettleDetailList.size() > 0){
                shopOfflineDailySettleDetailList.forEach(shopOfflineDailySettleDetail -> shopOfflineDailySettleDetail.setOfflineDailySettleId(dailySettle.getId()));
                shopOfflineDailySettleDetailService.saveBatch(shopOfflineDailySettleDetailList);
            }

        }


    }

    private BigDecimal getPayTypeMapAmount(Map<Long, Map<String, BigDecimal>> payTypeMap, String key, Long salesPointId) {

        if (payTypeMap.isEmpty() || payTypeMap.get(salesPointId) == null || payTypeMap.get(salesPointId).isEmpty()) {
            return BigDecimal.ZERO;
        }
        return payTypeMap.get(salesPointId).get(key);
    }

    private void initShopPayTypeModel(ShopPayTypeModel payTypeModel, BigDecimal bigDecimal) {
        payTypeModel.setAlipay(bigDecimal);
        payTypeModel.setWechat(bigDecimal);
        payTypeModel.setBank(bigDecimal);
        payTypeModel.setCash(bigDecimal);
        payTypeModel.setCheque(bigDecimal);
//        payTypeModel.setCash(BigDecimal.ZERO);
//        payTypeModel.setCheque(BigDecimal.ZERO);
        payTypeModel.setIcbcEPay(bigDecimal);
        payTypeModel.setMpay(bigDecimal);
        payTypeModel.setVisa(bigDecimal);
        payTypeModel.setMaster(bigDecimal);
        payTypeModel.setUePay(bigDecimal);
        payTypeModel.setBocPay(bigDecimal);
        payTypeModel.setMacauPass(bigDecimal);
        payTypeModel.setBankCard(bigDecimal);
        payTypeModel.setMonthly(new BigDecimal(-1));
        payTypeModel.setUnionPay(bigDecimal);
    }

    // TODO: 2022/3/31 线下结算报表
    private Map<String, BigDecimal> buildMap(ShopPayTypeModel mopShopPayTypeModel, ShopPayTypeModel hkdShopPayTypeModel, ShopPayTypeReportModel reportModel) {
        Map<String, BigDecimal> map = new HashMap<>();
        BigDecimal dailyActualSettleAmountHkd = BigDecimal.ZERO;
        BigDecimal dailyActualSettleAmountMop = BigDecimal.ZERO;
        BigDecimal monthlyActualSettleAmount = BigDecimal.ZERO;
        BigDecimal mopAmount;
        if (this.platformCurrency.equals(Constants.CENTER_ABBREVIATION)) {
            BigDecimal rate = new BigDecimal("1.0315");
             mopAmount = reportModel.getTotalAmount().multiply(rate).setScale(2, RoundingMode.HALF_DOWN);
        }else{
            mopAmount = reportModel.getTotalAmount().setScale(2, RoundingMode.HALF_DOWN);
        }

        switch (reportModel.getPayType()) {
            case 1:
                mopShopPayTypeModel.setAlipay(mopShopPayTypeModel.getAlipay().add(mopAmount));
                hkdShopPayTypeModel.setAlipay(new BigDecimal(-1));
                dailyActualSettleAmountMop = dailyActualSettleAmountMop.add(mopAmount);
                break;
            case 2:
                mopShopPayTypeModel.setWechat(mopShopPayTypeModel.getWechat().add(mopAmount));
                hkdShopPayTypeModel.setWechat(new BigDecimal(-1));
                dailyActualSettleAmountMop = dailyActualSettleAmountMop.add(mopAmount);
                break;
            case 3:
                mopShopPayTypeModel.setBank(mopShopPayTypeModel.getBank().add(mopAmount));
                hkdShopPayTypeModel.setBank(new BigDecimal(-1));
                dailyActualSettleAmountMop = dailyActualSettleAmountMop.add(mopAmount);
                break;
            case 8:
                if (this.platformCurrency.equals(Constants.CENTER_ABBREVIATION)) {
                    if (StringUtils.isNotEmpty(reportModel.getMopPrice())) {
                        mopShopPayTypeModel.setCash(mopShopPayTypeModel.getCash().add(new BigDecimal(reportModel.getMopPrice())));
                        dailyActualSettleAmountMop = dailyActualSettleAmountMop.add(new BigDecimal(reportModel.getMopPrice()));
                    } else {
                        mopShopPayTypeModel.setCash(mopShopPayTypeModel.getCash().add(BigDecimal.ZERO));
                    }
                    if (StringUtils.isNotEmpty(reportModel.getHkdPrice())) {
                        hkdShopPayTypeModel.setCash(hkdShopPayTypeModel.getCash().add(new BigDecimal(reportModel.getHkdPrice())));
                        dailyActualSettleAmountHkd = dailyActualSettleAmountHkd.add(new BigDecimal(reportModel.getHkdPrice()));
                    }
                }else{
                    mopShopPayTypeModel.setCash(mopShopPayTypeModel.getCash().add(mopAmount));
                    hkdShopPayTypeModel.setCash(new BigDecimal(-1));
                    dailyActualSettleAmountMop = dailyActualSettleAmountMop.add(mopAmount);
                }
                /*if (this.shopType.equals(Constants.SHOP_TYPE_DOMESTIC)) {
                    mopShopPayTypeModel.setCash(mopShopPayTypeModel.getCash().add(mopAmount));
                    hkdShopPayTypeModel.setCash(new BigDecimal(-1));
                    dailyActualSettleAmountMop = dailyActualSettleAmountMop.add(mopAmount);
                } else {
                    if (StringUtils.isNotEmpty(reportModel.getMopPrice())) {
                        mopShopPayTypeModel.setCash(mopShopPayTypeModel.getCash().add(new BigDecimal(reportModel.getMopPrice())));
                        dailyActualSettleAmountMop = dailyActualSettleAmountMop.add(new BigDecimal(reportModel.getMopPrice()));
                    } else {
                        mopShopPayTypeModel.setCash(mopShopPayTypeModel.getCash().add(BigDecimal.ZERO));
                    }
                    if (StringUtils.isNotEmpty(reportModel.getHkdPrice())) {
                        hkdShopPayTypeModel.setCash(hkdShopPayTypeModel.getCash().add(new BigDecimal(reportModel.getHkdPrice())));
                        dailyActualSettleAmountHkd = dailyActualSettleAmountHkd.add(new BigDecimal(reportModel.getHkdPrice()));
                    }
                }*/

                break;
            case 9:
                mopShopPayTypeModel.setBankCard(mopShopPayTypeModel.getBankCard().add(mopAmount));
                hkdShopPayTypeModel.setBankCard(new BigDecimal(-1));
                dailyActualSettleAmountMop = dailyActualSettleAmountMop.add(mopAmount);
                break;
            case 10:
                if (this.platformCurrency.equals(Constants.CENTER_ABBREVIATION)) {
                    if (StringUtils.isNotEmpty(reportModel.getMopPrice())) {
                        mopShopPayTypeModel.setCheque(mopShopPayTypeModel.getCheque().add(new BigDecimal(reportModel.getMopPrice())));
                        dailyActualSettleAmountMop = dailyActualSettleAmountMop.add(new BigDecimal(reportModel.getMopPrice()));
                    } else {
                        mopShopPayTypeModel.setCheque(mopShopPayTypeModel.getCheque().add(BigDecimal.ZERO));
                    }
                    if (StringUtils.isNotEmpty(reportModel.getHkdPrice())) {
                        hkdShopPayTypeModel.setCheque(hkdShopPayTypeModel.getCheque().add(new BigDecimal(reportModel.getHkdPrice())));
                        dailyActualSettleAmountHkd = dailyActualSettleAmountHkd.add(new BigDecimal(reportModel.getHkdPrice()));
                    } else {
                        hkdShopPayTypeModel.setCheque(BigDecimal.ZERO);
                    }
                }else{
                    mopShopPayTypeModel.setCheque(mopShopPayTypeModel.getCheque().add(mopAmount));
                    hkdShopPayTypeModel.setCheque(new BigDecimal(-1));
                    dailyActualSettleAmountMop = dailyActualSettleAmountMop.add(mopAmount);
                }

                /*if (this.shopType.equals(Constants.SHOP_TYPE_DOMESTIC)) {
                    mopShopPayTypeModel.setCheque(mopShopPayTypeModel.getCheque().add(mopAmount));
                    hkdShopPayTypeModel.setCheque(new BigDecimal(-1));
                    dailyActualSettleAmountMop = dailyActualSettleAmountMop.add(mopAmount);
                } else {
                    if (StringUtils.isNotEmpty(reportModel.getMopPrice())) {
                        mopShopPayTypeModel.setCheque(mopShopPayTypeModel.getCheque().add(new BigDecimal(reportModel.getMopPrice())));
                        dailyActualSettleAmountMop = dailyActualSettleAmountMop.add(new BigDecimal(reportModel.getMopPrice()));
                    } else {
                        mopShopPayTypeModel.setCheque(mopShopPayTypeModel.getCheque().add(BigDecimal.ZERO));
                    }
                    if (StringUtils.isNotEmpty(reportModel.getHkdPrice())) {
                        hkdShopPayTypeModel.setCheque(hkdShopPayTypeModel.getCheque().add(new BigDecimal(reportModel.getHkdPrice())));
                        dailyActualSettleAmountHkd = dailyActualSettleAmountHkd.add(new BigDecimal(reportModel.getHkdPrice()));
                    } else {
                        hkdShopPayTypeModel.setCheque(BigDecimal.ZERO);
                    }
                }*/

                break;
            case 11:
                mopShopPayTypeModel.setIcbcEPay(mopShopPayTypeModel.getIcbcEPay().add(mopAmount));
                hkdShopPayTypeModel.setIcbcEPay(new BigDecimal(-1));
                dailyActualSettleAmountMop = dailyActualSettleAmountMop.add(mopAmount);
                break;
            case 12:
                mopShopPayTypeModel.setMpay(mopShopPayTypeModel.getMpay().add(mopAmount));
                hkdShopPayTypeModel.setMpay(new BigDecimal(-1));
                dailyActualSettleAmountMop = dailyActualSettleAmountMop.add(mopAmount);
                break;
            case 13:
                mopShopPayTypeModel.setVisa(mopShopPayTypeModel.getVisa().add(mopAmount));
                hkdShopPayTypeModel.setVisa(new BigDecimal(-1));
                dailyActualSettleAmountMop = dailyActualSettleAmountMop.add(mopAmount);
                break;
            case 14:
                mopShopPayTypeModel.setMaster(mopShopPayTypeModel.getMaster().add(mopAmount));
                hkdShopPayTypeModel.setMaster(new BigDecimal(-1));
                dailyActualSettleAmountMop = dailyActualSettleAmountMop.add(mopAmount);
                break;
            case 15:
                mopShopPayTypeModel.setUePay(mopShopPayTypeModel.getUePay().add(mopAmount));
                hkdShopPayTypeModel.setUePay(new BigDecimal(-1));
                dailyActualSettleAmountMop = dailyActualSettleAmountMop.add(mopAmount);
                break;
            case 16:
                mopShopPayTypeModel.setBocPay(mopShopPayTypeModel.getBocPay().add(mopAmount));
                hkdShopPayTypeModel.setBocPay(new BigDecimal(-1));
                dailyActualSettleAmountMop = dailyActualSettleAmountMop.add(mopAmount);
                break;
            case 17:
                mopShopPayTypeModel.setMacauPass(mopShopPayTypeModel.getMacauPass().add(mopAmount));
                hkdShopPayTypeModel.setMacauPass(new BigDecimal(-1));
                dailyActualSettleAmountMop = dailyActualSettleAmountMop.add(mopAmount);
                break;
            case 18:
                mopShopPayTypeModel.setMonthly(new BigDecimal(-1));
                hkdShopPayTypeModel.setMonthly(new BigDecimal(-1));
                monthlyActualSettleAmount = monthlyActualSettleAmount.add(reportModel.getTotalAmount());
                break;
            case 19:
                mopShopPayTypeModel.setUnionPay(mopShopPayTypeModel.getUnionPay().add(mopAmount));
                hkdShopPayTypeModel.setUnionPay(new BigDecimal(-1));
                dailyActualSettleAmountMop = dailyActualSettleAmountMop.add(mopAmount);
                break;
        }
        map.put("dailyActualSettleAmountMop", dailyActualSettleAmountMop);
        map.put("dailyActualSettleAmountHkd", dailyActualSettleAmountHkd);
        map.put("monthlyActualSettleAmount", monthlyActualSettleAmount);

        return map;
    }

    private ShopOfflineDailySettleDetail buildSettleDetail(ShopOrderProductExModel model) {
        ShopOfflineDailySettleDetail settleDetail = new ShopOfflineDailySettleDetail();
        settleDetail.setOrderSn(model.getOrderSn());
        settleDetail.setProductId(model.getProductId());
        settleDetail.setProductSn(model.getProductSn());
        settleDetail.setProductName(model.getProductName());
        settleDetail.setSaleQuantity(model.getProductQuantity());
        settleDetail.setProductPrice(model.getProductPrice());
        settleDetail.setMemberDiscountAmount(model.getPromotionAmount());
        settleDetail.setTotalAmount(model.getRealAmount());
        settleDetail.setPayType(model.getPayType());
        settleDetail.setMemberPhone(model.getMemberPhone());
        settleDetail.setMemberUsername(model.getMemberUsername());
        settleDetail.setSourceType(model.getSourceType());
        settleDetail.setOrderCreateTime(model.getCreateTime());
        if (model.getPayType().equals(PayTypeEnum.MONTHLY.getCode())) {
            settleDetail.setSort(0);
        } else {
            settleDetail.setSort(1);
        }
        return settleDetail;
    }

}
