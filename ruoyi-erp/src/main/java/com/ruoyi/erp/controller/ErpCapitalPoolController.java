package com.ruoyi.erp.controller;

import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.model.ErpCapitalPoolSummaryPNHModel;
import com.ruoyi.model.domain.ErpCapitalPool;
import com.ruoyi.model.domain.ErpCapitalPoolPNH;
import com.ruoyi.model.domain.ErpCapitalPoolSG;
import com.ruoyi.model.ErpCapitalPoolSummaryModel;
import com.ruoyi.model.ErpCapitalPoolSummarySGModel;
import com.ruoyi.erp.service.IErpCapitalPoolService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 资金池Controller
 *
 * @author ruoyi
 * @date 2023-02-14
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/erp/capitalPool")
public class ErpCapitalPoolController extends BaseController {

    private final IErpCapitalPoolService iErpCapitalPoolService;


    @Value("${common.platformType:HK}")
    private String platformType;

    /**
     * 查询资金池列表
     */
    @PreAuthorize("@ss.hasPermi('erp:capitalPool:list')")
    @GetMapping("/list")
    public TableDataInfo list(ErpCapitalPool erpCapitalPool) {
        startPage();
        List<ErpCapitalPool> list = iErpCapitalPoolService.selectList(erpCapitalPool);
//        List<ErpCapitalPoolSummaryModel> sList = iErpCapitalPoolService.summaryList();
        return getDataTable(list);
    }

    /**
     * 查询资金池列表
     */
    //@PreAuthorize("@ss.hasPermi('erp:capitalPool:summary')")
    @GetMapping("/summary")
    public TableDataInfo summary() {
        List<ErpCapitalPoolSummaryModel> sList = iErpCapitalPoolService.summaryList();
        return getDataTable(sList);
    }




    /**
     * 导出资金池列表
     */
    @PreAuthorize("@ss.hasPermi('erp:capitalPool:export')")
    @Log(title = "资金池", businessType = BusinessType.EXPORT)
    @GetMapping("/export")
    public AjaxResult export(ErpCapitalPool erpCapitalPool) {
        List<ErpCapitalPool> list = iErpCapitalPoolService.selectList(erpCapitalPool);
        for (ErpCapitalPool capitalPool : list) {
            if (capitalPool.getCurrency().equals(platformCurrency)){
                capitalPool.setExchangeRate(BigDecimal.ONE);
            }
        }

        AjaxResult result1;
        AjaxResult result2;
        if(platformType.equals("SG")){
            List<ErpCapitalPoolSG> sgList = new ArrayList<>();
            ErpCapitalPoolSG sgPool;
            for(ErpCapitalPool pool: list){
                sgPool = new ErpCapitalPoolSG();
                BeanUtils.copyProperties(pool, sgPool);
                sgList.add(sgPool);
            }
            ExcelUtil<ErpCapitalPoolSG> util = new ExcelUtil<>(ErpCapitalPoolSG.class);
            result1 = util.exportExcel(sgList, "erpCapitalPool");

            List<ErpCapitalPoolSummaryModel> sList = iErpCapitalPoolService.summaryList();
            List<ErpCapitalPoolSummarySGModel> sgModelList = new ArrayList<>();
            ErpCapitalPoolSummarySGModel model;
            for(ErpCapitalPoolSummaryModel m: sList){
                model = new ErpCapitalPoolSummarySGModel();
                BeanUtils.copyProperties(m, model);
                sgModelList.add(model);
            }
            ExcelUtil<ErpCapitalPoolSummarySGModel> sUtil = new ExcelUtil<>(ErpCapitalPoolSummarySGModel.class);
            result2 = sUtil.exportExcel(sgModelList, "summaryList");
        } else if(platformType.equals("PNH")){
            List<ErpCapitalPoolPNH> sgList = new ArrayList<>();
            ErpCapitalPoolPNH sgPool;
            for(ErpCapitalPool pool: list){
                sgPool = new ErpCapitalPoolPNH();
                BeanUtils.copyProperties(pool, sgPool);
                sgList.add(sgPool);
            }
            ExcelUtil<ErpCapitalPoolPNH> util = new ExcelUtil<>(ErpCapitalPoolPNH.class);
            result1 = util.exportExcel(sgList, "erpCapitalPool");

            List<ErpCapitalPoolSummaryModel> sList = iErpCapitalPoolService.summaryList();
            List<ErpCapitalPoolSummaryPNHModel> sgModelList = new ArrayList<>();
            ErpCapitalPoolSummaryPNHModel model;
            for(ErpCapitalPoolSummaryModel m: sList){
                model = new ErpCapitalPoolSummaryPNHModel();
                BeanUtils.copyProperties(m, model);
                sgModelList.add(model);
            }
            ExcelUtil<ErpCapitalPoolSummaryPNHModel> sUtil = new ExcelUtil<>(ErpCapitalPoolSummaryPNHModel.class);
            result2 = sUtil.exportExcel(sgModelList, "summaryList");
        }else {
            ExcelUtil<ErpCapitalPool> util = new ExcelUtil<>(ErpCapitalPool.class);
            result1 = util.exportExcel(list, "erpCapitalPool");
            List<ErpCapitalPoolSummaryModel> sList = iErpCapitalPoolService.summaryList();
            ExcelUtil<ErpCapitalPoolSummaryModel> sUtil = new ExcelUtil<>(ErpCapitalPoolSummaryModel.class);
            result2 = sUtil.exportExcel(sList, "summaryList");
        }

        List<AjaxResult> result=new ArrayList<>();
        result.add(result1);
        result.add(result2);
        return AjaxResult.success(result);
    }

