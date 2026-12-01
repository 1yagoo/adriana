package org.example;

import java.io.IOException;
import javafx.fxml.FXML;

public class MenuController {

    @FXML
    private void abrirCiclista() throws IOException {
        App.setRoot("ciclista");
    }

    @FXML
    private void abrirTrilha() throws IOException {
        App.setRoot("trilha");
    }

    @FXML
    private void abrirMascaraMadeira() throws IOException {
        App.setRoot("mascaraMadeira");
    }

    @FXML
    private void abrirMascaraPintada() throws IOException {
        App.setRoot("mascaraPintada");
    }

    @FXML
    private void abrirMascaraCerimonial() throws IOException {
        App.setRoot("mascaraCerimonial");
    }

    @FXML
    private void abrirPenteadoCurto() throws IOException {
        App.setRoot("penteadoCurto");
    }
}
