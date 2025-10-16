package br.com.valueprojects.mock_spring.test;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.Calendar;

import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import br.com.valueprojects.mock_spring.model.Jogo;
import br.com.valueprojects.mock_spring.model.Participante;
import br.com.valueprojects.mock_spring.model.Resultado;
import infra.JogoDao;
import infra.VencedorDao;
import infra.notificacao.Mensagem;
import infra.notificacao.Notificador;
import service.FinalizaJogoService;

class FinalizaJogoServiceTest {

    @Test
    void devePersistirDepoisRegistrarEVaiNotificarEmOrdem() {
        // Arrange
        JogoDao dao = mock(JogoDao.class);
        VencedorDao vencedorDao = mock(VencedorDao.class);
        Notificador<Participante> notificador = mock(Notificador.class);
        FinalizaJogoService service = new FinalizaJogoService(dao, vencedorDao, notificador);

        Calendar oitoDiasAtras = Calendar.getInstance();
        oitoDiasAtras.add(Calendar.DAY_OF_MONTH, -8);
        Jogo jogo = new Jogo("Clássico", oitoDiasAtras);
        jogo.setId(1);

        Participante ana  = new Participante(1, "Ana");
        Participante beto = new Participante(2, "Beto");
        jogo.anota(new Resultado(ana, 3.0));   // Ana vence
        jogo.anota(new Resultado(beto, 1.0));

        when(dao.emAndamento()).thenReturn(Arrays.asList(jogo));
        when(dao.finalizados()).thenReturn(Arrays.asList(jogo));

        // Act
        service.finalizaJogosDaSemana();

        // Assert (ordem): emAndamento -> atualiza -> finalizados -> registrar -> notificar
        InOrder inOrder = inOrder(dao, vencedorDao, notificador);
        inOrder.verify(dao).emAndamento();
        inOrder.verify(dao).atualiza(jogo);
        inOrder.verify(dao).finalizados();
        inOrder.verify(vencedorDao).registrar(any());
        inOrder.verify(notificador).enviar(argThat(p -> p.getNome().equals("Ana")), any(Mensagem.class));
        inOrder.verifyNoMoreInteractions();
    }

    @Test
    void naoDeveRegistrarNemNotificarSePersistenciaFalhar() {
        JogoDao dao = mock(JogoDao.class);
        VencedorDao vencedorDao = mock(VencedorDao.class);
        Notificador<Participante> notificador = mock(Notificador.class);
        FinalizaJogoService service = new FinalizaJogoService(dao, vencedorDao, notificador);

        Calendar oitoDiasAtras = Calendar.getInstance();
        oitoDiasAtras.add(Calendar.DAY_OF_MONTH, -8);
        Jogo jogo = new Jogo("Partida", oitoDiasAtras);
        jogo.anota(new Resultado(new Participante(1, "Ana"), 5.0));

        when(dao.emAndamento()).thenReturn(Arrays.asList(jogo));
        doThrow(new RuntimeException("DB down")).when(dao).atualiza(jogo);

        assertThrows(RuntimeException.class, service::finalizaJogosDaSemana);
        verifyNoInteractions(vencedorDao);
        verifyNoInteractions(notificador);
    }

    @Test
    void quandoNaoHaJogosNaoRegistraNemNotifica() {
        JogoDao dao = mock(JogoDao.class);
        VencedorDao vencedorDao = mock(VencedorDao.class);
        Notificador<Participante> notificador = mock(Notificador.class);
        FinalizaJogoService service = new FinalizaJogoService(dao, vencedorDao, notificador);

        when(dao.emAndamento()).thenReturn(java.util.Collections.emptyList());
        when(dao.finalizados()).thenReturn(java.util.Collections.emptyList());

        service.finalizaJogosDaSemana();

        verify(dao).emAndamento();
        verify(dao).finalizados();
        verifyNoMoreInteractions(dao);
        verifyNoInteractions(vencedorDao, notificador);
    }
}
