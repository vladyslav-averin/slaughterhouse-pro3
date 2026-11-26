package pro3.station3;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.grpc.test.autoconfigure.LocalGrpcServerPort;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import pro3.slaughterhouse.grpc.GetAnimalsForProductRequest;
import pro3.slaughterhouse.grpc.GetProductsForAnimalRequest;
import pro3.slaughterhouse.grpc.TraceabilityServiceGrpc;
import pro3.station3.messaging.PartReceiver;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:packing",
        "spring.grpc.server.port=0",
        "spring.rabbitmq.listener.simple.auto-startup=false"
})
@AutoConfigureMockMvc
class PackingAndRecallTest {
    @Autowired MockMvc mvc;
    @Autowired PartReceiver receiver;
    @LocalGrpcServerPort int port;

    @Test
    void packsOfflineThenTracesExactContentsAndRecallsSharedTrays() throws Exception {
        String ham1 = item("H1", "TH", "ham");
        String ham2 = item("H2", "TH", "ham");
        String loin = item("L1", "TL", "loin");
        pack("P1", "HALF_ANIMAL", 201, ham1, loin);
        pack("P2", "SAME_TYPE", 201, ham2);
        pack("P3", "SAME_TYPE", 409, ham1);
        pack("P1", "SAME_TYPE", 409, item("H4", "TH", "ham"));
        mvc.perform(get("/api/v1/products/P3")).andExpect(status().isNotFound());
        mvc.perform(get("/api/v1/products/P1")).andExpect(status().isOk())
                .andExpect(jsonPath("$.parts.length()").value(2));

        ManagedChannel channel = ManagedChannelBuilder.forAddress("localhost", port).usePlaintext().build();
        try {
            var client = TraceabilityServiceGrpc.newBlockingStub(channel).withDeadlineAfter(10, TimeUnit.SECONDS);
            var product = GetAnimalsForProductRequest.newBuilder().setProductRegistrationNumber("P1").build();
            var animal = GetProductsForAnimalRequest.newBuilder().setAnimalRegistrationNumber("A1").build();
            assertThat(client.getAnimalsForProduct(product).getAnimalRegistrationNumbersList()).isEmpty();
            deliver("H2", "A2", "TH");
            deliver("L1", "A2", "TL");
            deliver("H1", "A1", "TH");
            deliver("H1", "A1", "TH");
            assertThat(client.getAnimalsForProduct(product).getAnimalRegistrationNumbersList()).containsExactly("A1", "A2");
            assertThat(client.getProductsForAnimal(animal).getProductRegistrationNumbersList()).containsExactly("P1");
            assertThat(client.getRecallProductsForAnimal(animal).getProductRegistrationNumbersList()).containsExactly("P1", "P2");
        } finally {
            channel.shutdownNow().awaitTermination(5, TimeUnit.SECONDS);
        }
    }

    @Test
    void enforcesProductRecipesAndRejectsEmptyPackages() throws Exception {
        String ham = item("H", "T1", "ham");
        String loin = item("L", "T2", "loin");
        pack("bad", "HALF_ANIMAL", 400, ham);
        pack("bad", "SAME_TYPE", 400, ham, loin);
        pack("bad", "SAME_TYPE", 400);
    }

    private static String item(String part, String tray, String type) {
        return """
                {"partNumber":"%s","trayNumber":"%s","partType":"%s"}
                """.formatted(part, tray, type);
    }

    private void pack(String product, String type, int expectedStatus, String... parts) throws Exception {
        String body = """
                {"registrationNumber":"%s","productType":"%s","parts":[%s]}
                """.formatted(product, type, String.join(",", parts));
        mvc.perform(post("/api/v1/products").contentType("application/json").content(body))
                .andExpect(status().is(expectedStatus));
    }

    private void deliver(String part, String animal, String tray) {
        String json = """
                {"registrationNumber":"%s","animalRegistrationNumber":"%s","trayNumber":"%s","weight":2}
                """.formatted(part, animal, tray);
        receiver.receive(json.getBytes(StandardCharsets.UTF_8));
    }
}
