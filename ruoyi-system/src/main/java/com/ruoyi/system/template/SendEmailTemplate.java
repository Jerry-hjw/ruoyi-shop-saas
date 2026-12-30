package com.ruoyi.system.template;

import com.ruoyi.common.bean.MailerConfig;
import com.ruoyi.common.enums.EmailDetailStatus;
import com.ruoyi.common.enums.EmailStatus;
import com.ruoyi.common.factory.MailerConfigFactory;
import com.ruoyi.common.factory.MailerFactory;
import com.ruoyi.common.utils.file.FileUtils;
import com.ruoyi.system.domain.SysEmailDetailRecord;
import com.ruoyi.system.domain.SysEmailRecord;
import com.ruoyi.system.service.ISysEmailDetailRecordService;
import com.ruoyi.system.service.ISysEmailRecordService;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.simplejavamail.email.EmailBuilder;
import org.simplejavamail.email.Recipient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.simplejavamail.email.Email;

import javax.activation.DataSource;
import javax.activation.FileDataSource;
import javax.mail.Message;
import java.io.File;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.simplejavamail.internal.util.Preconditions.checkNonEmptyArgument;

@Component
public class SendEmailTemplate {
    private static Logger logger = LoggerFactory.getLogger(SendEmailTemplate.class);

    @Autowired
    private ISysEmailRecordService sysEmailRecordService;

    @Autowired
    private ISysEmailDetailRecordService sysEmailDetailRecordService;

    public void send(SysEmailRecord emailRecord, SysEmailDetailRecord emailDetailRecord, int trySendCount) {
        this.handleSend(emailRecord, new SysEmailDetailRecord[]{emailDetailRecord}, trySendCount, false, null);
    }

    public void send(SysEmailRecord emailRecord, SysEmailDetailRecord[] emailDetailRecords, int trySendCount) {
        this.handleSend(emailRecord, emailDetailRecords, trySendCount, false, null);
    }

    public void send(SysEmailRecord emailRecord, List<SysEmailDetailRecord> emailDetailRecordList, int trySendCount) {
        this.handleSend(emailRecord, emailDetailRecordList.toArray(new SysEmailDetailRecord[emailDetailRecordList.size()]), trySendCount, false, null);
    }

    public void send(SysEmailRecord emailRecord, SysEmailDetailRecord emailDetailRecord, int trySendCount, Boolean async) {
        this.handleSend(emailRecord, new SysEmailDetailRecord[]{emailDetailRecord}, trySendCount, async, null);
    }

    public void send(SysEmailRecord emailRecord, List<SysEmailDetailRecord> emailDetailRecordList, int trySendCount, Boolean async, Map<String, File> attachmentFileMap) {
        this.handleSend(emailRecord, emailDetailRecordList.toArray(new SysEmailDetailRecord[emailDetailRecordList.size()]), trySendCount, async, attachmentFileMap);
    }

    public void handleSend(SysEmailRecord emailRecord, SysEmailDetailRecord[] emailDetailRecords, int trySendCount, Boolean async, Map<String, File> attachmentFileMap) {
        this.handleSendEmail(emailRecord, emailDetailRecords, null, trySendCount, async, attachmentFileMap);
    }

    /**
     * 邮件发送
     *
     * @param attachmentFileMap key:附件名；value:附件文件
     */
    public void handleSendEmail(SysEmailRecord emailRecord, SysEmailDetailRecord[] emailDetailRecords, String[] ccList, int trySendCount,
                                Boolean async, Map<String, File> attachmentFileMap) {
        // 根据邮件类型获取相关配置
        MailerConfig mailerConfig = MailerConfigFactory.getMailerConfigByEmailType(emailRecord.getType());
        String fromName = mailerConfig.getFromName();
        String fromAddress = mailerConfig.getFromName();
        for (int i = 0; i < emailDetailRecords.length; i++) {
            SysEmailDetailRecord emailDetailRecord = emailDetailRecords[i];
            int isSend = EmailDetailStatus.FAIL.getCode();
            int sendNumber = emailDetailRecord.getSendNumber();
            Email email = new Email();
            // 设置发件人
            email.setFromAddress(fromName, fromAddress);
            // 设置收件人
            Recipient r1 = new Recipient(emailDetailRecord.getToEmail(), emailDetailRecord.getToEmail(), Message.RecipientType.TO);
            email.addRecipients(r1);
            email.setSubject(emailRecord.getSubject());
            email.setTextHTML(emailRecord.getContent());
            // 设置附件
            if (attachmentFileMap != null) {
                for (Map.Entry<String, File> entry : attachmentFileMap.entrySet()) {
                    email.addAttachment(entry.getKey(), new FileDataSource(entry.getValue()));
                }
            }
            if (ccList != null) {
                for (final String emailAddress : checkNonEmptyArgument(ccList, "emailAddresses")) {
                    email.addRecipients(new Recipient(null, emailAddress, Message.RecipientType.CC));
                }
            }

            logger.info("-----fromName-----" + fromName);
            logger.info("-----fromAddress--" + fromAddress);
            logger.info("-----toMail-------" + emailDetailRecord.getToEmail());
            for (int j = 0; j < trySendCount; j++) {
                sendNumber++;
                // 发送邮件
                try {
                    logger.info("-----sendMail Begin-----");
                    MailerFactory.getMailerByEmailType(emailRecord.getType()).sendMail(email, async);
                    logger.info("-----sendMail End-------");
                    isSend = EmailDetailStatus.SUCCESS.getCode();
                    break;
                } catch (Exception e) {
                    logger.error("-----------------Email failed:   " + ExceptionUtils.getStackTrace(e));
                }
            }
            emailDetailRecord.setSendNumber(sendNumber);
            emailDetailRecord.setStatus(isSend);
            emailDetailRecord.setLastSendTime(new Date());
            this.sysEmailDetailRecordService.updateById(emailDetailRecord);
        }
        emailRecord.setStatus(EmailStatus.SUCCESS.getCode());
        this.sysEmailRecordService.updateStatusById(emailRecord.getId());
    }

    public static void main(String[] args) {
        File file = new File("F:\\zzzSendEmail.txt");
        System.out.println(file.getName());
        FileDataSource f = new FileDataSource(file);
        System.out.println("~~");
    }

}
