package pro3.slaughterhouse;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:animals")
@AutoConfigureMockMvc
class SlaughterhouseApplicationTests {
    @Autowired
    private MockMvc mvc;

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
}
