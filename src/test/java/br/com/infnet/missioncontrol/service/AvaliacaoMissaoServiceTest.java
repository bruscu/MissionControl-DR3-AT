package br.com.infnet.missioncontrol.service;

import br.com.infnet.missioncontrol.model.AvaliacaoMissaoResponse;
import br.com.infnet.missioncontrol.model.Missao;
import br.com.infnet.missioncontrol.model.StatusMissao;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Year;
import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AvaliacaoMissaoServiceTest {

    @Mock
    private MissaoService missaoService;

    @InjectMocks
    private AvaliacaoMissaoService avaliacaoMissaoService;

    private Missao criarMissao(
            StatusMissao status,
            List<String> tripulantes,
            Integer ano
    ) {
        return new Missao(
                1L,
                "Missão Aurora",
                "Lua",
                ano,
                status,
                tripulantes,
                "teste@teste.com"
        );
    }

    @Test
    void deveRetornarMissaoProntaParaLancamento() {
        Missao missao = criarMissao(
                StatusMissao.PLANEJADA,
                List.of("Ana"),
                Year.now().getValue()
        );

        when(missaoService.buscarPeloId(1L)).thenReturn(missao);

        AvaliacaoMissaoResponse resposta =
                avaliacaoMissaoService.avaliar(1L);

        assertTrue(resposta.prontaParaLancamento());
        assertEquals(1L, resposta.missaoId());
        assertEquals("Missão pronta para lançamento", resposta.mensagem());

        verify(missaoService, times(1)).buscarPeloId(1L);
    }

    @Test
    void deveRetornarFalsoQuandoMissaoNaoEstiverPlanejada() {
        Missao missao = criarMissao(
                StatusMissao.EM_ANDAMENTO,
                List.of("Ana"),
                Year.now().getValue()
        );

        when(missaoService.buscarPeloId(1L)).thenReturn(missao);

        AvaliacaoMissaoResponse resposta =
                avaliacaoMissaoService.avaliar(1L);

        assertFalse(resposta.prontaParaLancamento());
        assertEquals("A missão precisa estar planejada", resposta.mensagem());
    }

    @Test
    void deveRetornarFalsoQuandoNaoExistirTripulante() {
        Missao missao = criarMissao(
                StatusMissao.PLANEJADA,
                List.of(),
                Year.now().getValue()
        );

        when(missaoService.buscarPeloId(1L)).thenReturn(missao);

        AvaliacaoMissaoResponse resposta =
                avaliacaoMissaoService.avaliar(1L);

        assertFalse(resposta.prontaParaLancamento());
        assertEquals(
                "A missão precisa ter ao menos um tripulante",
                resposta.mensagem()
        );
    }

    @Test
    void deveRetornarFalsoQuandoAnoEstiverNoPassado() {
        Missao missao = criarMissao(
                StatusMissao.PLANEJADA,
                List.of("Ana"),
                Year.now().getValue() - 1
        );

        when(missaoService.buscarPeloId(1L)).thenReturn(missao);

        AvaliacaoMissaoResponse resposta =
                avaliacaoMissaoService.avaliar(1L);

        assertFalse(resposta.prontaParaLancamento());
        assertEquals(
                "O ano de lançamento não pode estar no passado",
                resposta.mensagem()
        );
    }

    @Test
    void deveLancarExcecaoQuandoMissaoNaoExistir() {
        when(missaoService.buscarPeloId(99L)).thenReturn(null);

        assertThrows(
                NoSuchElementException.class,
                () -> avaliacaoMissaoService.avaliar(99L)
        );

        verify(missaoService, times(1)).buscarPeloId(99L);
    }

    @Test
    void deveLancarExcecaoQuandoIdForNulo() {
        assertThrows(
                IllegalArgumentException.class,
                () -> avaliacaoMissaoService.avaliar(null)
        );

        verifyNoInteractions(missaoService);
    }

    @Test
    void deveLancarExcecaoQuandoIdForZero() {
        assertThrows(
                IllegalArgumentException.class,
                () -> avaliacaoMissaoService.avaliar(0L)
        );

        verifyNoInteractions(missaoService);
    }

    @Test
    void deveLancarExcecaoQuandoIdForNegativo() {
        assertThrows(
                IllegalArgumentException.class,
                () -> avaliacaoMissaoService.avaliar(-1L)
        );

        verifyNoInteractions(missaoService);
    }
}