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
import org.example.dao.PenteadoCurtoDAO;

public class PenteadoCurtoController {
    @FXML private TextField corField;
    @FXML private TextField texturaField;
    @FXML private TextField comprimentoCmField;
    @FXML private Label resultadoLabel;
    @FXML private TableView<PenteadoCurto> tabela;
    @FXML private TableColumn<PenteadoCurto, Integer> colId;
    @FXML private TableColumn<PenteadoCurto, String> colCor;
    @FXML private TableColumn<PenteadoCurto, String> colTextura;
    @FXML private TableColumn<PenteadoCurto, Double> colComprimento;

    private final PenteadoCurtoDAO dao = new PenteadoCurtoDAO();
    private PenteadoCurto selecionado;

    @FXML
    private void initialize() {
        colId.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getId()));
        colCor.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getCor()));
        colTextura.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getTextura()));
        colComprimento.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getComprimentoCm()));

        tabela.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            selecionado = newVal;
            if (newVal != null) {
                corField.setText(newVal.getCor());
                texturaField.setText(newVal.getTextura());
                comprimentoCmField.setText(String.valueOf(newVal.getComprimentoCm()));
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
            PenteadoCurto objeto = new PenteadoCurto(
                    ControllerHelper.texto(corField),
                    ControllerHelper.texto(texturaField),
                    ControllerHelper.decimal(comprimentoCmField)
            );
            dao.inserir(objeto);
            carregarTabela();
            limpar();
            resultadoLabel.setText("Penteado curto salvo com ID " + objeto.getId() + ".");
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
            selecionado.setCor(ControllerHelper.texto(corField));
            selecionado.setTextura(ControllerHelper.texto(texturaField));
            selecionado.setComprimentoCm(ControllerHelper.decimal(comprimentoCmField));
            dao.atualizar(selecionado);
            carregarTabela();
            resultadoLabel.setText("Penteado curto ID " + selecionado.getId() + " atualizado.");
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
            resultadoLabel.setText("Penteado curto ID " + id + " excluído.");
        } catch (SQLException ex) {
            ControllerHelper.erroBanco(ex.getMessage());
        }
    }

    @FXML
    private void limpar() {
        corField.clear();
        texturaField.clear();
        comprimentoCmField.clear();
        tabela.getSelectionModel().clearSelection();
        selecionado = null;
    }

    @FXML
    private void executar() {
        try {
            PenteadoCurto objeto = new PenteadoCurto(
                    ControllerHelper.texto(corField),
                    ControllerHelper.texto(texturaField),
                    ControllerHelper.decimal(comprimentoCmField)
            );
            String resultadoAlteracao = objeto.mudarCor(ControllerHelper.texto(corField));
            resultadoLabel.setText(objeto.descricao()
                    + "\n" + resultadoAlteracao
                    + "\nClassificação do comprimento: " + objeto.classificarComprimento());
        } catch (IllegalArgumentException ex) {
            ControllerHelper.erroValidacao();
        }
    }

    @FXML
    private void voltar() throws IOException {
        App.setRoot("menu");
    }
}
