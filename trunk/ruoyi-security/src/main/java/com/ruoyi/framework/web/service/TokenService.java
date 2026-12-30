package com.ruoyi.framework.web.service;

import com.ruoyi.common.constant.Constants;
import com.ruoyi.common.core.cache.SystemCacheManager;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.enums.LanguageEnum;
import com.ruoyi.common.utils.ServletUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.ip.AddressUtils;
import com.ruoyi.common.utils.ip.IpUtils;
import com.ruoyi.common.utils.uuid.IdUtils;
import eu.bitwalker.useragentutils.UserAgent;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ClaimsMutator;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * token验证处理
 *
 * @author ruoyi
 */
@Component
public class TokenService
{
    private static final Logger log = LoggerFactory.getLogger(TokenService.class);
    // 令牌自定义标识
    @Value("${token.header:Authorization}")
    private String header;

    // 令牌秘钥
    @Value("${token.secret:abcdefghijklmnopqrstuvwxyz}")
    private String secret;

    // 令牌有效期（默认30分钟）
    @Value("${token.expireTime:30}")
    private int expireTime;

    @Value("${token.expireTimeForPos:30}")
    private int expireTimeForPos;

    @Value("${token.expireTimeForSmc:30}")
    private int expireTimeForSmc;

    protected static final long MILLIS_SECOND = 1000;

    protected static final long MILLIS_MINUTE = 60 * MILLIS_SECOND;

    private static final Long MILLIS_MINUTE_TEN = 20 * 60 * 1000L;

    @Resource
    private SystemCacheManager systemCacheManager;

    /**
     * 获取用户实名认证信息
     *
     * @return 用户信息
     */
    public LoginUser getLoginUser(HttpServletRequest request)
    {
        // 获取请求携带的令牌
        String token = getToken(request);
        // 过滤掉Kerberos的sso认证
        if (StringUtils.isNotEmpty(token) && !token.startsWith("Negotiate "))
        {
            Claims claims = parseToken(token);
            // 解析对应的权限以及用户信息
            String uuid = (String) claims.get(Constants.LOGIN_USER_KEY);
            String userKey = getTokenKey(uuid);
            LoginUser user = systemCacheManager.getCacheObject(userKey);
            return user;
        }
        return null;
    }


    /**
     * 设置用户实名认证信息
     */
    public void setLoginUser(LoginUser loginUser)
    {
        if (StringUtils.isNotNull(loginUser) && StringUtils.isNotEmpty(loginUser.getToken()))
        {
            refreshToken(loginUser);
        }
    }

    /**
     * 获取用户实名认证信息
     *
     * @return 用户信息
     */
    public void delLoginUser(HttpServletRequest request)
    {
        // 获取请求携带的令牌
        String token = getToken(request);
        // 过滤掉Kerberos的sso认证
        this.delLoginUser(token);
    }

    /**
     * 刪除用户实名认证信息
     */
    public void delLoginUser(String token)
    {
        if (StringUtils.isNotEmpty(token))
        {
            Claims claims = null;
            try {
                claims = parseToken(token);
            } catch (Exception e) {
                //有可能token不是JWT token
                log.info("---------------this is a invaild token: " + token);
            }
            if(claims != null) {
                // 解析对应的权限以及用户信息
                String uuid = (String) claims.get(Constants.LOGIN_USER_KEY);
                String userKey = getTokenKey(uuid);
                systemCacheManager.deleteObject(userKey);
            }
        }
    }

    /**
     * 创建令牌
     *
     * @param loginUser 用户信息
     * @return 令牌
     */
    public String createToken(LoginUser loginUser)
    {
        String token = IdUtils.fastUUID();
        loginUser.setToken(token);
        setUserAgent(loginUser);
        refreshToken(loginUser);

        Map<String, Object> claims = new HashMap<>();
        claims.put(Constants.LOGIN_USER_KEY, token);
        return createToken(claims);
    }

    /**
     * 验证令牌有效期，相差不足20分钟，自动刷新缓存
     *
     * @param loginUser
     * @return 令牌
     */
    public void verifyToken(LoginUser loginUser)
    {
        long expireTime = loginUser.getExpireTime();
        long currentTime = System.currentTimeMillis();
        if (expireTime - currentTime <= MILLIS_MINUTE_TEN)
        {
            refreshToken(loginUser);
        }
    }

