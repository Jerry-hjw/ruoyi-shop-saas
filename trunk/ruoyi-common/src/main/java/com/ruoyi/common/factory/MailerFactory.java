package com.ruoyi.common.factory;

import com.ruoyi.common.bean.MailerConfig;
import com.ruoyi.common.enums.EmailType;
import org.simplejavamail.mailer.Mailer;
import org.simplejavamail.mailer.config.TransportStrategy;

import java.util.HashMap;
import java.util.Map;

public class MailerFactory {
    private static Map<Integer, Mailer> MAILER_MAP = new HashMap<Integer, Mailer>();

    static {
        for (EmailType emailType : EmailType.values()) {
            MAILER_MAP.put(emailType.getCode(), initMailerByEmailType(emailType.getCode()));
        }
    }

    public static Mailer getMailerByEmailType(int emailType) {
        return MAILER_MAP.get(emailType);
    }

    public static Mailer initMailerByEmailType(int emailType) {
        MailerConfig mailerConfig = MailerConfigFactory.getMailerConfigByEmailType(emailType);
        Mailer mailer;
        if (mailerConfig.isSslEnable()) {
            mailer = new Mailer(mailerConfig.getServer(), mailerConfig.getPort(), mailerConfig.getUsername(),
                    mailerConfig.getPassword(), TransportStrategy.SMTP_SSL);
        }else if (mailerConfig.isTlsEnble()) {
            mailer = new Mailer(mailerConfig.getServer(), mailerConfig.getPort(), mailerConfig.getUsername(),
                    mailerConfig.getPassword(), TransportStrategy.SMTP_TLS);
        } else {
            mailer = new Mailer(mailerConfig.getServer(), mailerConfig.getPort(), mailerConfig.getUsername(),
                    mailerConfig.getPassword());
        }
        return mailer;
    }
}
