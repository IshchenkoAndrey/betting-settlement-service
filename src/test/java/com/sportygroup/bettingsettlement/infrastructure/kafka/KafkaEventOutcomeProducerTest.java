package com.sportygroup.bettingsettlement.infrastructure.kafka;

import com.sportygroup.bettingsettlement.infrastructure.kafka.message.EventOutcomeMessage;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.concurrent.CompletableFuture;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.NONE,
        properties = {
                "spring.kafka.listener.auto-startup=false",
                "spring.task.scheduling.enabled=false",
                "app.kafka.topic.event-outcomes=event-outcomes"
        }
)
class KafkaEventOutcomeProducerTest {

    @MockitoBean
    private KafkaTemplate<String, EventOutcomeMessage> kafkaTemplate;

    @Autowired
    private KafkaEventOutcomeProducer producer;

    @Test
    void shouldSendMessageToKafka() {
        EventOutcomeMessage message =
                new EventOutcomeMessage(1001L, "test", 10L);

        CompletableFuture<SendResult<String, EventOutcomeMessage>> future =
                CompletableFuture.completedFuture(mock(SendResult.class));

        when(kafkaTemplate.send(anyString(), eq("1001"), eq(message)))
                .thenReturn(future);

        producer.publish(message);

        verify(kafkaTemplate).send(
                eq("event-outcomes"),
                eq("1001"),
                eq(message)
        );
    }
}