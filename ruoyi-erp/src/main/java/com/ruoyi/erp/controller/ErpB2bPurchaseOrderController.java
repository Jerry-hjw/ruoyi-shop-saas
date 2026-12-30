package com.ruoyi.erp.controller;

import cn.afterturn.easypoi.excel.entity.TemplateExportParams;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.config.RuoYiConfig;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.excel.ExportExcelForTemplateUtils;
import com.ruoyi.common.utils.file.FileUploadUtils;
import com.ruoyi.common.utils.file.FileUtils;
import com.ruoyi.erp.common.enums.ErpB2bPurchaseOrderStatusEnum;
import com.ruoyi.erp.service.IErpB2bPurchaseOrderDetailService;
import com.ruoyi.erp.service.IErpB2bPurchaseOrderService;
import com.ruoyi.erp.service.IErpPlatformService;
import com.ruoyi.erp.tools.ForeignPostTools;
import com.ruoyi.framework.web.service.TokenService;
import com.ruoyi.model.ErpB2bPurchaseOrderDetailModel;
import com.ruoyi.model.ErpB2bPurchaseOrderModel;
import com.ruoyi.model.api.v1.request.body.foreign.ForeignGetB2bStockOutStatusRequestBody;
import com.ruoyi.model.api.v1.request.body.foreign.ForeignUpdateB2bStatusRequestBody;
import com.ruoyi.model.api.v1.response.ApiResponse;
import com.ruoyi.model.api.v1.response.body.foreign.ForeignGetB2bStockOutStatusResponseBody;
import com.ruoyi.model.api.v1.response.body.foreign.ForeignResponseBody;
import com.ruoyi.model.domain.ErpB2bPurchaseOrder;
import com.ruoyi.model.domain.ErpPlatform;
import com.ruoyi.model.exception.ApiErrorCode;
import com.ruoyi.model.exception.ApiException;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import java.util.*;

