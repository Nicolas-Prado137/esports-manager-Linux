package br.edu.ifba.esports.datastructures;

/**
 * Nó genérico para estruturas de dados dinâmicas encadeadas.
 * 
 * JUSTIFICATIVA DIDÁTICA:
 * O Nó é a unidade básica para encadeamento de dados. Cada nó mantém
 * a referência ao objeto armazenado (T) e os ponteiros para o próximo e anterior nó.
 *
 * Docente: Cláudio Rodolfo S. de Oliveira
 *
 * @author Nícolas Prado de Oliveira
 * @author Fernanda Oliveira Campos
 * @author Samuel Bernardo Silva
 * @author Fabio Alves dos Santos
 * @author Helder Felipe Farias Silva
 */
public class No<T> {
    private T dado;
    private No<T> proximo;
    private No<T> anterior;

    public No(T dado) {
        this.dado = dado;
        this.proximo = null;
        this.anterior = null;
    }

    public T getDado() {
        return dado;
    }

    public void setDado(T dado) {
        this.dado = dado;
    }

    public No<T> getProximo() {
        return proximo;
    }

    public void setProximo(No<T> proximo) {
        this.proximo = proximo;
    }

    public No<T> getAnterior() {
        return anterior;
    }

    public void setAnterior(No<T> anterior) {
        this.anterior = anterior;
    }
}
