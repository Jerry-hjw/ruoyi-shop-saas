package com.ruoyi.erp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.model.domain.ErpCompositeDisassemble;
import com.ruoyi.erp.form.ErpCompositeDisassembleForm;
import com.ruoyi.model.DisassembleProductModel;
import com.ruoyi.model.ErpCompositeDisassembleModel;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 复合商品拆装单Mapper接口
 *
 * @author ruoyi
 * @date 2021-12-08
 */
public interface ErpCompositeDisassembleMapper extends BaseMapper<ErpCompositeDisassemble> {

    List<ErpCompositeDisassembleModel> selectModelListByForm(ErpCompositeDisassembleForm queryForm);

    List<DisassembleProductModel> getDisassembleDetail(@Param("id") Long id);
}
