package com.ruoyi.erp.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.model.domain.ErpStockCheck;
import com.ruoyi.erp.form.ErpStockCheckForm;
import com.ruoyi.model.CheckDetailModel;
import com.ruoyi.model.CheckModel;
import com.ruoyi.model.ErpCheckRfidModel;
import com.ruoyi.model.ErpStockCheckModel;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpServletRequest;
import java.util.Date;
import java.util.List;

/**
 * 盘点单Service接口
 *
 * @author ruoyi
 * @date 2021-04-14
 */
public interface IErpStockCheckService extends IService<ErpStockCheck> {

    List<ErpStockCheckModel> getModelList(ErpStockCheckForm queryForm);

    @Transactional
    ErpStockCheck addCheck(Long warehouseId, String remark, Long creator);

    @Transactional
    ErpStockCheck addCheckForm(Long warehouseId, String remark, Long creator);

    List<CheckDetailModel> getCheckDetailModelByCheckId(CheckModel checkModel);

    List<CheckDetailModel> getCheckDetailModelByCheckIdPage(CheckModel checkModel);

    void deleteCheckForm(Long checkId);

    @Transactional
    void refresh(CheckModel checkModel);

    @Transactional
    void preservation(CheckModel checkModel);

    @Transactional
    void refuse(CheckModel checkModel, HttpServletRequest request);

    TableDataInfo getModelListByForm(ErpStockCheckForm queryForm);

    TableDataInfo getErpStockCheckDetailTableDataInfo(ErpStockCheckForm queryForm);

    Integer countCheckQuantity(Long checkId, Integer checkStatus);

    List<ErpCheckRfidModel> getCheckRfidModelList(Long checkId, Integer checkStatus, Date updateTime);

}
