package br.conexa.conexoes.nucleo;

/**
 * O que uma regra de acesso decide: ver, escrever (tarefas e eventos), ser responsável por tarefa e
 * gerir as Conexões da Área (conectar, alterar nível, revogar). Renomear e excluir a Área são só do dono.
 */
public enum Operacao {
    VER, ESCREVER, SER_RESPONSAVEL, GERIR_CONEXOES
}
