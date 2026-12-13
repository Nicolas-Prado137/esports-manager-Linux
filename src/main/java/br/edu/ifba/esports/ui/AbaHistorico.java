package br.edu.ifba.esports.ui;

import br.edu.ifba.esports.model.Equipe;
import br.edu.ifba.esports.model.Jogador;
import br.edu.ifba.esports.model.RegistroHistorico;
import br.edu.ifba.esports.service.GerenciadorCampeonato;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 * Consulta ao histórico de alterações (pilhas): global, por equipe ou por jogador.
 *
 * Docente: Cláudio Rodolfo S. de Oliveira
 *
 * @author Nícolas Prado de Oliveira
 * @author Fernanda Oliveira Campos
 * @author Samuel Bernardo Silva
 * @author Fabio Alves dos Santos
 * @author Helder Felipe Farias Silva
 */
public class AbaHistorico extends AbaBase {
    private static final String GLOBAL = "Histórico global";
    private static final String POR_EQUIPE = "Por equipe";
    private static final String POR_JOGADOR = "Por jogador";

    private final ComboBox<String> cmbEscopo = new ComboBox<>();
    private final ComboBox<Equipe> cmbEquipe = Ui.comboEquipes();
    private final ComboBox<Jogador> cmbJogador = Ui.comboJogadores();
    private final TableView<RegistroHistorico> tabela = new TableView<>();
    private final ObservableList<RegistroHistorico> dados = FXCollections.observableArrayList();

    public AbaHistorico(GerenciadorCampeonato sistema, Runnable aoAlterar) {
        super("Histórico", sistema, aoAlterar);

        cmbEscopo.getItems().setAll(GLOBAL, POR_EQUIPE, POR_JOGADOR);
        cmbEscopo.getSelectionModel().selectFirst();
        cmbEscopo.setOnAction(e -> atualizar());
        cmbEquipe.setOnAction(e -> carregarTabela());
        cmbJogador.setOnAction(e -> carregarTabela());

        HBox topo = new HBox(10, new Label("Visualizar:"), cmbEscopo, cmbEquipe, cmbJogador);
        topo.setAlignment(Pos.CENTER_LEFT);

        tabela.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabela.getColumns().add(Ui.<RegistroHistorico>coluna("Data/Hora", 140, RegistroHistorico::getDataHora));
        tabela.getColumns().add(Ui.<RegistroHistorico>coluna("Tipo", 130, r -> r.getTipo().name()));
        tabela.getColumns().add(Ui.<RegistroHistorico>coluna("Equipe", 130, RegistroHistorico::getNomeEquipe));
        tabela.getColumns().add(Ui.<RegistroHistorico>coluna("Jogador(es)", 150, RegistroHistorico::getNomeJogador));
        tabela.getColumns().add(Ui.<RegistroHistorico>coluna("Detalhes", 380, RegistroHistorico::getDescricao));
        tabela.setItems(dados);
        tabela.setPlaceholder(new Label("Nenhum registro de histórico."));

        VBox raiz = new VBox(12, new Label("Histórico de alterações (mais recente primeiro)"), topo, tabela);
        raiz.setPadding(new Insets(14));
        VBox.setVgrow(tabela, Priority.ALWAYS);
        setContent(raiz);
        atualizar();
    }

    private void carregarTabela() {
        String escopo = cmbEscopo.getValue();
        if (POR_EQUIPE.equals(escopo)) {
            Equipe e = cmbEquipe.getValue();
            if (e == null) {
                dados.clear();
            } else {
                dados.setAll(sistema.historicoEquipe(e.getId()));
            }
        } else if (POR_JOGADOR.equals(escopo)) {
            Jogador j = cmbJogador.getValue();
            if (j == null) {
                dados.clear();
            } else {
                dados.setAll(sistema.historicoJogador(j.getId()));
            }
        } else {
            dados.setAll(sistema.historicoGlobal());
        }
    }

    @Override
    public void atualizar() {
        Ui.recarregar(cmbEquipe, sistema.listarEquipes());
        Ui.recarregar(cmbJogador, sistema.listarJogadores());
        String escopo = cmbEscopo.getValue();
        cmbEquipe.setDisable(!POR_EQUIPE.equals(escopo));
        cmbJogador.setDisable(!POR_JOGADOR.equals(escopo));
        carregarTabela();
    }
}
