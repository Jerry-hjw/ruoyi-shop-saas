package com.ruoyi.shop.service.impl;

import cn.afterturn.easypoi.excel.entity.TemplateExportParams;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.ruoyi.common.annotation.DLock;
import com.ruoyi.common.constant.Constants;
import com.ruoyi.common.constant.SystemConfigConstant;
import com.ruoyi.common.core.domain.model.ShopMemberModel;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.core.redis.CacheUtil;
import com.ruoyi.common.enums.CommonStatus;
import com.ruoyi.common.enums.DistributorStatus;
import com.ruoyi.common.enums.OrderSettingEnums;
import com.ruoyi.common.utils.excel.ExportExcelForTemplateUtils;
import com.ruoyi.erp.common.constant.CacheKeyConstant;
import com.ruoyi.erp.common.enums.*;
import com.ruoyi.model.domain.*;
import com.ruoyi.erp.handler.SubInventoryHandler;
import com.ruoyi.erp.service.*;
import com.ruoyi.erp.tools.RfidStatusLogTools;
import com.ruoyi.erp.util.ErpCommonUtil;
import com.ruoyi.model.domain.*;
import com.ruoyi.shop.common.enums.WarehouseTypeEnum;
import com.ruoyi.shop.common.enums.*;
import com.ruoyi.shop.domain.*;
import com.ruoyi.shop.handler.PlaceOrderHandler;
import com.ruoyi.shop.mapper.ShopOrderMapper;
import com.ruoyi.shop.model.*;
import com.ruoyi.shop.model.ex.ShopCommoditySalesDetailExModel;
import com.ruoyi.shop.model.ex.ShopOrderExModel;
import com.ruoyi.shop.model.ex.ShopOrderProductExModel;
import com.ruoyi.shop.model.order.GetOrderStatusNumByMemberModel;
import com.ruoyi.shop.model.order.PlaceOrderModel;
import com.ruoyi.shop.model.order.ProductModel;
import com.ruoyi.shop.service.*;
import com.ruoyi.shop.utils.CommonUtils;
import com.ruoyi.shop.utils.TaxUtil;
import com.ruoyi.system.service.ISysConfigService;
import org.apache.commons.lang3.RandomStringUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationAdapter;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 订单Service业务层处理
 *
 * @author ruoyi
 * @date 2021-02-22
 */
@Service
public class ShopOrderServiceImpl extends ServiceImpl<ShopOrderMapper, ShopOrder> implements IShopOrderService {

    private static final Logger logger = LoggerFactory.getLogger(ShopOrderServiceImpl.class);
    @Value("${common.shopType:OVERSEA}")
    private String shopType;
    @Value("${common.platformType:HK}")
    private String platformType;

    @Autowired
    private IShopOrderOperateHistoryService orderOperateHistoryService;
    @Autowired
    private IShopMemberReceiveAddressService shopMemberReceiveAddressService;
    @Autowired
    private IShopCartItemService shopCartItemService;
    @Autowired
    private IShopOrderItemService shopOrderItemService;
    @Autowired
    private IShopProductService shopProductService;
    @Autowired
    private IShopRateService shopRateService;
    @Autowired
    private IErpInventoryWarehouseTypeService erpInventoryWarehouseTypeService;
    @Autowired
    private IShopIntegrationChangeHistoryService shopIntegrationChangeHistoryService;
    @Autowired
    private ISysConfigService sysConfigService;
    @Autowired
    private IShopDistributorService distributorService;
    @Autowired
    private IShopFranchiseeService franchiseeService;
    //    @Autowired
//    private IShopKycInfoService shopKycInfoService;
    @Autowired
    private IErpTakeAreaService erpTakeAreaService;
    @Autowired
    private IErpAreaService erpAreaService;
    @Autowired
    private IErpWarehouseAreaIntermService erpWarehouseAreaIntermService;
    @Autowired
    private IErpWarehouseService erpWarehouseService;
    @Autowired
    private IErpStockOutService erpStockOutService;
    @Autowired
    private IShopExpressCompanyService expressCompanyService;
    @Autowired
    private IShopCouponHistoryService shopCouponHistoryService;
    @Autowired
    private IShopOrderItemService iShopOrderItemService;
    @Autowired
    private IShopMemberLevelService shopMemberLevelService;
    @Autowired
    private IShopMemberService shopMemberService;
    @Autowired
    private IErpWarehouseProductsService erpWarehouseProductsService;
    @Autowired
    private IShopActivitySkuWarehouseProductsService shopActivitySkuWarehouseProductsService;
    @Autowired
    private IShopSeckillSkuWarehouseProductsService shopSeckillSkuWarehouseProductsService;
    @Autowired
    private IShopOrderWarehouseProductsService shopOrderWarehouseProductsService;
    @Autowired
    private IShopOrderReturnApplyService shopOrderReturnApplyService;
    @Autowired
    private RfidStatusLogTools rfidStatusLogTools;
    @Autowired
    private PlaceOrderHandler placeOrderHandler;
    @Autowired
    private IReaTimeDataLogService reaTimeDataLogService;
    @Autowired
    private IShopTakeDeliveryPosService shopTakeDeliveryPosService;
    @Autowired
    private IShopFranchiseeService shopFranchiseeService;
    @Autowired
    private IShopPromoterService shopPromoterService;
    @Autowired
    private IShopTakeDeliverySalespointService shopTakeDeliverySalespointService;

    @Autowired
    private SubInventoryHandler subInventoryHandler;

    @Autowired
    private IShopOrderDeliveryService shopOrderDeliveryService;

    @Autowired
    private IShopDomesticWarehouseService iShopDomesticWarehouseService;
    @Autowired
    private IShopBondedWarehouseService iShopBondedWarehouseService;
    @Autowired
    private IShopOverseasWarehouseService iShopOverseasWarehouseService;
    @Autowired
    private IErpB2bOrderDetailRfidService erpB2bOrderDetailRfidService;


    @Override
    public void resetRefundType(ShopOrder order) {
        this.baseMapper.resetRefundType(order);
    }

    @Override
    public int delivery(List<ShopOrderDeliveryParam> deliveryParamList) {
        //批量发货
        int count = baseMapper.delivery(deliveryParamList);
        //添加操作记录
        List<ShopOrderOperateHistory> operateHistoryList = deliveryParamList.stream()
                .map(omsOrderDeliveryParam -> {
                    ShopOrderOperateHistory history = new ShopOrderOperateHistory();
                    history.setOrderId(omsOrderDeliveryParam.getOrderId());
                    history.setCreateTime(new Date());
                    history.setOperateMan("后台管理员");
                    history.setOrderStatus(2);
                    history.setNote("完成发货");
                    return history;
                }).collect(Collectors.toList());
        orderOperateHistoryService.saveBatch(operateHistoryList);
        return count;
    }

    @Override
    public int close(List<Long> ids, String note) {
        ShopOrder record = new ShopOrder();
        record.setStatus(4);
        ShopOrderExample example = new ShopOrderExample();
        example.createCriteria().andDeleteStatusEqualTo(0).andIdIn(ids);
        int count = baseMapper.updateByExampleSelective(record, example);
        List<ShopOrderOperateHistory> historyList = ids.stream().map(orderId -> {
            ShopOrderOperateHistory history = new ShopOrderOperateHistory();
            history.setOrderId(orderId);
            history.setCreateTime(new Date());
            history.setOperateMan("后台管理员");
            history.setOrderStatus(4);
            history.setNote("订单关闭:" + note);
            return history;
        }).collect(Collectors.toList());
        orderOperateHistoryService.saveBatch(historyList);
        return count;
    }

    @Override
    public int delete(List<Long> ids) {
        ShopOrder record = new ShopOrder();
        record.setDeleteStatus(1);
        ShopOrderExample example = new ShopOrderExample();
        example.createCriteria().andDeleteStatusEqualTo(0).andIdIn(ids);
        return baseMapper.updateByExampleSelective(record, example);
    }

    @Override
    public ShopOrderDetail detailByIdAndWarehouseSubId(Long id, Long warehouseSubId) {
        return this.finalSettingHandle(baseMapper.getDetailByIdAndWarehouseSubId(id, warehouseSubId));
    }

    @Override
    public ShopOrderDetail detail(Long id) {
        return this.finalSettingHandle(baseMapper.getDetail(id));
    }

    @Override
    public ShopOrderDetail detailByApp(Long id) {
        return this.finalSettingHandle(baseMapper.getDetailByApp(id));
    }

    private ShopOrderDetail finalSettingHandle(ShopOrderDetail orderDetail) {

        // 设置金额精度
        if (orderDetail.getPayAmount() != null) {
            orderDetail.setPayAmount(orderDetail.getPayAmount().setScale(2, RoundingMode.HALF_UP));
        }
        if (orderDetail.getChargeAmount() != null) {
            orderDetail.setChargeAmount(orderDetail.getChargeAmount().setScale(2, RoundingMode.HALF_UP));
        }
        if (orderDetail.getTotalAmount() != null) {
            orderDetail.setTotalAmount(orderDetail.getTotalAmount().setScale(2, RoundingMode.HALF_UP));
        }
        for (ShopOrderReturnApply returnApply : orderDetail.getOrderReturnApplyList()) {
            if (returnApply.getReturnAmount() != null) {
                returnApply.setReturnAmount(returnApply.getReturnAmount().setScale(2, RoundingMode.HALF_UP));
            }
        }

        // 设置：快递公司、快递单号
        for (ShopOrderDelivery orderDelivery : orderDetail.getDeliveryList()) {
            StringBuilder deliveryCompany = new StringBuilder();
            StringBuilder deliverySerialNumber = new StringBuilder();
            List<ShopExpressCompany> expressCompanyList = this.expressCompanyService.list();
            if (StringUtils.isNotBlank(orderDelivery.getWaybillNumber())) {
                List<ShopDeliveryMessageMapping> deliveryMessageMappingList = JSON.parseArray(orderDelivery.getWaybillNumber(), ShopDeliveryMessageMapping.class);
                if (deliveryMessageMappingList != null && deliveryMessageMappingList.size() > 0) {
                    for (ShopDeliveryMessageMapping m : deliveryMessageMappingList) {
                        deliveryCompany.append(CommonUtils.getCompanyNameById(expressCompanyList, m.getId())).append("、");
                        deliverySerialNumber.append(m.getDeliverySn()).append("、");
                    }
                    orderDelivery.setDeliveryCompany(deliveryCompany.substring(0, deliveryCompany.length() - 1));
                    orderDelivery.setDeliverySerialNumber(deliverySerialNumber.substring(0, deliverySerialNumber.length() - 1));
                }

            }
        }

        orderDetail.setRealTimeDateLogList(reaTimeDataLogService.list(
                new LambdaQueryWrapper<RealTimeDataLog>().eq(RealTimeDataLog::getOrderNo, orderDetail.getSubOrderId())));

        orderDetail.setErpStockOutList(this.getByDeliveryOutBillNumber(orderDetail.getOrderSn()));

        return orderDetail;
    }

