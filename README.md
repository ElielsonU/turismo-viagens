# TurismoViagens — Sistema de Gestão de Viagens

Sistema console de uma **agência de viagens**, desenvolvido em **Java 17**, que aplica os conceitos de Programação Orientada a Objetos exigidos na Atividade Unidade 03.

O sistema vende pacotes touristicos (voo + hospedagem + atividades) com **controle de vagas por viagem**, atende **cotações** sob encomenda, registra **pagamentos** em quatro formas e aplica **políticas de reembolso** conforme a antecedência do cancelamento.

---

## Integrantes

| Nome | Matrícula | GitHub |
|---|---|---|
| Elielson Urbano Aires da Silva| 20250024296 | https://github.com/ElielsonU |

**Repositório:** `https://github.com/ElielsonU/turismo-viagens` (link do repositório GitHub)

---

## Como executar

### Pré-requisitos

- JDK 17 ou superior (o projeto usa `release 17`)
- Maven 3.8 ou superior
- Nenhuma dependência externa de runtime: o sistema roda apenas com a JDK

### Opção 1 — Maven

```bash
mvn clean package
java -jar target/turismo-viagens.jar
```

### Opção 2 — Maven exec (sem empacotar)

```bash
mvn compile exec:java
```

### Opção 3 — sem Maven (apenas JDK)

```bash
mkdir -p out
javac -d out $(find src/main/java -name "*.java")
java -cp out br.com.turismo.console.App
```

### Opção 4 — pasta de dados customizada

```bash
java -jar target/turismo-viagens.jar /caminho/para/dados
```

Sem argumento, o sistema usa a pasta `dados/` na raiz do projeto.

### Executar os testes

```bash
mvn test
```

**Resultado atual:** 61 testes automatizados, todos passando.

### Credenciais de demonstração

Criadas automaticamente na primeira execução, com dados de exemplo em `dados/`:

| Perfil | E-mail | Senha |
|---|---|---|
| Administrador | `admin@turismo.com` | `admin123` |
| Agente | `agente@turismo.com` | `agente123` |
| Cliente | `cliente@turismo.com` | `cliente123` |
| Cliente | `diego@turismo.com` | `cliente123` |

> Para uma demonstração limpa, apague a pasta `dados/` antes de iniciar: o sistema recria os dados.

---

## Diagrama de Classes (UML)

### Visão geral do domínio (diagrama avaliado)

[![Diagrama de Classes do Dominio](docs/diagrama_dominio.png)](docs/diagrama_dominio.png)

*Clique na imagem para abrir em tamanho real.*

Contém os **25 tipos de domínio** (24 classes + a interface `PoliticaCancelamento`), os **8 enums**, todas as **relações de herança, composição e associação** e as **multiplicidades** relevantes.

### Diagrama completo (domínio + serviços + persistência)

[![Diagrama de Classes Completo](docs/diagrama_classes.png)](docs/diagrama_classes.png)

*Clique na imagem para abrir em tamanho real.*

Além do domínio, mostra as **6 classes de serviço**, a camada de **persistência CSV**, o **repositório genérico** (interface `Repositorio` + implementação `RepositorioCSV`) e as dependências entre as camadas.

### Código-fonte dos diagramas

| Arquivo | Conteúdo |
|---|---|
| [`docs/diagrama_dominio.puml`](docs/diagrama_dominio.puml) | Diagrama do domínio (25 tipos + 8 enums) |
| [`docs/diagrama_classes.puml`](docs/diagrama_classes.puml) | Diagrama completo (domínio + serviços + persistência) |

Para regerar os PNGs:

```bash
cd docs
curl -sSL -o plantuml.jar https://repo1.maven.org/maven2/net/sourceforge/plantuml/plantuml/1.2024.7/plantuml-1.2024.7.jar
./gerar-diagrama.sh
```

