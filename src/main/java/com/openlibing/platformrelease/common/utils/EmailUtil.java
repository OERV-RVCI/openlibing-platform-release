package com.openlibing.platformrelease.common.utils;

import com.openlibing.platformrelease.openeuler.entity.bo.EmailBO;
import com.sun.mail.util.MailSSLSocketFactory;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;

import javax.activation.DataHandler;
import javax.activation.DataSource;
import javax.mail.*;
import javax.mail.internet.*;
import javax.mail.util.ByteArrayDataSource;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UnsupportedEncodingException;
import java.security.GeneralSecurityException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 发送邮件工具类
 *
 * @author chentao
 * @since: 2022-04-22 10:49
 */
@Component
public class EmailUtil {
    private static final Logger logger = LoggerFactory.getLogger(EmailUtil.class);

    /**
     * 发送邮件
     *
     * @param emailBO 邮件信息
     */
    public static void sendEmail(EmailBO emailBO) {
        // 无发件人信息，则不需要发送邮件
        EmailBO accountInfo = getEmailAccountInfo(new EmailBO());
        if (accountInfo == null) {
            return;
        }
        // 若无收件人，则不需要发送邮件
        if (CollectionUtils.isEmpty(emailBO.getRecipientTo())) {
            return;
        }
        // 正文与附件均无信息，则不需要发送邮件、
        if (Objects.isNull(emailBO.getContent()) && CollectionUtils.isEmpty(emailBO.getAttachments())) {
            return;
        }
        // 连接邮件服务器的参数配置
        Properties properties = new Properties();
        // 设置用户的认证方式
        properties.put("mail.smtp.host", accountInfo.getHost());
        // 设置发件人的SMTP服务器地址
        properties.put("mail.smtp.auth", true);
        // 创建session对象
        Session session = Session.getDefaultInstance(properties);
        // 不打印调试信息
        session.setDebug(false);
        // 创建邮件的实例对象
        MimeMessage mimeMessage = assembleMimeMessage(session, accountInfo, emailBO);
        // 无收件人信息，返回Null。
        if (mimeMessage == null) {
            return;
        }
        try {
            // 根据session对象获取邮件传输对象
            Transport transport = session.getTransport();
            // 设置发件人的账户与密码
            transport.connect(accountInfo.getSenderAccount(), accountInfo.getSenderPassword());
            // 发送邮件
            if (Objects.isNull(mimeMessage.getAllRecipients())) {
                transport.close();
                return;
            }
            transport.sendMessage(mimeMessage, mimeMessage.getAllRecipients());
            transport.close();
        } catch (NoSuchProviderException noSuchProviderException) {
            logger.error(noSuchProviderException.getMessage());
        } catch (MessagingException messagingException) {
            logger.error(messagingException.getMessage());
        }
    }

    /**
     * 发送邮件-自定义用户
     *
     * @param emailBO 邮件信息
     */
    public static void sendEmailCustomUser(EmailBO emailBO) {
        // 无发件人信息，则不需要发送邮件
        if (ObjectUtils.isEmpty(emailBO)
                && StringUtils.isBlank(emailBO.getSenderAddress())
                && StringUtils.isBlank(emailBO.getSenderPassword())) {
            return;
        }
        // 若无收件人，则不需要发送邮件
        if (CollectionUtils.isEmpty(emailBO.getRecipientTo())) {
            return;
        }
        // 正文与附件均无信息，则不需要发送邮件、
        if (Objects.isNull(emailBO.getContent()) && CollectionUtils.isEmpty(emailBO.getAttachments())) {
            return;
        }
        // 连接邮件服务器的参数配置
        Properties properties = new Properties();
        // 设置用户的认证方式
        properties.put("mail.smtp.host", emailBO.getHost());
        // 设置发件人的SMTP服务器地址
        properties.put("mail.smtp.auth", "true");
        // 设置发件人的SMTP服务器端口
        properties.put("mail.smtp.port", emailBO.getPort());
        //使用SSL，企业邮箱必需！
        //开启安全协议
        MailSSLSocketFactory sf = null;
        try {
            sf = new MailSSLSocketFactory();
            sf.setTrustAllHosts(true);
        } catch (GeneralSecurityException e1) {
            e1.printStackTrace();
        }
        properties.put("mail.smtp.ssl.enable", "true");
        properties.put("mail.smtp.ssl.socketFactory", sf);

        // 创建session对象
        Session session = Session.getDefaultInstance(properties);
        // 不打印调试信息
        session.setDebug(false);
        // 创建邮件的实例对象
        MimeMessage mimeMessage = assembleMimeMessage(session, emailBO, emailBO);
        try {
            // 根据session对象获取邮件传输对象
            Transport transport = session.getTransport();
            // 设置发件人的账户与密码
            transport.connect(emailBO.getSenderAccount(), emailBO.getSenderPassword());
            // 发送邮件
            if (Objects.isNull(mimeMessage.getAllRecipients())) {
                transport.close();
                return;
            }
            transport.sendMessage(mimeMessage, mimeMessage.getAllRecipients());
            transport.close();
        } catch (MessagingException messagingException) {
            logger.error(messagingException.getMessage());
        }
    }

