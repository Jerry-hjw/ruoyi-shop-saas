package com.ruoyi.erp.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.DeleteStatus;
import com.ruoyi.erp.common.enums.*;
import com.ruoyi.erp.form.ErpRfidForm;
import com.ruoyi.erp.form.ErpStockInForm;
import com.ruoyi.erp.mapper.ErpInventoryWarehouseTypeMapper;
import com.ruoyi.erp.mapper.ErpShopProductMapper;
import com.ruoyi.erp.mapper.ErpStockInMapper;
import com.ruoyi.erp.mapper.ErpStockOutMapper;
import com.ruoyi.erp.service.*;
import com.ruoyi.erp.util.ErpCommonUtil;
import com.ruoyi.framework.web.service.TokenService;
import com.ruoyi.model.ProductRfidModel;
import com.ruoyi.model.StockInDetailModel;
import com.ruoyi.model.StockInModel;
import com.ruoyi.model.StockInPosModel;
import com.ruoyi.model.domain.*;
import com.ruoyi.system.service.ISysUserService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

/*
 * 进仓Service业务层处理
 *
 * @author ruoyi
 * @date 2021-04-09
 */
@Service
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class ErpStockInServiceImpl extends ServiceImpl<ErpStockInMapper, ErpStockIn> implements IErpStockInService {

    private static final Logger log = LoggerFactory.getLogger(ErpStockInServiceImpl.class);
    private final IErpStockInDetailService iErpStockInDetailService;
    private final TokenService tokenService;
    private final IErpInventoryService iErpInventoryService;
    private final IErpInventoryWarehouseTypeService iErpInventoryWarehouseTypeService;
    private final ErpInventoryWarehouseTypeMapper erpInventoryWarehouseTypeMapper;
    private final ErpShopProductMapper productMapper;
    private final ErpStockOutMapper stockOutMapper;
    private final IErpWarehouseProductsService erpWarehouseProductsService;
    private final IErpWarehouseService warehouseSevice;
    private final IErpStockInDetailRfidService erpStockInDetailRfidService;
    private final IErpSupplierService erpSupplierService;
    private final ISysUserService sysUserService;
    private final IErpWarehouseSubService warehouseSubService;
    private final IErpPurchaseOrderDeliveryDetailService erpPurchaseOrderDeliveryDetailService;
    private final IErpPurchaseOrderDeliveryService erpPurchaseOrderDeliveryService;
    private final IErpPurchaseOrderDetailService erpPurchaseOrderDetailService;
    private final IErpPurchaseOrderService purchaseOrderService;
    private final IErpPlatformService erpPlatformService;
    @Value("${common.platformCurrency:HKD}")
    protected String platformCurrency;
    @Override
    public void addStockIn(StockInModel stockInModel, HttpServletRequest request) {


        //1、序列化进货单详细内容
        List<StockInDetailModel> stockInDetailModelList = JSON.parseObject(stockInModel.getStockInDetails(), new TypeReference<List<StockInDetailModel>>() {
        });

        stockInModel.setInTime(new Date());
        //保存进货单和进货单详情
        addStockInAndStockInDetail(stockInModel, stockInDetailModelList, request);


    }


    @Override
    public void updateByStockIn(StockInModel stockInModel, HttpServletRequest request) throws Exception {
        log.info("update stockIn : " + stockInModel.toString());


        if (stockInModel.getStatus() == null) {
            stockInModel.setStatus(StockInStatusEnum.CAREATED.getCode());
        }

        //修改进仓信息
        ErpStockIn erpStockIn = getById(stockInModel.getStockInId());
        if (stockInModel.getStatus() != StockInStatusEnum.CAREATED.getCode()) {
            throw new Exception("此进仓单不是可修改状态。");
        }

        erpStockIn.setSupplierId(stockInModel.getSupplierId());
        erpStockIn.setRemark(stockInModel.getRemark());
        erpStockIn.setInType(stockInModel.getInType());
        erpStockIn.setInTime(new Date());
        erpStockIn.setTitle(stockInModel.getTitle());
        if (erpStockIn.getRemark().trim().equalsIgnoreCase("NULL")) {
            erpStockIn.setRemark(null);
        }

        List<StockInDetailModel> stockInDetailModelList = stockInModel.getStockInDetailList();

        //获取用户信息
        LoginUser loginUser = this.tokenService.getLoginUser(request);
        erpStockIn.setCreator(loginUser.getUser().getId());
        updateById(erpStockIn);
        long stockInId = stockInModel.getStockInId();
        iErpStockInDetailService.deleteByStockInId(stockInId);

        //保存进仓详细
        ErpStockInDetail erpStockInDetail;
        for (StockInDetailModel stockInDetailModel : stockInDetailModelList) {
            if (stockInDetailModel != null && stockInDetailModel.getProductId() != null && stockInDetailModel.getInNumber() > 0) {
                erpStockInDetail = new ErpStockInDetail();
                BeanUtils.copyProperties(stockInDetailModel, erpStockInDetail);
                erpStockInDetail.setSkuStockId(stockInDetailModel.getSkuStockId());
                erpStockInDetail.setStockInId(erpStockIn.getId());
                iErpStockInDetailService.save(erpStockInDetail);
            }
        }
        log.info("update stockIn success ");
    }


    @Override
    public synchronized void addStorage(StockInModel stockInModel, HttpServletRequest request) throws Exception {
        log.info("begin to approve stockIn :" + stockInModel.getStockInId());
        //查询出入仓表和明细表的记录
        ErpStockIn erpStockIn = getById(stockInModel.getStockInId());
        if (erpStockIn.getStatus() != 0) {
            log.info("erpStockIn id " + erpStockIn.getId() + " status is " + erpStockIn.getStatus() + ", can not approve.");
            throw new Exception("此进仓单已被审批或拒绝。");
        }

        List<StockInDetailModel> detailList = iErpStockInDetailService.getDetailInfoByStockInId(erpStockIn.getId());

        Map<Long, String> productSnMap = new HashMap<>();
        if (!detailList.isEmpty()) {
            for (StockInDetailModel erpStockInDetail : detailList) {
                productSnMap.put(erpStockInDetail.getProductId(), erpStockInDetail.getProductSn());
                if (erpStockInDetail.getProductDelFlag() == DeleteStatus.DELETED.getCode().intValue()) {
                    throw new Exception("此商品已被删除，请核对: " + erpStockInDetail.getProductName());
                }
            }
        }

        LoginUser loginUser = this.tokenService.getLoginUser(request);
        erpStockIn.setApprover(loginUser.getUser().getId());
        erpStockIn.setApproveTime(new Date());
        erpStockIn.setStatus(1);//允许入库

        log.info("approve stockin time : " + erpStockIn.getId() + "   " + erpStockIn.getApproveTime());

        updateById(erpStockIn);

        log.info("generate RFID reocrd begin........ ");
        if (erpStockIn.getInType() == StockInTypeEnum.PURCHASE.getCode()) {
            updatePurchaseDeliveryOrderDetail(erpStockIn, detailList, 1);
        }
        generateRFIDRecord(erpStockIn, detailList, productSnMap);

    }



    private synchronized void generateRFIDRecord(ErpStockIn stockIn, List<StockInDetailModel> detailList, Map<Long, String> productSnMap) {

        int inType = stockIn.getInType();
        if (inType == StockInTypeEnum.PURCHASE.getCode()
                || inType == StockInTypeEnum.DISASSEMBLE.getCode()) {
            /*
			  采购进仓
			 */
            updatePurcharseStockInRfid(stockIn, detailList, productSnMap);
        } else if (inType == StockInTypeEnum.SELF_WITHDRAWAL.getCode()) {
            /*
             * 自提退仓
             */
            updateSelfWithdrawalStockInRfid(stockIn, detailList);

        } else if (inType == StockInTypeEnum.RETURN.getCode()
                || inType == StockInTypeEnum.OFFLINE_SALES_REFUND.getCode()) {
            /*
             * 退货进仓
             */
            updateReturnStockInRfid(stockIn, detailList);
        } else if (inType == StockInTypeEnum.INNER_SALE.getCode()) {
            /*
             * 内部销售进仓
             */
            updateInnerSaleStockInRfid(stockIn, detailList);
        }
    }

    /*
     * 采购进仓，更新RFID记录
     * @param stockIn
     * @param detailList
     * @param productSnMap
     * @return
     */
    private void updatePurcharseStockInRfid(ErpStockIn stockIn, List<StockInDetailModel> detailList, Map<Long, String> productSnMap) {

        /*
         * 更新被组装单品的RFID记录
         */
        Date now = new Date();
        ErpWarehouseProducts warehouseProduct;
        List<ErpStockInDetailRfid> detailRfidList = new ArrayList<>();
        int beginIndex;
        for (StockInDetailModel detail : detailList) {
            QueryWrapper<ErpWarehouseProducts> qw = new QueryWrapper<>();
            qw.eq("product_id", detail.getProductId())
                    .orderByDesc("id")
                    .last("limit 1");
            ErpWarehouseProducts oneWarehouseProducts = this.erpWarehouseProductsService.getOne(qw);
            beginIndex = oneWarehouseProducts == null ? 1 : Integer.parseInt(oneWarehouseProducts.getProductCode().substring(oneWarehouseProducts.getProductCode().length() - 5)) + 1;
            for (int i = 0; i < detail.getInNumber(); i++) {
                warehouseProduct = new ErpWarehouseProducts();
                warehouseProduct.setStockInId(stockIn.getId());
                warehouseProduct.setWarehouseId(stockIn.getWarehouseId());
                warehouseProduct.setProductId(detail.getProductId());
                warehouseProduct.setSkuStockId(detail.getSkuStockId());
                warehouseProduct.setUnitId(detail.getUnitId());
                warehouseProduct.setRfid(null);
                warehouseProduct.setCreateTime(now);
                warehouseProduct.setUpdateTime(now);
                warehouseProduct.setSupplierType(0);
                warehouseProduct.setSupplierId(stockIn.getSupplierId());
                warehouseProduct.setInPrice(detail.getPrice());
                warehouseProduct.setInCurrency(platformCurrency);
                warehouseProduct.setCostPriceCurrency(platformCurrency);
                warehouseProduct.setIsAssembled(WarehouseProductsIsAssembledEnum.NO.getCode());
                warehouseProduct.setStatus(WarehouseProductsStatusEnum.NOT_IN.getCode());
                warehouseProduct.setSalesTime(null);
                warehouseProduct.setLiquidationStatus(WarehouseProductsLiquidationStatusEnum.PENDING.getCode());
                warehouseProduct.setWarehouseProductType(WarehouseProductTypeEnum.COMMON.getCode());
                warehouseProduct.setSkuDesc(ErpCommonUtil.getSpecStringBySpData(detail.getSpData()));
                warehouseProduct.setProductCode(createRfid(productSnMap.get(detail.getProductId()), detail.getSkuStockId(), beginIndex + i));
                while (erpWarehouseProductsService.list(new QueryWrapper<ErpWarehouseProducts>().eq("product_code", warehouseProduct.getProductCode())).size() != 0) {
                    beginIndex++;
                    warehouseProduct.setProductCode(createRfid(productSnMap.get(detail.getProductId()), detail.getSkuStockId(), beginIndex + i));
                }
                warehouseProduct.setPrintStatus(RfidPrintStatusEnum.NO_PRINTED.getCode());//未打印
                warehouseProduct.setWarehouseSubId(stockIn.getWarehouseSubId());

                erpWarehouseProductsService.save(warehouseProduct);
                detailRfidList.add(new ErpStockInDetailRfid(detail.getId(), warehouseProduct.getId()));
            }
        }

        log.info("save ErpStockInDetailRfid record...");

        erpStockInDetailRfidService.saveBatch(detailRfidList, 100);
    }

    /*
     *  自提退仓RFID记录处理，关联进仓单明细
     * @param stockIn
     * @param detailList
     * @return
     */
    public void updateSelfWithdrawalStockInRfid(ErpStockIn stockIn, List<StockInDetailModel> detailList) {

        List<ErpWarehouseProducts> rfidRecordList = this.erpWarehouseProductsService.getListBySelfWithdrawalStockInId(stockIn.getId());

        /*
         * 保存RFID记录与进仓单明细的关联
         */
        log.info("save SelfWithdrawal ErpStockInDetailRfid record...");
        List<ErpStockInDetailRfid> detailRfidList = new ArrayList<>();
        for (ErpStockInDetail detail : detailList) {
            for (ErpWarehouseProducts warehouseProducts : rfidRecordList) {
                if (detail.getProductId().compareTo(warehouseProducts.getProductId()) == 0
                        && Objects.equals(detail.getSkuStockId(), warehouseProducts.getSkuStockId())) {
                    detailRfidList.add(new ErpStockInDetailRfid(detail.getId(), warehouseProducts.getRfid(), warehouseProducts.getId()));
                }
            }
        }

        erpStockInDetailRfidService.saveBatch(detailRfidList, 100);
    }

    /*
     *  退货进仓RFID记录处理，关联进仓单明细
     * @param stockIn
     * @param detailList
     * @return
     */
    public void updateReturnStockInRfid(ErpStockIn stockIn, List<StockInDetailModel> detailList) {

        List<ErpWarehouseProducts> rfidRecordList = this.erpWarehouseProductsService.getListByReturnStockInId(stockIn.getId());

        /*
         * 保存RFID记录与进仓单明细的关联
         */
        log.info("save RETURN ErpStockInDetailRfid record...");
        List<ErpStockInDetailRfid> detailRfidList = new ArrayList<>();
        for (ErpStockInDetail detail : detailList) {
            for (ErpWarehouseProducts warehouseProducts : rfidRecordList) {
                if (detail.getProductId().compareTo(warehouseProducts.getProductId()) == 0
                        && Objects.equals(detail.getSkuStockId(), warehouseProducts.getSkuStockId())) {
                    if (checkRfidExistInList(detailRfidList, warehouseProducts.getRfid())) {
                        continue;
                    }
                    if (WarehouseProductsStatusEnum.OUT.getCode().equals(warehouseProducts.getStatus())) {
                        detailRfidList.add(new ErpStockInDetailRfid(detail.getId(), warehouseProducts.getRfid(), warehouseProducts.getId()));
                    }

                }
            }
        }

        erpStockInDetailRfidService.saveBatch(detailRfidList, 100);
    }

    private boolean checkRfidExistInList(List<ErpStockInDetailRfid> detailRfidList, String rfid) {
        for (ErpStockInDetailRfid detailRfid : detailRfidList) {
            if (detailRfid.getRfid().equals(rfid)) {
                return true;
            }
        }
        return false;
    }


    /*
     *  内部销售进仓RFID记录处理，关联进仓单明细
     * @param stockIn
     * @param detailList
     * @return
     */
    public void updateInnerSaleStockInRfid(ErpStockIn stockIn, List<StockInDetailModel> detailList) {

        List<ErpWarehouseProducts> rfidRecordList = this.erpWarehouseProductsService.list(new LambdaQueryWrapper<ErpWarehouseProducts>()
                .eq(ErpWarehouseProducts::getStockInId, stockIn.getId())
                .eq(ErpWarehouseProducts::getWarehouseId, stockIn.getWarehouseId()));

        /*
         * 保存RFID记录与进仓单明细的关联
         */
        log.info("save INNER_SALE ErpStockInDetailRfid record...");
        List<ErpStockInDetailRfid> detailRfidList = new ArrayList<>();
        for (ErpWarehouseProducts warehouseProduct : rfidRecordList) {
            for (ErpStockInDetail detail : detailList) {
                if (detail.getProductId().equals(warehouseProduct.getProductId()) &&
                        Objects.equals(detail.getSkuStockId(), warehouseProduct.getSkuStockId())) {
                    warehouseProduct.setWarehouseSubId(stockIn.getWarehouseSubId());
                    warehouseProduct.setSupplierId(stockIn.getSupplierId());
                    warehouseProduct.setInPrice(detail.getPrice());
                    detailRfidList.add(new ErpStockInDetailRfid(detail.getId(), warehouseProduct.getRfid(), warehouseProduct.getId()));
                    break;
                }
            }
        }
        erpWarehouseProductsService.updateBatchById(rfidRecordList);
        erpStockInDetailRfidService.saveBatch(detailRfidList, 100);
    }


    private String createRfid(String productSn, Long skuStockId, int index) {
        String str;
        if (skuStockId == null) {
            str = String.format("%05d", index);
        } else {
            str = skuStockId + String.format("%05d", index);

        }
        return productSn + str;
    }

    public static void main(String[] args) {
        BigDecimal a = BigDecimal.valueOf(100);
        BigDecimal b = BigDecimal.valueOf(10.3333);
        BigDecimal unitCost = a.multiply(b).setScale(2, RoundingMode.HALF_UP);
        System.out.println(unitCost);
    }



    //保存进货单信息
    public void addStockInAndStockInDetail(StockInModel stockInModel, List<StockInDetailModel> stockInDetailModelList, HttpServletRequest request) {

        if (StockInTypeEnum.RETURN.getCode() == stockInModel.getInType()) {
            //线上销售退货进仓
            LambdaQueryWrapper<ErpStockOut> lqw = new LambdaQueryWrapper<>();
            lqw.select(ErpStockOut::getOrderDeliveryId);
            lqw.eq(ErpStockOut::getDeliveryOutBillNumber, stockInModel.getDnid())
                    .ne(ErpStockOut::getStockOutType, StockOutStatusEnum.COMPLETED.getCode())
                    .ne(ErpStockOut::getStockOutType, StockOutStatusEnum.CANCELLED.getCode());

            if (!CollectionUtils.isEmpty(stockOutMapper.selectList(lqw))) {
                throw new RuntimeException("退货单对应的订单[" + stockInModel.getDnid() + "]有未完成的出仓单，不能进行退货进仓。");
            }
        }

        if (stockInModel.getStatus() == null) {
            stockInModel.setStatus(0);
        }
        //保存进仓信息
        ErpStockIn erpStockIn = new ErpStockIn();
        erpStockIn.setTitle(stockInModel.getTitle());
        erpStockIn.setWarehouseId(stockInModel.getWarehouseID());
        erpStockIn.setWarehouseSubId(stockInModel.getWarehouseSubId());
        erpStockIn.setStatus(stockInModel.getStatus());
        erpStockIn.setRejectReason(stockInModel.getRejectReason());
        erpStockIn.setRemark(stockInModel.getRemark());
        erpStockIn.setInType(stockInModel.getInType());
        erpStockIn.setInTime(stockInModel.getInTime());
        erpStockIn.setDeliveryInBillNumber(stockInModel.getDnid());
        erpStockIn.setSupplierId(stockInModel.getSupplierId());

        Map<String, Object> queryMap = new HashMap<>();
        queryMap.put("delivery_in_bill_number", erpStockIn.getDeliveryInBillNumber());
        List<ErpStockIn> tempList = listByMap(queryMap);
        if (erpStockIn.getInType() == StockInTypeEnum.SELF_WITHDRAWAL.getCode()
                && !CollectionUtils.isEmpty(tempList)) {
            for (ErpStockIn in : tempList) {
                if (in.getStatus() == 0 || in.getStatus() == 1) {
                    throw new RuntimeException("此提货单编号(" + erpStockIn.getDeliveryInBillNumber() + ")己存在对应的入仓单(入仓单编号：" + in.getId() + ")");
                }
            }
        }

        //获取用户信息
        LoginUser loginUser = this.tokenService.getLoginUser(request);
        erpStockIn.setCreator(loginUser.getUser().getId());
        save(erpStockIn);

        //保存进仓详细
        for (StockInDetailModel stockInDetailModel : stockInDetailModelList) {
            if (stockInDetailModel != null && stockInDetailModel.getProductId() != null) {
                ErpStockInDetail erpStockInDetail = new ErpStockInDetail();
                BeanUtils.copyProperties(stockInDetailModel, erpStockInDetail);
                erpStockInDetail.setSkuStockId(stockInDetailModel.getSkuStockId());
                erpStockInDetail.setStockInId(erpStockIn.getId());
                iErpStockInDetailService.save(erpStockInDetail);
            }
        }

    }

    @Override
    public TableDataInfo selectList(ErpStockInForm queryForm) {

        if (queryForm.getPageSize() != null && queryForm.getCurrentPage() != null) {
            PageHelper.startPage(queryForm.getCurrentPage(), queryForm.getPageSize());
        } else {
            PageHelper.startPage(0, 10);
        }
        TableDataInfo rspData = new TableDataInfo();
        List<StockInPosModel> list = baseMapper.selectListForPos(queryForm.getInType(), queryForm.getInTypeList(),
                queryForm.getStockInId(), queryForm.getStatus(),
                queryForm.getStockInDateBegin(), queryForm.getStockInDateEnd(),
                queryForm.getWarehouseId(), queryForm.getWarehouseSubId());
        rspData.setRows(list);
        rspData.setTotal(new PageInfo<>(list).getTotal());
        return rspData;
    }


    @Override
    public List<ProductRfidModel> getRfidList(ErpRfidForm rfidForm) {

        return erpWarehouseProductsService.selectListForStockIn(rfidForm);
    }

    @Override
    public int getPrintCount(ErpRfidForm rfidForm) {
        return erpWarehouseProductsService.getPrintCount(rfidForm);
    }

    @Override
    public Map<String, Object> getReportMap(Long id) {
        Map<String, Object> reportMap = new HashMap<>();
        ErpStockIn stockIn = super.getById(id);
        if (stockIn != null) {
            ErpWarehouse warehouse = warehouseSevice.getById(stockIn.getWarehouseId());
            if (warehouse != null) {
                reportMap.put("warehouse", warehouse.getName());
            }
            reportMap.put("inType", StockInTypeEnum.convert(stockIn.getInType()).getInfo());
            ErpSupplier supplier = erpSupplierService.getById(stockIn.getSupplierId());
            if (supplier != null) {
                reportMap.put("supplier", supplier.getName());
            }
            reportMap.put("stockInSn", stockIn.getDeliveryInBillNumber());
            reportMap.put("title", stockIn.getTitle());
            ErpWarehouseSub subWarehouse = warehouseSubService.getById(stockIn.getWarehouseSubId());
            if (subWarehouse != null) {
                reportMap.put("subWarehouse", subWarehouse.getName());
            }

            SysUser user = sysUserService.selectUserById(stockIn.getCreator());
            if (user != null) {
                reportMap.put("creator", user.getUserName());
            }
            SysUser sysUser = sysUserService.selectUserById(stockIn.getApprover());
            if (sysUser != null) {
                reportMap.put("approveTime", DateFormatUtils.format(stockIn.getApproveTime(), "yyyy-MM-dd HH:mm:ss"));
                reportMap.put("approve", sysUser.getUserName());
            }
            reportMap.put("remark", stockIn.getRemark());
            List<StockInDetailModel> detailModelList = iErpStockInDetailService.getDetailInfoByStockInId(id);
            detailModelList.forEach(stockInDetailModel -> {
                stockInDetailModel.setSpData(ErpCommonUtil.getSpecStringBySpData(stockInDetailModel.getSpData()));
                stockInDetailModel.setPrintCount(iErpStockInDetailService.getWarehouseProductCount(stockInDetailModel.getId(), RfidPrintStatusEnum.PRINTING_SUCCEEDED.getCode()));
                stockInDetailModel.setNotPrintCount(stockInDetailModel.getInNumber() - stockInDetailModel.getPrintCount());
            });
            reportMap.put("orderList", detailModelList);
        }
        return reportMap;
    }


    public void updatePurchaseDeliveryOrderDetail(ErpStockIn erpStockIn, List<StockInDetailModel> detailList, int updateType) {
        long purchaseDeliveryOrderId = Long.parseLong(erpStockIn.getDeliveryInBillNumber());

        LambdaQueryWrapper<ErpPurchaseOrderDeliveryDetail> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ErpPurchaseOrderDeliveryDetail::getPurchaseOrderDeliveryId, purchaseDeliveryOrderId);
        List<ErpPurchaseOrderDeliveryDetail> purchaseDeliveryOrderDetails = erpPurchaseOrderDeliveryDetailService.list(lqw);
        LambdaQueryWrapper<ErpPurchaseOrderDelivery> lqw1 = new LambdaQueryWrapper<>();
        lqw1.eq(ErpPurchaseOrderDelivery::getId, purchaseDeliveryOrderId);
        ErpPurchaseOrderDelivery purchaseDeliveryOrder = erpPurchaseOrderDeliveryService.getOne(lqw1);
        ErpPurchaseOrder purchaseOrder = purchaseOrderService.getById(purchaseDeliveryOrder.getPurchaseOrderId());
        if (purchaseOrder == null) {
            throw new RuntimeException("该采购单：" + purchaseDeliveryOrder.getPurchaseOrderId() + "不存在");
        }
        ErpInventory inventory;
        long warehouseID = erpPlatformService.getDefaultWarehouseID(purchaseOrder.getWarehouseType());
        List<ErpPurchaseOrderDetail> purchaseOrderDetailList = erpPurchaseOrderDetailService.getPurchaseDetail(purchaseDeliveryOrder.getPurchaseOrderId());
        List<ErpPurchaseOrderDeliveryDetail> purchaseOrderDetailsUpdateList = new ArrayList<>();
        ErpPurchaseOrderDeliveryDetail purchaseOrderDeliveryDetailItem;
        for (StockInDetailModel stockInDetail : detailList) {
            if (stockInDetail.getInNumber() != 0) {
                purchaseOrderDeliveryDetailItem = null;
                for (ErpPurchaseOrderDeliveryDetail detail : purchaseDeliveryOrderDetails) {
                    if (Objects.equals(stockInDetail.getProductId(), detail.getProductId()) &&
                            Objects.equals(stockInDetail.getSkuStockId(), detail.getSkuStockId())) {
                        purchaseOrderDeliveryDetailItem = detail;
                        break;
                    }
                }
                if (purchaseOrderDeliveryDetailItem == null) {
                    throw new RuntimeException("该采购送货单商品不存在");
                }
                if (updateType == 1) {
                    if (purchaseOrderDeliveryDetailItem.getDeliveryQty() < stockInDetail.getInNumber() + purchaseOrderDeliveryDetailItem.getInStockQuantity()) {
                        throw new RuntimeException("该采购送货单商品：" + stockInDetail.getProductId() + "本次进仓数量大于送货数量");
                    }
                    purchaseOrderDeliveryDetailItem.setInStockQuantity(purchaseOrderDeliveryDetailItem.getInStockQuantity() + stockInDetail.getInNumber());

                    ErpPurchaseOrderDetail result = getPurchaseOrderDetail(purchaseOrderDetailList, purchaseOrderDeliveryDetailItem);
                    if (result != null) {
                        BigDecimal unitCost = result.getPurchasePrice().multiply(purchaseDeliveryOrder.getExchangeRate()).setScale(2, RoundingMode.HALF_UP);
                        unitCost = result.getTariffAmount().add(unitCost);
                        stockInDetail.setPrice(unitCost);
                        iErpStockInDetailService.updateById(stockInDetail);
                    }
                } else {
                    if (purchaseOrderDeliveryDetailItem.getInStockQuantity() - stockInDetail.getInNumber() < 0) {
                        throw new RuntimeException("该采购送货单商品：" + stockInDetail.getProductId() + "已进仓数量不能小于0");
                    }
                    purchaseOrderDeliveryDetailItem.setInStockQuantity(purchaseOrderDeliveryDetailItem.getInStockQuantity() - stockInDetail.getInNumber());
                }

                inventory = getInventory(warehouseID, stockInDetail.getProductId(), stockInDetail.getSkuStockId());
                if (inventory == null) {
                    throw new RuntimeException("系统错误，产品编号：" + stockInDetail.getProductId() + "找不到对应的库存记录");
                }
                if (updateType == 1) {
                    inventory.setDeliveryQuantity(inventory.getDeliveryQuantity() - stockInDetail.getInNumber());
                } else {
                    inventory.setDeliveryQuantity(inventory.getDeliveryQuantity() + stockInDetail.getInNumber());
                }
                iErpInventoryService.updateById(inventory);
                purchaseOrderDetailsUpdateList.add(purchaseOrderDeliveryDetailItem);
            }
        }
        erpPurchaseOrderDeliveryDetailService.updateBatchById(purchaseOrderDetailsUpdateList);
    }

    private ErpInventory getInventory(Long warehouseId, Long productId, Long skuStockId) {
        LambdaQueryWrapper<ErpInventory> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ErpInventory::getWarehouseId, warehouseId);
        lqw.eq(ErpInventory::getProductId, productId);
        if (skuStockId != null) {
            lqw.eq(ErpInventory::getSkuStockId, skuStockId);
        }
        return this.iErpInventoryService.getOne(lqw);
    }

    public static ErpPurchaseOrderDetail getPurchaseOrderDetail(List<ErpPurchaseOrderDetail> purchaseOrderDetailList,
                                                                ErpPurchaseOrderDeliveryDetail purchaseOrderDeliveryDetailItem) {
        ErpPurchaseOrderDetail result = null;
        for (ErpPurchaseOrderDetail erpPurchaseOrderDetail : purchaseOrderDetailList) {
            if (erpPurchaseOrderDetail.getProductId().equals(purchaseOrderDeliveryDetailItem.getProductId()) &&
                    Objects.equals(erpPurchaseOrderDetail.getSkuStockId(), purchaseOrderDeliveryDetailItem.getSkuStockId())) {
                result = erpPurchaseOrderDetail;
                break;
            }
        }
        return result;
    }

}
