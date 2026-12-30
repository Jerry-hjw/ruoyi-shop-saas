package com.ruoyi.erp.controller;

import cn.afterturn.easypoi.excel.entity.TemplateExportParams;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.config.RuoYiConfig;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.excel.ExportExcelForTemplateUtils;
import com.ruoyi.common.utils.file.FileUploadUtils;
import com.ruoyi.common.utils.file.FileUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.erp.common.enums.*;
import com.ruoyi.model.domain.*;
import com.ruoyi.erp.handler.PurchaseOrderHandler;
import com.ruoyi.model.ErpPurchaseOrderDetailModel;
import com.ruoyi.model.ErpPurchaseOrderModel;
import com.ruoyi.erp.service.*;
import com.ruoyi.framework.web.service.TokenService;
import com.ruoyi.model.domain.*;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

/**
 * 【采购单】Controller
 *
 * @author ruoyi
 * @date 2021-10-28
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/erp/purchaseOrder")
public class ErpPurchaseOrderController extends BaseController {
    private final IErpPurchaseOrderService erpPurchaseOrderService;
    private final TokenService tokenService;
    private final IErpPurchaseOrderDetailService iErpPurchaseOrderDetailService;
    private final IErpPurchaseOrderPaymentService iErpPurchaseOrderPaymentService;
    private final PurchaseOrderHandler purchaseOrderHandler;
    private final IErpPurchaseOrderDeliveryService iErpPurchaseOrderDeliveryService;
    private final IErpPurchasePaymentApplyService erpPurchasePaymentApplyService;

    /**
     * 查询【采购单】列表
     */
    @PreAuthorize("@ss.hasPermi('erp:purchaseOrder:list')")
    @GetMapping("/list")
    public TableDataInfo list(ErpPurchaseOrderModel purchaseOrderModel) {
        startPage();
        LambdaQueryWrapper<ErpPurchaseOrder> lqw = new LambdaQueryWrapper<>();
        if (purchaseOrderModel.getId() != null) {
            lqw.eq(ErpPurchaseOrder::getId, purchaseOrderModel.getId());
        }
        if (purchaseOrderModel.getSupplierId() != null) {
            lqw.eq(ErpPurchaseOrder::getSupplierId, purchaseOrderModel.getSupplierId());
        }
        if (StringUtils.isNotEmpty(purchaseOrderModel.getPurchaseOrderSn())) {
            lqw.like(ErpPurchaseOrder::getPurchaseOrderSn, purchaseOrderModel.getPurchaseOrderSn());
        }
        if (StringUtils.isNotEmpty(purchaseOrderModel.getTitle())) {
            lqw.like(ErpPurchaseOrder::getTitle, purchaseOrderModel.getTitle());
        }
        if (purchaseOrderModel.getCreateBeginTime() != null) {
            lqw.ge(ErpPurchaseOrder::getCreateTime, DateUtils.truncate(purchaseOrderModel.getCreateBeginTime(), Calendar.DATE));
        }
        if (purchaseOrderModel.getCreateEndTime() != null) {
            lqw.lt(ErpPurchaseOrder::getCreateTime, DateUtils.ceiling(purchaseOrderModel.getCreateEndTime(), Calendar.DATE));
        }
        if (purchaseOrderModel.getApproveBeginTime() != null) {
            lqw.ge(ErpPurchaseOrder::getApproveTime, DateUtils.truncate(purchaseOrderModel.getApproveBeginTime(), Calendar.DATE));
        }
        if (purchaseOrderModel.getApproveEndTime() != null) {
            lqw.lt(ErpPurchaseOrder::getApproveTime, DateUtils.ceiling(purchaseOrderModel.getApproveEndTime(), Calendar.DATE));
        }
        if (purchaseOrderModel.getCompleteBeginTime() != null) {
            lqw.ge(ErpPurchaseOrder::getCompleteTime, DateUtils.truncate(purchaseOrderModel.getCompleteBeginTime(), Calendar.DATE));
        }
        if (purchaseOrderModel.getCompleteEndTime() != null) {
            lqw.lt(ErpPurchaseOrder::getCompleteTime, DateUtils.ceiling(purchaseOrderModel.getCompleteEndTime(), Calendar.DATE));
        }
        if (purchaseOrderModel.getStatus() != null) {
            lqw.eq(ErpPurchaseOrder::getStatus, purchaseOrderModel.getStatus());
        }
        if (purchaseOrderModel.getWarehouseType() != null) {
            lqw.eq(ErpPurchaseOrder::getWarehouseType, purchaseOrderModel.getWarehouseType());
        }
        if (purchaseOrderModel.getPayStatus() != null) {
            lqw.eq(ErpPurchaseOrder::getPayStatus, purchaseOrderModel.getPayStatus());
        }
        if (purchaseOrderModel.getPayStatusList() != null && purchaseOrderModel.getPayStatusList().length>0) {
            lqw.in(ErpPurchaseOrder::getPayStatus,Arrays.asList(purchaseOrderModel.getPayStatusList()));
        }
        //选择已审核过并且未完成送货的采购单
        if (purchaseOrderModel.getQueryType() != null) {
            lqw.eq(ErpPurchaseOrder::getStatus, ErpPurchaseOrderStatusEnum.APPROVED.getCode());
            lqw.eq(ErpPurchaseOrder::getIsFinish, ErpPurchaseOrderIsFinishEnum.NO_FINISH.getCode());
        }
        lqw.orderByDesc(ErpPurchaseOrder::getId);
        List<ErpPurchaseOrder> list = erpPurchaseOrderService.list(lqw);
//        if (purchaseOrderModel.getQueryStatus() != null) {
//            List<ErpPurchaseOrder> newList = new ArrayList<>(list.size());
//            list.forEach(erpPurchaseOrder -> {
//                List<ErpPurchaseOrderDetail> purchaseOrderDetails = iErpPurchaseOrderDetailService.list(new LambdaQueryWrapper<ErpPurchaseOrderDetail>()
//                        .eq(ErpPurchaseOrderDetail::getPurchaseId, erpPurchaseOrder.getId())
//                        .gt(ErpPurchaseOrderDetail::getRemainQuantity, 0));
//                if (purchaseOrderDetails != null && purchaseOrderDetails.size() > 0) {
//                    newList.add(erpPurchaseOrder);
//                }
//            });
//            return getDataTable(newList);
//        }
        return getDataTable(list);
    }

    /**
     * 查询采购单
     */

    @GetMapping("/query")
    public Map<String, Object> query(ErpPurchaseOrderDetailModel purchaseOrderDetail) {
        startPage();
        return this.iErpPurchaseOrderDetailService.getPurchaseRecode(purchaseOrderDetail);
    }


    /**
     * 导出【采购单】列表
     */
    @PreAuthorize("@ss.hasPermi('erp:purchaseOrder:export')")
    @Log(title = "【导出采购单列表】", businessType = BusinessType.EXPORT)
    @GetMapping("/export")
    public AjaxResult export(ErpPurchaseOrder erpPurchaseOrder) {
        LambdaQueryWrapper<ErpPurchaseOrder> lqw = new LambdaQueryWrapper<>(erpPurchaseOrder);
        List<ErpPurchaseOrder> list = erpPurchaseOrderService.list(lqw);
        ExcelUtil<ErpPurchaseOrder> util = new ExcelUtil<>(ErpPurchaseOrder.class);
        return util.exportExcel(list, "order");
    }

    /**
     * 获取【采购单】详细信息
     */
    @PreAuthorize("@ss.hasPermi('erp:purchaseOrder:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id) {
        ErpPurchaseOrderModel purchaseOrderModel = erpPurchaseOrderService.getModelById(id);
        return AjaxResult.success(purchaseOrderModel);
    }

    /**
     * 新增【采购单】
     */
    @PreAuthorize("@ss.hasPermi('erp:purchaseOrder:add')")
    @Log(title = "【新增采购单】", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(ErpPurchaseOrderModel purchaseOrderModel, HttpServletRequest request, MultipartFile file) {

        try {
            LoginUser loginUser = tokenService.getLoginUser(request);
            purchaseOrderModel.setCreator(loginUser.getUser().getId());

            if (file != null) {
                String path = FileUploadUtils.upload(RuoYiConfig.getProfile(), file).replace("//", "/");
                purchaseOrderModel.setAttachmentPath(path);
            }

            erpPurchaseOrderService.savePurchaseOrder(purchaseOrderModel);
            return AjaxResult.success();
        } catch (Exception e) {
            logger.info(e.getMessage(), e);
            return AjaxResult.error(e.getMessage());
            /*logger.error(e.toString());
            return AjaxResult.error(e.toString());*/
        }

    }

    /**
     * 修改【采购单】
     */
    @PreAuthorize("@ss.hasPermi('erp:purchaseOrder:edit')")
    @Log(title = "【修改采购单】", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(ErpPurchaseOrder erpPurchaseOrder, MultipartFile file) {
        try {
            if (file != null) {
                String path = FileUploadUtils.upload(RuoYiConfig.getProfile(), file).replace("//", "/");
                erpPurchaseOrder.setAttachmentPath(path);
            }
            return toAjax(erpPurchaseOrderService.updateById(erpPurchaseOrder) ? 1 : 0);
        } catch (Exception e) {
            logger.error(e.toString());
            return AjaxResult.error();
        }

    }

    /**
     * 删除【采购单】
     */
    @PreAuthorize("@ss.hasPermi('erp:purchaseOrder:remove')")
    @Log(title = "【删除采购单】", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        try {
            for (Long id : ids) {
                ErpPurchaseOrder purchaseOrder = erpPurchaseOrderService.getById(id);
                if (purchaseOrder == null) {
                    return AjaxResult.error("该采购单不存在");
                }
                if (!ErpPurchaseOrderStatusEnum.CREATED.getCode().equals(purchaseOrder.getStatus())) {
                    return AjaxResult.error("该采购单不处于创建状态不能删除");
                }
                iErpPurchaseOrderDetailService.remove(new LambdaQueryWrapper<ErpPurchaseOrderDetail>()
                        .eq(ErpPurchaseOrderDetail::getPurchaseId, id));
            }
            return toAjax(erpPurchaseOrderService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
        } catch (Exception e) {
            logger.error(e.toString());
            return AjaxResult.error();
        }

    }

    /**
     * 【采购单】详细
     */
    @PreAuthorize("@ss.hasPermi('erp:purchaseOrder:details')")
    @GetMapping(value = "/details/{id}")
    public AjaxResult details(@PathVariable("id") Long id) {
        return AjaxResult.success(erpPurchaseOrderService.getById(id));
    }

    /**
     * 审核【采购单】
     */
    @PreAuthorize("@ss.hasPermi('erp:purchaseOrder:approve')")
    @Log(title = "【审核采购单】", businessType = BusinessType.UPDATE)
    @PostMapping("/approvePurchaseOrder")
    public AjaxResult approve(@RequestBody ErpPurchaseOrderModel purchaseOrderModel, HttpServletRequest request) {
        int result;
        ErpPurchaseOrder purchaseOrder = erpPurchaseOrderService.getById(purchaseOrderModel.getId());
        if (purchaseOrder == null) {
            return AjaxResult.error("该采购单不存在");
        }
        if (!ErpPurchaseOrderStatusEnum.CREATED.getCode().equals(purchaseOrder.getStatus())) {
            return AjaxResult.error("该采购单不处于待审批状态");
        }
        if (erpPurchaseOrderService.compareAmount(purchaseOrderModel.getId())) {
            return AjaxResult.error("该采购单计划支付金额大于订单金额，请检查采购付款计划！！！");
        }
        LoginUser loginUser = tokenService.getLoginUser(request);
        purchaseOrder.setApprove(loginUser.getUser().getId());
        purchaseOrder.setApproveTime(new Date());
        if (ErpPurchaseOrderStatusEnum.APPROVED.getCode().equals(purchaseOrderModel.getApproveStatus())) {

            purchaseOrder.setStatus(ErpPurchaseOrderStatusEnum.APPROVED.getCode());
            result = erpPurchaseOrderService.ApprovePurchaseOrder(purchaseOrder) ? 1 : 0;
        } else {
            purchaseOrder.setRejectReason(purchaseOrderModel.getRejectReason());
            purchaseOrder.setStatus(ErpPurchaseOrderStatusEnum.REFUSE.getCode());
            result = erpPurchaseOrderService.updateById(purchaseOrder) ? 1 : 0;
        }
        return toAjax(result);

    }

    //已审批的采购单取消
    @Log(title = "采购单取消", businessType = BusinessType.UPDATE)
    @PreAuthorize("@ss.hasPermi('erp:purchaseOrder:cancel')")
    @PutMapping(value = "/cancel/{id}")
    public AjaxResult cancel(@PathVariable("id") Long purcahseOrderId) {
        try {

            ErpPurchaseOrder purchaseOrder = erpPurchaseOrderService.getById(purcahseOrderId);
            if (purchaseOrder == null) {
                return AjaxResult.error("该采购单不存在");
            }
            int orderStatus = purchaseOrder.getStatus();
            if (!ErpPurchaseOrderStatusEnum.CREATED.getCode().equals(orderStatus)) {
                if (ErpPurchaseOrderStatusEnum.APPROVED.getCode().equals(orderStatus)) {
                    if (!purchaseOrder.getPayStatus().equals(ErpPurchaseOrderPaymentStatus.CREATED.getCode())){
                        return AjaxResult.error("本采购单已经付款，不能取消！");
                    }
                    LambdaQueryWrapper<ErpPurchaseOrderDelivery> lqw = new LambdaQueryWrapper<>();
                    lqw.eq(ErpPurchaseOrderDelivery::getPurchaseOrderId, purcahseOrderId);
                    lqw.notIn(ErpPurchaseOrderDelivery::getStatus, Arrays.asList(ErpPurchaseOrderDeliveryStatusEnum.CANCELLED.getCode(), ErpPurchaseOrderDeliveryStatusEnum.REFUSE.getCode()));
                    List<ErpPurchaseOrderDelivery> erpPurchaseOrderDeliveryList = iErpPurchaseOrderDeliveryService.list(lqw);
                    if (erpPurchaseOrderDeliveryList != null && erpPurchaseOrderDeliveryList.size() > 0) {
//                    return AjaxResult.error("有已审批的进仓单使用该采购单，请先取消进仓单再重新操作");
                        return AjaxResult.error("有采购送货单使用该采购单，请先取消采购送货再重新操作");
                    }
                    if (purchaseOrder.getPayStatus().equals(ErpPurchaseOrderPayStatusEnum.WAITING_TO_PAY.getCode())) {
                        LambdaQueryWrapper<ErpPurchasePaymentApply> applyLqw = new LambdaQueryWrapper<>();
                        applyLqw.eq(ErpPurchasePaymentApply::getPurchaseOrderId, purchaseOrder.getId());
                        applyLqw.notIn(ErpPurchasePaymentApply::getStatus, Arrays.asList(
                                ErpPurchasePaymentApplyStatusEnums.REJECTED.getCode(), ErpPurchasePaymentApplyStatusEnums.CANCEL.getCode()));
                        int count = erpPurchasePaymentApplyService.count(applyLqw);
                        if (count > 0) {
                            return AjaxResult.error("有采购付款单使用该单，请先取消采购付款再重新操作");
                        }
                    }

                } else {
//                return AjaxResult.error("该采购单不处于已审批状态，不能取消");
                    return AjaxResult.error("该采购单已经完成或已取消！");
                }
            }
            return toAjax(erpPurchaseOrderService.cancelPurchaseOrder(purchaseOrder) ? 1 : 0);
        } catch (Exception e) {
            logger.error(e.toString());
            return AjaxResult.error(e.toString());
        }
    }

    /**
     * 导出采购单报表
     */
    @PreAuthorize("@ss.hasPermi('erp:purchaseOrder:exportReport')")
    @Log(title = "导出采购单报表", businessType = BusinessType.EXPORT)
    @GetMapping("/exportReport/{id}")
    public AjaxResult exportReport(@PathVariable("id") Long id) {
        String sheetName = "采购单" + DateFormatUtils.format(new Date(), "yyyyMMddHHmmss") + ".xlsx";
        String filePath = Objects.requireNonNull(getClass().getResource("/")).getPath() + "templates/采购单.xlsx";
        TemplateExportParams templateExportParams = new TemplateExportParams(filePath);
        Map<String, Object> reportMap = erpPurchaseOrderService.getReportMap(id);
        ExportExcelForTemplateUtils.exportExcel(templateExportParams, reportMap, sheetName);
        return AjaxResult.success(sheetName);
    }

    /**
     * 新增采购单付款信息
     */
    @PreAuthorize("@ss.hasPermi('erp:purchaseOrder:addPay')")
    @Log(title = "新增采购单付款信息", businessType = BusinessType.INSERT)
    @PostMapping("/addPayment")
    public AjaxResult addPayment(ErpPurchaseOrderPayment purchaseOrderPayment, MultipartFile file, HttpServletRequest request) throws IOException {
        LoginUser loginUser = tokenService.getLoginUser(request);
        purchaseOrderPayment.setCreator(loginUser.getUser().getId());

        BigDecimal defaultAmount = purchaseOrderPayment.getDefaultAmount();
        BigDecimal amount = defaultAmount.divide(purchaseOrderPayment.getExchangeRate(), 2, RoundingMode.HALF_UP);
        purchaseOrderPayment.setAmount(amount);

        if (file != null) {
            String path = FileUploadUtils.upload(RuoYiConfig.getProfile(), file).replace("//", "/");
            purchaseOrderPayment.setPayCertificate(path);
        }

        if (iErpPurchaseOrderPaymentService.create(purchaseOrderPayment)) {
            return AjaxResult.success();
        } else {
            return AjaxResult.error();
        }
    }

    @PreAuthorize("@ss.hasPermi('erp:purchaseOrder:payApp')")
    @Log(title = "更新采购单付款状态", businessType = BusinessType.UPDATE)
    @GetMapping("/updatePaymentStatus/{id}/{status}")
    public AjaxResult updatePaymentStatus(@PathVariable("id") Long id, @PathVariable("status") Integer status,
                                          HttpServletRequest request) {

        LoginUser loginUser = tokenService.getLoginUser(request);

        ErpPurchaseOrderPayment payment = iErpPurchaseOrderPaymentService.getById(id);

        if (ErpPurchaseOrderPaymentStatus.APPROVED.getCode().equals(status)
                && !ErpPurchaseOrderPaymentStatus.CREATED.getCode().equals(payment.getStatus())) {
            return AjaxResult.error("付款单不是待付款状态");
        }

        if (ErpPurchaseOrderPaymentStatus.COMPLETE.getCode().equals(status)
                && !ErpPurchaseOrderPaymentStatus.APPROVED.getCode().equals(payment.getStatus())) {
            return AjaxResult.error("付款单不是付款中状态");
        }

        this.purchaseOrderHandler.updatePurchaseOrderPaymentStatus(id, status, loginUser.getUser().getId());

        return AjaxResult.success();
    }

    /**
     * 下载付款凭证
     */
    @PreAuthorize("@ss.hasPermi('erp:purchaseOrder:addPay')")
    @GetMapping(value = "/downloadPayCertificate")
    public void downloadPayCertificate(String purchaseOrderPaymentId, HttpServletRequest request, HttpServletResponse response) {
        try {
            ErpPurchaseOrderPayment purchaseOrderPayment = this.iErpPurchaseOrderPaymentService.getById(Long.parseLong(purchaseOrderPaymentId));

            // /profile/2021/10/27/0c93778f-0c00-45ca-bb0b-31f3a047e5de.xlsx
            String savePath = purchaseOrderPayment.getPayCertificate().replaceAll("/profile", "");

            String extension = "";
            String fileName = savePath.substring(savePath.lastIndexOf("/") + 1);
            if (fileName.contains(".")) {
                String[] arr = fileName.split("\\.");
                extension = "." + arr[arr.length - 1];
            }

            String showFileName = "付款凭证-采购单【" + purchaseOrderPayment.getPurchaseOrderId() + "】付款单【" + purchaseOrderPayment.getId() + "】" + extension;

            response.setCharacterEncoding("utf-8");
            response.setContentType("multipart/form-data");
            response.setHeader("Content-Disposition", "attachment;fileName=" + FileUtils.setFileDownloadHeader(request, showFileName));
            FileUtils.writeBytes(RuoYiConfig.getProfile() + savePath, response.getOutputStream());
        } catch (Exception e) {
            logger.error(e.toString());
        }

    }

    /**
     * 下载采购单附件
     */
    @GetMapping(value = "/downloadAttachment")
    public void downloadAttachment(Long purchaseOrderId, HttpServletRequest request, HttpServletResponse response) {
        try {
            ErpPurchaseOrder purchaseOrder = this.erpPurchaseOrderService.getById(purchaseOrderId);

            // /profile/2021/10/27/0c93778f-0c00-45ca-bb0b-31f3a047e5de.xlsx
            String savePath = purchaseOrder.getAttachmentPath().replaceAll("/profile", "");

            String extension = "";
            String fileName = savePath.substring(savePath.lastIndexOf("/") + 1);
            if (fileName.contains(".")) {
                String[] arr = fileName.split("\\.");
                extension = "." + arr[arr.length - 1];
            }

            String showFileName = "附件-采购单【" + purchaseOrder.getId() + "】" + extension;

            response.setCharacterEncoding("utf-8");
            response.setContentType("multipart/form-data");
            response.setHeader("Content-Disposition", "attachment;fileName=" + FileUtils.setFileDownloadHeader(request, showFileName));
            FileUtils.writeBytes(RuoYiConfig.getProfile() + savePath, response.getOutputStream());
        } catch (Exception e) {
            logger.error(e.toString());
        }


    }


    @PreAuthorize("@ss.hasPermi('erp:purchaseOrder:payApp')")
    @Log(title = "删除采购单付款", businessType = BusinessType.DELETE)
    @GetMapping("/deletePayment/{id}")
    public AjaxResult deletePayment(@PathVariable("id") Long id) {

        try {
            ErpPurchaseOrderPayment payment = iErpPurchaseOrderPaymentService.getById(id);

            if (!ErpPurchaseOrderPaymentStatus.CREATED.getCode().equals(payment.getStatus())) {
                return AjaxResult.error("付款单不是待付款状态。");
            }

            if (iErpPurchaseOrderPaymentService.removeById(id)) {
                return AjaxResult.success();
            } else {
                return AjaxResult.error();
            }
        } catch (Exception e) {
            logger.error(e.toString());
            return AjaxResult.error();
        }

    }

    @GetMapping("/listPayment/{purchaseOrerId}")
    public AjaxResult listPayment(@PathVariable("purchaseOrerId") Long purchaseOrerId) {
        LambdaQueryWrapper<ErpPurchaseOrderPayment> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ErpPurchaseOrderPayment::getPurchaseOrderId, purchaseOrerId);
        lqw.orderByDesc(ErpPurchaseOrderPayment::getCreateTime);
        return AjaxResult.success(iErpPurchaseOrderPaymentService.list(lqw));
    }

    @GetMapping("/updatePurchaseOrder/{id}/{type}")
    public AjaxResult updatePurchaseOrderById(@PathVariable("id") Long id, @PathVariable("type") Integer type) {
        erpPurchaseOrderService.reCalPaymentExhcnageRate(id, type);
        return AjaxResult.success();
    }
}
