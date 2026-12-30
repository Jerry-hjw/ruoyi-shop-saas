package com.ruoyi.framework.aspectj;

import com.ruoyi.common.annotation.DLock;
import com.ruoyi.common.core.redis.CacheUtil;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.regex.Pattern;

/**
 * 使用环绕切面在方法执行前获取锁, 方法执行后或者抛出异常时释放锁
 * 获取到前会一直阻塞, 获取成功后执行方法, 方法执行结束在 finally 块中调用 unLock 释放锁
 *
 * @author yuelong.liang
 */
@Component
@Aspect
public class DistributedLockAspect {

    private static final Logger log = LoggerFactory.getLogger(DistributedLockAspect.class);

    /**
     * spring el 表达式解析器, 线程安全
     */
    private ExpressionParser parser = new SpelExpressionParser();

    /**
     * 普通字符串正则表达式
     * 符合该正则表达式的 DLock.key 的值加上 use 直接作为分布式锁的 key
     * 不进行 springEL 表达式解析
     */
    private Pattern pattern = Pattern.compile("[\\w-]+");

    @Pointcut(value = "@annotation(com.ruoyi.common.annotation.DLock)")
    public void distributedLock() {
    }

    @Around(value = "distributedLock()")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        Method method = ((MethodSignature) joinPoint.getSignature()).getMethod();
        DLock dLock = method.getAnnotation(DLock.class);
        String key;
        if (pattern.matcher(dLock.key()).matches()) {
            // 普通字符串，作为 key
            key = dLock.use() + dLock.key();
        } else {
            // el 表达式，解析出值后, 将值作为 key
            StandardEvaluationContext context = getContext(joinPoint);
            key = dLock.use() + parser.parseExpression(dLock.key()).getValue(context);
        }
        try {
            Object result;
            switch (dLock.type()) {
                case BEFORE:
                    CacheUtil.getLock(key);
                    log.info("加锁成功===方法名：" + method.getName() + "  锁名称：" + key);
                    result = joinPoint.proceed();
                    break;
                case AFTER:
                    result = joinPoint.proceed();
                    CacheUtil.unlock(key);
                    log.info("返回解锁===方法名：" + method.getName() + " 锁名称：" + key);
                    break;
                default:
                    CacheUtil.getLock(key);
                    log.info("加锁成功===方法名：" + method.getName() + " 锁名称：" + key);
                    result = joinPoint.proceed();
                    CacheUtil.unlock(key);
                    log.info("返回解锁===方法名：" + method.getName() + " 锁名称：" + key);
            }
            return result;
        } catch (Exception e) {
            CacheUtil.unlock(key);
            log.info("异常解锁===方法名：" + method.getName() + " 锁名称：" + key);
            throw e;
        }
    }

    public StandardEvaluationContext getContext(JoinPoint joinPoint) {
        Object[] args = joinPoint.getArgs();
        String[] paramNames = ((MethodSignature) joinPoint.getSignature()).getParameterNames();
        StandardEvaluationContext context = new StandardEvaluationContext();
        for (int i = 0; i < paramNames.length; i++) {
            context.setVariable(paramNames[i], args[i]);
        }
        return context;
    }
}
