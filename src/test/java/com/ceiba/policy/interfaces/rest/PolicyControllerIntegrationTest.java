package com.ceiba.policy.interfaces.rest;

import com.ceiba.policy.domain.model.PolicyState;
import com.ceiba.policy.infrastructure.persistence.repository.PolicyRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class PolicyControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private PolicyRepository policyRepository;

    @BeforeEach
    void clean() {
        policyRepository.deleteAll();
    }

    @Test
    void shouldRejectEmissionForAge71() throws Exception {
        Map<String, Object> request = baseEmissionRequest(LocalDate.now().minusYears(71));

        mockMvc.perform(post("/api/policies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.message").value("Edad maxima para emision: 70"));
    }

    @Test
    void shouldRejectFourthActivePolicyForSameDocument() throws Exception {
        for (int i = 0; i < 3; i++) {
            Map<String, Object> request = baseEmissionRequest(LocalDate.now().minusYears(35));
            mockMvc.perform(post("/api/policies")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated());
        }

        Map<String, Object> fourth = baseEmissionRequest(LocalDate.now().minusYears(35));
        mockMvc.perform(post("/api/policies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(fourth)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("No se pueden emitir mas de 3 polizas ACTIVAS por documento"));
    }

    @Test
    void shouldRejectIncreaseSumWithLowerValue() throws Exception {
        String policyNumber = createBasePolicy();

        Map<String, Object> endorsement = new HashMap<>();
        endorsement.put("type", "AUMENTO_SUMA");
        endorsement.put("performedBy", "qa.user");
        endorsement.put("newSumInsured", new BigDecimal("10000000"));

        mockMvc.perform(post("/api/policies/{policyNumber}/endorsements", policyNumber)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(endorsement)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.message").value("AUMENTO_SUMA debe ser mayor al valor actual"));
    }

    @Test
    void shouldRejectRenewalForCancelledPolicy() throws Exception {
        String policyNumber = createBasePolicy();

        mockMvc.perform(patch("/api/policies/{policyNumber}/cancel", policyNumber))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.state").value(PolicyState.CANCELADA.name()));

        mockMvc.perform(post("/api/policies/{policyNumber}/renew", policyNumber))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("No se puede renovar una poliza CANCELADA"));
    }

    @Test
    void shouldEmitAndQueryPolicy() throws Exception {
        String policyNumber = createBasePolicy();

        mockMvc.perform(get("/api/policies/{policyNumber}", policyNumber))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.policyNumber").value(policyNumber))
                .andExpect(jsonPath("$.state").value(PolicyState.ACTIVA.name()));
    }

    private String createBasePolicy() throws Exception {
        Map<String, Object> request = baseEmissionRequest(LocalDate.of(1985, 7, 15));
        String body = mockMvc.perform(post("/api/policies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        return objectMapper.readTree(body).get("policyNumber").asText();
    }

    private Map<String, Object> baseEmissionRequest(LocalDate birthDate) {
        Map<String, Object> request = new HashMap<>();
        request.put("insuredName", "Laura Gomez Rios");
        request.put("birthDate", birthDate);
        request.put("documentNumber", "52345678");
        request.put("beneficiary", "Carlos Gomez");
        request.put("coverageType", "VIDA_PREMIUM");
        request.put("startDate", LocalDate.now());
        request.put("sumInsured", new BigDecimal("200000000"));
        request.put("currency", "COP");
        return request;
    }
}

