package com.mhd.interview.email.core;

import cn.hutool.core.map.MapUtil;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.FileSystemResource;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;

import java.io.File;
import java.io.UnsupportedEncodingException;
import java.util.Map;

/**
 * @author zhao-hao-dong
 **/
@Slf4j
@AllArgsConstructor
public class DefaultEmailServiceImpl implements EmailService {
    private JavaMailSender javaMailSender;

    /**
     * 发送简单文本邮件
     */
    @Override
    public void sendSimpleMail(String from, String to, String subject, String text) {
        SimpleMailMessage mailMessage = new SimpleMailMessage();
        // 发送者
        mailMessage.setFrom(from);
        // 收件人
        mailMessage.setTo(to);
        // 抄送人
        mailMessage.setCc();
        // 邮件主题
        mailMessage.setSubject(subject);
        // 邮件内容
        mailMessage.setText(text);
        try {
            // 发送邮件
            javaMailSender.send(mailMessage);
            log.info("发送邮件成功，发送人：{}，收件人：{}", from, to);
        } catch (MailException e) {
            log.error("发送邮件失败，发送人：{}，收件人：{}", from, to, e);
        }
    }

    /**
     * 发送带有链接和附件的复杂邮件
     */
    @Override
    public void sendHtmlMail(String from, String to, String subject, String text, Map<String, String> attachmentMap) {
        MimeMessage mimeMessage = javaMailSender.createMimeMessage();
        // 是否发送的邮件是富文本（附件，图片，html等）
        try {
            MimeMessageHelper messageHelper = new MimeMessageHelper(mimeMessage, true);
            String[] split = from.split(",");
            if (split.length == 1) {
                // 发件人
                messageHelper.setFrom(from);
            } else if (split.length == 2) {
                messageHelper.setFrom(split[0], split[1]);
            }
            // 收件人
            messageHelper.setTo(to);
            // 邮件主题
            messageHelper.setSubject(subject);
            // 邮件内容
            messageHelper.setText(text, true);//重点，默认为false，显示原始html代码，无效果
            // 添加附件信息
            if (MapUtil.isNotEmpty(attachmentMap)) {
                attachmentMap.forEach((key, value) -> {
                    File file = new File(value);
                    if (file.exists()) {
                        try {
                            messageHelper.addAttachment(key, new FileSystemResource(file));
                        } catch (MessagingException e) {
                            throw new RuntimeException(e);
                        }
                    }
                });
            }
            // 发送邮件
            javaMailSender.send(mimeMessage);
            log.info("发送邮件成功，发送人：{}，收件人：{}", from, to);
        } catch (MessagingException | UnsupportedEncodingException e) {
            log.error("发送邮件失败，发送人：{}，收件人：{}", from, to, e);
        }
    }
}
