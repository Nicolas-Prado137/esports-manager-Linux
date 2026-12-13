package br.edu.ifba.esports.model;

/**
 * Docente: Cláudio Rodolfo S. de Oliveira
 *
 * @author Nícolas Prado de Oliveira
 * @author Fernanda Oliveira Campos
 * @author Samuel Bernardo Silva
 * @author Fabio Alves dos Santos
 * @author Helder Felipe Farias Silva
 */
public class RegistroHistorico {
    public enum TipoAlteracao {
        ENTRADA_EQUIPE,
        SAIDA_EQUIPE,
        MUDANCA_TITULAR,
        MUDANCA_RESERVA,
        SUBSTITUICAO
    }

    private static long contadorId = 1;

    private long idRegistro;
    private String dataHora;
    private String descricao;
    private TipoAlteracao tipo;
    private String nomeJogador;
    private String nomeEquipe;

    // Referências (ids) usadas para persistir e reconstruir as pilhas de histórico.
    private int idEquipe;
    private int idJogador;
    private int idJogador2; // 0 quando não há segundo jogador (somente em substituições)

    public RegistroHistorico(String dataHora, String descricao, TipoAlteracao tipo, String nomeJogador,
                             String nomeEquipe, int idEquipe, int idJogador, int idJogador2) {
        this.idRegistro = contadorId++;
        this.dataHora = dataHora;
        this.descricao = descricao;
        this.tipo = tipo;
        this.nomeJogador = nomeJogador;
        this.nomeEquipe = nomeEquipe;
        this.idEquipe = idEquipe;
        this.idJogador = idJogador;
        this.idJogador2 = idJogador2;
    }

    public long getIdRegistro() {
        return idRegistro;
    }

    public String getDataHora() {
        return dataHora;
    }

    public String getDescricao() {
        return descricao;
    }

    public TipoAlteracao getTipo() {
        return tipo;
    }

    public String getNomeJogador() {
        return nomeJogador;
    }

    public String getNomeEquipe() {
        return nomeEquipe;
    }

    public int getIdEquipe() {
        return idEquipe;
    }

    public int getIdJogador() {
        return idJogador;
    }

    public int getIdJogador2() {
        return idJogador2;
    }

    @Override
    public String toString() {
        return String.format("[%s] [%s] Equipe: %s | Jogador: %s | Detalhes: %s",
                dataHora, tipo, nomeEquipe != null ? nomeEquipe : "Sem Equipe", nomeJogador, descricao);
    }
}
