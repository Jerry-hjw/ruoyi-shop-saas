package com.ruoyi.system.mapper;

import java.util.List;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.common.core.domain.entity.MerchantConfig;

public interface MerchantConfigMapper extends BaseMapper<MerchantConfig> {
  /**
   * 根据条件分页查询商户配置数据
   *
   * @param merchantConfig 商户配置信息
   * @return 商户配置数据集合信息
   */
  public List<MerchantConfig> selectMerchantConfigList(MerchantConfig merchantConfig);
  /**
   * 查询所有商户配置
   *
   * @return 商户配置列表
   */
  public List<MerchantConfig> selectMerchantConfigAll();
  /**
   * 通过商户配置ID查询商户配置
   *
   * @param id 商户配置ID
   * @return 商户配置对象信息
   */
  public MerchantConfig selectMerchantConfigById(Long id);
  /**
   * 校验商户配置名称是否唯一
   *
   * @param name 商户配置信息
   * @return 结果
   */
  public MerchantConfig checkDomainName(String name);
  /**
   * 新增保存商户配置信息
   *
   * @param merchantConfig 商户配置信息
   * @return 结果
   */
  public int insertMerchantConfig(MerchantConfig merchantConfig);
  /**
   * 修改保存商户配置信息
   *
   * @param merchantConfig 商户配置信息
   * @return 结果
   */
  public  int updateMerchantConfig(MerchantConfig merchantConfig);
  /**
   * 修改商户配置状态
   *
   * @param merchantConfig 商户配置信息
   * @return 结果
   */
  public int updateMerchantConfigStatus(MerchantConfig merchantConfig);
  /**
   * 批量刪除商户配置信息
   *
   * @param ids 需要刪除的商户配置ID
   * @return 结果
   */
  public int deleteMerchantConfigByIds(Long[] ids);

  public MerchantConfig checkDbName(String domainName);

  public MerchantConfig selectMerchantConfigByDomainName(String domainName);
}