    /**
     * 获取邮件账户信息
     *
     * @param emailBO 邮件信息
     * @return EmailBO
     */
    private static EmailBO getEmailAccountInfo(EmailBO emailBO) {
        // 如果email信息为空，则返回null
        if (emailBO == null) {
            return null;
        }
        // 如果邮箱软件、发件人地址、发件人账户、密码不为空，则返回email数据
        if (StringUtils.isNotBlank(emailBO.getHost())
            && StringUtils.isNotBlank(emailBO.getSenderAddress())
            && StringUtils.isNotBlank(emailBO.getSenderAccount())
            && StringUtils.isNotBlank(emailBO.getSenderPassword())) {
            return emailBO;
        }
        // 如果邮箱软件、发件人地址、发件人账户、密码为空，则获取配置中心数据
        EmailBO accountBO = new EmailBO();
        return accountBO.getAccountInfo();
    }

    /**
     * 组装邮件信息
     *
     * @param session  session对象
     * @param sendUser 发件人信息
     * @param emailBO  邮件信息实体类
     * @return MimeMessage
     */
    private static MimeMessage assembleMimeMessage(Session session, EmailBO sendUser, EmailBO emailBO) {
        // 创建邮件实例对象
        MimeMessage mimeMessage = new MimeMessage(session);
        try {
            // 发件人地址
            mimeMessage.setFrom(new InternetAddress(sendUser.getSenderAddress(), sendUser.getSenderAccount()));
            // 发送.Message.RecipientType.TO-发送
            Address[] addresseeTo = getRecipient(emailBO.getRecipientTo());
            if (addresseeTo.length > 0) {
                mimeMessage.setRecipients(Message.RecipientType.TO, addresseeTo);
            }
            // 抄送.Message.RecipientType.CC抄送
            Address[] addresseeCc = getRecipient(emailBO.getRecipientCc());
            if (addresseeCc.length > 0) {
                mimeMessage.setRecipients(Message.RecipientType.CC, addresseeCc);
            }
            // 密送.Message.RecipientType.BCC-密送
            Address[] addresseeBcc = getRecipient(emailBO.getRecipientBcc());
            if (addresseeBcc.length > 0) {
                mimeMessage.setRecipients(Message.RecipientType.BCC, addresseeBcc);
            }
            // 设置邮件主题
            if (StringUtils.isNotBlank(emailBO.getTitle())) {
                mimeMessage.setSubject(emailBO.getTitle(), "UTF-8");
            }
            // 获取正文或附件信息
            MimeMultipart mimeMultipart = assembleMimeMultipart(emailBO);
            if (mimeMultipart.getCount() > 0) {
                mimeMessage.setContent(mimeMultipart);
            }
            // 设置邮件发送时间
            mimeMessage.setSentDate(Objects.nonNull(emailBO.getSendDate()) ? emailBO.getSendDate() : new Date());
            mimeMessage.saveChanges();
        } catch (UnsupportedEncodingException unsupportedEncodingException) {
            logger.error(unsupportedEncodingException.getMessage());
        } catch (AddressException addressException) {
            logger.error(addressException.getMessage());
        } catch (MessagingException messagingException) {
            logger.error(messagingException.getMessage());
        }
        return mimeMessage;
    }

    /**
     * 组装正文以及附件信息
     *
     * @param emailBO 邮件信息
     * @return MimeMultipart
     */
    private static MimeMultipart assembleMimeMultipart(EmailBO emailBO) {
        MimeMultipart mimeMultipart = new MimeMultipart();
        try {
            // 设置正文
            if (Objects.nonNull(emailBO.getContent())) {
                MimeBodyPart mimeBodyPartContent = new MimeBodyPart();
                mimeBodyPartContent.setContent(emailBO.getContent(), "text/html;charset=UTF-8");
                mimeMultipart.addBodyPart(mimeBodyPartContent);
            }
            // 添加附件
            if (CollectionUtils.isEmpty(emailBO.getAttachments())) {
                return mimeMultipart;
            }
            for (Map<String, byte[]> map : emailBO.getAttachments()) {
                for (String key : map.keySet()) {
                    byte[] bytes = map.get(key);
                    if (bytes.length == 0) {
                        continue;
                    }
                    try (InputStream inputStream = new ByteArrayInputStream(bytes, 0, bytes.length)) {
                        MimeBodyPart mimeBodyPart = new MimeBodyPart();
                        DataSource dataSource = new ByteArrayDataSource(inputStream, "application/msexcel");
                        mimeBodyPart.setDataHandler(new DataHandler(dataSource));
                        mimeBodyPart.setFileName(key);
                        mimeMultipart.addBodyPart(mimeBodyPart);
                    } catch (IOException ioException) {
                        // 异常处理逻辑，例如记录日志等
                        logger.error(ioException.getMessage());
                    }
                }
            }
        } catch (MessagingException messagingException) {
            logger.error(messagingException.getMessage());
        }
        return mimeMultipart;
    }

    /**
     * 组装收件人地址
     *
     * @param addressList 地址集
     * @return Address[]
     */
    private static Address[] getRecipient(List<String> addressList) {
        if (CollectionUtils.isEmpty(addressList)) {
            return new Address[0];
        }
        List<String> addressListfilter =
            addressList.stream().filter(item -> StringUtils.isNotBlank(item)).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(addressListfilter)) {
            return new Address[0];
        }
        Address[] addresses = new Address[addressListfilter.size()];
        for (int i = 0; i < addressListfilter.size(); i++) {
            try {
                if (StringUtils.isNotBlank(addressListfilter.get(i))) {
                    Address address = new InternetAddress(addressListfilter.get(i));
                    addresses[i] = address;
                }
            } catch (AddressException addressException) {
                logger.error(addressException.getMessage());
            }
        }
        return addresses;
    }
}
