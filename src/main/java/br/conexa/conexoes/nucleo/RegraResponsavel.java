package br.conexa.conexoes.nucleo;

/** Responsável (RF14): enxerga a Área e pode receber tarefas, mas não cria nem edita itens. */
public class RegraResponsavel implements RegraDeAcesso {

    @Override
    public boolean permite(Operacao operacao) {
        return operacao == Operacao.VER || operacao == Operacao.SER_RESPONSAVEL;
    }
}
