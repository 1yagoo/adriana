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
import org.example.dao.CiclistaDAO;

public class CiclistaController {
    @FXML private TextField nomeField;
    @FXML private TextField idadeField;
    @FXML private TextField nivelField;
    @FXML private Label resultadoLabel;
    @FXML private TableView<Ciclista> tabela;
    @FXML private TableColumn<Ciclista, Integer> colId;
    @FXML private TableColumn<Ciclista, String> colNome;
    @FXML private TableColumn<Ciclista, Integer> colIdade;
    @FXML private TableColumn<Ciclista, String> colNivel;

    private final CiclistaDAO dao = new CiclistaDAO();
    private Ciclista selecionado;

    @FXML
    private void initialize() {
        colId.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getId()));
        colNome.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getNome()));
        colIdade.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getIdade()));
        colNivel.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getNivel()));

        tabela.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            selecionado = newVal;
            if (newVal != null) {
                nomeField.setText(newVal.getNome());
                idadeField.setText(String.valueOf(newVal.getIdade()));
                nivelField.setText(newVal.getNivel());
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
            Ciclista objeto = new Ciclista(
                    ControllerHelper.texto(nomeField),
                    ControllerHelper.inteiro(idadeField),
                    ControllerHelper.texto(nivelField)
            );
            dao.inserir(objeto);
            carregarTabela();
            limpar();
            resultadoLabel.setText("Ciclista salvo com ID " + objeto.getId() + ".");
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
            selecionado.setIdade(ControllerHelper.inteiro(idadeField));
            selecionado.setNivel(ControllerHelper.texto(nivelField));
            dao.atualizar(selecionado);
            carregarTabela();
            resultadoLabel.setText("Ciclista ID " + selecionado.getId() + " atualizado.");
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
            resultadoLabel.setText("Ciclista ID " + id + " excluído.");
        } catch (SQLException ex) {
            ControllerHelper.erroBanco(ex.getMessage());
        }
    }

    @FXML
    private void limpar() {
        nomeField.clear();
        idadeField.clear();
        nivelField.clear();
        tabela.getSelectionModel().clearSelection();
        selecionado = null;
    }

    @FXML
    private void executar() {
        try {
            Ciclista objeto = new Ciclista(
                    ControllerHelper.texto(nomeField),
                    ControllerHelper.inteiro(idadeField),
                    ControllerHelper.texto(nivelField)
            );
            resultadoLabel.setText(objeto.exibirFicha()
                    + "\n" + objeto.avaliarExperiencia()
                    + "\n" + objeto.pedalar(5.0));
        } catch (IllegalArgumentException ex) {
            ControllerHelper.erroValidacao();
        }
    }

    @FXML
    private void voltar() throws IOException {
        App.setRoot("menu");
    }
}
