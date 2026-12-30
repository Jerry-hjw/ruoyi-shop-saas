package com.ruoyi.erp.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.model.domain.ErpConstitute;
import com.ruoyi.erp.form.ErpRfidForm;
import com.ruoyi.model.*;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * 【请填写功能名称】Service接口
 *
 * @author ruoyi
 * @date 2021-04-26
 */
public interface IErpConstituteService extends IService<ErpConstitute> {

    List<ErpConstitute> getCombineListBySingleRfid(Long warehouseProductsId);

    List<ProductCombinModel> getByProductCombin(Integer warehouseType, String productName);

    List<ProductCombinModel> getProductCombinByWarehouseId(Long warehouseId, Long warehouseSubId, String productName);

    List<ProductCombinDatailModel> getByProductDatailCombin(Long productMainId, Long warehouseId, Long warehouseSubId, Integer type);

    @Transactional
    void addCombin(CombinQuery combinQuery, HttpServletRequest request);

    List<CombinModel> getConstitute(CombinQuery combinQuery);

    @Transactional
    void updateCombin(CombinQuery combinQuery, HttpServletRequest request);

    List<ProductCombinDatailModel> getConstituteDetail(Long productMainId, Long warehouseId);

    List<ProductCombinDatailModel> getChangeConstituteDetail(Long productMainId, Long warehouseId, Long warehouseSubId, Integer type);

    @Transactional(rollbackFor = Exception.class)
    void destuffingApproval(CombinQuery combinQuery, HttpServletRequest request) throws Exception;


    @Transactional(rollbackFor = Exception.class)
    void approval(CombinQuery combinQuery, HttpServletRequest request) throws Exception;


    void reject(CombinQuery combinQuery, HttpServletRequest request);

    void deleteByConstituteId(Long id);

    /**
     * 套装商品进仓处理
     *
     * @param warehouseProuductsId 套装商品的RFID记录ID
     * @param stockInType          进仓类型
     * @throws Exception
     */
    void doStockInRfid(Long warehouseProuductsId, Integer stockInType) throws Exception;

    /**
     * 套装商品出处理
     *
     * @param warehouseProuductsId 套装商品的RFID记录ID
     * @param stockOutType         出仓类型
     * @throws Exception
     */
    void doStockOutRfid(Long warehouseProuductsId, Integer stockOutType) throws Exception;

    List<ProductRfidModel> getProductRfidModelList(ErpRfidForm rfidForm, String type);

    List<ConstituteRfidModel> getListBySetRfid(String setRfid);

}
