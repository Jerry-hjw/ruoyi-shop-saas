package com.ruoyi.common.utils;

import org.apache.commons.configuration2.PropertiesConfiguration;
import org.apache.commons.configuration2.builder.fluent.Configurations;
import org.apache.commons.configuration2.ex.ConfigurationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;


/**
 * 资源文件读取工具
 *
 * @author Ben.
 */
public class PropertiesFileUtil {

    private static Logger logger = LoggerFactory.getLogger(PropertiesFileUtil.class);

    // 当打开多个资源文件时，缓存资源文件
    private static HashMap<String, PropertiesConfiguration> configMap = new HashMap<>();

    // 默认资源文件名称
    private static final String NAME = "config.properties";

    // 私有构造方法，创建单例
    private PropertiesFileUtil() {
    }

    public static synchronized PropertiesConfiguration getInstance() {
        return getInstance(NAME);
    }

    public static synchronized PropertiesConfiguration getInstance(String name) {
        PropertiesConfiguration propertiesConfiguration = configMap.get(name);
        if (propertiesConfiguration == null) {
            Configurations configs = new Configurations();
            try {
                propertiesConfiguration = configs.properties(name);
            } catch (ConfigurationException e) {
                logger.error("can not load properties file,name : " + name);
            }
            configMap.put(name, propertiesConfiguration);
        }
        return propertiesConfiguration;
    }
}
