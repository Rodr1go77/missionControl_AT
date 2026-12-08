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
}