    /**
     * 刷新令牌有效期
     *
     * @param loginUser 登录信息
     */
    public void refreshToken(LoginUser loginUser)
    {
        loginUser.setLoginTime(System.currentTimeMillis());
        loginUser.setExpireTime(loginUser.getLoginTime() + expireTime * MILLIS_MINUTE);
        // 根据uuid将loginUser缓存
        String userKey = getTokenKey(loginUser.getToken());
        systemCacheManager.setCacheObject(userKey, loginUser, expireTime, TimeUnit.MINUTES);
    }

    /**
     * 刷新登录pos令牌有效期
     *
     * @param loginUser 登录信息
     */
    public void refreshTokenForPos(LoginUser loginUser)
    {
        loginUser.setLoginTime(System.currentTimeMillis());
        loginUser.setExpireTime(loginUser.getLoginTime() + expireTimeForPos * MILLIS_MINUTE);
        // 根据uuid将loginUser缓存
        String userKey = getTokenKey(loginUser.getToken());
        systemCacheManager.setCacheObject(userKey, loginUser, expireTimeForPos, TimeUnit.MINUTES);
    }


    /**
     * 刷新登录smc令牌有效期
     *
     * @param loginUser 登录信息
     */
    public void refreshTokenForSmc(LoginUser loginUser)
    {
        loginUser.setLoginTime(System.currentTimeMillis());
        loginUser.setExpireTime(loginUser.getLoginTime() + expireTimeForSmc * MILLIS_MINUTE);
        // 根据uuid将loginUser缓存
        String userKey = getTokenKey(loginUser.getToken());
        systemCacheManager.setCacheObject(userKey, loginUser, expireTimeForSmc, TimeUnit.MINUTES);
    }

    /**
     * 设置用户代理信息
     *
     * @param loginUser 登录信息
     */
    public void setUserAgent(LoginUser loginUser)
    {
        UserAgent userAgent = UserAgent.parseUserAgentString(ServletUtils.getRequest().getHeader("User-Agent"));
        String ip = IpUtils.getIpAddr(ServletUtils.getRequest());
        loginUser.setIpaddr(ip);
        loginUser.setLoginLocation(AddressUtils.getRealAddressByIP(ip));
        loginUser.setBrowser(userAgent.getBrowser().getName());
        loginUser.setOs(userAgent.getOperatingSystem().getName());
    }

  /**
   * 创建令牌
   *
   * @param loginUser 用户信息
   * @return 令牌
   */
  public Map<String, Object> createMerchantToken(LoginUser loginUser)
  {
    String token = IdUtils.fastUUID();
    loginUser.setToken(token);
    setUserAgent(loginUser);
    refreshToken(loginUser);

    Map<String, Object> claims = new HashMap<>();
    claims.put(Constants.LOGIN_USER_KEY, token);
    return claims;
  }
    /**
     * 从数据声明生成令牌
     *
     * @param claims 数据声明
     * @return 令牌
     */
    private String createToken(Map<String, Object> claims)
    {
        String token = Jwts.builder()
                .setClaims(claims)
                .signWith(SignatureAlgorithm.HS512, secret).compact();
        return token;
    }

    /**
     * 从令牌中获取数据声明
     *
     * @param token 令牌
     * @return 数据声明
     */
    private Claims parseToken(String token)
    {
        return Jwts.parser()
                .setSigningKey(secret)
                .parseClaimsJws(token)
                .getBody();
    }

    /**
     * 从令牌中获取用户名
     *
     * @param token 令牌
     * @return 用户名
     */
    public String getUsernameFromToken(String token)
    {
        Claims claims = parseToken(token);
        return claims.getSubject();
    }

    /**
     * 从令牌中获取语言
     */
    public String getLanguage(){
        LoginUser loginUser = this.getLoginUser(ServletUtils.getRequest());
        if(StringUtils.isEmpty(loginUser.getLanguage())){
            loginUser.setLanguage(LanguageEnum.CN.getName());
            this.setLoginUser(loginUser);
        }
        return loginUser.getLanguage();
    }

    /**
     * 获取请求token
     *
     * @param request
     * @return token
     */
    private String getToken(HttpServletRequest request)
    {
        String token = request.getHeader(header);
        if (StringUtils.isNotEmpty(token) && token.startsWith(Constants.TOKEN_PREFIX))
        {
            token = token.replace(Constants.TOKEN_PREFIX, "");
        }
        return token;
    }

