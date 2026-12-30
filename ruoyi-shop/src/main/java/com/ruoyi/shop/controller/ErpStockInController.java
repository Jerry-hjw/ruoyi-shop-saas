package com.ruoyi.shop.controller;

import cn.afterturn.easypoi.excel.entity.TemplateExportParams;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.core.redis.CacheUtil;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.excel.ExportExcelForTemplateUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.erp.common.constant.CacheKeyConstant;
import com.ruoyi.erp.common.enums.ErpB2BOrderStockInStatusEnum;
import com.ruoyi.erp.common.enums.RfidPrintStatusEnum;
import com.ruoyi.erp.common.enums.StockInStatusEnum;
import com.ruoyi.erp.common.enums.StockInTypeEnum;
import com.ruoyi.model.domain.ErpB2bPurchaseOrder;
import com.ruoyi.model.domain.ErpStockIn;
import com.ruoyi.model.domain.ErpWarehouse;
import com.ruoyi.model.domain.ErpWarehouseProducts;
import com.ruoyi.erp.form.ErpRfidForm;
import com.ruoyi.model.ErpPurchaseOrderDeliveryDetailModel;
import com.ruoyi.model.StockInDetailModel;
import com.ruoyi.model.StockInModel;
import com.ruoyi.erp.service.*;
import com.ruoyi.framework.web.service.TokenService;
import com.ruoyi.shop.common.enums.WarehouseTypeEnum;
import com.ruoyi.shop.handler.StockInHandler;
import com.ruoyi.shop.service.IShopProductService;
import com.ruoyi.shop.tools.ErpStockInApiTools;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.*;

