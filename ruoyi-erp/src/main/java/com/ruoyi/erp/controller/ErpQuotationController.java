package com.ruoyi.erp.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.config.RuoYiConfig;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.file.FileUploadUtils;
import com.ruoyi.common.utils.file.FileUtils;
import com.ruoyi.model.domain.ErpQuotation;
import com.ruoyi.model.domain.ErpQuotationProduct;
import com.ruoyi.model.ErpQuotationModel;
import com.ruoyi.erp.service.IErpQuotationProductService;
import com.ruoyi.erp.service.IErpQuotationService;
import com.ruoyi.framework.web.service.TokenService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.time.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.*;

/**
 * 市场调查单
 *
 * @author ligenlin
 * @create 2022-05:14-12:44
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/erp/quotation")
public class ErpQuotationController extends BaseController {

    private final IErpQuotationService iErpQuotationService;
    private final IErpQuotationProductService iErpQuotationProductService;
    private final TokenService tokenService;

    /**
     * 获取全部数据
     *
     * @param
     * @return
     */
    @GetMapping("/list")
    @PreAuthorize("@ss.hasPermi('erp:quotation:list')")
    public TableDataInfo list(ErpQuotationModel erpQuotation) {
        startPage();
        LambdaQueryWrapper<ErpQuotation> lqw = new LambdaQueryWrapper<>();
        if (erpQuotation.getId() != null) {
            lqw.eq(ErpQuotation::getId, erpQuotation.getId());
        }
        if (erpQuotation.getSupplierId() != null) {
            lqw.eq(ErpQuotation::getSupplierId, erpQuotation.getSupplierId());
        }
        if (erpQuotation.getCurrency() != null) {
            lqw.eq(ErpQuotation::getCurrency, erpQuotation.getCurrency());
        }
        if (erpQuotation.getCreateBeginTime() != null) {
            lqw.ge(ErpQuotation::getCreateTime, DateUtils.truncate(erpQuotation.getCreateBeginTime(), Calendar.DATE));
        }
        if (erpQuotation.getCreateEndTime() != null) {
            lqw.lt(ErpQuotation::getCreateTime, DateUtils.ceiling(erpQuotation.getCreateEndTime(), Calendar.DATE));
        }
        if (StringUtils.isNotNull(erpQuotation.getQuotationMonth())) {
            lqw.eq(ErpQuotation::getQuotationMonth, erpQuotation.getQuotationMonth());
        }
        if (StringUtils.isNotNull(erpQuotation.getDays())) {
            lqw.eq(ErpQuotation::getDays, erpQuotation.getDays());
        }
        if (StringUtils.isNotNull(erpQuotation.getStatus())) {
            lqw.eq(ErpQuotation::getStatus, erpQuotation.getStatus());
        }
        lqw.orderByDesc(ErpQuotation::getCreateTime);
        List<ErpQuotation> list = this.iErpQuotationService.list(lqw);
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('erp:quotation:query')")
    @GetMapping("/{id}")
    public AjaxResult details(@PathVariable Long id) {
        ErpQuotationModel erpQuotationModel = this.iErpQuotationService.detail(id);
        return AjaxResult.success(erpQuotationModel);
    }

    @PostMapping("/add")
    @PreAuthorize("@ss.hasPermi('erp:quotation:add')")
    @Log(title = "【新增市场调查表】", businessType = BusinessType.INSERT)
    public AjaxResult add(ErpQuotationModel erpQuotationModel, HttpServletRequest request, MultipartFile file) {
        try {
            LoginUser loginUser = tokenService.getLoginUser(request);
            erpQuotationModel.setCreator(loginUser.getUser().getId());
            if (file != null) {
                String path = FileUploadUtils.upload(RuoYiConfig.getProfile(), file).replace("//", "/");
                erpQuotationModel.setAccessory(path);
            }
            //保存到市场调查单
            this.iErpQuotationService.saveErpQuotation(erpQuotationModel);

            return AjaxResult.success();
        } catch (Exception e) {
            return AjaxResult.error(e.getMessage());
        }

    }


    @PreAuthorize("@ss.hasPermi('erp:quotation:remove')")
    @Log(title = "【删除市场调查单】", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        for (Long id : ids) {
            ErpQuotation erpQuotation = this.iErpQuotationService.getById(id);
            if (erpQuotation == null) {
                return AjaxResult.error("该市场调查单不存在");
            }
            this.iErpQuotationProductService.remove(new LambdaQueryWrapper<ErpQuotationProduct>()
                    .eq(ErpQuotationProduct::getQuotationId, id));
        }
        return toAjax(this.iErpQuotationService.removeByIds(Arrays.asList(ids)) ? 1 : 0);

    }

    /**
     * 下载市场调查单附件
     */
    @GetMapping("/downloadAccessory")
    public void downloadAttachment(Long quotationId, HttpServletRequest request, HttpServletResponse response) throws IOException {

        ErpQuotation erpQuotation = this.iErpQuotationService.getById(quotationId);

        // /profile/2021/10/27/0c93778f-0c00-45ca-bb0b-31f3a047e5de.xlsx
        String savePath = erpQuotation.getAccessory().replace("/profile", "");
        System.out.println("savePath" + savePath);

        String extension = "";
        String fileName = savePath.substring(savePath.lastIndexOf("/") + 1);
        if (fileName.contains(".")) {
            String[] arr = fileName.split("\\.");
            extension = "." + arr[arr.length - 1];
        }

        String showFileName = "附件-市场调查单【" + erpQuotation.getId() + "】" + extension;
        System.out.println("showFileName" + showFileName);
        response.setCharacterEncoding("utf-8");
        response.setContentType("multipart/form-data");
        response.setHeader("Content-Disposition", "attachment;fileName=" + FileUtils.setFileDownloadHeader(request, showFileName));
        FileUtils.writeBytes(RuoYiConfig.getProfile() + savePath, response.getOutputStream());

    }


    /**
     * 上传文件
     */
    // @PreAuthorize("@ss.hasPermi('supplier:monthly:approval')")
/*    @PostMapping("/uploadFile")
    public AjaxResult uploadFile(@RequestParam Map<String, String> map, @RequestParam("file") MultipartFile file) throws IOException {

        // ① 上传文件
        this.iErpQuotationService.getById(map.get(""))
        ErpSupplierMonthlySettle settle = this.iErpSupplierMonthlySettleService.getById(map.get("settleId"));
        String url = FileUploadUtils.upload(RuoYiConfig.getProfile(), file).replace("//", "/");
        settle.setRemittanceCertificate(url);
        settle.setStatus(ErpSupplierMonthlySettleStatusEnum.SUCCESS.getCode());
        this.iErpSupplierMonthlySettleService.updateById(settle);

        // ② 完成清算
        this.iErpSupplierMonthlySettleService.approve(settle.getId());

        return AjaxResult.success(settle);
    }*/

    //市场调查
    /*@GetMapping("/query")
    public Map<String, Object> queryQuotationList(ErpQuotationModel erpQuotation) {
        startPage();
        List<ErpQuotationModel> models = this.iErpQuotationService.queryQuotationNew(erpQuotation);
        TableDataInfo table = getDataTable(models);
        Map<String, Object> respMap = new HashMap<>();
        respMap.put("list", table.getRows());
        respMap.put("total", table.getTotal());

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Set<String> dateSet = new HashSet<>();
        for (Object model : table.getRows()){
            dateSet.add(sdf.format(((ErpQuotationModel)model).getCreateTime()));
        }
        List<String> dateList = new ArrayList<>(dateSet);
        Collections.sort(dateList);
        respMap.put("dateList", dateList);

        List<String> supplierIdList = new ArrayList<>();
        for (Object obj : table.getRows()) {
            ErpQuotationModel model = (ErpQuotationModel)obj;
            if (!supplierIdList.contains(model.getSupplierId() + "_" + model.getProductId())) {
                supplierIdList.add(model.getSupplierId() + "_" + model.getProductId());
            }
        }
        Map<String, List<BigDecimal>> lineMap = new HashMap<>();
        List<BigDecimal> tempPriceList;

        for (String supplierId : supplierIdList) {
            tempPriceList = new ArrayList<>();
            BigDecimal datePrice = null;
            lineMap.put(supplierId, tempPriceList);

            for (String date : dateList) {
                for (Object obj : table.getRows()) {
                    ErpQuotationModel model = (ErpQuotationModel)obj;
                    if (supplierId.equals(model.getSupplierId() + "_" + model.getProductId())
                            && date.equals(sdf.format(model.getCreateTime()))) {
                        datePrice = model.getPrice();

                    }
                }
                if (datePrice != null) {
                    tempPriceList.add(datePrice);
                } else {
                    if (tempPriceList.size() > 1) {
                        tempPriceList.add(tempPriceList.get(tempPriceList.size() - 1));
                    } else {
                        tempPriceList.add(BigDecimal.ZERO);
                    }
                }
            }
        }
        respMap.put("lineMap", lineMap);
        return respMap;
    }*/

    //市场调查
    @GetMapping("/query")
    public Map<String, Object> queryQuotationList(ErpQuotationModel erpQuotation) {
        return iErpQuotationProductService.getQuotationRecode(erpQuotation);
    }


    /**
     * 审核【采购单】
     */
    @PreAuthorize("@ss.hasPermi('erp:purchaseOrder:approve')")
    @Log(title = "【审核采购单】", businessType = BusinessType.UPDATE)
    @PutMapping("/approve")
    public AjaxResult approve(@RequestBody ErpQuotationModel erpQuotation, HttpServletRequest request) {

        LoginUser loginUser = tokenService.getLoginUser(request);
        erpQuotation.setApprover(loginUser.getUser().getId());
        return toAjax(iErpQuotationService.approveErpQuotation(erpQuotation));
    }

}
