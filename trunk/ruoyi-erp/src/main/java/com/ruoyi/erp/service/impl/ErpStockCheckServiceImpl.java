package com.ruoyi.erp.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.erp.common.enums.ErpStockCheckDetailRfidCheckStatusEnum;
import com.ruoyi.erp.common.enums.ErpStockCheckStatusEnum;
import com.ruoyi.erp.common.enums.WarehouseProductsStatusEnum;
import com.ruoyi.erp.common.enums.WarehouseTypeEnum;
import com.ruoyi.erp.form.ErpStockCheckForm;
import com.ruoyi.erp.form.ErpWarehouseProductsForm;
import com.ruoyi.erp.mapper.ErpStockCheckMapper;
import com.ruoyi.erp.service.*;
import com.ruoyi.erp.util.ErpCommonUtil;
import com.ruoyi.framework.web.service.TokenService;
import com.ruoyi.model.*;
import com.ruoyi.model.domain.*;
import com.ruoyi.model.exception.ApiException;
import com.ruoyi.model.exception.PosApiErrorCode;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.time.DateUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * 盘点单Service业务层处理
 *
 * @author ruoyi
 * @date 2021-04-14
 */
@Service
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class ErpStockCheckServiceImpl extends ServiceImpl<ErpStockCheckMapper, ErpStockCheck> implements IErpStockCheckService {

    private final IErpInventoryService inventoryService;
    private final IErpWarehouseService erpWarehouseService;
    private final IErpStockCheckDetailService erpStockCheckDetailService;
    private final TokenService tokenService;
    private final IErpWarehouseProductsService warehouseProductsService;
    private final IErpStockCheckDetailService checkDetailService;
    private final IErpStockCheckDetailRfidService checkDetailRfidService;

    @Override
    public List<ErpStockCheckModel> getModelList(ErpStockCheckForm queryForm) {
        if (queryForm.getInBeginTime() != null) {
            queryForm.setInBeginTime(DateUtils.truncate(queryForm.getInBeginTime(), Calendar.DATE));
        }
        if (queryForm.getInBeginTime() != null) {
            queryForm.setInEndTime(DateUtils.ceiling(queryForm.getInEndTime(), Calendar.DATE));
        }
        return this.baseMapper.selectModelList(queryForm);
    }


    /**
     * 新增盘点数
     *
     * @return
     */
    @Override
    public ErpStockCheck addCheck(Long warehouseId, String remark, Long creator) {

        ErpWarehouse erpWarehouse = erpWarehouseService.getById(warehouseId);
        // 1、校验：判断仓库是否存在带审批的盘点单
        List<ErpStockCheck> erpStockCheckList = baseMapper.getCheckByWarehouseId(warehouseId);
        if (!erpStockCheckList.isEmpty()) {
            for (ErpStockCheck erpStockCheck : erpStockCheckList) {
                if (erpStockCheck.getStatus() == ErpStockCheckStatusEnum.CREATED.getCode().intValue()) {

                    throw new RuntimeException("仓库名称为:[" + erpWarehouse.getName() + "] 已存在待审批盘点单，无法新创建");
                }
            }
        }

        if (WarehouseTypeEnum.BONDED.getCode().equals(erpWarehouse.getType())) {
            throw new RuntimeException("保税仓不能创建盘点单");
        }

        // 2、新增盘点单
        ErpStockCheck erpStockCheck = new ErpStockCheck();
        erpStockCheck.setWarehouseId(warehouseId);
        erpStockCheck.setCheckTime(new Date());
        erpStockCheck.setCreator(creator);
        erpStockCheck.setStatus(ErpStockCheckStatusEnum.CREATED.getCode());
        erpStockCheck.setRemark(remark);
        save(erpStockCheck);

        // 3、新增盘点单详情：根据库存id找出对应的库存信息
        List<ErpInventory> erpInventoryList = inventoryService.getInventoryByWarehouseId(warehouseId);
        List<ErpStockCheckDetail> updateList = new ArrayList<>();
        for (ErpInventory erpInventory : erpInventoryList) {
            // 保存盘点详情
            ErpStockCheckDetail erpStockCheckDetail = new ErpStockCheckDetail();
            erpStockCheckDetail.setStockCheckId(erpStockCheck.getId());
            erpStockCheckDetail.setProductId(erpInventory.getProductId());
            erpStockCheckDetail.setSkuStockId(erpInventory.getSkuStockId());
            // 防止null值造成的转换失败
            Integer lockQuantity = erpInventory.getLockQuantity() != null ? erpInventory.getLockQuantity() : 0;
            Integer stockQuantity = erpInventory.getStockQuantity() != null ? erpInventory.getStockQuantity() : 0;
            erpStockCheckDetail.setTheoryQuantity(lockQuantity + stockQuantity);
            erpStockCheckDetail.setUnitId(erpInventory.getUnitId());
            updateList.add(erpStockCheckDetail);
        }
        erpStockCheckDetailService.saveBatch(updateList);
        return erpStockCheck;
    }

    /**
     * 新建盘点单
     *
     * @return
     */
    @Override
    public synchronized ErpStockCheck addCheckForm(Long warehouseId, String remark, Long creator) {

        // 1、校验：判断仓库是否存在待审批的盘点单
        this.checkWarehouseId(warehouseId);

        // 2、新增盘点单
        ErpStockCheck erpStockCheck = new ErpStockCheck();
        erpStockCheck.setWarehouseId(warehouseId);
        erpStockCheck.setCheckTime(new Date());
        erpStockCheck.setCreator(creator);
        erpStockCheck.setStatus(ErpStockCheckStatusEnum.CREATED.getCode());
        erpStockCheck.setRemark(remark);
        save(erpStockCheck);

        // 3、新增盘点单详情：根据库存id找出对应的库存信息
        List<ErpInventory> erpInventoryList = inventoryService.getInventoryByWarehouseId(warehouseId);
        if (erpInventoryList == null || erpInventoryList.size() == 0) {
            this.deleteCheckForm(erpStockCheck.getId());
            throw new ApiException(PosApiErrorCode.CODE_2015.getCode(), "仓库内无可盘点的商品，仓库ID：" + warehouseId);
        }
        for (ErpInventory erpInventory : erpInventoryList) {
            int stockQuantity = erpInventory.getStockQuantity() == null ? 0 : erpInventory.getStockQuantity();
            int lockQuantity = erpInventory.getLockQuantity() == null ? 0 : erpInventory.getLockQuantity();
            int constituteQuantity = erpInventory.getConstituteQuantity() == null ? 0 : erpInventory.getConstituteQuantity();
            if (stockQuantity != 0 || lockQuantity != 0 || constituteQuantity != 0) {
                // 保存盘点详情
                ErpStockCheckDetail erpStockCheckDetail = new ErpStockCheckDetail();
                erpStockCheckDetail.setStockCheckId(erpStockCheck.getId());
                erpStockCheckDetail.setProductId(erpInventory.getProductId());
                erpStockCheckDetail.setSkuStockId(erpInventory.getSkuStockId());
                erpStockCheckDetail.setUnitId(erpInventory.getUnitId());
                erpStockCheckDetail.setTheoryQuantity(Math.max(stockQuantity, 0));
                erpStockCheckDetail.setTheoryLockQuantity(Math.max(lockQuantity, 0));
                erpStockCheckDetail.setTheoryConstituteQuantity(Math.max(constituteQuantity, 0));
                erpStockCheckDetail.setActualQuantity(0);
                erpStockCheckDetail.setActualLockQuantity(0);
                erpStockCheckDetail.setActualConstituteQuantity(0);
                this.checkDetailService.save(erpStockCheckDetail);
                this.saveCheckDetailRfid(erpStockCheck.getId(), erpStockCheckDetail.getId(), warehouseId, erpInventory.getProductId(), erpInventory.getSkuStockId());
            }
        }
        return erpStockCheck;
    }

    private void saveCheckDetailRfid(Long checkId, Long checkDetailId, Long warehouseId, Long productId, Long skuStockId) {
        ErpWarehouseProductsForm queryForm = new ErpWarehouseProductsForm();
        queryForm.setWarehouseId(warehouseId);
        queryForm.setProductId(productId);
        queryForm.setSkuStockId(skuStockId);
        List<ErpWarehouseProducts> warehouseProductsList = this.warehouseProductsService.getListByForm(queryForm);
        ErpStockCheckDetailRfid checkDetailRfid;
        if (warehouseProductsList != null && warehouseProductsList.size() > 0) {
            for (ErpWarehouseProducts o : warehouseProductsList) {
                if (o.getStatus() == WarehouseProductsStatusEnum.TO_SALE.getCode().intValue()
                        || o.getStatus() == WarehouseProductsStatusEnum.LOCKED.getCode().intValue()
                        || o.getStatus() == WarehouseProductsStatusEnum.TO_OUT.getCode().intValue()
                        || o.getStatus() == WarehouseProductsStatusEnum.ASSEMBLED.getCode().intValue()) {
                    checkDetailRfid = new ErpStockCheckDetailRfid();
                    checkDetailRfid.setStockCheckDetailId(checkDetailId);
                    checkDetailRfid.setRfid(o.getRfid());
                    checkDetailRfid.setCheckStatus(ErpStockCheckDetailRfidCheckStatusEnum.UNCHECK.getCode());
                    this.checkDetailRfidService.save(checkDetailRfid);
                }
            }
        } else {
            this.deleteCheckForm(checkId);
            throw new ApiException(PosApiErrorCode.CODE_2016.getCode(), "需要盘点的商品找不到对应的RFID"
                    + "，仓库ID：" + warehouseId
                    + "，商品ID：" + productId
                    + (skuStockId == null ? "" : "，规格ID：" + skuStockId)
            );
        }
    }

    private void checkWarehouseId(Long warehouseId) {
        if (warehouseId == null) {
            throw new RuntimeException("仓库ID（warehouse_id）不能为空");
        }
        List<ErpStockCheck> erpStockCheckList = baseMapper.getCheckByWarehouseId(warehouseId);
        if (!erpStockCheckList.isEmpty()) {
            for (ErpStockCheck erpStockCheck : erpStockCheckList) {
                if (erpStockCheck.getStatus() == ErpStockCheckStatusEnum.CREATED.getCode().intValue()) {
                    ErpWarehouse erpWarehouse = erpWarehouseService.getById(warehouseId);
                    throw new RuntimeException("仓库名称为:[" + erpWarehouse.getName() + "] 已存在待审批盘点单，无法新创建");
                }
            }
        }
    }

    @Override
    public void deleteCheckForm(Long checkId) {
        List<ErpStockCheckDetail> checkDetailList = this.checkDetailService.list(new LambdaQueryWrapper<ErpStockCheckDetail>().eq(ErpStockCheckDetail::getStockCheckId, checkId));
        if (checkDetailList != null && checkDetailList.size() > 0) {
            for (ErpStockCheckDetail checkDetail : checkDetailList) {
                // 删盘点单RFID
                List<ErpStockCheckDetailRfid> checkDetailRfidList = this.checkDetailRfidService.list(new LambdaQueryWrapper<ErpStockCheckDetailRfid>().eq(ErpStockCheckDetailRfid::getStockCheckDetailId, checkDetail.getId()));
                if (checkDetailRfidList != null && checkDetailRfidList.size() > 0) {
                    for (ErpStockCheckDetailRfid checkDetailRfid : checkDetailRfidList) {
                        this.checkDetailRfidService.removeById(checkDetailRfid);
                    }
                }
                // 删盘点单详情
                this.checkDetailService.removeById(checkDetail);
            }
        }
        // 删盘点单
        ErpStockCheck stockCheck = super.getById(checkId);
        if (stockCheck != null) {
            super.removeById(stockCheck);
        }
    }

    /**
     * 查询盘点详情
     *
     * @return
     */
    @Override
    public List<CheckDetailModel> getCheckDetailModelByCheckId(CheckModel checkModel) {
        ErpStockCheck erpStockCheck = getById(checkModel.getId());
        ErpWarehouse warehouse = erpWarehouseService.getById(erpStockCheck.getWarehouseId());
        List<CheckDetailModel> checkDetailModelList = erpStockCheckDetailService.getCheckDetailModelByCheckId(checkModel);
        for (CheckDetailModel checkDetailModel : checkDetailModelList) {
            checkDetailModel.setWarehouseName(warehouse.getName());
            checkDetailModel.setWarehouseId(erpStockCheck.getWarehouseId());
        }
        return checkDetailModelList;
    }

    /**
     * 刷新库存
     *
     * @param checkModel
     */
    @Override
    public void refresh(CheckModel checkModel) {
        ErpStockCheck erpStockCheck = getById(checkModel.getId());
        //查询出对应的库存信息
        LambdaQueryWrapper<ErpStockCheckDetail> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(ErpStockCheckDetail::getStockCheckId, checkModel.getId());
        List<ErpStockCheckDetail> checkDetaillList = erpStockCheckDetailService.list(lambdaQueryWrapper);
        for (ErpStockCheckDetail erpStockCheckDetail : checkDetaillList) {
            //查询出对应的库存信息（如果操作没有错，出来的数据应该只有一条）
            List<ErpInventory> erpInventorieList = inventoryService.getInventory(erpStockCheck.getWarehouseId(), erpStockCheckDetail.getProductId(), erpStockCheckDetail.getSkuStockId());
            if (erpInventorieList.size() == 1) {
                ErpInventory erpInventory = erpInventorieList.get(0);
                RefreshDetail(erpStockCheckDetail,erpInventory);
            }else if(erpInventorieList.size() == 0){
                RefreshDetail(erpStockCheckDetail,null);
            }else{
                throw new RuntimeException("商品庫存異常，請和系統管理員聯係！");
            }
        }
        erpStockCheckDetailService.updateBatchById(checkDetaillList);
//        List<CheckDetailModel> checkDetailModelList = erpStockCheckDetailService.getCheckDetailModelByCheckId(checkModel);
//        for (CheckDetailModel checkDetailModel : checkDetailModelList) {
//            checkDetailModel.setWarehouseName(warehouse.getName());
//            checkDetailModel.setWarehouseId(erpStockCheck.getWarehouseId());
//            //查询出对应的库存信息（如果操作没有错，出来的数据应该只有一条）
//            List<ErpInventory> erpInventorieList = inventoryService.getInventory(erpStockCheck.getWarehouseId(), checkDetailModel.getProductId(), checkDetailModel.getSkuStockId());
//            for (ErpInventory erpInventory : erpInventorieList) {
//                ErpStockCheckDetail erpStockCheckDetail = new ErpStockCheckDetail();
//                BeanUtils.copyProperties(checkDetailModel, erpStockCheckDetail);
//                int lockQuantity = erpInventory.getLockQuantity() != null ? erpInventory.getLockQuantity() : 0;
//                int stockQuantity = erpInventory.getStockQuantity() != null ? erpInventory.getStockQuantity() : 0;
//                int actualQuantity = erpStockCheckDetail.getActualQuantity() != null ? erpStockCheckDetail.getActualQuantity() : 0;
//                int theoryQuantity = erpStockCheckDetail.getTheoryQuantity() != null ? erpStockCheckDetail.getTheoryQuantity() : 0;
//                int compare = theoryQuantity - (lockQuantity + stockQuantity);
//                if (compare != 0) {
//                    erpStockCheckDetail.setTheoryQuantity(lockQuantity + stockQuantity);
//                }
//                //刷新库存的同时刷新盘盈盘亏
//                erpStockCheckDetail.setDifferentlQuantity(actualQuantity - (stockQuantity + lockQuantity));
//                erpStockCheckDetailMapper.updateById(erpStockCheckDetail);
//            }
//        }
    }

    private void RefreshDetail(ErpStockCheckDetail erpStockCheckDetail, ErpInventory erpInventory) {
        int lockQuantity, stockQuantity;
        if (erpInventory != null) {
            lockQuantity = erpInventory.getLockQuantity() != null ? erpInventory.getLockQuantity() : 0;
            stockQuantity = erpInventory.getStockQuantity() != null ? erpInventory.getStockQuantity() : 0;
        } else {
            lockQuantity = 0;
            stockQuantity = 0;
        }
        int actualQuantity = erpStockCheckDetail.getActualQuantity() != null ? erpStockCheckDetail.getActualQuantity() : 0;
        int theoryQuantity = erpStockCheckDetail.getTheoryQuantity() != null ? erpStockCheckDetail.getTheoryQuantity() : 0;
        int compare = theoryQuantity - (lockQuantity + stockQuantity);
        if (compare != 0) {
            erpStockCheckDetail.setTheoryQuantity(lockQuantity + stockQuantity);
        }
        //刷新库存的同时刷新盘盈盘亏
        erpStockCheckDetail.setDifferentlQuantity(actualQuantity - (stockQuantity + lockQuantity));
    }

    /**
     * 修改对应盘点单详情
     *
     * @param checkModel
     */
    @Override
    public void preservation(CheckModel checkModel) {
        if (StringUtils.isNotBlank(checkModel.getCheckDatailJson())) {
            List<CheckDetailModel> stockInDetailModelList = JSON.parseObject(checkModel.getCheckDatailJson(), new TypeReference<List<CheckDetailModel>>() {
            });
            if (!stockInDetailModelList.isEmpty()) {
                //修改详情
                for (CheckDetailModel checkDetailModel : stockInDetailModelList) {
                    ErpStockCheckDetail erpStockCheckDetail = new ErpStockCheckDetail();
                    BeanUtils.copyProperties(checkDetailModel, erpStockCheckDetail);
//                    erpStockCheckDetailMapper.updateById(erpStockCheckDetail);
                    erpStockCheckDetailService.updateActualQuantityById(checkDetailModel.getId(),
                            checkDetailModel.getActualQuantity() != null ? BigDecimal.valueOf(checkDetailModel.getActualQuantity()) : null,
                            checkDetailModel.getDifferentlQuantity() != null ? BigDecimal.valueOf(checkDetailModel.getDifferentlQuantity()) : null);
                }
            }
        }

    }

    /**
     * 拒绝
     *
     * @param checkModel
     */
    @Override
    public void refuse(CheckModel checkModel, HttpServletRequest request) {
        ErpStockCheck erpStockCheck = getById(checkModel.getId());
        erpStockCheck.setStatus(2);//已拒绝
        erpStockCheck.setApproveTime(new Date());
        ////获取当前用户做盘点人
        LoginUser loginUser = this.tokenService.getLoginUser(request);
        erpStockCheck.setApprover(loginUser.getUser().getId());
        erpStockCheck.setRejectReason(checkModel.getRemark());
        updateById(erpStockCheck);
    }

    @Override
    public TableDataInfo getModelListByForm(ErpStockCheckForm queryForm) {
        if (queryForm.getPageSize() != null && queryForm.getCurrentPage() != null) {
            PageHelper.startPage(queryForm.getCurrentPage(), queryForm.getPageSize());
        }
        TableDataInfo rspData = new TableDataInfo();
        List<CheckModel> list = this.baseMapper.selectModelListByForm(queryForm);
        rspData.setRows(list);
        rspData.setTotal(new PageInfo<>(list).getTotal());
        return rspData;
    }

    @Override
    public TableDataInfo getErpStockCheckDetailTableDataInfo(ErpStockCheckForm queryForm) {
        if (queryForm.getCurrentPage() != null && queryForm.getPageSize() != null) {
            PageHelper.startPage(queryForm.getCurrentPage(), queryForm.getPageSize());
        }
        List<ErpCheckDetailModel> list = this.baseMapper.selectErpStockCheckModel(queryForm);
        TableDataInfo rspData = new TableDataInfo();
        rspData.setRows(list);
        rspData.setTotal(new PageInfo<>(list).getTotal());
        return rspData;
    }

    @Override
    public Integer countCheckQuantity(Long checkId, Integer checkStatus) {
        return this.baseMapper.countCheckQuantity(checkId, checkStatus);
    }

    @Override
    public List<ErpCheckRfidModel> getCheckRfidModelList(Long checkId, Integer checkStatus, Date updateTime) {
        return this.baseMapper.selectCheckRfidModelList(checkId, checkStatus, updateTime);
    }

    /**
     * 盘点单和导出有使用到
     *
     * @param checkModel
     * @return
     */
    @Override
    public List<CheckDetailModel> getCheckDetailModelByCheckIdPage(CheckModel checkModel) {

        ErpStockCheck erpStockCheck = getById(checkModel.getId());
        ErpWarehouse erpWarehouse = erpWarehouseService.getById(erpStockCheck.getWarehouseId());
        checkModel.setWarehouseType(erpWarehouse.getType());
        List<CheckDetailModel> list = erpStockCheckDetailService.getCheckDetailModelByCheckIdByPage(checkModel);
        for (CheckDetailModel checkDetailModel : list) {
            /*price = baseMapper.getPrice(checkDetailModel.getProductId(), erpWarehouse.getType(), checkDetailModel.getSkuStockId());
            checkDetailModel.setSumPrice(price.multiply(BigDecimal.valueOf(checkDetailModel.getStockCount())).setScale(2, BigDecimal.ROUND_HALF_UP));*/
            checkDetailModel.setSkuStockName(ErpCommonUtil.getSpecStringBySpData(checkDetailModel.getSkuStockName()));
        }
        // return erpStockCheckDetailMapper.getCheckDetailModelByCheckIdByPage(checkModel);
        return list;
    }

}
