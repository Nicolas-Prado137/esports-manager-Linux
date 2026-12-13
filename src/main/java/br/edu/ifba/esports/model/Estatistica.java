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
public class Estatistica {
    private int partidasDisputadas;
    private int abates;
    private int assistencias;
    private int mvps;

    public Estatistica() {
        this.partidasDisputadas = 0;
        this.abates = 0;
        this.assistencias = 0;
        this.mvps = 0;
    }

    public void registrarPartida(int abates, int assistencias, boolean foiMvp) {
        this.partidasDisputadas++;
        this.abates += abates;
        this.assistencias += assistencias;
        if (foiMvp) {
            this.mvps++;
        }
    }

    /** Restaura valores acumulados (usado pela camada de dados ao carregar do disco). */
    public void restaurar(int partidasDisputadas, int abates, int assistencias, int mvps) {
        this.partidasDisputadas = partidasDisputadas;
        this.abates = abates;
        this.assistencias = assistencias;
        this.mvps = mvps;
    }

    public double getPontuacaoTotal() {
        return (abates * 2.0) + (assistencias * 1.0) + (mvps * 5.0);
    }

    public int getPartidasDisputadas() {
        return partidasDisputadas;
    }

    public int getAbates() {
        return abates;
    }

    public int getAssistencias() {
        return assistencias;
    }

    public int getMvps() {
        return mvps;
    }

    @Override
    public String toString() {
        return String.format("Partidas: %d | Abates: %d | Assistências: %d | MVPs: %d | Score: %.1f",
                partidasDisputadas, abates, assistencias, mvps, getPontuacaoTotal());
    }
}
