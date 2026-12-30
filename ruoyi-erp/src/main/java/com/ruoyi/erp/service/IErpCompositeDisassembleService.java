package com.ruoyi.erp.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.model.domain.ErpCompositeDisassemble;
import com.ruoyi.erp.form.ErpCompositeDisassembleForm;
import com.ruoyi.erp.form.ErpWarehouseProductsForm;
import com.ruoyi.model.DisassembleProductModel;
import com.ruoyi.model.ErpCompositeDisassembleModel;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * 复合商品拆装单Service接口
 *
 * @author ruoyi
 * @date 2021-12-08
 */
public interface IErpCompositeDisassembleService extends IService<ErpCompositeDisassemble> {

    List<ErpCompositeDisassembleModel> getModelListByForm(ErpCompositeDisassembleForm queryForm);

    boolean createCompositeDisassemble(ErpWarehouseProductsForm form, HttpServletRequest request);

    List<DisassembleProductModel> getDisassembleDetail(Long id);

    List<ErpCompositeDisassembleModel> getNewDisassembleList(List<ErpCompositeDisassembleModel> list);
}
