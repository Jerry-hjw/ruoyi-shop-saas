package com.ruoyi.erp.controller;

import cn.afterturn.easypoi.excel.entity.TemplateExportParams;
import com.alibaba.fastjson.JSONArray;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.config.RuoYiConfig;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.core.redis.CacheUtil;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.excel.ExportExcelForTemplateUtils;
import com.ruoyi.common.utils.file.FileUploadUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.erp.common.constant.CacheKeyConstant;
import com.ruoyi.erp.common.enums.StockOutTypeEnum;
import com.ruoyi.model.domain.ErpStockOut;
import com.ruoyi.model.DeliveryModel;
import com.ruoyi.model.StockOutModel;
import com.ruoyi.erp.service.IErpStockOutService;
import com.ruoyi.framework.web.service.TokenService;
import com.ruoyi.system.service.ISysConfigService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.util.*;

/**
 * 【出仓】Controller
 *
 * @author ruoyi
 * @date 2021-04-12
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/erp/out")
public class ErpStockOutController extends BaseController {

    private static final Logger log = LoggerFactory.getLogger(ErpStockOutController.class);

    @Qualifier("erpStockOutService")
    private final IErpStockOutService erpStockOutService;

    @Qualifier("erpTakeSelfStockOutService")
    private final IErpStockOutService erpTakeSelfStockOutService;

    private final TokenService tokenService;

    private final ISysConfigService sysConfigService;


    /**
     * 查询【出仓】列表
     */
    @PreAuthorize("@ss.hasPermi('erp:out:list')")
    @GetMapping("/list")
    public TableDataInfo list(StockOutModel queryModel) {
        startPage();
        List<StockOutModel> list = erpStockOutService.selectStockOutByPage(queryModel);
        return getDataTable(list);
    }


    /**
     * 出仓详情
     *
     * @param id
     */
    @RequestMapping(value = "/getStockOutById/{id}", method = {RequestMethod.GET})
    public AjaxResult getStockOutById(@PathVariable("id") Long id) {
        return AjaxResult.success(erpStockOutService.getStockOutById(id));
    }

    /**
     * 出仓详情
     *
     * @param id
     */
    @RequestMapping(value = "/getStockOutOvById/{id}", method = {RequestMethod.GET})
    public AjaxResult getStockOutOvById(@PathVariable("id") Long id) {
        return AjaxResult.success(erpTakeSelfStockOutService.getStockOutById(id));
    }


    /**
     * 新增出仓单
     */
    @PreAuthorize("@ss.hasPermi('erp:out:add')")
    @Log(title = "出仓单新增", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(StockOutModel stockOutModel, MultipartFile uploadFile, HttpServletRequest request) {
        try {
//    		CacheUtil.getLock(CacheKeyConstant.STOCK_OUT_ADD + request.getSession().getId());
            CacheUtil.getLock(CacheKeyConstant.STOCK_LOCK);

            if (StringUtils.isNotNull(uploadFile)) {
                String picture = FileUploadUtils.upload(RuoYiConfig.getProfile(), uploadFile).replace("//", "/");
                stockOutModel.setOtherFile(picture);
            } else {
                stockOutModel.setOtherFile(null);
            }

            LoginUser loginUser = tokenService.getLoginUser(request);
            stockOutModel.setCreator(loginUser.getUser().getId());
            if (stockOutModel.getStockOutType() == StockOutTypeEnum.SELF_PICKUP.getCode()) {
                erpTakeSelfStockOutService.createStockOut(stockOutModel);
            } else {
                erpStockOutService.createStockOut(stockOutModel);
            }

            return AjaxResult.success();
        } catch (Exception e) {
            log.info(e.getMessage(), e);
            return AjaxResult.error(e.getMessage());
        } finally {
//			CacheUtil.getLock(CacheKeyConstant.STOCK_OUT_ADD + request.getSession().getId());
            CacheUtil.unlock(CacheKeyConstant.STOCK_LOCK);
        }
    }

    /**
     * 导出出仓单列表
     */
    @PreAuthorize("@ss.hasPermi('erp:out:export')")
    @Log(title = "出仓单导出", businessType = BusinessType.EXPORT)
    @GetMapping("/export")
    public AjaxResult export(ErpStockOut erpStockOut) {
        LambdaQueryWrapper<ErpStockOut> lqw = new LambdaQueryWrapper<>(erpStockOut);
        List<ErpStockOut> list = erpStockOutService.list(lqw);
        ExcelUtil<ErpStockOut> util = new ExcelUtil<>(ErpStockOut.class);
        return util.exportExcel(list, "out");
    }

    /**
     * 获取出仓单详细信息
     */
    @PreAuthorize("@ss.hasPermi('erp:out:list')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id) {
        return AjaxResult.success(erpStockOutService.getById(id));
    }


    /**
     * 修改出仓单
     */
    @PreAuthorize("@ss.hasPermi('erp:out:edit')")
    @Log(title = "出仓单修改", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(StockOutModel stockOutModel, MultipartFile uploadFile) {
        try {


            if (StringUtils.isNotNull(uploadFile)) {
                String picture = FileUploadUtils.upload(RuoYiConfig.getProfile(), uploadFile).replace("//", "/");
                stockOutModel.setOtherFile(picture);
            }
            if (stockOutModel.getStockOutType() == StockOutTypeEnum.SELF_PICKUP.getCode()) {
                erpTakeSelfStockOutService.updateStockOut(stockOutModel);
            } else {
                erpStockOutService.updateStockOut(stockOutModel);
            }
            return AjaxResult.success();
        } catch (Exception e) {
            e.printStackTrace();
            return AjaxResult.error(e.getMessage());
        }
    }

    @PreAuthorize("@ss.hasPermi('erp:out:approve')")
    @Log(title = "出仓单审批", businessType = BusinessType.UPDATE)
    @GetMapping(value = "/approveStockOut")
    public AjaxResult approveStockOut(StockOutModel stockOutModel,
                                      HttpServletRequest request) {
        LoginUser loginUser = tokenService.getLoginUser(request);

        try {
//            CacheUtil.getLock(CacheKeyConstant.STOCK_OUT_APPROVE + request.getSession().getId());
            CacheUtil.getLock(CacheKeyConstant.STOCK_LOCK);
            stockOutModel.setApprover(loginUser.getUser().getId());
            if (stockOutModel.getStockOutType() == StockOutTypeEnum.SELF_PICKUP.getCode()) {
                erpTakeSelfStockOutService.approveStockOut(stockOutModel, null);
            } else {
                erpStockOutService.approveStockOut(stockOutModel, null);
            }
            return AjaxResult.success();
        } catch (Exception e) {
            log.info(e.getMessage(), e);
            return AjaxResult.error(e.getMessage());
        } finally {
//            CacheUtil.unlock(CacheKeyConstant.STOCK_OUT_APPROVE + request.getSession().getId());
            CacheUtil.unlock(CacheKeyConstant.STOCK_LOCK);
        }

    }

    /**
     * 删除出仓单
     */
    @PreAuthorize("@ss.hasPermi('erp:out:remove')")
    @Log(title = "出仓单", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) throws Exception {
        return toAjax(erpStockOutService.deleteStockOut(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 出仓单详细
     */
    @PreAuthorize("@ss.hasPermi('erp:out:list')")
    @GetMapping(value = "/details/{id}")
    public AjaxResult details(@PathVariable("id") Long id) {
        return AjaxResult.success(erpStockOutService.getById(id));
    }

    @Log(title = "出仓单编辑物流信息", businessType = BusinessType.UPDATE)
    @PostMapping(value = "/editExpress")
    public AjaxResult editExpress(@RequestParam(value = "file", required = false) MultipartFile[] file, StockOutModel stockOutModel, HttpServletRequest request) {
        try {
            //保存图片
            if (file.length > 0) {
                if (file.length > 3) {
                    throw new Exception("上传图片超过3张");
                }
                JSONArray array = new JSONArray();
                for (MultipartFile multipartFile : file) {
                    String picture = FileUploadUtils.upload(RuoYiConfig.getProfile(), multipartFile).replace("//", "/");
                    array.add(picture);
                }
                stockOutModel.setFiles(array);
            }
            erpStockOutService.editExpress(stockOutModel);
            // TODO: 2022/3/14 bo 添加短信发送
            return AjaxResult.success();
        } catch (Exception e) {
            e.printStackTrace();
            return AjaxResult.error();
        }
    }


    @GetMapping(value = "/getErpDetailListSizeLimit")
    public AjaxResult getErpDetailListSizeLimit() {

        int limitInt = 50;
        try {
            String limit = sysConfigService.getConfigValueByConfigKey("erp.detail.list.size.limit");
            if (!StringUtils.isBlank(limit)) {
                limitInt = Integer.parseInt(limit);
            }
        } catch (NumberFormatException e) {
            logger.info(e.getMessage(), e);
        }
        return AjaxResult.success("success", limitInt);
    }


    //已审批的出仓单取消
    @Log(title = "出仓单取消", businessType = BusinessType.UPDATE)
    @PreAuthorize("@ss.hasPermi('erp:out:cancel')")
    @PutMapping(value = "/cancel/{id}")
    public AjaxResult cancel(@PathVariable("id") Long id) {

        try {
            return toAjax(erpStockOutService.cancelStockOut(id) ? 1 : 0);
        } catch (Exception e) {
            logger.info(e.getMessage(), e);
            return AjaxResult.error(e.getMessage());
        }
    }

    //已审批的出仓单取消 海外自提
    @Log(title = "出仓单取消", businessType = BusinessType.UPDATE)
    @PreAuthorize("@ss.hasPermi('erp:out:cancel')")
    @PutMapping(value = "/cancelOv")
    public AjaxResult cancelOv(StockOutModel queryModel) {

        try {
            if (queryModel.getStockOutType() != null && queryModel.getStockOutType() == StockOutTypeEnum.SELF_PICKUP.getCode()) {
                return toAjax(erpTakeSelfStockOutService.cancelStockOut(queryModel.getId()) ? 1 : 0);
            } else {
                return toAjax(erpStockOutService.cancelStockOut(queryModel.getId()) ? 1 : 0);
            }
        } catch (Exception e) {
            logger.info(e.getMessage(), e);
            return AjaxResult.error(e.getMessage());
        }
    }

    /**
     * 导出出仓单报表
     */
    @PreAuthorize("@ss.hasPermi('erp:out:exportReport')")
    @Log(title = "导出出仓单报表", businessType = BusinessType.EXPORT)
    @GetMapping("/exportReport/{id}")
    public AjaxResult exportReport(@PathVariable("id") Long id) {
        String sheetName = "出仓单" + DateFormatUtils.format(new Date(), "yyyyMMddHHmmss") + ".xlsx";
        String filePath = Objects.requireNonNull(getClass().getResource("/")).getPath() + "templates/出仓单.xlsx";
        TemplateExportParams templateExportParams = new TemplateExportParams(filePath);
        Map<String, Object> reportMap = erpStockOutService.getReportMap(id);
        ExportExcelForTemplateUtils.exportExcel(templateExportParams, reportMap, sheetName);
        return AjaxResult.success(sheetName);
    }

    @GetMapping("/waybillInfo/{id}")
    public AjaxResult getWaybillInfo(@PathVariable("id") Long id) {
        DeliveryModel waybillInfo = erpStockOutService.getDetailById(id);
        return AjaxResult.success(waybillInfo);
    }
}
