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
import com.ruoyi.erp.common.enums.ErpExchangeApplyStatusEnums;
import com.ruoyi.erp.common.exception.lockRecordFailException;
import com.ruoyi.model.ErpExchangeApplyPNHModel;
import com.ruoyi.model.domain.ErpExchangeApply;
import com.ruoyi.model.ErpExchangeApplyModel;
import com.ruoyi.model.ErpExchangeApplySGModel;
import com.ruoyi.erp.service.IErpExchangeApplyService;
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
 * 资金换汇Controller
 *
 * @author ruoyi
 * @date 2023-02-15
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/erp/exchangeApply")
public class ErpExchangeApplyController extends BaseController {

    private final IErpExchangeApplyService iErpExchangeApplyService;
    private final TokenService tokenService;

    /**
     * 查询资金换汇列表
     */
    @PreAuthorize("@ss.hasPermi('erp:exchangeApply:list')")
    @GetMapping("/list")
    public TableDataInfo list(ErpExchangeApplyModel erpExchangeApply) {
        startPage();
        List<ErpExchangeApplyModel> list = iErpExchangeApplyService.getListByQuery(erpExchangeApply);
        return getDataTable(list);
    }

    /**
     * 导出资金换汇列表
     */
    @PreAuthorize("@ss.hasPermi('erp:exchangeApply:export')")
    @Log(title = "资金换汇", businessType = BusinessType.EXPORT)
    @GetMapping("/export")
    public AjaxResult export(ErpExchangeApplyModel erpExchangeApply) {

        List<ErpExchangeApplyModel> list = iErpExchangeApplyService.getListByQuery(erpExchangeApply);
        if ("SG".equals(super.platformType)) {
            ExcelUtil<ErpExchangeApplySGModel> util = new ExcelUtil<>(ErpExchangeApplySGModel.class);
            ErpExchangeApplySGModel model ;
            List<ErpExchangeApplySGModel> sgList = new ArrayList<>();
            for (ErpExchangeApplyModel item : list) {
                model = new ErpExchangeApplySGModel();
                BeanUtils.copyProperties(item, model);
                sgList.add(model);
            }
            return util.exportExcel(sgList, "exchangeApply");
        }else if ("PNH".equals(super.platformType)) {
            ExcelUtil<ErpExchangeApplyPNHModel> util = new ExcelUtil<>(ErpExchangeApplyPNHModel.class);
            ErpExchangeApplyPNHModel model ;
            List<ErpExchangeApplyPNHModel> sgList = new ArrayList<>();
            for (ErpExchangeApplyModel item : list) {
                model = new ErpExchangeApplyPNHModel();
                BeanUtils.copyProperties(item, model);
                sgList.add(model);
            }
            return util.exportExcel(sgList, "exchangeApply");
        }else {
            ExcelUtil<ErpExchangeApplyModel> util = new ExcelUtil<>(ErpExchangeApplyModel.class);
            return util.exportExcel(list, "exchangeApply");
        }
    }

    /**
     * 获取资金换汇详细信息
     */
    @PreAuthorize("@ss.hasPermi('erp:exchangeApply:view')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id) {
        return AjaxResult.success(iErpExchangeApplyService.getDetailsById(id));
    }

    /**
     * 新增资金换汇
     */
    @PreAuthorize("@ss.hasPermi('erp:exchangeApply:add')")
    @Log(title = "新增资金换汇", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ErpExchangeApply erpExchangeApply, HttpServletRequest request) {
        String errorMsg="";
        if (checkApply(erpExchangeApply,errorMsg)){
            return AjaxResult.error(errorMsg);
        }
        LoginUser loginUser = tokenService.getLoginUser(request);
        erpExchangeApply.setCreator(loginUser.getUser().getId());
        erpExchangeApply.setCreateTime(new Date());
        erpExchangeApply.setStatus(ErpExchangeApplyStatusEnums.PENDING_APPROVAL.getCode());
        return toAjax(iErpExchangeApplyService.save(erpExchangeApply) ? 1 : 0);
    }
    private boolean checkApply( ErpExchangeApply erpExchangeApply,String ErrorMsg){

        if (Objects.equals(erpExchangeApply.getFromAccountId(), erpExchangeApply.getToAccountId())) {
            return true;
        }
        if (Objects.equals(erpExchangeApply.getCurrencyFrom(), erpExchangeApply.getCurrencyTo())) {
            return true;
        }
        /*BigDecimal amountFrom= erpExchangeApply.getPlanExchangeAmountTo().divide(erpExchangeApply.getPlanExchangeRate(),2, RoundingMode.HALF_UP);

        if (amountFrom.compareTo(erpExchangeApply.getPlanExchangeAmountFrom())!=0){
            ErrorMsg="系统错误，请和管理员联系";
            return true;
        }*/
        return false;
    }
    /**
     * 修改资金换汇
     */
    @PreAuthorize("@ss.hasPermi('erp:exchangeApply:edit')")
    @Log(title = "修改资金换汇", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ErpExchangeApply erpExchangeApply) {
        String errorMsg="";
        if (checkApply(erpExchangeApply,errorMsg)){
            return AjaxResult.error(errorMsg);
        }
        ErpExchangeApply obj = iErpExchangeApplyService.getById(erpExchangeApply.getId());
        if (!obj.getStatus().equals(ErpExchangeApplyStatusEnums.PENDING_APPROVAL.getCode())) {
            return AjaxResult.error("该状态不支持修改，请检查！");
        }else{
            return toAjax(iErpExchangeApplyService.updateById(erpExchangeApply) ? 1 : 0);
        }
    }

