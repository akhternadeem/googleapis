package com.example.catalog.product;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:catalog;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.flyway.enabled=false"
})
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void createsAndSearchesProductWithCustomAttributes() throws Exception {
        mockMvc.perform(post("/api/v1/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "sku": "shirt-001",
                                  "name": "Cotton Shirt",
                                  "category": "Apparel",
                                  "price": 29.99,
                                  "currency": "USD",
                                  "attributes": {"material": "cotton", "size": "M"},
                                  "imageUrls": ["https://example.test/shirt.jpg"]
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/v1/products/")))
                .andExpect(jsonPath("$.status").value("DRAFT"))
                .andExpect(jsonPath("$.attributes.material").value("cotton"));

        mockMvc.perform(get("/api/v1/products")
                        .param("q", "cotton")
                        .param("category", "apparel"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].sku").value("shirt-001"));
    }

    @Test
    void rejectsDuplicateSkuAndInvalidProduct() throws Exception {
        String product = """
                {"sku":"same-sku","name":"First","category":"Home","price":10,"currency":"USD"}
                """;
        mockMvc.perform(post("/api/v1/products").contentType(MediaType.APPLICATION_JSON).content(product))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/products").contentType(MediaType.APPLICATION_JSON).content(product))
                .andExpect(status().isConflict());

        mockMvc.perform(post("/api/v1/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"sku":"","name":"Bad","category":"Home","price":-1,"currency":"usd"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors").exists());
    }

    @Test
    void replacesAndDeletesProduct() throws Exception {
        MvcResult created = mockMvc.perform(post("/api/v1/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"sku":"lifecycle-sku","name":"Before","category":"Home","price":10,"currency":"USD"}
                                """))
                .andExpect(status().isCreated())
                .andReturn();
        String location = created.getResponse().getHeader("Location");

        mockMvc.perform(put(location)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"sku":"lifecycle-sku","name":"After","category":"Home","price":12,"currency":"USD"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("After"))
                .andExpect(jsonPath("$.price").value(12));

        mockMvc.perform(delete(location)).andExpect(status().isNoContent());
        mockMvc.perform(get(location)).andExpect(status().isNotFound());
    }
}
