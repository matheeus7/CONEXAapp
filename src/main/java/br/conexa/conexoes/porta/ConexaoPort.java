package br.conexa.conexoes.porta;

import java.util.List;

/** Porta pública das Conexões (RF08 a RF10, RF14). O dono e os Administradores gerenciam conexões. */
public interface ConexaoPort {

    /** Conecta sem data de expiração. */
    default ConexaoResumo conectar(Long donoId, Long areaId, String email, NivelPermissao nivel) {
        return conectar(donoId, areaId, email, nivel, null);
    }

    /** Conecta; com data, a Conexão expira sozinha nesse instante (RF16). */
    ConexaoResumo conectar(Long donoId, Long areaId, String email, NivelPermissao nivel,
                           java.time.LocalDateTime expiraEm);

    List<ConexaoResumo> listar(Long donoId, Long areaId);

    ConexaoResumo buscar(Long donoId, Long conexaoId);

    ConexaoResumo alterarNivel(Long donoId, Long conexaoId, NivelPermissao nivel);

    void revogar(Long donoId, Long conexaoId);

    /** Pessoas com nível que permite ser responsável na Área (Responsável, Colaborador, Administrador). */
    List<Long> colaboradoresDaArea(Long areaId);
}
