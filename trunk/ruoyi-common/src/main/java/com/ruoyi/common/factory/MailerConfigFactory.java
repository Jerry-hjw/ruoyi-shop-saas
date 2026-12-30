package com.ruoyi.common.factory;

import com.ruoyi.common.bean.MailerConfig;
import com.ruoyi.common.config.EmailConfig;
import com.ruoyi.common.enums.EmailType;

import java.util.HashMap;
import java.util.Map;

public class MailerConfigFactory {
    private static Map<Integer, MailerConfig> MAILER_CONFIG_MAP = new HashMap<Integer, MailerConfig>();

    static {
        // 系统邮件服务器配置
        MailerConfig systemMailerConfig = initSystemMailerConfig();

        MAILER_CONFIG_MAP.put(EmailType.REMINDER_OUT_OF_WAREHOUSE_EMAIL.getCode(), systemMailerConfig);
        MAILER_CONFIG_MAP.put(EmailType.ORDER_REFUND_REQUEST.getCode(), systemMailerConfig);
        MAILER_CONFIG_MAP.put(EmailType.NOTIFY_DISTRIBUTORS_TO_APPLY_FOR_EMAIL.getCode(), systemMailerConfig);
        MAILER_CONFIG_MAP.put(EmailType.DISTRIBUTOR_WITHDRAWAL_APPLICATION.getCode(), systemMailerConfig);
        MAILER_CONFIG_MAP.put(EmailType.PAYMENT_COMPLETED_DELIVERY_NOTICE.getCode(), systemMailerConfig);

    }

    /**
     * 消息通知邮件服务器配置
     *
     * @return 消息通知邮件服务器配置
     */
    public static MailerConfig initMessageMailerConfig() {
        String server = EmailConfig.getSever();
        int port = EmailConfig.getPort();
        String username = EmailConfig.getUsername();
        String password = EmailConfig.getPassword();
        MailerConfig mailerConfig = new MailerConfig(server, port, username, password);
        String fromName = EmailConfig.getFromName();
        mailerConfig.setFromName(fromName);
        if (EmailConfig.getTlsEnble().equals("false")) {
            mailerConfig.setTlsEnble(true);
        }
        return mailerConfig;
    }

    /**
     * 系统通知邮件服务器配置
     *
     * @return 系统通知邮件服务器配置
     */
    public static MailerConfig initSystemMailerConfig() {
        String server = EmailConfig.getSever();
        int port = EmailConfig.getPort();
        String username = EmailConfig.getUsername();
        String password = EmailConfig.getPassword();
        MailerConfig mailerConfig = new MailerConfig(server, port, username, password);
        String fromName = EmailConfig.getFromName();
        mailerConfig.setFromName(fromName);
        if (EmailConfig.getTlsEnble().equals("true")) {
            mailerConfig.setTlsEnble(true);
        }
        if (EmailConfig.getSslEnable().equals("true")) {
            mailerConfig.setSslEnable(true);
        }
        return mailerConfig;
    }

    public static MailerConfig getMailerConfigByEmailType(int emailType) {
        return MAILER_CONFIG_MAP.get(emailType);
    }
}
