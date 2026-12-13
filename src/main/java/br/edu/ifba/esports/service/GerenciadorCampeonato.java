package br.edu.ifba.esports.service;

import br.edu.ifba.esports.datastructures.FilaEncadeada;
import br.edu.ifba.esports.datastructures.ListaEncadeada;
import br.edu.ifba.esports.datastructures.No;
import br.edu.ifba.esports.datastructures.PilhaEncadeada;
import br.edu.ifba.esports.model.Equipe;
import br.edu.ifba.esports.model.Estatistica;
import br.edu.ifba.esports.model.Jogador;
import br.edu.ifba.esports.model.RegistroHistorico;
import br.edu.ifba.esports.repository.RepositorioDados;
import br.edu.ifba.esports.repository.RepositorioException;

/**
 * CAMADA DE REGRAS DE NEGÓCIO.
 * Não imprime nada nem conhece a interface gráfica: devolve {@link Resultado} ou vetores
 * que a camada de interface (JavaFX) apresenta ao usuário.
 *
 * Docente: Cláudio Rodolfo S. de Oliveira
 *
 * @author Nícolas Prado de Oliveira
 * @author Fernanda Oliveira Campos
 * @author Samuel Bernardo Silva
 * @author Fabio Alves dos Santos
 * @author Helder Felipe Farias Silva
 */
public class GerenciadorCampeonato {
    public static final int CRITERIO_PONTUACAO = 1;
    public static final int CRITERIO_ABATES = 2;
    public static final int CRITERIO_ASSISTENCIAS = 3;
    public static final int CRITERIO_MVPS = 4;
    public static final int CRITERIO_PARTIDAS = 5;

    private final ListaEncadeada<Equipe> equipes;
    private final ListaEncadeada<Jogador> jogadores;
    private final PilhaEncadeada<RegistroHistorico> historicoGlobal;
    private final RepositorioDados repositorio;
    private String avisoCarga = null;

    public GerenciadorCampeonato(RepositorioDados repositorio) {
        this.repositorio = repositorio;
        this.equipes = new ListaEncadeada<>();
        this.jogadores = new ListaEncadeada<>();
        this.historicoGlobal = new PilhaEncadeada<>();
        try {
            repositorio.carregar(equipes, jogadores, historicoGlobal);
        } catch (RepositorioException e) {
            avisoCarga = "Falha ao carregar dados salvos: " + e.getMessage();
        }
    }

    /** Mensagem de falha ocorrida na carga inicial dos dados (null se tudo correu bem). */
    public String getAvisoCarga() {
        return avisoCarga;
    }

    // ================================================================ CADASTROS

    public Resultado cadastrarEquipe(int id, String nome, String tag, int maxJogadores) {
        nome = limpar(nome);
        tag = limpar(tag);
        if (id <= 0) return Resultado.erro("O ID da equipe deve ser um número positivo.");
        if (nome.isEmpty()) return Resultado.erro("Informe o nome da equipe.");
        if (tag.isEmpty()) return Resultado.erro("Informe a TAG da equipe.");
        if (maxJogadores < 1) return Resultado.erro("O limite de jogadores deve ser de pelo menos 1.");
        if (buscarEquipePorId(id) != null) return Resultado.erro("Já existe uma equipe cadastrada com o ID " + id + ".");

        equipes.adicionar(new Equipe(id, nome, tag, maxJogadores));
        return finalizar("Equipe '" + nome + "' [" + tag + "] cadastrada com sucesso!");
    }

    public Resultado cadastrarJogador(int id, String nome, String nickname, String posicao) {
        nome = limpar(nome);
        nickname = limpar(nickname);
        posicao = limpar(posicao);
        if (id <= 0) return Resultado.erro("O ID do jogador deve ser um número positivo.");
        if (nome.isEmpty()) return Resultado.erro("Informe o nome do jogador.");
        if (nickname.isEmpty()) return Resultado.erro("Informe o nickname do jogador.");
        if (posicao.isEmpty()) return Resultado.erro("Informe a posição do jogador.");
        if (buscarJogadorPorId(id) != null) return Resultado.erro("Já existe um jogador cadastrado com o ID " + id + ".");

        jogadores.adicionar(new Jogador(id, nome, nickname, posicao));
        return finalizar("Jogador '" + nome + "' ('" + nickname + "') cadastrado com sucesso!");
    }