/**
 * Controller
 *
 * @author ruoyi
 * @date 2023-06-25
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/erp/b2bPurchaseOrder" )
public class ErpB2bPurchaseOrderController extends BaseController {


    private final TokenService tokenService;
    private final IErpB2bPurchaseOrderDetailService iErpB2bPurchaseOrderDetailService;
    private final IErpB2bPurchaseOrderService erpB2bPurchaseOrderService;
    private final IErpPlatformService erpPlatformService;
    private final ForeignPostTools foreignPostTools;
    /**
     * 查询列表
     */
    @PreAuthorize("@ss.hasPermi('erp:b2bPurchaseOrder:list')")
    @GetMapping("/list")
    public TableDataInfo list(ErpB2bPurchaseOrderModel erpB2bPurchaseOrder) {
        startPage();
        LambdaQueryWrapper<ErpB2bPurchaseOrder> lqw = new LambdaQueryWrapper<>();
        if (erpB2bPurchaseOrder.getId() != null) {
            lqw.eq(ErpB2bPurchaseOrder::getId, erpB2bPurchaseOrder.getId());
        }
        if (erpB2bPurchaseOrder.getSupplierId() != null) {
            lqw.eq(ErpB2bPurchaseOrder::getSupplierId, erpB2bPurchaseOrder.getSupplierId());
        }
        if (StringUtils.isNotEmpty(erpB2bPurchaseOrder.getPurchaseOrderSn())) {
            lqw.like(ErpB2bPurchaseOrder::getPurchaseOrderSn, erpB2bPurchaseOrder.getPurchaseOrderSn());
        }
        if (StringUtils.isNotEmpty(erpB2bPurchaseOrder.getTitle())) {
            lqw.like(ErpB2bPurchaseOrder::getTitle, erpB2bPurchaseOrder.getTitle());
        }
        if (erpB2bPurchaseOrder.getCreateBeginTime() != null) {
            lqw.ge(ErpB2bPurchaseOrder::getCreateTime, DateUtils.truncate(erpB2bPurchaseOrder.getCreateBeginTime(), Calendar.DATE));
        }
        if (erpB2bPurchaseOrder.getCreateEndTime() != null) {
            lqw.lt(ErpB2bPurchaseOrder::getCreateTime, DateUtils.ceiling(erpB2bPurchaseOrder.getCreateEndTime(), Calendar.DATE));
        }
        if (erpB2bPurchaseOrder.getApproveBeginTime() != null) {
            lqw.ge(ErpB2bPurchaseOrder::getApproveTime, DateUtils.truncate(erpB2bPurchaseOrder.getApproveBeginTime(), Calendar.DATE));
        }
        if (erpB2bPurchaseOrder.getApproveEndTime() != null) {
            lqw.lt(ErpB2bPurchaseOrder::getApproveTime, DateUtils.ceiling(erpB2bPurchaseOrder.getApproveEndTime(), Calendar.DATE));
        }
        if (erpB2bPurchaseOrder.getCompleteBeginTime() != null) {
            lqw.ge(ErpB2bPurchaseOrder::getCompleteTime, DateUtils.truncate(erpB2bPurchaseOrder.getCompleteBeginTime(), Calendar.DATE));
        }
        if (erpB2bPurchaseOrder.getCompleteEndTime() != null) {
            lqw.lt(ErpB2bPurchaseOrder::getCompleteTime, DateUtils.ceiling(erpB2bPurchaseOrder.getCompleteEndTime(), Calendar.DATE));
        }
        if (erpB2bPurchaseOrder.getStatus() != null) {
            lqw.eq(ErpB2bPurchaseOrder::getStatus, erpB2bPurchaseOrder.getStatus());
        }
        if (erpB2bPurchaseOrder.getWarehouseType() != null) {
            lqw.eq(ErpB2bPurchaseOrder::getWarehouseType, erpB2bPurchaseOrder.getWarehouseType());
        }
        if (erpB2bPurchaseOrder.getPayStatus() != null) {
            lqw.eq(ErpB2bPurchaseOrder::getPayStatus, erpB2bPurchaseOrder.getPayStatus());
        }
        if (erpB2bPurchaseOrder.getPayStatusList() != null && erpB2bPurchaseOrder.getPayStatusList().length>0) {
            lqw.in(ErpB2bPurchaseOrder::getPayStatus,Arrays.asList(erpB2bPurchaseOrder.getPayStatusList()));
        }

        lqw.orderByDesc(ErpB2bPurchaseOrder::getId);
        List<ErpB2bPurchaseOrder> list = erpB2bPurchaseOrderService.list(lqw);
        return getDataTable(list);
    }

    /**
     * 进仓-选择内部采购单时-选择列表
     */
    @PreAuthorize("@ss.hasPermi('erp:b2bPurchaseOrder:list')")
    @GetMapping("/b2bPurchaseList")
    public TableDataInfo b2bPurchaseList(ErpB2bPurchaseOrderModel erpB2bPurchaseOrder) {
        startPage();
        List<ErpB2bPurchaseOrder> list = erpB2bPurchaseOrderService.getB2bPurchaseList(erpB2bPurchaseOrder);
        return getDataTable(list);
    }


    /**
     * 获取详细信息
     */
    @PreAuthorize("@ss.hasPermi('erp:b2bPurchaseOrder:query')" )
    @GetMapping(value = "/{id}" )
    public AjaxResult getInfo(@PathVariable("id" ) Long id) {
        return AjaxResult.success(erpB2bPurchaseOrderService.getModelById(id));
    }

    /**
     * 获取详细信息，包含b2b的RFID
     */
    @PreAuthorize("@ss.hasPermi('erp:b2bPurchaseOrder:query')" )
    @GetMapping("/b2b/{id}")
    public AjaxResult getB2bInfo(@PathVariable("id" ) Long id) {
        return AjaxResult.success(erpB2bPurchaseOrderService.getB2bModelById(id));
    }

    /**
     * 修改内部采购单
     */
    @PreAuthorize("@ss.hasPermi('erp:b2bPurchaseOrder:edit')" )
    @Log(title = "修改内部采购单" , businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult edit(ErpB2bPurchaseOrderModel erpB2bPurchaseOrderModel, HttpServletRequest request,
                          @RequestParam("files") List<MultipartFile> files, @RequestParam("incidentalFiles") List<MultipartFile> incidentalFiles) {
        try {
            LoginUser loginUser = tokenService.getLoginUser(request);
            erpB2bPurchaseOrderModel.setCreator(loginUser.getUser().getId());

            StringBuilder path = new StringBuilder();
            if (erpB2bPurchaseOrderModel.getAttachmentPath() != null ){
                path.append(erpB2bPurchaseOrderModel.getAttachmentPath());
            }
            if (files != null && files.size()>0) {
                for(MultipartFile file : files) {
                    if(path.length() == 0){
                        path.append(FileUploadUtils.upload(RuoYiConfig.getProfile(), file).replace("//", "/"));
                    } else {
                        path.append(",").append(FileUploadUtils.upload(RuoYiConfig.getProfile(), file).replace("//", "/"));
                    }
                }
                erpB2bPurchaseOrderModel.setAttachmentPath(path.toString());
            }

            StringBuilder incidentalPath = new StringBuilder();
            if (erpB2bPurchaseOrderModel.getIncidentalAttachmentPath() != null){
                incidentalPath.append(erpB2bPurchaseOrderModel.getIncidentalAttachmentPath());
            }
            if (incidentalFiles != null && incidentalFiles.size()>0) {
                for(MultipartFile file : incidentalFiles) {
                    if(incidentalPath.length() == 0){
                        incidentalPath.append(FileUploadUtils.upload(RuoYiConfig.getProfile(), file).replace("//", "/"));
                    } else {
                        incidentalPath.append(",").append(FileUploadUtils.upload(RuoYiConfig.getProfile(), file).replace("//", "/"));
                    }
                }
                erpB2bPurchaseOrderModel.setIncidentalAttachmentPath(incidentalPath.toString());
            }

            List<ErpB2bPurchaseOrderDetailModel> b2bPurchaseOrderDetailList = JSONObject.parseArray(erpB2bPurchaseOrderModel.getPurchaseOrderDetailListJson(), ErpB2bPurchaseOrderDetailModel.class);
            ErpB2bPurchaseOrder b2bPurchaseOrder = new ErpB2bPurchaseOrder();
            b2bPurchaseOrder.setId(erpB2bPurchaseOrderModel.getId());
            b2bPurchaseOrder.setCurrency(erpB2bPurchaseOrderModel.getCurrency());
            b2bPurchaseOrder.setExchangeRate(erpB2bPurchaseOrderModel.getExchangeRate());
            b2bPurchaseOrder.setTitle(erpB2bPurchaseOrderModel.getTitle());
            b2bPurchaseOrder.setRemark(erpB2bPurchaseOrderModel.getRemark());
            b2bPurchaseOrder.setSupplierId(erpB2bPurchaseOrderModel.getSupplierId());
            b2bPurchaseOrder.setIncidentalAmount(erpB2bPurchaseOrderModel.getIncidentalAmount());
            b2bPurchaseOrder.setOriginalSupplier(erpB2bPurchaseOrderModel.getOriginalSupplier());
            b2bPurchaseOrder.setAttachmentPath(erpB2bPurchaseOrderModel.getAttachmentPath());
            b2bPurchaseOrder.setIncidentalAttachmentPath(erpB2bPurchaseOrderModel.getIncidentalAttachmentPath());
            erpB2bPurchaseOrderService.updateById(b2bPurchaseOrder);
            iErpB2bPurchaseOrderDetailService.updatePurchaseOrderDetail(b2bPurchaseOrder.getId(), b2bPurchaseOrder.getExchangeRate(), b2bPurchaseOrder.getIncidentalAmount(), b2bPurchaseOrderDetailList);
            return AjaxResult.success();
        } catch (Exception e) {
            logger.info(e.getMessage(), e);
            return AjaxResult.error(e.getMessage());
        }
    }


    /**
     * 导出采购单报表
     */
    @PreAuthorize("@ss.hasPermi('erp:b2bPurchaseOrder:exportReport')")
    @Log(title = "导出内部采购单报表", businessType = BusinessType.EXPORT)
    @GetMapping("/exportReport/{id}")
    public AjaxResult exportReport(@PathVariable("id") Long id) {
        String sheetName = "内部采购单" + DateFormatUtils.format(new Date(), "yyyyMMddHHmmss") + ".xlsx";
        String filePath = Objects.requireNonNull(getClass().getResource("/")).getPath() + "templates/内部采购单.xlsx";
        TemplateExportParams templateExportParams = new TemplateExportParams(filePath);
        Map<String, Object> reportMap = erpB2bPurchaseOrderService.getReportMap(id);
        ExportExcelForTemplateUtils.exportExcel(templateExportParams, reportMap, sheetName);
        return AjaxResult.success(sheetName);
    }


    /**
     * 下载采购单附件
     */
    @GetMapping(value = "/downloadAttachment")
    public void downloadAttachment(Long b2bPurchaseOrderId, String path, Integer downloadType, HttpServletRequest request, HttpServletResponse response) {
        try {
            ErpB2bPurchaseOrder purchaseOrder = this.erpB2bPurchaseOrderService.getById(b2bPurchaseOrderId);
            String savePath = path.replaceAll("/profile", "");

            String extension = "";
            String fileName = savePath.substring(savePath.lastIndexOf("/") + 1);
            if (fileName.contains(".")) {
                String[] arr = fileName.split("\\.");
                extension = "." + arr[arr.length - 1];
            }

            String showFileName = "";
            if (downloadType == 0) {
                showFileName = "附件-内部采购单【" + purchaseOrder.getId() + "】" + extension;
            } else {
                showFileName = "杂费附件-内部采购单【" + purchaseOrder.getId() + "】" + extension;
            }

            response.setCharacterEncoding("utf-8");
            response.setContentType("multipart/form-data");
            response.setHeader("Content-Disposition", "attachment;fileName=" + FileUtils.setFileDownloadHeader(request, showFileName));
            FileUtils.writeBytes(RuoYiConfig.getProfile() + savePath, response.getOutputStream());
        } catch (Exception e) {
            logger.error(e.toString());
        }
    }

    /**
     * 审核【内部采购单】
     */
    @PreAuthorize("@ss.hasPermi('erp:b2bPurchaseOrder:approve')")
    @Log(title = "【审核内部采购单】", businessType = BusinessType.UPDATE)
    @Transactional(rollbackFor = Exception.class)
    @PostMapping("/approvePurchaseOrder")
    public AjaxResult approve(@RequestBody ErpB2bPurchaseOrderModel purchaseOrderModel, HttpServletRequest request) {
        int result = 0;
        ErpB2bPurchaseOrder purchaseOrder = erpB2bPurchaseOrderService.getById(purchaseOrderModel.getId());
        if (purchaseOrder == null) {
            return AjaxResult.error("该内部采购单不存在");
        }
        if (!ErpB2bPurchaseOrderStatusEnum.CONFIRM.getCode().equals(purchaseOrder.getStatus())) {
            return AjaxResult.error("该内部采购单不处于待审批状态");
        }
        //检查必填项
        if(StringUtils.isEmpty(purchaseOrder.getTitle())){
            return AjaxResult.error("请填写标题");
        }

        if(purchaseOrder.getExchangeRate() == null || purchaseOrder.getExchangeRate().compareTo(BigDecimal.ZERO) <= 0){
            return AjaxResult.error("请填写汇率");
        }

        if (erpB2bPurchaseOrderService.compareAmount(purchaseOrderModel.getId())) {
            return AjaxResult.error("该内部采购单计划支付金额大于订单金额，请检查采购付款计划！！！");
        }
        //检查原内部销售单的出仓状态
        if(!handleCheckB2bStockOutStatus(purchaseOrder.getFromPlatformId(), Long.valueOf(purchaseOrder.getPurchaseOrderSn()))){
            return AjaxResult.error("原内部销售单暂未出仓！！");
        }

        LoginUser loginUser = tokenService.getLoginUser(request);
        purchaseOrder.setApprove(loginUser.getUser().getId());
        purchaseOrder.setApproveTime(new Date());
        if (ErpB2bPurchaseOrderStatusEnum.APPROVED.getCode().equals(purchaseOrderModel.getApproveStatus())) {
            purchaseOrder.setStatus(ErpB2bPurchaseOrderStatusEnum.APPROVED.getCode());
            result = erpB2bPurchaseOrderService.approvePurchaseOrder(purchaseOrder) ? 1 : 0;
        }
        return toAjax(result);
    }

    /**
     * 拒绝确认【内部采购单】
     */
    @PreAuthorize("@ss.hasPermi('erp:b2bPurchaseOrder:approve')")
    @Log(title = "【拒绝确认内部采购单】", businessType = BusinessType.UPDATE)
    @Transactional(rollbackFor = Exception.class)
    @PostMapping("/rejectConfirm")
    public AjaxResult rejectConfirm(@RequestBody ErpB2bPurchaseOrderModel purchaseOrderModel, HttpServletRequest request) {
        boolean result;
        ErpB2bPurchaseOrder purchaseOrder = erpB2bPurchaseOrderService.getById(purchaseOrderModel.getId());
        if (purchaseOrder == null) {
            return AjaxResult.error("该内部采购单不存在");
        }
        if (!purchaseOrder.getStatus().equals(ErpB2bPurchaseOrderStatusEnum.CREATED.getCode())) {
            return AjaxResult.error("该内部采购单不处于待确认状态");
        }

        purchaseOrder.setRejectReason(purchaseOrderModel.getRejectReason());
        purchaseOrder.setStatus(ErpB2bPurchaseOrderStatusEnum.REJECTED.getCode());
        result = erpB2bPurchaseOrderService.updateById(purchaseOrder);
        handleUpdateB2bStatus(purchaseOrder.getFromPlatformId(), Long.valueOf(purchaseOrder.getPurchaseOrderSn()), 5);
        return toAjax(result);
    }

    /**
     * 确认内部采购单
     */
    @PreAuthorize("@ss.hasPermi('erp:b2bPurchaseOrder:confirm')")
    @Log(title = "确认内部采购单", businessType = BusinessType.UPDATE)
    @Transactional(rollbackFor = Exception.class)
    @PostMapping("/confirm")
    public AjaxResult confirm(@RequestBody ErpB2bPurchaseOrderModel purchaseOrderModel, HttpServletRequest request) {
        boolean result;
        ErpB2bPurchaseOrder purchaseOrder = erpB2bPurchaseOrderService.getById(purchaseOrderModel.getId());
        if (purchaseOrder == null) {
            return AjaxResult.error("该内部采购单不存在");
        }
        if (!purchaseOrder.getStatus().equals(ErpB2bPurchaseOrderStatusEnum.CREATED.getCode())) {
            return AjaxResult.error("该内部采购单不处于待确认状态");
        }

        purchaseOrder.setStatus(ErpB2bPurchaseOrderStatusEnum.CONFIRM.getCode());
        result = erpB2bPurchaseOrderService.updateById(purchaseOrder);
        handleUpdateB2bStatus(purchaseOrder.getFromPlatformId(), Long.valueOf(purchaseOrder.getPurchaseOrderSn()), 3);
        return toAjax(result);
    }

    public void handleUpdateB2bStatus(Long platformId, Long id, Integer status){
        try{
            //根据warehouse_id拿到平台
            ErpPlatform platform = erpPlatformService.getById(platformId);
            ErpPlatform currentPlatform = erpPlatformService.getByTips(platformType);
            ForeignUpdateB2bStatusRequestBody body = new ForeignUpdateB2bStatusRequestBody();
            body.setId(id);
            body.setStatus(status);
            String resp = foreignPostTools.postToCenter(platform.getApiUrl()+"/shop-foreign/innerSale/updateStatus", currentPlatform.getId(), platform.getApiKey(), body);
            ApiResponse<ForeignResponseBody> apiResponse = JSON.parseObject(resp, new TypeReference<ApiResponse<ForeignResponseBody>>(){});
            if(!apiResponse.getHead().getCode().equals(ApiErrorCode.CODE_00.getCode())){
                throw new ApiException(ApiErrorCode.CODE_01.getCode(), "更新内部销售单状态失败");
            }
        }catch (Exception e){
            throw new ApiException(ApiErrorCode.CODE_01.getCode(), "更新内部销售单状态失败");
        }
    }

    //检查原内部销售单的出仓状态
    public boolean handleCheckB2bStockOutStatus(Long platformId, Long id){
        boolean result = false;
        //根据warehouse_id拿到平台
        try{
            ErpPlatform platform = erpPlatformService.getById(platformId);
            ErpPlatform currentPlatform = erpPlatformService.getByTips(platformType);
            ForeignGetB2bStockOutStatusRequestBody body = new ForeignGetB2bStockOutStatusRequestBody();
            body.setId(id);
            String resp = foreignPostTools.postToCenter(platform.getApiUrl()+"/shop-foreign/innerSale/checkStockOutStatus", currentPlatform.getId(), platform.getApiKey(), body);
            ApiResponse<ForeignGetB2bStockOutStatusResponseBody> apiResponse = JSON.parseObject(resp, new TypeReference<ApiResponse<ForeignGetB2bStockOutStatusResponseBody>>(){});
            if(apiResponse.getHead().getCode().equals(ApiErrorCode.CODE_00.getCode())){
                result = apiResponse.getBody().getStockOutStatus() == 1;
            }
        }catch (Exception e){
            throw new ApiException(ApiErrorCode.CODE_01.getCode(), "检查原内部销售单的出仓状态失败");
        }
        return result;
    }
}
