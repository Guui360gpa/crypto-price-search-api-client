package br.com.cryptopricesearch.controller;

import br.com.cryptopricesearch.client.coingecko.CoinGeckoClient;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser
class RequestParameterErrorHandlingTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CoinGeckoClient coinGeckoClient;

    @Test
    void returnsProblemDetailWhenRequiredParameterIsMissing() throws Exception {
        mockMvc.perform(get("/crypto/prices/search"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Missing request parameter"))
                .andExpect(jsonPath("$.detail").value("Required parameter 'query' is missing"));

        verifyNoInteractions(coinGeckoClient);
    }

    @Test
    void returnsProblemDetailWithAcceptedValuesWhenEnumParameterIsInvalid() throws Exception {
        mockMvc.perform(get("/crypto/prices/markets").param("order", "xyz"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Invalid request parameter"))
                .andExpect(jsonPath("$.detail").value(containsString("Parameter 'order' has an invalid value")))
                .andExpect(jsonPath("$.detail").value(containsString("MARKET_CAP_DESC")));

        verifyNoInteractions(coinGeckoClient);
    }
}
