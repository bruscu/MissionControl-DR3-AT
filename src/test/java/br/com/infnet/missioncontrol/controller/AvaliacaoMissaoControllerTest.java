package br.com.infnet.missioncontrol.controller;

import br.com.infnet.missioncontrol.model.AvaliacaoMissaoResponse;
import br.com.infnet.missioncontrol.service.AvaliacaoMissaoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.NoSuchElementException;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AvaliacaoMissaoController.class)
class AvaliacaoMissaoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AvaliacaoMissaoService avaliacaoMissaoService;

    @Test
    void deveRetornar200QuandoMissaoEstiverPronta() throws Exception {
        when(avaliacaoMissaoService.avaliar(1L))
                .thenReturn(new AvaliacaoMissaoResponse(
                        1L,
                        true,
                        "Missão pronta para lançamento"
                ));

        mockMvc.perform(get("/avaliacoes/missoes/1")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.missaoId").value(1))
                .andExpect(jsonPath("$.prontaParaLancamento").value(true))
                .andExpect(jsonPath("$.mensagem")
                        .value("Missão pronta para lançamento"));

        verify(avaliacaoMissaoService, times(1)).avaliar(1L);
    }

    @Test
    void deveRetornar200QuandoMissaoNaoEstiverPronta() throws Exception {
        when(avaliacaoMissaoService.avaliar(2L))
                .thenReturn(new AvaliacaoMissaoResponse(
                        2L,
                        false,
                        "A missão precisa estar planejada"
                ));

        mockMvc.perform(get("/avaliacoes/missoes/2")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.missaoId").value(2))
                .andExpect(jsonPath("$.prontaParaLancamento").value(false))
                .andExpect(jsonPath("$.mensagem")
                        .value("A missão precisa estar planejada"));

        verify(avaliacaoMissaoService, times(1)).avaliar(2L);
    }

    @Test
    void deveRetornar400QuandoIdForInvalido() throws Exception {
        when(avaliacaoMissaoService.avaliar(0L))
                .thenThrow(new IllegalArgumentException(
                        "O ID da missão deve ser positivo"
                ));

        mockMvc.perform(get("/avaliacoes/missoes/0")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("O ID da missão deve ser positivo"));

        verify(avaliacaoMissaoService, times(1)).avaliar(0L);
    }

    @Test
    void deveRetornar404QuandoMissaoNaoExistir() throws Exception {
        when(avaliacaoMissaoService.avaliar(99L))
                .thenThrow(new NoSuchElementException(
                        "Missão não encontrada"
                ));

        mockMvc.perform(get("/avaliacoes/missoes/99")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message")
                        .value("Missão não encontrada"));

        verify(avaliacaoMissaoService, times(1)).avaliar(99L);
    }
}