/**
 * 入库Controller
 *
 * @author ruoyi
 * @date 2021-04-09
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/erp/in" )
public class ErpStockInController extends BaseController {

    private final IErpStockInService iErpStockInService;
    private final IErpStockInDetailService iErpStockInDetailService;
    private final IErpWarehouseService erpWarehouseService;
    private final TokenService tokenService;
    private final IShopProductService shopProductService;
    private final IErpWarehouseProductsService erpWarehouseProductsService;
    private final IErpPurchaseOrderDeliveryDetailService erpPurchaseOrderDeliveryDetailService;
    private final StockInHandler stockInHandler;
    private final ErpStockInApiTools erpStockInApiTools;
    private final IErpB2bPurchaseOrderService erpB2bPurchaseOrderService;
    /**
     * 查询入库列表
     */
    @PreAuthorize("@ss.hasPermi('erp:in:list')")
    @GetMapping("/list")
    public TableDataInfo list(ErpStockIn erpStockIn,Date inBeginTime,Date inEndTime ,Date approverBeginTime,Date approverEndTime)
    {

        startPage();
        LambdaQueryWrapper<ErpStockIn> lqw = new LambdaQueryWrapper<>();
        if (erpStockIn.getId() !=null){
            lqw.eq(ErpStockIn::getId,erpStockIn.getId());
        }
        if (erpStockIn.getWarehouseId() !=null){
            lqw.eq(ErpStockIn::getWarehouseId,erpStockIn.getWarehouseId());
        }
        if (erpStockIn.getWarehouseSubId() !=null){
            lqw.eq(ErpStockIn::getWarehouseSubId,erpStockIn.getWarehouseSubId());
        }
        if (erpStockIn.getTitle() != null){
            lqw.like(ErpStockIn::getTitle,erpStockIn.getTitle());
        }
        if (erpStockIn.getInType() != null){
            lqw.like(ErpStockIn::getInType,erpStockIn.getInType());
        }
        if (StringUtils.isNotBlank(erpStockIn.getDeliveryInBillNumber()) ){
            lqw.like(ErpStockIn::getDeliveryInBillNumber,erpStockIn.getDeliveryInBillNumber());
        }
        if (erpStockIn.getType() != null) {
            lqw.in(ErpStockIn::getStatus, Arrays.asList(StockInStatusEnum.CAREATED.getCode(),
                    StockInStatusEnum.APPROVED.getCode()));
        }else {
            if (erpStockIn.getStatus() != null){
                lqw.eq(ErpStockIn::getStatus,erpStockIn.getStatus());
            }
        }
        if (inBeginTime != null){
            lqw.ge(ErpStockIn::getInTime ,DateUtils.truncate(inBeginTime,Calendar.DATE));
        }
        if (inEndTime != null){
            lqw.lt(ErpStockIn::getInTime , DateUtils.ceiling(inEndTime, Calendar.DATE));
        }
        if (approverBeginTime != null){
            lqw.ge(ErpStockIn::getApproveTime ,DateUtils.truncate(approverBeginTime,Calendar.DATE));
        }
        if (approverEndTime != null){
            lqw.lt(ErpStockIn::getApproveTime , DateUtils.ceiling(approverEndTime, Calendar.DATE));
        }
        if (erpStockIn.getSupplierId() != null){
            lqw.eq(ErpStockIn::getSupplierId, erpStockIn.getSupplierId());
        }

        lqw.orderByDesc(ErpStockIn::getId);
        List<ErpStockIn> list = iErpStockInService.list(lqw);
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('erp:in:add')" )
    @PostMapping
    public AjaxResult add(@RequestBody StockInModel stockInModel, HttpServletRequest request){
        try {
            CacheUtil.getLock(CacheKeyConstant.STOCK_LOCK);
            LoginUser loginUser = tokenService.getLoginUser(request);
            stockInModel.setCreator(loginUser.getUser().getId());
            shopProductService.createStockIn(stockInModel);
        }catch (RuntimeException e) {
            logger.info(e.getMessage(), e);
            throw new RuntimeException(e.getMessage());
        } catch (Exception e) {
            logger.info(e.getMessage(), e);
            throw new RuntimeException("系统错误，创建进仓单失败。");
        } finally {
            CacheUtil.unlock(CacheKeyConstant.STOCK_LOCK);
        }
        if (stockInModel.getInType() == StockInTypeEnum.INNER_SALE.getCode()) {
            ErpB2bPurchaseOrder b2bPurchaseOrder = erpB2bPurchaseOrderService.getById(stockInModel.getDnid());
            erpStockInApiTools.handleUpdateB2bStockInStatus(b2bPurchaseOrder.getFromPlatformId(), Long.valueOf(b2bPurchaseOrder.getPurchaseOrderSn()), ErpB2BOrderStockInStatusEnum.STOCK_IN_YES.getCode());
        }
        return AjaxResult.success();
    }

    /**
     * 添加进货内容
     */
    @PreAuthorize("@ss.hasPermi('erp:in:add')")
    @Log(title = "进仓单" , businessType = BusinessType.INSERT)
    @RequestMapping(value = "/addStockIn", method = {RequestMethod.POST})
    public AjaxResult addStockIn(StockInModel stockIn, HttpServletRequest request){
        try {
            iErpStockInService.addStockIn(stockIn,request);
        } catch (Exception e) {
            logger.info(e.getMessage(), e);
            return AjaxResult.error(e.getMessage());
        }
        return AjaxResult.success();
    }

    /**
     * 拒绝商品入库请求
     * @param stockIn
     * @param request
     * @return
     */
    @PreAuthorize("@ss.hasPermi('erp:in:approver')")
    @Log(title = "进仓单拒绝" , businessType = BusinessType.UPDATE)
    @RequestMapping(value = "/rejectStockIn", method = {RequestMethod.POST})
    @Transactional(rollbackFor = Exception.class)
    public AjaxResult rejectStockIn(StockInModel stockIn, HttpServletRequest request){
        ErpStockIn  erpStockIn = iErpStockInService.getById(stockIn.getStockInId());
        erpStockIn.setApproveTime(new Date());
        erpStockIn.setRejectReason(stockIn.getRejectReason());
        LoginUser loginUser = this.tokenService.getLoginUser(request);
        erpStockIn.setApprover(loginUser.getUser().getId());
        erpStockIn.setStatus(2);//已拒绝
        iErpStockInService.updateById(erpStockIn);
        if (erpStockIn.getInType() == StockInTypeEnum.PURCHASE.getCode()
                || erpStockIn.getInType() == StockInTypeEnum.INNER_SALE.getCode()
                || erpStockIn.getInType() == StockInTypeEnum.DISASSEMBLE.getCode()) {
            deleteWarehouseList(erpStockIn.getId(),erpStockIn.getWarehouseId(),erpStockIn.getWarehouseSubId());

        }
        if (erpStockIn.getInType() == StockInTypeEnum.INNER_SALE.getCode()) {
            ErpB2bPurchaseOrder b2bPurchaseOrder = erpB2bPurchaseOrderService.getById(erpStockIn.getDeliveryInBillNumber());
            erpStockInApiTools.handleUpdateB2bStockInStatus(b2bPurchaseOrder.getFromPlatformId(), Long.valueOf(b2bPurchaseOrder.getPurchaseOrderSn()), ErpB2BOrderStockInStatusEnum.STOCK_IN_NO.getCode());
        }

        return AjaxResult.success();
    }


    /**
     * 批准入库
     * @param stockIn
     * @param request
     * @return
     */
    @PreAuthorize("@ss.hasPermi('erp:in:approver')")
    @Log(title = "批准入库" , businessType = BusinessType.UPDATE)
    @RequestMapping(value = "/addStorage", method = {RequestMethod.POST})
    public AjaxResult addStorage(StockInModel stockIn, HttpServletRequest request){
        try {
            CacheUtil.getLock(CacheKeyConstant.STOCK_LOCK);
            iErpStockInService.addStorage(stockIn,request);
            ErpStockIn erpStockIn = iErpStockInService.getById(stockIn.getStockInId());
            if(erpStockIn.getInType() == StockInTypeEnum.INNER_SALE.getCode()){
                ErpWarehouse warehouse = erpWarehouseService.getById(erpStockIn.getWarehouseId());
                if(WarehouseTypeEnum.BONDED.getCode().equals(warehouse.getType())){
                    StockInModel model = new StockInModel();
                    model.setStockInId(erpStockIn.getId());
                    model.setStatus(StockInStatusEnum.COMPETED.getCode());
                    model.setCompleteTime(new Date());
                    List<ErpWarehouseProducts> rfidRecordList = this.erpWarehouseProductsService.list(new LambdaQueryWrapper<ErpWarehouseProducts>()
                            .eq(ErpWarehouseProducts :: getStockInId, erpStockIn.getId())
                            .eq(ErpWarehouseProducts :: getWarehouseId, erpStockIn.getWarehouseId())
                            .eq(ErpWarehouseProducts::getWarehouseSubId,erpStockIn.getWarehouseSubId()));
                    this.stockInHandler.handleStockIn(model,rfidRecordList,null);
                    ErpB2bPurchaseOrder b2bPurchaseOrder = erpB2bPurchaseOrderService.getById(erpStockIn.getDeliveryInBillNumber());
                    erpStockInApiTools.handleUpdateB2bStockInStatus(b2bPurchaseOrder.getFromPlatformId(), Long.valueOf(b2bPurchaseOrder.getPurchaseOrderSn()), ErpB2BOrderStockInStatusEnum.STOCK_IN_COMPLETE.getCode());
                }
            }
            return AjaxResult.success();

        } catch (Exception e) {
            logger.info(e.getMessage(), e);
            return AjaxResult.error(e.getMessage());
        } finally {
            CacheUtil.unlock(CacheKeyConstant.STOCK_LOCK);
        }
    }


    @RequestMapping(value = "/getStockInById/{id}", method = {RequestMethod.GET})
    public AjaxResult getStockInById(@PathVariable("id" ) Long id){
        ErpStockIn erpStockIn = iErpStockInService.getById(id);
        StockInModel stockInModel = new StockInModel();
        stockInModel.setTitle(erpStockIn.getTitle());
        stockInModel.setWarehouseID(erpStockIn.getWarehouseId());
        stockInModel.setStatus(erpStockIn.getStatus());
        stockInModel.setInTime(erpStockIn.getInTime());
        stockInModel.setApproveTime(erpStockIn.getApproveTime());
        stockInModel.setRejectReason(erpStockIn.getRejectReason());
        stockInModel.setRemark(erpStockIn.getRemark());
        stockInModel.setInType(erpStockIn.getInType());
        stockInModel.setCreateOpt(erpStockIn.getCreator());
        stockInModel.setApproveOpt(erpStockIn.getApprover());
        stockInModel.setDnid(erpStockIn.getDeliveryInBillNumber());
        stockInModel.setSupplierId(erpStockIn.getSupplierId());
        stockInModel.setWarehouseSubId(erpStockIn.getWarehouseSubId());
        ErpWarehouse warehouse = erpWarehouseService.getById(erpStockIn.getWarehouseId());
        if (warehouse != null){
            stockInModel.setWarehouseName(warehouse.getName());
            stockInModel.setType(warehouse.getType());
        }

        String json;
        if (erpStockIn.getInType() == StockInTypeEnum.PURCHASE.getCode()) {
            List<StockInDetailModel> detailModelList = iErpStockInDetailService.getDetailInfoByStockInId(id);

            List<ErpPurchaseOrderDeliveryDetailModel> purchaseOrderDeliveryDetailList = erpPurchaseOrderDeliveryDetailService.getDeliveryList(Long.valueOf(erpStockIn.getDeliveryInBillNumber()));
            for (StockInDetailModel stockInDetailModel : detailModelList) {
                ErpPurchaseOrderDeliveryDetailModel erpPurchaseOrderDeliveryDetail = getDeliveryDetail(stockInDetailModel, purchaseOrderDeliveryDetailList);

                if (erpPurchaseOrderDeliveryDetail != null) {

                    stockInDetailModel.setStockInId(erpStockIn.getId());
                    stockInDetailModel.setProductId(erpPurchaseOrderDeliveryDetail.getProductId());
                    stockInDetailModel.setProductName(erpPurchaseOrderDeliveryDetail.getProductName());
                    stockInDetailModel.setSkuStockId(erpPurchaseOrderDeliveryDetail.getProductSkuId());
                    stockInDetailModel.setUnitId(erpPurchaseOrderDeliveryDetail.getUnitId());
                    stockInDetailModel.setPrice(erpPurchaseOrderDeliveryDetail.getPrice());
                    stockInDetailModel.setInCostPrice(BigDecimal.ZERO);
                    stockInDetailModel.setProductCount(erpPurchaseOrderDeliveryDetail.getDeliveryQty() - erpPurchaseOrderDeliveryDetail.getInStockQuantity());

                } else {
                    if (erpStockIn.getStatus() == StockInStatusEnum.APPROVED.getCode() && erpStockIn.getStatus() == StockInStatusEnum.COMPETED.getCode()) {
                        stockInDetailModel.setPrintCount(iErpStockInDetailService.getWarehouseProductCount(stockInDetailModel.getId(), RfidPrintStatusEnum.PRINTING_SUCCEEDED.getCode()));
                    }
                }
            }

            json = JSON.toJSONString(detailModelList);
        }else {
            json = JSON.toJSONString(iErpStockInDetailService.getDetailInfoByStockInId(id));
        }

        stockInModel.setStockInDetails(json);


        ErpRfidForm rfidForm = new ErpRfidForm();
        rfidForm.setStockInId(erpStockIn.getId());
        int printCount = iErpStockInService.getPrintCount(rfidForm);
        stockInModel.setPrintCount(printCount);
        return AjaxResult.success(stockInModel);
    }

    /**
     * 获取采购送货单明细记录
     * @param erpPurchaseOrderDeliveryDetailList
     * @return
     */
    private ErpPurchaseOrderDeliveryDetailModel getDeliveryDetail(StockInDetailModel stockInDetail, List<ErpPurchaseOrderDeliveryDetailModel> erpPurchaseOrderDeliveryDetailList) {
        ErpPurchaseOrderDeliveryDetailModel result = null;
        for (ErpPurchaseOrderDeliveryDetailModel deliveryDetailModel : erpPurchaseOrderDeliveryDetailList) {
            if (stockInDetail.getProductId().equals(deliveryDetailModel.getProductId()) &&
                    Objects.equals(stockInDetail.getSkuStockId(), deliveryDetailModel.getProductSkuId())) {
                result = deliveryDetailModel;
                break;
            }
        }
        return result;
    }

//    private StockInDetailModel getStockInDetail( List<StockInDetailModel> detailModelList ,ErpPurchaseOrderDeliveryDetailModel erpPurchaseOrderDeliveryDetail ){
//        StockInDetailModel result=null;
//        for (StockInDetailModel detailModel : detailModelList) {
//            if (detailModel.getProductId().equals(erpPurchaseOrderDeliveryDetail.getProductId())&&
//                Objects.equals(detailModel.getSkuStockId(),erpPurchaseOrderDeliveryDetail.getProductSkuId())){
//                result=detailModel;
//                break;
//            }
//        }
//        return result;
//    }
    /**
     * 导出入库列表
     */
    @PreAuthorize("@ss.hasPermi('erp:in:export')" )
    @Log(title = "导出入库列表" , businessType = BusinessType.EXPORT)
    @GetMapping("/export" )
    public AjaxResult export(ErpStockIn erpStockIn) {
        LambdaQueryWrapper<ErpStockIn> lqw = new LambdaQueryWrapper<>(erpStockIn);
        List<ErpStockIn> list = iErpStockInService.list(lqw);
        ExcelUtil<ErpStockIn> util = new ExcelUtil<>(ErpStockIn.class);
        return util.exportExcel(list, "in" );
    }

    /**
     * 获取入库详细信息
     */
    @PreAuthorize("@ss.hasPermi('erp:in:query')" )
    @GetMapping(value = "/{id}" )
    public AjaxResult getInfo(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iErpStockInService.getById(id));
    }

    /*
     * 新增入库
     */