    public List<ErpStockOut> getByDeliveryOutBillNumber(String deliveryOutBillNumber) {
        LambdaQueryWrapper<ErpStockOut> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ErpStockOut::getDeliveryOutBillNumber, deliveryOutBillNumber);
        queryWrapper.ne(ErpStockOut::getStatus, ErpStockOutStatusEnum.REFUSE.getCode());
        queryWrapper.ne(ErpStockOut::getStatus, ErpStockOutStatusEnum.CANCELLED.getCode());
        return erpStockOutService.list(queryWrapper);
    }

    @Override
    public List<ShopOrderDetail> getListByUserAndStatus(Long memberId, Integer status, String pageSize, String currentPage) {
        int pageSizeIn = 8;
        int currentPageIn = 0;
        if (StringUtils.isNotEmpty(pageSize)) {
            pageSizeIn = Integer.parseInt(pageSize);
        }
        if (StringUtils.isNotEmpty(currentPage)) {
            currentPageIn = (Integer.parseInt(currentPage) - 1) * pageSizeIn;
        }
//        PageHelper.startPage(Integer.parseInt(currentPage),Integer.parseInt(pageSize));
        if (this.shopType.equals(Constants.SHOP_TYPE_OVERSEA)) {
            return baseMapper.getListByUserAndStatusOverseas(memberId, status, pageSizeIn, currentPageIn);
        }
        return baseMapper.getListByUserAndStatus(memberId, status, pageSizeIn, currentPageIn);
    }

    @Override
    public List<ShopOrderDetail> getListBySearchValue(Long memberId, String searchValue, String pageSize, String currentPage) {
        int pageSizeIn = 8;
        int currentPageIn = 0;
        if (StringUtils.isNotEmpty(pageSize)) {
            pageSizeIn = Integer.parseInt(pageSize);
        }
        if (StringUtils.isNotEmpty(currentPage)) {
            currentPageIn = (Integer.parseInt(currentPage) - 1) * pageSizeIn;
        }
        List<ShopOrderItem> shopOrderItems = iShopOrderItemService.getOrderItemByProductName(memberId, searchValue);
        Set<Long> orderIds = new LinkedHashSet<>();
        for (ShopOrderItem item : shopOrderItems) {
            orderIds.add(item.getOrderId());
        }
        List<Long> ids = new ArrayList<>(orderIds);
        if (ids.size() == 0) {
            ids.add(-1L);
        }
        return baseMapper.getListBySearchValue(ids, pageSizeIn, currentPageIn);
    }

    @Override
    public List<ShopOrder> getObjByOrderId(String orderId) {
        return baseMapper.getObjByOrderId(orderId);
    }

    @Override
    public List<ShopOrderDeliveryModel> getOrderAndDelivery(WarehouseDeliveryReportModel warehouseDeliveryReportModel) {
        List<ShopOrderDeliveryModel> list = baseMapper.getOrderAndDelivery(warehouseDeliveryReportModel);
        if (list != null && list.size() > 0) {
            for (ShopOrderDeliveryModel m : list) {
                m.setReceiveAddress(m.getReceiverProvince() + "   " + m.getReceiverCity() + "   " + m.getReceiverRegion() + "   " + m.getReceiverDetailAddress());
                Map<String, String> map = this.getDeliverySnCompanyNameMap(m.getWaybillNumber());
                m.setDeliveryCompany(map.get("expressCompanyName"));
                m.setDeliverySn(map.get("expressSn"));
            }
        }
        return list;
    }

    private Map<String, String> getDeliverySnCompanyNameMap(String jsonString) {
        Map<String, String> resultMap = new LinkedHashMap<>();
        StringBuilder expressCompanyName = new StringBuilder();
        StringBuilder expressSn = new StringBuilder();
        if (StringUtils.isNotBlank(jsonString)) {
            List<DeliverySnIdModel> snIdModelList = JSON.parseArray(jsonString, DeliverySnIdModel.class);
            if (snIdModelList != null && snIdModelList.size() > 0) {
                ShopExpressCompany expressCompany;
                for (int x = 0; x < snIdModelList.size(); x++) {
                    expressCompany = this.expressCompanyService.getById(Long.parseLong(snIdModelList.get(x).getId()));
                    if (x == snIdModelList.size() - 1) {
                        expressCompanyName.append(expressCompany.getCompanyName());
                        expressSn.append(snIdModelList.get(x).getDeliverySn());
                    } else {
                        expressCompanyName.append(expressCompany.getCompanyName()).append("、");
                        expressSn.append(snIdModelList.get(x).getDeliverySn()).append("、");
                    }
                }
            }
        }
        resultMap.put("expressCompanyName", expressCompanyName.toString());
        resultMap.put("expressSn", expressSn.toString());
        return resultMap;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ShopOrder saveOrder(PlaceOrderModel placeOrderModel, ShopMemberModel shopMemberModel) {
        ShopOrder order = new ShopOrder();
        long beginTime = System.currentTimeMillis();
        //添加售后默认值
        order.setIsAfterSaleServiceProcessing(0);
        //添加佣金结算状态默认值
        order.setSettlementStatus(OrderSettlementStatusEnum.WAITING_SETTLE.getCode());
        //绑定购买用户
        order.setMemberId(shopMemberModel.getId());

        List<ProductModel> productList = placeOrderModel.getProductModelList();

        Integer warehouseTpye = productList.get(0).getWarehouseType();

        //绑定分销商
        this.setDistributorAndPromoter(order, shopMemberModel.getId(), shopMemberModel.getBelongPromoterId());
        long time1 = System.currentTimeMillis();
        logger.info("绑定分销商执行时长：{} 毫秒.", (time1 - beginTime));
        //绑定加盟商
        this.setAlliance(order, shopMemberModel.getId(), shopMemberModel.getBelongPromoterId());

        long time2 = System.currentTimeMillis();
        logger.info("绑定加盟商执行时长：{} 毫秒.", (time2 - beginTime));

        order.setMemberUsername(shopMemberModel.getUsername());
        //如果使用了优惠券则绑定优惠券
        if (placeOrderModel.getMemberCouponModel() != null) {
            order.setCouponId(placeOrderModel.getMemberCouponModel().getMemberCouponId());
        }
        //订单编号
        order.setOrderSn(DateFormatUtils.format(new Date(), "yyyyMMddHHmmss") + RandomStringUtils.randomNumeric(3));
        //渠道支付号，默认为订单编号，支付返回后为渠道返回的流水号
        order.setChannelOrderNo(order.getOrderSn());
        order.setCreateTime(new Date());
        order.setTotalAmount(placeOrderModel.getTotalPrice());
        order.setPayAmount(placeOrderModel.getPayPrice().subtract(placeOrderModel.getCouponPrice()).subtract(placeOrderModel.getShipCouponPrice()).subtract(placeOrderModel.getMemberDiscountAmount()));

        ShopDistributor shopDistributor = distributorService.getByEffectiveMemberId(shopMemberModel.getId());
        ShopPromoter promoter = shopPromoterService.getValidPromoter(shopMemberModel.getId());
        //分销商/促销员购买商品 不送积分
        if (shopDistributor == null && promoter == null) {
            order.setGainIntegration(this.calculateGainIntegration(order));
        }

        order.setFreightAmount(placeOrderModel.getShipPrice());
        order.setCouponAmount(placeOrderModel.getCouponPrice());
        order.setShippingCouponAmount(placeOrderModel.getShipCouponPrice());
        order.setMemberDiscountAmount(placeOrderModel.getMemberDiscountAmount());
        order.setNote(placeOrderModel.getNote());
        //判断是否使用了积分抵扣
        if (placeOrderModel.getIsIntegration() == 1) {
            order.setIntegration(placeOrderModel.getIntegration());
            order.setIntegrationAmount(placeOrderModel.getIntegrationPrice());
        } else {
            order.setIntegration(0L);
            order.setIntegrationAmount(BigDecimal.ZERO);
        }
        boolean isMoblie = CommonUtils.JudgeIsMoblie();
        if (isMoblie) {
            order.setSourceType(SourceTypeEnum.APP.getCode());
        } else {
            order.setSourceType(SourceTypeEnum.PC.getCode());
        }
        order.setStatus(OrderStatusEnum.PENDING_PAYMENT.getCode());
        order.setOrderType(OrderTypeEnum.COMMON.getCode());
        //如果为海外仓则保存自提地址
        if (!warehouseTpye.equals(WarehouseTypeEnum.OVERSEAS.getCode())) {
            if (placeOrderModel.getMemberAddressModel() != null && placeOrderModel.getMemberAddressModel().getMemberReceiveAddressId() != null) {
                ShopMemberReceiveAddress shopMemberReceiveAddress = shopMemberReceiveAddressService.getById(placeOrderModel.getMemberAddressModel().getMemberReceiveAddressId());
                order.setReceiverName(shopMemberReceiveAddress.getName());
                order.setReceiverPhone(shopMemberReceiveAddress.getPhoneNumber());
                order.setReceiverPostCode(shopMemberReceiveAddress.getPostCode());
                order.setReceiverProvince(shopMemberReceiveAddress.getProvince());
                order.setReceiverCity(shopMemberReceiveAddress.getCity());
                order.setReceiverRegion(shopMemberReceiveAddress.getRegion());
                order.setReceiverDetailAddress(shopMemberReceiveAddress.getDetailAddress());
                order.setReceiverProvince(shopMemberReceiveAddress.getProvince());
                order.setAreaCode(shopMemberReceiveAddress.getAreaCode());
            }
        }
        //绑定身份验证
        ShopMember shopMember = shopMemberService.getById(shopMemberModel.getId());
        if (shopMember != null) {
            order.setUserName(shopMember.getRealName());
            order.setIdCardNo(shopMember.getCardNumber());
            order.setCardType(shopMember.getCardType());
        }
        order.setConfirmStatus(ConfirmStatusEnum.N.getCode());
        order.setDeleteStatus(DeleteStatus.N.getCode());
        order.setWarehouseType(warehouseTpye);
        order.setTakeArea(placeOrderModel.getTakeArea());
        ErpWarehouse warehouse;
        if (order.getWarehouseType().equals(WarehouseTypeEnum.OVERSEAS.getCode())) {
            ErpTakeArea takeArea = erpTakeAreaService.getOne(new LambdaQueryWrapper<ErpTakeArea>().eq(ErpTakeArea::getName, order.getTakeArea()));
            ErpWarehouseAreaInterm warehouseAreaInterm = erpWarehouseAreaIntermService.getOne(new LambdaQueryWrapper<ErpWarehouseAreaInterm>()
                    .eq(ErpWarehouseAreaInterm::getTakeAreaId, takeArea.getId())
                    .eq(ErpWarehouseAreaInterm::getIsMainWarehouse, 1));
            warehouse = erpWarehouseService.getById(warehouseAreaInterm.getWarehouseId());
        } else {
            //订单地区
            ErpArea area = erpAreaService.getOne(new LambdaQueryWrapper<ErpArea>().eq(ErpArea::getName, order.getReceiverProvince()));
            warehouse = erpWarehouseService.getByTypeAndAreaId(order.getWarehouseType(), area.getId());
        }
        order.setWarehouseId(warehouse.getId());
        //先保存订单
        this.save(order);
        long time3 = System.currentTimeMillis();
        logger.info("保存订单执行时长：{}毫秒.", (time3 - beginTime));
        //保存订单所绑定的商品
        this.saveShopOrderItemList(placeOrderModel, order);
        long time4 = System.currentTimeMillis();
        logger.info("保存订单所绑定的商品执行时长：{}毫秒.", (time4 - beginTime));
        //更新积分相关
        shopIntegrationChangeHistoryService.shopConsume(order, IntegrationChangeType.REDUCE.getCode());

        long time5 = System.currentTimeMillis();
        logger.info("更新积分相关执行时长：{}毫秒.", (time5 - beginTime));
        //更新优惠券相关
        shopCouponHistoryService.updateByPlaceOrder(order, placeOrderModel);
        long time6 = System.currentTimeMillis();
        logger.info("更新优惠券相关执行时长：{} 毫秒.", (time6 - beginTime));

        //2. 处理rfid表
        placeOrderHandler.updateRefidRelated(order);
        long time8 = System.currentTimeMillis();
        logger.info("处理rfid表执行时长：{} 毫秒.",(time8-beginTime));

        List<ShopOrderItem> items = shopOrderItemService.getOrderItemListByOrderId(order.getId());
        ShopTakeDeliverySalespoint salesPoint = shopTakeDeliverySalespointService.getById(order.getSalespointId());

        //冻结库存，生成库存流水
        placeOrderHandler.handleOrderInventory(salesPoint, order.getWarehouseId(), order.getWarehouseSubId(), items);

        long time7 = System.currentTimeMillis();
        logger.info("冻结库存，生成库存流水执行时长：{} 毫秒.", (time7 - beginTime));

        return order;
    }

    private long calculateGainIntegration(ShopOrder order) {
        BigDecimal levelDiscountRate;
        ShopMemberLevel shopMemberLevel = this.shopMemberLevelService.getByMemberId(order.getMemberId());
        if (shopMemberLevel != null && shopMemberLevel.getReturnTimes() != null) {
            levelDiscountRate = shopMemberLevel.getReturnTimes();
        } else {
            levelDiscountRate = BigDecimal.ONE;
        }
        BigDecimal gainIntegration = order.getPayAmount().multiply(levelDiscountRate);
        gainIntegration = new BigDecimal(CommonUtils.calculateGainIntegration(gainIntegration, sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.ORDER_CHANGE_INTEGRATION)));
        return gainIntegration.longValue();
    }

    @Override
    public void setDistributorAndPromoter(ShopOrder order, Long memberId, String belongPromoterId) {
        //上级分销商
        ShopDistributor firstDistributor = null;

        //查找自己身份，分销商、促销员、普通会员，查找上级分销商身份（如果是促销员拓展的则按促销员所属分销商）
        // 看自己是不是分销商
        ShopDistributor myDistributor = this.distributorService.getByEffectiveMemberId(memberId);
        if (myDistributor == null) {
            //先看自己是不是有效的销售员
            ShopPromoter promoterModel = this.shopPromoterService.getEnablePromoter(memberId);
            if (promoterModel == null) {
                //再看是不是促销员拓展的会员
                if (StringUtils.isNotEmpty(belongPromoterId)) {
                    //不需要去判断是否启用，只要是促销员拓展的，就一直属于促销员所属分销商
                    promoterModel = this.shopPromoterService.getById(belongPromoterId);
                    if (promoterModel != null) {
                        order.setPromoterId(promoterModel.getId());
                        firstDistributor = this.distributorService.getById(promoterModel.getDistributorId());
                    }
                } else {//不是分销商、不是促销员、不是促销员拓展的，看是不是分销商拓展的
                    firstDistributor = this.distributorService.getByMemberIdCodeEffective(memberId);
                }
            } else {
                order.setPromoterId(promoterModel.getId());
                firstDistributor = this.distributorService.getById(promoterModel.getDistributorId());
            }
        } else {
            //是不是促销员拓展的会员
            if (StringUtils.isNotEmpty(belongPromoterId)) {
                //不需要去判断是否启用，只要是促销员拓展的，就一直属于促销员所属分销商
                ShopPromoter promoterModel = this.shopPromoterService.getById(belongPromoterId);
                if (promoterModel != null) {
                    order.setPromoterId(promoterModel.getId());
                    firstDistributor = this.distributorService.getById(promoterModel.getDistributorId());
                }
            } else {
                firstDistributor = this.distributorService.getByMemberIdCodeEffective(memberId);
            }
        }

        // 当我是分销商时
        // 新逻辑：含有上级分销商：一级为自己，二级为上级分销商；不含上级分销商：一级为自己，无上级分销商  2021-12-22
        // 旧逻辑：含有上级分销商则绑定上级分销商ID。否则绑定自身分销商
        if (myDistributor != null && DistributorStatus.APPROVED.getCode().equals(myDistributor.getAuditStatus()) && myDistributor.getStatus().equals("1")) {
            if (firstDistributor != null && DistributorStatus.APPROVED.getCode().equals(firstDistributor.getAuditStatus()) && firstDistributor.getStatus().equals("1")) {
//                //如果用户是分销商的同时又是加盟商则不计算自己的分佣
//                ShopFranchisee shopFranchisee = shopFranchiseeService.getByMemberId(myDistributor.getMemberId());
//                if(shopFranchisee == null){
                order.setDistributorId(myDistributor.getId());
                order.setSecDistributorId(firstDistributor.getId());
//                }else{
//                    //如果上级分销商还是加盟商的话则不计算上级分销商分佣
//                    ShopFranchisee firstFranchisee = shopFranchiseeService.getByMemberId(firstDistributor.getMemberId());
//                    if(firstFranchisee == null) {
//                        order.setSecDistributorId(firstDistributor.getId());
//                    }else{
//                        //TODO 2022/4/4  12:08 bo    把推荐人设置成二级分销商
//                        order.setSecDistributorId(firstDistributor.getId());
//                    }
//                }
            } else {
                //这里为什么不区分是不是加盟商？？？？
                order.setDistributorId(myDistributor.getId());
            }
        } else {
            //当我不是分销商时。若有上级分销商则绑定上级分销商，上级分销商含有上级分销商则绑定二级分销商
            if (firstDistributor != null && DistributorStatus.APPROVED.getCode().equals(firstDistributor.getAuditStatus()) && firstDistributor.getStatus().equals("1")) {
                order.setDistributorId(firstDistributor.getId());
                //先看是不是促销员拓展的
                ShopDistributor secDistributor = null;
                ShopMember firstMember = shopMemberService.getById(firstDistributor.getMemberId());
                if (firstMember != null && StringUtils.isNotEmpty(firstMember.getBelongPromoterId())) {
                    //不需要去判断是否启用，只要是促销员拓展的，就一直属于促销员所属分销商
                    ShopPromoter promoterModel = this.shopPromoterService.getById(firstMember.getBelongPromoterId());
                    if (promoterModel != null) {
                        secDistributor = this.distributorService.getById(promoterModel.getDistributorId());
                    }
                } else {
                    secDistributor = this.distributorService.getByMemberIdCodeEffective(firstDistributor.getMemberId());
                }
                if (secDistributor != null && DistributorStatus.APPROVED.getCode().equals(secDistributor.getAuditStatus()) && secDistributor.getStatus().equals("1")) {
                    order.setSecDistributorId(secDistributor.getId());
                }
            }
        }
    }

    @Override
    public void setAlliance(ShopOrder order, Long memberId, String belongPromoterId) {
        //1.看自己是不是加盟商
        ShopFranchisee franchisee = this.shopFranchiseeService.getOne(new LambdaQueryWrapper<ShopFranchisee>()
                .eq(ShopFranchisee::getMemberId, memberId)
                .eq(ShopFranchisee::getDeleteStatus, DeleteStatus.N.getCode())
                .eq(ShopFranchisee::getAuditStatus, FranchiseeAuditStatusEnum.EXAMINATION_PASSED.getCode())
                .eq(ShopFranchisee::getStatus, CommonStatus.OK.getCode()));
        if (franchisee == null) {
            //2.看是不是有效的销售员
            ShopPromoter promoterModel = this.shopPromoterService.getEnablePromoter(memberId);
            if (promoterModel == null) {
                if (StringUtils.isNotEmpty(belongPromoterId)) {
                    //不需要去判断是否启用，只要是促销员拓展的，就一直属于促销员所属分销商
                    promoterModel = this.shopPromoterService.getById(belongPromoterId);
                    if (promoterModel != null) {
                        ShopDistributor distributor = this.distributorService.getById(promoterModel.getDistributorId());
                        if (distributor != null) {
                            franchisee = this.shopFranchiseeService.getOne(new LambdaQueryWrapper<ShopFranchisee>()
                                    .eq(ShopFranchisee::getMemberId, distributor.getMemberId())
                                    .eq(ShopFranchisee::getDeleteStatus, DeleteStatus.N.getCode())
                                    .eq(ShopFranchisee::getAuditStatus, FranchiseeAuditStatusEnum.EXAMINATION_PASSED.getCode())
                                    .eq(ShopFranchisee::getStatus, CommonStatus.OK.getCode()));
                        }
                    }
                }
            } else {
                ShopDistributor distributor = this.distributorService.getById(promoterModel.getDistributorId());
                if (distributor != null) {
                    franchisee = this.shopFranchiseeService.getOne(new LambdaQueryWrapper<ShopFranchisee>()
                            .eq(ShopFranchisee::getMemberId, distributor.getMemberId())
                            .eq(ShopFranchisee::getDeleteStatus, DeleteStatus.N.getCode())
                            .eq(ShopFranchisee::getAuditStatus, FranchiseeAuditStatusEnum.EXAMINATION_PASSED.getCode())
                            .eq(ShopFranchisee::getStatus, CommonStatus.OK.getCode()));
                }
            }
        }

        if (franchisee != null) {
            order.setFranchiseeId(franchisee.getId());
        } else {
            //TODO 2022/3/30  15:37 bo  自己不是加盟商 将上级 设置为加盟商
            Long franchiseeId = this.getFranchiseeIds(memberId, order);
            if (franchiseeId != null) {
                order.setFranchiseeId(franchiseeId);
            }

        }
    }

    private Long getFranchiseeIds(Long memberId, ShopOrder order) {
        ShopMember shopMember = shopMemberService.getById(memberId);
        if (StringUtils.isNotEmpty(shopMember.getReferralCode())) {
            Long franchiseeId = distributorService.getFranchiseeId(shopMember.getReferralCode());
            //推荐自己的人是否加盟商
            if (franchiseeId != null) {
                return franchiseeId;
            }
            //二级分销商是否加盟商
            if (order.getSecDistributorId() != null) {
                return distributorService.getFranchiseeId(order.getSecDistributorId());
            }
        }
        return null;
    }

    @Override
    public ShopOrder getOneByChannelOrderNo(String channelOrderNo) {
        LambdaQueryWrapper<ShopOrder> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ShopOrder::getChannelOrderNo, channelOrderNo);
        return this.getOne(queryWrapper);
    }

    @Override
    public boolean cancelOrder(Long id) {
        return baseMapper.updateOrderStatus(id, OrderStatusEnum.CANCEL.getCode()) > 0;
    }

    @Override
    public boolean updateOrderStatus(Long id, Integer status) {
        return baseMapper.updateOrderStatus(id, status) > 0;
    }

    @Override
    public List<GetOrderStatusNumByMemberModel> getOrderStatusNumByMember(Long memberId) {
        List<GetOrderStatusNumByMemberModel> getOrderStatusNumByMemberModelList = baseMapper.getOrderStatusNumByMember(memberId);
        if (this.shopType.equals(Constants.SHOP_TYPE_OVERSEA)) {
            GetOrderStatusNumByMemberModel getOrderStatusNumByMemberModel = null;
            for (GetOrderStatusNumByMemberModel model : getOrderStatusNumByMemberModelList) {
                //如果存在已存在的订单，需要过滤掉待提货的订单
                if (OrderStatusEnum.PAYMENTED.getCode().equals(model.getStatus())) {
                    model.setNum(baseMapper.getOrderStatusNumByMemberOverseas(memberId, OrderStatusEnum.PAYMENTED.getCode()));
                    getOrderStatusNumByMemberModel = new GetOrderStatusNumByMemberModel();
                    getOrderStatusNumByMemberModel.setStatus(OrderStatusEnum.SHIPPED.getCode());
                    getOrderStatusNumByMemberModel.setNum(baseMapper.getOrderStatusNumByMemberOverseas(memberId, OrderStatusEnum.SHIPPED.getCode()));
                }
            }
            if (getOrderStatusNumByMemberModel != null) {
                getOrderStatusNumByMemberModelList.add(getOrderStatusNumByMemberModel);
            }
        }
        //将已完成订单改为统计已完成未评价订单
        for (GetOrderStatusNumByMemberModel model : getOrderStatusNumByMemberModelList) {
            if (OrderStatusEnum.SUCCESS.getCode().equals(model.getStatus())) {
                LambdaQueryWrapper<ShopOrder> queryWrapper = new LambdaQueryWrapper<>();
                queryWrapper.eq(ShopOrder::getMemberId, memberId);
                queryWrapper.eq(ShopOrder::getStatus, OrderStatusEnum.SUCCESS.getCode());
                queryWrapper.ne(ShopOrder::getCommentStatus, CommentStatusEnum.Y.getCode());
                model.setNum(this.count(queryWrapper));
            }
        }
        return getOrderStatusNumByMemberModelList;
    }

    @Override
    public List<ShopOrder> getTimeoutOrder(Date time) {
        return baseMapper.getTimeoutOrder(time);
    }

    @Override
    public List<ShopOrder> getByReceived() {
        String completeTime = sysConfigService.getConfigValueByConfigKey(OrderSettingEnums.COMPLETE.getCode());
        Date now = new Date();
        now = DateUtils.addDays(now, Integer.parseInt(completeTime));
        LambdaQueryWrapper<ShopOrder> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ShopOrder::getStatus, OrderStatusEnum.RECEIVED.getCode());
        queryWrapper.ne(ShopOrder::getWarehouseType, WarehouseTypeEnum.OVERSEAS.getCode());
        queryWrapper.lt(ShopOrder::getReceiveTime, now);
        return this.list(queryWrapper);
    }

    @Override
    public List<ShopOrder> getRefundPeriod() {
        String completeTime = sysConfigService.getConfigValueByConfigKey(OrderSettingEnums.REFUNDPERIOD.getCode());
        Date now = new Date();
        now = DateUtils.addDays(now, -Integer.parseInt(completeTime));
        LambdaQueryWrapper<ShopOrder> queryWrapper = new LambdaQueryWrapper<>();
        //已发货的订单

        Date finalNow = now;
        queryWrapper.and(wrapper -> wrapper.eq(ShopOrder::getStatus, OrderStatusEnum.SHIPPED.getCode()));
        queryWrapper.lt(ShopOrder::getPaymentTime, finalNow);
        return this.list(queryWrapper);
    }

    @Override
    public Integer countOrderDayTotal() {
        Date today = new Date();
        LambdaQueryWrapper<ShopOrder> lqw = new LambdaQueryWrapper<>();
        lqw.ge(ShopOrder::getCreateTime, DateUtils.ceiling(today, Calendar.DATE));
        lqw.lt(ShopOrder::getCreateTime, DateUtils.ceiling(today, Calendar.DATE));
        return super.count(lqw);
    }

    @Override
    public ShopOrder getByOrderSn(String orderSn) {
        LambdaQueryWrapper<ShopOrder> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ShopOrder::getOrderSn, orderSn);
        return super.getOne(lqw);
    }

    @Override
    public ShopOrder getByOrderSnWaitingSettle(String orderSn) {
        LambdaQueryWrapper<ShopOrder> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ShopOrder::getOrderSn, orderSn);
        lqw.eq(ShopOrder::getSettlementStatus, OrderSettlementStatusEnum.WAITING_SETTLE.getCode());
        return super.getOne(lqw);
    }

    @Override
    public ShopOrder getShopOrderByOutOrderId(String outOrderId) {
        return this.getOne(new LambdaQueryWrapper<ShopOrder>().eq(ShopOrder::getOutOrderId, outOrderId));
    }

    @Override
    public List<ShopOrder> getBankPayOrder() {
        LambdaQueryWrapper<ShopOrder> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(ShopOrder::getPayType, Arrays.asList(PayTypeEnum.BANK.getCode(), PayTypeEnum.CASH.getCode(), PayTypeEnum.CHEQUE.getCode()));
        queryWrapper.eq(ShopOrder::getStatus, OrderStatusEnum.PENDING_PAYMENT.getCode());
        queryWrapper.isNull(ShopOrder::getRemittanceCertificate);
        return this.list(queryWrapper);
    }

    @Override
    public List<ShopOrderModel> getModelList(ShopOrderModel queryForm) {
        if (queryForm.getBeginTime() != null) { // 時間開始
            queryForm.setBeginTime(DateUtils.truncate(queryForm.getBeginTime(), Calendar.DATE));
        }
        if (queryForm.getEndTime() != null) { // 時間結束
            queryForm.setEndTime(DateUtils.ceiling(queryForm.getEndTime(), Calendar.DATE));
        }
        if (queryForm.getBeginPayTime() != null) { // 支付時間開始
            queryForm.setBeginPayTime(DateUtils.truncate(queryForm.getBeginPayTime(), Calendar.DATE));
        }
        if (queryForm.getEndPayTime() != null) { // 支付時間結束
            queryForm.setEndPayTime(DateUtils.ceiling(queryForm.getEndPayTime(), Calendar.DATE));
        }
        List<ShopOrderModel> list = this.baseMapper.selectOrderModelList(queryForm);
        if (queryForm.getQuerySource() != null) {//查询未退款线下销售订单
            List<ShopOrderModel> newList = new ArrayList<>();
            list.forEach(shopOrderModel -> {
                if (shopOrderModel.getRefundType() == null) {
                    newList.add(shopOrderModel);
                }
            });
            return newList;
        }
        return list;
    }

    @Override
    public List<ShopOrder> getListByPayType() {
        LambdaQueryWrapper<ShopOrder> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(ShopOrder::getPayType,
                Arrays.asList(PayTypeEnum.EASYLINK.getCode(),
                        PayTypeEnum.UMF_WX_PUBLIC.getCode(),
                        PayTypeEnum.UMF_BANK_CARD.getCode(),
                        PayTypeEnum.UEPAY.getCode(),
                        PayTypeEnum.UMF_DESK.getCode()));
        queryWrapper.eq(ShopOrder::getStatus, OrderStatusEnum.PENDING_PAYMENT.getCode());
        return this.list(queryWrapper);
    }

    public void saveShopOrderItemList(PlaceOrderModel placeOrderModel, ShopOrder order) {
        List<ProductModel> productModelList = placeOrderModel.getProductModelList();
        ShopProduct shopProduct;
        ErpInventoryWarehouseType erpInventoryWarehouseType;
        List<ShopOrderItem> shopOrderItemList = new ArrayList<>();
        ShopOrderItem shopOrderItem;
        ShopCartItem shopCartItem;
        //成本价
        BigDecimal unitCost = BigDecimal.ZERO;
        // 关税 = 产品售价*关税税率 * 关税税率折扣
        BigDecimal tariffTax = BigDecimal.ZERO;
        // 增值税 =（产品售价+关税）*增值税税率*增值税税率折扣
        BigDecimal valueAddedTax = BigDecimal.ZERO;
        // 消费税 =（产品售价+关税+增值税）*消费税税率*消费税税率折扣
        BigDecimal consumptionTax = BigDecimal.ZERO;

        //获取一级的加盟商
        ShopFranchisee shopFranchisee = null;
        ShopDistributor shopDistributor = this.distributorService.getValidById(order.getDistributorId());
        if (shopDistributor != null) {
            shopFranchisee = this.franchiseeService.getByMemberId(shopDistributor.getMemberId());
        }

        for (ProductModel productModel : productModelList) {

            shopProduct = shopProductService.getById(productModel.getProductId());
            //如果为立即购买则取缓存中的购物车实体类model，否则直接取购物车ID获取购物车对象
            if (SubmitTypeEnum.BUY_NOW.getCode().equals(placeOrderModel.getSubmitType())) {
                shopCartItem = placeOrderModel.getShopCartItem();
            } else {
                shopCartItem = shopCartItemService.getById(productModel.getCartItemId());
            }
            logger.info(" productModel " + productModel);
            logger.info(" shopCartItem " + shopCartItem);
//            if (productModel.getPrice().compareTo(shopCartItem.getPrice()) !=0) {
//                throw new ApiException(ApiErrorCode.CODE_01.getCode(), shopCartItem.getProductName() + "商品价格有变动，请重新下单！");
//            }

            shopOrderItem = new ShopOrderItem();
            shopOrderItem.setOrderId(order.getId());
            shopOrderItem.setOrderSn(order.getOrderSn());
            shopOrderItem.setProductId(shopCartItem.getProductId());
            shopOrderItem.setProductPic(shopCartItem.getProductPic());
            shopOrderItem.setProductName(shopCartItem.getProductName());
            shopOrderItem.setProductBrand(shopCartItem.getProductBrand());
            shopOrderItem.setProductSn(shopCartItem.getProductSn());
            shopOrderItem.setProductPrice(shopCartItem.getPrice());
            shopOrderItem.setMemberPrice(shopCartItem.getMemberPrice());
            if (shopFranchisee != null) {
                shopOrderItem.setFranchiseePrice(getFranchiseePrice(shopCartItem.getProductId(), shopCartItem.getWarehouseType(), shopFranchisee.getType()));
            }
            shopOrderItem.setProductQuantity(shopCartItem.getQuantity());
            shopOrderItem.setProductSkuId(shopCartItem.getProductSkuId());
            shopOrderItem.setProductSkuCode(shopCartItem.getProductSkuCode());
            shopOrderItem.setProductCategoryId(shopCartItem.getProductCategoryId());
            shopOrderItem.setProductAttr(shopCartItem.getProductAttr());
            shopOrderItem.setWarehouseType(shopCartItem.getWarehouseType());
            shopOrderItem.setProductWarehouseId(shopCartItem.getProductWarehouseId());
            shopOrderItem.setActivityProductId(shopCartItem.getActivityProductId());
            shopOrderItem.setSeckillProductId(shopCartItem.getSeckillProductId());
            shopOrderItem.setActivityType(shopCartItem.getActivityType());
            shopOrderItem.setWarehouseId(order.getWarehouseId());
            shopOrderItem.setProductType(shopProduct.getProductType());
            erpInventoryWarehouseType = erpInventoryWarehouseTypeService.getOne(shopCartItem.getWarehouseType(), shopCartItem.getProductId(), shopCartItem.getProductSkuId());
            if (erpInventoryWarehouseType != null && erpInventoryWarehouseType.getUnitCost() != null) {
                shopOrderItem.setUnitCost(erpInventoryWarehouseType.getUnitCost());
                unitCost = unitCost.add(shopOrderItem.getUnitCost());
            }
            //计算税费
            if (ProductType.COMBINPRODUCT.getCode().equals(shopProduct.getProductType())) {
                TaxUtil.setShopRate(shopRateService.getByRateTemplateId(shopProduct.getRateTemplateId()));
            } else {
                TaxUtil.setShopRate(shopRateService.getByRateTemplateId(shopProductService.getShopSuperWarehouse(shopProduct.getId(), shopCartItem.getWarehouseType()).getRateTemplateId()));
            }
            shopOrderItem.setTariff(TaxUtil.calcTariffTax(shopCartItem.getPrice().multiply(new BigDecimal(shopCartItem.getQuantity())), shopCartItem.getWarehouseType()));
            shopOrderItem.setValueAddedTax(TaxUtil.calcValueAddedTax(shopCartItem.getPrice().multiply(new BigDecimal(shopCartItem.getQuantity())), shopOrderItem.getTariff(), shopCartItem.getWarehouseType()));
            shopOrderItem.setExciseTax(TaxUtil.calcExciseTax(shopCartItem.getPrice().multiply(new BigDecimal(shopCartItem.getQuantity())), shopOrderItem.getTariff(), shopOrderItem.getValueAddedTax(), shopCartItem.getWarehouseType()));
            shopOrderItem.setTax(shopOrderItem.getTariff().add(shopOrderItem.getValueAddedTax()).add(shopOrderItem.getExciseTax()));
            tariffTax = tariffTax.add(shopOrderItem.getTariff());
            valueAddedTax = valueAddedTax.add(shopOrderItem.getValueAddedTax());
            consumptionTax = consumptionTax.add(shopOrderItem.getExciseTax());
            shopOrderItem.setErpUnitId(shopProduct.getErpUnitId());
            //计算优惠券金额
            if (placeOrderModel.getCouponPrice().compareTo(BigDecimal.ZERO) > 0 && productModel.isUseCoupon()) {
                shopOrderItem.setCouponAmount(productModel.getPrice().divide(placeOrderModel.getCouponProductPrice(), 10, RoundingMode.HALF_UP)
                        .multiply(placeOrderModel.getCouponPrice()).multiply(new BigDecimal(shopCartItem.getQuantity())));
            } else {
                shopOrderItem.setCouponAmount(BigDecimal.ZERO);
            }

            BigDecimal totalAmount = shopOrderItem.getProductPrice().multiply(new BigDecimal(shopOrderItem.getProductQuantity()));
            //计算积分抵扣金额
            if (order.getIntegrationAmount() != null && order.getIntegrationAmount().compareTo(BigDecimal.ZERO) > 0) {

                shopOrderItem.setIntegrationAmount(totalAmount.divide(order.getTotalAmount(), 10, RoundingMode.HALF_UP).multiply(order.getIntegrationAmount()));
            } else {
                shopOrderItem.setIntegrationAmount(BigDecimal.ZERO);
            }
            //计算会员等级抵扣金额
            if (order.getMemberDiscountAmount() != null && order.getMemberDiscountAmount().compareTo(BigDecimal.ZERO) > 0) {
                shopOrderItem.setPromotionAmount(totalAmount.divide(order.getTotalAmount(), 10, RoundingMode.HALF_UP).multiply(order.getMemberDiscountAmount()));
            } else {
                shopOrderItem.setPromotionAmount(BigDecimal.ZERO);
            }
            //计算运费
            if (order.getFreightAmount() != null && order.getFreightAmount().compareTo(BigDecimal.ZERO) > 0) {
                shopOrderItem.setFreightAmount(totalAmount.divide(order.getTotalAmount(), 10, RoundingMode.HALF_UP).multiply(order.getFreightAmount()));
            } else {
                shopOrderItem.setFreightAmount(BigDecimal.ZERO);
            }
            //计算实付金额
            shopOrderItem.setRealAmount(totalAmount
                    .add(shopOrderItem.getTax())
                    .add(shopOrderItem.getFreightAmount())
                    .subtract(shopOrderItem.getCouponAmount())
                    .subtract(shopOrderItem.getIntegrationAmount())
                    .subtract(shopOrderItem.getPromotionAmount()));

            shopOrderItem.setProductDeliveryQty(0);
            shopOrderItem.setProductReturnQty(0);
            shopOrderItemList.add(shopOrderItem);
            //删除购物车
            shopCartItemService.removeById(shopCartItem.getId());
        }
        shopOrderItemService.saveBatch(shopOrderItemList);
        //更新税费
        order.setTariff(tariffTax);
        order.setValueAddedTax(valueAddedTax);
        order.setExciseTax(consumptionTax);
        order.setTax(tariffTax.add(valueAddedTax).add(consumptionTax));
        //更新成本价
        order.setUnitCost(unitCost);
        this.updateById(order);
    }

    private BigDecimal getFranchiseePrice(Long productId, Integer warehouseType, Integer franchiseeType) {
        BigDecimal price = BigDecimal.ZERO;
        ShopProduct shopProduct = shopProductService.getById(productId);
        if (shopProduct == null) {
            return price;
        }
        //单品
        if (shopProduct.getProductType().equals(1)) {
            if (FranchiseeTypeEnum.JUNIOR_FRANCHISEE.getCode().equals(franchiseeType)) {
                price = shopProduct.getAgentPrice();
            } else if (FranchiseeTypeEnum.SENIOR_FRANCHISEE.getCode().equals(franchiseeType)) {
                price = shopProduct.getSecAgentPrice();
            } else if (FranchiseeTypeEnum.REGIONAL_FRANCHISEE.getCode().equals(franchiseeType)) {
                price = shopProduct.getRegionalAgentPrice();
            } else if (FranchiseeTypeEnum.PROVINCIAL_FRANCHISEE.getCode().equals(franchiseeType)) {
                price = shopProduct.getProvincialAgentPrice();
            } else {
                price = shopProduct.getPrice();
            }
            //套装
        } else {
            ShopSuperWarehouse shopSuperWarehouse = this.getShopSuperWarehouse(productId, warehouseType);
            if (shopSuperWarehouse == null) {
                return price;
            }
            if (FranchiseeTypeEnum.JUNIOR_FRANCHISEE.getCode().equals(franchiseeType)) {
                price = shopSuperWarehouse.getAgentPrice();
            } else if (FranchiseeTypeEnum.SENIOR_FRANCHISEE.getCode().equals(franchiseeType)) {
                price = shopSuperWarehouse.getSecAgentPrice();
            } else if (FranchiseeTypeEnum.REGIONAL_FRANCHISEE.getCode().equals(franchiseeType)) {
                price = shopSuperWarehouse.getRegionalAgentPrice();
            } else if (FranchiseeTypeEnum.PROVINCIAL_FRANCHISEE.getCode().equals(franchiseeType)) {
                price = shopSuperWarehouse.getProvincialAgentPrice();
            } else {
                price = shopSuperWarehouse.getPrice();
            }
        }
        return price;
    }

    private ShopSuperWarehouse getShopSuperWarehouse(Long productId, Integer warehouseType) {

        ShopSuperWarehouse shopSuperWarehouse;

        if (WarehouseTypeEnum.BONDED.getCode().equals(warehouseType)) {
            shopSuperWarehouse = iShopBondedWarehouseService.getOneByProductId(productId);
        } else if (WarehouseTypeEnum.DOMESTIC.getCode().equals(warehouseType)) {
            shopSuperWarehouse = iShopDomesticWarehouseService.getOneByProductId(productId);
        } else {
            shopSuperWarehouse = iShopOverseasWarehouseService.getOneByProductId(productId);
        }
        return shopSuperWarehouse;
    }


    @Override
    public void updateShopOrderToNull(Long id) {
        baseMapper.updateOrderToNull(id);
    }

    @Override
    public List<OrderStaticModel> getOrderStaticModel(List<String> dates) {
        return baseMapper.selectOrderStaticModel(dates);
    }

    @Override
    public List<ShopOrder> getByApplyToCustomsState() {
        LambdaQueryWrapper<ShopOrder> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(ShopOrder::getPayType,
                Arrays.asList(PayTypeEnum.UMF_WX_PUBLIC.getCode(),
                        PayTypeEnum.UMF_BANK_CARD.getCode(),
                        PayTypeEnum.UMF_DESK.getCode()));
//        queryWrapper.eq(ShopOrder::getApplyToCustomsState,ApplyToCustomsEnum.IN_APPLY_TO_CUSTOMS.getCode());
        List<Integer> applyToCusotmsStateList = new LinkedList<>();
        applyToCusotmsStateList.add(ApplyToCustomsEnum.IN_APPLY_TO_CUSTOMS.getCode());
        applyToCusotmsStateList.add(ApplyToCustomsEnum.NOT_APPLY_TO_CUSTOMS.getCode());
        queryWrapper.in(ShopOrder::getApplyToCustomsState, applyToCusotmsStateList);

        queryWrapper.eq(ShopOrder::getWarehouseType, WarehouseTypeEnum.BONDED.getCode());
        return this.list(queryWrapper);
    }

    @Override
    public List<ShopOrder> getByApplyToCustomsStateAndStatus() {
        LambdaQueryWrapper<ShopOrder> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(ShopOrder::getPayType,
                Arrays.asList(PayTypeEnum.UMF_WX_PUBLIC.getCode(),
                        PayTypeEnum.UMF_BANK_CARD.getCode(),
                        PayTypeEnum.UMF_DESK.getCode()));
        queryWrapper.in(ShopOrder::getApplyToCustomsState,
                Arrays.asList(ApplyToCustomsEnum.NOT_APPLY_TO_CUSTOMS.getCode(),
                        ApplyToCustomsEnum.IN_APPLY_TO_CUSTOMS.getCode(),
                        ApplyToCustomsEnum.APPLY_TO_CUSTOMS_FAILED.getCode()));
        queryWrapper.eq(ShopOrder::getWarehouseType, WarehouseTypeEnum.BONDED.getCode());
        queryWrapper.in(ShopOrder::getStatus,
                Arrays.asList(OrderStatusEnum.SHIPPED.getCode(),
                        OrderStatusEnum.RECEIVED.getCode(),
                        OrderStatusEnum.SUCCESS.getCode(),
                        OrderStatusEnum.PAYMENTED.getCode()));
        return this.list(queryWrapper);
    }

    @Override
    public List<ShopOrderProductExModel> getShopOrderProductExModel(ShopOrderModel queryForm) {
        if (queryForm.getBeginTime() != null) { // 時間開始
            queryForm.setBeginTime(DateUtils.truncate(queryForm.getBeginTime(), Calendar.DATE));
        }
        if (queryForm.getEndTime() != null) { // 時間結束
            queryForm.setEndTime(DateUtils.ceiling(queryForm.getEndTime(), Calendar.DATE));
        }
        return baseMapper.getShopOrderProductExModel(queryForm);
    }

    @Override
    public List<ShopOrderExModel> getShopOrderExModel(ShopOrderModel queryForm) {
        if (queryForm.getBeginTime() != null) { // 時間開始
            queryForm.setBeginTime(DateUtils.truncate(queryForm.getBeginTime(), Calendar.DATE));
        }
        if (queryForm.getEndTime() != null) { // 時間結束
            queryForm.setEndTime(DateUtils.ceiling(queryForm.getEndTime(), Calendar.DATE));
        }

        return baseMapper.getShopOrderExModel(queryForm);
    }

    @Override
    public List<ShopOrder> getByReceivedOfOverseas() {
        String completeTime = sysConfigService.getConfigValueByConfigKey(OrderSettingEnums.OVERSEAS_COMPLETE.getCode());
        Date now = new Date();
        now = DateUtils.addDays(now, -Integer.parseInt(completeTime));
        LambdaQueryWrapper<ShopOrder> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ShopOrder::getStatus, OrderStatusEnum.RECEIVED.getCode());
        queryWrapper.eq(ShopOrder::getWarehouseType, WarehouseTypeEnum.OVERSEAS.getCode());
        queryWrapper.lt(ShopOrder::getReceiveTime, now);
        return this.list(queryWrapper);
    }

    @Override
    public ShopOrder getBySubOrderId(String subOrderId) {
        LambdaQueryWrapper<ShopOrder> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ShopOrder::getSubOrderId, subOrderId);
        return super.getOne(lqw);
    }

    @Override
    public Integer getCountByDistributorId(Long id, Date beginTime, Date endTime) {
        LambdaQueryWrapper<ShopOrder> queryWrapper = new LambdaQueryWrapper<>();
//        queryWrapper.eq(ShopOrder::getDistributorId, id);

        queryWrapper.and(QueryWrapper -> QueryWrapper
                .eq(ShopOrder::getDistributorId, id)
                .or()
                .eq(ShopOrder::getSecDistributorId, id));

        queryWrapper.in(ShopOrder::getStatus, Arrays.asList(
                OrderStatusEnum.PAYMENTED.getCode(),
                OrderStatusEnum.SHIPPED.getCode(),
                OrderStatusEnum.RECEIVED.getCode(),
                OrderStatusEnum.SUCCESS.getCode()));
        if (beginTime != null) {
            queryWrapper.ge(ShopOrder::getReceiveTime, beginTime);
        }
        if (endTime != null) {
            queryWrapper.lt(ShopOrder::getReceiveTime, endTime);
        }
        return this.count(queryWrapper);
    }

    @Override
    public Integer getTotalCountBySearchValue(Long memberId, String searchValue) {
        List<ShopOrderItem> shopOrderItems = iShopOrderItemService.getOrderItemByProductName(memberId, searchValue);
        Set<Long> orderIds = new LinkedHashSet<>();
        for (ShopOrderItem item : shopOrderItems) {
            orderIds.add(item.getOrderId());
        }
        List<Long> ids = new ArrayList<>(orderIds);
        if (ids.size() == 0) {
            ids.add(-1L);
        }
        return baseMapper.getTotalCountBySearchValue(ids);
    }

    @Override
    public Integer getTotalCountByUserAndStatus(Long memberId, Integer status) {
        if (this.shopType.equals(Constants.SHOP_TYPE_OVERSEA)) {
            return baseMapper.getTotalCountByUserAndStatusOverseas(memberId, status);
        }
        return baseMapper.getTotalCountByUserAndStatus(memberId, status);
    }

    @Override
    public TableDataInfo getModelListByPos(ShopOrderModel queryForm, Integer pageSize, Integer currentPage) {
        if (pageSize != null && currentPage != null) {
            PageHelper.startPage(currentPage, pageSize);
        }
        if (queryForm.getBeginTime() != null) { // 時間開始
            queryForm.setBeginTime(DateUtils.truncate(queryForm.getBeginTime(), Calendar.DATE));
        }
        if (queryForm.getEndTime() != null) { // 時間結束
            queryForm.setEndTime(DateUtils.ceiling(queryForm.getEndTime(), Calendar.DATE));
        }
        if (queryForm.getBeginPayTime() != null) { // 時間開始
            queryForm.setBeginPayTime(DateUtils.truncate(queryForm.getBeginPayTime(), Calendar.DATE));
        }
        if (queryForm.getEndPayTime() != null) { // 時間結束
            queryForm.setEndPayTime(DateUtils.ceiling(queryForm.getEndPayTime(), Calendar.DATE));
        }
        List<ShopOrderModel> list = this.baseMapper.selectOrderModelList(queryForm);
        TableDataInfo rspData = new TableDataInfo();
        rspData.setRows(list);
        rspData.setTotal(new PageInfo<>(list).getTotal());
        return rspData;
    }

    @Override
    public void saveOrderByPos(ShopOrder order, List<ShopCartItem> shopCartItemList) {
        this.save(order);
        ShopProduct shopProduct;
        ErpInventoryWarehouseType erpInventoryWarehouseType;
//        List<ShopOrderItem> shopOrderItemList = new ArrayList<>();
        ShopOrderItem shopOrderItem;
        //成本价
        BigDecimal unitCost = BigDecimal.ZERO;
        // 关税 = 产品售价*关税税率 * 关税税率折扣
        BigDecimal tariffTax = BigDecimal.ZERO;
        // 增值税 =（产品售价+关税）*增值税税率*增值税税率折扣
        BigDecimal valueAddedTax = BigDecimal.ZERO;
        // 消费税 =（产品售价+关税+增值税）*消费税税率*消费税税率折扣
        BigDecimal consumptionTax = BigDecimal.ZERO;

        //获取一级的加盟商
        ShopFranchisee shopFranchisee = null;
        ShopDistributor shopDistributor = this.distributorService.getValidById(order.getDistributorId());
        if (shopDistributor != null) {
            shopFranchisee = this.franchiseeService.getByMemberId(shopDistributor.getMemberId());
        }

        for (ShopCartItem shopCartItem : shopCartItemList) {
            shopProduct = shopProductService.getById(shopCartItem.getProductId());
            shopOrderItem = new ShopOrderItem();
            shopOrderItem.setOrderId(order.getId());
            shopOrderItem.setOrderSn(order.getOrderSn());
            shopOrderItem.setProductId(shopCartItem.getProductId());
            shopOrderItem.setProductPic(shopCartItem.getProductPic());
            shopOrderItem.setProductName(shopCartItem.getProductName());
            shopOrderItem.setProductBrand(shopCartItem.getProductBrand());
            shopOrderItem.setProductSn(shopCartItem.getProductSn());
            shopOrderItem.setProductPrice(shopCartItem.getPrice());
            shopOrderItem.setMemberPrice(shopCartItem.getMemberPrice());
            if (shopFranchisee != null) {
                shopOrderItem.setFranchiseePrice(getFranchiseePrice(shopCartItem.getProductId(), shopCartItem.getWarehouseType(), shopFranchisee.getType()));
            }
            shopOrderItem.setProductQuantity(shopCartItem.getQuantity());
            shopOrderItem.setProductSkuId(shopCartItem.getProductSkuId());
            shopOrderItem.setProductSkuCode(shopCartItem.getProductSkuCode());
            shopOrderItem.setProductCategoryId(shopCartItem.getProductCategoryId());
            shopOrderItem.setProductAttr(shopCartItem.getProductAttr());
            shopOrderItem.setWarehouseType(shopCartItem.getWarehouseType());
            shopOrderItem.setProductWarehouseId(shopCartItem.getProductWarehouseId());
            shopOrderItem.setActivityProductId(shopCartItem.getActivityProductId());
            shopOrderItem.setSeckillProductId(shopCartItem.getSeckillProductId());
            shopOrderItem.setActivityType(shopCartItem.getActivityType());
            shopOrderItem.setWarehouseId(order.getWarehouseId());
            shopOrderItem.setProductType(shopProduct.getProductType());

            BigDecimal integrationAmount = BigDecimal.ZERO;
            if (order.getIntegrationAmount().compareTo(BigDecimal.ZERO) > 0) {
                integrationAmount = shopCartItem.getPrice().multiply(BigDecimal.valueOf(shopCartItem.getQuantity())).divide(order.getTotalAmount(), 10, RoundingMode.HALF_UP).multiply(order.getIntegrationAmount());
            }
            shopOrderItem.setIntegrationAmount(integrationAmount);

            BigDecimal couponAmount = BigDecimal.ZERO;
            if (order.getCouponAmount().compareTo(BigDecimal.ZERO) > 0) {
                couponAmount = shopCartItem.getPrice().multiply(BigDecimal.valueOf(shopCartItem.getQuantity())).divide(order.getTotalAmount(), 10, RoundingMode.HALF_UP).multiply(order.getCouponAmount());
            }
            shopOrderItem.setCouponAmount(couponAmount);

            erpInventoryWarehouseType = erpInventoryWarehouseTypeService.getOne(shopCartItem.getWarehouseType(), shopCartItem.getProductId(), shopCartItem.getProductSkuId());
            if (erpInventoryWarehouseType != null && erpInventoryWarehouseType.getUnitCost() != null) {
                shopOrderItem.setUnitCost(erpInventoryWarehouseType.getUnitCost());
                unitCost = unitCost.add(shopOrderItem.getUnitCost());
            }
            //计算税费
            if (ProductType.COMBINPRODUCT.getCode().equals(shopProduct.getProductType())) {
                TaxUtil.setShopRate(shopRateService.getByRateTemplateId(shopProduct.getRateTemplateId()));
            } else {
                TaxUtil.setShopRate(shopRateService.getByRateTemplateId(shopProductService.getShopSuperWarehouse(shopProduct.getId(), shopCartItem.getWarehouseType()).getRateTemplateId()));
            }
            shopOrderItem.setTariff(TaxUtil.calcTariffTax(shopCartItem.getPrice().multiply(new BigDecimal(shopCartItem.getQuantity())), shopCartItem.getWarehouseType()));
            shopOrderItem.setValueAddedTax(TaxUtil.calcValueAddedTax(shopCartItem.getPrice().multiply(new BigDecimal(shopCartItem.getQuantity())), shopOrderItem.getTariff(), shopCartItem.getWarehouseType()));
            shopOrderItem.setExciseTax(TaxUtil.calcExciseTax(shopCartItem.getPrice().multiply(new BigDecimal(shopCartItem.getQuantity())), shopOrderItem.getTariff(), shopOrderItem.getValueAddedTax(), shopCartItem.getWarehouseType()));
            shopOrderItem.setTax(shopOrderItem.getTariff().add(shopOrderItem.getValueAddedTax()).add(shopOrderItem.getExciseTax()));
            tariffTax = tariffTax.add(shopOrderItem.getTariff());
            valueAddedTax = valueAddedTax.add(shopOrderItem.getValueAddedTax());
            consumptionTax = consumptionTax.add(shopOrderItem.getExciseTax());
            shopOrderItem.setErpUnitId(shopProduct.getErpUnitId());
            BigDecimal totalAmount = shopOrderItem.getProductPrice().multiply(new BigDecimal(shopOrderItem.getProductQuantity()));
            //计算会员等级抵扣金额
            if (order.getMemberDiscountAmount() != null && order.getMemberDiscountAmount().compareTo(BigDecimal.ZERO) > 0) {
                shopOrderItem.setPromotionAmount(totalAmount.divide(order.getTotalAmount(), 10, RoundingMode.HALF_UP).multiply(order.getMemberDiscountAmount()));
            } else {
                shopOrderItem.setPromotionAmount(BigDecimal.ZERO);
            }
            //计算实付金额
            shopOrderItem.setRealAmount(totalAmount
                    .add(shopOrderItem.getTax())
                    .subtract(shopOrderItem.getPromotionAmount()).subtract(integrationAmount).subtract(couponAmount));

            shopOrderItem.setProductDeliveryQty(0);
            shopOrderItem.setProductReturnQty(0);

            shopOrderItemService.save(shopOrderItem);

            if (SourceTypeEnum.OFFLINE.getCode().equals(order.getSourceType())) {
                ShopTakeDeliverySalespoint salesPoint = shopTakeDeliverySalespointService.getById(order.getSalespointId());
                if (SalesPointTypeEnum.FRANCHISE.getCode().equals(salesPoint.getPointType())) {
                    this.saveOrderWarehouseProductsFranchise(shopCartItem.getErpWarehouseProductsList(), shopOrderItem);
                } else {
                    //冻结替换！！！！！
                    this.saveOrderWarehouseProducts(shopCartItem.getErpWarehouseProductsList(), shopOrderItem, order.getId());
                }
            } else {
                this.saveOrderWarehouseProducts(shopCartItem.getErpWarehouseProductsList(), shopOrderItem, order.getId());
            }

            //删除购物车
            shopCartItemService.removeById(shopCartItem.getId());
        }
//        shopOrderItemService.saveBatch(shopOrderItemList);
        //更新税费
        order.setTariff(tariffTax);
        order.setValueAddedTax(valueAddedTax);
        order.setExciseTax(consumptionTax);
        order.setTax(tariffTax.add(valueAddedTax).add(consumptionTax));
        //更新成本价
        order.setUnitCost(unitCost);
        this.updateById(order);
    }

    //保存rfid信息
    @DLock(key = CacheKeyConstant.WAREHOUSE_PRODUCT_UPDATE)
    public void saveOrderWarehouseProducts(List<ErpWarehouseProducts> erpWarehouseProductsList, ShopOrderItem shopOrderItem, Long orderId) {
        Date now = new Date();
        //获取没被订单绑定的所有冻结商品
        List<ErpWarehouseProducts> newErpWarehouseProductsList = this
                .getNoOrderList(erpWarehouseProductsList.get(0).getWarehouseId(),
                        erpWarehouseProductsList.get(0).getProductId(),
                        erpWarehouseProductsList.get(0).getSkuStockId(),
                        WarehouseProductsStatusEnum.LOCKED.getCode(),
                        erpWarehouseProductsList);
        Map<String, FreezeReplaceModel> replaceMap = new HashMap<>();
        int j = 0;
        for (ErpWarehouseProducts oldErpWarehouseProducts : erpWarehouseProductsList) {
            //待销售或待出货，或者被下单冻结
            if (!(WarehouseProductsStatusEnum.LOCKED.getCode().equals(oldErpWarehouseProducts.getStatus())
                    && !shopOrderWarehouseProductsService.checkWarehouseProducts(oldErpWarehouseProducts.getId())
                    && WarehouseProductTypeEnum.COMMON.getCode().equals(oldErpWarehouseProducts.getWarehouseProductType()))) {

                ErpWarehouseProducts newErpWarehouseProducts = newErpWarehouseProductsList.get(j);
                //若为活动商品则将活动关联表进行更新
                if (WarehouseProductTypeEnum.ACTIVITY.getCode().equals(oldErpWarehouseProducts.getWarehouseProductType())) {
                    shopActivitySkuWarehouseProductsService.updateRfid(oldErpWarehouseProducts.getId(), newErpWarehouseProducts.getId());
                } else if (WarehouseProductTypeEnum.SECKILL.getCode().equals(oldErpWarehouseProducts.getWarehouseProductType())) {
                    shopSeckillSkuWarehouseProductsService.updateRfid(oldErpWarehouseProducts.getId(), newErpWarehouseProducts.getId());
                }

                //若为内部销售单则更新关联表
                ErpB2bOrderDetailRfid newOrder = erpB2bOrderDetailRfidService.getOnGoingByRfid(newErpWarehouseProducts.getId());
                ErpB2bOrderDetailRfid oldOrder = erpB2bOrderDetailRfidService.getOnGoingByRfid(oldErpWarehouseProducts.getId());
                if(newOrder != null){
                    newOrder.setWarehouseProductId(oldErpWarehouseProducts.getId());
                    newOrder.setRfid(oldErpWarehouseProducts.getRfid());
                    erpB2bOrderDetailRfidService.updateById(newOrder);
                }
                if(oldOrder != null){
                    oldOrder.setWarehouseProductId(newErpWarehouseProducts.getId());
                    oldOrder.setRfid(newErpWarehouseProducts.getRfid());
                    erpB2bOrderDetailRfidService.updateById(oldOrder);
                }

                //若为已售出但为出货商品则将订单商品关联表更新
                shopOrderWarehouseProductsService.updateRfid(oldErpWarehouseProducts.getId(), newErpWarehouseProducts.getId());
                //更新新商品记录
                Long oldLogId = this.rfidStatusLogTools.save(newErpWarehouseProducts, "销售提交新商品替换(原)", RfidStatusLogOperateTypeEnum.SALE_REPLACE.getCode(), shopOrderItem.getOrderId().toString());
                newErpWarehouseProducts.setSalesTime(oldErpWarehouseProducts.getSalesTime());
                newErpWarehouseProducts.setUpdateTime(now);
                newErpWarehouseProducts.setStatus(oldErpWarehouseProducts.getStatus());
                newErpWarehouseProducts.setWarehouseProductType(oldErpWarehouseProducts.getWarehouseProductType());
                newErpWarehouseProducts.setLiquidationStatus(oldErpWarehouseProducts.getLiquidationStatus());
                erpWarehouseProductsService.updateById(newErpWarehouseProducts);
                this.rfidStatusLogTools.save(newErpWarehouseProducts, "销售提交新商品替换(新)", RfidStatusLogOperateTypeEnum.SALE_REPLACE.getCode(), shopOrderItem.getOrderId().toString(), oldLogId);

                Integer oldStatus = oldErpWarehouseProducts.getStatus();
                replaceProductStockRecord(replaceMap, oldStatus, oldErpWarehouseProducts.getWarehouseSubId(), newErpWarehouseProducts.getWarehouseSubId(), newErpWarehouseProducts, true);

                j++;
                //更新旧商品记录
                Long newLogId = this.rfidStatusLogTools.save(oldErpWarehouseProducts, "销售提交被替换商品(原)", RfidStatusLogOperateTypeEnum.SALE_REPLACE.getCode(), shopOrderItem.getOrderId().toString());
                oldErpWarehouseProducts.setUpdateTime(now);
                oldErpWarehouseProducts.setWarehouseProductType(WarehouseProductTypeEnum.COMMON.getCode());
                oldErpWarehouseProducts.setLiquidationStatus(WarehouseProductsLiquidationStatusEnum.PENDING.getCode());
                oldErpWarehouseProducts.setStatus(WarehouseProductsStatusEnum.LOCKED.getCode());
                erpWarehouseProductsService.updateById(oldErpWarehouseProducts);
                this.rfidStatusLogTools.save(oldErpWarehouseProducts, "销售提交被替换商品(新)", RfidStatusLogOperateTypeEnum.SALE_REPLACE.getCode(), shopOrderItem.getOrderId().toString(), newLogId);

                replaceProductStockRecord(replaceMap, oldStatus, oldErpWarehouseProducts.getWarehouseSubId(), newErpWarehouseProducts.getWarehouseSubId(), oldErpWarehouseProducts, false);
            }
            //最后将就商品重新保存进订单商品关联表
            shopOrderWarehouseProductsService.saveOrderWarehouseProducts(shopOrderItem.getOrderId(), oldErpWarehouseProducts.getId(), shopOrderItem.getId());
        }
        for (String key : replaceMap.keySet()) {
            FreezeReplaceModel model = replaceMap.get(key);
            //冻结替换库存流水
            subInventoryHandler.updateSubInventoryAndCreateHistory(shopOrderItem.getWarehouseId(),
                    model.getSubWarehouseId(),
                    model.getProductId(),
                    model.getSkuStockId(),
                    SourceTypeEnums.FREEZE_REPLACE.getCode(),
                    orderId, "", model.getUnitId(),
                    model.getProductType(),
                    model.getStockQuantity(),
                    model.getLockQuantity(), 0);
        }
    }

    //统计不同子仓库不同商品的冻结替换
    private void replaceProductStockRecord(Map<String, FreezeReplaceModel> replaceMap, Integer uploadRfidStatus,
                                           Long oldSubWarehouseId, Long newSubWarehouseId, ErpWarehouseProducts rfidReplace,
                                           boolean stockAdd) {
        //同个子仓库不会产生子库存的冻结替换流水
        if (oldSubWarehouseId.equals(newSubWarehouseId)) {
            return;
        }
        //如果上传的RFID是待销售，则需产生子库存的冻结替换流水
        if (!uploadRfidStatus.equals(WarehouseProductsStatusEnum.TO_SALE.getCode())) {
            return;
        }

        String modelKey = rfidReplace.getWarehouseSubId().toString() + rfidReplace.getProductId() + rfidReplace.getSkuStockId();
        FreezeReplaceModel replaceModel = replaceMap.get(modelKey);
        if (replaceModel != null) {
            replaceModel.setLockQuantity(replaceModel.getLockQuantity() + (stockAdd ? -1 : 1));
            replaceModel.setStockQuantity(replaceModel.getStockQuantity() + (stockAdd ? 1 : -1));
        } else {
            replaceModel = new FreezeReplaceModel();
            replaceModel.setProductId(rfidReplace.getProductId());
            replaceModel.setSubWarehouseId(rfidReplace.getWarehouseSubId());
            replaceModel.setSkuStockId(rfidReplace.getSkuStockId());
            replaceModel.setUnitId(rfidReplace.getUnitId());
            replaceModel.setProductType(rfidReplace.getProductType());
            replaceModel.setLockQuantity(stockAdd ? -1 : 1);
            replaceModel.setStockQuantity(stockAdd ? 1 : -1);
            replaceMap.put(modelKey, replaceModel);
        }

    }


    //保存rfid信息 加盟店的线下销售不做冻结替换，只卖待销售商品
    @DLock(key = CacheKeyConstant.WAREHOUSE_PRODUCT_UPDATE)
    public void saveOrderWarehouseProductsFranchise(List<ErpWarehouseProducts> erpWarehouseProductsList, ShopOrderItem shopOrderItem) {
        for (ErpWarehouseProducts oldErpWarehouseProducts : erpWarehouseProductsList) {
            //最后将就商品重新保存进订单商品关联表
            shopOrderWarehouseProductsService.saveOrderWarehouseProducts(shopOrderItem.getOrderId(), oldErpWarehouseProducts.getId(), shopOrderItem.getId());
        }
    }


    public List<ErpWarehouseProducts> getNoOrderList(Long WarehouseId, Long productId, Long skuStockId, Integer status, List<ErpWarehouseProducts> erpWarehouseProductsList) {
        List<ErpWarehouseProducts> all = erpWarehouseProductsService.getReplaceRFID(WarehouseId, null, productId, skuStockId, status, WarehouseProductTypeEnum.COMMON.getCode());
        List<ErpWarehouseProducts> list = new ArrayList<>();
        for (ErpWarehouseProducts erpWarehouseProducts : all) {
            if (!shopOrderWarehouseProductsService.checkWarehouseProducts(erpWarehouseProducts.getId())) {
                boolean isHave = false;
                for (ErpWarehouseProducts current : erpWarehouseProductsList) {
                    if (current.getId().equals(erpWarehouseProducts.getId())) {
                        isHave = true;
                        break;
                    }
                }
                if (!isHave) {
                    list.add(erpWarehouseProducts);
                }
            }
        }
        return list;
    }

