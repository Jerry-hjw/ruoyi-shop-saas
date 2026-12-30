package com.ruoyi.shop.handler;

import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.shop.common.enums.ActivityType;
import com.ruoyi.shop.common.enums.FranchiseeTypeEnum;
import com.ruoyi.shop.domain.*;
import com.ruoyi.shop.model.NoSkuERPModel;
import com.ruoyi.shop.model.ShopLogPriceModel;
import com.ruoyi.shop.service.IShopCartItemService;
import com.ruoyi.shop.service.IShopKycInfoService;
import com.ruoyi.shop.service.IShopMemberService;
import com.ruoyi.system.domain.SysEmailDetailRecord;
import com.ruoyi.system.domain.SysEmailRecord;
import com.ruoyi.system.template.SendEmailTemplate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.io.File;
import java.util.List;
import java.util.Map;

/**
 * 存放异步的方法
 */
@Component
public class AsyncHandler {

    private final Logger logger = LoggerFactory.getLogger(AsyncHandler.class);

    @Autowired
    private IShopCartItemService shopCartItemService;

    @Autowired
    private IShopMemberService shopMemberService;

    @Autowired
    private SendEmailTemplate sendEmailTemplate;

    @Autowired
    private IShopKycInfoService shopKycInfoService;

    @Async
    public void updateCartItemPrice(ShopProduct newProduct,ShopProduct oldProduct, LoginUser loginUser){
        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        long usetId=loginUser.getUser().getId();
        String userName=loginUser.getUser().getUserName();

        shopCartItemService.updateCartItemPrice(new ShopLogPriceModel(usetId,userName,newProduct.getPrice(),oldProduct.getPrice(),newProduct.getPrice(),ActivityType.COMMON.getCode(),oldProduct.getId(),null,null,oldProduct.getWarehouseType(),-1));
        shopCartItemService.updateCartItemPrice(new ShopLogPriceModel(usetId,userName,newProduct.getAgentPrice(),oldProduct.getAgentPrice(),newProduct.getPrice(),ActivityType.COMMON.getCode(),oldProduct.getId(),null,null,oldProduct.getWarehouseType(),FranchiseeTypeEnum.JUNIOR_FRANCHISEE.getCode()));
        shopCartItemService.updateCartItemPrice(new ShopLogPriceModel(usetId,userName,newProduct.getSecAgentPrice(),oldProduct.getSecAgentPrice(),newProduct.getPrice(),ActivityType.COMMON.getCode(),oldProduct.getId(),null,null,oldProduct.getWarehouseType(),FranchiseeTypeEnum.SENIOR_FRANCHISEE.getCode()));
        shopCartItemService.updateCartItemPrice(new ShopLogPriceModel(usetId,userName,newProduct.getRegionalAgentPrice(),oldProduct.getRegionalAgentPrice(),newProduct.getPrice(),ActivityType.COMMON.getCode(),oldProduct.getId(),null,null,oldProduct.getWarehouseType(),FranchiseeTypeEnum.REGIONAL_FRANCHISEE.getCode()));
        shopCartItemService.updateCartItemPrice(new ShopLogPriceModel(usetId,userName,newProduct.getProvincialAgentPrice(),oldProduct.getProvincialAgentPrice(),newProduct.getPrice(),ActivityType.COMMON.getCode(),oldProduct.getId(),null,null,oldProduct.getWarehouseType(),FranchiseeTypeEnum.PROVINCIAL_FRANCHISEE.getCode()));
    }
    @Async
    public void updateCartItemPrice(ShopProduct newProduct,ShopProduct oldProduct, Long userId,String userName){
        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        shopCartItemService.updateCartItemPrice(new ShopLogPriceModel(userId,userName,newProduct.getPrice(),oldProduct.getPrice(),newProduct.getPrice(),ActivityType.COMMON.getCode(),oldProduct.getId(),null,null,oldProduct.getWarehouseType(),-1));
        shopCartItemService.updateCartItemPrice(new ShopLogPriceModel(userId,userName,newProduct.getAgentPrice(),oldProduct.getAgentPrice(),newProduct.getPrice(),ActivityType.COMMON.getCode(),oldProduct.getId(),null,null,oldProduct.getWarehouseType(),FranchiseeTypeEnum.JUNIOR_FRANCHISEE.getCode()));
        shopCartItemService.updateCartItemPrice(new ShopLogPriceModel(userId,userName,newProduct.getSecAgentPrice(),oldProduct.getSecAgentPrice(),newProduct.getPrice(),ActivityType.COMMON.getCode(),oldProduct.getId(),null,null,oldProduct.getWarehouseType(),FranchiseeTypeEnum.SENIOR_FRANCHISEE.getCode()));
        shopCartItemService.updateCartItemPrice(new ShopLogPriceModel(userId,userName,newProduct.getRegionalAgentPrice(),oldProduct.getRegionalAgentPrice(),newProduct.getPrice(),ActivityType.COMMON.getCode(),oldProduct.getId(),null,null,oldProduct.getWarehouseType(),FranchiseeTypeEnum.REGIONAL_FRANCHISEE.getCode()));
        shopCartItemService.updateCartItemPrice(new ShopLogPriceModel(userId,userName,newProduct.getProvincialAgentPrice(),oldProduct.getProvincialAgentPrice(),newProduct.getPrice(),ActivityType.COMMON.getCode(),oldProduct.getId(),null,null,oldProduct.getWarehouseType(),FranchiseeTypeEnum.PROVINCIAL_FRANCHISEE.getCode()));
    }

