package pro3.station2.config;

import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfiguration {
    public static final String QUEUE = "slaughterhouse.packing.parts";

    @Bean
    Queue partQueue() {
        return new Queue(QUEUE, true);
    }
}
