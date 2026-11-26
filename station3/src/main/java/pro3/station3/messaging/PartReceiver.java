package pro3.station3.messaging;

import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import pro3.station3.model.SourcePart;
import pro3.station3.repository.SourcePartRepository;
import tools.jackson.databind.json.JsonMapper;

@Component
public class PartReceiver {
    private final SourcePartRepository parts;
    private final JsonMapper json;

    public PartReceiver(SourcePartRepository parts, JsonMapper json) {
        this.parts = parts;
        this.json = json;
    }

    @Transactional
    @RabbitListener(queuesToDeclare = @Queue(value = "slaughterhouse.packing.parts", durable = "true"))
    public void receive(byte[] payload) {
        // Every delivery for this ID contains the same final placement.
        parts.save(json.readValue(payload, SourcePart.class));
    }
}
