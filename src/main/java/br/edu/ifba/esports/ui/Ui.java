package br.edu.ifba.esports.ui;

import br.edu.ifba.esports.model.Equipe;
import br.edu.ifba.esports.model.Jogador;
import br.edu.ifba.esports.service.Resultado;
import javafx.beans.property.SimpleStringProperty;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.util.StringConverter;

import java.util.function.Function;

/**
 * Utilitários compartilhados pelas telas (diálogos, colunas de tabela, combos).
 *
 * Docente: Cláudio Rodolfo S. de Oliveira
 *
 * @author Nícolas Prado de Oliveira
 * @author Fernanda Oliveira Campos
 * @author Samuel Bernardo Silva
 * @author Fabio Alves dos Santos
 * @author Helder Felipe Farias Silva
 */
public final class Ui {
    private Ui() {
    }

    public static void resultado(Resultado r) {
        Alert alerta = new Alert(r.isSucesso() ? Alert.AlertType.INFORMATION : Alert.AlertType.ERROR);
        alerta.setTitle(r.isSucesso() ? "Sucesso" : "Atenção");
        alerta.setHeaderText(null);
        alerta.setContentText(r.getMensagem());
        alerta.showAndWait();
    }

    public static void aviso(String mensagem) {
        resultado(Resultado.erro(mensagem));
    }

    /** Converte texto em inteiro; exibe um aviso e devolve null se for inválido. */
    public static Integer inteiro(String texto, String campo) {
        try {
            return Integer.valueOf(texto.trim());
        } catch (NumberFormatException e) {
            aviso("O campo \"" + campo + "\" deve conter um número inteiro.");
            return null;
        }
    }

    public static <S> TableColumn<S, String> coluna(String titulo, double largura, Function<S, String> valor) {
        TableColumn<S, String> col = new TableColumn<>(titulo);
        col.setCellValueFactory(d -> new SimpleStringProperty(valor.apply(d.getValue())));
        col.setPrefWidth(largura);
        return col;
    }

    public static String statusJogador(Jogador j) {
        if (j.getEquipeAtual() == null) return "Sem equipe";
        return j.isTitular() ? "Titular" : "Reserva";
    }

    public static String nomeEquipeDe(Jogador j) {
        return j.getEquipeAtual() == null ? "-" : j.getEquipeAtual().getNome();
    }

    public static ComboBox<Jogador> comboJogadores() {
        ComboBox<Jogador> combo = new ComboBox<>();
        combo.setPromptText("Selecione o jogador");
        combo.setPrefWidth(280);
        combo.setConverter(new StringConverter<Jogador>() {
            @Override
            public String toString(Jogador j) {
                return j == null ? "" : j.getId() + " - " + j.getNickname() + " (" + j.getNome() + ")";
            }

            @Override
            public Jogador fromString(String s) {
                return null;
            }
        });
        return combo;
    }

    public static ComboBox<Equipe> comboEquipes() {
        ComboBox<Equipe> combo = new ComboBox<>();
        combo.setPromptText("Selecione a equipe");
        combo.setPrefWidth(280);
        combo.setConverter(new StringConverter<Equipe>() {
            @Override
            public String toString(Equipe e) {
                return e == null ? "" : e.getId() + " - " + e.getNome() + " [" + e.getTag() + "]";
            }

            @Override
            public Equipe fromString(String s) {
                return null;
            }
        });
        return combo;
    }

    /** Recarrega os itens do combo mantendo a seleção atual quando o item ainda existir. */
    public static <T> void recarregar(ComboBox<T> combo, T[] itens) {
        T anterior = combo.getValue();
        combo.getItems().setAll(itens);
        if (anterior != null && combo.getItems().contains(anterior)) {
            combo.setValue(anterior);
        }
    }
}