    // ================================================================ ESCALAÇÃO

    public Resultado adicionarJogadorEquipe(int idJogador, int idEquipe, boolean comoTitular) {
        Jogador jogador = buscarJogadorPorId(idJogador);
        if (jogador == null) return Resultado.erro("Jogador ID " + idJogador + " não encontrado.");
        if (jogador.getEquipeAtual() != null) {
            return Resultado.erro("O jogador " + jogador.getNome() + " já pertence à equipe "
                    + jogador.getEquipeAtual().getNome() + ".");
        }
        Equipe equipe = buscarEquipePorId(idEquipe);
        if (equipe == null) return Resultado.erro("Equipe ID " + idEquipe + " não encontrada.");
        if (equipe.estaCheia()) {
            return Resultado.erro("A equipe " + equipe.getNome() + " atingiu o limite máximo de "
                    + equipe.getMaxJogadores() + " jogadores.");
        }

        jogador.setEquipeAtual(equipe);
        jogador.setTitular(comoTitular);
        equipe.getJogadores().adicionar(jogador);
        if (!comoTitular) {
            equipe.getFilaReservas().enfileirar(jogador);
        }

        registrar(equipe, jogador, null,
                "Jogador adicionado como " + (comoTitular ? "TITULAR" : "RESERVA"),
                RegistroHistorico.TipoAlteracao.ENTRADA_EQUIPE);

        return finalizar("Jogador " + jogador.getNickname() + " adicionado à equipe " + equipe.getNome() + ".");
    }

    public Resultado removerJogadorEquipe(int idJogador) {
        Jogador jogador = buscarJogadorPorId(idJogador);
        if (jogador == null || jogador.getEquipeAtual() == null) {
            return Resultado.erro("Jogador não encontrado ou não está em nenhuma equipe.");
        }

        Equipe equipe = jogador.getEquipeAtual();
        equipe.getJogadores().remover(jogador);
        if (!jogador.isTitular()) {
            equipe.getFilaReservas().removerEspecifico(jogador);
        }
        jogador.setEquipeAtual(null);
        jogador.setTitular(false);

        registrar(equipe, jogador, null, "Jogador removido da equipe",
                RegistroHistorico.TipoAlteracao.SAIDA_EQUIPE);

        return finalizar("Jogador " + jogador.getNickname() + " removido da equipe " + equipe.getNome() + ".");
    }

    public Resultado alterarStatusJogador(int idJogador, boolean novoStatusTitular) {
        Jogador jogador = buscarJogadorPorId(idJogador);
        if (jogador == null || jogador.getEquipeAtual() == null) {
            return Resultado.erro("Jogador não encontrado ou não associado a uma equipe.");
        }
        if (jogador.isTitular() == novoStatusTitular) {
            return Resultado.erro("O jogador já possui o status " + (novoStatusTitular ? "TITULAR" : "RESERVA") + ".");
        }

        Equipe equipe = jogador.getEquipeAtual();
        jogador.setTitular(novoStatusTitular);
        if (novoStatusTitular) {
            equipe.getFilaReservas().removerEspecifico(jogador);
        } else {
            equipe.getFilaReservas().enfileirar(jogador);
        }

        registrar(equipe, jogador, null,
                "Status alterado para " + (novoStatusTitular ? "TITULAR" : "RESERVA"),
                novoStatusTitular ? RegistroHistorico.TipoAlteracao.MUDANCA_TITULAR
                                  : RegistroHistorico.TipoAlteracao.MUDANCA_RESERVA);

        return finalizar("Status do jogador " + jogador.getNickname() + " alterado para "
                + (novoStatusTitular ? "TITULAR" : "RESERVA") + ".");
    }

