package com.ruoyi.system.service;

import com.ruoyi.common.core.domain.entity.MerchantConfig;

import java.util.List;

/**
 * 商户配置业务层
 *
 * @author ruoyi
 */
public interface MerchantConfigService {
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
   * @param merchantConfig 商户配置信息
   * @return 结果
   */
  public String checkDomainName(MerchantConfig merchantConfig);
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
  public int deleteMerchantConfigs(Long[] ids);
  /**
   * 创建数据库
   *
   * @param merchantConfig 商户配置信息
   * @return 结果
   */
  public void createDataBase(MerchantConfig merchantConfig);
  /**
   * 读取sql文件并执行
   *
   * @param merchantConfig 商户配置信息
   * @return 结果
   */
  public void executeSql(MerchantConfig merchantConfig);

  public void runSqlFromAbsolutePath(MerchantConfig merchantConfig);

  public String checkDbName(MerchantConfig merchantConfig);

  public MerchantConfig selectMerchantConfigByDomainName(String domainName);
}
