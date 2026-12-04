package br.conexa.radar.porta;

import java.util.List;

/** Carga das pessoas de uma Área, da mais para a menos carregada, com a sugestão quando há desequilíbrio. */
public record ComparacaoCarga(Long areaId, List<CargaDaPessoa> pessoas, Sugestao sugestao) {
}
