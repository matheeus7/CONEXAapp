package br.conexa.conexoes.nucleo;

/** Administrador (RF14): tudo o que o Colaborador faz, mais gerir as Conexões da Área. */
public class RegraAdministrador implements RegraDeAcesso {

    @Override
    public boolean permite(Operacao operacao) {
        return true;
    }
}
