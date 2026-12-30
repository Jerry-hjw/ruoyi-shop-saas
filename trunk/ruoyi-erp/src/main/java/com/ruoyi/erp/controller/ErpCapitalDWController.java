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
import com.ruoyi.erp.common.enums.ErpCapitalDwStatusEnums;
import com.ruoyi.erp.common.exception.lockRecordFailException;
import com.ruoyi.model.ErpCapitalDWPNHModel;
import com.ruoyi.model.domain.ErpCapitalDW;
import com.ruoyi.model.ErpCapitalDWModel;
import com.ruoyi.model.ErpCapitalDWSGModel;
import com.ruoyi.model.ErpCapitalOutlayModel;
import com.ruoyi.erp.service.IErpCapitalDWService;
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
 * 资金池：存款/提现單Controller
 *
 * @author ruoyi
 * @date 2023-02-15
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/erp/capitalDW")
public class ErpCapitalDWController extends BaseController {

    private final IErpCapitalDWService iErpCapitalDWService;
    private final TokenService tokenService;

    /**
     * 查询资金池：存款/提现單列表
     */
    @PreAuthorize("@ss.hasPermi('erp:capitalDw:list')")
    @GetMapping("/list")
    public TableDataInfo list(ErpCapitalDWModel erpCapitalDW) {
        startPage();
        List<ErpCapitalDWModel> list = iErpCapitalDWService.getListByQuery(erpCapitalDW);
        return getDataTable(list);
    }

    /**
     * 导出资金池：存款/提现單列表
     */
//    @PreAuthorize("@ss.hasPermi('erp:capitalDw:export')")
    @Log(title = "资金池：存款/提现單", businessType = BusinessType.EXPORT)
    @GetMapping("/export")
    public AjaxResult export(ErpCapitalDWModel erpCapitalDW) {
        AjaxResult result;
        if (erpCapitalDW.getAdjustType() == 1) {
            List<ErpCapitalDWModel> list = iErpCapitalDWService.getListByQuery(erpCapitalDW);
            if ("SG".equals(super.platformType)) {

                ExcelUtil<ErpCapitalDWSGModel> util = new ExcelUtil<>(ErpCapitalDWSGModel.class);
                ErpCapitalDWSGModel erpCapitalDWSGModel;
                ArrayList<ErpCapitalDWSGModel> sgList = new ArrayList<>();
                for (ErpCapitalDWModel item : list) {
                    erpCapitalDWSGModel = new ErpCapitalDWSGModel();
                    BeanUtils.copyProperties(item, erpCapitalDWSGModel);
                    sgList.add(erpCapitalDWSGModel);
                }
                return util.exportExcel(sgList, "capitalDw");
            }else if ("PNH".equals(super.platformType)) {

                ExcelUtil<ErpCapitalDWPNHModel> util = new ExcelUtil<>(ErpCapitalDWPNHModel.class);
                ErpCapitalDWPNHModel model;
                ArrayList<ErpCapitalDWPNHModel> sgList = new ArrayList<>();
                for (ErpCapitalDWModel item : list) {
                    model = new ErpCapitalDWPNHModel();
                    BeanUtils.copyProperties(item, model);
                    sgList.add(model);
                }
                return util.exportExcel(sgList, "capitalDw");
            }else{
                ExcelUtil<ErpCapitalDWModel> util = new ExcelUtil<>(ErpCapitalDWModel.class);
                return util.exportExcel(list, "capitalDw");
            }

        }else{
            List<ErpCapitalOutlayModel> list = iErpCapitalDWService.getListOutlay(erpCapitalDW);
            ExcelUtil<ErpCapitalOutlayModel> util = new ExcelUtil<>(ErpCapitalOutlayModel.class);
            return util.exportExcel(list, "capitalOutlay");
        }
    }

    /**
     * 获取资金池：存款/提现單详细信息
     */
//    @PreAuthorize("@ss.hasPermi('erp:capitalDw:list')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id) {
        return AjaxResult.success(iErpCapitalDWService.getDetailsById(id));
    }

    /**
     * 新增资金池：存款/提现單
     */
//    @PreAuthorize("@ss.hasPermi('erp:capitalDw:add')")
    @Log(title = "资金池：存款/提现單", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ErpCapitalDW erpCapitalDW, HttpServletRequest request) {
        LoginUser loginUser = tokenService.getLoginUser(request);
        erpCapitalDW.setCreator(loginUser.getUser().getId());
        erpCapitalDW.setCreateTime(new Date());
        erpCapitalDW.setStatus(ErpCapitalDwStatusEnums.PENDING_APPROVAL.getCode());
        return toAjax(iErpCapitalDWService.save(erpCapitalDW) ? 1 : 0);
    }

    /**
     * 修改资金池：存款/提现單
     */
