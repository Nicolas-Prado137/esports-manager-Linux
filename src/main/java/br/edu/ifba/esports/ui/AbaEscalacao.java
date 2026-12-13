package br.edu.ifba.esports.ui;

import br.edu.ifba.esports.model.Equipe;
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
import javafx.scene.control.ListView;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 * Associação de jogadores a equipes, status titular/reserva e substituições (fila FIFO).
 *
 * Docente: Cláudio Rodolfo S. de Oliveira
 *
 * @author Nícolas Prado de Oliveira
 * @author Fernanda Oliveira Campos
 * @author Samuel Bernardo Silva
 * @author Fabio Alves dos Santos
 * @author Helder Felipe Farias Silva
 */
public class AbaEscalacao extends AbaBase {
    // Bloco 1: associar
    private final ComboBox<Jogador> cmbJogadorAssociar = Ui.comboJogadores();
    private final ComboBox<Equipe> cmbEquipeAssociar = Ui.comboEquipes();
    private final CheckBox chkTitular = new CheckBox("Entrar como titular");

    // Bloco 2: gerenciar escalação da equipe
    private final ComboBox<Equipe> cmbEquipeGerenciar = Ui.comboEquipes();
    private final TableView<Jogador> tabela = new TableView<>();
    private final ObservableList<Jogador> dados = FXCollections.observableArrayList();
    private final ListView<String> listaFila = new ListView<>();
    private final ObservableList<String> dadosFila = FXCollections.observableArrayList();

    public AbaEscalacao(GerenciadorCampeonato sistema, Runnable aoAlterar) {
        super("Escalação", sistema, aoAlterar);

        // --- bloco 1
        chkTitular.setSelected(true);
        Button btnAssociar = new Button("Associar à equipe");
        btnAssociar.setOnAction(e -> associar());
        HBox linhaAssociar = new HBox(10, cmbJogadorAssociar, cmbEquipeAssociar, chkTitular, btnAssociar);
        linhaAssociar.setAlignment(Pos.CENTER_LEFT);

        // --- bloco 2
        cmbEquipeGerenciar.setOnAction(e -> atualizarEquipeSelecionada());

        tabela.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabela.getColumns().add(Ui.<Jogador>coluna("ID", 60, j -> String.valueOf(j.getId())));
        tabela.getColumns().add(Ui.<Jogador>coluna("Nickname", 120, Jogador::getNickname));
        tabela.getColumns().add(Ui.<Jogador>coluna("Nome", 180, Jogador::getNome));
        tabela.getColumns().add(Ui.<Jogador>coluna("Posição", 110, Jogador::getPosicao));
        tabela.getColumns().add(Ui.<Jogador>coluna("Status", 90, Ui::statusJogador));
        tabela.setItems(dados);
        tabela.setPlaceholder(new Label("Selecione uma equipe para ver seus jogadores."));

        listaFila.setItems(dadosFila);
        listaFila.setPrefWidth(260);
        listaFila.setPlaceholder(new Label("Fila de reservas vazia."));
        VBox blocoFila = new VBox(6, new Label("Fila de reservas (próximo a entrar no topo)"), listaFila);
        VBox.setVgrow(listaFila, Priority.ALWAYS);

        HBox centro = new HBox(12, tabela, blocoFila);
        HBox.setHgrow(tabela, Priority.ALWAYS);
        VBox.setVgrow(centro, Priority.ALWAYS);

        Button btnRemover = new Button("Remover da equipe");
        btnRemover.setOnAction(e -> remover());
        Button btnTitular = new Button("Tornar titular");
        btnTitular.setOnAction(e -> alterarStatus(true));
        Button btnReserva = new Button("Tornar reserva");
        btnReserva.setOnAction(e -> alterarStatus(false));
        Button btnSubstituir = new Button("Substituir titular selecionado");
        btnSubstituir.setOnAction(e -> substituir());
        HBox acoes = new HBox(10, btnRemover, btnTitular, btnReserva, btnSubstituir);
        acoes.setAlignment(Pos.CENTER_LEFT);

        VBox raiz = new VBox(12,
                new Label("1) Associar jogador a uma equipe"), linhaAssociar,
                new Label("2) Gerenciar a escalação de uma equipe"), cmbEquipeGerenciar, centro, acoes);
        raiz.setPadding(new Insets(14));
        setContent(raiz);
        atualizar();
    }

    private void associar() {
        Jogador j = cmbJogadorAssociar.getValue();
        Equipe e = cmbEquipeAssociar.getValue();
        if (j == null || e == null) {
            Ui.aviso("Selecione o jogador e a equipe.");
            return;
        }
        Resultado r = sistema.adicionarJogadorEquipe(j.getId(), e.getId(), chkTitular.isSelected());
        Ui.resultado(r);
        if (r.isSucesso()) aoAlterar.run();
    }

    private Jogador jogadorSelecionado() {
        Jogador j = tabela.getSelectionModel().getSelectedItem();
        if (j == null) Ui.aviso("Selecione um jogador na tabela.");
        return j;
    }

    private void remover() {
        Jogador j = jogadorSelecionado();
        if (j == null) return;
        Resultado r = sistema.removerJogadorEquipe(j.getId());
        Ui.resultado(r);
        if (r.isSucesso()) aoAlterar.run();
    }

    private void alterarStatus(boolean titular) {
        Jogador j = jogadorSelecionado();
        if (j == null) return;
        Resultado r = sistema.alterarStatusJogador(j.getId(), titular);
        Ui.resultado(r);
        if (r.isSucesso()) aoAlterar.run();
    }

    private void substituir() {
        Equipe e = cmbEquipeGerenciar.getValue();
        if (e == null) {
            Ui.aviso("Selecione a equipe.");
            return;
        }
        Jogador j = jogadorSelecionado();
        if (j == null) return;
        Resultado r = sistema.realizarSubstituicao(j.getId(), e.getId());
        Ui.resultado(r);
        if (r.isSucesso()) aoAlterar.run();
    }

    private void atualizarEquipeSelecionada() {
        Equipe e = cmbEquipeGerenciar.getValue();
        if (e == null) {
            dados.clear();
            dadosFila.clear();
            return;
        }
        dados.setAll(sistema.jogadoresDaEquipe(e.getId()));
        Jogador[] fila = sistema.filaReservasDaEquipe(e.getId());
        String[] linhas = new String[fila.length];
        for (int i = 0; i < fila.length; i++) {
            linhas[i] = (i + 1) + "º - " + fila[i].getNickname() + " (" + fila[i].getNome() + ")";
        }
        dadosFila.setAll(linhas);
    }

    @Override
    public void atualizar() {
        Ui.recarregar(cmbJogadorAssociar, sistema.listarJogadores());
        Ui.recarregar(cmbEquipeAssociar, sistema.listarEquipes());
        Ui.recarregar(cmbEquipeGerenciar, sistema.listarEquipes());
        atualizarEquipeSelecionada();
    }
}
