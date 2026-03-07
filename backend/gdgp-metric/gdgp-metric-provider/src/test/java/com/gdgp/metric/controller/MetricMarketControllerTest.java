package com.gdgp.metric.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gdgp.metric.dto.MetricQueryRequest;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * MetricMarketController 集成测试
 */
@SpringBootTest
@AutoConfigureMockMvc
class MetricMarketControllerTest {

    private static final Logger log = LoggerFactory.getLogger(MetricMarketControllerTest.class);

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testListMetrics_NoFilters() throws Exception {
        MetricQueryRequest request = new MetricQueryRequest();
        request.setCurrent(1);
        request.setSize(10);

        MvcResult result = mockMvc.perform(post("/v1/metric/market/list")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.records").isArray())
                .andExpect(jsonPath("$.current").value(1))
                .andExpect(jsonPath("$.size").value(10))
                .andReturn();

        log.info("Response: {}", result.getResponse().getContentAsString());
    }

    @Test
    void testListMetrics_WithKeyword() throws Exception {
        MetricQueryRequest request = new MetricQueryRequest();
        request.setCurrent(1);
        request.setSize(10);
        request.setKeyword("LOAN");

        MvcResult result = mockMvc.perform(post("/v1/metric/market/list")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.records").isArray())
                .andReturn();

        log.info("Response: {}", result.getResponse().getContentAsString());
    }

    @Test
    void testListMetrics_WithType() throws Exception {
        MetricQueryRequest request = new MetricQueryRequest();
        request.setCurrent(1);
        request.setSize(10);
        request.setMetricType("BASE");

        mockMvc.perform(post("/v1/metric/market/list")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.records").isArray());
    }

    @Test
    void testListMetrics_ValidationFail_InvalidPage() throws Exception {
        MetricQueryRequest request = new MetricQueryRequest();
        request.setCurrent(0);  // Invalid: must be >= 1
        request.setSize(10);

        mockMvc.perform(post("/v1/metric/market/list")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.errorType").value("ValidationError"));
    }

    @Test
    void testListMetrics_ValidationFail_SizeTooLarge() throws Exception {
        MetricQueryRequest request = new MetricQueryRequest();
        request.setCurrent(1);
        request.setSize(200);  // Invalid: must be <= 100

        mockMvc.perform(post("/v1/metric/market/list")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.errorType").value("ValidationError"));
    }

    @Test
    void testGetMetricDimensions_ExistingMetric() throws Exception {
        mockMvc.perform(get("/v1/metric/market/dimensions/M_LOAN_BALANCE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void testGetMetricDimensions_NonExistingMetric() throws Exception {
        mockMvc.perform(get("/v1/metric/market/dimensions/NON_EXISTING"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());
    }
}
