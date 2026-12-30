package com.ruoyi.framework.aspectj;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.enums.BusinessStatus;
import com.ruoyi.common.enums.HttpMethod;
import com.ruoyi.common.utils.ServletUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.ip.IpUtils;
import com.ruoyi.common.utils.spring.SpringUtils;
import com.ruoyi.framework.manager.AsyncManager;
import com.ruoyi.framework.manager.factory.AsyncFactory;
import com.ruoyi.framework.web.service.TokenService;
import com.ruoyi.system.domain.SysOperLog;
import com.ruoyi.system.service.ISysOperLogService;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.Signature;
import org.aspectj.lang.annotation.*;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.HandlerMapping;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 操作日志记录处理
 *
 * @author ruoyi
 */
@Aspect
@Component
public class LogAspect
{
    private static final Logger log = LoggerFactory.getLogger(LogAspect.class);

    // 配置织入点
    @Pointcut("@annotation(com.ruoyi.common.annotation.Log)")
    public void logPointCut()
    {
    }

    /**
     * 处理请求前执行
     */
    @Before("logPointCut()")
    public void doBefore(JoinPoint joinPoint){
        String methodName = joinPoint.getSignature().getName();
        String controllerName = joinPoint.getTarget().getClass().getName();
        if ("add".equals(methodName) || methodName.contains("get") || methodName.contains("list") || methodName.contains("List") || ("changeStatus".equals(methodName) && ("com.ruoyi.cms.controller.CmsNewsController".equals(controllerName) || "com.ruoyi.cms.controller.CmsPosterNewsController".equals(controllerName))) || ("changeSwitchStatus".equals(methodName) && "com.ruoyi.cms.controller.MarketConfigController".equals(controllerName)) || ("com.ruoyi.market.controller.BRVendorGateController".equals(controllerName) && "edit".equals(methodName)) || ("com.ruoyi.market.controller.BRElectronicCashiterItemsCategoryController".equals(controllerName) && "edit".equals(methodName))){

        }else {
            Object[] o = joinPoint.getArgs();
            String objectJson;
            String returnData;
            try {
                returnData = getData(joinPoint);
                SysOperLog sysOperLog = new SysOperLog();
                sysOperLog.setUpdateBefore(returnData);
                // 保存数据库
                if (StringUtils.isNotBlank(sysOperLog.getTitle())) {
                	 SpringUtils.getBean(ISysOperLogService.class).insertOperlog(sysOperLog);
                }
                Map<String,Object> logIdMap = new HashMap<>();
                logIdMap.put("logId",sysOperLog.getId());
                String logIdJson = JSON.toJSONString(logIdMap);
                if ("remove".equals(methodName)){
                    if (o.length != 0){
                        o[0] = JSONObject.parseObject(logIdJson);
                    }
                }else {
                    logIdJson = logIdJson.replace("{",",");
                    if (StringUtils.isNotNull(o) && o.length != 0){
                        objectJson = JSON.toJSONString(o[0]);
                        objectJson = objectJson.replace("}",logIdJson);
                        o[0] = JSONObject.parseObject(objectJson);
                    }
                }

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }


    public String getData(JoinPoint joinPoint) {
        Object[] o = joinPoint.getArgs();
        String controllerName = joinPoint.getTarget().getClass().getName();
        Class controllerClass;
        String idStr = null;
        Long idLong = null;
        Object object = null;
        Map<String, Object> map = null;
        String objectJson = null;
        String returnData = "";
        List<Object> list = null;
        try {
            controllerClass = Class.forName(controllerName);
            Object controllerObject = SpringUtils.getBean(controllerClass);
            if (StringUtils.isNotNull(o) && o.length != 0) {
                object = o[0];
            }
            if (StringUtils.isNotNull(object)) {
                objectJson = JSON.toJSONString(object);
            }
            if ("remove".equals(joinPoint.getSignature().getName())){
                list = JSON.parseArray(objectJson);
            } else {
                map = (Map<String, Object>) JSON.parse(objectJson);
            }

            if (StringUtils.isNotNull(map)) {
                idStr = String.valueOf(map.get("id"));
                if ("null".equals(idStr)){
                    idStr = String.valueOf(map.get("idStr"));
                    if ("null".equals(idStr)){
                    	idStr = "0";
                    }
                }
                try {
                    try {
                        idLong = Long.parseLong(idStr);
                    } catch (NumberFormatException e) {
                        e.printStackTrace();
                    }
                } catch (NumberFormatException e) {
                    e.printStackTrace();
                }
            }
            if ("remove".equals(joinPoint.getSignature().getName()) && StringUtils.isNotNull(list)){
                idStr = String.valueOf(list.get(0));
                try {
                    idLong = Long.parseLong(idStr);
                } catch (NumberFormatException e) {
                    e.printStackTrace();
                }
            }
            for (Method method : controllerClass.getDeclaredMethods()) {
                String methodName = method.getName();
                if ("getInfo".equals(methodName)) {
                    try {
                       if (StringUtils.isNotNull(list)){
                           for (int i = 0;i < list.size();i++){
                               Map<String,Object> m = (Map<String,Object>)JSON.parse(JSON.toJSONString(method.invoke(controllerObject, String.valueOf(list.get(i)))));
                               Object data = m.get("data");
                               returnData = returnData + JSON.toJSONString(data);
                           }
                       }else {
                           Map<String,Object> m = (Map<String,Object>)JSON.parse(JSON.toJSONString(method.invoke(controllerObject, idStr)));
                           returnData = JSON.toJSONString(m.get("data"));
                       }

                    } catch (IllegalAccessException e) {
                        //e.printStackTrace();
//                        log.info(e.getMessage(), e);
                    } catch (IllegalArgumentException e) {
                        //e.printStackTrace();
//                        log.info(e.getMessage(), e);
                        if (StringUtils.isNotNull(list)){
                            for (int i = 0; i < list.size(); i++) {
                                if (i == list.size()){
                                    Map<String,Object> m = (Map<String,Object>)JSON.parse(JSON.toJSONString(method.invoke(controllerObject, Long.valueOf(String.valueOf(list.get(i))))));
                                    Object data = m.get("data");
                                    returnData = returnData + JSON.toJSONString(data);
                                }else {
                                    Map<String,Object> m = (Map<String,Object>)JSON.parse(JSON.toJSONString(method.invoke(controllerObject, Long.valueOf(String.valueOf(list.get(i))))));
                                    Object data = m.get("data");
                                    returnData = returnData + JSON.toJSONString(data) + ",";
                                }
                            }
                        }else {
                            Map<String,Object> m = (Map<String,Object>)JSON.parse(JSON.toJSONString(method.invoke(controllerObject, idLong)));
                            returnData = JSON.toJSONString(m.get("data"));
                        }
                    } catch (InvocationTargetException e) {
                        //e.printStackTrace();
//                        log.info(e.getMessage(), e);
                    }
                }
            }
        }catch (Exception e){
            //e.printStackTrace();
//            log.info(e.getMessage(), e);
        }
        return returnData;
    }

    /**
     * 处理完请求后执行
     *
     * @param joinPoint 切点
     */
    @AfterReturning(pointcut = "logPointCut()", returning = "jsonResult")
    public void doAfterReturning(JoinPoint joinPoint, Object jsonResult)
    {
        String methodName = joinPoint.getSignature().getName();
//        List<String> methods = new ArrayList<>();
//        methods.add("get");
//        methods.add("list");
//        methods.add("List");
//        if (!methods.contains(methodName) && !methodName.contains("List")){
//            handleLog(joinPoint, null, jsonResult);
//        }
        if (methodName.contains("list") || methodName.contains("get") || methodName.contains("List")){

        }else {
            handleLog(joinPoint, null, jsonResult);
        }

    }

    /**
     * 拦截异常操作
     *
     * @param joinPoint 切点
     * @param e 异常
     */
    @AfterThrowing(value = "logPointCut()", throwing = "e")
    public void doAfterThrowing(JoinPoint joinPoint, Exception e)
    {
        handleLog(joinPoint, e, null);
    }

    protected void handleLog(final JoinPoint joinPoint, final Exception e, Object jsonResult)
    {
        try
        {
            // 获得注解
            Log controllerLog = getAnnotationLog(joinPoint);
            if (controllerLog == null || StringUtils.isBlank(controllerLog.title()))
            {
                return;
            }

            // 获取当前的用户
            LoginUser loginUser = SpringUtils.getBean(TokenService.class).getLoginUser(ServletUtils.getRequest());

            // *========数据库日志=========*//
            SysOperLog operLog = new SysOperLog();
            operLog.setStatus(BusinessStatus.SUCCESS.ordinal());
            // 请求的地址
            String ip = IpUtils.getIpAddr(ServletUtils.getRequest());
            operLog.setOperIp(ip);
            // 返回参数
            operLog.setJsonResult(JSON.toJSONString(jsonResult));

            operLog.setOperUrl(ServletUtils.getRequest().getRequestURI());
            if (loginUser != null)
            {
                operLog.setOperName(loginUser.getUsername());
            }

            if (e != null)
            {
                operLog.setStatus(BusinessStatus.FAIL.ordinal());
                operLog.setErrorMsg(StringUtils.substring(e.getMessage(), 0, 2000));
            }
            // 设置方法名称
            String className = joinPoint.getTarget().getClass().getName();
            String methodName = joinPoint.getSignature().getName();
            operLog.setMethod(className + "." + methodName + "()");
            // 设置请求方式
            operLog.setRequestMethod(ServletUtils.getRequest().getMethod());
            // 处理设置注解上的参数
            getControllerMethodDescription(joinPoint, controllerLog, operLog);
            Object object = joinPoint.getArgs()[0];
            String objectJson = JSON.toJSONString(object);

            Map<String,Object> map = null;
            try {
                map = (Map<String, Object>) JSON.parse(objectJson);
            } catch (Exception exception) {
                exception.printStackTrace();
            }
            if (StringUtils.isNotNull(map) && StringUtils.isNotNull(map.get("logId"))){
                operLog.setId(Long.valueOf(String.valueOf(map.get("logId"))));
            }
            if ("remove".equals(methodName)){

            }else {
//                String newDataJson = JSON.toJSONString(operLog.getOperParam());
                if ("changeStatus".equals(methodName) && ("com.ruoyi.cms.controller.CmsNewsController".equals(className) || "com.ruoyi.cms.controller.CmsPosterNewsController".equals(className))){

                }else {
                    String newDataJson = getData(joinPoint);
                    operLog.setUpdateAfter(newDataJson);
                }

            }

            // 保存数据库
            AsyncManager.me().execute(AsyncFactory.recordOper(operLog));
        }
        catch (Exception exp)
        {
            // 记录本地异常日志
            log.error("==前置通知异常==");
            log.error("异常信息:{}", exp.getMessage());
            exp.printStackTrace();
        }
    }

    /**
     * 获取注解中对方法的描述信息 用于Controller层注解
     *
     * @param log 日志
     * @param operLog 操作日志
     * @throws Exception
     */
    public void getControllerMethodDescription(JoinPoint joinPoint, Log log, SysOperLog operLog) throws Exception
    {
        // 设置action动作
        operLog.setBusinessType(log.businessType().ordinal());
        // 设置标题
        operLog.setTitle(log.title());
        // 设置操作人类别
        operLog.setOperatorType(log.operatorType().ordinal());
        // 是否需要保存request，参数和值
        if (log.isSaveRequestData())
        {
            // 获取参数的信息，传入到数据库中。
            setRequestValue(joinPoint, operLog);
        }
    }

    /**
     * 获取请求的参数，放到log中
     *
     * @param operLog 操作日志
     * @throws Exception 异常
     */
    private void setRequestValue(JoinPoint joinPoint, SysOperLog operLog) throws Exception
    {
        String requestMethod = operLog.getRequestMethod();
        if (HttpMethod.PUT.name().equals(requestMethod) || HttpMethod.POST.name().equals(requestMethod))
        {
            String params = argsArrayToString(joinPoint.getArgs());
            operLog.setOperParam(StringUtils.substring(params, 0, 2000));
        }
        else
        {
            Map<?, ?> paramsMap = (Map<?, ?>) ServletUtils.getRequest().getAttribute(HandlerMapping.URI_TEMPLATE_VARIABLES_ATTRIBUTE);
            operLog.setOperParam(StringUtils.substring(paramsMap.toString(), 0, 2000));
        }
    }

    /**
     * 是否存在注解，如果存在就获取
     */
    private Log getAnnotationLog(JoinPoint joinPoint) throws Exception
    {
        Signature signature = joinPoint.getSignature();
        MethodSignature methodSignature = (MethodSignature) signature;
        Method method = methodSignature.getMethod();

        if (method != null)
        {
            return method.getAnnotation(Log.class);
        }
        return null;
    }

    /**
     * 参数拼装
     */
    private String argsArrayToString(Object[] paramsArray)
    {
        StringBuilder params = new StringBuilder();
        if (paramsArray != null && paramsArray.length > 0)
        {
            for (Object o : paramsArray) {
                if (!isFilterObject(o) && o != null) {
                    Object jsonObj = JSON.toJSON(o);
                    if (StringUtils.isNotNull(jsonObj)) {
                        params.append(jsonObj).append(" ");
                    }
                }
            }
        }
        return params.toString().trim();
    }

    /**
     * 判断是否需要过滤的对象。
     *
     * @param o 对象信息。
     * @return 如果是需要过滤的对象，则返回true；否则返回false。
     */
    public boolean isFilterObject(final Object o)
    {
        return o instanceof MultipartFile || o instanceof HttpServletRequest || o instanceof HttpServletResponse;
    }
}
