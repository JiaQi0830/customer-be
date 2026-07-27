package com.customer.portal;

import com.customer.portal.controller.CustomerRecordController;
import com.customer.portal.dto.CustomerRecordDto;
import com.customer.portal.service.CustomerRecordService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CustomerRecordController.class)
class CustomerRecordControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CustomerRecordService service;

    @Test
    @WithMockUser
    void listReturnsPage() throws Exception {
        when(service.list(eq(null), any())).thenReturn(new PageImpl<>(List.of(new CustomerRecordDto(1L, "C001", "ACC-1", "desc", 0L, Instant.now(), Instant.now())), PageRequest.of(0, 20)));

        mockMvc.perform(get("/api/customers").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].customerId").value("C001"));
    }

    @Test
    @WithMockUser
    void updateDescriptionReturnsUpdatedRecord() throws Exception {
        when(service.updateDescription(eq("C001"), eq("new desc"))).thenReturn(new CustomerRecordDto(1L, "C001", "ACC-1", "new desc", 0L, Instant.now(), Instant.now()));

        mockMvc.perform(patch("/api/customers/C001/description")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"description\":\"new desc\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.description").value("new desc"));
    }
}
