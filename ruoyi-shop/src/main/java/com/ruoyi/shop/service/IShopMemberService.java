package com.ruoyi.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.common.core.domain.entity.SysDictData;
import com.ruoyi.shop.domain.ShopMember;
import com.ruoyi.shop.model.NotifyTokenModel;
import com.ruoyi.shop.model.ShopMemberModel;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;


/**
 * 商城会员Service接口
 *
 * @author ruoyi
 * @date 2021-03-09
 */
public interface IShopMemberService extends IService<ShopMember> {

    List<SysDictData> getMemberLevel();

    List<NotifyTokenModel> getIdAndDeviceToken(List<Long> userList);

    boolean checkExistByPhone(String phone);

    boolean checkExistByUsername(String username);

    void register(String username, String phone,String password,String invitationCode,String areaCode,String takeDeliveryPassword, Boolean isAddIntegration);

    boolean forgetPassword(ShopMember shopMember, String password);

    ShopMember login(String phone,String areaCode);

    ShopMember getMemberSlave(String phone,String areaCode);

    /**
     * 获取状态正常(status=1)的并且分销商ID为空的用户列表
     * @return Map(id:userName)
     */
    Map<String, String> getIdAndUserNameList(ShopMember shopMember);

    /**
     * 更新用户分销商ID
     *
     * @param sysUserId 用户信息
     * @return 结果
     */
    boolean updateDistributorId(Long sysUserId, Long distributorId);

    /**
     * 通过分销商ID查询用户
     *
     * @param distributorId 分销商ID
     * @return 用户ID
     */
    Long selectUserIdByDistributorId(Long distributorId);

    List<ShopMember> getRecommendMember(ShopMember shopMember);

    Map<String,Object> getIntegrationAndPrice(Long memberId, BigDecimal price);

    void updateMemberLevel();

    ShopMember getOneByDistributorId(Long distributorId);

    List<ShopMember> findListByQuery(ShopMemberModel queryForm);

    /**
     * 获取状态为正常的会员的deviceToken
     * @param deviceType  1:IOS 2:安卓
     * @return
     */
    List<String> getEnableMemberToSendSmsNoticeByDeviceType(int deviceType);
    int updateDistributorIdNull(Long distributorId);
}
