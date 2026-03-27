package com.mhd.interview.email.core;

import java.util.Map;

/**
 * @author zhao-hao-dong
 **/
public interface EmailService {
    void sendSimpleMail(String from, String to, String subject, String text);

    void sendHtmlMail(String from, String to, String subject, String text, Map<String, String> attachmentMap);
}