    /**
     * 导出资金池列表
     */
    @PreAuthorize("@ss.hasPermi('erp:capitalPool:export')")
    @Log(title = "资金池", businessType = BusinessType.EXPORT)
    @GetMapping("/export1")
    public AjaxResult export1(ErpCapitalPool erpCapitalPool) {
        List<ErpCapitalPoolSummaryModel> sList = iErpCapitalPoolService.summaryList();
        ExcelUtil<ErpCapitalPoolSummaryModel> sUtil = new ExcelUtil<>(ErpCapitalPoolSummaryModel.class);
       // AjaxResult result2 = sUtil.exportExcel(sList, "summaryList");
        return sUtil.exportExcel(sList, "summaryList");
    }


    /**
     * 获取资金池详细信息
     */
    @PreAuthorize("@ss.hasPermi('erp:capitalPool:list')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id) {
        return AjaxResult.success(iErpCapitalPoolService.getById(id));
    }

    /**
     * 新增资金池
     */
    @PreAuthorize("@ss.hasPermi('erp:capitalPool:add')")
    @Log(title = "资金池", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ErpCapitalPool erpCapitalPool) {
           Boolean result =  iErpCapitalPoolService.checkAccountNo(null,erpCapitalPool.getAccountId());
            if (result) {
                return AjaxResult.error("银行账号已存在，请勿重复输入！");
            }
        erpCapitalPool.setLockBalance(BigDecimal.ZERO);
        erpCapitalPool.setBalance(BigDecimal.ZERO);
        if (erpCapitalPool.getCurrency().equals(platformCurrency)){
            erpCapitalPool.setExchangeRate(BigDecimal.ONE);
        }else{
            erpCapitalPool.setExchangeRate(BigDecimal.ZERO);
        }

        return toAjax(iErpCapitalPoolService.save(erpCapitalPool) ? 1 : 0);
    }

    /**
     * 修改资金池
     */
    @PreAuthorize("@ss.hasPermi('erp:capitalPool:edit')")
    @Log(title = "资金池", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ErpCapitalPool erpCapitalPool) {
        return toAjax(iErpCapitalPoolService.updateErpCapitalPool(erpCapitalPool) ? 1 : 0);
    }

    /**
     * 删除资金池
     */
    @PreAuthorize("@ss.hasPermi('erp:capitalPool:remove')")
    @Log(title = "资金池", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        for (Long id : ids) {
            ErpCapitalPool erpCapitalPool = iErpCapitalPoolService.getById(id);
            if (erpCapitalPool.getBalance().compareTo(BigDecimal.ZERO) > 0
                    || erpCapitalPool.getLockBalance().compareTo(BigDecimal.ZERO) > 0) {
                return AjaxResult.error("当前账户还存在余额，不允许删除");
            }
        }
        return toAjax(iErpCapitalPoolService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

}