    @Async
    public void updateCartItemPrice(ShopSuperWarehouse newWarehouse,ShopSuperWarehouse oldWarehouse,Integer warehouseType, LoginUser loginUser){
        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        long usetId=loginUser.getUser().getId();
        String userName=loginUser.getUser().getUserName();
        shopCartItemService.updateCartItemPrice(new ShopLogPriceModel(usetId,userName,newWarehouse.getPrice(),oldWarehouse.getPrice(),newWarehouse.getPrice(),ActivityType.COMMON.getCode(),oldWarehouse.getProductId(),null,null,warehouseType,-1));
        shopCartItemService.updateCartItemPrice(new ShopLogPriceModel(usetId,userName,newWarehouse.getAgentPrice(),oldWarehouse.getAgentPrice(),newWarehouse.getPrice(),ActivityType.COMMON.getCode(),oldWarehouse.getProductId(),null,null,warehouseType,FranchiseeTypeEnum.JUNIOR_FRANCHISEE.getCode()));
        shopCartItemService.updateCartItemPrice(new ShopLogPriceModel(usetId,userName,newWarehouse.getSecAgentPrice(),oldWarehouse.getSecAgentPrice(),newWarehouse.getPrice(),ActivityType.COMMON.getCode(),oldWarehouse.getProductId(),null,null,warehouseType,FranchiseeTypeEnum.SENIOR_FRANCHISEE.getCode()));
        shopCartItemService.updateCartItemPrice(new ShopLogPriceModel(usetId,userName,newWarehouse.getRegionalAgentPrice(),oldWarehouse.getRegionalAgentPrice(),newWarehouse.getPrice(),ActivityType.COMMON.getCode(),oldWarehouse.getProductId(),null,null,warehouseType,FranchiseeTypeEnum.REGIONAL_FRANCHISEE.getCode()));
        shopCartItemService.updateCartItemPrice(new ShopLogPriceModel(usetId,userName,newWarehouse.getProvincialAgentPrice(),oldWarehouse.getProvincialAgentPrice(),newWarehouse.getPrice(),ActivityType.COMMON.getCode(),oldWarehouse.getProductId(),null,null,warehouseType,FranchiseeTypeEnum.PROVINCIAL_FRANCHISEE.getCode()));
    }

    @Async
    public void updateCartItemPrice(ShopSuperWarehouse newWarehouse,ShopSuperWarehouse oldWarehouse,Integer warehouseType, Long userId,String userName){
        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        shopCartItemService.updateCartItemPrice(new ShopLogPriceModel(userId,userName,newWarehouse.getPrice(),oldWarehouse.getPrice(),newWarehouse.getPrice(),ActivityType.COMMON.getCode(),oldWarehouse.getProductId(),null,null,warehouseType,-1));
        shopCartItemService.updateCartItemPrice(new ShopLogPriceModel(userId,userName,newWarehouse.getAgentPrice(),oldWarehouse.getAgentPrice(),newWarehouse.getPrice(),ActivityType.COMMON.getCode(),oldWarehouse.getProductId(),null,null,warehouseType,FranchiseeTypeEnum.JUNIOR_FRANCHISEE.getCode()));
        shopCartItemService.updateCartItemPrice(new ShopLogPriceModel(userId,userName,newWarehouse.getSecAgentPrice(),oldWarehouse.getSecAgentPrice(),newWarehouse.getPrice(),ActivityType.COMMON.getCode(),oldWarehouse.getProductId(),null,null,warehouseType,FranchiseeTypeEnum.SENIOR_FRANCHISEE.getCode()));
        shopCartItemService.updateCartItemPrice(new ShopLogPriceModel(userId,userName,newWarehouse.getRegionalAgentPrice(),oldWarehouse.getRegionalAgentPrice(),newWarehouse.getPrice(),ActivityType.COMMON.getCode(),oldWarehouse.getProductId(),null,null,warehouseType,FranchiseeTypeEnum.REGIONAL_FRANCHISEE.getCode()));
        shopCartItemService.updateCartItemPrice(new ShopLogPriceModel(userId,userName,newWarehouse.getProvincialAgentPrice(),oldWarehouse.getProvincialAgentPrice(),newWarehouse.getPrice(),ActivityType.COMMON.getCode(),oldWarehouse.getProductId(),null,null,warehouseType,FranchiseeTypeEnum.PROVINCIAL_FRANCHISEE.getCode()));
    }