    /**
     * 删除资金换汇
     */
    @PreAuthorize("@ss.hasPermi('erp:exchangeApply:remove')")
    @Log(title = "删除资金换汇", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iErpExchangeApplyService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }



    /**
     * 审批
     */
    @PreAuthorize("@ss.hasPermi('erp:exchangeApply:approve')")
    @Log(title = "【审批】", businessType = BusinessType.UPDATE)
    @PutMapping("/approve")
    public AjaxResult approve(@RequestBody ErpExchangeApplyModel model, HttpServletRequest request) {

        LoginUser loginUser = tokenService.getLoginUser(request);
        model.setApprover(loginUser.getUser().getId());
        try {
            CapitalPoolResultEnums result = iErpExchangeApplyService.doApprove(model);
            if (Objects.requireNonNull(result) == CapitalPoolResultEnums.SUCCESS) {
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
    @PreAuthorize("@ss.hasPermi('erp:exchangeApply:upload')")
    @Log(title = "【上传凭证】", businessType = BusinessType.UPDATE)
    @PutMapping("/upload")
    public AjaxResult uploadPic(ErpExchangeApplyModel model, MultipartFile file, HttpServletRequest request) {

        try {
            LoginUser loginUser = tokenService.getLoginUser(request);
            model.setExchangeOperater(loginUser.getUser().getId());
            if (file != null) {
                String path = FileUploadUtils.upload(RuoYiConfig.getProfile(), file).replace("//", "/");
                model.setExchangeCertificate(path);
            }
            return toAjax(iErpExchangeApplyService.doUploadPic(model));
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            return AjaxResult.error(e.getMessage());
        }

    }


    /**
     * 复核
     */
    @PreAuthorize("@ss.hasPermi('erp:exchangeApply:auditor')")
    @Log(title = "【复核】", businessType = BusinessType.UPDATE)
    @PutMapping("/auditor")
    public AjaxResult auditor(@RequestBody ErpExchangeApplyModel model, HttpServletRequest request) {

        LoginUser loginUser = tokenService.getLoginUser(request);
        model.setAuditor(loginUser.getUser().getId());

        try {
            CapitalPoolResultEnums result = iErpExchangeApplyService.doAuditor(model);
            if (Objects.requireNonNull(result) == CapitalPoolResultEnums.SUCCESS) {
                return AjaxResult.success("复核成功！");
            }else{
                return AjaxResult.error(result.getInfo());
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

    @PreAuthorize("@ss.hasPermi('erp:exchangeApply:cancel')")
    @Log(title = "【中止】", businessType = BusinessType.UPDATE)
    @PutMapping("/cancel")
    public AjaxResult discontinue(@RequestBody ErpExchangeApplyModel model) {
        try {
            CapitalPoolResultEnums result=iErpExchangeApplyService.doCancel(model);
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
    @PreAuthorize("@ss.hasPermi('erp:exchangeApply:download')")
    @GetMapping(value = "/downloadCertificate")
    public void downloadAttachment(Long id, HttpServletRequest request, HttpServletResponse response) {
        try {
            ErpExchangeApply exchangeApply = iErpExchangeApplyService.getById(id);
            String savePath = exchangeApply.getExchangeCertificate().replaceAll("/profile", "");

            String extension = "";
            String fileName = savePath.substring(savePath.lastIndexOf("/") + 1);
            if (fileName.contains(".")) {
                String[] arr = fileName.split("\\.");
                extension = "." + arr[arr.length - 1];
            }

            String showFileName = "附件-换汇记录【" + exchangeApply.getId() + "】" + extension;

            response.setCharacterEncoding("utf-8");
            response.setContentType("multipart/form-data");
            response.setHeader("Content-Disposition", "attachment;fileName=" + FileUtils.setFileDownloadHeader(request, showFileName));
            FileUtils.writeBytes(RuoYiConfig.getProfile() + savePath, response.getOutputStream());
        } catch (Exception e) {
            logger.error(e.toString());
        }
    }


}
