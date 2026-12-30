package com.ruoyi.erp.controller;

import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.config.RuoYiConfig;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.bean.BeanUtils;
import com.ruoyi.common.utils.file.FileUploadUtils;
import com.ruoyi.common.utils.file.FileUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.erp.common.enums.CapitalPoolResultEnums;
import com.ruoyi.erp.common.enums.ErpPurchasePaymentApplyStatusEnums;
import com.ruoyi.erp.common.exception.lockRecordFailException;
import com.ruoyi.model.ErpPurchasePaymentApplyPNHModel;
import com.ruoyi.model.domain.ErpPurchasePaymentApply;
import com.ruoyi.model.ErpPurchasePaymentApplyModel;
import com.ruoyi.model.ErpPurchasePaymentApplySGModel;
import com.ruoyi.erp.service.IErpPurchasePaymentApplyService;
import com.ruoyi.framework.web.service.TokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.*;

/**
 * 采购支付Controller
 *
 * @author ruoyi
 * @date 2023-02-15
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/erp/purchasePaymentApply")
public class ErpPurchasePaymentApplyController extends BaseController {

    private final IErpPurchasePaymentApplyService iErpPurchasePaymentApplyService;

    private final TokenService tokenService;

    /**
     * 查询采购支付列表
     */
    @PreAuthorize("@ss.hasPermi('erp:purchasePaymentApply:list')")
    @GetMapping("/list")
    public TableDataInfo list(ErpPurchasePaymentApplyModel queryForm) {
        startPage();
        List<ErpPurchasePaymentApplyModel> list = iErpPurchasePaymentApplyService.getListByQuery(queryForm);
        return getDataTable(list);
    }

    /**
     * 导出采购支付列表
     */
    @PreAuthorize("@ss.hasPermi('erp:purchasePaymentApply:export')")
    @Log(title = "采购支付", businessType = BusinessType.EXPORT)
    @GetMapping("/export")
    public AjaxResult export(ErpPurchasePaymentApplyModel queryForm) {
        AjaxResult result;
        List<ErpPurchasePaymentApplyModel> list = iErpPurchasePaymentApplyService.getListByQuery(queryForm);
        if ("SG".equals(super.platformType)) {
            ArrayList<ErpPurchasePaymentApplySGModel> sgList = new ArrayList<>();
            ErpPurchasePaymentApplySGModel model;
            ExcelUtil<ErpPurchasePaymentApplySGModel> util = new ExcelUtil<>(ErpPurchasePaymentApplySGModel.class);
            for (ErpPurchasePaymentApplyModel item : list) {
                model = new ErpPurchasePaymentApplySGModel();
                BeanUtils.copyProperties(item, model);
                sgList.add(model);
            }
            return util.exportExcel(sgList, "purchasePaymentApply");
        }else if ("PNH".equals(super.platformType)) {
            ArrayList<ErpPurchasePaymentApplyPNHModel> sgList = new ArrayList<>();
            ErpPurchasePaymentApplyPNHModel model;
            ExcelUtil<ErpPurchasePaymentApplyPNHModel> util = new ExcelUtil<>(ErpPurchasePaymentApplyPNHModel.class);
            for (ErpPurchasePaymentApplyModel item : list) {
                model = new ErpPurchasePaymentApplyPNHModel();
                BeanUtils.copyProperties(item, model);
                sgList.add(model);
            }
            return util.exportExcel(sgList, "purchasePaymentApply");
        }else{
            ExcelUtil<ErpPurchasePaymentApplyModel> util = new ExcelUtil<>(ErpPurchasePaymentApplyModel.class);
            return util.exportExcel(list, "purchasePaymentApply");
        }
    }

    /**
     * 获取采购支付详细信息
     */
    @PreAuthorize("@ss.hasPermi('erp:purchasePaymentApply:view')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id) {
        return AjaxResult.success(iErpPurchasePaymentApplyService.getPaymentApplyDetails(id));
    }

    /**
     * 新增采购支付
     */
    @PreAuthorize("@ss.hasPermi('erp:purchasePaymentApply:add')")
    @Log(title = "采购支付", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ErpPurchasePaymentApply erpPurchasePaymentApply, HttpServletRequest request) {
        LoginUser loginUser = tokenService.getLoginUser(request);
        erpPurchasePaymentApply.setCreator(loginUser.getUser().getId());
        erpPurchasePaymentApply.setCreateTime(new Date());
        erpPurchasePaymentApply.setStatus(ErpPurchasePaymentApplyStatusEnums.PENDING_APPROVAL.getCode());
        return toAjax(iErpPurchasePaymentApplyService.save(erpPurchasePaymentApply) ? 1 : 0);
    }

    /**
     * 修改采购支付
     */
    @PreAuthorize("@ss.hasPermi('erp:purchasePaymentApply:edit')")
    @Log(title = "采购支付", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ErpPurchasePaymentApply erpPurchasePaymentApply) {
        ErpPurchasePaymentApply item = iErpPurchasePaymentApplyService.getById(erpPurchasePaymentApply.getId());
        if (!item.getStatus().equals(ErpPurchasePaymentApplyStatusEnums.PENDING_APPROVAL.getCode())){
            return AjaxResult.error("该状态不支持修改，请检查！");
        }
        return toAjax(iErpPurchasePaymentApplyService.updateById(erpPurchasePaymentApply) ? 1 : 0);
    }

    /**
     * 删除采购支付
     */
    @PreAuthorize("@ss.hasPermi('erp:purchasePaymentApply:remove')")
    @Log(title = "采购支付", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iErpPurchasePaymentApplyService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }



    /**
     * 审批
     */
    @PreAuthorize("@ss.hasPermi('erp:purchasePaymentApply:approve')")
    @Log(title = "【审批】", businessType = BusinessType.UPDATE)
    @PutMapping("/approve")
    public AjaxResult approve(@RequestBody ErpPurchasePaymentApplyModel model, HttpServletRequest request) {

        LoginUser loginUser = tokenService.getLoginUser(request);
        model.setApprover(loginUser.getUser().getId());
        try {
            boolean result = iErpPurchasePaymentApplyService.doApprove(model);
            if (result) {
                return AjaxResult.success("审批成功！");
            }else{
                return AjaxResult.error("审批失败！");
            }
        } catch (lockRecordFailException e) {
            return AjaxResult.error("系统繁忙,请稍候再试！");
        } catch (RuntimeException e) {
            return AjaxResult.error(e.getMessage());
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            return AjaxResult.error("系统错误,请和系统管理员联系！");
        }
    }

    /**
     * 上传凭证
     */
    @PreAuthorize("@ss.hasPermi('erp:purchasePaymentApply:upload')")
    @Log(title = "【上传凭证】", businessType = BusinessType.UPDATE)
    @PutMapping("/upload")
    public AjaxResult uploadPic(ErpPurchasePaymentApplyModel model, MultipartFile file, HttpServletRequest request) {

        try {
            LoginUser loginUser = tokenService.getLoginUser(request);
            model.setPayer(loginUser.getUser().getId());
            if (file != null) {
                String path = FileUploadUtils.upload(RuoYiConfig.getProfile(), file).replace("//", "/");
                model.setPayCertificate(path);
            }
            return toAjax(iErpPurchasePaymentApplyService.doUploadPic(model));
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            return AjaxResult.error(e.getMessage());
        }

    }


    /**
     * 复核
     */
    @PreAuthorize("@ss.hasPermi('erp:purchasePaymentApply:auditor')")
    @Log(title = "【复核】", businessType = BusinessType.UPDATE)
    @PutMapping("/auditor")
    public AjaxResult auditor(@RequestBody ErpPurchasePaymentApplyModel model, HttpServletRequest request) {

        LoginUser loginUser = tokenService.getLoginUser(request);
        model.setAuditor(loginUser.getUser().getId());

        try {
            boolean result = iErpPurchasePaymentApplyService.doAuditor(model.getId(),model.getAuditor());
            if (result) {
                return AjaxResult.success("复核成功！");
            }else{
                return AjaxResult.error("复核失败！");
            }
        } catch (lockRecordFailException e) {
            return AjaxResult.error("系统繁忙,请稍候再试！");
        } catch (RuntimeException e) {
            return AjaxResult.error(e.getMessage());
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            return AjaxResult.error("系统错误,请和系统管理员联系！");
        }
    }


    @PreAuthorize("@ss.hasPermi('erp:purchasePaymentApply:cancel')")
    @Log(title = "【中止】", businessType = BusinessType.UPDATE)
    @PutMapping("/cancel")
    public AjaxResult discontinue(@RequestBody ErpPurchasePaymentApplyModel model) {
        try {
            CapitalPoolResultEnums result=iErpPurchasePaymentApplyService.doCancel(model);
            if (Objects.requireNonNull(result) == CapitalPoolResultEnums.SUCCESS) {
                return AjaxResult.success("中止成功！");
            }else{
                return AjaxResult.error("中止失败！");
            }
        } catch (lockRecordFailException e) {
            return AjaxResult.error("系统繁忙,请稍候再试！");
        } catch (RuntimeException e) {
            return AjaxResult.error(e.getMessage());
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            return AjaxResult.error("系统错误,请和系统管理员联系！");
        }
    }
    /**
     * 下载附件
     */
    @PreAuthorize("@ss.hasPermi('erp:purchasePaymentApply:download')")
    @GetMapping(value = "/downloadCertificate")
    public void downloadAttachment(Long id, HttpServletRequest request, HttpServletResponse response) {
        try {
            ErpPurchasePaymentApply item = iErpPurchasePaymentApplyService.getById(id);
            String savePath = item.getPayCertificate().replaceAll("/profile", "");

            String extension = "";
            String fileName = savePath.substring(savePath.lastIndexOf("/") + 1);
            if (fileName.contains(".")) {
                String[] arr = fileName.split("\\.");
                extension = "." + arr[arr.length - 1];
            }

            String showFileName = "附件-付款记录【" + item.getId() + "】" + extension;

            response.setCharacterEncoding("utf-8");
            response.setContentType("multipart/form-data");
            response.setHeader("Content-Disposition", "attachment;fileName=" + FileUtils.setFileDownloadHeader(request, showFileName));
            FileUtils.writeBytes(RuoYiConfig.getProfile() + savePath, response.getOutputStream());
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
    }

}
