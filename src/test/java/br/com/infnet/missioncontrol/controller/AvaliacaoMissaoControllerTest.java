package br.com.infnet.missioncontrol.controller;

import br.com.infnet.missioncontrol.model.AvaliacaoMissaoResponse;
import br.com.infnet.missioncontrol.service.AvaliacaoMissaoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import java.util.NoSuchElementException;

@WebMvcTest (AvaliacaoMissaoController.class)
public class AvaliacaoMissaoControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AvaliacaoMissaoService avaliacaoMissaoService;

    @Test
    void retornar200SeAvaliacaoSucesso() throws Exception {
        Long id = 1L;
        AvaliacaoMissaoResponse respostaSimulada = new AvaliacaoMissaoResponse(
                id,
                true,
                "Missão pronta para lançamento"
        );
        when(avaliacaoMissaoService.avaliar(id)).thenReturn(respostaSimulada);

        mockMvc.perform(get("/avaliacoes/missoes/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.missaoId").value(1))
                .andExpect(jsonPath("$.prontaParaLancamento").value(true))
                .andExpect(jsonPath("$.mensagem").value("Missão pronta para lançamento"));

        verify(avaliacaoMissaoService, times(1)).avaliar(id);

    }

    @Test
    void retornar400SeIdInvalido() throws Exception {
        Long idInvalido = 0L;
        when(avaliacaoMissaoService.avaliar(idInvalido))
                .thenThrow((new IllegalArgumentException("O ID da missão deve ser positivo")));

        mockMvc.perform(get("/avaliacoes/missoes/{id}", idInvalido))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("O ID da missão deve ser positivo"));

        verify(avaliacaoMissaoService, times(1)).avaliar(idInvalido);

    }

    @Test
    void retornar404SeMissaoNaoEncontrada() throws Exception {
        Long idInexistente = 99L;
        when(avaliacaoMissaoService.avaliar(idInexistente))
                .thenThrow(new NoSuchElementException("Missão não encontrada"));

        mockMvc.perform(get("/avaliacoes/missoes/{id}", idInexistente))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Missão não encontrada"));

        verify(avaliacaoMissaoService, times(1)).avaliar(idInexistente);
    }

    @Test
    void retornar200SeNaoPronta() throws Exception {
        Long id = 2L;
        AvaliacaoMissaoResponse resposta = new AvaliacaoMissaoResponse(
                id, false, "A missão precisa estar planejada"
        );
        when(avaliacaoMissaoService.avaliar(id)).thenReturn(resposta);

        mockMvc.perform(get("/avaliacoes/missoes/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.missaoId").value(2))
                .andExpect(jsonPath("$.prontaParaLancamento").value(false))
                .andExpect(jsonPath("$.mensagem").value("A missão precisa estar planejada"));

        verify(avaliacaoMissaoService, times(1)).avaliar(id);
    }
}
