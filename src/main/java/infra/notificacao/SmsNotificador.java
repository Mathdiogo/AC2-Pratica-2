package infra.notificacao;

import br.com.valueprojects.mock_spring.model.Participante;

public class SmsNotificador implements Notificador<Participante> {

    @Override
    public void enviar(Participante destinatario, Mensagem mensagem) {
        // implementação real iria aqui; nos testes será mockado
        System.out.printf("SMS para %s | %s: %s%n",
                destinatario.getNome(), mensagem.getAssunto(), mensagem.getCorpo());
    }
}
