package br.edu.ifba.esports.repository;

import br.edu.ifba.esports.datastructures.ListaEncadeada;
import br.edu.ifba.esports.datastructures.No;
import br.edu.ifba.esports.datastructures.PilhaEncadeada;
import br.edu.ifba.esports.model.Equipe;
import br.edu.ifba.esports.model.Jogador;
import br.edu.ifba.esports.model.RegistroHistorico;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Persistência em arquivos de texto (CSV com separador ';') dentro da pasta de dados.
 *
 * Arquivos:
 *  - equipes.csv   : id;nome;tag;maxJogadores
 *  - jogadores.csv : id;nome;nickname;posicao;idEquipe;titular;partidas;abates;assistencias;mvps
 *  - reservas.csv  : idEquipe;idJogador   (ordem das linhas = ordem da fila de reservas)
 *  - historico.csv : dataHora;tipo;nomeJogador;nomeEquipe;descricao;idEquipe;idJogador;idJogador2
 *                    (ordem cronológica: do mais antigo para o mais recente)
 *
 * Não utiliza Java Collections: apenas as estruturas encadeadas do projeto e vetores.
 *
 * Docente: Cláudio Rodolfo S. de Oliveira
 *
 * @author Nícolas Prado de Oliveira
 * @author Fernanda Oliveira Campos
 * @author Samuel Bernardo Silva
 * @author Fabio Alves dos Santos
 * @author Helder Felipe Farias Silva
 */
public class RepositorioArquivo implements RepositorioDados {
    private static final String SEP = ";";

    private final Path pasta;

    public RepositorioArquivo(Path pasta) {
        this.pasta = pasta;
    }

    // ------------------------------------------------------------------ SALVAR

    @Override
    public void salvar(ListaEncadeada<Equipe> equipes,
                       ListaEncadeada<Jogador> jogadores,
                       PilhaEncadeada<RegistroHistorico> historicoGlobal) {
        try {
            Files.createDirectories(pasta);
            salvarEquipes(equipes);
            salvarJogadores(jogadores);
            salvarReservas(equipes);
            salvarHistorico(historicoGlobal);
        } catch (IOException e) {
            throw new RepositorioException("não foi possível gravar na pasta '" + pasta + "'", e);
        }
    }

    private void salvarEquipes(ListaEncadeada<Equipe> equipes) throws IOException {
        try (BufferedWriter w = Files.newBufferedWriter(pasta.resolve("equipes.csv"), StandardCharsets.UTF_8)) {
            No<Equipe> no = equipes.getPrimeiroNo();
            while (no != null) {
                Equipe e = no.getDado();
                w.write(e.getId() + SEP + campo(e.getNome()) + SEP + campo(e.getTag()) + SEP + e.getMaxJogadores());
                w.newLine();
                no = no.getProximo();
            }
        }
    }

    private void salvarJogadores(ListaEncadeada<Jogador> jogadores) throws IOException {
        try (BufferedWriter w = Files.newBufferedWriter(pasta.resolve("jogadores.csv"), StandardCharsets.UTF_8)) {
            No<Jogador> no = jogadores.getPrimeiroNo();
            while (no != null) {
                Jogador j = no.getDado();
                int idEquipe = (j.getEquipeAtual() == null) ? 0 : j.getEquipeAtual().getId();
                w.write(j.getId() + SEP + campo(j.getNome()) + SEP + campo(j.getNickname()) + SEP
                        + campo(j.getPosicao()) + SEP + idEquipe + SEP + j.isTitular() + SEP
                        + j.getEstatistica().getPartidasDisputadas() + SEP
                        + j.getEstatistica().getAbates() + SEP
                        + j.getEstatistica().getAssistencias() + SEP
                        + j.getEstatistica().getMvps());
                w.newLine();
                no = no.getProximo();
            }
        }
    }

