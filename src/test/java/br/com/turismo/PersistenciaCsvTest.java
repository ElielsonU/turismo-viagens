package br.com.turismo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import br.com.turismo.dominio.Cliente;
import br.com.turismo.dominio.CupomDesconto;
import br.com.turismo.dominio.Destino;
import br.com.turismo.dominio.Pacote;
import br.com.turismo.dominio.PagamentoCartao;
import br.com.turismo.dominio.Passageiro;
import br.com.turismo.dominio.Reserva;
import br.com.turismo.dominio.Usuario;
import br.com.turismo.dominio.Viagem;
import br.com.turismo.enums.EstadoViagem;
import br.com.turismo.enums.StatusPagamento;
import br.com.turismo.enums.StatusReserva;
import br.com.turismo.enums.TipoDesconto;
import br.com.turismo.enums.TipoDocumento;
import br.com.turismo.persistencia.Armazenamento;
import br.com.turismo.servicos.AutenticacaoService;
import br.com.turismo.servicos.ReservaService;
import br.com.turismo.util.HashUtil;

@DisplayName("Persistencia em arquivos CSV")
class PersistenciaCsvTest {

    private Cliente cliente() {
        return new Cliente(1, "Carla Nunes", "carla@turismo.com", HashUtil.gerarHash("senha"), true,
                "111", "999", TipoDocumento.CPF, "111", LocalDate.of(1990, 1, 1), 4);
    }

    private Destino destino() {
        return new Destino(1, "Recife", "Brasil", "PE", false, false, false, "Praia");
    }

    private Pacote pacote() {
        return new Pacote(1, "Nordeste", "Pacote", 1000, 5, true);
    }

    private Viagem viagem() {
        return new Viagem("V-001", "Nordeste; Bahia", destino(), pacote(),
                LocalDate.now().plusDays(60), LocalDate.now().plusDays(65),
                1000, 10, EstadoViagem.EM_VENDAS, 2, "Observacao com; separador");
    }

    private void registrarBase(Armazenamento armazenamento) {
        armazenamento.getDestinos().adicionar(destino());
        armazenamento.getPacotes().adicionar(pacote());
    }

    @Test
    @DisplayName("Dados salvos sao recarregados na inicializacao")
    void recarregaDados(@TempDir Path pasta) {
        Armazenamento primeiro = new Armazenamento(pasta);
        primeiro.getUsuarios().adicionar(cliente());
        registrarBase(primeiro);
        primeiro.getViagens().adicionar(viagem());
        primeiro.salvar();

        Armazenamento segundo = new Armazenamento(pasta);
        segundo.carregar();

        assertEquals(1, segundo.getUsuarios().quantidade());
        assertEquals(1, segundo.getViagens().quantidade());

        Usuario carregado = segundo.getUsuarios().todos().get(0);
        assertEquals("Carla Nunes", carregado.getNome());
        assertTrue(carregado instanceof Cliente);
        carregado.autenticar("senha");
    }

    @Test
    @DisplayName("Campos com separador e aspas sobrevivem ao ciclo de gravacao")
    void escapaCamposEspeciais(@TempDir Path pasta) {
        Armazenamento primeiro = new Armazenamento(pasta);
        registrarBase(primeiro);
        primeiro.getViagens().adicionar(viagem());
        primeiro.salvar();

        Armazenamento segundo = new Armazenamento(pasta);
        segundo.carregar();

        Viagem carregada = segundo.getViagens().todos().get(0);
        assertEquals("Nordeste; Bahia", carregada.getTitulo());
        assertEquals("Observacao com; separador", carregada.getObservacoes());
        assertEquals(EstadoViagem.EM_VENDAS, carregada.getEstado());
        assertEquals(10, carregada.getCapacidade());
    }