//    @PreAuthorize("@ss.hasPermi('erp:in:add')" )
//    @Log(title = "入库" , businessType = BusinessType.INSERT)
//    @PostMapping
//    public AjaxResult add(@RequestBody ErpStockIn erpStockIn) {
//        return toAjax(iErpStockInService.save(erpStockIn) ? 1 : 0);
//    }

    /**
     * 修改入库
     */
    @PreAuthorize("@ss.hasPermi('erp:in:edit')" )
    @Log(title = "进仓单" , businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody StockInModel stockIn, HttpServletRequest request) {
        try {
            iErpStockInService.updateByStockIn(stockIn,request);
        } catch (Exception e) {
            logger.info(e.getMessage(), e);
            return AjaxResult.error(e.getMessage());
        }
        return AjaxResult.success();
    }



    /**
     * 删除入库
     */
    @PreAuthorize("@ss.hasPermi('erp:in:remove')" )
    @Log(title = "入库" , businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}" )
    @Transactional(rollbackFor = Exception.class)
    public AjaxResult remove(@PathVariable Long[] ids) {
        for (Long id : ids) {
            ErpStockIn stockIn = iErpStockInService.getById(id);
            if (stockIn.getInType() == StockInTypeEnum.PURCHASE.getCode()
                    || stockIn.getInType() == StockInTypeEnum.INNER_SALE.getCode()
                    || stockIn.getInType() == StockInTypeEnum.DISASSEMBLE.getCode()) {

                deleteWarehouseList( stockIn.getId(),stockIn.getWarehouseId(),stockIn.getWarehouseSubId());
            }
            if (stockIn.getInType() == StockInTypeEnum.INNER_SALE.getCode()){
                ErpB2bPurchaseOrder b2bPurchaseOrder = erpB2bPurchaseOrderService.getById(stockIn.getDeliveryInBillNumber());
                erpStockInApiTools.handleUpdateB2bStockInStatus(b2bPurchaseOrder.getFromPlatformId(), Long.valueOf(b2bPurchaseOrder.getPurchaseOrderSn()), ErpB2BOrderStockInStatusEnum.STOCK_IN_NO.getCode());
            }

        }

        return toAjax(iErpStockInService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    private void deleteWarehouseList(Long stockInId,Long warehouseID,Long subWarehouseID){
        erpWarehouseProductsService.remove(new LambdaQueryWrapper<ErpWarehouseProducts>()
                .eq(ErpWarehouseProducts::getStockInId, stockInId)
                .eq(ErpWarehouseProducts::getWarehouseId, warehouseID)
                .eq(ErpWarehouseProducts::getWarehouseSubId,subWarehouseID));
    }
    /**
     * 入库详细
     */
    @PreAuthorize("@ss.hasPermi('erp:in:list')" )
    @GetMapping(value = "/details/{id}" )
    public AjaxResult details(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iErpStockInService.getById(id));
    }

    /**
     * 获取当前状态正常的系统用户列表
     */
    @RequestMapping(value = "/listWareHouse", method = RequestMethod.GET)
    @ResponseBody
    public AjaxResult listWareHouse() {
        return AjaxResult.success(this.erpWarehouseService.getIdAndNameList());
    }

    //已审批的出仓单取消
    @Log(title = "进仓单取消", businessType = BusinessType.UPDATE)
    @PreAuthorize("@ss.hasPermi('erp:in:cancel')")
    @PutMapping(value = "/cancel/{id}")
    @Transactional(rollbackFor = Exception.class)
    public AjaxResult cancel(@PathVariable("id") Long id) {
        ErpStockIn stockIn = iErpStockInService.getById(id);
        if (stockIn == null) {
            return AjaxResult.error("该进仓单不存在");
        }
        if (stockIn.getStatus() != StockInStatusEnum.APPROVED.getCode()) {
            return AjaxResult.error("该进仓单不处于已审批状态，不能取消");
        }
        stockIn.setStatus(StockInStatusEnum.CANCELLED.getCode());
        if (stockIn.getInType() == StockInTypeEnum.PURCHASE.getCode()
                || stockIn.getInType() == StockInTypeEnum.INNER_SALE.getCode()
                || stockIn.getInType() == StockInTypeEnum.DISASSEMBLE.getCode()) {
            deleteWarehouseList( stockIn.getId(),stockIn.getWarehouseId(),stockIn.getWarehouseSubId());
        }
        if (stockIn.getInType() == StockInTypeEnum.PURCHASE.getCode()) {
            List<StockInDetailModel> detailList = iErpStockInDetailService.getDetailInfoByStockInId(stockIn.getId());
            iErpStockInService.updatePurchaseDeliveryOrderDetail(stockIn, detailList,2);
        }
        if (stockIn.getInType() == StockInTypeEnum.INNER_SALE.getCode()) {
            ErpB2bPurchaseOrder b2bPurchaseOrder = erpB2bPurchaseOrderService.getById(stockIn.getDeliveryInBillNumber());
            erpStockInApiTools.handleUpdateB2bStockInStatus(b2bPurchaseOrder.getFromPlatformId(), Long.valueOf(b2bPurchaseOrder.getPurchaseOrderSn()), ErpB2BOrderStockInStatusEnum.STOCK_IN_NO.getCode());
        }

        return toAjax(iErpStockInService.updateById(stockIn) ? 1 : 0);
    }

    /**
     * 导出进仓单报表
     */
    @PreAuthorize("@ss.hasPermi('erp:in:exportReport')" )
    @Log(title = "导出进仓单报表" , businessType = BusinessType.EXPORT)
    @GetMapping("/exportReport/{id}" )
    public AjaxResult exportReport(@PathVariable("id") Long id) {
        String sheetName = "进仓单" + DateFormatUtils.format(new Date(), "yyyyMMddHHmmss") + ".xlsx";
        String filePath = Objects.requireNonNull(getClass().getResource("/")).getPath() + "templates/进仓单.xlsx";
        TemplateExportParams templateExportParams = new TemplateExportParams(filePath);
        Map<String, Object> reportMap = iErpStockInService.getReportMap(id);
        ExportExcelForTemplateUtils.exportExcel(templateExportParams, reportMap, sheetName);
        return AjaxResult.success(sheetName);
    }

}