    /** Substitui um titular pelo primeiro jogador da fila de reservas (FIFO). */
    public Resultado realizarSubstituicao(int idTitularSaindo, int idEquipe) {
        Equipe equipe = buscarEquipePorId(idEquipe);
        if (equipe == null) return Resultado.erro("Equipe não encontrada.");

        Jogador titularSaindo = buscarJogadorPorId(idTitularSaindo);
        if (titularSaindo == null || titularSaindo.getEquipeAtual() != equipe || !titularSaindo.isTitular()) {
            return Resultado.erro("O jogador informado não é um titular válido desta equipe.");
        }

        Jogador reservaEntrando = equipe.getFilaReservas().desenfileirar();
        if (reservaEntrando == null) {
            return Resultado.erro("Não há jogadores reservas na fila de espera para substituição.");
        }

        titularSaindo.setTitular(false);
        equipe.getFilaReservas().enfileirar(titularSaindo);
        reservaEntrando.setTitular(true);

        registrar(equipe, titularSaindo, reservaEntrando,
                "Substituição: Saiu " + titularSaindo.getNickname() + " (Titular), Entrou "
                        + reservaEntrando.getNickname() + " (Reserva da Fila)",
                RegistroHistorico.TipoAlteracao.SUBSTITUICAO);

        return finalizar("Substituição realizada! Saiu " + titularSaindo.getNickname()
                + " e entrou " + reservaEntrando.getNickname() + ".");
    }

    public Resultado registrarEstatisticaJogador(int idJogador, int abates, int assistencias, boolean foiMvp) {
        Jogador jogador = buscarJogadorPorId(idJogador);
        if (jogador == null) return Resultado.erro("Jogador não encontrado.");
        if (abates < 0 || assistencias < 0) {
            return Resultado.erro("Abates e assistências não podem ser negativos.");
        }

        jogador.getEstatistica().registrarPartida(abates, assistencias, foiMvp);
        return finalizar("Estatísticas atualizadas para " + jogador.getNickname() + "!");
    }

    // ================================================================ CONSULTAS

    public Equipe buscarEquipePorId(int id) {
        No<Equipe> atual = equipes.getPrimeiroNo();
        while (atual != null) {
            if (atual.getDado().getId() == id) return atual.getDado();
            atual = atual.getProximo();
        }
        return null;
    }

    public Jogador buscarJogadorPorId(int id) {
        No<Jogador> atual = jogadores.getPrimeiroNo();
        while (atual != null) {
            if (atual.getDado().getId() == id) return atual.getDado();
            atual = atual.getProximo();
        }
        return null;
    }

    public Equipe[] listarEquipes() {
        Equipe[] vet = new Equipe[equipes.getTamanho()];
        No<Equipe> atual = equipes.getPrimeiroNo();
        int i = 0;
        while (atual != null) {
            vet[i++] = atual.getDado();
            atual = atual.getProximo();
        }
        return vet;
    }

    public Jogador[] listarJogadores() {
        return paraVetor(jogadores);
    }

    public Jogador[] jogadoresDaEquipe(int idEquipe) {
        Equipe equipe = buscarEquipePorId(idEquipe);
        if (equipe == null) return new Jogador[0];
        return paraVetor(equipe.getJogadores());
    }

    /** Jogadores reservas da equipe, na ordem da fila (o primeiro será o próximo a entrar). */
    public Jogador[] filaReservasDaEquipe(int idEquipe) {
        Equipe equipe = buscarEquipePorId(idEquipe);
        if (equipe == null) return new Jogador[0];
        FilaEncadeada<Jogador> fila = equipe.getFilaReservas();
        Jogador[] vet = new Jogador[fila.getTamanho()];
        No<Jogador> atual = fila.getInicioNo();
        int i = 0;
        while (atual != null) {
            vet[i++] = atual.getDado();
            atual = atual.getProximo();
        }
        return vet;
    }

