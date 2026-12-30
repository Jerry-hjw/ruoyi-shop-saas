package com.ruoyi.erp.service;


import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.model.domain.ErpStockOut;
import com.ruoyi.erp.form.ErpRfidForm;
import com.ruoyi.erp.form.ErpStockOutQueryForm;
import com.ruoyi.model.DeliveryModel;
import com.ruoyi.model.ProductRfidModel;
import com.ruoyi.model.StockOutModel;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 【请填写功能名称】Service接口
 *
 * @author ruoyi
 * @date 2021-04-12
 */
public interface IErpStockOutService extends IService<ErpStockOut> {

    List<StockOutModel> selectStockOutByPage(StockOutModel queryModel);

    StockOutModel getStockOutById(Long stockOutId);

    @Transactional(rollbackFor = Exception.class)
    ErpStockOut createStockOut(StockOutModel stockOutModel) throws Exception;

    /*
     * 编辑物流信息
     * @param stockOutModel
     * @throws Exception
     */
    @Transactional
    void editExpress(StockOutModel stockOutModel) throws Exception;

    @Transactional
    void updateStockOut(StockOutModel stockOutModel) throws Exception;

    @Transactional(rollbackFor = Exception.class)
    void approveStockOut(StockOutModel stockOutModel, Integer salePointType) throws Exception;

    @Transactional
    boolean deleteStockOut(List<Long> ids) throws Exception;

    TableDataInfo selectListForPos(ErpStockOutQueryForm queryForm);

//    /*
//     *
//     * @param stockOut
//     * @param rfidList  处理过的列表（套装出仓时，单品的RFID会被替换成套装商品的RFID）
//     * @param posOutRfidList  pos机上送的RFID 列表
//     * @return
//     * @throws Exception
//     */
//    @Transactional
//	Map<String, Integer> updateComplete(StockOutModel stockOut, String[] rfidList, List<String> posOutRfidList,String[] singleRfidList)throws Exception;

    List<ProductRfidModel> getRfidList(ErpRfidForm rfidForm);

    StockOutModel getDetail(Long id);

    List<ErpStockOut> getListByDeliveryOutBillNumber(String deliveryOutBillNumber, Integer status);

    List<ErpStockOut> getBytakeOrderId(Long orderId, Integer status);

    Map<String, Object> getReportMap(Long id);

    boolean cancelStockOut(Long stockOutId) throws Exception;

    boolean cancelStockOutByOrderId(Long orderId);

    DeliveryModel getDetailById(Long id);

    int getShopTakeDeilveryStatus(Long takeDeliveryId);

    List<Long> checkOrderDeliveryIsAllOut(Long orderDeliveryId);

    int updateShopOrderDeliverStatus(Long orderDeliveryId, Integer status, Date operatingTime);

    int updateShopOrderStatusWarehouseSubId(String orderSn, Integer status, Long warehouseSubId);
}
