package com.ruoyi.common.core.redis;



import com.ruoyi.common.utils.PropertiesFileUtil;

import java.util.List;

public class CacheUtil {
    private static CacheManager cacheManager;
    private static CacheManager lockManager;

    private static Integer expiresTime;

    private CacheUtil() {
    }

    public static void setCacheManager(CacheManager cacheManager) {
        CacheUtil.cacheManager = cacheManager;
    }

    public static void setLockManager(CacheManager cacheManager) {
        CacheUtil.lockManager = cacheManager;
    }

    public static CacheManager getCache() {
        return cacheManager;
    }

    public static CacheManager getLockManager() {
        return lockManager;
    }

    /**
     * 获取锁
     */
    public static boolean tryLock(String key) {
        int expires = 1000 * PropertiesFileUtil.getInstance("application.yml").getInt("redis.lock.expires", 180);
        return lockManager.setnx(key, expires);
    }

    /**
     * 获取锁
     */
    public static boolean getLock(String key) {
        return lockManager.lock(key);
    }

    /**
     * 获取锁
     *
     * @throws InterruptedException
     */
    public static boolean getTryLock(String key, long time) throws InterruptedException {
        return lockManager.tryLock(key, time);
    }

    /**
     * 解锁
     */
    public static void unlock(String key) {
        lockManager.unlock(key);
    }

    public static CacheUtil getInstance() {
    	return new CacheUtil();
	}

	public static void unlock(List<String> keys) {
        if (keys != null) {
            for (String key : keys) {
                unlock(key);
            }
        }
    }

    public static Integer getExpiresTime() {
        return expiresTime;
    }

    public static void setExpiresTime(Integer expiresTime) {
        CacheUtil.expiresTime = expiresTime;
    }
}
