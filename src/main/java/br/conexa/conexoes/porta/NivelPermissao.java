package br.conexa.conexoes.porta;

/** Níveis de uma Conexão, do mais restrito ao mais amplo (RF09, RF14). O dono da Área não é um nível. */
public enum NivelPermissao {
    VISUALIZADOR("Visualizador"),
    RESPONSAVEL("Responsável"),
    COLABORADOR("Colaborador"),
    ADMINISTRADOR("Administrador");

    private final String rotulo;

    NivelPermissao(String rotulo) { this.rotulo = rotulo; }

    public String getRotulo() { return rotulo; }
}
