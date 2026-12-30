package com.ruoyi.shop.handler;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.constant.HttpStatus;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.erp.common.enums.WarehouseProductsStatusEnum;
import com.ruoyi.model.domain.ErpWarehouseProducts;
import com.ruoyi.model.WarehouseProductsDetailModel;
import com.ruoyi.erp.service.IErpWarehouseProductsService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Component
public class ImportItemNoHandler extends Handler {

    private final Logger logger = LoggerFactory.getLogger(ImportItemNoHandler.class);

    @Autowired
    private IErpWarehouseProductsService erpWarehouseProductsService;

    public void handle(MultipartFile file,AjaxResult ajaxResult){
        try {
            //检查上传文件是否为空
            if (file == null || file.isEmpty()) {
                ajaxResult.put(AjaxResult.CODE_TAG, HttpStatus.ERROR);
                ajaxResult.put(AjaxResult.MSG_TAG, "请上传Execl文件");
                return;
            }
            //将文件转化为modelList
            ExcelUtil<WarehouseProductsDetailModel> util = new ExcelUtil<>(WarehouseProductsDetailModel.class);
            List<WarehouseProductsDetailModel> list = util.importExcel(file.getInputStream());
            //通过ID获取对应的rfid列表
            List<Long> ids = new ArrayList<>();
            for(WarehouseProductsDetailModel model:list){
                ids.add(model.getId());
            }
            List<ErpWarehouseProducts> erpWarehouseProductsList = erpWarehouseProductsService.list(new LambdaQueryWrapper<ErpWarehouseProducts>().in(ErpWarehouseProducts::getId,ids));
            List<ErpWarehouseProducts> inList = new ArrayList<>();
            Date now = new Date();
            for(ErpWarehouseProducts erpWarehouseProducts:erpWarehouseProductsList){
                //商品未入库则跳过
                if(WarehouseProductsStatusEnum.NOT_IN.getCode().equals(erpWarehouseProducts.getStatus())){
                    continue;
                }
                for(WarehouseProductsDetailModel model:list){
                    if(model.getId().equals(erpWarehouseProducts.getId())){
                        //货位号为空则跳过
                        if(StringUtils.isEmpty(model.getItemNo())){
                            break;
                        }
                        erpWarehouseProducts.setUpdateTime(now);
                        erpWarehouseProducts.setItemNo(model.getItemNo());
                        inList.add(erpWarehouseProducts);
                    }
                }
            }
            //最后更新数据
            if(inList.size()>0){
                erpWarehouseProductsService.updateBatchById(erpWarehouseProductsList);
            }
            ajaxResult.put(AjaxResult.CODE_TAG, HttpStatus.SUCCESS);
            ajaxResult.put(AjaxResult.MSG_TAG, "导入成功");
        }catch (Exception e){
            logger.error(ExceptionUtils.getStackTrace(e));
            ajaxResult.put(AjaxResult.CODE_TAG, HttpStatus.ERROR);
            ajaxResult.put(AjaxResult.MSG_TAG, e.getMessage());
        }
    }

}




