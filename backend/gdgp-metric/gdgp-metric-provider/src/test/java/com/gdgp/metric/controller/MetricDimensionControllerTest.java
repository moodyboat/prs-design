package com.gdgp.metric.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Arrays;
import java.util.Collections;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * MetricDimensionController 集成测试
 */
@SpringBootTest
@AutoConfigureMockMvc
class MetricDimensionControllerTest {

    private static final Logger log = LoggerFactory.getLogger(MetricDimensionControllerTest.class);

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testList_ExistingMetric() throws Exception {
        mockMvc.perform(get("/v1/metric/dimension/list")
                        .param("metricCode", "M_LOAN_BALANCE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void testList_NonExistingMetric() throws Exception {
        mockMvc.perform(get("/v1/metric/dimension/list")
                        .param("metricCode", "NON_EXISTING"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void testBatchSave_Success() throws Exception {
        mockMvc.perform(post("/v1/metric/dimension/batch-save")
                        .param("metricCode", "TEST_METRIC")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Arrays.asList("dim1", "dim2"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("维度绑定保存成功"));
    }

    @Test
    void testGetCommonDimensions() throws Exception {
        MvcResult result = mockMvc.perform(post("/v1/metric/dimension/get-common")
                        .param("compoundMetricCode", "TEST_COMPOUND")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Arrays.asList("M_LOAN_BALANCE", "M_DEPOSIT_BALANCE"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.dimensions").isArray())
                .andReturn();

        log.info("Response: {}", result.getResponse().getContentAsString());
    }

    @Test
    void testCalculateCommonDimensions() throws Exception {
        mockMvc.perform(post("/v1/metric/dimension/calculate-common")
                        .param("compoundMetricCode", "TEST_COMPOUND")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Arrays.asList("M_LOAN_BALANCE"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.dimensions").isArray());
    }
}
