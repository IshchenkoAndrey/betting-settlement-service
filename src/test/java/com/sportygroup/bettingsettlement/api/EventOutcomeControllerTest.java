package com.sportygroup.bettingsettlement.api;

import com.sportygroup.bettingsettlement.application.EventOutcomeService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(EventOutcomeController.class)
class EventOutcomeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EventOutcomeService eventOutcomeService;

    @Test
    void shouldAcceptEventOutcomeAndPublishIt() throws Exception {
        mockMvc.perform(post("/event-outcomes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "eventId": 1001,
                                  "eventName": "Real Madrid vs Barca",
                                  "eventWinnerId": 10
                                }
                                """))
                .andExpect(status().isAccepted())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.eventId", is(1001)))
                .andExpect(jsonPath("$.status", is("PUBLISHED")));

        verify(eventOutcomeService).publish(any());
    }

    @Test
    void shouldReturnBadRequestWhenEventIdIsMissing() throws Exception {
        mockMvc.perform(post("/event-outcomes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "eventName": "Real Madrid vs Barca",
                                  "eventWinnerId": 10
                                }
                                """))
                .andExpect(status().isBadRequest());

        verify(eventOutcomeService, never()).publish(any());
    }

    @Test
    void shouldReturnBadRequestWhenEventNameIsBlank() throws Exception {
        mockMvc.perform(post("/event-outcomes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "eventId": 1001,
                                  "eventName": "",
                                  "eventWinnerId": 10
                                }
                                """))
                .andExpect(status().isBadRequest());

        verify(eventOutcomeService, never()).publish(any());
    }

    @Test
    void shouldReturnBadRequestWhenEventWinnerIdIsMissing() throws Exception {
        mockMvc.perform(post("/event-outcomes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "eventId": 1001,
                                  "eventName": "Real Madrid vs Barca"
                                }
                                """))
                .andExpect(status().isBadRequest());

        verify(eventOutcomeService, never()).publish(any());
    }
}