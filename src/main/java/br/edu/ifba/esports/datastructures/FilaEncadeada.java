package br.edu.ifba.esports.datastructures;

/**
 * Fila Encadeada Customizada (FIFO - First In, First Out).
 * 
 * JUSTIFICATIVA DA ESTRUTURA:
 * Usada no gerenciamento da fila de espera dos jogadores reservas para substituição.
 *
 * Docente: Cláudio Rodolfo S. de Oliveira
 *
 * @author Nícolas Prado de Oliveira
 * @author Fernanda Oliveira Campos
 * @author Samuel Bernardo Silva
 * @author Fabio Alves dos Santos
 * @author Helder Felipe Farias Silva
 */
public class FilaEncadeada<T> {
    private No<T> inicio;
    private No<T> fim;
    private int tamanho;

    public FilaEncadeada() {
        this.inicio = null;
        this.fim = null;
        this.tamanho = 0;
    }

    public void enfileirar(T elemento) {
        No<T> novo = new No<>(elemento);
        if (estaVazia()) {
            inicio = novo;
            fim = novo;
        } else {
            fim.setProximo(novo);
            fim = novo;
        }
        tamanho++;
    }

    public T desenfileirar() {
        if (estaVazia()) {
            return null;
        }
        T dado = inicio.getDado();
        inicio = inicio.getProximo();
        if (inicio == null) {
            fim = null;
        }
        tamanho--;
        return dado;
    }

    public T espionar() {
        if (estaVazia()) {
            return null;
        }
        return inicio.getDado();
    }

    public boolean estaVazia() {
        return tamanho == 0;
    }

    public int getTamanho() {
        return tamanho;
    }

    public boolean removerEspecifico(T elemento) {
        if (estaVazia()) return false;

        if (inicio.getDado().equals(elemento)) {
            desenfileirar();
            return true;
        }

        No<T> anterior = inicio;
        No<T> atual = inicio.getProximo();

        while (atual != null) {
            if (atual.getDado().equals(elemento)) {
                anterior.setProximo(atual.getProximo());
                if (atual == fim) {
                    fim = anterior;
                }
                tamanho--;
                return true;
            }
            anterior = atual;
            atual = atual.getProximo();
        }
        return false;
    }

    public No<T> getInicioNo() {
        return inicio;
    }
}
