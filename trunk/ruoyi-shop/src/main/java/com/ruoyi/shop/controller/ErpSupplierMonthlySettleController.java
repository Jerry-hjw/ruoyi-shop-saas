package com.ruoyi.shop.controller;

import cn.afterturn.easypoi.excel.entity.TemplateExportParams;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.config.RuoYiConfig;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.core.redis.CacheUtil;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.excel.ExportExcelForTemplateUtils;
import com.ruoyi.common.utils.file.FileUploadUtils;
import com.ruoyi.common.utils.file.FileUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.erp.common.constant.CacheKeyConstant;
import com.ruoyi.erp.common.enums.ErpSupplierMonthlySettleStatusEnum;
import com.ruoyi.model.domain.ErpSupplier;
import com.ruoyi.model.domain.ErpSupplierMonthlySettle;
import com.ruoyi.model.ErpSupplierMonthlySettleDetailModel;
import com.ruoyi.model.SupplierSettleMonthSelectModel;
import com.ruoyi.erp.service.IErpSupplierMonthlySettleDetailService;
import com.ruoyi.erp.service.IErpSupplierMonthlySettleService;
import com.ruoyi.erp.service.IErpSupplierService;
import com.ruoyi.erp.util.ErpCommonUtil;
import com.ruoyi.shop.handler.SupplierMonthlySettleHandler;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.*;

