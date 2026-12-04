package br.conexa.radar.porta;

/** Carga de uma pessoa dentro de uma Área: índice de 0 a 100 e quantas tarefas pendentes ela tem ali (RF15). */
public record CargaDaPessoa(Long pessoaId, String nome, int indice, int tarefasPendentes) {
}
