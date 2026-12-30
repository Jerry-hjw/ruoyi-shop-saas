package com.ruoyi.system.config;

public class UserContext {
    private static final ThreadLocal<String> DOMAIN_NAME = new ThreadLocal<>();

    public static void set(String domainName) { DOMAIN_NAME.set(domainName); }
    public static String get() { return DOMAIN_NAME.get(); }
    public static void clear() { DOMAIN_NAME.remove(); }
}
