package pro3.station2.messaging;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import pro3.station2.config.RabbitConfiguration;
import pro3.station2.model.PendingEvent;
import pro3.station2.repository.PendingEventRepository;

@Component
public class StationEventPublisher {
    private static final Logger log = LoggerFactory.getLogger(StationEventPublisher.class);
    private final PendingEventRepository events;
    private final RabbitTemplate rabbit;

    public StationEventPublisher(PendingEventRepository events, RabbitTemplate rabbit) {
        this.events = events;
        this.rabbit = rabbit;
    }

    @Scheduled(fixedDelay = 2000)
    public void publishPendingEvents() {
        for (PendingEvent event : events.findTop50BySentFalseOrderByIdAsc()) {
            try {
                MessageProperties properties = new MessageProperties();
                properties.setContentType(MessageProperties.CONTENT_TYPE_JSON);
                properties.setDeliveryMode(MessageDeliveryMode.PERSISTENT);
                properties.setMessageId("station2-" + event.getId());
                Message message = new Message(event.getPayload().getBytes(StandardCharsets.UTF_8), properties);
                CorrelationData correlation = new CorrelationData(properties.getMessageId());
                rabbit.send("", RabbitConfiguration.QUEUE, message, correlation);
                var confirmation = correlation.getFuture().get(5, TimeUnit.SECONDS);
                if (!confirmation.ack() || correlation.getReturned() != null) {
                    log.warn("Event {} was not routed and confirmed; will retry", event.getId());
                    return;
                }
                event.setSent(true);
                events.save(event);
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                return;
            } catch (Exception exception) {
                // Keep the row pending. Registration requests never wait for this network operation.
                log.warn("Event {} remains pending: {}", event.getId(), exception.getMessage());
                return;
            }
        }
    }
}
