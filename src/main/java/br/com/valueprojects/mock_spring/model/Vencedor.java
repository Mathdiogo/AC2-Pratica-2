package br.com.valueprojects.mock_spring.model;

import java.util.Calendar;


public class Vencedor {
    private final int jogoId;
    private final Participante participante;
    private final double pontuacao;
    private final Calendar dataRegistro;

    public Vencedor(int jogoId, Participante participante, double pontuacao, Calendar dataRegistro) {
        this.jogoId = jogoId;
        this.participante = participante;
        this.pontuacao = pontuacao;
        this.dataRegistro = dataRegistro;
    }

    public int getJogoId() { return jogoId; }
    public Participante getParticipante() { return participante; }
    public double getPontuacao() { return pontuacao; }
    public Calendar getDataRegistro() { return dataRegistro; }
}
