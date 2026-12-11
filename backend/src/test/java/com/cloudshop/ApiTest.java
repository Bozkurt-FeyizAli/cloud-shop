package com.cloudshop;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * End-to-end API tests against in-memory H2. Entra tokens are simulated with
 * spring-security-test's jwt() (same principal type the real resource server produces).
 * The H2 database is shared by all tests, so each test uses its own users and names.
 */
@SpringBootTest
@AutoConfigureMockMvc
class ApiTest {

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;

    static RequestPostProcessor admin() {
        return jwt().jwt(j -> j.claim("oid", "admin-oid").claim("preferred_username", "admin@test").claim("name", "Admin"))
                .authorities(new SimpleGrantedAuthority("ROLE_Admin"));
    }

    static RequestPostProcessor shopper(String oid) {
        return jwt().jwt(j -> j.claim("oid", oid).claim("preferred_username", oid + "@test").claim("name", oid));
    }

    long createProduct(int stock) throws Exception {
        String cat = mvc.perform(post("/api/categories").with(admin()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Kitap-" + System.nanoTime() + "\"}"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        long categoryId = json.readTree(cat).get("id").asLong();

        String prod = mvc.perform(post("/api/products").with(admin()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Bulut Kitabı\",\"price\":100.50,\"stock\":" + stock + ",\"categoryId\":" + categoryId + "}"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return json.readTree(prod).get("id").asLong();
    }

    @Test
    void catalogIsPublicButWritesNeedAdmin() throws Exception {
        mvc.perform(get("/api/health")).andExpect(status().isOk());
        mvc.perform(get("/api/products")).andExpect(status().isOk());

        String body = "{\"name\":\"X\"}";
        mvc.perform(post("/api/categories").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isUnauthorized());
        mvc.perform(post("/api/categories").with(shopper("u1")).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/admin/orders").with(shopper("u1"))).andExpect(status().isForbidden());
        mvc.perform(get("/api/cart")).andExpect(status().isUnauthorized());
    }

    @Test
    void imageUploadNeedsAdminAndConfiguredStorage() throws Exception {
        long productId = createProduct(1);
        String body = "{\"contentType\":\"image/png\"}";
        mvc.perform(post("/api/products/" + productId + "/image-upload-url").with(shopper("u1"))
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isForbidden());
        // tests run without a bucket: the feature reports itself as unavailable
        mvc.perform(post("/api/products/" + productId + "/image-upload-url").with(admin())
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isServiceUnavailable());
    }

    @Test
    void setImageOnlyAcceptsKeysIssuedForThatProduct() throws Exception {
        long productId = createProduct(1);
        String foreign = "{\"key\":\"uploads/products/999/00000000-0000-0000-0000-000000000000.png\"}";
        mvc.perform(put("/api/products/" + productId + "/image").with(admin())
                        .contentType(MediaType.APPLICATION_JSON).content(foreign))
                .andExpect(status().isBadRequest());
        String own = "{\"key\":\"uploads/products/" + productId + "/00000000-0000-0000-0000-000000000000.png\"}";
        mvc.perform(put("/api/products/" + productId + "/image").with(admin())
                        .contentType(MediaType.APPLICATION_JSON).content(own))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.imageUrl").doesNotExist()); // no storage configured in tests
    }

    @Test
    void badPublicParameterIs400Not401() throws Exception {
        mvc.perform(get("/api/products").param("categoryId", "undefined")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/categories/abc")).andExpect(status().isBadRequest());
    }

    @Test
    void meReportsAdminFlag() throws Exception {
        mvc.perform(get("/api/me").with(admin())).andExpect(status().isOk())
                .andExpect(jsonPath("$.admin").value(true)).andExpect(jsonPath("$.email").value("admin@test"));
        mvc.perform(get("/api/me").with(shopper("u1"))).andExpect(jsonPath("$.admin").value(false));
    }

    @Test
    void cartToOrderReducesStockAndOrdersArePrivate() throws Exception {
        long productId = createProduct(5);

        mvc.perform(post("/api/cart/items").with(shopper("u1")).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"productId\":" + productId + ",\"quantity\":2}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(1))
                .andExpect(jsonPath("$.total").value(201.0));

        String order = mvc.perform(post("/api/orders").with(shopper("u1")).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"shippingAddress\":\"Antalya\"}"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        JsonNode o = json.readTree(order);
        assertThat(o.get("totalAmount").decimalValue()).isEqualByComparingTo("201.00");

        mvc.perform(get("/api/products/" + productId)).andExpect(jsonPath("$.stock").value(3));
        mvc.perform(get("/api/cart").with(shopper("u1"))).andExpect(jsonPath("$.items.length()").value(0));

        long orderId = o.get("id").asLong();
        mvc.perform(get("/api/orders/" + orderId).with(shopper("u1"))).andExpect(status().isOk());
        mvc.perform(get("/api/orders/" + orderId).with(shopper("u2"))).andExpect(status().isNotFound());
        mvc.perform(get("/api/orders").with(shopper("u2"))).andExpect(jsonPath("$.length()").value(0));
        mvc.perform(get("/api/admin/orders").with(admin())).andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void cannotAddMoreThanStock() throws Exception {
        long productId = createProduct(1);
        mvc.perform(post("/api/cart/items").with(shopper("u1")).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"productId\":" + productId + ",\"quantity\":2}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Stokta yeterli ürün yok"));
    }

    @Test
    void emptyCartCannotBeOrdered() throws Exception {
        mvc.perform(post("/api/orders").with(shopper("u1")).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"shippingAddress\":\"Antalya\"}"))
                .andExpect(status().isBadRequest());
    }
}