//    /**
//     * 从子仓库获取 RFID信息
//     * @param warehouseId
//     * @param warehouseSubId
//     * @param productId
//     * @param skuStockId
//     * @param status
//     * @param erpWarehouseProductsList
//     * @return
//     */
//    public List<ErpWarehouseProducts> getNoOrderListFromWarehouseSub(Long warehouseId, Long warehouseSubId, Long productId, Long skuStockId,Integer status,List<ErpWarehouseProducts> erpWarehouseProductsList){
//        List<ErpWarehouseProducts> all = erpWarehouseProductsService.getByProductInfoStatusAndType(
//                                                            warehouseId, warehouseSubId,productId,skuStockId,
//                                                            WarehouseProductsStatusEnum.LOCKED.getCode(), WarehouseProductTypeEnum.COMMON.getCode());
//        List<ErpWarehouseProducts> list = new ArrayList<>();
//        for(ErpWarehouseProducts erpWarehouseProducts:all){
//            if(!shopOrderWarehouseProductsService.checkWarehouseProducts(erpWarehouseProducts.getId())){
//                boolean isHave = false;
//                for(ErpWarehouseProducts current:erpWarehouseProductsList){
//                    if(current.getId().equals(erpWarehouseProducts.getId())){
//                        isHave = true;
//                    }
//                }
//                if(!isHave){
//                    list.add(erpWarehouseProducts);
//                }
//            }
//        }
//        return list;
//    }

    @Override
    public List<ShopOrder> getListByPosId(Long posId, Integer isDailySettlement, Integer saleSettleType) {
        LambdaQueryWrapper<ShopOrder> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ShopOrder::getPosId, posId);
        if (SaleSettleTypeEnum.CASH.getCode().equals(saleSettleType)) {
            queryWrapper.eq(ShopOrder::getIsPayAtTheStore, IsPayAtTheStoreEnum.Y.getCode());
            queryWrapper.ne(ShopOrder::getSourceType, SourceTypeEnum.OFFLINE.getCode());
            queryWrapper.in(ShopOrder::getStatus, Arrays.asList(
                    OrderStatusEnum.PENDING_PAYMENT.getCode(),
                    OrderStatusEnum.PAYMENTED.getCode(),
                    OrderStatusEnum.RECEIVED.getCode(),
                    OrderStatusEnum.SUCCESS.getCode(),
                    OrderStatusEnum.REFUNDED_MONEY.getCode()
            ));
        } else {
            queryWrapper.eq(ShopOrder::getSourceType, SourceTypeEnum.OFFLINE.getCode());
        }
        if (isDailySettlement != null) {
            queryWrapper.eq(ShopOrder::getIsDailySettlement, isDailySettlement);
        }
        return this.list(queryWrapper);
    }

    @Override
    public List<ShopOrder> getListBySettleDate(String settleDate, Long salesPointId, Integer saleSettleType) throws Exception {
        List<ShopOrder> shopOrderList;
        LambdaQueryWrapper<ShopOrder> queryWrapper = new LambdaQueryWrapper<>();
        if (salesPointId != null) {
            queryWrapper.eq(ShopOrder::getSalespointId, salesPointId);
        }
        Date time = DateUtils.parseDate(settleDate, "yyyy-MM-dd");
        queryWrapper.gt(ShopOrder::getDailySettlementTime, DateUtils.truncate(time, Calendar.DATE));
        queryWrapper.le(ShopOrder::getDailySettlementTime, DateUtils.ceiling(time, Calendar.DATE));
        if (SaleSettleTypeEnum.CASH.getCode().equals(saleSettleType)) {
            queryWrapper.ne(ShopOrder::getSourceType, SourceTypeEnum.OFFLINE.getCode());
            queryWrapper.eq(ShopOrder::getIsPayAtTheStore, IsPayAtTheStoreEnum.Y.getCode());
        } else {
            queryWrapper.eq(ShopOrder::getSourceType, SourceTypeEnum.OFFLINE.getCode());
        }
        shopOrderList = this.list(queryWrapper);
        if (shopOrderList.size() < 1 && DateUtils.ceiling(time, Calendar.DATE).compareTo(new Date()) > 0) {
            queryWrapper = new LambdaQueryWrapper<>();
            if (SaleSettleTypeEnum.CASH.getCode().equals(saleSettleType)) {
                queryWrapper.ne(ShopOrder::getSourceType, SourceTypeEnum.OFFLINE.getCode());
                queryWrapper.eq(ShopOrder::getIsPayAtTheStore, IsPayAtTheStoreEnum.Y.getCode());
            } else {
                queryWrapper.eq(ShopOrder::getSourceType, SourceTypeEnum.OFFLINE.getCode());
            }
//            queryWrapper.eq(ShopOrder::getPosId,posId);
            queryWrapper.eq(ShopOrder::getIsDailySettlement, DailySettlementStatusEnum.N.getCode());
            shopOrderList = this.list(queryWrapper);
        }
        return shopOrderList;
    }

    @Override
    public String exportSalesOrderReport(ShopSalesReportModel reportModel, TemplateExportParams templateExportParams) {
        ShopSalesReportModel salesReportModel = new ShopSalesReportModel();
        String timeLimit;
        if (reportModel.getTimeLimitBeginTime().equals(reportModel.getTimeLimitEndTime())) {
            salesReportModel.setSettlementDateStr(DateFormatUtils.format(reportModel.getTimeLimitBeginTime(), "yyyy-MM-dd"));
            timeLimit = DateFormatUtils.format(reportModel.getTimeLimitBeginTime(), "yyyy-MM-dd") +
                    "--" + DateFormatUtils.format(reportModel.getTimeLimitBeginTime(), "yyyy-MM-dd");
        } else {
            salesReportModel.setSettlementDateStr(DateFormatUtils.format(reportModel.getTimeLimitBeginTime(), "yyyy-MM-dd") +
                    "~" + DateFormatUtils.format(reportModel.getTimeLimitEndTime(), "yyyy-MM-dd"));
            timeLimit = DateFormatUtils.format(reportModel.getTimeLimitBeginTime(), "yyyy-MM-dd") +
                    "--" + DateFormatUtils.format(reportModel.getTimeLimitEndTime(), "yyyy-MM-dd");
        }
        LambdaQueryWrapper<ShopOrder> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ShopOrder::getDeleteStatus, DeleteStatus.N.getCode());
        lqw.in(ShopOrder::getStatus, Arrays.asList(
                OrderStatusEnum.PAYMENTED.getCode(),
                OrderStatusEnum.SHIPPED.getCode(),
                OrderStatusEnum.RECEIVED.getCode(),
                OrderStatusEnum.SUCCESS.getCode(),
                OrderStatusEnum.REFUNDED_MONEY.getCode()));
        lqw.ge(ShopOrder::getCreateTime, DateUtils.truncate(reportModel.getTimeLimitBeginTime(), Calendar.DATE));
        lqw.lt(ShopOrder::getCreateTime, DateUtils.ceiling(reportModel.getTimeLimitEndTime(), Calendar.DATE));
        List<ShopOrder> shopOrderList = this.list(lqw);

