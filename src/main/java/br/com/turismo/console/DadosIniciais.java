package br.com.turismo.console;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import br.com.turismo.dominio.Administrador;
import br.com.turismo.dominio.Agente;
import br.com.turismo.dominio.Atividade;
import br.com.turismo.dominio.Cliente;
import br.com.turismo.dominio.Cotacao;
import br.com.turismo.dominio.CupomDesconto;
import br.com.turismo.dominio.Destino;
import br.com.turismo.dominio.Hospedagem;
import br.com.turismo.dominio.Pacote;
import br.com.turismo.dominio.Viagem;
import br.com.turismo.dominio.Voo;
import br.com.turismo.enums.EstadoViagem;
import br.com.turismo.enums.StatusCotacao;
import br.com.turismo.enums.TipoDesconto;
import br.com.turismo.enums.TipoDocumento;
import br.com.turismo.persistencia.Armazenamento;
import br.com.turismo.util.HashUtil;

public final class DadosIniciais {

    private DadosIniciais() {
    }

    public static void semear(Armazenamento armazenamento) {
        if (!armazenamento.getUsuarios().todos().isEmpty()) {
            return;
        }

        Administrador admin = new Administrador(1, "Ana Ribeiro", "admin@turismo.com",
                HashUtil.gerarHash("admin123"), true, "ADM-001", 3);
        Agente agente = new Agente(2, "Bruno Sales", "agente@turismo.com",
                HashUtil.gerarHash("agente123"), true, "AG-001", 5.0,
                LocalDate.now().minusYears(3), 10000);
        Cliente cliente = new Cliente(3, "Carla Nunes", "cliente@turismo.com",
                HashUtil.gerarHash("cliente123"), true, "111.222.333-44", "(11) 98888-7777",
                TipoDocumento.CPF, "111.222.333-44", LocalDate.of(1992, 5, 12), 4);
        Cliente cliente2 = new Cliente(4, "Diego Alves", "diego@turismo.com",
                HashUtil.gerarHash("cliente123"), true, "555.666.777-88", "(21) 97777-6666",
                TipoDocumento.CPF, "555.666.777-88", LocalDate.of(1985, 11, 3), 6);

        armazenamento.getUsuarios().adicionar(admin);
        armazenamento.getUsuarios().adicionar(agente);
        armazenamento.getUsuarios().adicionar(cliente);
        armazenamento.getUsuarios().adicionar(cliente2);

        Destino destinoBrasil = new Destino(1, "Salvador", "Brasil", "BA", false, false, false,
                "Centro historico e praia");
        Destino destinoPortugal = new Destino(2, "Lisboa", "Portugal", "", true, true, false,
                "Cidade-portuguesa com-passaporte valido e visto");
        Destino destinoPerigo = new Destino(3, "Zona de conflito", "Afghanistan", "", true, true, true,
                "Alerta de seguranca");
        armazenamento.getDestinos().adicionar(destinoBrasil);
        armazenamento.getDestinos().adicionar(destinoPortugal);
        armazenamento.getDestinos().adicionar(destinoPerigo);

        Pacote pacoteNordeste = new Pacote(1, "Nordeste_CLASSICO", "Recife, Maceio e Salvador", 4200, 7, true);
        Voo vooIda = new Voo(1, "LATAM", "JJ3010", "Recife", "REC",
                LocalDateTime.now().plusDays(60).withHour(7).withMinute(0),
                LocalDateTime.now().plusDays(60).withHour(8).withMinute(20), "Economica", 900);
        vooIda.setPacoteId(1);
        Hospedagem hotel = new Hospedagem(1, "Hotel Mar Hotel", "4 estrelas", "Duplo", 7, true, 420);
        hotel.setPacoteId(1);
        Atividade atividade = new Atividade(1, "Passeio pelo Centro Historico", "Guia turistico", 2,
                LocalTime.of(9, 0), 3, "Centro Historico", 120);
        atividade.setPacoteId(1);
        pacoteNordeste.adicionar(vooIda);
        pacoteNordeste.adicionar(hotel);
        pacoteNordeste.adicionar(atividade);
        armazenamento.getPacotes().adicionar(pacoteNordeste);
        armazenamento.getVoos().adicionar(vooIda);
        armazenamento.getHospedagens().adicionar(hotel);
        armazenamento.getAtividades().adicionar(atividade);

        Pacote pacotePortugal = new Pacote(2, "Portugal_ROMANTICO", "Lisboa e Sintra", 9800, 5, true);
        Voo vooPortugal = new Voo(2, "TAP", "TP0231", "Sao Paulo", "LIS",
                LocalDateTime.now().plusDays(90).withHour(21).withMinute(0),
                LocalDateTime.now().plusDays(91).withHour(11).withMinute(40), "Economica", 3200);
        vooPortugal.setPacoteId(2);
        Hospedagem hotelLisboa = new Hospedagem(2, "Baixa Hotel", "3 estrelas", "Duplo", 5, true, 380);
        hotelLisboa.setPacoteId(2);
        Atividade paket = new Atividade(2, "Passeio a Sintra", "Palacos e jardins", 3,
                LocalTime.of(8, 30), 5, "Sintra", 210);
        paket.setPacoteId(2);
        pacotePortugal.adicionar(vooPortugal);
        pacotePortugal.adicionar(hotelLisboa);
        pacotePortugal.adicionar(paket);
        armazenamento.getPacotes().adicionar(pacotePortugal);
        armazenamento.getVoos().adicionar(vooPortugal);
        armazenamento.getHospedagens().adicionar(hotelLisboa);
        armazenamento.getAtividades().adicionar(paket);

        Viagem viagemNordeste = new Viagem("V-001", "Nordeste CLASSICO - 7 dias", destinoBrasil, pacoteNordeste,
                LocalDate.now().plusDays(60), LocalDate.now().plusDays(67), 4200, 20,
                EstadoViagem.EM_VENDAS, 2, "Inclui hospedagem com cafe da manha");
        Viagem viagemPortugal = new Viagem("V-002", "Portugal ROMANTICO - 5 dias", destinoPortugal, pacotePortugal,
                LocalDate.now().plusDays(90), LocalDate.now().plusDays(95), 9800, 12,
                EstadoViagem.EM_VENDAS, 2, "Exige passaporte valido por 6 meses");
        armazenamento.getViagens().adicionar(viagemNordeste);
        armazenamento.getViagens().adicionar(viagemPortugal);

        CupomDesconto cupom = new CupomDesconto("NATAL10", TipoDesconto.PERCENTUAL, 10, 1000,
                LocalDate.now().minusDays(5), LocalDate.now().plusDays(60), true, 4);
        CupomDesconto cupomValor = new CupomDesconto("PRIMEIRACOMPRA300", TipoDesconto.VALOR_FIXO, 300, 2000,
                LocalDate.now().minusDays(5), LocalDate.now().plusDays(30), true, 2);
        armazenamento.getCupons().adicionar(cupom);
        armazenamento.getCupons().adicionar(cupomValor);

        Cotacao cotacao = new Cotacao("C-001", cliente2, destinoPortugal,
                LocalDate.now().plusDays(120), LocalDate.now().plusDays(126), 4, 40000, 0,
                StatusCotacao.SOLICITADA, LocalDate.now().plusDays(10),
                "Quero ottel com vista para o Tejo e duas refeicoes tipicas");
        armazenamento.getCotacoes().adicionar(cotacao);

        armazenamento.salvar();
    }
}
