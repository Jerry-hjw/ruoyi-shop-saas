package com.ruoyi.system.mapper;

import java.util.List;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.system.domain.SysConfig;
import com.ruoyi.system.domain.SysConfigType;
import org.apache.ibatis.annotations.Param;

/**
 * 参数配置 数据层
 *
 * @author ruoyi
 */
public interface SysConfigMapper extends BaseMapper<SysConfig>
{
    /**
     * 查询参数配置信息
     *
     * @param config 参数配置信息
     * @return 参数配置信息
     */
    public SysConfig selectConfig(SysConfig config);

    /**
     * 查询参数配置列表
     *
     * @param config 参数配置信息
     * @return 参数配置集合
     */
    public List<SysConfig> selectConfigList(SysConfig config);

    /**
     * 根据键名查询参数配置信息
     *
     * @param configKey 参数键名
     * @return 参数配置信息
     */
    public SysConfig checkConfigKeyUnique(String configKey);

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
     * 刪除参数配置
     *
     * @param id 参数ID
     * @return 结果
     */
    public int deleteConfigById(Long id);

    /**
     * 批量刪除参数信息
     *
     * @param ids 需要刪除的参数ID
     * @return 结果
     */
    public int deleteConfigByIds(Long[] ids);

    public String selectConfigValueByTypeKeyAndConfigKey(@Param("typeKey") String typeKey, @Param("configKey") String configKey);

    public String getConfigValueByConfigKey(@Param("configKey") String configKey);

    List<SysConfig> getUnitList(SysConfig params);

    List<SysConfig> selectSysConfig(SysConfig sysConfig);

    int updateBatchSysConfig(@Param("sysConfig") SysConfig sysConfig,@Param("configTypeKey") String configTypeKey);

    List<SysConfig> getListByConfigTypeId(Long configTypeId);

    String getConfigValue(@Param("configKey")String configKey);
}