//        if (this.checkDailySettlement(reportModel.getTimeLimitEndTime(),SaleSettleTypeEnum.OFFLINE.getCode())) {
//            throw new RuntimeException("当天还没日结，请等待日结后再尝试");
//        }

        reportModel.setTimeLimitBeginTime(DateUtils.truncate(reportModel.getTimeLimitBeginTime(), Calendar.DATE));
        reportModel.setTimeLimitEndTime(DateUtils.ceiling(reportModel.getTimeLimitEndTime(), Calendar.DATE));
        List<ShopPayTypeReportModel> onlinePayTypeList = baseMapper.getPayTypeReportList(reportModel, "online");
        List<ShopPayTypeReportModel> offlinePayTypeList = baseMapper.getPayTypeReportList(reportModel, "offline");
        buildSalesReportModel(salesReportModel, shopOrderList);
        salesReportModel.setOnlinePayTypeList(buildPayTypeName(onlinePayTypeList));
        salesReportModel.setOfflinePayTypeList(buildPayTypeName(offlinePayTypeList));
        Map<String, Object> reportMap = buildSalesReportMap(salesReportModel);
        String sheetName = "销售结算报表" + timeLimit + ".xlsx";
        ExportExcelForTemplateUtils.exportExcel(templateExportParams, reportMap, sheetName);
        return sheetName;
    }

    @Override
    public String exportPointSaleDailyReport(ShopSalesReportModel reportModel, TemplateExportParams templateExportParams) {
        String timeLimit;
        Date endTime = reportModel.getTimeLimitEndTime();
        reportModel.setDailyStatementSn(DateFormatUtils.format(reportModel.getTimeLimitBeginTime(), "yyyyMMddHHmmss"));
        reportModel.setSourceTypes(new Integer[]{SourceTypeEnum.OFFLINE.getCode()});
//        reportModel.setIsPayAtTheStore(IsPayAtTheStoreEnum.N.getCode());
        if (reportModel.getTimeLimitBeginTime().equals(reportModel.getTimeLimitEndTime())) {
            reportModel.setSettlementDateStr(DateFormatUtils.format(reportModel.getTimeLimitBeginTime(), "yyyy-MM-dd"));

            timeLimit = DateFormatUtils.format(reportModel.getTimeLimitBeginTime(), "yyyy-MM-dd") +
                    "--" + DateFormatUtils.format(reportModel.getTimeLimitBeginTime(), "yyyy-MM-dd");
        } else {
            reportModel.setSettlementDateStr(DateFormatUtils.format(reportModel.getTimeLimitBeginTime(), "yyyy-MM-dd") +
                    "~" + DateFormatUtils.format(reportModel.getTimeLimitEndTime(), "yyyy-MM-dd"));
            timeLimit = DateFormatUtils.format(reportModel.getTimeLimitBeginTime(), "yyyy-MM-dd") + "--"
                    + DateFormatUtils.format(reportModel.getTimeLimitEndTime(), "yyyy-MM-dd");
        }
        reportModel.setTimeLimitBeginTime(DateUtils.truncate(reportModel.getTimeLimitBeginTime(), Calendar.DATE));
        reportModel.setTimeLimitEndTime(DateUtils.ceiling(reportModel.getTimeLimitEndTime(), Calendar.DATE));
        List<ShopOrderProductExModel> list = baseMapper.getPointSaleOrderProductList(reportModel);

        if (!this.checkDailySettlement(endTime, SaleSettleTypeEnum.OFFLINE.getCode())) {
            throw new RuntimeException("当天还没日结，请等待日结后再尝试");
        }

        List<ShopPayTypeReportModel> offlinePayTypeList = baseMapper.getPointSalePayTypeReportList(reportModel);
        buildPointSalesModel(reportModel, list);
        reportModel.setOfflinePayTypeList(buildPayTypeNameDailyByoffline(offlinePayTypeList));
        Map<String, Object> reportMap = buildPointSalesReportMap(reportModel);
        String sheetName = "销售点日结报表" + timeLimit + ".xlsx";
        ExportExcelForTemplateUtils.exportExcel(templateExportParams, reportMap, sheetName);
        return sheetName;
    }

    private List<ShopPayTypeReportModel> buildPayTypeNameDailyByoffline(List<ShopPayTypeReportModel> offlinePayTypeList) {
        BigDecimal rate = new BigDecimal("1.0315");
        if (offlinePayTypeList != null && offlinePayTypeList.size() > 0) {
            for (ShopPayTypeReportModel reportModel : offlinePayTypeList) {
                reportModel.setPayTypeName(PayTypeEnum.getName(reportModel.getPayType()));
                if (PayTypeEnum.CASH.getCode().equals(reportModel.getPayType())) {
                    reportModel.setMopPrice(reportModel.getMopPrice());
                    reportModel.setHkdPrice(reportModel.getHkdPrice());
                    reportModel.setTotalAmount(null);
                    reportModel.setPayTypeName("现金");
                } else if (PayTypeEnum.CHEQUE.getCode().equals(reportModel.getPayType())) {
                    reportModel.setMopPrice(reportModel.getMopPrice());
                    reportModel.setHkdPrice(reportModel.getHkdPrice());
                    reportModel.setTotalAmount(null);
                } else {
                    reportModel.setHkdPrice(null);
                    reportModel.setMopPrice(String.valueOf((reportModel.getTotalAmount().multiply(rate)).setScale(2, RoundingMode.HALF_DOWN)));
                }
            }
        }
        return offlinePayTypeList;
    }

    public boolean checkDailySettlement(Date timeLimitEndTime, Integer settleType) {
        ShopTakeDeliveryPos shopTakeDeliveryPos = shopTakeDeliveryPosService.list().get(0);
        Date dailySettlementTime;
        if (SaleSettleTypeEnum.CASH.getCode().equals(settleType)) {
            dailySettlementTime = shopTakeDeliveryPos.getDailySettlementCashTime();
        } else {
            dailySettlementTime = shopTakeDeliveryPos.getDailySettlementTime();
        }
        timeLimitEndTime = DateUtils.truncate(timeLimitEndTime, Calendar.DATE);
        return dailySettlementTime == null || timeLimitEndTime.compareTo(dailySettlementTime) < 0;
    }

    @Override
    public String exportPointSaleDailyReportOnLine(ShopSalesReportModel reportModel, TemplateExportParams templateExportParams) {
        String timeLimit;
        Date endTime = reportModel.getTimeLimitEndTime();
        reportModel.setDailyStatementSn(DateFormatUtils.format(reportModel.getTimeLimitBeginTime(), "yyyyMMddHHmmss"));
        reportModel.setSourceTypes(new Integer[]{SourceTypeEnum.APP.getCode(), SourceTypeEnum.PC.getCode()});
        reportModel.setIsPayAtTheStore(IsPayAtTheStoreEnum.Y.getCode());
        if (reportModel.getTimeLimitBeginTime().equals(reportModel.getTimeLimitEndTime())) {
            reportModel.setSettlementDateStr(DateFormatUtils.format(reportModel.getTimeLimitBeginTime(), "yyyy-MM-dd"));

            timeLimit = DateFormatUtils.format(reportModel.getTimeLimitBeginTime(), "yyyy-MM-dd") +
                    "--" + DateFormatUtils.format(reportModel.getTimeLimitBeginTime(), "yyyy-MM-dd");
        } else {
            reportModel.setSettlementDateStr(DateFormatUtils.format(reportModel.getTimeLimitBeginTime(), "yyyy-MM-dd") +
                    "~" + DateFormatUtils.format(reportModel.getTimeLimitEndTime(), "yyyy-MM-dd"));
            timeLimit = DateFormatUtils.format(reportModel.getTimeLimitBeginTime(), "yyyy-MM-dd") + "--"
                    + DateFormatUtils.format(reportModel.getTimeLimitEndTime(), "yyyy-MM-dd");
        }
        reportModel.setTimeLimitBeginTime(DateUtils.truncate(reportModel.getTimeLimitBeginTime(), Calendar.DATE));
        reportModel.setTimeLimitEndTime(DateUtils.ceiling(reportModel.getTimeLimitEndTime(), Calendar.DATE));
        List<ShopOrderProductExModel> list = baseMapper.getPointSaleOrderProductList(reportModel);

        if (!this.checkDailySettlement(endTime, SaleSettleTypeEnum.CASH.getCode())) {
            throw new RuntimeException("当天还没日结，请等待日结后再尝试");
        }

        List<ShopPayTypeReportModel> offlinePayTypeList = baseMapper.getPointSalePayTypeReportList(reportModel);
        buildPointSalesModel(reportModel, list);
        reportModel.setOfflinePayTypeList(buildPayTypeNameDaily(offlinePayTypeList));
        Map<String, Object> reportMap = buildPointSalesReportMap(reportModel);
        String sheetName = "到店支付日结报表" + timeLimit + ".xlsx";
        ExportExcelForTemplateUtils.exportExcel(templateExportParams, reportMap, sheetName);
        return sheetName;
    }

    @Override
    public String exportCommoditySaleDetailsReport(ShopSalesReportModel reportModel) {
        String timeLimit;
        if (reportModel.getTimeLimitBeginTime().equals(reportModel.getTimeLimitEndTime())) {
            reportModel.setSettlementDateStr(DateFormatUtils.format(reportModel.getTimeLimitBeginTime(), "yyyy-MM-dd"));
            timeLimit = DateFormatUtils.format(reportModel.getTimeLimitBeginTime(), "yyyy-MM-dd") +
                    "--" + DateFormatUtils.format(reportModel.getTimeLimitBeginTime(), "yyyy-MM-dd");
        } else {
            reportModel.setSettlementDateStr(DateFormatUtils.format(reportModel.getTimeLimitBeginTime(), "yyyy-MM-dd") +
                    "~" + DateFormatUtils.format(reportModel.getTimeLimitEndTime(), "yyyy-MM-dd"));
            timeLimit = DateFormatUtils.format(reportModel.getTimeLimitBeginTime(), "yyyy-MM-dd") + "--"
                    + DateFormatUtils.format(reportModel.getTimeLimitEndTime(), "yyyy-MM-dd");
        }
        reportModel.setTimeLimitBeginTime(DateUtils.truncate(reportModel.getTimeLimitBeginTime(), Calendar.DATE));
        reportModel.setTimeLimitEndTime(DateUtils.ceiling(reportModel.getTimeLimitEndTime(), Calendar.DATE));
        List<ShopCommoditySalesDetailExModel> list = baseMapper.getProductSalesOrderDetailList(reportModel);
        list.forEach(salesDetail -> salesDetail.setProductSku(ErpCommonUtil.getSpecStringBySpData(salesDetail.getProductSku())));
        reportModel.setCommoditySalesDetailList(list);
        Map<String, Object> reportMap = buildCommoditySalesDetailReportMap(reportModel);
        String sheetName = "商品销售明细报表" + timeLimit + ".xlsx";
        ExportExcelForTemplateUtils.exportBigExcel(ShopCommoditySalesDetailExModel.class, reportMap, sheetName);
        return sheetName;
    }

    private Map<String, Object> buildCommoditySalesDetailReportMap(ShopSalesReportModel reportModel) {
        Map<String, Object> map = new HashMap<>();
        map.put("dateStr", reportModel.getSettlementDateStr());
        map.put("orderList", reportModel.getCommoditySalesDetailList());
        if (this.platformType.equals("CN")) {
            map.put("title", "酒微倉国内商城商品銷售明细表");
        } else if (this.platformType.equals("HK")){
            map.put("title", "酒微倉海外商城商品銷售明细表");
        }else if (this.platformType.equals("SG")){
            map.put("title", "酒微倉新加坡商城商品銷售明细表");
        }else if (this.platformType.equals("PNH")){
            map.put("title", "酒微倉金边商城商品銷售明细表");
        }else {
            map.put("title", "酒微倉商城商品銷售明细表");
        }
        return map;
    }

    private void buildSalesReportModel(ShopSalesReportModel salesReportModel, List<ShopOrder> shopOrderList) {
        List<ShopOrderReportModel> shopOrderReportList = new ArrayList<>();
        BigDecimal totalOnlineSpend = BigDecimal.ZERO;
        BigDecimal totalOnlineRefund = BigDecimal.ZERO;
        BigDecimal totalOfflineSpend = BigDecimal.ZERO;
        BigDecimal totalOfflineRefund = BigDecimal.ZERO;
        for (ShopOrder order : shopOrderList) {
            BigDecimal refundAmount = BigDecimal.ZERO;
            ShopOrderReportModel orderReportModel = new ShopOrderReportModel();
            orderReportModel.setOrderSn(order.getOrderSn());
            orderReportModel.setTotalAmount(order.getTotalAmount());
            orderReportModel.setPayType(PayTypeEnum.getName(order.getPayType()));
            if (order.getRefundType() == null) {
                orderReportModel.setTransactionType("消费");
            } else if (order.getRefundType().equals(RefundTypeEnum.RETURN_ALL.getCode())) {
                orderReportModel.setTransactionType("全额退款");
            } else {
                orderReportModel.setTransactionType("部分退款");
            }
            orderReportModel.setOrderStatus(OrderStatusEnum.convert(order.getStatus()).getName());
            orderReportModel.setDiscountAmount(order.getMemberDiscountAmount().compareTo(BigDecimal.ZERO) == 0 ? null : order.getMemberDiscountAmount());
            orderReportModel.setPointsDeduction(order.getIntegrationAmount().compareTo(BigDecimal.ZERO) == 0 ? null : order.getIntegrationAmount());
            orderReportModel.setDiscountedPrice(order.getCouponAmount().compareTo(BigDecimal.ZERO) == 0 ? null : order.getCouponAmount());
            orderReportModel.setOrderTimeStr(DateFormatUtils.format(order.getCreateTime(), "yyyy/MM/dd HH:mm:ss"));
            orderReportModel.setActualAmount(order.getPayAmount());
            if (order.getSourceType().equals(SourceTypeEnum.OFFLINE.getCode())) {
                orderReportModel.setOrderSource("线下销售");
                //组装线下总金额/退款金额
                if (order.getRefundType() == null) {
                    totalOfflineSpend = totalOfflineSpend.add(order.getPayAmount());
                } else {
                    List<ShopOrderReturnApply> orderReturnApplyList = shopOrderReturnApplyService.list(new LambdaQueryWrapper<ShopOrderReturnApply>()
                            .eq(ShopOrderReturnApply::getOrderId, order.getId())
                            .eq(ShopOrderReturnApply::getStatus, RefundStatusEnum.REFUND_SUCCESS.getCode()));
                    if (orderReturnApplyList != null && orderReturnApplyList.size() > 0) {
                        for (ShopOrderReturnApply returnApply : orderReturnApplyList) {
                            refundAmount = refundAmount.add(returnApply.getReturnAmount());
                            totalOfflineRefund = totalOfflineRefund.add(returnApply.getReturnAmount());
                        }
                        orderReportModel.setRefundAmount(refundAmount);
                    } else {
                        totalOfflineSpend = totalOfflineSpend.add(order.getPayAmount());
                    }
                    if (order.getRefundType().equals(RefundTypeEnum.RETURN_PARTIAL.getCode())) {
                        totalOfflineSpend = totalOfflineSpend.add(order.getPayAmount()).subtract(refundAmount);
                    }
                }
            } else {
                orderReportModel.setOrderSource("线上商城");
                //组装线上总金额/退款金额
                if (order.getRefundType() == null) {
                    totalOnlineSpend = totalOnlineSpend.add(order.getPayAmount());
                } else {
                    List<ShopOrderReturnApply> orderReturnApplyList = shopOrderReturnApplyService.list(new LambdaQueryWrapper<ShopOrderReturnApply>()
                            .eq(ShopOrderReturnApply::getOrderId, order.getId())
                            .eq(ShopOrderReturnApply::getStatus, RefundStatusEnum.REFUND_SUCCESS.getCode()));
                    if (orderReturnApplyList != null && orderReturnApplyList.size() > 0) {
                        for (ShopOrderReturnApply returnApply : orderReturnApplyList) {
                            refundAmount = refundAmount.add(returnApply.getReturnAmount());
                            totalOnlineRefund = totalOnlineRefund.add(returnApply.getReturnAmount());
                        }
                        orderReportModel.setRefundAmount(refundAmount);
                    } else {
                        totalOnlineSpend = totalOnlineSpend.add(order.getPayAmount());
                    }
                    if (order.getRefundType().equals(RefundTypeEnum.RETURN_PARTIAL.getCode())) {
                        totalOnlineSpend = totalOnlineSpend.add(order.getPayAmount()).subtract(refundAmount);
                    }
                }
            }
            shopOrderReportList.add(orderReportModel);
        }
        salesReportModel.setTotalOnlineSpend(totalOnlineSpend);
        salesReportModel.setTotalOnlineRefund(totalOnlineRefund);
        salesReportModel.setTotalOfflineRefund(totalOfflineRefund);
        salesReportModel.setTotalOfflineSpend(totalOfflineSpend);
        salesReportModel.setShopOrderReportList(shopOrderReportList);
    }

    private void buildPointSalesModel(ShopSalesReportModel salesReportModel, List<ShopOrderProductExModel> list) {
        List<ShopOrderReportModel> shopOrderReportList = new ArrayList<>();
        if (this.platformType.equals("CN")) {
            salesReportModel.setSalePoint("国内");
        } else if (this.platformType.equals("HK")){
            salesReportModel.setSalePoint("展厅");
        }else {
            salesReportModel.setSalePoint("新加坡");
        }
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (ShopOrderProductExModel model : list) {
            ShopOrderReportModel reportModel = new ShopOrderReportModel();
            reportModel.setOrderSn(model.getOrderSn());
            reportModel.setProductCode(model.getProductSn());
            reportModel.setProductName(model.getProductName());
            reportModel.setSalesVolume(model.getProductQuantity().intValue());
            reportModel.setProductPrice(model.getProductPrice());
            reportModel.setDiscountAmount(model.getPromotionAmount());
            reportModel.setTotalAmount(model.getRealAmount());
            reportModel.setPayType(PayTypeEnum.getName(model.getPayType()));
            if (StringUtils.isNotEmpty(model.getMemberPhone())) {
                reportModel.setMemberPhone(new StringBuffer(model.getMemberPhone()).replace(3, 7, "****").toString());
            }
//            reportModel.setMemberPhone(model.getMemberPhone());
            reportModel.setOrderTimeStr(DateFormatUtils.format(model.getPaymentTime(), "yyyy/MM/dd HH:mm:ss"));
            totalAmount = totalAmount.add(model.getRealAmount());
            shopOrderReportList.add(reportModel);
        }
        salesReportModel.setTotalAmount(totalAmount);
        salesReportModel.setShopOrderReportList(shopOrderReportList);
    }

    private List<ShopPayTypeReportModel> buildPayTypeName(List<ShopPayTypeReportModel> payTypeList) {
        if (payTypeList != null && payTypeList.size() > 0) {
            for (ShopPayTypeReportModel reportModel : payTypeList) {
                reportModel.setPayTypeName(PayTypeEnum.getName(reportModel.getPayType()));
            }
        }
        return payTypeList;
    }

    private List<ShopPayTypeReportModel> buildPayTypeNameDaily(List<ShopPayTypeReportModel> payTypeList) {
        BigDecimal rate = new BigDecimal("1.0315");
        if (payTypeList != null && payTypeList.size() > 0) {
            for (ShopPayTypeReportModel reportModel : payTypeList) {
                reportModel.setPayTypeName(PayTypeEnum.getName(reportModel.getPayType()));
                if (PayTypeEnum.CASH.getCode().equals(reportModel.getPayType())) {
                    reportModel.setMopPrice(reportModel.getMopPrice());
                    reportModel.setHkdPrice(reportModel.getHkdPrice());
                    reportModel.setTotalAmount(null);
                    reportModel.setPayTypeName("到店付款-现金/Mpay");
                } else if (PayTypeEnum.CHEQUE.getCode().equals(reportModel.getPayType())) {
                    reportModel.setMopPrice(reportModel.getMopPrice());
                    reportModel.setHkdPrice(reportModel.getHkdPrice());
                    reportModel.setTotalAmount(null);
                } else {
                    reportModel.setHkdPrice(null);
                    reportModel.setMopPrice(String.valueOf((reportModel.getTotalAmount().multiply(rate)).setScale(2, RoundingMode.HALF_DOWN)));
                }
            }
        }
        return payTypeList;
    }

    private Map<String, Object> buildSalesReportMap(ShopSalesReportModel salesReportModel) {
        Map<String, Object> map = new HashMap<>();
        if (salesReportModel.getShopOrderReportList().size() == 2
                || salesReportModel.getShopOrderReportList().size() == 5) {
            salesReportModel.getShopOrderReportList().add(new ShopOrderReportModel());
        }
        map.put("dateStr", salesReportModel.getSettlementDateStr());
        map.put("onlineTotalAmount", salesReportModel.getTotalOnlineSpend());
        map.put("onlineReturnAmount", salesReportModel.getTotalOnlineRefund());
        map.put("offTotalAmount", salesReportModel.getTotalOfflineSpend());
        map.put("offlineReturnAmount", salesReportModel.getTotalOfflineRefund());
        map.put("orderList", salesReportModel.getShopOrderReportList());
        map.put("onlinePayTypeList", salesReportModel.getOnlinePayTypeList());
        map.put("offlinePayTypeList", salesReportModel.getOfflinePayTypeList());
        return map;
    }

    private Map<String, Object> buildPointSalesReportMap(ShopSalesReportModel reportModel) {
        Map<String, Object> map = new HashMap<>();
        map.put("dailyStatementSn", reportModel.getDailyStatementSn());
        map.put("settlementDate", reportModel.getSettlementDateStr());
        map.put("salePoint", reportModel.getSalePoint());
        map.put("totalAmount", reportModel.getTotalAmount());
        map.put("orderList", reportModel.getShopOrderReportList());
        map.put("payTypeList", reportModel.getOfflinePayTypeList());
        return map;
    }

    @Override
    public boolean udpateIsPushWarehouse(Long id, Integer isPushWarehouse) {
        return baseMapper.updateIsPushWarehouse(id, isPushWarehouse) > 0;
    }

    @Override
    public List<ShopOrder> findBondedWarehouseOrderToPush() {
        return lambdaQuery()
                .isNotNull(ShopOrder::getSubOrderId)
                .isNotNull(ShopOrder::getChannelOrderNo)
                .and(wrapper -> wrapper.isNull(ShopOrder::getIsPushWarehouse)
                        .or()
                        .ne(ShopOrder::getIsPushWarehouse, ShopOrderIsPushWarehouse.SUCCESS.getCode()))
                .eq(ShopOrder::getWarehouseType, WarehouseTypeEnum.BONDED.getCode())
                .eq(ShopOrder::getApplyToCustomsState, ApplyToCustomsEnum.APPLY_TO_CUSTOMS_SUCCESS.getCode()).list();

    }

    @Override
    public List<ShopOrderProductExModel> getOfflineList(Integer type) {
        ShopSalesReportModel reportModel = new ShopSalesReportModel();
        reportModel.setSourceTypes(new Integer[]{SourceTypeEnum.OFFLINE.getCode()});
        setReportModel(reportModel, type);
        return baseMapper.getOfflineOrCashOrderList(reportModel);
    }

    @Override
    public List<ShopOrderProductExModel> getCashOrderList(Integer type) {
        ShopSalesReportModel reportModel = new ShopSalesReportModel();
        reportModel.setSourceTypes(new Integer[]{SourceTypeEnum.APP.getCode(), SourceTypeEnum.PC.getCode()});
        reportModel.setIsPayAtTheStore(IsPayAtTheStoreEnum.Y.getCode());
        setReportModel(reportModel, type);
        return baseMapper.getOfflineOrCashOrderList(reportModel);
    }

    @Override
    public List<ShopPayTypeReportModel> getOfflinePayTypeList(Integer type) {
        ShopSalesReportModel reportModel = new ShopSalesReportModel();
        reportModel.setSourceTypes(new Integer[]{SourceTypeEnum.OFFLINE.getCode()});
        setReportModel(reportModel, type);
        return baseMapper.getOfflineOrCashOrderPayTypeList(reportModel);
    }

    @Override
    public List<ShopPayTypeReportModel> getCashOrderPayTypeList(Integer type) {
        ShopSalesReportModel reportModel = new ShopSalesReportModel();
        reportModel.setSourceTypes(new Integer[]{SourceTypeEnum.APP.getCode(), SourceTypeEnum.PC.getCode()});
        reportModel.setIsPayAtTheStore(IsPayAtTheStoreEnum.Y.getCode());
        setReportModel(reportModel, type);
        return baseMapper.getOfflineOrCashOrderPayTypeList(reportModel);
    }

    @Override
    public Boolean updateShopOrderDeliveryById(List<ShopOrderDeliveryInfoModel> array, Long orderId) {
        ShopOrderDelivery shopOrderDelivery = shopOrderDeliveryService.getById(orderId);
        if (!DeliveryEnums.SHIPPED.getCode().equals(shopOrderDelivery.getDeliveryStatus())) {
            this.update(new UpdateWrapper<ShopOrder>().set("delivery_time", new Date()).eq("id", shopOrderDelivery.getOrderId()));
        }
        JSONArray jsonArr = new JSONArray();
        if (array != null && array.size() > 0) {

            for (ShopOrderDeliveryInfoModel shopOrderDeliveryInfoModel : array) {
                JSONObject jsonObject = new JSONObject();
                jsonObject.put("id", shopOrderDeliveryInfoModel.getId());
                jsonObject.put("deliverySn", shopOrderDeliveryInfoModel.getDeliverySn());
                if (shopOrderDeliveryInfoModel.getPic() != null) {
                    jsonObject.put("pic", shopOrderDeliveryInfoModel.getPic());
                }
                jsonArr.add(jsonObject);
            }
        }
        shopOrderDelivery.setWaybillNumber(jsonArr.toString());
        shopOrderDelivery.setDeliveryStatus(DeliveryEnums.SHIPPED.getCode());
        return shopOrderDeliveryService.updateById(shopOrderDelivery);
    }

    @Override
    public Map<String, Object> getOrderAmountTotal(String beginTime, String endTime, List<Integer> statusList) {
        return baseMapper.getOrderAmountTotal(beginTime, endTime, statusList);
    }


    private void setReportModel(ShopSalesReportModel reportModel, Integer type) {
        int offset = Integer.parseInt(sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.TIME_OFFSET));
        if (type == 0) {
            offset = 0;
        }
        Date now = DateUtils.addDays(new Date(), offset);
        reportModel.setTimeLimitBeginTime(DateUtils.truncate(now, Calendar.DATE));
        reportModel.setTimeLimitEndTime(DateUtils.ceiling(DateUtils.addMinutes(now, 1), Calendar.DATE));

    }

    @Override
    public List<ShopOrder> getOrderByMemberId(Long memberId, Integer status, Integer warehouseType) {
        LambdaQueryWrapper<ShopOrder> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ShopOrder::getMemberId, memberId);
        queryWrapper.eq(ShopOrder::getStatus, status);
        queryWrapper.eq(ShopOrder::getWarehouseType, warehouseType);
        return this.list(queryWrapper);
    }
}
