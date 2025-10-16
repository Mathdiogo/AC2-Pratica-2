package infra.notificacao;

public class Mensagem {
    private final String assunto;
    private final String corpo;

    public Mensagem(String assunto, String corpo) {
        this.assunto = assunto;
        this.corpo = corpo;
    }

    public String getAssunto() { return assunto; }
    public String getCorpo() { return corpo; }
}
