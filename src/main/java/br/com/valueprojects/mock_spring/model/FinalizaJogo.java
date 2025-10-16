package br.com.valueprojects.mock_spring.model;

import java.util.Calendar;
import java.util.List;

import infra.JogoDao;

public class FinalizaJogo {

    private int total = 0;
    private final JogoDao dao;

    public FinalizaJogo(JogoDao dao) {
        this.dao = dao;
    }

    public void finaliza() {
        List<Jogo> jogos = dao.emAndamento();
        for (Jogo jogo : jogos) {
            if (iniciouSemanaAnterior(jogo)) {
                jogo.finaliza();
                total++;
                dao.atualiza(jogo);
            }
        }
    }

    private boolean iniciouSemanaAnterior(Jogo jogo) {
        return diasEntre(jogo.getData(), Calendar.getInstance()) >= 7;
    }

    private int diasEntre(Calendar inicio, Calendar fim) {
        Calendar data = (Calendar) inicio.clone();
        int dias = 0;
        while (data.before(fim)) {
            data.add(Calendar.DAY_OF_MONTH, 1);
            dias++;
        }
        return dias;
    }

    public int getTotalFinalizados() { return total; }
}
