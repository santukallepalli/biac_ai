package com.biac.admin.service;

import javax.mail.MessagingException;
import javax.mail.internet.MimeMessage;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
public class EmailUtils {
	
	@Autowired
    private JavaMailSender javaMailSender;
	
	public void sendEmail(String toEmail, String subject, String mailContent) throws MessagingException {

		/*
		 * SimpleMailMessage msg = new SimpleMailMessage(); msg.setTo(toEmail);
		 * msg.setSubject(subject); msg.setText(mailContent);
		 * 
		 * javaMailSender.send(msg);
		 */
        
        MimeMessage message =javaMailSender.createMimeMessage();
        message.setSubject(subject);
        message.setContent(mailContent, "text/html");
        MimeMessageHelper helper = new MimeMessageHelper(message, false, "utf-8");
        helper.setTo(toEmail);
        helper.setSubject(subject);
        javaMailSender.send(message);
        
	}

}
