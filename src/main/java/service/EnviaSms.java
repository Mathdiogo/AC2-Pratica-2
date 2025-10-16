package service;

import br.com.valueprojects.mock_spring.model.Participante;

public interface EnviaSms {
    void enviar(Participante destinatario, String mensagem);
}
