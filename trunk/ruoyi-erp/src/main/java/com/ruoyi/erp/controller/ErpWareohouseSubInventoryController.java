package com.ruoyi.erp.controller;

import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.model.ErpSubInventoryModel;
import com.ruoyi.erp.service.IErpSubInventoryHistoryService;
import com.ruoyi.erp.service.IErpSubInventoryService;
import com.ruoyi.erp.util.ErpCommonUtil;
import com.ruoyi.framework.web.service.SysPermissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.List;

/**
 * 子仓库库存Controller
 *
 * @author ruoyi
 * @date 2021-04-13
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/erp/warehouseSubInventory")
public class ErpWareohouseSubInventoryController extends BaseController {

    private final IErpSubInventoryService iErpSubInventoryService;
    private final IErpSubInventoryHistoryService erpSubInventoryHistoryService;
    private final SysPermissionService sysPermissionService;

    /**
     * 查询库存列表
     */
    @PreAuthorize("@ss.hasPermi('erp:subinventory:list')")
    @GetMapping("/list")
    public TableDataInfo list(ErpSubInventoryModel queryModel) {
        startPage();
        List<ErpSubInventoryModel> list = iErpSubInventoryService.selectList(queryModel);
        return getDataTable(list);
    }

    /**
     * 导出库存列表
     */
    @PreAuthorize("@ss.hasPermi('erp:subinventory:export')")
    @Log(title = "库存", businessType = BusinessType.EXPORT)
    @GetMapping("/export")
    public AjaxResult export(ErpSubInventoryModel queryModel, HttpServletRequest request) {

        boolean isShowCostPrice = sysPermissionService.checkPermi("erp:costPrice:view");

        List<ErpSubInventoryModel> list = iErpSubInventoryService.selectList(queryModel);


        for (ErpSubInventoryModel detail : list) {
            if (StringUtils.isNotBlank(detail.getProductSku())) {
                detail.setProductSku(ErpCommonUtil.getSpecStringBySpData(detail.getProductSku()));
            }
            detail.setLastCheckQuantity(detail.getLastCheckQuantity() + detail.getLastCheckLockQuantity() + detail.getLastCheckConstituteQuantity());
            detail.setTotalQuantity(detail.getStockQuantity() + detail.getLockQuantity() + (detail.getConstituteQuantity() == null ? 0 : detail.getConstituteQuantity()));

            if (!isShowCostPrice) {//无权限查看成本价
                detail.setSingleCostPrice(BigDecimal.ZERO);
                detail.setUnitCost(BigDecimal.ZERO);
                detail.setProductPrice(BigDecimal.ZERO);
                detail.setAgentPrice(BigDecimal.ZERO);
                detail.setSecAgentPrice(BigDecimal.ZERO);
                detail.setRegionalAgentPrice(BigDecimal.ZERO);
                detail.setProvincialAgentPrice(BigDecimal.ZERO);

            }
        }
        ExcelUtil<ErpSubInventoryModel> util = new ExcelUtil<>(ErpSubInventoryModel.class);
        return util.exportExcel(list, "subInventory");
    }

    /**
     * 获取库存详细信息
     */
    @PreAuthorize("@ss.hasPermi('erp:subinventory:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id) {
        return AjaxResult.success(iErpSubInventoryService.getById(id));
    }


}
