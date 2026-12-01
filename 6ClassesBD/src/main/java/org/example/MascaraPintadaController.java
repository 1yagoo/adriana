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
import org.example.dao.MascaraPintadaDAO;

public class MascaraPintadaController {
    @FXML private TextField corPrincipalField;
    @FXML private TextField estiloField;
    @FXML private TextField precoField;
    @FXML private Label resultadoLabel;
    @FXML private TableView<MascaraPintada> tabela;
    @FXML private TableColumn<MascaraPintada, Integer> colId;
    @FXML private TableColumn<MascaraPintada, String> colCorPrincipal;
    @FXML private TableColumn<MascaraPintada, String> colEstilo;
    @FXML private TableColumn<MascaraPintada, Double> colPreco;

    private final MascaraPintadaDAO dao = new MascaraPintadaDAO();
    private MascaraPintada selecionado;

    @FXML
    private void initialize() {
        colId.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getId()));
        colCorPrincipal.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getCorPrincipal()));
        colEstilo.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getEstilo()));
        colPreco.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getPreco()));

        tabela.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            selecionado = newVal;
            if (newVal != null) {
                corPrincipalField.setText(newVal.getCorPrincipal());
                estiloField.setText(newVal.getEstilo());
                precoField.setText(String.valueOf(newVal.getPreco()));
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
            MascaraPintada objeto = new MascaraPintada(
                    ControllerHelper.texto(corPrincipalField),
                    ControllerHelper.texto(estiloField),
                    ControllerHelper.decimal(precoField)
            );
            dao.inserir(objeto);
            carregarTabela();
            limpar();
            resultadoLabel.setText("Máscara pintada salva com ID " + objeto.getId() + ".");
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
            selecionado.setCorPrincipal(ControllerHelper.texto(corPrincipalField));
            selecionado.setEstilo(ControllerHelper.texto(estiloField));
            selecionado.setPreco(ControllerHelper.decimal(precoField));
            dao.atualizar(selecionado);
            carregarTabela();
            resultadoLabel.setText("Máscara pintada ID " + selecionado.getId() + " atualizada.");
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
            resultadoLabel.setText("Máscara pintada ID " + id + " excluída.");
        } catch (SQLException ex) {
            ControllerHelper.erroBanco(ex.getMessage());
        }
    }

    @FXML
    private void limpar() {
        corPrincipalField.clear();
        estiloField.clear();
        precoField.clear();
        tabela.getSelectionModel().clearSelection();
        selecionado = null;
    }

    @FXML
    private void executar() {
        try {
            MascaraPintada objeto = new MascaraPintada(
                    ControllerHelper.texto(corPrincipalField),
                    ControllerHelper.texto(estiloField),
                    ControllerHelper.decimal(precoField)
            );
            String resultadoAlteracao = objeto.alterarCor(ControllerHelper.texto(corPrincipalField));
            resultadoLabel.setText(objeto.mostrarFicha()
                    + "\n" + resultadoAlteracao
                    + "\nPreço com 10% de desconto: R$ " + objeto.aplicarDesconto(10));
        } catch (IllegalArgumentException ex) {
            ControllerHelper.erroValidacao();
        }
    }

    @FXML
    private void voltar() throws IOException {
        App.setRoot("menu");
    }
}