    /** Pesquisa por trecho do nome ou nickname (sem diferenciar maiúsculas); termo vazio devolve todos. */
    public Jogador[] pesquisarJogador(String termo) {
        String t = (termo == null) ? "" : termo.trim().toLowerCase();
        if (t.isEmpty()) return listarJogadores();

        int qtd = 0;
        No<Jogador> atual = jogadores.getPrimeiroNo();
        while (atual != null) {
            if (corresponde(atual.getDado(), t)) qtd++;
            atual = atual.getProximo();
        }

        Jogador[] vet = new Jogador[qtd];
        atual = jogadores.getPrimeiroNo();
        int i = 0;
        while (atual != null) {
            if (corresponde(atual.getDado(), t)) vet[i++] = atual.getDado();
            atual = atual.getProximo();
        }
        return vet;
    }

    private boolean corresponde(Jogador j, String termoMinusculo) {
        return j.getNome().toLowerCase().contains(termoMinusculo)
                || j.getNickname().toLowerCase().contains(termoMinusculo);
    }

    // ================================================================ ORDENAÇÃO (MergeSort)

    public static String nomeCriterio(int criterio) {
        return switch (criterio) {
            case CRITERIO_ABATES -> "Abates (Kills/Gols)";
            case CRITERIO_ASSISTENCIAS -> "Assistências";
            case CRITERIO_MVPS -> "MVPs";
            case CRITERIO_PARTIDAS -> "Partidas Disputadas";
            default -> "Pontuação Total";
        };
    }

    /** Ranking decrescente de todos os jogadores pelo critério escolhido (MergeSort estável). */
    public Jogador[] ranking(int criterio) {
        Jogador[] vet = paraVetor(jogadores);
        if (vet.length > 1) {
            mergeSort(vet, 0, vet.length - 1, criterio);
        }
        return vet;
    }

    private void mergeSort(Jogador[] arr, int esq, int dir, int criterio) {
        if (esq < dir) {
            int meio = (esq + dir) / 2;
            mergeSort(arr, esq, meio, criterio);
            mergeSort(arr, meio + 1, dir, criterio);
            intercalar(arr, esq, meio, dir, criterio);
        }
    }

    private void intercalar(Jogador[] arr, int esq, int meio, int dir, int criterio) {
        int n1 = meio - esq + 1;
        int n2 = dir - meio;

        Jogador[] esquerda = new Jogador[n1];
        Jogador[] direita = new Jogador[n2];
        for (int a = 0; a < n1; a++) esquerda[a] = arr[esq + a];
        for (int b = 0; b < n2; b++) direita[b] = arr[meio + 1 + b];

        int i = 0, j = 0, k = esq;
        while (i < n1 && j < n2) {
            if (comparar(esquerda[i], direita[j], criterio) >= 0) {
                arr[k++] = esquerda[i++];
            } else {
                arr[k++] = direita[j++];
            }
        }
        while (i < n1) arr[k++] = esquerda[i++];
        while (j < n2) arr[k++] = direita[j++];
    }

    private int comparar(Jogador j1, Jogador j2, int criterio) {
        Estatistica e1 = j1.getEstatistica();
        Estatistica e2 = j2.getEstatistica();
        return switch (criterio) {
            case CRITERIO_ABATES -> Integer.compare(e1.getAbates(), e2.getAbates());
            case CRITERIO_ASSISTENCIAS -> Integer.compare(e1.getAssistencias(), e2.getAssistencias());
            case CRITERIO_MVPS -> Integer.compare(e1.getMvps(), e2.getMvps());
            case CRITERIO_PARTIDAS -> Integer.compare(e1.getPartidasDisputadas(), e2.getPartidasDisputadas());
            default -> Double.compare(e1.getPontuacaoTotal(), e2.getPontuacaoTotal());
        };
    }

    // ================================================================ HISTÓRICO (Pilhas)

    /** Mais recente primeiro. */
    public RegistroHistorico[] historicoJogador(int idJogador) {
        Jogador j = buscarJogadorPorId(idJogador);
        if (j == null) return new RegistroHistorico[0];
        return pilhaParaVetor(j.getHistoricoPessoal());
    }

