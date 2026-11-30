package com.example.multichannelorderintegration.service;

import java.time.Instant;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import com.example.multichannelorderintegration.dto.OrderFinalizedEvent;
import com.example.multichannelorderintegration.entity.InboundOrder;
import com.example.multichannelorderintegration.entity.NotificationRecord;
import com.example.multichannelorderintegration.repository.InboundOrderRepository;
import com.example.multichannelorderintegration.repository.NotificationRecordRepository;

@Service
public class NotificationService {

    private final JavaMailSender mailSender;
    private final InboundOrderRepository orderRepository;
    private final NotificationRecordRepository notificationRepository;

    @Value("${spring.mail.username}")
    private String senderEmail;

    public NotificationService(
            JavaMailSender mailSender,
            InboundOrderRepository orderRepository,
            NotificationRecordRepository notificationRepository) {

        this.mailSender = mailSender;
        this.orderRepository = orderRepository;
        this.notificationRepository = notificationRepository;
    }

    public void sendOrderNotification(OrderFinalizedEvent event) {

        NotificationRecord record = notificationRepository
                .findByOrderId(event.getOrderId())
                .orElseGet(NotificationRecord::new);

        // Prevent duplicate successful notifications
        if ("SENT".equalsIgnoreCase(record.getNotificationStatus())) {
            System.out.println(
                    "Notification already sent for order: " + event.getOrderId());
            return;
        }

        InboundOrder order = orderRepository
                .findByOrderId(event.getOrderId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Order not found: " + event.getOrderId()));

        String customerEmail = order.getCustomerEmail();

        record.setOrderId(event.getOrderId());
        record.setRecipientEmail(customerEmail);
        record.setNotificationStatus("PROCESSING");
        record.setFailureReason(null);

        notificationRepository.save(record);

        try {
            SimpleMailMessage message = new SimpleMailMessage();

            message.setFrom(senderEmail);
            message.setTo(customerEmail);

            if ("CONFIRMED".equalsIgnoreCase(event.getFinalStatus())) {

                message.setSubject(
                        "Order Confirmation - " + event.getOrderId());

                message.setText(
                        "Dear " + order.getCustomerName() + ",\n\n"
                        + "Your order has been successfully confirmed!\n\n"
                        + "Order ID: " + event.getOrderId() + "\n\n"
                        + "Thank you for shopping with us. "
                        + "Regards,\n"
                        + "Customer Support Team");

            } else {

                message.setSubject(
                        "Order Update - " + event.getOrderId());

                message.setText(
                        "Dear " + order.getCustomerName() + ",\n\n"
                        + "Unfortunately, we couldn't confirm your order.\n\n"
                        + "Order ID: " + event.getOrderId() + "\n\n"
                        + "Please contact our support team if you need assistance.\n\n"
                        + "Regards,\n"
                        + "Customer Support Team");
            }

            mailSender.send(message);

            record.setNotificationStatus("SENT");
            record.setSentAt(Instant.now());
            notificationRepository.save(record);

            System.out.println(
                    "Notification email sent successfully to: " + customerEmail);

        } catch (Exception exception) {

            record.setNotificationStatus("FAILED");
            record.setFailureReason(exception.getMessage());
            notificationRepository.save(record);

            throw new RuntimeException(
                    "Failed to send notification for order: "
                    + event.getOrderId(), exception);
            
             
        }
    }
}