    @Async
    public void updateCartItemPrice(List<ShopSkuStock> shopSkuStockList, Long userId,String userName){
        try {
            Thread.sleep(5000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        for(ShopSkuStock shopSkuStock:shopSkuStockList)  {
            shopCartItemService.updateCartItemPrice(new ShopLogPriceModel(userId,userName,shopSkuStock.getPrice(),shopSkuStock.getPriceOld(),shopSkuStock.getPrice(),ActivityType.COMMON.getCode(),shopSkuStock.getProductId(),shopSkuStock.getId(),null,shopSkuStock.getWarehouseType(),-1));
            shopCartItemService.updateCartItemPrice(new ShopLogPriceModel(userId,userName,shopSkuStock.getAgentPrice(),shopSkuStock.getAgentPriceOld(),shopSkuStock.getPrice(),ActivityType.COMMON.getCode(),shopSkuStock.getProductId(),shopSkuStock.getId(),null,shopSkuStock.getWarehouseType(),FranchiseeTypeEnum.JUNIOR_FRANCHISEE.getCode()));
            shopCartItemService.updateCartItemPrice(new ShopLogPriceModel(userId,userName,shopSkuStock.getSecAgentPrice(),shopSkuStock.getSecAgentPriceOld(),shopSkuStock.getPrice(),ActivityType.COMMON.getCode(),shopSkuStock.getProductId(),shopSkuStock.getId(),null,shopSkuStock.getWarehouseType(),FranchiseeTypeEnum.SENIOR_FRANCHISEE.getCode()));
            shopCartItemService.updateCartItemPrice(new ShopLogPriceModel(userId,userName,shopSkuStock.getRegionalAgentPrice(),shopSkuStock.getRegionalAgentPriceOld(),shopSkuStock.getPrice(),ActivityType.COMMON.getCode(),shopSkuStock.getProductId(),shopSkuStock.getId(),null,shopSkuStock.getWarehouseType(),FranchiseeTypeEnum.REGIONAL_FRANCHISEE.getCode()));
            shopCartItemService.updateCartItemPrice(new ShopLogPriceModel(userId,userName,shopSkuStock.getProvincialAgentPrice(),shopSkuStock.getProvincialAgentPriceOld(),shopSkuStock.getPrice(),ActivityType.COMMON.getCode(),shopSkuStock.getProductId(),shopSkuStock.getId(),null,shopSkuStock.getWarehouseType(),FranchiseeTypeEnum.PROVINCIAL_FRANCHISEE.getCode()));
        }
    }
    @Async
    public void updateCartItemPrice(List<ShopSkuStock> shopSkuStockList, LoginUser loginUser){
        try {
            Thread.sleep(5000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        long usetId=loginUser.getUser().getId();
        String userName=loginUser.getUser().getUserName();

        for(ShopSkuStock shopSkuStock:shopSkuStockList)  {
            shopCartItemService.updateCartItemPrice(new ShopLogPriceModel(usetId,userName,shopSkuStock.getPrice(),shopSkuStock.getPriceOld(),shopSkuStock.getPrice(),ActivityType.COMMON.getCode(),shopSkuStock.getProductId(),shopSkuStock.getId(),null,shopSkuStock.getWarehouseType(),-1));
            shopCartItemService.updateCartItemPrice(new ShopLogPriceModel(usetId,userName,shopSkuStock.getAgentPrice(),shopSkuStock.getAgentPriceOld(),shopSkuStock.getPrice(),ActivityType.COMMON.getCode(),shopSkuStock.getProductId(),shopSkuStock.getId(),null,shopSkuStock.getWarehouseType(),FranchiseeTypeEnum.JUNIOR_FRANCHISEE.getCode()));
            shopCartItemService.updateCartItemPrice(new ShopLogPriceModel(usetId,userName,shopSkuStock.getSecAgentPrice(),shopSkuStock.getSecAgentPriceOld(),shopSkuStock.getPrice(),ActivityType.COMMON.getCode(),shopSkuStock.getProductId(),shopSkuStock.getId(),null,shopSkuStock.getWarehouseType(),FranchiseeTypeEnum.SENIOR_FRANCHISEE.getCode()));
            shopCartItemService.updateCartItemPrice(new ShopLogPriceModel(usetId,userName,shopSkuStock.getRegionalAgentPrice(),shopSkuStock.getRegionalAgentPriceOld(),shopSkuStock.getPrice(),ActivityType.COMMON.getCode(),shopSkuStock.getProductId(),shopSkuStock.getId(),null,shopSkuStock.getWarehouseType(),FranchiseeTypeEnum.REGIONAL_FRANCHISEE.getCode()));
            shopCartItemService.updateCartItemPrice(new ShopLogPriceModel(usetId,userName,shopSkuStock.getProvincialAgentPrice(),shopSkuStock.getProvincialAgentPriceOld(),shopSkuStock.getPrice(),ActivityType.COMMON.getCode(),shopSkuStock.getProductId(),shopSkuStock.getId(),null,shopSkuStock.getWarehouseType(),FranchiseeTypeEnum.PROVINCIAL_FRANCHISEE.getCode()));
        }
    }

    @Async
    public void updateCartItemPriceBySkuModel(List<NoSkuERPModel> noSkuERPModelList, LoginUser loginUser){
        try {
            Thread.sleep(5000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        long usetId=loginUser.getUser().getId();
        String userName=loginUser.getUser().getUserName();
        for(NoSkuERPModel noSkuERPModel:noSkuERPModelList){
            shopCartItemService.updateCartItemPrice(new ShopLogPriceModel(usetId,userName,noSkuERPModel.getPrice(),noSkuERPModel.getPriceOld(),noSkuERPModel.getPrice(),ActivityType.COMMON.getCode(),noSkuERPModel.getProductId(),null,null,noSkuERPModel.getWarehouseType(),-1));
            shopCartItemService.updateCartItemPrice(new ShopLogPriceModel(usetId,userName,noSkuERPModel.getAgentPrice(),noSkuERPModel.getAgentPriceOld(),noSkuERPModel.getPrice(),ActivityType.COMMON.getCode(),noSkuERPModel.getProductId(),null,null,noSkuERPModel.getWarehouseType(),FranchiseeTypeEnum.JUNIOR_FRANCHISEE.getCode()));
            shopCartItemService.updateCartItemPrice(new ShopLogPriceModel(usetId,userName,noSkuERPModel.getSecAgentPrice(),noSkuERPModel.getSecAgentPriceOld(),noSkuERPModel.getPrice(),ActivityType.COMMON.getCode(),noSkuERPModel.getProductId(),null,null,noSkuERPModel.getWarehouseType(),FranchiseeTypeEnum.SENIOR_FRANCHISEE.getCode()));
            shopCartItemService.updateCartItemPrice(new ShopLogPriceModel(usetId,userName,noSkuERPModel.getRegionalAgentPrice(),noSkuERPModel.getRegionalAgentPriceOld(),noSkuERPModel.getPrice(),ActivityType.COMMON.getCode(),noSkuERPModel.getProductId(),null,null,noSkuERPModel.getWarehouseType(),FranchiseeTypeEnum.REGIONAL_FRANCHISEE.getCode()));
            shopCartItemService.updateCartItemPrice(new ShopLogPriceModel(usetId,userName,noSkuERPModel.getProvincialAgentPrice(),noSkuERPModel.getProvincialAgentPriceOld(),noSkuERPModel.getPrice(),ActivityType.COMMON.getCode(),noSkuERPModel.getProductId(),null,null,noSkuERPModel.getWarehouseType(),FranchiseeTypeEnum.PROVINCIAL_FRANCHISEE.getCode()));
        }
    }

    @Async
    public void updateCartItemPriceBySkuModel(NoSkuERPModel noSkuERPModel,ShopProduct shopProduct, LoginUser loginUser){
        try {
            Thread.sleep(5000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        long usetId=loginUser.getUser().getId();
        String userName=loginUser.getUser().getUserName();
        shopCartItemService.updateCartItemPrice(new ShopLogPriceModel(usetId,userName,noSkuERPModel.getPrice(),shopProduct.getPrice(),noSkuERPModel.getPrice(),ActivityType.COMMON.getCode(),shopProduct.getId(),null,null,noSkuERPModel.getWarehouseType(),-1));
        shopCartItemService.updateCartItemPrice(new ShopLogPriceModel(usetId,userName,noSkuERPModel.getAgentPrice(),shopProduct.getAgentPrice(),noSkuERPModel.getPrice(),ActivityType.COMMON.getCode(),shopProduct.getId(),null,null,noSkuERPModel.getWarehouseType(),FranchiseeTypeEnum.JUNIOR_FRANCHISEE.getCode()));
        shopCartItemService.updateCartItemPrice(new ShopLogPriceModel(usetId,userName,noSkuERPModel.getSecAgentPrice(),shopProduct.getSecAgentPrice(),noSkuERPModel.getPrice(),ActivityType.COMMON.getCode(),shopProduct.getId(),null,null,noSkuERPModel.getWarehouseType(),FranchiseeTypeEnum.SENIOR_FRANCHISEE.getCode()));
        shopCartItemService.updateCartItemPrice(new ShopLogPriceModel(usetId,userName,noSkuERPModel.getRegionalAgentPrice(),shopProduct.getRegionalAgentPrice(),noSkuERPModel.getPrice(),ActivityType.COMMON.getCode(),shopProduct.getId(),null,null,noSkuERPModel.getWarehouseType(),FranchiseeTypeEnum.REGIONAL_FRANCHISEE.getCode()));
        shopCartItemService.updateCartItemPrice(new ShopLogPriceModel(usetId,userName,noSkuERPModel.getProvincialAgentPrice(),shopProduct.getProvincialAgentPrice(),noSkuERPModel.getPrice(),ActivityType.COMMON.getCode(),shopProduct.getId(),null,null,noSkuERPModel.getWarehouseType(),FranchiseeTypeEnum.PROVINCIAL_FRANCHISEE.getCode()));
    }

    @Async
    public void updateCartItemPriceByActivity(List<ShopActivitySku> shopActivitySkuList, LoginUser loginUser){
        try {
            Thread.sleep(5000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        for(ShopActivitySku shopActivitySku:shopActivitySkuList){
            shopCartItemService.updateCartItemPrice(new ShopLogPriceModel(loginUser.getUser().getId(),loginUser.getUser().getUserName(),shopActivitySku.getPrice(),shopActivitySku.getPriceOld(),shopActivitySku.getPrice(),ActivityType.ACTIVITY.getCode(),null,shopActivitySku.getSkuStockId(),shopActivitySku.getActivityProductId(),null,-1));
        }
    }

    @Async
    public void updateCartItemPriceBySeckill(List<ShopSeckillActivityTimeSku> shopSeckillActivityTimeSkuList, LoginUser loginUser){
        try {
            Thread.sleep(5000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        for(ShopSeckillActivityTimeSku shopSeckillActivityTimeSku:shopSeckillActivityTimeSkuList){
            shopCartItemService.updateCartItemPrice(new ShopLogPriceModel(loginUser.getUser().getId(),loginUser.getUser().getUserName(),shopSeckillActivityTimeSku.getPrice(),shopSeckillActivityTimeSku.getPriceOld(),shopSeckillActivityTimeSku.getPrice(),ActivityType.SECKILL.getCode(),null,shopSeckillActivityTimeSku.getSkuStockId(),shopSeckillActivityTimeSku.getSeckillTimeProductId(),null,-1));
        }
    }

    @Async
    public void updateMemberLevel() {
        try {
            Thread.sleep(5000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        shopMemberService.updateMemberLevel();
    }

    @Async
    public void send(SysEmailRecord emailRecord, List<SysEmailDetailRecord> emailDetailRecordList, int trySendCount, Boolean async) {
        try {
            Thread.sleep(5000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        sendEmailTemplate.send(emailRecord, emailDetailRecordList, trySendCount, async, null);
    }

    @Async
    public void send(SysEmailRecord emailRecord, List<SysEmailDetailRecord> emailDetailRecordList, int trySendCount, Boolean async, Map<String, File> attachmentFileMap) {
        try {
            Thread.sleep(5000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        sendEmailTemplate.send(emailRecord, emailDetailRecordList, trySendCount, async, attachmentFileMap);
    }

//    @Async 异步会出现主从库混在一起的情况
    public synchronized void updateCartItemByShopDistributor(Long memberID, Integer type){
        shopCartItemService.updateCartItemByShopDistributor(memberID, type);
    }

    @Async
    public void updateRealNameByMemberId(Long memberId){
        try {
            Thread.sleep(5000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        shopKycInfoService.updateRealNameByMemberId(memberId);
    }

}
