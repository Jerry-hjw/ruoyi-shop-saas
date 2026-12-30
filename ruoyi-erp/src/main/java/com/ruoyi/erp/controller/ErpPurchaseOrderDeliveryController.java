package com.ruoyi.erp.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.config.RuoYiConfig;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.file.FileUploadUtils;
import com.ruoyi.common.utils.file.FileUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.erp.common.enums.ErpPurchaseOrderDeliveryEnum;
import com.ruoyi.model.domain.ErpPurchaseOrderDelivery;
import com.ruoyi.model.domain.ErpPurchaseOrderDeliveryDetail;
import com.ruoyi.model.ErpPurchaseOrderDeliveryModel;
import com.ruoyi.erp.service.IErpPurchaseOrderDeliveryDetailService;
import com.ruoyi.erp.service.IErpPurchaseOrderDeliveryService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.time.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

/**
 * 采购送货单Controller
 *
 * @author ruoyi
 * @date 2022-08-17
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/erp/purchaseDeliveryOrder")
public class ErpPurchaseOrderDeliveryController extends BaseController {

    private final IErpPurchaseOrderDeliveryService iErpPurchaseOrderDeliveryService;

    private final IErpPurchaseOrderDeliveryDetailService erpPurchaseOrderDeliveryDetailService;


    /**
     * 查询【请填写功能名称】列表
     */
    @PreAuthorize("@ss.hasPermi('erp:delivery:list')")
    @GetMapping("/list")
    public TableDataInfo list(ErpPurchaseOrderDeliveryModel queryForm) {
        startPage();
        LambdaQueryWrapper<ErpPurchaseOrderDelivery> lqw = new LambdaQueryWrapper<>();
        if (queryForm.getId() != null) {
            lqw.eq(ErpPurchaseOrderDelivery::getId, queryForm.getId());
        }
        if (queryForm.getPurchaseOrderId() != null) {
            lqw.eq(ErpPurchaseOrderDelivery::getPurchaseOrderId, queryForm.getPurchaseOrderId());
        }
        if (queryForm.getSupplierId() != null) {
            lqw.eq(ErpPurchaseOrderDelivery::getSupplierId, queryForm.getSupplierId());
        }
        if (queryForm.getCreateBeginTime() != null) {
            lqw.ge(ErpPurchaseOrderDelivery::getCreateTime, DateUtils.truncate(queryForm.getCreateBeginTime(), Calendar.DATE));
        }
        if (queryForm.getCreateEndTime() != null) {
            lqw.lt(ErpPurchaseOrderDelivery::getCreateTime, DateUtils.ceiling(queryForm.getCreateEndTime(), Calendar.DATE));
        }
        if (queryForm.getApproveBeginTime() != null) {
            lqw.ge(ErpPurchaseOrderDelivery::getApproveTime, DateUtils.truncate(queryForm.getApproveBeginTime(), Calendar.DATE));
        }
        if (queryForm.getApproveEndTime() != null) {
            lqw.lt(ErpPurchaseOrderDelivery::getApproveTime, DateUtils.ceiling(queryForm.getApproveEndTime(), Calendar.DATE));
        }
        if (queryForm.getStatus() != null) {
            lqw.eq(ErpPurchaseOrderDelivery::getStatus, queryForm.getStatus());
        }
        lqw.orderByDesc(ErpPurchaseOrderDelivery::getId);
        List<ErpPurchaseOrderDelivery> list = iErpPurchaseOrderDeliveryService.list(lqw);
        return getDataTable(list);
    }

    /**
     * 导出【请填写功能名称】列表
     */
    @PreAuthorize("@ss.hasPermi('system:delivery:export')")
    @Log(title = "【请填写功能名称】", businessType = BusinessType.EXPORT)
    @GetMapping("/export")
    public AjaxResult export(ErpPurchaseOrderDelivery erpPurchaseOrderDelivery) {
        LambdaQueryWrapper<ErpPurchaseOrderDelivery> lqw = new LambdaQueryWrapper<>(erpPurchaseOrderDelivery);
        List<ErpPurchaseOrderDelivery> list = iErpPurchaseOrderDeliveryService.list(lqw);
        ExcelUtil<ErpPurchaseOrderDelivery> util = new ExcelUtil<>(ErpPurchaseOrderDelivery.class);
        return util.exportExcel(list, "delivery");
    }

    /**
     * 获取【请填写功能名称】详细信息
     */
    @PreAuthorize("@ss.hasPermi('erp:delivery:view')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id) {
        return AjaxResult.success(iErpPurchaseOrderDeliveryService.getById(id));
    }

    /**
     * 新增和更新采购送货单
     */
    @PreAuthorize("@ss.hasPermi('erp:delivery:add')")
    @Log(title = "新增采购送货单", businessType = BusinessType.INSERT)
    @PostMapping
    @Transactional(rollbackFor = Exception.class)
    public AjaxResult add(ErpPurchaseOrderDeliveryModel erpPurchaseOrderDelivery, MultipartFile file, HttpServletRequest request) {
        try {

            if (file != null) {
                String path = FileUploadUtils.upload(RuoYiConfig.getProfile(), file).replace("//", "/");
                erpPurchaseOrderDelivery.setAttachmentPath(path);
            }
            iErpPurchaseOrderDeliveryService.addAndUpdateErpPurchaseOrderDelivery(erpPurchaseOrderDelivery, request);
            return AjaxResult.success();
        } catch (Exception e) {
            logger.error(e.toString());
            return AjaxResult.error(e.getMessage());
        }


        // return toAjax(iErpPurchaseOrderDeliveryService.save(erpPurchaseOrderDelivery) ? 1 : 0);
    }

    /**
     * 修改【采购送货单】
     */
    @PreAuthorize("@ss.hasPermi('system:delivery:edit')")
    @Log(title = "修改采购送货单", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ErpPurchaseOrderDelivery erpPurchaseOrderDelivery) {
        return toAjax(iErpPurchaseOrderDeliveryService.updateById(erpPurchaseOrderDelivery) ? 1 : 0);
    }

    /**
     * 删除采购送货单
     */
    @PreAuthorize("@ss.hasPermi('erp:delivery:delete')")
    @Log(title = "删除采购送货单", businessType = BusinessType.DELETE)
    @DeleteMapping("/{id}")
    public AjaxResult remove(@PathVariable Integer id) {
        ArrayList<Integer> ids = new ArrayList<>();
        try {
            ErpPurchaseOrderDelivery erpPurchaseOrderDelivery = iErpPurchaseOrderDeliveryService.getById(id);
            if (erpPurchaseOrderDelivery == null) {
                return AjaxResult.error("该采购送货单不存在");
            }
            if (!erpPurchaseOrderDelivery.getStatus().equals(ErpPurchaseOrderDeliveryEnum.CREATED.getCode())) {
                return AjaxResult.error("该采购送货单不处于创建状态不可被删除");
            }
            iErpPurchaseOrderDeliveryService.removeById(erpPurchaseOrderDelivery.getId());
            List<ErpPurchaseOrderDeliveryDetail> list = erpPurchaseOrderDeliveryDetailService.list(
                    new LambdaQueryWrapper<ErpPurchaseOrderDeliveryDetail>().eq(ErpPurchaseOrderDeliveryDetail::getPurchaseOrderDeliveryId, id));
            for (ErpPurchaseOrderDeliveryDetail model : list) {
                ids.add(model.getId().intValue());
            }
            return toAjax(erpPurchaseOrderDeliveryDetailService.removeByIds(ids) ? 1 : 0);
        } catch (Exception e) {
            logger.error(e.toString());
            return AjaxResult.error(e.getMessage());
        }

    }

    /**
     * 【采购送货单】详细
     */
    @GetMapping(value = "/details/{id}")
    public AjaxResult details(@PathVariable("id") Long id) {
        return AjaxResult.success(iErpPurchaseOrderDeliveryService.getDetailsById(id));
    }

    /**
     * 审核【采购送货单】
     */
    @PreAuthorize("@ss.hasPermi('erp:delivery:approve')")
    @Log(title = "【审核采购单】", businessType = BusinessType.UPDATE)
    @PostMapping("/approve")
    public AjaxResult approve(@RequestBody ErpPurchaseOrderDeliveryModel model, HttpServletRequest request) {
        try {
            return toAjax(iErpPurchaseOrderDeliveryService.approvePurchaseDeliveryOrder(model, request) ? 1 : 0);
        } catch (RuntimeException e) {
            return AjaxResult.error(e.getMessage());
        } catch (Exception e) {
            logger.error(e.toString());
            return AjaxResult.error("系统错误，请和我们联系！");
        }

    }

    /**
     * 下载市场调查单附件
     */
    @GetMapping("/downloadAttachment")
    public void downloadAttachment(Long purchaseOrderDeliveryId, HttpServletRequest request, HttpServletResponse response) throws IOException {

        //  ErpQuotation erpQuotation = this.iErpQuotationService.getById(quotationId);
        ErpPurchaseOrderDelivery purchaseOrderDelivery = iErpPurchaseOrderDeliveryService.getById(purchaseOrderDeliveryId);
        String savePath = purchaseOrderDelivery.getAttachmentPath().replace("/profile", "");

        // /profile/2021/10/27/0c93778f-0c00-45ca-bb0b-31f3a047e5de.xlsx
        // String savePath = erpQuotation.getAccessory().replace("/profile", "");
        System.out.println("savePath" + savePath);

        String extension = "";
        String fileName = savePath.substring(savePath.lastIndexOf("/") + 1);
        if (fileName.contains(".")) {
            String[] arr = fileName.split("\\.");
            extension = "." + arr[arr.length - 1];
        }

        String showFileName = "附件-采购送货单【" + purchaseOrderDelivery.getId() + "】" + extension;
        System.out.println("showFileName" + showFileName);
        response.setCharacterEncoding("utf-8");
        response.setContentType("multipart/form-data");
        response.setHeader("Content-Disposition", "attachment;fileName=" + FileUtils.setFileDownloadHeader(request, showFileName));
        FileUtils.writeBytes(RuoYiConfig.getProfile() + savePath, response.getOutputStream());

    }

    /**
     * 【采购送货单】取消
     */
    @PutMapping(value = "/cancel/{id}")
    public AjaxResult cancel(@PathVariable("id") Long id) {
        return AjaxResult.success(iErpPurchaseOrderDeliveryService.cancelById(id));
    }
}
