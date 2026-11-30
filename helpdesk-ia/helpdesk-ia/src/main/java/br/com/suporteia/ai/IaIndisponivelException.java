package br.com.suporteia.ai;

/** Lançada quando a chamada ao modelo de IA falha (sem chave, sem rede, cota excedida, resposta inválida...). */
public class IaIndisponivelException extends RuntimeException {

    public IaIndisponivelException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
