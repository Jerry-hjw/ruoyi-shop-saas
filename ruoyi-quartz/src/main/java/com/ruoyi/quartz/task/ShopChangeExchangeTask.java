package com.ruoyi.quartz.task;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.shop.common.enums.*;
import com.ruoyi.shop.domain.*;
import com.ruoyi.shop.handler.AsyncHandler;
import com.ruoyi.shop.model.ShopChangeExchangeTaskModel;
import com.ruoyi.shop.model.ShopProductChangePriceCompositeModel;
import com.ruoyi.shop.service.*;
import com.ruoyi.system.service.ISysUserService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Future;
import java.util.stream.Collectors;

/**
 * 汇率调整-生成调价单定時任務
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Component("ShopChangeExchangeTask")
public class ShopChangeExchangeTask {
    private static final Logger logger = LoggerFactory.getLogger(ShopChangeExchangeTask.class);

    private final IShopChangeExchangeService changeExchangeService;
    private final IShopProductService shopProductService;
    private final PlatformTransactionManager platformTransactionManager;
    private final TransactionDefinition transactionDefinition;
    private final IShopChangeProductPriceService iShopChangeProductPriceService;
    private final ISysUserService iSysUserService;
    private final IShopChangeProductPriceDetailService changeProductPriceDetailService;
    private final IShopChangeProductPriceHistoryService changeProductPriceHistoryService;
    private final IShopChangeProductPriceDetailCompositeService changeProductPriceDetailCompositeService;
    private final IShopDomesticWarehouseService domesticWarehouseService;
    private final IShopOverseasWarehouseService overseasWarehouseService;
    private final IShopBondedWarehouseService bondedWarehouseService;
    private final IShopSkuStockService skuStockService;
    private final AsyncHandler asyncHandler;
    private final IShopProductCombinRemovableService iShopProductCombinRemovableService;
    private final IShopBaseExchangeRateService shopBaseExchangeRateService;
    private final IShopChangeExchangeDetailService shopChangeExchangeDetailService;

    private final ThreadPoolTaskExecutor executor;

    @Value("${common.platformCurrency}")
    private String platformCurrency;
    @Value("${common.shopType}")
    private String shopType;

    private static Long shopChangeExchangeId;

    private static Integer warehouseType;

    //每次查询200条数据
    private static final Integer PAGESIZE = 200;


    private static Map<String, BigDecimal> exchangeRateMap;


    public void changPrice() {
        logger.info("--------------ShopChangeExchangeTask begin--------------");
        ShopChangeExchange shopChangeExchange = changeExchangeService.lambdaQuery()
                .eq(ShopChangeExchange::getStatus, ShopChangeExchangeStatusEnums.PENDING.getCode())
                .one();
        if (Objects.isNull(shopChangeExchange)) {
            logger.info("--------------ShopChangeExchangeTask end--------------");
            return;
        }
        shopChangeExchangeId = shopChangeExchange.getId();
        List<ShopChangeExchangeDetail> exchangeList = shopChangeExchangeDetailService.lambdaQuery()
                .eq(ShopChangeExchangeDetail::getChangeExchangeId, shopChangeExchangeId).list();
        logger.info("有{}个币种需要自动调价", exchangeList.size());
        if (CollectionUtil.isEmpty(exchangeList)) {
            updateShopChangeExchange(shopChangeExchange.getId(), null,null);
            logger.info("--------------ShopChangeExchangeTask end--------------");
            return;
        }
        exchangeRateMap = exchangeList.stream().collect(Collectors.toMap(ShopChangeExchangeDetail::getTargetCurrency, ShopChangeExchangeDetail::getExchangeRate));
        //admin用户
        SysUser user = iSysUserService.lambdaQuery()
                .eq(SysUser::getId, 2L)
                .select(SysUser::getId, SysUser::getUserName)
                .one();

        Long userId = user.getId();
        String userName = user.getUserName();
        warehouseType = "DOMESTIC".equals(shopType) ? 1 : 2;
        changeExchangeService.updateChangeExchange(shopChangeExchange.getId(), ShopChangeExchangeStatusEnums.PROCESSING.getCode());

        List<String> currencyList = exchangeList.stream().map(ShopChangeExchangeDetail::getTargetCurrency).collect(Collectors.toList());

        Integer count = shopProductService.getProductPricesCount(warehouseType, currencyList);
        logger.info("products.size:{}", count);
        if (count <= 0) {
            updateShopChangeExchange(shopChangeExchange.getId(), null, exchangeList);
            logger.info("--------------ShopChangeExchangeTask end--------------");
            return;
        }
        int loopNum = count / PAGESIZE;
        loopNum = count % PAGESIZE > 0 ? (loopNum + 1) : loopNum;
        Map<Integer, List<ShopChangeExchangeTaskModel>> map = new ConcurrentHashMap<>(2);
        map.put(1, new ArrayList<>());
        map.put(2, new ArrayList<>());

        //获取所有非套装，参与自动改价，与目标币种相同的商品,剔除锚定币种为当前平台的币种
        List<Future<Map<Integer, List<ShopChangeExchangeTaskModel>>>> listMap = new ArrayList<>();
        for (int i = 0; i < loopNum; i++) {
            int finalI = i;
            Map<Integer, List<ShopChangeExchangeTaskModel>> finalMap = new ConcurrentHashMap<>(2);
            Future<Map<Integer, List<ShopChangeExchangeTaskModel>>> future = CompletableFuture.supplyAsync(() ->
                    multithreading(finalMap, finalI * PAGESIZE, currencyList), executor);
            listMap.add(future);
        }
        TransactionStatus transactionStatus = platformTransactionManager.getTransaction(transactionDefinition);
        try {
            for (Future<Map<Integer, List<ShopChangeExchangeTaskModel>>> future : listMap) {
                Map<Integer, List<ShopChangeExchangeTaskModel>> itemMap = future.get();
                itemMap.forEach((key, value) -> map.get(key).addAll(value));
            }
            if (CollectionUtil.isEmpty(map)) {
                updateShopChangeExchange(shopChangeExchange.getId(), null, exchangeList);
                return;
            }
            JSONObject jsonObject = new JSONObject();
            //生成待审批的调价单
            if (map.containsKey(1)) {
                List<ShopChangeExchangeTaskModel> shopProductModels1 = map.get(1);
                if (CollectionUtil.isNotEmpty(shopProductModels1)) {
                    ShopChangeProductPrice shopChangeProductPrice = createShopChangeProductPrice(shopProductModels1, userId, warehouseType);

                    jsonObject.put("manualChange", shopChangeProductPrice.getId());
                }
            }


            if (map.containsKey(2)) {
                List<ShopChangeExchangeTaskModel> shopProductModels2 = map.get(2);

                //生成调价单，并审批
                if (CollectionUtil.isNotEmpty(shopProductModels2)) {
                    ShopChangeProductPrice shopChangeProductPrice = approveShopChangeProductPrice(shopProductModels2, userId, userName, warehouseType);
                    jsonObject.put("autoChange", shopChangeProductPrice.getId());
                }
            }
            updateShopChangeExchange(shopChangeExchange.getId(), jsonObject.toString(), exchangeList);
            platformTransactionManager.commit(transactionStatus);
        } catch (Exception e) {
            logger.error("ShopChangeExchangeTask---error:", e);
            platformTransactionManager.rollback(transactionStatus);
            changeExchangeService.updateChangeExchange(shopChangeExchange.getId(), ShopChangeExchangeStatusEnums.PENDING.getCode());
        }finally {
            logger.info("--------------ShopChangeExchangeTask end--------------");
        }

    }

    /**
     * 将以前的汇率单改为已失效,将新增的汇率变更为已完成,将汇率更新到基础汇率表
     */
    private void updateShopChangeExchange(Long shopChangeExchangeId, String json, List<ShopChangeExchangeDetail> exchangeList) {
        changeExchangeService.lambdaUpdate()
                .set(ShopChangeExchange::getStatus, ShopChangeExchangeStatusEnums.EXPIRED.getCode())
                .eq(ShopChangeExchange::getStatus, ShopChangeExchangeStatusEnums.COMPLETED.getCode())
                .update();
        changeExchangeService.lambdaUpdate()
                .set(ShopChangeExchange::getStatus, ShopChangeExchangeStatusEnums.COMPLETED.getCode())
                .set(ShopChangeExchange::getChangeProductPriceInfo, json)
                .eq(ShopChangeExchange::getId, shopChangeExchangeId)
                .update();
        if (CollectionUtil.isNotEmpty(exchangeList)) {
            List<ShopBaseExchangeRate> list = new ArrayList<>();
            exchangeList.forEach(item -> {
                ShopBaseExchangeRate shopBaseExchangeRate = new ShopBaseExchangeRate();
                shopBaseExchangeRate.setExchangeRate(item.getExchangeRate());
                shopBaseExchangeRate.setTargetCurrency(item.getTargetCurrency());
                shopBaseExchangeRate.setSourceCurrency(platformCurrency);
                list.add(shopBaseExchangeRate);
            });
            shopBaseExchangeRateService.saveOrUpdateBatch(list);
        }

    }

    private Map<Integer, List<ShopChangeExchangeTaskModel>> multithreading(Map<Integer, List<ShopChangeExchangeTaskModel>> map,
                                                                           int currenPage, List<String> currencyList) {
        List<ShopChangeExchangeTaskModel> products = shopProductService.getProductPrices(
                currenPage,
                PAGESIZE,
                warehouseType,
                currencyList);

        BigDecimal exchangePercentage;
        for (ShopChangeExchangeTaskModel product : products) {
            if (product.getLastExchangeRate().compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }
            //汇率浮动比例
            BigDecimal newExchangeRate = exchangeRateMap.get(product.getExchangeCurrency());
            product.setNewExchangeRate(newExchangeRate);
            exchangePercentage = newExchangeRate.subtract(product.getLastExchangeRate()).divide(product.getLastExchangeRate(), 6, RoundingMode.HALF_UP);

            logger.info("商品Id:{},商品汇率浮动比例:{}", product.getProductId(), exchangePercentage);

            if (exchangePercentage.compareTo(BigDecimal.ZERO) == 0) {
                continue;
            }
            //商品加权平均成本价
            BigDecimal unitCost = iShopChangeProductPriceService.getUnitCost(warehouseType, product.getProductId(), product.getSkuStockId());
            unitCost = numberComparison(unitCost);
            logger.info("商品加权平均成本价:{}", unitCost);
            if (unitCost.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }
            product.setUnitCost(unitCost);
            //汇率变动不在商品汇率浮动比例内则进行调价
            if (exchangePercentage.compareTo(new BigDecimal("-" + product.getExchangeFloatingRatio())) < 0
                    || exchangePercentage.compareTo(product.getExchangeMaxFloatingRatio()) > 0) {
                //添加进调价map
                calSalesPrice(product, exchangePercentage, map);
            }
        }
        return map;
    }

    private void priceCalculation(ShopChangeExchangeTaskModel model,
                                  BigDecimal exchangePercentage) {
        model.setUnitCost(calPrice(model.getUnitCost(), exchangePercentage));
        BigDecimal originalPrice = calPrice(model.getOriginalPrice(), exchangePercentage);
        //零售价个位数取整 55/10 = 5.5 =6 *10 = 60
        originalPrice = originalPrice.divide(BigDecimal.TEN, 0, RoundingMode.HALF_UP)
                .multiply(BigDecimal.TEN).setScale(0, RoundingMode.HALF_UP);
        model.setOriginalPrice(originalPrice);
        model.setPrice(calPrice(model.getPrice(), exchangePercentage));
        model.setAgentPrice(calPrice(model.getAgentPrice(), exchangePercentage));
        model.setSecAgentPrice(calPrice(model.getSecAgentPrice(), exchangePercentage));
        model.setRegionalAgentPrice(calPrice(model.getRegionalAgentPrice(), exchangePercentage));
        model.setProvincialAgentPrice(calPrice(model.getProvincialAgentPrice(), exchangePercentage));
        model.setTotalProfitPrice(calPrice(model.getTotalProfitPrice(), exchangePercentage));
        model.setTotalProfit(calPrice(model.getTotalProfit(), exchangePercentage));
    }

    /**
     * 新价格 = 旧价格 + (旧价格*汇率浮动比例)
     *
     * @param price      旧价格
     * @param percentage 汇率浮动比例
     * @return 新价格
     */
    private BigDecimal calPrice(BigDecimal price, BigDecimal percentage) {
        return price.multiply(percentage).add(price).setScale(0, RoundingMode.HALF_UP);
    }

    private ShopChangeProductPrice approveShopChangeProductPrice(List<ShopChangeExchangeTaskModel> list,
                                                                 Long userId,
                                                                 String userName,
                                                                 Integer warehouseType) {
        ShopChangeProductPrice changeProductPrice = createShopChangeProductPrice(list, userId, warehouseType);
        Long changeProductPriceId = changeProductPrice.getId();
        List<ShopChangeProductPriceHistory> historyList = new ArrayList<>();

        List<ShopSkuStock> shopSkuStockList = new ArrayList<>();
        List<ShopChangeProductPriceDetail> detailList = this.changeProductPriceDetailService.lambdaQuery()
                .eq(ShopChangeProductPriceDetail::getChangeProductPriceId, changeProductPriceId)
                .list();

        if (detailList != null && detailList.size() > 0) {

            ShopChangeProductPriceHistory history;
            for (ShopChangeProductPriceDetail detail : detailList) {
                //TODO compositeModels无数据
                List<ShopProductChangePriceCompositeModel> compositeModels = buildCompositeModelList(changeProductPriceDetailCompositeService.getModelListById(null, detail.getId()));

                detail.setCompositeModelList(compositeModels);
                history = new ShopChangeProductPriceHistory();

                WarehouseTypeEnum warehouseTypeEnum = WarehouseTypeEnum.convert(warehouseType);
                if (Objects.equals(detail.getProductType(), ProductType.COMBINPRODUCT.getCode())) {
                    continue;
                }
                switch (warehouseTypeEnum) {
                    case DOMESTIC:
                        ShopDomesticWarehouse domesticWarehouse = domesticWarehouseService.getOneByProductId(detail.getProductId());
                        if (domesticWarehouse != null) {
                            setWarehousePriceAndHistory(shopSkuStockList, history, detail, domesticWarehouse);
                            domesticWarehouseService.updateById(domesticWarehouse);
                            // 异步修改购物车价格
                            asyncHandler.updateCartItemPrice(domesticWarehouse, domesticWarehouse, warehouseTypeEnum.getCode(), userId, userName);
                            // ① 修改并更新复合商品价格；② 返回更新历史
                            historyList.addAll(this.updateCompositeProductPrice(detail, warehouseTypeEnum.getCode(), userId, userName));
                        }
                        break;

                    case OVERSEAS:
                        ShopOverseasWarehouse overseasWarehouse = overseasWarehouseService.getOneByProductId(detail.getProductId());
                        if (overseasWarehouse != null) {
                            setWarehousePriceAndHistory(shopSkuStockList, history, detail, overseasWarehouse);
                            overseasWarehouseService.updateById(overseasWarehouse);
                            // 异步修改购物车价格
                            asyncHandler.updateCartItemPrice(overseasWarehouse, overseasWarehouse, warehouseTypeEnum.getCode(), userId, userName);
                            // ① 修改并更新复合商品价格；② 返回更新历史
                            historyList.addAll(this.updateCompositeProductPrice(detail, warehouseTypeEnum.getCode(), userId, userName));

                        }
                        break;
                    default:
                        continue;
                }
                iShopChangeProductPriceService.recordOldPrice(detail);
                historyList.add(history);
            }
            changeProductPriceDetailService.updateBatchById(detailList);

            shopProductService.batchUpdateRateByChangeProductPriceId(changeProductPriceId);
        }
        changeProductPrice.setStatus(ChangeProductPriceStatusEnum.SUCCESS.getCode());
        changeProductPrice.setApprover(userId);
        changeProductPrice.setApproveTime(new Date());

        //异步修改购物车价格
        if (shopSkuStockList.size() > 0) {
            asyncHandler.updateCartItemPrice(shopSkuStockList, userId, userName);
        }

        // 插入历史
        if (historyList.size() > 0) {
            for (ShopChangeProductPriceHistory h : historyList) {
                h.setWarehouseType(warehouseType);
                h.setCreator(changeProductPrice.getCreator());
                h.setCreateTime(changeProductPrice.getCreateTime());
                h.setApprover(changeProductPrice.getApprover());
                h.setApproveTime(changeProductPrice.getApproveTime());
                h.setScppId(changeProductPrice.getId());
            }
            changeProductPriceHistoryService.saveBatch(historyList);
        }

        iShopChangeProductPriceService.updateById(changeProductPrice);

        return changeProductPrice;

    }

    private void setWarehousePriceAndHistory(List<ShopSkuStock> shopSkuStockList, ShopChangeProductPriceHistory history, ShopChangeProductPriceDetail detail, ShopSuperWarehouse warehouse) {
        if (detail.getSkuStockId() == null) {
            setWarehouseProductPrice(warehouse, detail, history);
        } else {
            ShopSkuStock skuStock = skuStockService.getById(detail.getSkuStockId());
            if (skuStock != null) {
                shopSkuStockList.add(this.updateSkuStockPrice(warehouse, skuStock, detail, history));
            }
        }
    }


    private ShopChangeProductPrice createShopChangeProductPrice(List<ShopChangeExchangeTaskModel> list, Long userId, Integer warehouseType) {
        // 保存单
        ShopChangeProductPrice changeProductPrice = new ShopChangeProductPrice();
        changeProductPrice.setStatus(ChangeProductPriceStatusEnum.WAITING_CHECK.getCode());
        changeProductPrice.setRemark("由于汇率变更自动生成,汇率单编号为:" + shopChangeExchangeId);
        changeProductPrice.setTitle("系统自动生成");
        changeProductPrice.setCreator(userId);
        changeProductPrice.setCreateTime(new Date());
        changeProductPrice.setType(1);
        iShopChangeProductPriceService.save(changeProductPrice);
        List<ShopChangeProductPriceDetail> shopChangeProductPriceDetailList = new ArrayList<>();
        for (ShopChangeExchangeTaskModel model : list) {
            ShopChangeProductPriceDetail detail = new ShopChangeProductPriceDetail();
            BeanUtils.copyProperties(model, detail);
            detail.setChangeProductPriceId(changeProductPrice.getId());
            detail.setWarehouseType(warehouseType);
            detail.setExchangeRateBefore(model.getLastExchangeRate());
            detail.setExchangeRateAfter(model.getNewExchangeRate());
            detail.setType(2);
            shopChangeProductPriceDetailList.add(detail);
        }
        changeProductPriceDetailService.saveBatch(shopChangeProductPriceDetailList);
        return changeProductPrice;
    }

    /**
     * 计算新销售价= 旧销售价 + (旧销售价)
     *
     * @param exchangePercentage 汇率浮动比例
     */
    private void calSalesPrice(ShopChangeExchangeTaskModel product,
                               BigDecimal exchangePercentage,
                               Map<Integer, List<ShopChangeExchangeTaskModel>> map) {
        BigDecimal oldSalesPrice = product.getPrice();
        logger.info("商品原销售价:{}", oldSalesPrice);
        BigDecimal exchangeMinProfit = product.getExchangeMinProfit();
        logger.info("商品最低利润:{}", exchangeMinProfit);
        //价格计算
        BigDecimal newSalesPrice = calPrice(oldSalesPrice, exchangePercentage);
        logger.info("商品新销售价:{}", newSalesPrice);
        //本次调价利润=新销售价减去成本价
        BigDecimal profit = newSalesPrice.subtract(product.getUnitCost());
        logger.info("本次调价利润:{}", profit);
        if (profit.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }

        //商品价格计算
        priceCalculation(product, exchangePercentage);
        //大于0小于最低利润
        if (profit.compareTo(exchangeMinProfit) <= 0) {
            if (!map.containsKey(1)) {
                map.put(1, new CopyOnWriteArrayList<>());
            }
            map.get(1).add(product);
        }
        //大于最低利润
        if (profit.compareTo(exchangeMinProfit) > 0) {
            if (!map.containsKey(2)) {
                map.put(2, new CopyOnWriteArrayList<>());
            }
            map.get(2).add(product);
        }
    }

    private List<ShopProductChangePriceCompositeModel> buildCompositeModelList(List<ShopChangeProductPriceDetailComposite> compositeList) {
        List<ShopProductChangePriceCompositeModel> compositeModelList = new ArrayList<>();

        for (ShopChangeProductPriceDetailComposite o : compositeList) {
            compositeModelList.add(createProductChangePriceCompositeModel(o));
        }
        return compositeModelList;
    }

    private ShopProductChangePriceCompositeModel createProductChangePriceCompositeModel(ShopChangeProductPriceDetailComposite o) {
        ShopProductChangePriceCompositeModel model = new ShopProductChangePriceCompositeModel();

        model.setProductNum(o.getProductNum());
        model.setCompositeProductId(o.getCompositeProductId());
        model.setProductName(o.getProductName());

        model.setUnitCost(o.getUnitCost());
        model.setInPrice(o.getInPrice());
        model.setNewPrice(o.getNewPrice());
        model.setStock(o.getStock());
        model.setType(o.getType());

        model.setPrice(o.getPrice());
        model.setPriceBefore(o.getPriceBefore());
        model.setOriginalPrice(o.getOriginalPrice());
        model.setOriginalPriceBefore(o.getOriginalPriceBefore());
        model.setAgentPrice(o.getAgentPrice());
        model.setAgentPriceBefore(o.getAgentPriceBefore());
        model.setSecAgentPrice(o.getSecAgentPrice());
        model.setSecAgentPriceBefore(o.getSecAgentPriceBefore());
        model.setRegionalAgentPrice(o.getRegionalAgentPrice());
        model.setRegionalAgentPriceBefore(o.getRegionalAgentPriceBefore());
        model.setProvincialAgentPrice(o.getProvincialAgentPrice());
        model.setProvincialAgentPriceBefore(o.getProvincialAgentPriceBefore());
        model.setTotalProfitPrice(o.getTotalProfitPrice());
        model.setTotalProfitPriceBefore(o.getTotalProfitPriceBefore());
        model.setTotalProfit(o.getTotalProfit());
        model.setTotalProfitBefore(o.getTotalProfitBefore());

        return model;
    }

    /**
     * 判断金额是否为null
     *
     */
    private BigDecimal numberComparison(BigDecimal number) {
        return Objects.isNull(number) ? BigDecimal.ZERO : number;
    }

    private void setWarehouseProductPrice(ShopSuperWarehouse warehouse, ShopChangeProductPriceDetail detail, ShopChangeProductPriceHistory history) {

        BigDecimal newPrice = numberComparison(detail.getPrice());
        BigDecimal newAgentPrice = numberComparison(detail.getAgentPrice());
        BigDecimal newSecAgentPrice = numberComparison(detail.getSecAgentPrice());
        BigDecimal newRegionalAgentPrice = numberComparison(detail.getRegionalAgentPrice());
        BigDecimal newProvincialAgentPrice = numberComparison(detail.getProvincialAgentPrice());
        BigDecimal newOriginalPrice = numberComparison(detail.getOriginalPrice());
        BigDecimal newTotalProfitPrice = numberComparison(detail.getTotalProfitPrice());
        BigDecimal newTotalProfit = numberComparison(detail.getTotalProfit());

        BigDecimal oldPrice = numberComparison(warehouse.getPrice());
        BigDecimal oldAgentPrice = numberComparison(warehouse.getAgentPrice());
        BigDecimal oldSecAgentPrice = numberComparison(warehouse.getSecAgentPrice());
        BigDecimal oldRegionalAgentPrice = numberComparison(warehouse.getRegionalAgentPrice());
        BigDecimal oldProvincialAgentPrice = numberComparison(warehouse.getProvincialAgentPrice());
        BigDecimal oldOriginalPrice = numberComparison(warehouse.getOriginalPrice());
        BigDecimal oldTotalProfitPrice;
        BigDecimal oldTotalProfit;
        ShopChangeProductPriceHistory shopChangeProductPriceHistory = changeProductPriceHistoryService.getOneNewestByProduct(detail.getProductId(), detail.getSkuStockId(), detail.getWarehouseType());
        if (shopChangeProductPriceHistory == null) {
            oldTotalProfitPrice = BigDecimal.ZERO;
            oldTotalProfit = BigDecimal.ZERO;
        } else {
            oldTotalProfitPrice = shopChangeProductPriceHistory.getTotalProfitPriceAfter();
            oldTotalProfit = shopChangeProductPriceHistory.getTotalProfit();
        }
        warehouse.setPrice(newPrice);
        warehouse.setAgentPrice(newAgentPrice);
        warehouse.setSecAgentPrice(newSecAgentPrice);
        warehouse.setRegionalAgentPrice(newRegionalAgentPrice);
        warehouse.setProvincialAgentPrice(newProvincialAgentPrice);
        warehouse.setOriginalPrice(detail.getOriginalPrice());
        // 设置历史
        updateChangePriceHis(history, warehouse.getProductId(), null, newPrice, newAgentPrice, newSecAgentPrice, newRegionalAgentPrice, newProvincialAgentPrice,
                newOriginalPrice, newTotalProfitPrice, newTotalProfit, oldPrice, oldAgentPrice, oldSecAgentPrice, oldRegionalAgentPrice, oldProvincialAgentPrice,
                oldOriginalPrice, oldTotalProfitPrice, oldTotalProfit,
                detail.getExchangeCurrency(),
                detail.getExchangeRateBefore(),
                detail.getExchangeRateAfter());

    }

    private void updateChangePriceHis(ShopChangeProductPriceHistory history,
                                      Long ProductID,
                                      Long skuStockId,
                                      BigDecimal newPrice,
                                      BigDecimal newAgentPrice,
                                      BigDecimal newSecAgentPrice,
                                      BigDecimal newRegionalAgentPrice,
                                      BigDecimal newProvincialAgentPrice,
                                      BigDecimal newOriginalPrice,
                                      BigDecimal newTotalProfitPrice,
                                      BigDecimal newTotalProfit,
                                      BigDecimal oldPrice,
                                      BigDecimal oldAgentPrice,
                                      BigDecimal oldSecAgentPrice,
                                      BigDecimal oldRegionalAgentPrice,
                                      BigDecimal oldProvincialAgentPrice,
                                      BigDecimal oldOriginalPrice,
                                      BigDecimal oldTotalProfitPrice,
                                      BigDecimal oldTotalProfit,
                                      String exchangeCurrency,
                                      BigDecimal exchangeRateBefore,
                                      BigDecimal exchangeRateAfter
    ) {
        history.setProductId(ProductID);
        history.setSkuStockId(skuStockId);
        history.setPriceBefore(oldPrice);
        history.setPriceAfter(newPrice);
        history.setAgentPriceBefore(oldAgentPrice);
        history.setAgentPriceAfter(newAgentPrice);
        history.setSecAgentPriceBefore(oldSecAgentPrice);
        history.setSecAgentPriceAfter(newSecAgentPrice);
        history.setRegionalAgentPriceBefore(oldRegionalAgentPrice);
        history.setRegionalAgentPriceAfter(newRegionalAgentPrice);
        history.setProvincialAgentPriceBefore(oldProvincialAgentPrice);
        history.setProvincialAgentPriceAfter(newProvincialAgentPrice);
        history.setOriginalPriceBefore(oldOriginalPrice);
        history.setOriginalPriceAfter(newOriginalPrice);
        history.setTotalProfitPriceBefore(oldTotalProfitPrice);
        history.setTotalProfitPriceAfter(newTotalProfitPrice);
        history.setTotalProfit(newTotalProfit);
        history.setTotalProfitBefore(oldTotalProfit);
        history.setType(1);
        history.setExchangeCurrency(exchangeCurrency);
        history.setExchangeRateBefore(exchangeRateBefore);
        history.setExchangeRateAfter(exchangeRateAfter);
    }

    /**
     * 更新skuStock，warehouse，设置history
     */
    private ShopSkuStock updateSkuStockPrice(ShopSuperWarehouse warehouse,
                                             ShopSkuStock skuStock,
                                             ShopChangeProductPriceDetail detail,
                                             ShopChangeProductPriceHistory history) {
        BigDecimal newPrice = numberComparison(detail.getPrice());
        BigDecimal newAgentPrice = numberComparison(detail.getAgentPrice());
        BigDecimal newSecAgentPrice = numberComparison(detail.getSecAgentPrice());
        BigDecimal newRegionalAgentPrice = numberComparison(detail.getRegionalAgentPrice());
        BigDecimal newProvincialAgentPrice = numberComparison(detail.getProvincialAgentPrice());
        BigDecimal newOriginalPrice = numberComparison(detail.getOriginalPrice());
        BigDecimal newTotalProfitPrice = numberComparison(detail.getTotalProfitPrice());
        BigDecimal newTotalProfit = numberComparison(detail.getTotalProfit());

        BigDecimal oldPrice = numberComparison(skuStock.getPrice());
        BigDecimal oldAgentPrice = numberComparison(skuStock.getAgentPrice());
        BigDecimal oldSecAgentPrice = numberComparison(skuStock.getSecAgentPrice());
        BigDecimal oldRegionalAgentPrice = numberComparison(skuStock.getRegionalAgentPrice());
        BigDecimal oldProvincialAgentPrice = numberComparison(skuStock.getProvincialAgentPrice());
        BigDecimal oldOriginalPrice = numberComparison(warehouse.getOriginalPrice());
        BigDecimal oldTotalProfitPrice;
        BigDecimal oldTotalProfit;
        ShopChangeProductPriceHistory shopChangeProductPriceHistory = changeProductPriceHistoryService.getOneNewestByProduct(detail.getProductId(), detail.getSkuStockId(), detail.getWarehouseType());
        if (shopChangeProductPriceHistory == null) {
            oldTotalProfitPrice = BigDecimal.ZERO;
            oldTotalProfit = BigDecimal.ZERO;
        } else {
            oldTotalProfitPrice = shopChangeProductPriceHistory.getTotalProfitPriceAfter();
            oldTotalProfit = shopChangeProductPriceHistory.getTotalProfit();
        }
        skuStock.setPrice(newPrice);
        skuStock.setAgentPrice(newAgentPrice);
        skuStock.setSecAgentPrice(newSecAgentPrice);
        skuStock.setRegionalAgentPrice(newRegionalAgentPrice);
        skuStock.setProvincialAgentPrice(newProvincialAgentPrice);
        this.skuStockService.updateById(skuStock);
        warehouse.setOriginalPrice(newOriginalPrice);
        warehouse.setPrice(newPrice);
        warehouse.setAgentPrice(newAgentPrice);
        warehouse.setSecAgentPrice(newSecAgentPrice);
        warehouse.setRegionalAgentPrice(newRegionalAgentPrice);
        warehouse.setProvincialAgentPrice(newProvincialAgentPrice);
        // 设置历史
        updateChangePriceHis(history, warehouse.getProductId(), detail.getSkuStockId(), newPrice, newAgentPrice, newSecAgentPrice, newRegionalAgentPrice, newProvincialAgentPrice,
                newOriginalPrice, newTotalProfitPrice, newTotalProfit, oldPrice, oldAgentPrice, oldSecAgentPrice, oldRegionalAgentPrice, oldProvincialAgentPrice,
                oldOriginalPrice, oldTotalProfitPrice, oldTotalProfit,
                detail.getExchangeCurrency(),
                detail.getExchangeRateBefore(),
                detail.getExchangeRateAfter());

        return skuStock;
    }

    private List<ShopChangeProductPriceHistory> updateCompositeProductPrice(ShopChangeProductPriceDetail detail, Integer warehouseType, Long userId, String userName) {
        List<ShopChangeProductPriceHistory> historyList = new ArrayList<>();
        List<ShopProductCombinRemovable> combineRemovableList = this.iShopProductCombinRemovableService.list(new LambdaQueryWrapper<ShopProductCombinRemovable>()
                .eq(ShopProductCombinRemovable::getProductCombinId, detail.getProductId()));
        if (combineRemovableList == null || combineRemovableList.isEmpty()) {
            return historyList;
        }
        ShopChangeProductPriceHistory history;
        ShopProductChangePriceCompositeModel tempModel = null;
        for (ShopProductCombinRemovable c : combineRemovableList) {

            if (detail.getCompositeModelList() != null) {
                for (ShopProductChangePriceCompositeModel compositeModel : detail.getCompositeModelList()) {
                    if (compositeModel.getCompositeProductId().compareTo(c.getProductMainId()) == 0) {
                        tempModel = compositeModel;
                    }
                }
            }
            if (tempModel == null) {
                continue;
            }

            ShopProduct shopProduct = shopProductService.getById(c.getProductMainId());
            if (DeleteStatus.Y.getCode().equals(shopProduct.getDeleteStatus())) {
                continue;
            }
            history = new ShopChangeProductPriceHistory();
            history.setType(1);
            history.setExchangeCurrency(detail.getExchangeCurrency());
            history.setExchangeRateBefore(detail.getExchangeRateBefore());
            history.setExchangeRateAfter(detail.getExchangeRateAfter());
            if (warehouseType == WarehouseTypeEnum.DOMESTIC.getCode().intValue()) {
                ShopDomesticWarehouse w = this.domesticWarehouseService.getOneByProductId(c.getProductMainId());
                if (w != null) {
                    // 设置【复合商品价格】与【流水】
                    this.setCompositeProductPrice(w, tempModel, history);
                    this.domesticWarehouseService.updateById(w);
                    historyList.add(history);
                }
                // 异步修改购物车价格
                asyncHandler.updateCartItemPrice(w, w, WarehouseTypeEnum.DOMESTIC.getCode(), userId, userName);
            } else if (warehouseType == WarehouseTypeEnum.BONDED.getCode().intValue()) {
                ShopBondedWarehouse w = this.bondedWarehouseService.getOneByProductId(c.getProductMainId());
                if (w != null) {
                    // 设置【复合商品价格】与【流水】
                    this.setCompositeProductPrice(w, tempModel, history);
                    this.bondedWarehouseService.updateById(w);
                    historyList.add(history);
                }
                // 异步修改购物车价格
                asyncHandler.updateCartItemPrice(w, w, WarehouseTypeEnum.BONDED.getCode(), userId, userName);
            } else {
                ShopOverseasWarehouse w = this.overseasWarehouseService.getOneByProductId(c.getProductMainId());
                if (w != null) {
                    // 设置【复合商品价格】与【流水】
                    this.setCompositeProductPrice(w, tempModel, history);
                    this.overseasWarehouseService.updateById(w);
                    historyList.add(history);
                }
                // 异步修改购物车价格
                asyncHandler.updateCartItemPrice(w, w, WarehouseTypeEnum.OVERSEAS.getCode(), userId, userName);
            }


        }
        return historyList;
    }

    /**
     * 设置复合商品的价格：平台价格 设置流水
     */

    private void setCompositeProductPrice(ShopSuperWarehouse warehouse, ShopProductChangePriceCompositeModel tempModel, ShopChangeProductPriceHistory history) {

        BigDecimal newPrice = numberComparison(tempModel.getPrice());
        BigDecimal newAgentPrice = numberComparison(tempModel.getAgentPrice());
        BigDecimal newSecAgentPrice = numberComparison(tempModel.getSecAgentPrice());
        BigDecimal newRegionalAgentPrice = numberComparison(tempModel.getRegionalAgentPrice());
        BigDecimal newProvincialAgentPrice = numberComparison(tempModel.getProvincialAgentPrice());
        BigDecimal newOriginalPrice = numberComparison(tempModel.getOriginalPrice());
        BigDecimal newTotalProfitPrice = numberComparison(tempModel.getTotalProfitPrice());
        BigDecimal newTotalProfit = numberComparison(tempModel.getTotalProfit());

        BigDecimal oldPrice = numberComparison(warehouse.getPrice());
        BigDecimal oldAgentPrice = numberComparison(warehouse.getAgentPrice());
        BigDecimal oldSecAgentPrice = numberComparison(warehouse.getSecAgentPrice());
        BigDecimal oldRegionalAgentPrice = numberComparison(warehouse.getRegionalAgentPrice());
        BigDecimal oldProvincialAgentPrice = numberComparison(warehouse.getProvincialAgentPrice());
        BigDecimal oldOriginalPrice = numberComparison(warehouse.getOriginalPrice());
        BigDecimal oldTotalProfitPrice = numberComparison(tempModel.getTotalProfitPriceBefore());
        BigDecimal oldTotalProfit = numberComparison(tempModel.getTotalProfitBefore());

        warehouse.setPrice(newPrice);
        warehouse.setAgentPrice(newAgentPrice);
        warehouse.setSecAgentPrice(newSecAgentPrice);
        warehouse.setRegionalAgentPrice(newRegionalAgentPrice);
        warehouse.setProvincialAgentPrice(newProvincialAgentPrice);
        warehouse.setOriginalPrice(newOriginalPrice);

        // 设置历史
        history.setProductId(warehouse.getProductId());
        history.setPriceBefore(oldPrice);
        history.setPriceAfter(newPrice);
        history.setAgentPriceBefore(oldAgentPrice);
        history.setAgentPriceAfter(newAgentPrice);
        history.setSecAgentPriceBefore(oldSecAgentPrice);
        history.setSecAgentPriceAfter(newSecAgentPrice);
        history.setRegionalAgentPriceBefore(oldRegionalAgentPrice);
        history.setRegionalAgentPriceAfter(newRegionalAgentPrice);
        history.setProvincialAgentPriceBefore(oldProvincialAgentPrice);
        history.setProvincialAgentPriceAfter(newProvincialAgentPrice);
        history.setOriginalPriceBefore(oldOriginalPrice);
        history.setOriginalPriceAfter(newOriginalPrice);
        history.setTotalProfitPriceBefore(oldTotalProfitPrice);
        history.setTotalProfitPriceAfter(newTotalProfitPrice);
        history.setTotalProfit(newTotalProfit);
        history.setTotalProfitBefore(oldTotalProfit);

    }
}
