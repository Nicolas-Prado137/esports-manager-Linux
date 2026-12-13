package br.edu.ifba.esports.datastructures;

/**
 * Lista Duplamente Encadeada Dinâmica Customizada.
 * 
 * JUSTIFICATIVA DA ESTRUTURA:
 * Permite inserção e remoção dinâmica em tempo O(1) sem a necessidade de realocação de vetores.
 *
 * Docente: Cláudio Rodolfo S. de Oliveira
 *
 * @author Nícolas Prado de Oliveira
 * @author Fernanda Oliveira Campos
 * @author Samuel Bernardo Silva
 * @author Fabio Alves dos Santos
 * @author Helder Felipe Farias Silva
 */
public class ListaEncadeada<T> {
    private No<T> primeiro;
    private No<T> ultimo;
    private int tamanho;

    public ListaEncadeada() {
        this.primeiro = null;
        this.ultimo = null;
        this.tamanho = 0;
    }

    public void adicionar(T elemento) {
        No<T> novo = new No<>(elemento);
        if (estaVazia()) {
            primeiro = novo;
            ultimo = novo;
        } else {
            ultimo.setProximo(novo);
            novo.setAnterior(ultimo);
            ultimo = novo;
        }
        tamanho++;
    }

    public boolean remover(T elemento) {
        No<T> atual = primeiro;
        while (atual != null) {
            if (atual.getDado().equals(elemento)) {
                if (atual == primeiro && atual == ultimo) {
                    primeiro = null;
                    ultimo = null;
                } else if (atual == primeiro) {
                    primeiro = primeiro.getProximo();
                    primeiro.setAnterior(null);
                } else if (atual == ultimo) {
                    ultimo = ultimo.getAnterior();
                    ultimo.setProximo(null);
                } else {
                    atual.getAnterior().setProximo(atual.getProximo());
                    atual.getProximo().setAnterior(atual.getAnterior());
                }
                tamanho--;
                return true;
            }
            atual = atual.getProximo();
        }
        return false;
    }

    public T get(int indice) {
        if (indice < 0 || indice >= tamanho) {
            throw new IndexOutOfBoundsException("Índice inválido: " + indice);
        }
        No<T> atual = primeiro;
        for (int i = 0; i < indice; i++) {
            atual = atual.getProximo();
        }
        return atual.getDado();
    }

    public int getTamanho() {
        return tamanho;
    }

    public boolean estaVazia() {
        return tamanho == 0;
    }

    public No<T> getPrimeiroNo() {
        return primeiro;
    }
}
