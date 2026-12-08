package br.com.infnet.missioncontrol.service;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import br.com.infnet.missioncontrol.model.AvaliacaoMissaoResponse;
import br.com.infnet.missioncontrol.model.Missao;
import br.com.infnet.missioncontrol.model.StatusMissao;
import java.time.Year;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.NoSuchElementException;

@ExtendWith(MockitoExtension.class)
public class AvaliacaoMissaoServiceTest {

    @Mock
    private MissaoService missaoService;

    @InjectMocks
    private AvaliacaoMissaoService avaliacaoMissaoService;

    @Test
    void aprovarMissaoSeCriteriosAtendidos() {
        //Arrange
        Long id = 1L;
        Missao missao =  new Missao(
                id,
                "Aurora Lunar",
                "Lua",
                Year.now().getValue(),
                StatusMissao.PLANEJADA,
                List.of("Julian Gomez"),
                "julian@mission.com"
        );

        when(missaoService.buscarPeloId(id)).thenReturn(missao);

        // Act
        AvaliacaoMissaoResponse resultado = avaliacaoMissaoService.avaliar(id);

        //Assert
        assertEquals(id, resultado.missaoId());
        assertTrue(resultado.prontaParaLancamento());
        assertEquals("Missão pronta para lançamento", resultado.mensagem());
        verify(missaoService, times(1)).buscarPeloId(id);

    }

    @Test
    void naoAprovarMissaoNaoPlanejada() {
        Long id = 2L;
        Missao missao =  new Missao(
                id,
                "Missao Orion",
                "Marte",
                Year.now().getValue(),
                StatusMissao.EM_ANDAMENTO,
                List.of("Geralt De Rivia"),
                "geralt@thewhitcher.com"
        );

        when(missaoService.buscarPeloId(id)).thenReturn(missao);

        AvaliacaoMissaoResponse resultado = avaliacaoMissaoService.avaliar(id);

        assertEquals(id, resultado.missaoId());
        assertFalse(resultado.prontaParaLancamento());
        assertEquals("A missão precisa estar planejada",
                resultado.mensagem());
        verify(missaoService, times(1)).buscarPeloId(id);

    }

    @Test
    void naoAprovarSemTripulacao() {
        Long id = 3L;
        Missao missao =  new Missao(
                id,
                "Missão Boletaria",
                "King's Tower",
                Year.now().getValue(),
                StatusMissao.PLANEJADA,
                List.of(),//sem tripulante
                "oldhero@primeval.com"
        );

        when(missaoService.buscarPeloId(id)).thenReturn(missao);

        AvaliacaoMissaoResponse resultado = avaliacaoMissaoService.avaliar(id);

        assertEquals(id, resultado.missaoId());
        assertFalse(resultado.prontaParaLancamento());
        assertEquals("A missão precisa ter ao menos um tripulante",
                resultado.mensagem());
        verify(missaoService, times(1)).buscarPeloId(id);

    }

    @Test
    void naoAprovarAnoInvalido(){
        Long id = 4L;
        Missao missao =  new Missao(
                id,
                "Missão Yharnam",
                "Yharnam",
                Year.now().getValue()-1,
                StatusMissao.PLANEJADA,
                List.of("The Hunter"),
                "thehunter@bloodborne.com"
        );
        when(missaoService.buscarPeloId(id)).thenReturn(missao);

        AvaliacaoMissaoResponse resultado = avaliacaoMissaoService.avaliar(id);

        assertEquals(id, resultado.missaoId());
        assertFalse(resultado.prontaParaLancamento());
        assertEquals("O ano de lançamento não pode estar no passado",
                resultado.mensagem());
        verify(missaoService, times(1)).buscarPeloId(id);

    }

    @Test
    void lancarExcecaoIdNullInvalido(){
        IllegalArgumentException exNulo =
                assertThrows(IllegalArgumentException.class,
                        () -> avaliacaoMissaoService.avaliar(null));
        assertEquals("O ID da missão deve ser positivo", exNulo.getMessage());

        IllegalArgumentException exZero =
                assertThrows(IllegalArgumentException.class,
                        () -> avaliacaoMissaoService.avaliar(0L));
        assertEquals("O ID da missão deve ser positivo", exZero.getMessage());

        IllegalArgumentException exNegativo = assertThrows(
                IllegalArgumentException.class,
                () -> avaliacaoMissaoService.avaliar(-1L)
        );
        assertEquals("O ID da missão deve ser positivo", exNegativo.getMessage());

        verifyNoInteractions(missaoService);
    }

    @Test
    void lancarExcecaoMissaoNaoEncontrada(){
        Long idInexistente = 99L;
        when(missaoService.buscarPeloId(idInexistente)).thenReturn(null);

        NoSuchElementException excecao = assertThrows(
                NoSuchElementException.class,
                () -> avaliacaoMissaoService.avaliar(idInexistente)
        );

        assertEquals("Missão não encontrada", excecao.getMessage());
        verify(missaoService, times(1)).buscarPeloId(idInexistente);

    }

}

