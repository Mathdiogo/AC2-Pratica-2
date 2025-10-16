package infra.notificacao;

public interface Notificador<T> {
    void enviar(T destinatario, Mensagem mensagem);
}