//    @PreAuthorize("@ss.hasPermi('erp:capitalDw:edit')")
    @Log(title = "资金池：存款/提现單", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ErpCapitalDW erpCapitalDW) {
        ErpCapitalDW obj = iErpCapitalDWService.getById(erpCapitalDW.getId());
        if (!obj.getStatus().equals(ErpCapitalDwStatusEnums.PENDING_APPROVAL.getCode())) {
            throw  new RuntimeException("该状态不支持修改，请检查！");
        }
        return toAjax(iErpCapitalDWService.updateById(erpCapitalDW) ? 1 : 0);
    }

    /**
     * 删除资金池：存款/提现單
     */
//    @PreAuthorize("@ss.hasPermi('erp:capitalDw:remove')")
    @Log(title = "资金池：存款/提现單", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iErpCapitalDWService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }


    /**
     * 审批
     */
//    @PreAuthorize("@ss.hasPermi('erp:capitalDw:approve')")
    @Log(title = "【审批】", businessType = BusinessType.UPDATE)
    @PutMapping("/approve")
    public AjaxResult approve(@RequestBody ErpCapitalDWModel erpCapitalDW, HttpServletRequest request) {

        LoginUser loginUser = tokenService.getLoginUser(request);
        erpCapitalDW.setApprover(loginUser.getUser().getId());
        try {
            CapitalPoolResultEnums result= iErpCapitalDWService.doApprove(erpCapitalDW);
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
//    @PreAuthorize("@ss.hasPermi('erp:capitalDw:file')")
    @Log(title = "【上传凭证】", businessType = BusinessType.UPDATE)
    @PutMapping("/upload")
    public AjaxResult uploadPic(ErpCapitalDWModel erpCapitalDW, MultipartFile file, HttpServletRequest request) {

        try {
            if (file != null) {
                LoginUser loginUser = tokenService.getLoginUser(request);
                String path = FileUploadUtils.upload(RuoYiConfig.getProfile(), file).replace("//", "/");
                erpCapitalDW.setTransferCertificate(path);
                erpCapitalDW.setExecutor(loginUser.getUser().getId());
            }
            return toAjax(iErpCapitalDWService.doUploadPic(erpCapitalDW));
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            return AjaxResult.error(e.getMessage());
        }

    }


    /**
     * 复核
     */
//    @PreAuthorize("@ss.hasPermi('erp:capitalDw:auditor')")
    @Log(title = "【复核】", businessType = BusinessType.UPDATE)
    @PutMapping("/auditor")
    public AjaxResult auditor(@RequestBody ErpCapitalDWModel erpCapitalDW, HttpServletRequest request) {

        LoginUser loginUser = tokenService.getLoginUser(request);
        erpCapitalDW.setAuditor(loginUser.getUser().getId());
        try {
            CapitalPoolResultEnums result=  iErpCapitalDWService.doAuditor(erpCapitalDW);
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


//    @PreAuthorize("@ss.hasPermi('erp:capitalDw:cancel')")
    @Log(title = "【中止】", businessType = BusinessType.UPDATE)
    @PutMapping("/cancel")
    public AjaxResult cancel(@RequestBody ErpCapitalDWModel erpCapitalDW) {

        try {
            CapitalPoolResultEnums result=  iErpCapitalDWService.doCancel(erpCapitalDW);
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
//    @PreAuthorize("@ss.hasPermi('erp:capitalDw:file')")
    @GetMapping(value = "/downloadCertificate")
    public void downloadAttachment(Long id, HttpServletRequest request, HttpServletResponse response) {
        try {
            ErpCapitalDW capitalDW = iErpCapitalDWService.getById(id);

            // /profile/2021/10/27/0c93778f-0c00-45ca-bb0b-31f3a047e5de.xlsx
            String savePath = capitalDW.getTransferCertificate().replaceAll("/profile", "");

            String extension = "";
            String fileName = savePath.substring(savePath.lastIndexOf("/") + 1);
            if (fileName.contains(".")) {
                String[] arr = fileName.split("\\.");
                extension = "." + arr[arr.length - 1];
            }
            String showFileName;
            if (capitalDW.getAdjustType() == 2) {
                showFileName = "附件-提现记录【" + capitalDW.getId() + "】" + extension;
            }else{
                showFileName = "附件-存款记录【" + capitalDW.getId() + "】" + extension;
            }
            response.setCharacterEncoding("utf-8");
            response.setContentType("multipart/form-data");
            response.setHeader("Content-Disposition", "attachment;fileName=" + FileUtils.setFileDownloadHeader(request, showFileName));
            FileUtils.writeBytes(RuoYiConfig.getProfile() + savePath, response.getOutputStream());
        } catch (Exception e) {
            logger.error(e.toString());
        }
    }


}
