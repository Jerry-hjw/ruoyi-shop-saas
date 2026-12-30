package com.ruoyi.framework.config;

//@Component
public class CemeteryJaasKerberosTicketValidator {
//public class CemeteryJaasKerberosTicketValidator implements KerberosTicketValidator, InitializingBean {
//
//    @Value("${kerberos.service-principal:HTTP/__REDACTED_EMAIL__}")
//    private String servicePrincipal;
//
//    @Value("${kerberos.keytab-location:C:/keytab/all.keytab}")
//    private String keyTabLocation;
//
//    private List<Subject> serviceSubjects = new ArrayList<Subject>();
//
//    private boolean debug = false;
//
//    private static final Log LOG = LogFactory.getLog(CustomerKerberosTicketValidator.class);
//
//    @Override
//    public String validateTicket(byte[] token) {
//        String username = null;
//        PrivilegedActionException lastException = null;
//        for (Subject serviceSubject : this.serviceSubjects) {
//            try {
//                username = Subject.doAs(serviceSubject,
//                        new KerberosValidateAction(token));
//                break;
//            } catch (PrivilegedActionException e) {
//                lastException = e;
//                continue;
//            }
//        }
//        if (username != null) {
//            return username;
//        } else {
//            throw new BadCredentialsException(
//                    "Kerberos validation not succesfull", lastException);
//        }
//    }
//
//    @Override
//    public void afterPropertiesSet() throws Exception {
//        Assert.notNull(this.servicePrincipal, "servicePrincipal must be specified");
//        Assert.notNull(this.keyTabLocation, "keyTab must be specified");
//        LoginConfig loginConfig = new LoginConfig(this.keyTabLocation, servicePrincipal, this.debug);
//        Set<Principal> princ = new HashSet<Principal>(1);
//        princ.add(new KerberosPrincipal(servicePrincipal));
//        Subject sub = new Subject(false, princ, new HashSet<Object>(),
//                new HashSet<Object>());
//        LoginContext lc = new LoginContext("", sub, null, loginConfig);
//        lc.login();
//        this.serviceSubjects.add(lc.getSubject());
//    }
//
//    /**
//     * The service principal of the application.
//     * For web apps this is <code>HTTP/full-qualified-domain-name@DOMAIN</code>.
//     * The keytab must contain the key for this principal.
//     *
//     * @param servicePrincipal service principal to use
//     * @see #setKeyTabLocation(String)
//     */
//    public void setServicePrincipal(String servicePrincipal) {
//        this.servicePrincipal = servicePrincipal;
//    }
//
//    /**
//     * <p>The location of the keytab. You can use the normale Spring Resource
//     * prefixes like <code>file:</code> or <code>classpath:</code>, but as the
//     * file is later on read by JAAS, we cannot guarantee that <code>classpath</code>
//     * works in every environment, esp. not in Java EE application servers. You
//     * should use <code>file:</code> there.
//     * <p>
//     * This file also needs special protection, which is another reason to
//     * not include it in the classpath but rather use <code>file:/etc/http.keytab</code>
//     * for example.
//     *
//     * @param keyTabLocation The location where the keytab resides
//     */
//    public void setKeyTabLocation(String keyTabLocation) {
//        this.keyTabLocation = keyTabLocation;
//    }
//
//    /**
//     * Enables the debug mode of the JAAS Kerberos login module.
//     *
//     * @param debug default is false
//     */
//    public void setDebug(boolean debug) {
//        this.debug = debug;
//    }
//
//
//    /**
//     * This class is needed, because the validation must run with previously generated JAAS subject
//     * which belongs to the service principal and was loaded out of the keytab during startup.
//     */
//    private class KerberosValidateAction implements PrivilegedExceptionAction<String> {
//        byte[] kerberosTicket;
//
//        public KerberosValidateAction(byte[] kerberosTicket) {
//            this.kerberosTicket = kerberosTicket;
//        }
//
//        @Override
//        public String run() throws Exception {
//            GSSContext context = GSSManager.getInstance().createContext(
//                    (GSSCredential) null);
//            context.acceptSecContext(kerberosTicket, 0, kerberosTicket.length);
//            String user = context.getSrcName().toString();
//            context.dispose();
//            return user;
//        }
//    }
//
//    /**
//     * Normally you need a JAAS config file in order to use the JAAS Kerberos Login Module,
//     * with this class it is not needed and you can have different configurations in one JVM.
//     */
//    private static class LoginConfig extends Configuration {
//        private String keyTabLocation;
//        private String servicePrincipalName;
//        private boolean debug;
//
//        public LoginConfig(String keyTabLocation, String servicePrincipalName, boolean debug) {
//            this.keyTabLocation = keyTabLocation;
//            this.servicePrincipalName = servicePrincipalName;
//            this.debug = debug;
//        }
//
//        @Override
//        public AppConfigurationEntry[] getAppConfigurationEntry(String name) {
//            HashMap<String, String> options = new HashMap<String, String>();
//            options.put("useKeyTab", "true");
//            options.put("keyTab", this.keyTabLocation);
//            options.put("principal", this.servicePrincipalName);
//            options.put("storeKey", "true");
//            options.put("doNotPrompt", "true");
//            if (this.debug) {
//                options.put("debug", "true");
//            }
//            options.put("isInitiator", "false");
//
//            return new AppConfigurationEntry[]{new AppConfigurationEntry("com.sun.security.auth.module.Krb5LoginModule",
//                    AppConfigurationEntry.LoginModuleControlFlag.REQUIRED, options),};
//        }
//
//    }

}
