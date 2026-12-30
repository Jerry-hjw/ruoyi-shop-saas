package com.ruoyi.tx.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

import java.util.List;
import java.util.Arrays;

import com.ruoyi.common.utils.StringUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.tx.domain.TxTradeSubject;
import com.ruoyi.tx.service.ITxTradeSubjectService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 交易标管理Controller
 *
 * @author ruoyi
 * @date 2020-12-10
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/tx/subject" )
public class TxTradeSubjectController extends BaseController {

    private final ITxTradeSubjectService iTxTradeSubjectService;

    /**
     * 查询交易标管理列表
     */
    @PreAuthorize("@ss.hasPermi('tx:subject:list')")
    @GetMapping("/list")
    public TableDataInfo list(TxTradeSubject txTradeSubject)
    {
        startPage();
        LambdaQueryWrapper<TxTradeSubject> lqw = new LambdaQueryWrapper<TxTradeSubject>();
        if (txTradeSubject.getName() != null){
            lqw.like(TxTradeSubject::getName ,txTradeSubject.getName());
        }
        if (txTradeSubject.getDescription() != null){
            lqw.like(TxTradeSubject::getDescription ,txTradeSubject.getDescription());
        }
        if (txTradeSubject.getCommerceType() != null){
            lqw.like(TxTradeSubject::getCommerceType ,txTradeSubject.getCommerceType());
        }
        if (txTradeSubject.getCode() != null){
            lqw.like(TxTradeSubject::getCode ,txTradeSubject.getCode());
        }
        List<TxTradeSubject> list = iTxTradeSubjectService.list(lqw);
        return getDataTable(list);
    }

    /**
     * 导出交易标管理列表
     */
    @PreAuthorize("@ss.hasPermi('tx:subject:export')" )
    @GetMapping("/export" )
    public AjaxResult export(TxTradeSubject txTradeSubject) {
        LambdaQueryWrapper<TxTradeSubject> lqw = new LambdaQueryWrapper<TxTradeSubject>(txTradeSubject);
        List<TxTradeSubject> list = iTxTradeSubjectService.list(lqw);
        ExcelUtil<TxTradeSubject> util = new ExcelUtil<TxTradeSubject>(TxTradeSubject. class);
        return util.exportExcel(list, "subject" );
    }

    /**
     * 获取交易标管理详细信息
     */
    @PreAuthorize("@ss.hasPermi('tx:subject:query')" )
    @GetMapping(value = "/{id}" )
    public AjaxResult getInfo(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iTxTradeSubjectService.getById(id));
    }

    /**
     * 新增交易标管理
     */
    @PreAuthorize("@ss.hasPermi('tx:subject:add')" )
    @PostMapping
    public AjaxResult add(@RequestBody TxTradeSubject txTradeSubject) {
        return toAjax(iTxTradeSubjectService.save(txTradeSubject) ? 1 : 0);
    }

    /**
     * 修改交易标管理
     */
    @PreAuthorize("@ss.hasPermi('tx:subject:edit')" )
    @PutMapping
    public AjaxResult edit(@RequestBody TxTradeSubject txTradeSubject) {
        return toAjax(iTxTradeSubjectService.updateById(txTradeSubject) ? 1 : 0);
    }

    /**
     * 删除交易标管理
     */
    @PreAuthorize("@ss.hasPermi('tx:subject:remove')" )
    @DeleteMapping("/{ids}" )
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iTxTradeSubjectService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 交易标管理详细
     */
    @GetMapping(value = "/details/{id}" )
    public AjaxResult details(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iTxTradeSubjectService.getById(id));
    }
}
