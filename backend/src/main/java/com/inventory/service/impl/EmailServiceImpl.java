package com.inventory.service.impl;

import com.inventory.dto.request.EmailRequest;
import com.inventory.service.EmailService;
import com.inventory.service.InventoryService;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service @RequiredArgsConstructor @Slf4j
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;
    private final InventoryService inventoryService;

    @Override
    public void sendInventoryPdf(EmailRequest r) {
        byte[] pdf = inventoryService.generatePdf(r.getCompanyNit());
        try {
            MimeMessage msg = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(msg, true, "UTF-8");
            helper.setTo(r.getTo());
            helper.setSubject(r.getSubject() != null ? r.getSubject()
                : "Inventory Report – " + r.getCompanyNit());
            helper.setText(r.getBody() != null ? r.getBody()
                : "Please find the inventory report attached.", false);
            helper.addAttachment("inventory_report.pdf",
                () -> new java.io.ByteArrayInputStream(pdf), "application/pdf");
            mailSender.send(msg);
            log.info("Inventory PDF sent to {}", r.getTo());
        } catch (MessagingException e) {
            log.error("Email send failed: {}", e.getMessage());
            throw new RuntimeException("Failed to send email: " + e.getMessage());
        }
    }
}