    /** Mais recente primeiro. */
    public RegistroHistorico[] historicoEquipe(int idEquipe) {
        Equipe e = buscarEquipePorId(idEquipe);
        if (e == null) return new RegistroHistorico[0];
        return pilhaParaVetor(e.getHistoricoEquipe());
    }

    /** Mais recente primeiro. */
    public RegistroHistorico[] historicoGlobal() {
        return pilhaParaVetor(historicoGlobal);
    }

    // ================================================================ DADOS DE EXEMPLO

    /** Cadastra um conjunto de dados de demonstração (ignora o que já existir com o mesmo ID). */
    public Resultado carregarDadosDeExemplo() {
        cadastrarEquipe(1, "Loud Esports", "LOUD", 3);
        cadastrarEquipe(2, "Furia Esports", "FUR", 3);

        cadastrarJogador(101, "Erick Santos", "aspas", "Duelista");
        cadastrarJogador(102, "Felipe Andrade", "Less", "Controlador");
        cadastrarJogador(103, "Matias Delipetro", "Saadhak", "Iniciador");
        cadastrarJogador(104, "Gabriel Seta", "qck", "Sentinela");
        cadastrarJogador(105, "Kassyo Santos", "cauanzin", "Iniciador");

        adicionarJogadorEquipe(101, 1, true);
        adicionarJogadorEquipe(102, 1, true);
        adicionarJogadorEquipe(103, 1, false);
        adicionarJogadorEquipe(104, 2, true);
        adicionarJogadorEquipe(105, 2, false);

        registrarEstatisticaJogador(101, 25, 5, true);
        registrarEstatisticaJogador(102, 18, 12, false);
        registrarEstatisticaJogador(103, 10, 20, false);
        registrarEstatisticaJogador(104, 30, 2, true);
        return finalizar("Dados de exemplo carregados.");
    }

    // ================================================================ INTERNOS

    private void registrar(Equipe equipe, Jogador principal, Jogador secundario,
                           String descricao, RegistroHistorico.TipoAlteracao tipo) {
        String nomeJogador = (secundario == null)
                ? principal.getNickname()
                : principal.getNickname() + " / " + secundario.getNickname();

        RegistroHistorico registro = new RegistroHistorico(
                obterDataHoraAtual(), descricao, tipo, nomeJogador, equipe.getNome(),
                equipe.getId(), principal.getId(), secundario == null ? 0 : secundario.getId());

        equipe.registrarHistorico(registro);
        principal.adicionarHistorico(registro);
        if (secundario != null) secundario.adicionarHistorico(registro);
        historicoGlobal.push(registro);
    }

    /** Persiste o estado e devolve a mensagem de sucesso (com aviso, se a gravação falhar). */
    private Resultado finalizar(String mensagem) {
        try {
            repositorio.salvar(equipes, jogadores, historicoGlobal);
            return Resultado.ok(mensagem);
        } catch (RepositorioException e) {
            return Resultado.ok(mensagem + "\n(Aviso: falha ao salvar em disco: " + e.getMessage() + ")");
        }
    }

    private Jogador[] paraVetor(ListaEncadeada<Jogador> lista) {
        Jogador[] vet = new Jogador[lista.getTamanho()];
        No<Jogador> atual = lista.getPrimeiroNo();
        int i = 0;
        while (atual != null) {
            vet[i++] = atual.getDado();
            atual = atual.getProximo();
        }
        return vet;
    }

    private RegistroHistorico[] pilhaParaVetor(PilhaEncadeada<RegistroHistorico> pilha) {
        RegistroHistorico[] vet = new RegistroHistorico[pilha.getTamanho()];
        No<RegistroHistorico> atual = pilha.getTopoNo();
        int i = 0;
        while (atual != null) {
            vet[i++] = atual.getDado();
            atual = atual.getProximo();
        }
        return vet;
    }

    private String limpar(String texto) {
        if (texto == null) return "";
        return texto.trim().replace(";", ",");
    }

    private String obterDataHoraAtual() {
        java.time.LocalDateTime agora = java.time.LocalDateTime.now();
        java.time.format.DateTimeFormatter fmt = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
        return agora.format(fmt);
    }
}
