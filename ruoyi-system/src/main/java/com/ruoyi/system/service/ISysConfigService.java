package com.ruoyi.system.service;

import java.util.List;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.system.domain.SysConfig;
import com.ruoyi.system.domain.SysConfigType;

/**
 * 参数配置 服务层
 *
 * @author ruoyi
 */
public interface ISysConfigService {

    /**
     * 查询参数配置信息
     *
     * @param id 参数配置ID
     * @return 参数配置信息
     */
    public SysConfig selectConfigById(Long id);

    /**
     * 根据键名查询参数配置信息
     *
     * @param configKey 参数键名
     * @return 参数键值
     */
    public String selectConfigByKey(String configKey);

    /**
     * 查询参数配置列表
     *
     * @param config 参数配置信息
     * @return 参数配置集合
     */
    public List<SysConfig> selectConfigList(SysConfig config);

    /**
     * 新增参数配置
     *
     * @param config 参数配置信息
     * @return 结果
     */
    public int insertConfig(SysConfig config);

    /**
     * 修改参数配置
     *
     * @param config 参数配置信息
     * @return 结果
     */
    public int updateConfig(SysConfig config);

    /**
     * 批量刪除参数信息
     *
     * @param ids 需要刪除的参数ID
     * @return 结果
     */
    public int deleteConfigByIds(Long[] ids);

    /**
     * 清空缓存数据
     */
    public void clearCache();

    /**
     * 校验参数键名是否唯一
     *
     * @param config 参数信息
     * @return 结果
     */
    public String checkConfigKeyUnique(SysConfig config);

    SysConfig selectSysConfigByKey(String configKey);

    SysConfig getByKeyAndLanguage(String key, String language);

    SysConfig selectConfig(SysConfig params);

    SysConfig selectConfigByDefaultUnitAndConfigKey(SysConfig params);

    String getByTypeKeyAndConfigKey(String typeKey,String configKey);

    String getConfigValueByConfigKey(String configKey);

    List<SysConfig> getUnitList(SysConfig params);

    List<SysConfig> getListByConfigTypeId(Long configTypeId);

    String getOne(String configKey);
}
