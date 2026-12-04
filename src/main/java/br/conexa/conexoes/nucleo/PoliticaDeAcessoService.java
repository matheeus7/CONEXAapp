package br.conexa.conexoes.nucleo;

import br.conexa.areas.porta.AreaResumo;
import br.conexa.conexoes.porta.NivelPermissao;
import br.conexa.conexoes.porta.PoliticaDeAcesso;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Decide o acesso consultando o banco a cada chamada, sem cache: a revogação ou a troca de nível valem
 * já na próxima requisição (RF09, RF10). O dono usa {@link RegraDono}; os demais, a regra do seu nível.
 */
@Service
public class PoliticaDeAcessoService implements PoliticaDeAcesso {

    private final ConexaoRepositorio conexoes;
    private final RegraDeAcesso regraDoDono = new RegraDono();
    private final Map<NivelPermissao, RegraDeAcesso> regras = new EnumMap<>(NivelPermissao.class);

    private final Clock relogio;

    public PoliticaDeAcessoService(ConexaoRepositorio conexoes) {
        this(conexoes, Clock.systemDefaultZone());
    }

    @Autowired
    public PoliticaDeAcessoService(ConexaoRepositorio conexoes, Clock relogio) {
        this.conexoes = conexoes;
        this.relogio = relogio;
        regras.put(NivelPermissao.VISUALIZADOR, new RegraVisualizador());
        regras.put(NivelPermissao.RESPONSAVEL, new RegraResponsavel());
        regras.put(NivelPermissao.COLABORADOR, new RegraColaborador());
        regras.put(NivelPermissao.ADMINISTRADOR, new RegraAdministrador());
    }

    @Override
    public boolean podeVer(Long pessoaId, AreaResumo area) {
        return permite(pessoaId, area, Operacao.VER);
    }

    @Override
    public boolean podeEscrever(Long pessoaId, AreaResumo area) {
        return permite(pessoaId, area, Operacao.ESCREVER);
    }

    @Override
    public boolean ehDono(Long pessoaId, AreaResumo area) {
        return pessoaId != null && Objects.equals(pessoaId, area.donoId());
    }

    @Override
    public boolean podeSerResponsavel(Long pessoaId, AreaResumo area) {
        return permite(pessoaId, area, Operacao.SER_RESPONSAVEL);
    }

    @Override
    public boolean podeGerirConexoes(Long pessoaId, AreaResumo area) {
        return permite(pessoaId, area, Operacao.GERIR_CONEXOES);
    }

    @Override
    public List<Long> areasCompartilhadasCom(Long pessoaId) {
        LocalDateTime agora = LocalDateTime.now(relogio);
        return conexoes.findByPessoaId(pessoaId).stream()
                .filter(c -> !c.estaExpirada(agora))
                .map(Conexao::getAreaId)
                .toList();
    }

    private boolean permite(Long pessoaId, AreaResumo area, Operacao operacao) {
        if (pessoaId == null) {
            return false;
        }
        if (ehDono(pessoaId, area)) {
            return regraDoDono.permite(operacao);
        }
        LocalDateTime agora = LocalDateTime.now(relogio);
        return conexoes.findByAreaIdAndPessoaId(area.id(), pessoaId)
                .filter(c -> !c.estaExpirada(agora))
                .map(c -> regras.get(c.getNivel()).permite(operacao))
                .orElse(false);
    }
}
