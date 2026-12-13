package br.edu.ifba.esports.app;

import br.edu.ifba.esports.repository.RepositorioArquivo;
import br.edu.ifba.esports.service.GerenciadorCampeonato;
import br.edu.ifba.esports.service.Resultado;
import br.edu.ifba.esports.ui.AbaBase;
import br.edu.ifba.esports.ui.AbaEquipes;
import br.edu.ifba.esports.ui.AbaEscalacao;
import br.edu.ifba.esports.ui.AbaEstatisticas;
import br.edu.ifba.esports.ui.AbaHistorico;
import br.edu.ifba.esports.ui.AbaJogadores;
import br.edu.ifba.esports.ui.AbaRanking;
import br.edu.ifba.esports.ui.Ui;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TabPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.stage.Stage;

import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * CAMADA DE INTERFACE COM O USUÁRIO (JavaFX).
 *
 * Docente: Cláudio Rodolfo S. de Oliveira
 *
 * @author Nícolas Prado de Oliveira
 * @author Fernanda Oliveira Campos
 * @author Samuel Bernardo Silva
 * @author Fabio Alves dos Santos
 * @author Helder Felipe Farias Silva
 */
public class MainApp extends Application {

    @Override
    public void start(Stage stage) {
        Path pastaDados = Paths.get("data");
        GerenciadorCampeonato sistema = new GerenciadorCampeonato(new RepositorioArquivo(pastaDados));

        AbaBase[] abas = new AbaBase[6];
        Runnable atualizarTudo = () -> {
            for (AbaBase aba : abas) {
                if (aba != null) aba.atualizar();
            }
        };

        abas[0] = new AbaEquipes(sistema, atualizarTudo);
        abas[1] = new AbaJogadores(sistema, atualizarTudo);
        abas[2] = new AbaEscalacao(sistema, atualizarTudo);
        abas[3] = new AbaEstatisticas(sistema, atualizarTudo);
        abas[4] = new AbaRanking(sistema, atualizarTudo);
        abas[5] = new AbaHistorico(sistema, atualizarTudo);

        TabPane painelAbas = new TabPane();
        painelAbas.getTabs().addAll(abas);

        Label titulo = new Label("eSports Manager - Gerenciamento de Campeonato");
        titulo.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        Label pasta = new Label("Dados salvos em: " + pastaDados.toAbsolutePath());
        pasta.setStyle("-fx-text-fill: #666666;");

        Button btnExemplo = new Button("Carregar dados de exemplo");
        btnExemplo.setOnAction(e -> {
            Resultado r = sistema.carregarDadosDeExemplo();
            Ui.resultado(r);
            atualizarTudo.run();
        });

        Region espaco = new Region();
        HBox.setHgrow(espaco, Priority.ALWAYS);
        HBox topo = new HBox(12, titulo, espaco, btnExemplo);
        topo.setAlignment(Pos.CENTER_LEFT);
        topo.setPadding(new Insets(10, 14, 4, 14));

        HBox rodape = new HBox(pasta);
        rodape.setPadding(new Insets(4, 14, 8, 14));

        BorderPane raiz = new BorderPane();
        raiz.setTop(topo);
        raiz.setCenter(painelAbas);
        raiz.setBottom(rodape);

        stage.setTitle("eSports Manager");
        stage.setScene(new Scene(raiz, 1100, 700));
        stage.show();

        if (sistema.getAvisoCarga() != null) {
            Alert alerta = new Alert(Alert.AlertType.WARNING);
            alerta.setHeaderText(null);
            alerta.setContentText(sistema.getAvisoCarga());
            alerta.show();
        }
    }
}
