package com.antigravity.scriptcast.persistence.repository;

import com.antigravity.scriptcast.domain.entity.Notification;
import com.antigravity.scriptcast.domain.enums.DeliveryStatus;
import com.antigravity.scriptcast.domain.enums.NotificationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, UUID> {
    Page<Notification> findByRecipientIdOrderByCreatedAtDesc(UUID recipientId, Pageable pageable);
    long countByRecipientIdAndStatus(UUID recipientId, NotificationStatus status);

    @Modifying
    @Query("UPDATE Notification n SET n.status = 'READ' WHERE n.recipient.id = :recipientId")
    int markAllReadByRecipient(@Param("recipientId") UUID recipientId);

    List<Notification> findByEmailStatusIn(List<DeliveryStatus> statuses);
}