    private void salvarReservas(ListaEncadeada<Equipe> equipes) throws IOException {
        try (BufferedWriter w = Files.newBufferedWriter(pasta.resolve("reservas.csv"), StandardCharsets.UTF_8)) {
            No<Equipe> noEquipe = equipes.getPrimeiroNo();
            while (noEquipe != null) {
                Equipe e = noEquipe.getDado();
                No<Jogador> noJ = e.getFilaReservas().getInicioNo();
                while (noJ != null) {
                    w.write(e.getId() + SEP + noJ.getDado().getId());
                    w.newLine();
                    noJ = noJ.getProximo();
                }
                noEquipe = noEquipe.getProximo();
            }
        }
    }

    private void salvarHistorico(PilhaEncadeada<RegistroHistorico> historicoGlobal) throws IOException {
        // A pilha é percorrida do topo (mais recente) para a base; gravamos de trás para frente
        // para que o arquivo fique em ordem cronológica e possa ser reempilhado na mesma ordem.
        int n = historicoGlobal.getTamanho();
        RegistroHistorico[] vet = new RegistroHistorico[n];
        No<RegistroHistorico> no = historicoGlobal.getTopoNo();
        int i = 0;
        while (no != null) {
            vet[i++] = no.getDado();
            no = no.getProximo();
        }

        try (BufferedWriter w = Files.newBufferedWriter(pasta.resolve("historico.csv"), StandardCharsets.UTF_8)) {
            for (int k = n - 1; k >= 0; k--) {
                RegistroHistorico r = vet[k];
                w.write(campo(r.getDataHora()) + SEP + r.getTipo().name() + SEP + campo(r.getNomeJogador()) + SEP
                        + campo(r.getNomeEquipe()) + SEP + campo(r.getDescricao()) + SEP
                        + r.getIdEquipe() + SEP + r.getIdJogador() + SEP + r.getIdJogador2());
                w.newLine();
            }
        }
    }

    // ------------------------------------------------------------------ CARREGAR

    @Override
    public void carregar(ListaEncadeada<Equipe> equipes,
                         ListaEncadeada<Jogador> jogadores,
                         PilhaEncadeada<RegistroHistorico> historicoGlobal) {
        try {
            carregarEquipes(equipes);
            carregarJogadores(equipes, jogadores);
            carregarReservas(equipes, jogadores);
            carregarHistorico(equipes, jogadores, historicoGlobal);
        } catch (IOException e) {
            throw new RepositorioException("não foi possível ler a pasta '" + pasta + "'", e);
        }
    }

    private void carregarEquipes(ListaEncadeada<Equipe> equipes) throws IOException {
        Path arq = pasta.resolve("equipes.csv");
        if (!Files.exists(arq)) return;
        try (BufferedReader r = Files.newBufferedReader(arq, StandardCharsets.UTF_8)) {
            String linha;
            while ((linha = r.readLine()) != null) {
                if (linha.isBlank()) continue;
                String[] c = linha.split(SEP, -1);
                try {
                    equipes.adicionar(new Equipe(Integer.parseInt(c[0]), c[1], c[2], Integer.parseInt(c[3])));
                } catch (RuntimeException ex) {
                    // linha corrompida: ignorada
                }
            }
        }
    }

    private void carregarJogadores(ListaEncadeada<Equipe> equipes, ListaEncadeada<Jogador> jogadores) throws IOException {
        Path arq = pasta.resolve("jogadores.csv");
        if (!Files.exists(arq)) return;
        try (BufferedReader r = Files.newBufferedReader(arq, StandardCharsets.UTF_8)) {
            String linha;
            while ((linha = r.readLine()) != null) {
                if (linha.isBlank()) continue;
                String[] c = linha.split(SEP, -1);
                try {
                    Jogador j = new Jogador(Integer.parseInt(c[0]), c[1], c[2], c[3]);
                    j.getEstatistica().restaurar(Integer.parseInt(c[6]), Integer.parseInt(c[7]),
                            Integer.parseInt(c[8]), Integer.parseInt(c[9]));
                    Equipe equipe = buscarEquipe(equipes, Integer.parseInt(c[4]));
                    if (equipe != null) {
                        j.setEquipeAtual(equipe);
                        j.setTitular(Boolean.parseBoolean(c[5]));
                        equipe.getJogadores().adicionar(j);
                    }
                    jogadores.adicionar(j);
                } catch (RuntimeException ex) {
                    // linha corrompida: ignorada
                }
            }
        }
    }