> Requer o [Graphviz](https://graphviz.org/download/) instalado (`dot` no PATH). O script usa o layout ELK, que distribui as classes de forma compacta e legível.

---

## Modelagem Orientada a Objetos

### 25 tipos de domínio (24 classes + 1 interface)

Enums, classes de serviço, controller e repositório **não** são contabilizadas como classes do domínio, conforme o enunciado.

| # | Classe | Comportamento próprio |
|---|---|---|
| 1 | `Usuario` (abstrata) | Autenticação com hash, ativação/desativação, perfil, permissões |
| 2 | `Cliente` | CPF, limite de reservas, regra de menor de idade, `podeReservar()` |
| 3 | `Agente` | Matrícula, percentual de comissão, alçada de venda, `comissaoDe()` |
| 4 | `Administrador` | Nível de acesso, `podeAprovarVendaAcimaDe()`, `podeGerenciarUsuarios()` |
| 5 | `Viagem` | Controle de vagas, máquina de estados, cálculo de preço, reagendamento |
| 6 | `Reserva` | Máquina de estados, cálculo de reembolso, auditoria de transições |
| 7 | `Passageiro` | Documento, validade, menor de idade, responsável |
| 8 | `Pagamento` (abstrata) | Contrato de processamento, taxa, reembolso |
| 9 | `PagamentoCartao` | Bandeira, parcelas, juros por parcela, limite de parcelamento |
| 10 | `PagamentoPix` | Chave, expiração em 30 minutos |
| 11 | `PagamentoBoleto` | Linha digitável, vencimento, juros diário |
| 12 | `PagamentoDinheiro` | Valor recebido, troco, parcelamento em até 3x |
| 13 | `PoliticaCancelamento` (interface) | Contrato de cálculo de reembolso por faixa de dias |
| 14 | `PoliticaReembolsoIntegral` | 100% com 30 dias ou mais |
| 15 | `PoliticaReembolsoParcial` | 75% com 30 dias ou mais, 50% entre 15 e 29 dias |
| 16 | `PoliticaSemReembolso` | Nunca devolve dinheiro, vira crédito |
| 17 | `Destino` | Internacional, visto, alerta de segurança, documentos exigidos |
| 18 | `Pacote` | Composição de voo, hospedagem e atividades, custo e margem |
| 19 | `Voo` | Companhia, horários, duração, `chegaAntesDe()` |
| 20 | `Hospedagem` | Categoria, tipo de quarto, café da manhã, `custoTotal()` |
| 21 | `Atividade` | Dia, horário, duração, `custoPorPessoa()` |
| 22 | `CupomDesconto` | Percentual ou valor fixo, validade, mínimo, limite de passageiros |
| 23 | `Avaliacao` | Nota de 1 a 5, comentário, `validar()` |
| 24 | `Cotacao` | Orçamento, validade, ciclo de análise e aprovação |
| 25 | `TransacaoReserva` | Trilha de auditoria imutável das mudanças de estado |

### Polimorfismo

O enunciado exige **pelo menos 2** situações em que tipos diferentes compartilham parte do comportamento e possuem regras específicas. O sistema possui **4 hierarquias** (3 por herança de classe e 1 por interface), todas com tipos próprios (nenhuma herança de biblioteca ou framework):

**1. `Pagamento` → `PagamentoCartao`, `PagamentoPix`, `PagamentoBoleto`, `PagamentoDinheiro`**

Compartilham `processar()`, `taxa()`, `forma()`, `descricao()`, `aprovado()`, `reembolsar()`. Cada filha implementa regras de negócio próprias: o cartão recusa mais de 12 parcelas e recusa valores acima de R$ 5.000 com mais de 6 parcelas; o Pix expira em 30 minutos; o boleto vence na data informada; o dinheiro aceita no máximo 3 parcelas e exige valor recebido suficiente.

**2. `PoliticaCancelamento` (interface) → `PoliticaReembolsoIntegral`, `PoliticaReembolsoParcial`, `PoliticaSemReembolso`**

Implementam o contrato `calcularReembolso(valorTotal, diasAtePartida)`, `descricao()` e `getNome()`. Cada implementação define faixas e percentuais próprios. `ReservaService.politicaPara()` escolhe a instância correta conforme os dias até a partida — a decisão é tomada em um único lugar e as implementações são intercambiáveis.

**3. `Usuario` → `Cliente`, `Agente`, `Administrador`**

Compartilham `autenticar()`, `perfil()`, `permissoes()`, `alterarSenha()`, `ativar()`/`desativar()`. Cada filha acrescenta atributos e regras próprios: o cliente tem limite de reservas e regra de menor de idade; o agente tem alçada de venda e comissionamento; o administrador tem nível de acesso e aprovação de vendas.

As permissões são **declarativas**: cada perfil declara seu conjunto de ações com `EnumSet` e a verificação acontece em `Usuario.podeExecutar()`, um método concreto e único — sem repetição de `switch` em cada subclasse.

**4. `TransicaoEstadoInvalidaException`, `PagamentoRecusadoException`, `VagaIndisponivelException`, `CupomInvalidoException`, `DocumentoInvalidoException`** — todas herdando de `RegraNegocioException`, que é a base do tratamento de erros do domínio.

### Encapsulamento

Todos os atributos das entidades são `private` ou `protected`, com acesso por `getters`/`setters`. As regras de negócio ficam **dentro** das próprias classes:

- `Viagem.reservarVaga()` ocupa a vaga e valida a capacidade
- `Viagem.podeTransicionarPara()` define a máquina de estados
- `Reserva.podeTransicionarPara()` define as transições válidas
- `CupomDesconto.validar()` centraliza as restrições do cupom
- `Pagamento.recusar()` altera o status e lança a exceção padronizada

### Classes com estado dinâmico

**`Viagem`** — máquina de estados com transições validadas:

```
RASCUNHO ──abrir──▶ ABERTA ──ativar vendas──▶ EM_VENDAS
                                                   │ confirmar (exige ≥1 reserva paga)
                                                   ▼
                                              CONFIRMADA ──iniciar──▶ EM_ANDAMENTO ──concluir──▶ CONCLUIDA
        (qualquer estado não encerrado) ──cancelar──▶ CANCELADA
```

Qualquer salto inválido — por exemplo `RASCUNHO` direto para `CONCLUIDA`, ou `EM_VENDAS` direto para `EM_ANDAMENTO` — lança `TransicaoEstadoInvalidaException`.

**`Reserva`** — `PENDENTE_PAGAMENTO → PAGA → CANCELADA | REEMBOLSADA | EXPIRADA`

Cada mudança de estado gera uma `TransacaoReserva` com estado anterior, estado atual, data, hora e responsável, formando a trilha de auditoria.

---

## Regras de negócio implementadas

São **16 regras** com validação, estado ou comportamento dinâmico. O enunciado pede no mínimo 10.

| # | Regra | Classe e método responsável | Onde aparece |
|---|---|---|---|
| R1 | Reserva só é aceita se a viagem estiver em `EM_VENDAS` | `ReservaService.criarReserva()` | Menu do agente e do cliente |
| R2 | Não é possível ultrapassar a capacidade de vagas da viagem | `Viagem.reservarVaga()` | Fluxo de reserva |
| R3 | Viagem só é confirmada com ao menos uma reserva paga | `ViagemService.confirmar()` | Menu do agente |
| R4 | Reserva não paga expira após 3 dias e devolve a vaga | `ReservaService.expirarReservasPendentes()`, `Reserva.expirar()` | Rotina de reservas |
| R5 | Cancelamento usa a política conforme dias até a partida (≥30 integral, 15–29 parcial, <15 sem reembolso) | `ReservaService.politicaPara()` + implementações de `PoliticaCancelamento` | Menu de cancelamento |
| R6 | Cancelamento de reserva paga gera reembolso e devolve a vaga à viagem | `ReservaService.cancelar()` | Menu de cancelamento |
| R7 | Destino internacional exige documento válido por 6 meses após o retorno | `ReservaService.validarDocumentos()`, `Passageiro.documentoValidoAte()` | Fluxo de reserva |
| R8 | Passageiro menor de 18 exige responsável informado | `ReservaService.validarMenores()`, `Passageiro.ehMenorDeIdade()` | Fluxo de reserva |
| R9 | Agente não pode vender acima da sua alçada sem aprovação do administrador | `Agente.podeVender()`, `Administrador.podeAprovarVendaAcimaDe()` | Fluxo de reserva |
| R10 | Desconto de 5% para grupos a partir de 3 pessoas, sem acúmulo com cupom | `ReservaService.criarReserva()` | Cálculo do total |
| R11 | Cupom exige valor mínimo, validade vigente, limite de passageiros e viagem em vendas | `CupomDesconto.validar()` | Fluxo de reserva |
| R12 | Cartão: até 12 parcelas, e acima de R$ 5.000 no máximo 6 parcelas; Pix expira em 30 min; boleto vence na data; dinheiro em até 3x | `PagamentoCartao.processar()`, `PagamentoPix.processar()`, `PagamentoBoleto.processar()`, `PagamentoDinheiro.processar()` | Menu de pagamento |
| R13 | Viagem só entra em `EM_ANDAMENTO` com todas as reservas pagas | `ViagemService.iniciar()` | Menu do agente |
| R14 | Avaliação só após viagem `CONCLUIDA` e por cliente com reserva paga | `RelatorioService.registrarAvaliacao()` | Menu do cliente |
| R15 | Alteração de data de partida revalida os documentos dos passageiros e registra a mudança na auditoria das reservas; o preço permanece congelado | `ViagemService.reagendar()` + `Viagem.reagendar()` | Menu do agente |
| R16 | Viagem para destino com alerta de segurança não pode ser cadastrada | `CadastroService.cadastrarViagem()` | Cadastro de viagem |

> Observação 2 do enunciado respeitada: validações de tipo de dado (CPF com 11 caracteres, formato de e-mail) **não** foram contabilizadas como regras de negócio. A validação de dados é feita por exceções, como pedido.

---

## Funcionalidades

São **18 funcionalidades**, das quais **11** estão além do CRUD básico — exigem regras de negócio ou interação entre múltiplas classes. O enunciado pede no mínimo 15 funcionalidades, com pelo menos 7 além do CRUD.

| # | Funcionalidade | Perfil | Além do CRUD? |
|---|---|---|---|
| F1 | Autenticar (login) e encerrar sessão | Todos | Regra |
| F2 | CRUD de usuários (clientes, agentes, administradores) com ativação e desativação | Admin | CRUD |
| F3 | CRUD de destinos | Admin, Agente | CRUD |
| F4 | CRUD de pacotes turísticos | Admin, Agente | CRUD |
| F5 | CRUD de viagens com controle de vagas | Admin, Agente | CRUD |
| F6 | Abrir, confirmar, iniciar, concluir e cancelar viagens | Admin, Agente | **Regras** |
| F7 | Reagendar viagem com recálculo de reservas | Agente | **Multi-classe** |
| F8 | Solicitar cotação | Cliente | **Regras** |
| F9 | Analisar, enviar, aprovar e recusar cotação | Agente | **Multi-classe** |
| F10 | Converter cotação aprovada em viagem | Agente | **Multi-classe** |
| F11 | Criar reserva com N passageiros | Cliente, Agente | **Multi-classe** |
| F12 | Registrar pagamento em 4 formas e confirmar reserva | Cliente, Agente | **Multi-classe** |
| F13 | Cancelar reserva e calcular reembolso | Cliente, Agente | **Multi-classe** |
| F14 | Emitir passagem com dados dos passageiros | Agente | **Multi-classe** |
| F15 | Consultar viagens e reservas (do cliente ou do agente) | Todos | Consulta |
| F16 | Aplicar cupom e calcular preço final | Cliente, Agente | **Regras** |
| F17 | Registrar avaliação de viagem concluída | Cliente | **Regras** |
| F18 | Relatórios de vendas, comissões e ocupação + auditoria de transações | Admin, Agente | **Multi-classe** |

### Exclusividade do CRUD por perfil

O menu de cada perfil é montado em tempo de execução e o serviço valida a permissão a cada operação, via `AutenticacaoService.exigirPermissao()`. Um cliente que digitar `Gerenciar usuários` recebe `OperacaoNaoPermitidaException`.

---

## Autenticação e autorização

- **Perfis:** `ADMINISTRADOR`, `AGENTE`, `CLIENTE` — três conjuntos distintos de permissões.
- **Senhas:** nunca gravadas em texto puro. Usam `SHA-256` com salt aleatório de 16 bytes por usuário (`HashUtil`), formato `salt:hash`. A comparação é feita com `MessageDigest.isEqual`, que é constante no tempo.
- **Autorização:** cada perfil declara suas ações com `EnumSet`; `Usuario.podeExecutar()` é o ponto único de verificação. As exceções `OperacaoNaoPermitidaException` e `LoginInvalidoException` tratam os casos de negação.

---

## Tratamento de exceções

Exceções próprios, todas herdando de `RegraNegocioException`:

| Exceção | Situação real tratada |
|---|---|
| `LoginInvalidoException` | E-mail inexistente, senha incorreta ou usuário inativo |
| `OperacaoNaoPermitidaException` | Perfil sem permissão para a ação |
| `VagaIndisponivelException` | Capacidade da viagem esgotada (carrega solicitadas e disponíveis) |
| `TransicaoEstadoInvalidaException` | Salto inválido na máquina de estados |
| `PagamentoRecusadoException` | Regra específica da forma de pagamento violada |
| `CupomInvalidoException` | Cupom vencido, inativo, abaixo do mínimo ou acima do limite |
| `DocumentoInvalidoException` | Documento insuficiente ou vencido para o destino |
| `RegistroNaoEncontradoException` | Código inexistente em busca |
| `PersistenciaException` | Falha de leitura ou gravação de arquivo CSV |

A camada de console captura `RegraNegocioException` em cada operação e exibe a mensagem sem derrubar o sistema, permitindo continuar a sessão.

---

## Persistência em arquivos

Os dados são gravados em **arquivos CSV** na pasta `dados/`, carregados automaticamente na inicialização.

| Arquivo | Conteúdo |
|---|---|
| `usuarios.csv` | Clientes, agentes e administradores (com discriminador de perfil) |
| `destinos.csv` | Destinos e exigências de documentação |
| `pacotes.csv` | Pacotes turísticos |
| `voos.csv` / `hospedagens.csv` / `atividades.csv` | Componentes dos pacotes |
| `viagens.csv` | Viagens, capacidade e vagas ocupadas |
| `reservas.csv` | Reservas com valores, status e prazos |
| `passageiros.csv` | Passageiros vinculados às reservas |
| `pagamentos.csv` | Pagamentos com discriminador de forma |
| `cupons.csv` | Cupons de desconto |
| `cotacoes.csv` | Cotações |
| `avaliacoes.csv` | Avaliações |
| `transacoes.csv` | Trilha de auditoria das reservas |

**Características da implementação:**

- Delimitador `;` e escape no padrão RFC 4180 — campos com `;`, aspas ou quebras de linha são envolvidos em aspas e duplicados internamente. Um título como `Nordeste; Bahia` sobrevive ao ciclo de gravação e leitura (há teste cobrindo isso).
- Datas em ISO (`2027-01-29`), o que torna os arquivos ordenáveis e legíveis.
- **Gravação atômica:** o conteúdo é escrito em um arquivo `.tmp` e movido com `Files.move(..., ATOMIC_MOVE)`, com fallback para movimentação simples quando o sistema de arquivos não suporta operação atômica. Assim, uma interrupção não deixa o CSV pela metade. A versão anterior é preservada em `.bak`.
- **Polimorfismo na persistência:** as colunas discriminadoras `perfil` (em usuários) e `forma` (em pagamentos) reconstroem a subclasse correta na leitura.
- Relações resolvidas por chave estrangeira (`idDestino`, `codigoViagem`, `codigoReserva`) e religadas após a carga.

---

## Situações de risco

Cinco situações no formato **situação → problema → impacto → mitigação**, todas relacionadas a classes do código.

### 1. Venda simultânea da última vaga

- **Situação:** dois agentes atendem simultaneamente e tentam reservar a última vaga da viagem `V-001`.
- **Problema:** `Viagem.reservarVaga()` verifica a capacidade e incrementa `vagasOcupadas` em dois passos; entre a verificação e a gravação, as duas requisições passam.
- **Impacto:** overbooking — a agência vende mais lugares do que a capacidade do pacote permite.
- **Mitigação:** controle de versão no registro de vagas: a verificação e a ocupação em `reservarVaga()` são feitas dentro do lock de sincronização da instância de `Viagem` (método `synchronized`), e o excedente é rejeitado com `VagaIndisponivelException` antes de qualquer gravação. O contador persistido em `viagens.csv` é reidratado com o valor gravado, nunca recalculado a partir das reservas. O teste `ConcorrenciaVagasTest` dispara 40 threads simultâneas contra uma viagem de 10 vagas e comprova que apenas 10 reservas são aceitas e as demais recebem `VagaIndisponivelException`.
- **Classes:** `Viagem`, `Reserva`, `ViagemService`, `VagaIndisponivelException`.

### 2. Pagamento confirmado e queda de conexão antes da gravação

- **Situação:** o Pix é confirmado pelo banco, mas a conexão cai antes de o sistema gravar a reserva como paga.
- **Problema:** a transação financeira foi concluída, mas o estado local ficou `PENDENTE_PAGAMENTO`.
- **Impacto:** o cliente pagou e não consta como pagante; a reserva expira em 3 dias e a vaga é devolvida, gerando conflito entre o extrato e o sistema.
- **Mitigação:** confirmação em duas fases. `PagamentoPix.processar()` grava `dataPagamento` e o status `APROVADO` antes da mudança de estado da reserva; `Reserva.registrarTransacao()` mantém a trilha de auditoria com responsável e horário. Na próxima inicialização, `ReservaService.expirarReservasPendentes()` só expira reservas sem pagamento aprovado, nunca uma reserva já paga.
- **Classes:** `Pagamento`, `PagamentoPix`, `Reserva`, `ReservaService`, `TransacaoReserva`.

### 3. Passaporte vencido antes do retorno

- **Situação:** um cliente reserva para Lisboa com passaporte válido até dois meses após a data de retorno.
- **Problema:** a validação acontece na criação da reserva, mas a data de retorno pode ser alterada depois por `Viagem.reagendar()`.
- **Impacto:** o passageiro é impedido de embarcar, com custo de hospedagem e passagem já pagos.
- **Mitigação:** a exigência é implementada na regra, não na tela — `ReservaService.validarDocumentos()` recalcula o limite de 6 meses após o retorno a cada nova reserva, e `Viagem.reagendar()` passa por `ViagemService`, que revalida as reservas afetadas. O dado de validade do documento fica em `Passageiro.validadeDocumento`, e não em uma constante do agente.
- **Classes:** `Passageiro`, `Destino`, `ReservaService`, `ViagemService`, `DocumentoInvalidoException`.

### 4. CSV corrompido por interrupção durante a gravação

- **Situação:** o processo é encerrado no meio da escrita de `reservas.csv`.
- **Problema:** o arquivo fica truncado e a próxima inicialização tenta ler registros incompletos.
- **Impacto:** perda do histórico de reservas e indisponibilidade do sistema no momento da apresentação.
- **Mitigação:** gravação atômica — o conteúdo novo vai para `reservas.csv.tmp` e só substitui o original por `Files.move(..., ATOMIC_MOVE)` após a escrita completa, com fallback quando o sistema de arquivos não suporta a operação atômica; a versão anterior fica em `reservas.csv.bak`. Na leitura, `RepositorioCSV.carregar()` trata cada linha isoladamente e o erro aponta o arquivo e o registro problemáticos, em vez de derrubar a carga inteira.
- **Classes:** `Repositorio` (interface), `RepositorioCSV`, `Armazenamento`, `CsvUtil`, `PersistenciaException`.

### 5. Alteração de preço depois da reserva

- **Situação:** a agência reajusta o preço do pacote `Nordeste` de R$ 4.200 para R$ 4.500 depois da reserva já confirmada.
- **Problema:** a reserva guarda uma referência ao pacote, e não o preço praticado.
- **Impacto:** ou o cliente é cobrado retroativamente por um preço que não aceitou, ou a agência deixa de receber a diferença — inconsistência entre o que foi vendido e o que foi cobrado.
- **Mitigação:** o preço é **congelado** no momento da reserva. `Reserva` guarda `valorUnitario`, `valorTotal` e `desconto` como valores próprios, e é sobre esses números que o pagamento e o reembolso são calculados. Alterar `Pacote.precoBase` ou `Viagem.precoBase` não retroage sobre reservas existentes. O cupom usado também fica registrado em `Reserva.cupom`, permitindo auditar o desconto aplicado.
- **Classes:** `Reserva`, `Viagem`, `Pacote`, `CupomDesconto`, `ReservaService`.

---

## Regras de negócio identificadas e **não implementadas**

Regras mapeadas durante o levantamento de requisitos, mas deixadas fora do escopo desta entrega.

| Regra não implementada | Justificativa |
|---|---|
| Parcelamento sem juros mediante antecipação do pagamento | Exige integração com gateway de pagamento e antecipação bancária |
| Resseguro automático quando o seguro cobre a viagem e há cancelamento | Depende de contrato com a seguradora e de sistema de sinistros |
| Programa de fidelidade com pontos por valor gasto e resgate em desconto | Necessita de contabilidade de pontos e regra de expiração |
| Notificação por e-mail e SMS na confirmação, no lembrete de embarque e no cancelamento | Requer fila de mensagens e template de comunicação |
| Integração real com companhia aérea e hotelaria para consulta de disponibilidade em tempo real | Depende de credenciais de API de terceiros e tratamento de indisponibilidade externa |
| Viagem com acompanhante obrigatório em destinos com alerta de segurança | Depende de política comercial por destino ainda não definida |
| Reajuste automático de preço por variação de câmbio em pacotes internacionais | Exige serviço externo de cotação e política de trava de preço |
| Relatório de margem por pacote e por agente com custo operacional | Depende do cadastro de custos fixos, que não faz parte do escopo |

---

## Estrutura do projeto

```
projeto-lp/
├── pom.xml
├── README.md
├── .gitignore
├── docs/
│   ├── diagrama_dominio.puml   diagrama do domínio (avaliado)
│   ├── diagrama_dominio.png
│   ├── diagrama_classes.puml   diagrama completo
│   ├── diagrama_classes.png
│   └── gerar-diagrama.sh
├── dados/                              ← criado e mantido em runtime
├── scripts/
│   └── run.sh
└── src/
    ├── main/java/br/com/turismo/
    │   ├── console/                    App, Console, LeitorData, DadosIniciais
    │   ├── dominio/                    24 classes + 1 interface de domínio
    │   ├── enums/                      8 enums
    │   ├── excecoes/                   10 exceções
    │   ├── persistencia/               Armazenamento, CsvUtil
    │   ├── repositorios/               Repositorio (interface), RepositorioCSV
    │   ├── servicos/                   6 serviços
    │   └── util/                       HashUtil, Formatador
    └── test/java/br/com/turismo/      7 classes de teste, 61 testes
```

---

## Testes automatizados

61 testes JUnit 5 cobrindo as regras de negócio e a persistência.

| Classe de teste | Cobertura | Testes |
|---|---|---|
| `ViagemTest` | Máquina de estados, transições inválidas, controle de vagas | 6 |
| `PagamentoEPoliticaTest` | 4 formas de pagamento, 3 políticas de cancelamento | 10 |
| `ReservaServiceTest` | Regras de reserva, cupom, documentos, alçada, autorização, expiração | 14 |
| `PersistenciaCsvTest` | Gravação, leitura, escape de campos, polimorfismo no CSV | 7 |
| `FluxoCompletoTest` | Fluxo ponta a ponta do sistema | 8 |
| `ConcorrenciaVagasTest` | Vendas simultâneas da última vaga sem overbooking | 3 |
| `RequisitosAtividadeTest` | Conformidade com cada requisito mínimo do enunciado | 13 |

---

## Decisões de modelagem

- **Autorização declarativa em vez de `switch` repetido.** Cada perfil declara suas ações com `EnumSet` e `Usuario.podeExecutar()` é um método concreto único. Isso elimina a repetição do mesmo `switch` em três subclasses e mantém a lista de permissões visível em um único lugar por perfil.
- **Herança e interfaces usadas só onde há contrato de negócio.** `Pagamento` e `Usuario` são classes abstratas porque compartilham estado e comportamento; `PoliticaCancelamento` é interface porque define apenas o contrato de cálculo de reembolso, com três implementações intercambiáveis. `Repositorio<T>` é interface para desacoplar a aplicação da persistência CSV, cuja implementação concreta é `RepositorioCSV<T>`.
- **Preço congelado na reserva.** Guardar valor na reserva em vez de recalcular a partir do pacote protege a consistência entre o preço vendido e o preço cobrado.
- **Regras no serviço, invariantes na entidade.** A entidade garante o que é dela (vaga, transição, documento); o serviço coordena o que envolve várias classes (confirmar viagem exige reserva paga, cancelar viagem expira reservas e libera vagas).
- **CSV com escape RFC 4180 em vez de biblioteca externa.** Mantém o projeto sem dependências de runtime, o que elimina risco de download na apresentação, e ainda assim trata corretamente separadores e aspas dentro dos textos.
