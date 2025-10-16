package service;

import java.util.Calendar;
import java.util.List;

import br.com.valueprojects.mock_spring.model.FinalizaJogo;
import br.com.valueprojects.mock_spring.model.Jogo;
import br.com.valueprojects.mock_spring.model.Resultado;
import br.com.valueprojects.mock_spring.model.Juiz;
import br.com.valueprojects.mock_spring.model.Vencedor;
import infra.JogoDao;
import infra.VencedorDao;
import infra.notificacao.Mensagem;
// nota: uso nome totalmente qualificado no tipo generics p/ evitar erro de import
import infra.notificacao.Notificador;

public class FinalizaJogoService {

    private final JogoDao jogoDao;
    private final VencedorDao vencedorDao;
    private final Notificador<br.com.valueprojects.mock_spring.model.Participante> notificador;

    public FinalizaJogoService(JogoDao jogoDao,
                               VencedorDao vencedorDao,
                               Notificador<br.com.valueprojects.mock_spring.model.Participante> notificador) {
        this.jogoDao = jogoDao;
        this.vencedorDao = vencedorDao;
        this.notificador = notificador;
    }

    public void finalizaJogosDaSemana() {
        // 1) Finaliza e persiste
        new FinalizaJogo(jogoDao).finaliza();

        // 2) Busca finalizados, registra vencedor e 3) notifica
        List<Jogo> finalizados = jogoDao.finalizados();
        for (Jogo jogo : finalizados) {
            br.com.valueprojects.mock_spring.model.Participante vencedor = determinarVencedor(jogo);
            if (vencedor != null) {
                double pontuacao = pontuacaoDo(vencedor, jogo);

                Vencedor registro = new Vencedor(jogo.getId(), vencedor, pontuacao, Calendar.getInstance());
                vencedorDao.registrar(registro);

                String corpo = "Parabéns " + vencedor.getNome() + "! Você venceu o jogo: " + jogo.getDescricao();
                notificador.enviar(vencedor, new Mensagem("Vitória no jogo", corpo));
            }
        }
    }

    private br.com.valueprojects.mock_spring.model.Participante determinarVencedor(Jogo jogo) {
        if (jogo.getResultados().isEmpty()) return null;
        Juiz juiz = new Juiz();
        juiz.julga(jogo);
        double maior = juiz.getPrimeiroColocado();
        for (Resultado r : jogo.getResultados()) {
            if (r.getMetrica() == maior) return r.getParticipante();
        }
        return null;
    }

    private double pontuacaoDo(br.com.valueprojects.mock_spring.model.Participante p, Jogo jogo) {
        for (Resultado r : jogo.getResultados()) {
            if (r.getParticipante().equals(p)) return r.getMetrica();
        }
        return 0.0;
    }
}