    @Test
    @DisplayName("Reserva salva e recarregada mantem passageiros, status e pagamento")
    void recarregaReservaCompleta(@TempDir Path pasta) {
        Armazenamento armazenamento = new Armazenamento(pasta);
        Cliente cliente = cliente();
        Viagem viagem = viagem();
        armazenamento.getUsuarios().adicionar(cliente);
        registrarBase(armazenamento);
        armazenamento.getViagens().adicionar(viagem);

        AutenticacaoService autenticacao = new AutenticacaoService(armazenamento);
        ReservaService reservaService = new ReservaService(armazenamento, autenticacao);

        Passageiro passageiro = new Passageiro("Ana Silva", "CPF123", LocalDate.of(1990, 1, 1),
                LocalDate.now().plusYears(5), null);
        Reserva reserva = reservaService.criarReserva(cliente, cliente, viagem, List.of(passageiro),
                null, null, null);

        PagamentoCartao cartao = new PagamentoCartao(1, reserva.getValorTotal(), "VISA", "****1234", 1, 0);
        reservaService.registrarPagamento(cliente, reserva, cartao);
        armazenamento.salvar();

        Armazenamento segundo = new Armazenamento(pasta);
        segundo.carregar();

        assertEquals(1, segundo.getReservas().quantidade());
        Reserva recarregada = segundo.getReservas().todos().get(0);
        assertEquals(StatusReserva.PAGA, recarregada.getStatus());
        assertEquals(1, recarregada.getPassageiros().size());
        assertEquals("Ana Silva", recarregada.getPassageiros().get(0).getNome());
        assertEquals(1000, recarregada.getValorTotal());
        assertTrue(recarregada.getPagamento() != null);
        assertEquals(StatusPagamento.APROVADO, recarregada.getPagamento().getStatus());
        assertEquals("Carla Nunes", recarregada.getCliente().getNome());
        assertEquals("V-001", recarregada.getViagem().getCodigo());
    }

    @Test
    @DisplayName("Pagamento polimorfico e reconstruido pelo tipo gravado")
    void recarregaPagamentoPolimorfico(@TempDir Path pasta) {
        Armazenamento armazenamento = new Armazenamento(pasta);
        PagamentoCartao cartao = new PagamentoCartao(1, 250, "MASTER", "****9999", 3, 1.5);
        cartao.processar();
        armazenamento.getPagamentos().adicionar(cartao);
        armazenamento.salvar();

        Armazenamento segundo = new Armazenamento(pasta);
        segundo.carregar();

        br.com.turismo.dominio.Pagamento recarregado = segundo.getPagamentos().todos().get(0);
        assertTrue(recarregado instanceof PagamentoCartao);
        assertEquals("MASTER", ((PagamentoCartao) recarregado).getBandeira());
        assertEquals(3, ((PagamentoCartao) recarregado).getParcelas());
        assertEquals(StatusPagamento.APROVADO, recarregado.getStatus());
    }

    @Test
    @DisplayName("Cupom sobrevive ao ciclo de gravacao")
    void recarregaCupom(@TempDir Path pasta) {
        Armazenamento armazenamento = new Armazenamento(pasta);
        CupomDesconto cupom = new CupomDesconto("NATAL10", TipoDesconto.PERCENTUAL, 10, 1000,
                LocalDate.now().minusDays(1), LocalDate.now().plusDays(10), true, 4);
        armazenamento.getCupons().adicionar(cupom);
        armazenamento.salvar();

        Armazenamento segundo = new Armazenamento(pasta);
        segundo.carregar();

        CupomDesconto recarregado = segundo.getCupons().todos().get(0);
        assertEquals("NATAL10", recarregado.getCodigo());
        assertEquals(TipoDesconto.PERCENTUAL, recarregado.getTipo());
        assertEquals(10, recarregado.getValor());
        assertFalse(recarregado.getValidoAte().isBefore(LocalDate.now()));
    }

    @Test
    @DisplayName("Carregar pasta inexistente nao falha")
    void carregaPastaInexistente(@TempDir Path pasta) {
        Armazenamento armazenamento = new Armazenamento(pasta.resolve("nao-existe"));
        armazenamento.carregar();
        assertEquals(0, armazenamento.getUsuarios().quantidade());
    }

    @Test
    @DisplayName("Data e hora mantem precisao apos gravacao")
    void mantemDataHora(@TempDir Path pasta) {
        Armazenamento armazenamento = new Armazenamento(pasta);
        LocalDateTime agora = LocalDateTime.now().withNano(0);
        br.com.turismo.dominio.TransacaoReserva transacao = new br.com.turismo.dominio.TransacaoReserva(
                1, "R-001", "Reserva criada", "PENDENTE_PAGAMENTO", "PENDENTE_PAGAMENTO", agora, "Sistema");
        armazenamento.getTransacoes().adicionar(transacao);
        armazenamento.salvar();

        Armazenamento segundo = new Armazenamento(pasta);
        segundo.carregar();

        assertEquals(agora, segundo.getTransacoes().todos().get(0).getDataHora());
    }
}
