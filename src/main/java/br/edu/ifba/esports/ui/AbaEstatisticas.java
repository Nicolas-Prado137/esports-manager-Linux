package br.edu.ifba.esports.ui;

import br.edu.ifba.esports.model.Jogador;
import br.edu.ifba.esports.service.GerenciadorCampeonato;
import br.edu.ifba.esports.service.Resultado;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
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
public class AbaEstatisticas extends AbaBase {
    private final ComboBox<Jogador> cmbJogador = Ui.comboJogadores();
    private final TextField txtAbates = new TextField();
    private final TextField txtAssistencias = new TextField();
    private final CheckBox chkMvp = new CheckBox("Foi MVP da partida");
    private final TableView<Jogador> tabela = new TableView<>();
    private final ObservableList<Jogador> dados = FXCollections.observableArrayList();

    public AbaEstatisticas(GerenciadorCampeonato sistema, Runnable aoAlterar) {
        super("Estatísticas", sistema, aoAlterar);

        txtAbates.setPromptText("Abates");
        txtAbates.setPrefWidth(90);
        txtAssistencias.setPromptText("Assistências");
        txtAssistencias.setPrefWidth(110);

        Button btnRegistrar = new Button("Registrar partida");
        btnRegistrar.setOnAction(e -> registrar());
        HBox form = new HBox(10, cmbJogador, txtAbates, txtAssistencias, chkMvp, btnRegistrar);
        form.setAlignment(Pos.CENTER_LEFT);

        tabela.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabela.getColumns().add(Ui.<Jogador>coluna("ID", 60, j -> String.valueOf(j.getId())));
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

        Label regra = new Label("Pontuação = abates x 2 + assistências x 1 + MVPs x 5");

        VBox raiz = new VBox(12, new Label("Registrar partida / estatísticas de um jogador"), form, regra, tabela);
        raiz.setPadding(new Insets(14));
        VBox.setVgrow(tabela, Priority.ALWAYS);
        setContent(raiz);
        atualizar();
    }

    private void registrar() {
        Jogador j = cmbJogador.getValue();
        if (j == null) {
            Ui.aviso("Selecione o jogador.");
            return;
        }
        Integer abates = Ui.inteiro(txtAbates.getText(), "Abates");
        if (abates == null) return;
        Integer assistencias = Ui.inteiro(txtAssistencias.getText(), "Assistências");
        if (assistencias == null) return;

        Resultado r = sistema.registrarEstatisticaJogador(j.getId(), abates, assistencias, chkMvp.isSelected());
        Ui.resultado(r);
        if (r.isSucesso()) {
            txtAbates.clear();
            txtAssistencias.clear();
            chkMvp.setSelected(false);
            aoAlterar.run();
        }
    }

    @Override
    public void atualizar() {
        Ui.recarregar(cmbJogador, sistema.listarJogadores());
        dados.setAll(sistema.listarJogadores());
    }
}
