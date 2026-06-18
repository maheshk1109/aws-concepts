package com.example.idempotent;

import io.awspring.cloud.sqs.annotation.SqsListener;
import io.awspring.cloud.sqs.listener.acknowledgement.Acknowledgement;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Repository;

// ── Why idempotency is needed ─────────────────────────────────────────────────
// SQS guarantees "at-least-once" delivery — the same message CAN arrive twice.
// An idempotent handler produces the same result whether called 1 or N times.
// Strategy: store processed messageIds in DB; skip if already seen.

@Slf4j
@Component
public class IdempotentOrderHandler {

    private final ProcessedMessageRepository repo;

    public IdempotentOrderHandler(ProcessedMessageRepository repo) {
        this.repo = repo;
    }

    @SqsListener(value = "order-queue", acknowledgementMode = "MANUAL")
    public void handle(
            String payload,
            @Header("MessageId") String messageId,
            Acknowledgement acknowledgement) {

        // ── Duplicate check ───────────────────────────────────────────────────
        // Test duplicate scenario: send the same message twice.
        // Second delivery → existsById = true → skip processing, still ack to remove it.
        if (repo.existsById(messageId)) {
            log.info("Duplicate detected for {}, skipping", messageId);
            acknowledgement.acknowledge();
            return;
        }

        try {
            processOrder(payload);
            repo.save(new ProcessedMessage(messageId));  // mark BEFORE ack
            acknowledgement.acknowledge();
        } catch (Exception e) {
            log.error("Processing failed for {}: {}", messageId, e.getMessage());
            // no ack → SQS retries
        }
    }

    private void processOrder(String payload) {
        log.info("Processing order: {}", payload);
    }
}

// ── Entity + Repository inline for clarity ────────────────────────────────────

@Entity
@Table(name = "processed_messages")
@NoArgsConstructor
@AllArgsConstructor
class ProcessedMessage {
    @Id
    private String messageId;
}

@Repository
interface ProcessedMessageRepository extends JpaRepository<ProcessedMessage, String> {}
