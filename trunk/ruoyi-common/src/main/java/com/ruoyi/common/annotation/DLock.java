package com.ruoyi.common.annotation;

import java.lang.annotation.*;

/**
 * 分布式锁
 * 全称： distributed lock
 * 使用在方法上, 指定 key, 方法执行前会调用
 * CacheUtil.getLock(key); 获取锁
 * 获取到前会一直阻塞, 获取成功后执行方法, 方法执行结束在 finally 块中调用 unLock 释放锁
 * <p>
 * 不能用在 private、protected、static、final 修饰的方法上
 *
 * @author yuelong.liang
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface DLock {

    /**
     * 锁的 key, 不能为空
     * 用法： 常量字符串或者 spring EL表达式
     * 例：
     * 用 goods 的 id 作为 key:
     *
     * @DLock(key = "#goods.id")
     * public void run(Goods goods, OrderForm orderForm) {}
     */
    String key();

    /**
     * 用途，如订单、库存、商品等
     * 避免不同用途的 key 相同的情况
     *
     * @see
     */
    String use() default "";

    /**
     * 锁类型
     *
     * @return type
     */
    LockType type() default LockType.AROUND;

    enum LockType {
        // 环绕, 在方法执行前加锁，方法执行完或者异常解锁
        AROUND,
        // 只在方法执行前加锁, 方法执行完不会解锁，需要配合 AFTER 使用，适用于分方法加解锁
        BEFORE,
        // 在方法执行后解锁，需配合 BEFORE 使用，适用于分方法加解锁
        AFTER,
    }
}
