package com.dwp.gis.search.service;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Collections;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.dwp.gis.search.service.compute.IGeographicSearchServiceProcessor;
import com.dwp.gis.search.service.exceptions.TechnicalFailureException;
import com.dwp.gis.search.service.model.Users;

import static org.mockito.Mockito.mock;

class GeographicSearchServiceControllerTest {

    private IGeographicSearchServiceProcessor processor;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        processor = mock(IGeographicSearchServiceProcessor.class);
        mockMvc = MockMvcBuilders.standaloneSetup(
                new GeographicSearchServiceController(processor)).build();
    }

    @Test
    void getUsersReturnsJsonAndOkWhenProcessorSucceeds() throws Exception {
        Users users = new Users("London", "50", Collections.emptyList());
        when(processor.getUsers("London", "50")).thenReturn(users);

        mockMvc.perform(get("/geographicsearch/users/{city}/{radius}", "London", "50"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.city").value("London"))
                .andExpect(jsonPath("$.radius").value("50"))
                .andExpect(jsonPath("$.users").isArray())
                .andExpect(jsonPath("$.users.length()").value(0));

        verify(processor).getUsers("London", "50");
    }

    @Test
    void getUsersReturnsInternalServerErrorPayloadWhenProcessorFails() throws Exception {
        when(processor.getUsers("London", "50"))
                .thenThrow(new TechnicalFailureException("upstream unavailable"));

        mockMvc.perform(get("/geographicsearch/users/{city}/{radius}", "London", "50"))
                .andExpect(status().isInternalServerError())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.city").value("London"))
                .andExpect(jsonPath("$.radius").value("50"))
                .andExpect(jsonPath("$.message").value("upstream unavailable"));

        verify(processor).getUsers("London", "50");
    }
}
