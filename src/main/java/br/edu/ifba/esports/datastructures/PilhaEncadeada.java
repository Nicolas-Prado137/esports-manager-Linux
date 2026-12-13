package br.edu.ifba.esports.datastructures;

/**
 * Pilha Encadeada Customizada (LIFO - Last In, First Out).
 * 
 * JUSTIFICATIVA DA ESTRUTURA:
 * Escolhida para guardar histórico de alterações. Garante acesso O(1) à alteração mais recente.
 *
 * Docente: Cláudio Rodolfo S. de Oliveira
 *
 * @author Nícolas Prado de Oliveira
 * @author Fernanda Oliveira Campos
 * @author Samuel Bernardo Silva
 * @author Fabio Alves dos Santos
 * @author Helder Felipe Farias Silva
 */
public class PilhaEncadeada<T> {
    private No<T> topo;
    private int tamanho;

    public PilhaEncadeada() {
        this.topo = null;
        this.tamanho = 0;
    }

    public void push(T elemento) {
        No<T> novo = new No<>(elemento);
        novo.setProximo(topo);
        topo = novo;
        tamanho++;
    }

    public T pop() {
        if (estaVazia()) {
            return null;
        }
        T dado = topo.getDado();
        topo = topo.getProximo();
        tamanho--;
        return dado;
    }

    public T peek() {
        if (estaVazia()) {
            return null;
        }
        return topo.getDado();
    }

    public boolean estaVazia() {
        return topo == null;
    }

    public int getTamanho() {
        return tamanho;
    }

    public No<T> getTopoNo() {
        return topo;
    }
}
