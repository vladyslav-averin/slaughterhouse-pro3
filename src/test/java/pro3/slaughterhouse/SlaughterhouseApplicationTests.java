package pro3.slaughterhouse;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.grpc.test.autoconfigure.LocalGrpcServerPort;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import pro3.slaughterhouse.grpc.GetAnimalsForProductRequest;
import pro3.slaughterhouse.grpc.GetProductsForAnimalRequest;
import pro3.slaughterhouse.grpc.TraceabilityServiceGrpc;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "spring.grpc.server.port=0")
@AutoConfigureMockMvc
class SlaughterhouseApplicationTests {
    @Autowired
    private MockMvc mvc;

    @LocalGrpcServerPort
    private int grpcPort;

    @Test
    @Transactional
    void registersAndFindsAnimalByNumberDateAndOrigin() throws Exception {
        String number = "TEST-" + UUID.randomUUID();
        String body = """
                {"registrationNumber":"%s","arrivalDate":"2026-10-03","weight":110,"origin":"Farm C"}
                """.formatted(number);
        String animals = "/api/v1/animals";

        mvc.perform(post(animals).contentType("application/json").content(body))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost" + animals + "/" + number));
        mvc.perform(post(animals).contentType("application/json").content(body))
                .andExpect(status().isConflict());
        mvc.perform(get(animals + "/" + number))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.weight").value(110));
        mvc.perform(get(animals + "/date/2026-10-03"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].registrationNumber", hasItem(number)));
        mvc.perform(get(animals + "/origin/Farm C"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].registrationNumber", hasItem(number)));
    }

    @Test
    void tracesSeededProductsAndAnimalsOverGrpc() throws InterruptedException {
        ManagedChannel channel = ManagedChannelBuilder.forAddress("localhost", grpcPort)
                .usePlaintext().build();
        try {
            var client = TraceabilityServiceGrpc.newBlockingStub(channel).withDeadlineAfter(5, TimeUnit.SECONDS);
            var animals = client.getAnimalsForProduct(GetAnimalsForProductRequest.newBuilder()
                    .setProductRegistrationNumber("P001").build());
            assertThat(animals.getAnimalRegistrationNumbersList()).containsExactly("A001", "A002");

            var products = client.getProductsForAnimal(GetProductsForAnimalRequest.newBuilder()
                    .setAnimalRegistrationNumber("A001").build());
            assertThat(products.getProductRegistrationNumbersList()).containsExactly("P001", "P002");
        } finally {
            channel.shutdownNow().awaitTermination(5, TimeUnit.SECONDS);
        }
    }
}
