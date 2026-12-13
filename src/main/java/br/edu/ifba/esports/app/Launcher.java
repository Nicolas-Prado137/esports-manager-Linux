package br.edu.ifba.esports.app;

import javafx.application.Application;

/**
 * Ponto de entrada do JAR executável.
 * Classe separada de {@link MainApp} (que estende Application) para que o JAR "fat"
 * funcione com `java -jar` mesmo sem o JavaFX configurado como módulo.
 *
 * Docente: Cláudio Rodolfo S. de Oliveira
 *
 * @author Nícolas Prado de Oliveira
 * @author Fernanda Oliveira Campos
 * @author Samuel Bernardo Silva
 * @author Fabio Alves dos Santos
 * @author Helder Felipe Farias Silva
 */
public class Launcher {
    public static void main(String[] args) {
        Application.launch(MainApp.class, args);
    }
}
