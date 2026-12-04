package br.conexa.conexoes.nucleo;

public class RegraColaborador implements RegraDeAcesso {

    @Override
    public boolean permite(Operacao operacao) {
        return operacao != Operacao.GERIR_CONEXOES; // ver, escrever e ser responsável; conexões são do Administrador
    }
}
