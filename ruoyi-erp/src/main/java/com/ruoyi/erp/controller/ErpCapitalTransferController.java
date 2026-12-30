package com.ruoyi.erp.controller;

import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.config.RuoYiConfig;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.file.FileUploadUtils;
import com.ruoyi.common.utils.file.FileUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.erp.common.enums.CapitalPoolResultEnums;
import com.ruoyi.erp.common.enums.ErpCapitalTransferStatusEnums;
import com.ruoyi.erp.common.exception.lockRecordFailException;
import com.ruoyi.model.domain.ErpCapitalTransfer;
import com.ruoyi.model.ErpCapitalTransferModel;
import com.ruoyi.erp.service.IErpCapitalTransferService;
import com.ruoyi.framework.web.service.TokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * 资金池：转账Controller
 *
 * @author ruoyi
 * @date 2023-02-15
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/erp/capitalTransfer")
public class ErpCapitalTransferController extends BaseController {

    private final IErpCapitalTransferService iErpCapitalTransferService;
    private final TokenService tokenService;

    /**
     * 查询资金池：转账列表
     */
    @PreAuthorize("@ss.hasPermi('erp:capitalTransfer:list')")
    @GetMapping("/list")
    public TableDataInfo list(ErpCapitalTransferModel model) {
        startPage();
        List<ErpCapitalTransferModel> list = iErpCapitalTransferService.getListByQuery(model);
        return getDataTable(list);
    }

    /**
     * 导出资金池：转账列表
     */
    @PreAuthorize("@ss.hasPermi('erp:capitalTransfer:export')" )
    @Log(title = "资金池：转账", businessType = BusinessType.EXPORT)
    @GetMapping("/export")
    public AjaxResult export(ErpCapitalTransferModel model) {
        List<ErpCapitalTransferModel> list = iErpCapitalTransferService.getListByQuery(model);
        ExcelUtil<ErpCapitalTransferModel> util = new ExcelUtil<>(ErpCapitalTransferModel.class);
        return util.exportExcel(list, "capitalTransfer");
    }

    /**
     * 获取资金池：转账详细信息
     */
    @PreAuthorize("@ss.hasPermi('erp:capitalTransfer:view')" )
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id) {
        return AjaxResult.success(iErpCapitalTransferService.getDetailsById(id));
    }

    /**
     * 新增资金池：转账
     */
    @PreAuthorize("@ss.hasPermi('erp:capitalTransfer:add')" )
    @Log(title = "资金池：转账", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ErpCapitalTransfer erpCapitalTransfer, HttpServletRequest request) {
        LoginUser loginUser = tokenService.getLoginUser(request);
        erpCapitalTransfer.setCreator(loginUser.getUser().getId());
        erpCapitalTransfer.setCreateTime(new Date());
        erpCapitalTransfer.setStatus(ErpCapitalTransferStatusEnums.PENDING_APPROVAL.getCode());
        return toAjax(iErpCapitalTransferService.save(erpCapitalTransfer) ? 1 : 0);
    }

    /**
     * 修改资金池：转账
     */
    @PreAuthorize("@ss.hasPermi('erp:capitalTransfer:edit')" )
    @Log(title = "资金池：转账", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ErpCapitalTransfer erpCapitalTransfer) {

        ErpCapitalTransfer obj = iErpCapitalTransferService.getById(erpCapitalTransfer.getId());
        if (!obj.getStatus().equals(ErpCapitalTransferStatusEnums.PENDING_APPROVAL.getCode())) {
            throw  new RuntimeException("该状态不支持修改，请检查！");
        }
        return toAjax(iErpCapitalTransferService.updateById(erpCapitalTransfer) ? 1 : 0);
    }

    /**
     * 删除资金池：转账
     */
    @PreAuthorize("@ss.hasPermi('erp:capitalTransfer:remove')" )
    @Log(title = "资金池：转账", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iErpCapitalTransferService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 审批
     */
    @PreAuthorize("@ss.hasPermi('erp:capitalTransfer:approve')")
    @Log(title = "【审批】", businessType = BusinessType.UPDATE)
    @PutMapping("/approve")
    public AjaxResult approve(@RequestBody ErpCapitalTransferModel model, HttpServletRequest request) {

        LoginUser loginUser = tokenService.getLoginUser(request);
        model.setApprover(loginUser.getUser().getId());
        try {
            CapitalPoolResultEnums result=  iErpCapitalTransferService.doApprove(model);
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
    @PreAuthorize("@ss.hasPermi('erp:capitalTransfer:upload')")
    @Log(title = "【上传凭证】", businessType = BusinessType.UPDATE)
    @PutMapping("/upload")
    public AjaxResult uploadPic(ErpCapitalTransferModel model, MultipartFile file, HttpServletRequest request) {

        try {
          if (file != null) {
                LoginUser loginUser = tokenService.getLoginUser(request);
                String path = FileUploadUtils.upload(RuoYiConfig.getProfile(), file).replace("//", "/");
                model.setTransferCertificate(path);
              model.setExecutor(loginUser.getUser().getId());
            }
            return toAjax(iErpCapitalTransferService.doUploadPic(model));
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            return AjaxResult.error(e.getMessage());
        }

    }


    /**
     * 复核
     */
    @PreAuthorize("@ss.hasPermi('erp:capitalTransfer:auditor')")
    @Log(title = "【复核】", businessType = BusinessType.UPDATE)
    @PutMapping("/auditor")
    public AjaxResult auditor(@RequestBody ErpCapitalTransferModel model, HttpServletRequest request) {

        LoginUser loginUser = tokenService.getLoginUser(request);
        model.setAuditor(loginUser.getUser().getId());
        try {
            CapitalPoolResultEnums result=  iErpCapitalTransferService.doAuditor(model);
            if (Objects.requireNonNull(result) == CapitalPoolResultEnums.SUCCESS) {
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

    @PreAuthorize("@ss.hasPermi('erp:capitalTransfer:cancel')")
    @Log(title = "【中止】", businessType = BusinessType.UPDATE)
    @PutMapping("/cancel")
    public AjaxResult discontinue(@RequestBody ErpCapitalTransferModel model) {
        try {
            CapitalPoolResultEnums result=iErpCapitalTransferService.doCancel(model);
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
    @PreAuthorize("@ss.hasPermi('erp:capitalTransfer:download')")
    @GetMapping(value = "/downloadCertificate")
    public void downloadAttachment(Long id, HttpServletRequest request, HttpServletResponse response) {
        try {
            ErpCapitalTransfer erpCapitalTransfer = iErpCapitalTransferService.getById(id);
            String savePath = erpCapitalTransfer.getTransferCertificate().replaceAll("/profile", "");

            String extension = "";
            String fileName = savePath.substring(savePath.lastIndexOf("/") + 1);
            if (fileName.contains(".")) {
                String[] arr = fileName.split("\\.");
                extension = "." + arr[arr.length - 1];
            }

            String showFileName = "附件-转账记录【" + erpCapitalTransfer.getId() + "】" + extension;

            response.setCharacterEncoding("utf-8");
            response.setContentType("multipart/form-data");
            response.setHeader("Content-Disposition", "attachment;fileName=" + FileUtils.setFileDownloadHeader(request, showFileName));
            FileUtils.writeBytes(RuoYiConfig.getProfile() + savePath, response.getOutputStream());
        } catch (Exception e) {
            logger.error(e.toString());
        }
    }

}
