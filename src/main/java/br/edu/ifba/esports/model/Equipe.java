package br.edu.ifba.esports.model;

import br.edu.ifba.esports.datastructures.FilaEncadeada;
import br.edu.ifba.esports.datastructures.ListaEncadeada;
import br.edu.ifba.esports.datastructures.PilhaEncadeada;

/**
 * Docente: Cláudio Rodolfo S. de Oliveira
 *
 * @author Nícolas Prado de Oliveira
 * @author Fernanda Oliveira Campos
 * @author Samuel Bernardo Silva
 * @author Fabio Alves dos Santos
 * @author Helder Felipe Farias Silva
 */
public class Equipe {
    private int id;
    private String nome;
    private String tag;
    private int maxJogadores;

    private ListaEncadeada<Jogador> jogadores;
    private FilaEncadeada<Jogador> filaReservas;
    private PilhaEncadeada<RegistroHistorico> historicoEquipe;

    public Equipe(int id, String nome, String tag, int maxJogadores) {
        this.id = id;
        this.nome = nome;
        this.tag = tag;
        this.maxJogadores = maxJogadores;
        this.jogadores = new ListaEncadeada<>();
        this.filaReservas = new FilaEncadeada<>();
        this.historicoEquipe = new PilhaEncadeada<>();
    }

    public int getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getTag() {
        return tag;
    }

    public int getMaxJogadores() {
        return maxJogadores;
    }

    public ListaEncadeada<Jogador> getJogadores() {
        return jogadores;
    }

    public FilaEncadeada<Jogador> getFilaReservas() {
        return filaReservas;
    }

    public PilhaEncadeada<RegistroHistorico> getHistoricoEquipe() {
        return historicoEquipe;
    }

    public void registrarHistorico(RegistroHistorico registro) {
        this.historicoEquipe.push(registro);
    }

    public boolean estaCheia() {
        return jogadores.getTamanho() >= maxJogadores;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Equipe outra = (Equipe) obj;
        return this.id == outra.id;
    }

    @Override
    public String toString() {
        return String.format("ID: %d | Nome: %s [%s] | Vagas: %d/%d",
                id, nome, tag, jogadores.getTamanho(), maxJogadores);
    }
}
