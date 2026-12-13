package br.edu.ifba.esports.repository;

import br.edu.ifba.esports.datastructures.ListaEncadeada;
import br.edu.ifba.esports.datastructures.PilhaEncadeada;
import br.edu.ifba.esports.model.Equipe;
import br.edu.ifba.esports.model.Jogador;
import br.edu.ifba.esports.model.RegistroHistorico;

/**
 * Contrato da CAMADA DE DADOS. A camada de negócio depende apenas desta interface,
 * o que permite trocar a persistência (arquivos, banco de dados...) sem alterar as regras.
 *
 * Docente: Cláudio Rodolfo S. de Oliveira
 *
 * @author Nícolas Prado de Oliveira
 * @author Fernanda Oliveira Campos
 * @author Samuel Bernardo Silva
 * @author Fabio Alves dos Santos
 * @author Helder Felipe Farias Silva
 */
public interface RepositorioDados {

    /** Preenche as estruturas recebidas com os dados persistidos (se existirem). */
    void carregar(ListaEncadeada<Equipe> equipes,
                  ListaEncadeada<Jogador> jogadores,
                  PilhaEncadeada<RegistroHistorico> historicoGlobal);

    /** Grava o estado atual do sistema. */
    void salvar(ListaEncadeada<Equipe> equipes,
                ListaEncadeada<Jogador> jogadores,
                PilhaEncadeada<RegistroHistorico> historicoGlobal);
}
