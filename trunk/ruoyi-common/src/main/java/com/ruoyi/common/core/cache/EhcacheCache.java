package com.ruoyi.common.core.cache;

import com.alibaba.fastjson.JSON;
import com.ruoyi.common.core.domain.model.LoginUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.concurrent.ConcurrentMapCache;
import org.springframework.cache.ehcache.EhCacheCache;
import org.springframework.cache.support.SimpleCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.DependsOn;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import net.sf.ehcache.Element;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * Ehcache 缓存工具类
 *
 * @author Ben.
 **/
@SuppressWarnings(value = {"unchecked", "rawtypes"})
@Component
@ConditionalOnProperty(prefix = "ruoyi", name = "cache", havingValue = "ehcache")
@EnableCaching
public class EhcacheCache implements SystemCacheManager {

//    @Autowired
//    private MyCacheManager manager;

    private static CacheManager manager;

    @Bean
    public CacheManager cacheManager() {
        SimpleCacheManager cacheManager = new SimpleCacheManager();
        cacheManager.setCaches(Arrays.asList(new ConcurrentMapCache("myCache")));
        if(manager == null){
            manager = cacheManager;
        }
        return cacheManager;
    }
    /**
     * 缓存基本的对象，Integer、String、实体类等
     *
     * @param key   缓存的键值
     * @param value 缓存的值
     */
    public <T> void setCacheObject(final String key, final T value) {
        Cache cache = manager.getCache("myCache");
        cache.put(key,value);
    }

    /**
     * 缓存基本的对象，Integer、String、实体类等
     *
     * @param key      缓存的键值
     * @param value    缓存的值
     * @param timeout  时间
     * @param timeUnit 时间颗粒度
     */
    public <T> void setCacheObject(final String key, final T value, final Integer timeout, final TimeUnit timeUnit) {
        Cache manager2 = manager.getCache("myCache");
        manager2.put(key,value);
    }

    /**
     * 设置有效时间
     *
     * @param key     Redis键
     * @param timeout 超时时间
     * @return true=设置成功；false=设置失败
     */
    public boolean expire(final String key, final long timeout) {
        return false;
    }

    /**
     * 设置有效时间
     *
     * @param key     Redis键
     * @param timeout 超时时间
     * @param unit    时间单位
     * @return true=设置成功；false=设置失败
     */
    public boolean expire(final String key, final long timeout, final TimeUnit unit) {
        return false;
    }

    /**
     * 获得缓存的基本对象。
     *
     * @param key 缓存键值
     * @return 缓存键值对应的数据
     */
//    @Cacheable(value = "myCache",key = "#key")
    public <T> T getCacheObject(final String key) {
        T t = null;
        Cache manager2 = manager.getCache("myCache");
        Cache.ValueWrapper element = manager2.get(key);
        if(element != null){
            t = (T) element.get();
        }
        return t;
    }

    /**
     * 刪除单个对象
     *
     * @param key
     */
    public boolean deleteObject(final String key) {
        Cache manager2 = manager.getCache("myCache");
        manager2.evict(key);
        return true;
    }

    /**
     * 刪除集合对象
     *
     * @param collection 多个对象
     * @return
     */
    public long deleteObject(final Collection collection) {
        if(collection == null){
            return 0;
        }
        Cache manager2 = manager.getCache("myCache");
        for(String key:(List<String>)collection){
            manager2.evict(key);
        }
        return collection.size();
    }

    /**
     * 缓存List数据
     *
     * @param key      缓存的键值
     * @param dataList 待缓存的List数据
     * @return 缓存的对象
     */
    public <T> long setCacheList(final String key, final List<T> dataList) {
        Cache manager2 = manager.getCache("myCache");
        manager2.put(key,dataList);
        return 1;
    }

    /**
     * 获得缓存的list对象
     *
     * @param key 缓存的键值
     * @return 缓存键值对应的数据
     */
    public <T> List<T> getCacheList(final String key) {
        List<T> t = null;
        Cache manager2 = manager.getCache("myCache");
        Cache.ValueWrapper element = manager2.get(key);
        if(element != null){
            t = (List<T>) element.get();
        }
        return t;
    }

    /**
     * 缓存Set
     *
     * @param key     缓存键值
     * @param dataSet 缓存的数据
     * @return 缓存数据的对象
     */
    public <T> long setCacheSet(final String key, final Set<T> dataSet) {
        return 0;
    }

    /**
     * 获得缓存的set
     *
     * @param key
     * @return
     */
    public <T> Set<T> getCacheSet(final String key) {
        return null;
    }

    /**
     * 缓存Map
     *
     * @param key
     * @param dataMap
     */
    public <T> void setCacheMap(final String key, final Map<String, T> dataMap) {
    }

    /**
     * 获得缓存的Map
     *
     * @param key
     * @return
     */
    public <T> Map<String, T> getCacheMap(final String key) {
        return null;
    }

    /**
     * 往Hash中存入数据
     *
     * @param key   Redis键
     * @param hKey  Hash键
     * @param value 值
     */
    public <T> void setCacheMapValue(final String key, final String hKey, final T value) {
    }

    /**
     * 获取Hash中的数据
     *
     * @param key  Redis键
     * @param hKey Hash键
     * @return Hash中的对象
     */
    public <T> T getCacheMapValue(final String key, final String hKey) {
        return null;
    }

    /**
     * 获取多个Hash中的数据
     *
     * @param key   Redis键
     * @param hKeys Hash键集合
     * @return Hash对象集合
     */
    public <T> List<T> getMultiCacheMapValue(final String key, final Collection<Object> hKeys) {
        return null;
    }

    /**
     * 获得缓存的基本对象列表
     *
     * @param pattern 字符串前缀
     * @return 对象列表
     */
    public Collection<String> keys(final String pattern) {
        Map<String,Object> map = (Map<String, Object>) manager.getCache("myCache").getNativeCache();
        return this.keys(map,pattern);
    }

    /**
     * 模糊查询key并返回keys列表
     */

    public Collection<String> keys(Map<String,Object> map,String pattern){
        Collection<String> keys = new ArrayList<String>();
        for(String key:map.keySet()){
            if(key.contains(pattern)){
                keys.add(key);
            }
        }
        return keys;
    }


}
