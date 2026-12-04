package br.conexa.conexoes;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import br.conexa.areas.porta.AreaResumo;
import br.conexa.conexoes.nucleo.Conexao;
import br.conexa.conexoes.nucleo.ConexaoRepositorio;
import br.conexa.conexoes.nucleo.PoliticaDeAcessoService;
import br.conexa.conexoes.porta.AcessoNegadoException;
import br.conexa.conexoes.porta.NivelPermissao;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** A matriz de permissões (RF09): dono, Colaborador, Visualizador e quem não tem conexão. */
class PoliticaDeAcessoServiceTest {

    static final Long ANA = 1L, BRUNO = 2L, CARLA = 3L, DIOGO = 4L, EDUARDO = 5L, FERNANDA = 6L;
    static final AreaResumo FACULDADE = new AreaResumo(100L, "Faculdade", ANA, LocalDateTime.of(2026, 11, 1, 9, 0));

    ConexaoRepositorio conexoes = mock(ConexaoRepositorio.class);
    PoliticaDeAcessoService politica = new PoliticaDeAcessoService(conexoes);

    @BeforeEach
    void preparar() {
        when(conexoes.findByAreaIdAndPessoaId(100L, BRUNO)).thenReturn(Optional.of(
                new Conexao(100L, BRUNO, NivelPermissao.COLABORADOR, LocalDateTime.now())));
        when(conexoes.findByAreaIdAndPessoaId(100L, CARLA)).thenReturn(Optional.of(
                new Conexao(100L, CARLA, NivelPermissao.VISUALIZADOR, LocalDateTime.now())));
        when(conexoes.findByAreaIdAndPessoaId(100L, DIOGO)).thenReturn(Optional.empty());
        when(conexoes.findByAreaIdAndPessoaId(100L, EDUARDO)).thenReturn(Optional.of(
                new Conexao(100L, EDUARDO, NivelPermissao.RESPONSAVEL, LocalDateTime.now())));
        when(conexoes.findByAreaIdAndPessoaId(100L, FERNANDA)).thenReturn(Optional.of(
                new Conexao(100L, FERNANDA, NivelPermissao.ADMINISTRADOR, LocalDateTime.now())));
    }

    @Test
    @DisplayName("CT-091 Responsável lê e pode receber tarefa, mas não escreve nem gere conexões")
    void responsavel() {
        assertThat(politica.podeVer(EDUARDO, FACULDADE)).isTrue();
        assertThat(politica.podeSerResponsavel(EDUARDO, FACULDADE)).isTrue();
        assertThat(politica.podeEscrever(EDUARDO, FACULDADE)).isFalse();
        assertThat(politica.podeGerirConexoes(EDUARDO, FACULDADE)).isFalse();
    }

    @Test
    @DisplayName("CT-092 Administrador gere conexões, mas não renomeia nem exclui a Área")
    void administrador() {
        assertThat(politica.podeGerirConexoes(FERNANDA, FACULDADE)).isTrue();
        assertThat(politica.podeEscrever(FERNANDA, FACULDADE)).isTrue();
        assertThat(politica.podeSerResponsavel(FERNANDA, FACULDADE)).isTrue();
        assertThatThrownBy(() -> politica.exigirDono(FERNANDA, FACULDADE)).isInstanceOf(AcessoNegadoException.class);
    }

    @Test
    @DisplayName("CT-093 Colaborador não gere conexões; o dono gere")
    void geracaoDeConexoes() {
        assertThat(politica.podeGerirConexoes(BRUNO, FACULDADE)).isFalse();
        assertThat(politica.podeGerirConexoes(ANA, FACULDADE)).isTrue();
        assertThatThrownBy(() -> politica.exigirGerirConexoes(BRUNO, FACULDADE))
                .isInstanceOf(AcessoNegadoException.class);
    }

    @Test
    @DisplayName("o dono pode tudo")
    void dono() {
        assertThat(politica.podeVer(ANA, FACULDADE)).isTrue();
        assertThat(politica.podeEscrever(ANA, FACULDADE)).isTrue();
        assertThat(politica.ehDono(ANA, FACULDADE)).isTrue();
        assertThat(politica.podeSerResponsavel(ANA, FACULDADE)).isTrue();
    }

    @Test
    @DisplayName("CT-046 e CT-045 Visualizador lê, mas não escreve, não é dono e não é responsável")
    void visualizador() {
        assertThat(politica.podeVer(CARLA, FACULDADE)).isTrue();
        assertThat(politica.podeEscrever(CARLA, FACULDADE)).isFalse();
        assertThat(politica.ehDono(CARLA, FACULDADE)).isFalse();
        assertThat(politica.podeSerResponsavel(CARLA, FACULDADE)).isFalse();
    }

    @Test
    @DisplayName("CT-047 e CT-048 Colaborador lê, escreve e pode ser responsável, mas não gere a Área")
    void colaborador() {
        assertThat(politica.podeVer(BRUNO, FACULDADE)).isTrue();
        assertThat(politica.podeEscrever(BRUNO, FACULDADE)).isTrue();
        assertThat(politica.podeSerResponsavel(BRUNO, FACULDADE)).isTrue();
        assertThat(politica.ehDono(BRUNO, FACULDADE)).isFalse();
        assertThatThrownBy(() -> politica.exigirDono(BRUNO, FACULDADE)).isInstanceOf(AcessoNegadoException.class);
    }

    @Test
    @DisplayName("CT-094 conexão expirada não dá acesso")
    void conexaoExpirada() {
        LocalDateTime agora = LocalDateTime.of(2026, 12, 1, 10, 0);
        PoliticaDeAcessoService comRelogio = new PoliticaDeAcessoService(conexoes,
                Clock.fixed(agora.toInstant(ZoneOffset.UTC), ZoneOffset.UTC));
        when(conexoes.findByAreaIdAndPessoaId(100L, EDUARDO)).thenReturn(Optional.of(
                new Conexao(100L, EDUARDO, NivelPermissao.COLABORADOR, agora.minusDays(3), agora.minusDays(1))));

        assertThat(comRelogio.podeVer(EDUARDO, FACULDADE)).isFalse();
        assertThat(comRelogio.podeEscrever(EDUARDO, FACULDADE)).isFalse();
    }

    @Test
    @DisplayName("CT-038 quem não tem conexão não vê nada")
    void semConexao() {
        assertThat(politica.podeVer(DIOGO, FACULDADE)).isFalse();
        assertThat(politica.podeEscrever(DIOGO, FACULDADE)).isFalse();
        assertThat(politica.podeSerResponsavel(DIOGO, FACULDADE)).isFalse();
        assertThat(politica.podeVer(null, FACULDADE)).isFalse();
        assertThatThrownBy(() -> politica.exigirVer(DIOGO, FACULDADE)).isInstanceOf(AcessoNegadoException.class);
    }
}
