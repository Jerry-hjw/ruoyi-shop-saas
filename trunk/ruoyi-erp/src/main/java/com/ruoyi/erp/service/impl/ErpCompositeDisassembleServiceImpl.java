package com.ruoyi.erp.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.redis.CacheUtil;
import com.ruoyi.erp.common.constant.CacheKeyConstant;
import com.ruoyi.erp.common.enums.*;
import com.ruoyi.model.domain.ErpCompositeDisassemble;
import com.ruoyi.model.domain.ErpStockIn;
import com.ruoyi.model.domain.ErpWarehouseProducts;
import com.ruoyi.erp.form.ErpCompositeDisassembleForm;
import com.ruoyi.erp.form.ErpWarehouseProductsForm;
import com.ruoyi.erp.handler.InventoryHandler;
import com.ruoyi.erp.handler.SubInventoryHandler;
import com.ruoyi.erp.mapper.ErpCompositeDisassembleMapper;
import com.ruoyi.model.DisassembleProductModel;
import com.ruoyi.model.ErpCompositeDisassembleModel;
import com.ruoyi.erp.service.IErpCompositeDisassembleService;
import com.ruoyi.erp.service.IErpStockInService;
import com.ruoyi.erp.service.IErpWarehouseProductsService;
import com.ruoyi.erp.tools.RfidStatusLogTools;
import com.ruoyi.framework.web.service.TokenService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

/**
 * 复合商品拆装单Service业务层处理
 *
 * @author ruoyi
 * @date 2021-12-08
 */
