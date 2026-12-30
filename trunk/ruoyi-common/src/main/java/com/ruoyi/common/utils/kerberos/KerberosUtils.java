package com.ruoyi.common.utils.kerberos;

import com.sun.security.auth.module.Krb5LoginModule;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.security.auth.Subject;
import javax.security.auth.callback.*;
import javax.security.auth.login.LoginException;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class KerberosUtils {

    private static final Logger log = LoggerFactory.getLogger(KerberosUtils.class);

    private static boolean isBackupLogining = false; // 登陸中
    private static Krb5LoginModule backupLoginModule = null;

    public static void login(String username, String password, String configDir) throws LoginException {
        if (isBackupLogining) {
            backupLoginModule.logout();
            isBackupLogining = false;
        }

        log.info("system property to specify the krb5 config: [java.security.krb5.conf]");
        if (StringUtils.isNotEmpty(configDir)) {
            // defalut cofigDir : "/etc/krb5.conf"
            System.setProperty("java.security.krb5.conf", configDir);
        }
        if (StringUtils.isNotEmpty(password)) {
            System.setProperty("javax.security.auth.login.password", password);
        }
        log.info(System.getProperty("java.version"));
        System.setProperty("sun.security.krb5.debug", "true");
        Subject subject = new Subject();

        backupLoginModule = new Krb5LoginModule();
        Map<String, String> optionMap = new HashMap<String, String>();
        optionMap.put("principal", username);
        optionMap.put("doNotPrompt", "false");
        optionMap.put("refreshKrb5Config", "true");
        optionMap.put("useTicketCache", "true");
        optionMap.put("renewTGT", "true");
        optionMap.put("useKeyTab", "true");
        optionMap.put("storeKey", "true");
        optionMap.put("isInitiator", "true");
        optionMap.put("debug", "true"); // switch on debug of the Java implementation

        KrbCallbackHandler krbCallbackHandler = new KrbCallbackHandler(username, password);
        backupLoginModule.initialize(subject, krbCallbackHandler, new HashMap<String, String>(), optionMap);

        boolean loginOk = backupLoginModule.login();
        log.info("======= login:  " + loginOk);

        boolean commitOk = backupLoginModule.commit();
        log.info("======= commit: " + commitOk);

        log.info("======= Subject: " + subject);

        isBackupLogining = true;
//        return subject;
    }

    public static void loginUseKeyTab(String servicePrincipal, String keyTab, String configDir) throws LoginException {

        log.info("system property to specify the krb5 config: [java.security.krb5.conf]");
        if (StringUtils.isNotEmpty(configDir)) {
            // defalut cofigDir : "/etc/krb5.conf"
            System.setProperty("java.security.krb5.conf", configDir);
        }
        log.info(System.getProperty("java.version"));
        System.setProperty("sun.security.krb5.debug", "true");
        Subject subject = new Subject();
        Krb5LoginModule loginModule = new Krb5LoginModule();

        Map<String, String> optionMap = new HashMap<String, String>();
        optionMap.put("keyTab", keyTab);
        optionMap.put("principal", servicePrincipal);
        optionMap.put("doNotPrompt", "false");
        optionMap.put("refreshKrb5Config", "true");
        optionMap.put("useTicketCache", "true");
        optionMap.put("renewTGT", "true");
        optionMap.put("useKeyTab", "true");
        optionMap.put("storeKey", "true");
        optionMap.put("isInitiator", "true");
        optionMap.put("debug", "true"); // switch on debug of the Java implementation
        KrbCallbackHandler krbCallbackHandler = new KrbCallbackHandler("", "");
        loginModule.initialize(subject, krbCallbackHandler, new HashMap<String, String>(), optionMap);
        boolean loginOk = loginModule.login();
        log.info("======= login:  " + loginOk);

        boolean commitOk = loginModule.commit();
        log.info("======= commit: " + commitOk);

        log.info("======= Subject: " + subject);
//        return subject;
    }

    public static class KrbCallbackHandler implements CallbackHandler {
        private String username;
        private String password;

        public KrbCallbackHandler(String username, String password) {
            this.username = username;
            this.password = password;
        }

        public void handle(Callback[] callbacks) throws IOException, UnsupportedCallbackException {
            Callback[] arr$ = callbacks;
            int len$ = callbacks.length;

            for (int i$ = 0; i$ < len$; ++i$) {
                Callback callback = arr$[i$];
                if (callback instanceof NameCallback) {
                    NameCallback ncb = (NameCallback) callback;
                    ncb.setName(this.username);
                } else {
                    if (!(callback instanceof PasswordCallback)) {
                        throw new UnsupportedCallbackException(callback, "We got a " + callback.getClass().getCanonicalName() + ", but only NameCallback and PasswordCallback is supported");
                    }

                    PasswordCallback pwcb = (PasswordCallback) callback;
                    pwcb.setPassword(this.password.toCharArray());
                }
            }

        }
    }

    public static void main(String[] args) throws  Exception {
        KerberosUtils.login("ben.chen","","");
        KerberosUtils.loginUseKeyTab("alluxio/__REDACTED_EMAIL__","E:\\alluxio.keytab","C:\\ProgramData\\MIT\\Kerberos5\\krb5.conf");
    }
}
