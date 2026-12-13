package br.edu.ifba.esports.ui;

import br.edu.ifba.esports.model.Jogador;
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
public class AbaJogadores extends AbaBase {
    private final TextField txtId = new TextField();
    private final TextField txtNome = new TextField();
    private final TextField txtNick = new TextField();
    private final TextField txtPosicao = new TextField();
    private final TextField txtBusca = new TextField();
    private final TableView<Jogador> tabela = new TableView<>();
    private final ObservableList<Jogador> dados = FXCollections.observableArrayList();

    public AbaJogadores(GerenciadorCampeonato sistema, Runnable aoAlterar) {
        super("Jogadores", sistema, aoAlterar);

        txtId.setPromptText("ID (ex: 101)");
        txtId.setPrefWidth(100);
        txtNome.setPromptText("Nome completo");
        txtNome.setPrefWidth(200);
        txtNick.setPromptText("Nickname");
        txtNick.setPrefWidth(120);
        txtPosicao.setPromptText("Posição (ex: Duelista)");
        txtPosicao.setPrefWidth(150);

        Button btnCadastrar = new Button("Cadastrar jogador");
        btnCadastrar.setOnAction(e -> cadastrar());
        HBox form = new HBox(10, txtId, txtNome, txtNick, txtPosicao, btnCadastrar);
        form.setAlignment(Pos.CENTER_LEFT);

        txtBusca.setPromptText("Pesquisar por nome ou nickname...");
        txtBusca.setPrefWidth(320);
        txtBusca.textProperty().addListener((obs, antigo, novo) -> atualizar());
        Button btnLimpar = new Button("Limpar busca");
        btnLimpar.setOnAction(e -> txtBusca.clear());
        HBox busca = new HBox(10, new Label("Busca:"), txtBusca, btnLimpar);
        busca.setAlignment(Pos.CENTER_LEFT);

        tabela.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabela.getColumns().add(Ui.<Jogador>coluna("ID", 60, j -> String.valueOf(j.getId())));
        tabela.getColumns().add(Ui.<Jogador>coluna("Nome", 200, Jogador::getNome));
        tabela.getColumns().add(Ui.<Jogador>coluna("Nickname", 120, Jogador::getNickname));
        tabela.getColumns().add(Ui.<Jogador>coluna("Posição", 120, Jogador::getPosicao));
        tabela.getColumns().add(Ui.<Jogador>coluna("Equipe", 150, Ui::nomeEquipeDe));
        tabela.getColumns().add(Ui.<Jogador>coluna("Status", 90, Ui::statusJogador));
        tabela.getColumns().add(Ui.<Jogador>coluna("Pontuação", 90,
                j -> String.format("%.1f", j.getEstatistica().getPontuacaoTotal())));
        tabela.setItems(dados);
        tabela.setPlaceholder(new Label("Nenhum jogador encontrado."));

        VBox raiz = new VBox(12, new Label("Cadastro e pesquisa de jogadores"), form, busca, tabela);
        raiz.setPadding(new Insets(14));
        VBox.setVgrow(tabela, Priority.ALWAYS);
        setContent(raiz);
        atualizar();
    }

    private void cadastrar() {
        Integer id = Ui.inteiro(txtId.getText(), "ID");
        if (id == null) return;

        Resultado r = sistema.cadastrarJogador(id, txtNome.getText(), txtNick.getText(), txtPosicao.getText());
        Ui.resultado(r);
        if (r.isSucesso()) {
            txtId.clear();
            txtNome.clear();
            txtNick.clear();
            txtPosicao.clear();
            aoAlterar.run();
        }
    }

    @Override
    public void atualizar() {
        dados.setAll(sistema.pesquisarJogador(txtBusca.getText()));
    }
}