    private void carregarReservas(ListaEncadeada<Equipe> equipes, ListaEncadeada<Jogador> jogadores) throws IOException {
        Path arq = pasta.resolve("reservas.csv");
        if (!Files.exists(arq)) return;
        try (BufferedReader r = Files.newBufferedReader(arq, StandardCharsets.UTF_8)) {
            String linha;
            while ((linha = r.readLine()) != null) {
                if (linha.isBlank()) continue;
                String[] c = linha.split(SEP, -1);
                try {
                    Equipe e = buscarEquipe(equipes, Integer.parseInt(c[0]));
                    Jogador j = buscarJogador(jogadores, Integer.parseInt(c[1]));
                    if (e != null && j != null && j.getEquipeAtual() == e && !j.isTitular()) {
                        e.getFilaReservas().enfileirar(j);
                    }
                } catch (RuntimeException ex) {
                    // linha corrompida: ignorada
                }
            }
        }
    }

    private void carregarHistorico(ListaEncadeada<Equipe> equipes, ListaEncadeada<Jogador> jogadores,
                                   PilhaEncadeada<RegistroHistorico> historicoGlobal) throws IOException {
        Path arq = pasta.resolve("historico.csv");
        if (!Files.exists(arq)) return;
        try (BufferedReader r = Files.newBufferedReader(arq, StandardCharsets.UTF_8)) {
            String linha;
            while ((linha = r.readLine()) != null) {
                if (linha.isBlank()) continue;
                String[] c = linha.split(SEP, -1);
                try {
                    RegistroHistorico reg = new RegistroHistorico(c[0],
                            c[4], RegistroHistorico.TipoAlteracao.valueOf(c[1]), c[2], c[3],
                            Integer.parseInt(c[5]), Integer.parseInt(c[6]), Integer.parseInt(c[7]));

                    historicoGlobal.push(reg);

                    Equipe e = buscarEquipe(equipes, reg.getIdEquipe());
                    if (e != null) e.registrarHistorico(reg);

                    Jogador j1 = buscarJogador(jogadores, reg.getIdJogador());
                    if (j1 != null) j1.adicionarHistorico(reg);

                    if (reg.getIdJogador2() != 0) {
                        Jogador j2 = buscarJogador(jogadores, reg.getIdJogador2());
                        if (j2 != null) j2.adicionarHistorico(reg);
                    }
                } catch (RuntimeException ex) {
                    // linha corrompida: ignorada
                }
            }
        }
    }

    // ------------------------------------------------------------------ AUXILIARES

    private Equipe buscarEquipe(ListaEncadeada<Equipe> equipes, int id) {
        No<Equipe> no = equipes.getPrimeiroNo();
        while (no != null) {
            if (no.getDado().getId() == id) return no.getDado();
            no = no.getProximo();
        }
        return null;
    }

    private Jogador buscarJogador(ListaEncadeada<Jogador> jogadores, int id) {
        No<Jogador> no = jogadores.getPrimeiroNo();
        while (no != null) {
            if (no.getDado().getId() == id) return no.getDado();
            no = no.getProximo();
        }
        return null;
    }

    /** Remove caracteres que quebrariam o formato do arquivo. */
    private String campo(String valor) {
        if (valor == null) return "";
        return valor.replace(SEP, ",").replace("\r", " ").replace("\n", " ");
    }
}
