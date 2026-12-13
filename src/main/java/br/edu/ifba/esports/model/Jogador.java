package br.edu.ifba.esports.model;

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
public class Jogador {
    private int id;
    private String nome;
    private String nickname;
    private String posicao;
    private boolean titular;
    private Equipe equipeAtual;
    private Estatistica estatistica;
    private PilhaEncadeada<RegistroHistorico> historicoPessoal;

    public Jogador(int id, String nome, String nickname, String posicao) {
        this.id = id;
        this.nome = nome;
        this.nickname = nickname;
        this.posicao = posicao;
        this.titular = false;
        this.equipeAtual = null;
        this.estatistica = new Estatistica();
        this.historicoPessoal = new PilhaEncadeada<>();
    }

    public int getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getNickname() {
        return nickname;
    }

    public String getPosicao() {
        return posicao;
    }

    public boolean isTitular() {
        return titular;
    }

    public void setTitular(boolean titular) {
        this.titular = titular;
    }

    public Equipe getEquipeAtual() {
        return equipeAtual;
    }

    public void setEquipeAtual(Equipe equipeAtual) {
        this.equipeAtual = equipeAtual;
    }

    public Estatistica getEstatistica() {
        return estatistica;
    }

    public PilhaEncadeada<RegistroHistorico> getHistoricoPessoal() {
        return historicoPessoal;
    }

    public void adicionarHistorico(RegistroHistorico registro) {
        this.historicoPessoal.push(registro);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Jogador outro = (Jogador) obj;
        return this.id == outro.id;
    }

    @Override
    public String toString() {
        String status = (equipeAtual == null) ? "Sem Equipe" : (titular ? "Titular (" + equipeAtual.getTag() + ")" : "Reserva (" + equipeAtual.getTag() + ")");
        return String.format("ID: %d | Nome: %s '%s' | Posição: %s | Status: %s | Estatísticas: [%s]",
                id, nome, nickname, posicao, status, estatistica.toString());
    }
}