@Service
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class ErpCompositeDisassembleServiceImpl extends ServiceImpl<ErpCompositeDisassembleMapper, ErpCompositeDisassemble> implements IErpCompositeDisassembleService {

    private static final Logger log = LoggerFactory.getLogger(ErpCompositeDisassembleServiceImpl.class);
    private final ErpCompositeDisassembleMapper compositeDisassembleMapper;

    private final TokenService tokenService;
    private final IErpWarehouseProductsService warehouseProductsService;
    private final IErpStockInService erpStockInService;
    private final RfidStatusLogTools rfidStatusLogTools;
    private final InventoryHandler inventoryHandler;
    private final SubInventoryHandler subInventoryHandler;

    @Override
    public List<ErpCompositeDisassembleModel> getModelListByForm(ErpCompositeDisassembleForm queryForm) {
        if (queryForm.getBeginTime() != null) {
            queryForm.setBeginTime(DateUtils.truncate(queryForm.getBeginTime(), Calendar.DATE));
        }
        if (queryForm.getEndTime() != null) {
            queryForm.setEndTime(DateUtils.ceiling(queryForm.getEndTime(), Calendar.DATE));
        }
        return this.compositeDisassembleMapper.selectModelListByForm(queryForm);
    }

    @Override
    public boolean createCompositeDisassemble(ErpWarehouseProductsForm form, HttpServletRequest request) {
        // ① 校验RFID
        if (StringUtils.isBlank(form.getRfid())) {
            throw new RuntimeException("复合商品不能为空");
        }
        ErpWarehouseProducts warehouseProducts = this.warehouseProductsService.getByRfid(form.getRfid());
        if (warehouseProducts == null) {
            throw new RuntimeException("找不到复合商品，RFID为：" + form.getRfid());
        }

        // ② 检查否有重复的单
        List<ErpCompositeDisassemble> oldFormList = super.list(new LambdaQueryWrapper<ErpCompositeDisassemble>()
                .eq(ErpCompositeDisassemble::getCompositeWarehouseProductId, warehouseProducts.getId())
                .eq(ErpCompositeDisassemble::getStatus, Arrays.asList(
                        ErpCompositeDisassembleStatusEnum.CREATED.getCode(),
                        ErpCompositeDisassembleStatusEnum.APPROVED.getCode()))
        );
        if (oldFormList != null && oldFormList.size() > 0) {
            throw new RuntimeException("该复合商品的拆装单已存在");
        }

        // ③ 新建拆装单
        ErpCompositeDisassemble newForm = new ErpCompositeDisassemble();
        newForm.setCreateTime(new Date());
        newForm.setCompositeProductId(warehouseProducts.getProductId());
        newForm.setUintId(warehouseProducts.getUnitId());
        newForm.setCompositeWarehouseProductId(warehouseProducts.getId());
        newForm.setWarehouseId(warehouseProducts.getWarehouseId());
        newForm.setWarehouseSubId(warehouseProducts.getWarehouseSubId());
        newForm.setOperatorId(this.tokenService.getLoginUser(request).getUser().getId());
        newForm.setStatus(ErpCompositeDisassembleStatusEnum.CREATED.getCode());

        // ④ 持久化
        boolean saveResult = super.save(newForm);

        // ⑤ 将RFID变为已冻结
        try {
            CacheUtil.getLock(CacheKeyConstant.WAREHOUSE_PRODUCT_UPDATE);
            log.info("加锁成功:" + CacheKeyConstant.WAREHOUSE_PRODUCT_UPDATE);
            Long logId = this.rfidStatusLogTools.save(warehouseProducts, "复合商品拆装新建单前(原)", RfidStatusLogOperateTypeEnum.COMPOSITE_PRODUCT_DISASSEMBLY.getCode(), null);
            warehouseProducts.setStatus(WarehouseProductsStatusEnum.LOCKED.getCode());
            //复合商品RFID设置为不可被替换
            warehouseProducts.setIsReplace(WarehouseProductReplaceEnum.NO_REPLACE.getCode());
            warehouseProducts.setUpdateTime(new Date());
            this.warehouseProductsService.updateById(warehouseProducts);
            this.rfidStatusLogTools.save(warehouseProducts, "复合商品拆装新建单后(新)", RfidStatusLogOperateTypeEnum.COMPOSITE_PRODUCT_DISASSEMBLY.getCode(), null, logId);
        } catch (Exception e) {
            log.info(e.getMessage(), e);
        } finally {
            CacheUtil.unlock(CacheKeyConstant.WAREHOUSE_PRODUCT_UPDATE);
            log.info("返回解锁:" + CacheKeyConstant.WAREHOUSE_PRODUCT_UPDATE);
        }

        try {
            // ⑥ 修改库存并出流水
            this.inventoryHandler.updateInventoryAndCreateHistory(warehouseProducts.getWarehouseId(), warehouseProducts.getWarehouseSubId(), warehouseProducts.getProductId(),
                    warehouseProducts.getSkuStockId(), SourceTypeEnums.COMPOSITE_DISASSEMBLE_WAITING_APPROVE.getCode(), newForm.getId(), null,
                    warehouseProducts.getUnitId(), warehouseProducts.getProductType(), -1, 1, 0);
            //⑦ 修改子仓库库存并出流水
           /* this.subInventoryHandler.updateSubInventoryAndCreateHistory(warehouseProducts.getWarehouseId(),warehouseProducts.getWarehouseSubId(),
                    warehouseProducts.getProductId(),
                    warehouseProducts.getSkuStockId(), SourceTypeEnums.COMPOSITE_DISASSEMBLE_WAITING_APPROVE.getCode(), newForm.getId(), null,
                    -1, null, null);*/
        } catch (RuntimeException e) {
            super.removeById(newForm);
            throw e;
        }

        return saveResult;
    }

//    @Override
//    public boolean createCompositeDisassemble(ErpWarehouseProductsForm form, HttpServletRequest request) {
//        // ① 校验RFID
//        if (StringUtils.isBlank(form.getRfid())) {
//            throw new RuntimeException("复合商品不能为空");
//        }
//        ErpWarehouseProducts warehouseProducts = this.warehouseProductsService.getByRfid(form.getRfid());
//        if (warehouseProducts == null) {
//            throw new RuntimeException("找不到复合商品，RFID为：" + form.getRfid());
//        }
//
//        // ② 检查否有重复的单
//        List<ErpCompositeDisassemble> oldFormList = super.list(new LambdaQueryWrapper<ErpCompositeDisassemble>()
//                .eq(ErpCompositeDisassemble::getCompositeWarehouseProductId, warehouseProducts.getId())
//                .eq(ErpCompositeDisassemble::getStatus, Arrays.asList(
//                        ErpCompositeDisassembleStatusEnum.CREATED.getCode(),
//                        ErpCompositeDisassembleStatusEnum.APPROVED.getCode()))
//        );
//        if (oldFormList != null && oldFormList.size() > 0) {
//            throw new RuntimeException("该复合商品的拆装单已存在");
//        }
//
//        // ③ 新建拆装单
//        ErpCompositeDisassemble newForm = new ErpCompositeDisassemble();
//        newForm.setCreateTime(new Date());
//        newForm.setCompositeProductId(warehouseProducts.getProductId());
//        newForm.setUintId(warehouseProducts.getUnitId());
//        newForm.setCompositeWarehouseProductId(warehouseProducts.getId());
//        newForm.setWarehouseId(warehouseProducts.getWarehouseId());
//        newForm.setWarehouseSubId(warehouseProducts.getWarehouseId());
//        newForm.setOperatorId(this.tokenService.getLoginUser(request).getUser().getId());
//        newForm.setStatus(ErpCompositeDisassembleStatusEnum.CREATED.getCode());
//
//        // ④ 持久化
//        boolean saveResult = super.save(newForm);
//
//        // ⑤ 将RFID变为已报损
//        try {
//            CacheUtil.getLock(CacheKeyConstant.WAREHOUSE_PRODUCT_UPDATE);
//            log.info("加锁成功:" + CacheKeyConstant.WAREHOUSE_PRODUCT_UPDATE);
//            Long logId = this.rfidStatusLogTools.save(warehouseProducts, "复合商品拆装新建单前(原)", RfidStatusLogOperateTypeEnum.COMPOSITE_PRODUCT_DISASSEMBLY.getCode(), null);
//            warehouseProducts.setStatus(WarehouseProductsStatusEnum.ERROR.getCode());
//            warehouseProducts.setUpdateTime(new Date());
//            this.warehouseProductsService.updateById(warehouseProducts);
//            this.rfidStatusLogTools.save(warehouseProducts, "复合商品拆装新建单后(新)", RfidStatusLogOperateTypeEnum.COMPOSITE_PRODUCT_DISASSEMBLY.getCode(), null, logId);
//        } catch (Exception e) {
//            log.info(e.getMessage(), e);
//        } finally {
//            CacheUtil.unlock(CacheKeyConstant.WAREHOUSE_PRODUCT_UPDATE);
//            log.info("返回解锁:" + CacheKeyConstant.WAREHOUSE_PRODUCT_UPDATE);
//        }
//
//        try {
//            // ⑥ 修改库存并出流水
//            this.inventoryHandler.updateInventoryAndCreateHistory(warehouseProducts.getWarehouseId(), warehouseProducts.getProductId(),
//                    warehouseProducts.getSkuStockId(), SourceTypeEnums.COMPOSITE_DISASSEMBLE_WAITING_APPROVE.getCode(), newForm.getId(), null,
//                    -1, null, null);
//        } catch (RuntimeException e) {
//            super.removeById(newForm);
//            throw e;
//        }
//
//        return saveResult;
//    }

    @Override
    public List<DisassembleProductModel> getDisassembleDetail(Long id) {
        ErpWarehouseProducts warehouseProducts = warehouseProductsService.getById(id);
        List<DisassembleProductModel> disassembleProductModelList = new ArrayList<>();
        if (warehouseProducts != null) {
            disassembleProductModelList = compositeDisassembleMapper.getDisassembleDetail(warehouseProducts.getProductId());
            int count = disassembleProductModelList.stream().mapToInt(DisassembleProductModel::getQuantity).reduce(0, Integer::sum);
            BigDecimal price = warehouseProducts.getInPrice().divide(new BigDecimal(count), 2, RoundingMode.HALF_UP);
            disassembleProductModelList.forEach(disassembleProductModel -> {
                disassembleProductModel.setPrice(price);
            });
        }
        return disassembleProductModelList;
    }

    @Override
    public List<ErpCompositeDisassembleModel> getNewDisassembleList(List<ErpCompositeDisassembleModel> list) {
        List<ErpCompositeDisassembleModel> modelList = new ArrayList<>();
        for (ErpCompositeDisassembleModel model : list) {
            List<ErpStockIn> stockInList = erpStockInService.list(new LambdaQueryWrapper<ErpStockIn>()
                    .eq(ErpStockIn::getInType, StockInTypeEnum.DISASSEMBLE.getCode())
                    .eq(ErpStockIn::getDeliveryInBillNumber, model.getId().toString())
                    .in(ErpStockIn::getStatus, Arrays.asList(StockInStatusEnum.APPROVED.getCode(),
                            StockInStatusEnum.COMPETED.getCode())));
            if (stockInList == null || stockInList.size() == 0) {
                modelList.add(model);
            }
        }
        return modelList;
    }

}
