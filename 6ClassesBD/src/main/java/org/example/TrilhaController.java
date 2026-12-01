package org.example;

import java.io.IOException;
import java.sql.SQLException;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import org.example.dao.TrilhaDAO;

public class TrilhaController {
    @FXML private TextField nomeField;
    @FXML private TextField distanciaKmField;
    @FXML private TextField dificuldadeField;
    @FXML private Label resultadoLabel;
    @FXML private TableView<Trilha> tabela;
    @FXML private TableColumn<Trilha, Integer> colId;
    @FXML private TableColumn<Trilha, String> colNome;
    @FXML private TableColumn<Trilha, Double> colDistancia;
    @FXML private TableColumn<Trilha, String> colDificuldade;

    private final TrilhaDAO dao = new TrilhaDAO();
    private Trilha selecionado;

    @FXML
    private void initialize() {
        colId.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getId()));
        colNome.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getNome()));
        colDistancia.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getDistanciaKm()));
        colDificuldade.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getDificuldade()));

        tabela.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            selecionado = newVal;
            if (newVal != null) {
                nomeField.setText(newVal.getNome());
                distanciaKmField.setText(String.valueOf(newVal.getDistanciaKm()));
                dificuldadeField.setText(newVal.getDificuldade());
            }
        });

        carregarTabela();
    }

    private void carregarTabela() {
        try {
            tabela.setItems(FXCollections.observableArrayList(dao.listarTodos()));
        } catch (SQLException ex) {
            ControllerHelper.erroBanco(ex.getMessage());
        }
    }

    @FXML
    private void salvar() {
        try {
            Trilha objeto = new Trilha(
                    ControllerHelper.texto(nomeField),
                    ControllerHelper.decimal(distanciaKmField),
                    ControllerHelper.texto(dificuldadeField)
            );
            dao.inserir(objeto);
            carregarTabela();
            limpar();
            resultadoLabel.setText("Trilha salva com ID " + objeto.getId() + ".");
        } catch (IllegalArgumentException ex) {
            ControllerHelper.erroValidacao();
        } catch (SQLException ex) {
            ControllerHelper.erroBanco(ex.getMessage());
        }
    }

    @FXML
    private void atualizar() {
        if (selecionado == null) {
            ControllerHelper.avisoSelecao();
            return;
        }
        try {
            selecionado.setNome(ControllerHelper.texto(nomeField));
            selecionado.setDistanciaKm(ControllerHelper.decimal(distanciaKmField));
            selecionado.setDificuldade(ControllerHelper.texto(dificuldadeField));
            dao.atualizar(selecionado);
            carregarTabela();
            resultadoLabel.setText("Trilha ID " + selecionado.getId() + " atualizada.");
        } catch (IllegalArgumentException ex) {
            ControllerHelper.erroValidacao();
        } catch (SQLException ex) {
            ControllerHelper.erroBanco(ex.getMessage());
        }
    }

    @FXML
    private void excluir() {
        if (selecionado == null) {
            ControllerHelper.avisoSelecao();
            return;
        }
        try {
            int id = selecionado.getId();
            dao.excluir(id);
            carregarTabela();
            limpar();
            resultadoLabel.setText("Trilha ID " + id + " excluída.");
        } catch (SQLException ex) {
            ControllerHelper.erroBanco(ex.getMessage());
        }
    }

    @FXML
    private void limpar() {
        nomeField.clear();
        distanciaKmField.clear();
        dificuldadeField.clear();
        tabela.getSelectionModel().clearSelection();
        selecionado = null;
    }

    @FXML
    private void executar() {
        try {
            Trilha objeto = new Trilha(
                    ControllerHelper.texto(nomeField),
                    ControllerHelper.decimal(distanciaKmField),
                    ControllerHelper.texto(dificuldadeField)
            );
            resultadoLabel.setText(objeto.exibirResumo()
                    + "\nTempo estimado a 5 km/h: " + objeto.calcularTempoEstimado(5.0) + " horas"
                    + "\nExige experiência: " + (objeto.exigeExperiencia() ? "Sim" : "Não"));
        } catch (IllegalArgumentException ex) {
            ControllerHelper.erroValidacao();
        }
    }

    @FXML
    private void voltar() throws IOException {
        App.setRoot("menu");
    }
}
