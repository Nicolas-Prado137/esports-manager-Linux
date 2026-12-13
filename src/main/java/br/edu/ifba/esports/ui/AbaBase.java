package br.edu.ifba.esports.ui;

import br.edu.ifba.esports.service.GerenciadorCampeonato;
import javafx.geometry.Insets;
import javafx.scene.control.Tab;

/**
 * Base das abas: recebe o serviço (regras de negócio) e um callback para atualizar todas as telas.
 *
 * Docente: Cláudio Rodolfo S. de Oliveira
 *
 * @author Nícolas Prado de Oliveira
 * @author Fernanda Oliveira Campos
 * @author Samuel Bernardo Silva
 * @author Fabio Alves dos Santos
 * @author Helder Felipe Farias Silva
 */
public abstract class AbaBase extends Tab {
    protected final GerenciadorCampeonato sistema;
    protected final Runnable aoAlterar;

    protected AbaBase(String titulo, GerenciadorCampeonato sistema, Runnable aoAlterar) {
        super(titulo);
        this.sistema = sistema;
        this.aoAlterar = aoAlterar;
        setClosable(false);
    }

    protected static Insets margem() {
        return new Insets(14);
    }

    /** Relê os dados do serviço e redesenha a tela. */
    public abstract void atualizar();
}
