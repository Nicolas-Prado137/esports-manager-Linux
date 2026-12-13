package br.edu.ifba.esports.ui;

import br.edu.ifba.esports.model.Equipe;
import br.edu.ifba.esports.service.GerenciadorCampeonato;
import br.edu.ifba.esports.service.Resultado;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 * Docente: Cláudio Rodolfo S. de Oliveira
 *
 * @author Nícolas Prado de Oliveira
 * @author Fernanda Oliveira Campos
 * @author Samuel Bernardo Silva
 * @author Fabio Alves dos Santos
 * @author Helder Felipe Farias Silva
 */
public class AbaEquipes extends AbaBase {
    private final TextField txtId = new TextField();
    private final TextField txtNome = new TextField();
    private final TextField txtTag = new TextField();
    private final TextField txtMax = new TextField();
    private final TableView<Equipe> tabela = new TableView<>();
    private final ObservableList<Equipe> dados = FXCollections.observableArrayList();

    public AbaEquipes(GerenciadorCampeonato sistema, Runnable aoAlterar) {
        super("Equipes", sistema, aoAlterar);

        txtId.setPromptText("ID (ex: 1)");
        txtId.setPrefWidth(90);
        txtNome.setPromptText("Nome (ex: Loud Esports)");
        txtNome.setPrefWidth(220);
        txtTag.setPromptText("TAG (ex: LOUD)");
        txtTag.setPrefWidth(110);
        txtMax.setPromptText("Máx. jogadores");
        txtMax.setPrefWidth(120);

        Button btnCadastrar = new Button("Cadastrar equipe");
        btnCadastrar.setOnAction(e -> cadastrar());

        HBox form = new HBox(10, txtId, txtNome, txtTag, txtMax, btnCadastrar);
        form.setAlignment(Pos.CENTER_LEFT);

        tabela.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabela.getColumns().add(Ui.<Equipe>coluna("ID", 60, e -> String.valueOf(e.getId())));
        tabela.getColumns().add(Ui.<Equipe>coluna("Nome", 220, Equipe::getNome));
        tabela.getColumns().add(Ui.<Equipe>coluna("TAG", 90, Equipe::getTag));
        tabela.getColumns().add(Ui.<Equipe>coluna("Vagas ocupadas", 130,
                e -> e.getJogadores().getTamanho() + "/" + e.getMaxJogadores()));
        tabela.getColumns().add(Ui.<Equipe>coluna("Reservas na fila", 130,
                e -> String.valueOf(e.getFilaReservas().getTamanho())));
        tabela.setItems(dados);
        tabela.setPlaceholder(new Label("Nenhuma equipe cadastrada."));

        VBox raiz = new VBox(12, new Label("Cadastro de equipes"), form, tabela);
        raiz.setPadding(new Insets(14));
        VBox.setVgrow(tabela, Priority.ALWAYS);
        setContent(raiz);
        atualizar();
    }

    private void cadastrar() {
        Integer id = Ui.inteiro(txtId.getText(), "ID");
        if (id == null) return;
        Integer max = Ui.inteiro(txtMax.getText(), "Máx. jogadores");
        if (max == null) return;

        Resultado r = sistema.cadastrarEquipe(id, txtNome.getText(), txtTag.getText(), max);
        Ui.resultado(r);
        if (r.isSucesso()) {
            txtId.clear();
            txtNome.clear();
            txtTag.clear();
            txtMax.clear();
            aoAlterar.run();
        }
    }

    @Override
    public void atualizar() {
        dados.setAll(sistema.listarEquipes());
    }
}