/**
 * 【供应商月结清算】Controller
 *
 * @author ruoyi
 * @date 2021-10-21
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/erp/settle")
public class ErpSupplierMonthlySettleController extends BaseController {

    private static final Logger log = LoggerFactory.getLogger(ErpSupplierMonthlySettleController.class);

    private final IErpSupplierMonthlySettleService iErpSupplierMonthlySettleService;
    private final IErpSupplierMonthlySettleDetailService supplierMonthlySettleDetailService;
    private final IErpSupplierService supplierService;
    private final SupplierMonthlySettleHandler supplierMonthlySettleHandler;

    /**
     * 查询【供应商月结清算】列表
     */
    @PreAuthorize("@ss.hasPermi('supplier:monthly:list')")
    @GetMapping("/list")
    public TableDataInfo list(ErpSupplierMonthlySettle erpSupplierMonthlySettle) {
        startPage();
        LambdaQueryWrapper<ErpSupplierMonthlySettle> lqw = new LambdaQueryWrapper<>();
        if (StringUtils.isNotEmpty(erpSupplierMonthlySettle.getSettleSn())) {
            lqw.like(ErpSupplierMonthlySettle::getSettleSn, erpSupplierMonthlySettle.getSettleSn());
        }
        if (erpSupplierMonthlySettle.getSupplierId() != null) {
            lqw.eq(ErpSupplierMonthlySettle::getSupplierId, erpSupplierMonthlySettle.getSupplierId());
        }
        if (erpSupplierMonthlySettle.getStatus() != null) {
            lqw.eq(ErpSupplierMonthlySettle::getStatus, erpSupplierMonthlySettle.getStatus());
        }
        lqw.orderByDesc(ErpSupplierMonthlySettle::getId);
        List<ErpSupplierMonthlySettle> list = iErpSupplierMonthlySettleService.list(lqw);
        for (ErpSupplierMonthlySettle o : list) {
            ErpSupplier supplier = this.supplierService.getById(o.getSupplierId());
            if (supplier != null) {
                o.setSupplierName(supplier.getName());
            }
        }
        return getDataTable(list);
    }

    @GetMapping("/getSupplierSettleMonthSelect")
    public AjaxResult getSupplierSettleMonthSelect() {
        List<ErpSupplierMonthlySettle> settleList = this.iErpSupplierMonthlySettleService.list(new LambdaQueryWrapper<ErpSupplierMonthlySettle>()
                .groupBy(ErpSupplierMonthlySettle::getSettleMonth)
                .orderByDesc(ErpSupplierMonthlySettle::getSettleMonth));
        List<SupplierSettleMonthSelectModel> selectModelList = new ArrayList<>();
        SupplierSettleMonthSelectModel selectModel;
        if (settleList != null && settleList.size() > 0) {
            for (ErpSupplierMonthlySettle settle : settleList) {
                selectModel = new SupplierSettleMonthSelectModel();
                String name = ErpCommonUtil.formatMonth(String.valueOf(settle.getSettleMonth()));
                selectModel.setName(name);
                selectModel.setValue(settle.getSettleMonth());
                selectModelList.add(selectModel);
            }
        }
        return AjaxResult.success(selectModelList);
    }

    /**
     * 审批
     */
    @PreAuthorize("@ss.hasPermi('supplier:monthly:approval')")
    @GetMapping("/approve")
    public AjaxResult approve(Long id, Boolean isApprove) {
        try {
            CacheUtil.getLock(CacheKeyConstant.STOCK_LOCK);
            if (isApprove) {
                ErpSupplierMonthlySettle settle = this.iErpSupplierMonthlySettleService.getById(id);
                settle.setStatus(ErpSupplierMonthlySettleStatusEnum.WAITING_UPLOAD.getCode());
                this.iErpSupplierMonthlySettleService.updateById(settle);
            } else {
                this.iErpSupplierMonthlySettleService.reject(id);
            }
            return AjaxResult.success();
        } catch (Exception e) {
            log.info(e.getMessage(), e);
            return AjaxResult.error(e.getMessage());
        } finally {
            CacheUtil.unlock(CacheKeyConstant.STOCK_LOCK);
        }
    }

    /**
     * 重新清算
     */
    @PreAuthorize("@ss.hasPermi('supplier:monthly:approval')")
    @GetMapping("/reSettle")
    public AjaxResult reSettle(Long id) {
        try {
            CacheUtil.getLock(CacheKeyConstant.STOCK_LOCK);

            this.supplierMonthlySettleHandler.reSettle(id);

            return AjaxResult.success();
        } catch (Exception e) {
            log.info(e.getMessage(), e);
            return AjaxResult.error(e.getMessage());
        } finally {
            CacheUtil.unlock(CacheKeyConstant.STOCK_LOCK);
        }
    }

    /**
     * 导出【请填写功能名称】列表
     */
    @PreAuthorize("@ss.hasPermi('supplier:monthly:export')")
    @Log(title = "【请填写功能名称】", businessType = BusinessType.EXPORT)
    @GetMapping("/export")
    public AjaxResult export(ErpSupplierMonthlySettle erpSupplierMonthlySettle) {
        LambdaQueryWrapper<ErpSupplierMonthlySettle> lqw = new LambdaQueryWrapper<>(erpSupplierMonthlySettle);
        List<ErpSupplierMonthlySettle> list = iErpSupplierMonthlySettleService.list(lqw);
        ExcelUtil<ErpSupplierMonthlySettle> util = new ExcelUtil<>(ErpSupplierMonthlySettle.class);
        return util.exportExcel(list, "settle");
    }

    @PreAuthorize("@ss.hasPermi('supplier:monthly:export')")
    @Log(title = "【导出供应商月结报表】", businessType = BusinessType.EXPORT)
    @GetMapping("/exportBySettleMonth")
    public AjaxResult exportBySettleMonth(Integer settleMonth) {
        List<ErpSupplierMonthlySettleDetailModel> list = this.supplierMonthlySettleDetailService.getModelList(null, settleMonth);
        for (ErpSupplierMonthlySettleDetailModel o : list) {
            if (o.getReceiveTime() != null) {
                o.setReceiveTimeStr(DateFormatUtils.format(o.getReceiveTime(), "yyyy-MM-dd HH:mm:ss"));
            }
            if (com.ruoyi.common.utils.StringUtils.isNotBlank(o.getSkuName())) {
                o.setProductName(o.getProductName() + " " + o.getSkuName());
            }
            o.setSaleQuantity(1);
            o.setNullString("");
        }

        Map<String, Object> map = new HashMap<>(10);
        map.put("modelList", list);

        String filePath = Objects.requireNonNull(getClass().getResource("/")).getPath() + "templates/supplierMonthlySettleTemplate_all.xlsx";
        TemplateExportParams templateExportParams = new TemplateExportParams(filePath);
        String sheetName = "所有供应商月结报表" + settleMonth + ".xlsx";
        ExportExcelForTemplateUtils.exportExcel(templateExportParams, map, sheetName);
        return AjaxResult.success(sheetName);
    }

    /**
     * 获取【请填写功能名称】详细信息
     */
    @PreAuthorize("@ss.hasPermi('system:settle:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id) {
        return AjaxResult.success(iErpSupplierMonthlySettleService.getById(id));
    }

    /**
     * 新增【请填写功能名称】
     */
    @PreAuthorize("@ss.hasPermi('system:settle:add')")
    @Log(title = "【请填写功能名称】", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ErpSupplierMonthlySettle erpSupplierMonthlySettle) {
        return toAjax(iErpSupplierMonthlySettleService.save(erpSupplierMonthlySettle) ? 1 : 0);
    }

    /**
     * 修改【请填写功能名称】
     */
    @PreAuthorize("@ss.hasPermi('system:settle:edit')")
    @Log(title = "【请填写功能名称】", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ErpSupplierMonthlySettle erpSupplierMonthlySettle) {
        return toAjax(iErpSupplierMonthlySettleService.updateById(erpSupplierMonthlySettle) ? 1 : 0);
    }

    /**
     * 删除【请填写功能名称】
     */
    @PreAuthorize("@ss.hasPermi('system:settle:remove')")
    @Log(title = "【请填写功能名称】", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iErpSupplierMonthlySettleService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 【请填写功能名称】详细
     */
    @PreAuthorize("@ss.hasPermi('system:settle:list')")
    @GetMapping(value = "/details/{id}")
    public AjaxResult details(@PathVariable("id") Long id) {
        return AjaxResult.success(iErpSupplierMonthlySettleService.getById(id));
    }

    /**
     * 上传文件
     */
    @PreAuthorize("@ss.hasPermi('supplier:monthly:approval')")
    @PostMapping("/uploadFile")
    public AjaxResult uploadFile(@RequestParam Map<String, String> map, @RequestParam("file") MultipartFile file) throws IOException {

        // ① 上传文件
        ErpSupplierMonthlySettle settle = this.iErpSupplierMonthlySettleService.getById(map.get("settleId"));
        String url = FileUploadUtils.upload(RuoYiConfig.getProfile(), file).replace("//", "/");
        settle.setRemittanceCertificate(url);
        settle.setStatus(ErpSupplierMonthlySettleStatusEnum.SUCCESS.getCode());
        this.iErpSupplierMonthlySettleService.updateById(settle);

        // ② 完成清算
        this.iErpSupplierMonthlySettleService.approve(settle.getId());

        return AjaxResult.success(settle);
    }

    /**
     * 下载文件
     */
    @PreAuthorize("@ss.hasPermi('supplier:monthly:approval')")
    @GetMapping(value = "/downloadFile")
    public void downloadFile(String settleId, HttpServletRequest request, HttpServletResponse response) throws IOException {

        ErpSupplierMonthlySettle settle = this.iErpSupplierMonthlySettleService.getById(Long.parseLong(settleId));
        ErpSupplier supplier = this.supplierService.getById(settle.getSupplierId());
        // /profile/2021/10/27/0c93778f-0c00-45ca-bb0b-31f3a047e5de.xlsx
        String savePath = settle.getRemittanceCertificate().replaceAll("/profile", "");
        String extension = "";
        String fileName = savePath.substring(savePath.lastIndexOf("/") + 1);
        if (fileName.contains(".")) {
            String[] arr = fileName.split("\\.");
            extension = "." + arr[arr.length - 1];
        }

        String showFileName = "供应商【" + supplier.getName() + "】月结凭证-" + settle.getSettleMonth() + extension;

        response.setCharacterEncoding("utf-8");
        response.setContentType("multipart/form-data");
        response.setHeader("Content-Disposition", "attachment;fileName=" + FileUtils.setFileDownloadHeader(request, showFileName));
        FileUtils.writeBytes(RuoYiConfig.getProfile() + savePath, response.getOutputStream());

    }

}
