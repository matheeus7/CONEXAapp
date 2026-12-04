package br.conexa.radar.porta;

/** Sugestão de redistribuição: a carga sairia de quem está mais carregado para quem está menos (RF15). */
public record Sugestao(Long origemId, String origemNome, Long destinoId, String destinoNome) {
}
