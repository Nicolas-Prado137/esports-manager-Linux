package br.edu.ifba.esports.ui;

import br.edu.ifba.esports.model.Jogador;
import br.edu.ifba.esports.service.GerenciadorCampeonato;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 * Ranking de jogadores ordenado com MergeSort por critério escolhido.
 *
 * Docente: Cláudio Rodolfo S. de Oliveira
 *
 * @author Nícolas Prado de Oliveira
 * @author Fernanda Oliveira Campos
 * @author Samuel Bernardo Silva
 * @author Fabio Alves dos Santos
 * @author Helder Felipe Farias Silva
 */
public class AbaRanking extends AbaBase {
    private final ComboBox<String> cmbCriterio = new ComboBox<>();
    private final TableView<Jogador> tabela = new TableView<>();
    private final ObservableList<Jogador> dados = FXCollections.observableArrayList();

    public AbaRanking(GerenciadorCampeonato sistema, Runnable aoAlterar) {
        super("Ranking", sistema, aoAlterar);

        cmbCriterio.getItems().setAll(
                GerenciadorCampeonato.nomeCriterio(GerenciadorCampeonato.CRITERIO_PONTUACAO),
                GerenciadorCampeonato.nomeCriterio(GerenciadorCampeonato.CRITERIO_ABATES),
                GerenciadorCampeonato.nomeCriterio(GerenciadorCampeonato.CRITERIO_ASSISTENCIAS),
                GerenciadorCampeonato.nomeCriterio(GerenciadorCampeonato.CRITERIO_MVPS),
                GerenciadorCampeonato.nomeCriterio(GerenciadorCampeonato.CRITERIO_PARTIDAS));
        cmbCriterio.getSelectionModel().selectFirst();
        cmbCriterio.setOnAction(e -> atualizar());

        HBox topo = new HBox(10, new Label("Ordenar por (decrescente):"), cmbCriterio);
        topo.setAlignment(Pos.CENTER_LEFT);

        TableColumn<Jogador, String> colPos = new TableColumn<>("Pos.");
        colPos.setCellValueFactory(d -> new SimpleStringProperty(
                (d.getTableView().getItems().indexOf(d.getValue()) + 1) + "º"));
        colPos.setPrefWidth(60);

        tabela.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabela.getColumns().add(colPos);
        tabela.getColumns().add(Ui.<Jogador>coluna("Nickname", 120, Jogador::getNickname));
        tabela.getColumns().add(Ui.<Jogador>coluna("Equipe", 150, Ui::nomeEquipeDe));
        tabela.getColumns().add(Ui.<Jogador>coluna("Partidas", 80,
                j -> String.valueOf(j.getEstatistica().getPartidasDisputadas())));
        tabela.getColumns().add(Ui.<Jogador>coluna("Abates", 80,
                j -> String.valueOf(j.getEstatistica().getAbates())));
        tabela.getColumns().add(Ui.<Jogador>coluna("Assistências", 100,
                j -> String.valueOf(j.getEstatistica().getAssistencias())));
        tabela.getColumns().add(Ui.<Jogador>coluna("MVPs", 70,
                j -> String.valueOf(j.getEstatistica().getMvps())));
        tabela.getColumns().add(Ui.<Jogador>coluna("Pontuação", 90,
                j -> String.format("%.1f", j.getEstatistica().getPontuacaoTotal())));
        tabela.setItems(dados);
        tabela.setPlaceholder(new Label("Nenhum jogador cadastrado."));

        VBox raiz = new VBox(12, new Label("Ranking de jogadores"), topo, tabela);
        raiz.setPadding(new Insets(14));
        VBox.setVgrow(tabela, Priority.ALWAYS);
        setContent(raiz);
        atualizar();
    }

    @Override
    public void atualizar() {
        int criterio = cmbCriterio.getSelectionModel().getSelectedIndex() + 1;
        if (criterio < 1) criterio = GerenciadorCampeonato.CRITERIO_PONTUACAO;
        dados.setAll(sistema.ranking(criterio));
    }
}