    private String getTokenKey(String uuid)
    {
        return Constants.LOGIN_TOKEN_KEY + uuid;
    }

    /**
     * POS用户创建令牌
     *
     * @param loginUser 用户信息
     * @return 令牌
     */
    public String posCreateToken(LoginUser loginUser)
    {
        String token = IdUtils.fastUUID();
        loginUser.setToken(token);
        setUserAgent(loginUser);
        refreshTokenForPos(loginUser);

        Map<String, Object> claims = new HashMap<>();
        claims.put(Constants.POS_LOGIN_TOKEN_KEY, token);
        claims.put(Constants.LOGIN_USER_KEY, token);
        return createPosToken(claims, loginUser);
    }

    private String createPosToken(Map<String, Object> claims, LoginUser loginUser)
    {
        String token = Jwts.builder()
                .setClaims(claims)
                .signWith(SignatureAlgorithm.HS512, secret).compact();
        systemCacheManager.setCacheObject(loginUser.getOperatorModel().getAccount(), token);
        return token;
    }

    /**
     * SMC 用户创建令牌
     *
     * @param loginUser 用户信息
     * @return 令牌
     */
    public String smcCreateToken(LoginUser loginUser)
    {
        String token = IdUtils.fastUUID();
        loginUser.setToken(token);
        setUserAgent(loginUser);
        refreshTokenForSmc(loginUser);

        Map<String, Object> claims = new HashMap<>();
        claims.put(Constants.SMC_LOGIN_TOKEN_KEY, token);
        String result =  Jwts.builder()
                .setClaims(claims)
                .signWith(SignatureAlgorithm.HS512, secret).compact();
        systemCacheManager.setCacheObject(Constants.SMC_LOGIN_TOKEN_KEY+loginUser.getSmcMemberModel().getAreaCode() + loginUser.getSmcMemberModel().getPhone(), result);
        return result;
    }

    //smc删除用户
    public void delLoginSmc(String token)
    {
        if (StringUtils.isNotEmpty(token))
        {
            Claims claims = null;
            try {
                claims = parseToken(token);
            } catch (Exception e) {
                //有可能token不是JWT token
                log.info("---------------this is a invaild token: " + token);
            }
            if(claims != null) {
                // 解析对应的权限以及用户信息
                String uuid = (String) claims.get(Constants.SMC_LOGIN_TOKEN_KEY);
                String userKey = getTokenKey(uuid);
                systemCacheManager.deleteObject(userKey);
            }
        }
    }

    //pos机删除用户
    public void delLoginPos(String token)
    {
        if (StringUtils.isNotEmpty(token))
        {
            Claims claims = null;
            try {
                claims = parseToken(token);
            } catch (Exception e) {
                //有可能token不是JWT token
                log.info("---------------this is a invaild token: " + token);
            }
            if(claims != null) {
                // 解析对应的权限以及用户信息
                String uuid = (String) claims.get(Constants.POS_LOGIN_TOKEN_KEY);
                String userKey = getTokenKey(uuid);
                systemCacheManager.deleteObject(userKey);
            }
        }
    }

    public LoginUser getPosLoginUser(HttpServletRequest request)
    {
        // 获取请求携带的令牌
        String token = getToken(request);
        // 过滤掉Kerberos的sso认证
        if (StringUtils.isNotEmpty(token) && !token.startsWith("Negotiate "))
        {
            Claims claims = parseToken(token);
            // 解析对应的权限以及用户信息
            String uuid = (String) claims.get(Constants.POS_LOGIN_TOKEN_KEY);
            String userKey = getTokenKey(uuid);
            LoginUser user = systemCacheManager.getCacheObject(userKey);
            return user;
        }
        return null;
    }

    public LoginUser getSmcLoginUser(HttpServletRequest request)
    {
        // 获取请求携带的令牌
        String token = getToken(request);
        // 过滤掉Kerberos的sso认证
        if (StringUtils.isNotEmpty(token) && !token.startsWith("Negotiate "))
        {
            Claims claims = parseToken(token);
            // 解析对应的权限以及用户信息
            String uuid = (String) claims.get(Constants.SMC_LOGIN_TOKEN_KEY);
            String userKey = getTokenKey(uuid);
            return systemCacheManager.getCacheObject(userKey);
        }
        return null;
    }

}
