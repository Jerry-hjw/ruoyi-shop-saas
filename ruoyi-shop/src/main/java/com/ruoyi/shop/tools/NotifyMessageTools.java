package com.ruoyi.shop.tools;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.constant.SystemConfigConstant;
import com.ruoyi.common.enums.MessageTypeEnum;
import com.ruoyi.shop.common.enums.WarehouseTypeEnum;
import com.ruoyi.shop.domain.*;
import com.ruoyi.shop.model.NotifyTokenModel;
import com.ruoyi.shop.service.*;
import com.ruoyi.shop.thread.SendAppNoticeThread;
import com.ruoyi.system.service.ISysConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.List;

@Component
public class NotifyMessageTools {

    @Autowired
    private IShopPromoterService promoterService;

    @Autowired
    private IShopDistributorService distributorService;

    @Autowired
    private IShopFranchiseeService franchiseeService;

    @Autowired
    private IShopMemberService memberService;

    @Autowired
    private ISysConfigService sysConfigService;

    @Autowired
    private IShopProductService productService;

    @Value("${common.platformType:HK}")
    private String platformType;

    //不包含加盟商
    public List<NotifyTokenModel> getDistributorNotifyMember(){
        return memberService.getIdAndDeviceToken(getDistributorMemberIds());
    }

    public List<NotifyTokenModel> getNotifyMember(){
        return memberService.getIdAndDeviceToken(getMemberIds());
    }


    private List<Long> getMemberIds() {
        List<ShopPromoter> shopPromoterList = promoterService.getValidPromoterList();
        List<ShopDistributor> shopDistributorList = distributorService.getValidShopDistributors();
        List<Long> userIdList = new ArrayList<>();
        for (ShopPromoter shopPromoter : shopPromoterList) {
            userIdList.add(shopPromoter.getMemberId());
        }
        for (ShopDistributor shopDistributor : shopDistributorList) {
            userIdList.add(shopDistributor.getMemberId());
        }
        return userIdList;
    }


    //不包含加盟商
    private List<Long> getDistributorMemberIds() {
        List<Long> userIdList = new ArrayList<>();
        List<ShopDistributor> shopDistributorList = distributorService.getValidShopDistributors();
        for (ShopDistributor distributor : shopDistributorList){
            ShopFranchisee franchisee = franchiseeService.getByMemberId(distributor.getMemberId());
            if(franchisee == null){
                userIdList.add(distributor.getMemberId());
                List<ShopPromoter> promoterList = promoterService.getValidByDistributor(distributor.getId());
                for (ShopPromoter shopPromoter : promoterList) {
                    userIdList.add(shopPromoter.getMemberId());
                }
            }
        }

        return userIdList;
    }


    public void sendOrderMessage(ShopOrder shopOrder, Integer messageType){
        try {
            //收货完成发送APP通知
            List<Long> userList = new ArrayList<>();
            if(shopOrder.getDistributorId() != null){
                ShopDistributor distributor = distributorService.getShopDistributorById(shopOrder.getDistributorId());
                if(distributor != null){
                    userList.add(distributor.getMemberId());
                }
            }
            if(shopOrder.getSecDistributorId() != null){
                ShopDistributor secDistributor = distributorService.getShopDistributorById(shopOrder.getSecDistributorId());
                if(secDistributor != null){
                    userList.add(secDistributor.getMemberId());
                }
            }
            List<NotifyTokenModel> userMap = memberService.getIdAndDeviceToken(userList);
            String msg;
            if (messageType.equals(MessageTypeEnum.ORDER_PAYMENT.getCode())) {
                msg = sysConfigService.getByTypeKeyAndConfigKey(SystemConfigConstant.APP_NOFITY_SETTING, SystemConfigConstant.APP_NOFITY_MSG3);
            } else {
                msg = sysConfigService.getByTypeKeyAndConfigKey(SystemConfigConstant.APP_NOFITY_SETTING, SystemConfigConstant.APP_NOFITY_MSG4);
            }
            new Thread(new SendAppNoticeThread( msg, messageType, userMap,null,null,platformType,shopOrder.getOrderSn())).start();

        }catch (Exception e){

        }
    }

    public void sendHighCommissionMessage(ShopDistributorPromotion distributorPromotion){
        try {
            List<NotifyTokenModel> userMap = getDistributorNotifyMember();
            Long productId = distributorPromotion.getProductId();
            Integer warehouseType = distributorPromotion.getWarehouseType();
            String warehouseName = WarehouseTypeEnum.getInfo(warehouseType);
            ShopSuperWarehouse shopSuperWarehouse = productService.getShopSuperWarehouse(distributorPromotion.getProductId(),warehouseType);
            if(shopSuperWarehouse.getStatus() == 1){
                String productName = productService.getOne(new LambdaQueryWrapper<ShopProduct>()
                        .eq(ShopProduct::getId, productId)).getName();
                String msg = sysConfigService.getByTypeKeyAndConfigKey(SystemConfigConstant.APP_NOFITY_SETTING, SystemConfigConstant.APP_NOFITY_MSG1)
                        .replaceAll("warehoues", warehouseName)
                        .replaceAll("productName", productName);
                new Thread(new SendAppNoticeThread(msg, MessageTypeEnum.HIGH_COMMISSION_PRODUCT_ADD.getCode(), userMap, productId, warehouseType, platformType, null)).start();
            }
        }catch (Exception e){

        }
    }

    //提现成功、失败发送通知
    public void sendWithdrawMessage(Integer messageType, Long memberId){
        try {
            List<Long> userList = new ArrayList<>();
            userList.add(memberId);
            List<NotifyTokenModel> userMap = memberService.getIdAndDeviceToken(userList);
            String msg;
            if(messageType.equals(MessageTypeEnum.WITHDRAWAL_COMPLETE.getCode())){
                msg = sysConfigService.getByTypeKeyAndConfigKey(SystemConfigConstant.APP_NOFITY_SETTING, SystemConfigConstant.APP_NOFITY_MSG5);
            }else {
                msg = sysConfigService.getByTypeKeyAndConfigKey(SystemConfigConstant.APP_NOFITY_SETTING, SystemConfigConstant.APP_NOFITY_MSG6);
            }
            new Thread(new SendAppNoticeThread( msg,messageType, userMap,null,null,platformType,null)).start();

        }catch (Exception e){

        }
    }

    public void sendProductAddMessage(Integer warehouseType, String productName, Long productId){
        try {
            List<NotifyTokenModel> userMap = getNotifyMember();
            String warehouseName = WarehouseTypeEnum.getInfo(warehouseType);
            if(warehouseName == null){
                warehouseName = "";
            }
            String msg = sysConfigService.getByTypeKeyAndConfigKey(SystemConfigConstant.APP_NOFITY_SETTING, SystemConfigConstant.APP_NOFITY_MSG0)
                    .replaceAll("warehoues", warehouseName)
                    .replaceAll("productName", productName);
            new Thread(new SendAppNoticeThread(msg, MessageTypeEnum.PRODUCT_ADD.getCode(), userMap, productId, warehouseType, platformType, null)).start();
        }catch (Exception e){

        }
    }

}
