package com.ptit.clone.service;

import com.ptit.clone.entity.Notification;
import com.ptit.clone.repository.NotificationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    private final NotificationRepository repository;

    public NotificationService(NotificationRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public Notification create(Long recipientId, Notification.RecipientType recipientType,
                               Notification.Type type, String title, String message, Long bookingId) {
        Notification n = new Notification();
        n.setRecipientId(recipientId);
        n.setRecipientType(recipientType);
        n.setType(type);
        n.setTitle(title);
        n.setMessage(message);
        n.setBookingId(bookingId);
        Notification saved = repository.save(n);
        log.info("[NOTIFY] to={}:{} type={} bookingId={} title={}",
                recipientType, recipientId, type, bookingId, title);
        return saved;
    }

    public List<Notification> listForRecipient(Long recipientId, Notification.RecipientType type) {
        return repository.findByRecipientIdAndRecipientTypeOrderByCreatedAtDesc(recipientId, type);
    }

    @Transactional
    public Notification markRead(Long id) {
        Notification n = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Notification not found: " + id));
        n.setRead(true);
        return n;
    }
}
