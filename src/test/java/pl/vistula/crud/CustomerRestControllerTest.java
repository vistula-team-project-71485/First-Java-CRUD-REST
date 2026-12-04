package pl.vistula.crud;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration tests of the REST API.
 * In-memory database for tests; @Transactional rolls back every test, so tests do not affect each other.
 * Sample data (John Smith, Anna Kowalska, Piotr Johnson) is inserted by DataInitializer.
 */
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:testdb")
@AutoConfigureMockMvc
@Transactional
class CustomerRestControllerTest {

    private static final String VALID_CUSTOMER = """
            {"firstName": "Jan", "lastName": "Nowak", "email": "jan.nowak@example.com"}
            """;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void getAllReturns200AndList() throws Exception {
        mockMvc.perform(get("/api/customers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(3))));
    }

    @Test
    void filterByNameReturnsMatchingCustomers() throws Exception {
        // "john" matches first name "John" and last name "Johnson"
        mockMvc.perform(get("/api/customers").param("name", "john"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void getByIdReturns404WhenMissing() throws Exception {
        mockMvc.perform(get("/api/customers/99999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Customer with id 99999 not found"));
    }

    @Test
    void getByIdWithInvalidIdReturns400() throws Exception {
        mockMvc.perform(get("/api/customers/abc"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createReturns201WithLocation() throws Exception {
        mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_CUSTOMER))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/customers/")))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.firstName").value("Jan"));
    }

    @Test
    void createWithInvalidDataReturns400() throws Exception {
        String invalid = """
                {"firstName": "", "lastName": "Nowak", "email": "not-an-email"}
                """;
        mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalid))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.firstName").exists())
                .andExpect(jsonPath("$.fieldErrors.email").exists());
    }

    @Test
    void createWithMalformedJsonReturns400() throws Exception {
        mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ this is not json"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateReturns200() throws Exception {
        long id = createCustomer();
        String updated = """
                {"firstName": "Jan", "lastName": "Nowakowski", "email": "jan.n@example.com"}
                """;
        mockMvc.perform(put("/api/customers/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updated))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.lastName").value("Nowakowski"));
    }

    @Test
    void updateMissingCustomerReturns404() throws Exception {
        mockMvc.perform(put("/api/customers/99999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_CUSTOMER))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteReturns204ThenCustomerIsGone() throws Exception {
        long id = createCustomer();
        mockMvc.perform(delete("/api/customers/" + id))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/customers/" + id))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteMissingCustomerReturns404() throws Exception {
        mockMvc.perform(delete("/api/customers/99999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void infoReturnsStudentData() throws Exception {
        mockMvc.perform(get("/api/info"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentId").value("71485"))
                .andExpect(jsonPath("$.applicationName").value("First-Java-CRUD-REST"))
                .andExpect(jsonPath("$.version").value("1.0.0"));
    }

    /** Helper: creates a customer through the API and returns its generated ID. */
    private long createCustomer() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_CUSTOMER))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        return json.get("id").asLong();
    }
}
