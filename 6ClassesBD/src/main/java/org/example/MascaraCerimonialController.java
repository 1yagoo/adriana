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
import org.example.dao.MascaraCerimonialDAO;

public class MascaraCerimonialController {
    @FXML private TextField nomeField;
    @FXML private TextField finalidadeField;
    @FXML private TextField estadoConservacaoField;
    @FXML private Label resultadoLabel;
    @FXML private TableView<MascaraCerimonial> tabela;
    @FXML private TableColumn<MascaraCerimonial, Integer> colId;
    @FXML private TableColumn<MascaraCerimonial, String> colNome;
    @FXML private TableColumn<MascaraCerimonial, String> colFinalidade;
    @FXML private TableColumn<MascaraCerimonial, String> colEstado;

    private final MascaraCerimonialDAO dao = new MascaraCerimonialDAO();
    private MascaraCerimonial selecionado;

    @FXML
    private void initialize() {
        colId.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getId()));
        colNome.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getNome()));
        colFinalidade.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getFinalidade()));
        colEstado.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getEstadoConservacao()));

        tabela.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            selecionado = newVal;
            if (newVal != null) {
                nomeField.setText(newVal.getNome());
                finalidadeField.setText(newVal.getFinalidade());
                estadoConservacaoField.setText(newVal.getEstadoConservacao());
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
            MascaraCerimonial objeto = new MascaraCerimonial(
                    ControllerHelper.texto(nomeField),
                    ControllerHelper.texto(finalidadeField),
                    ControllerHelper.texto(estadoConservacaoField)
            );
            dao.inserir(objeto);
            carregarTabela();
            limpar();
            resultadoLabel.setText("Máscara cerimonial salva com ID " + objeto.getId() + ".");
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
            selecionado.setFinalidade(ControllerHelper.texto(finalidadeField));
            selecionado.setEstadoConservacao(ControllerHelper.texto(estadoConservacaoField));
            dao.atualizar(selecionado);
            carregarTabela();
            resultadoLabel.setText("Máscara cerimonial ID " + selecionado.getId() + " atualizada.");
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
            resultadoLabel.setText("Máscara cerimonial ID " + id + " excluída.");
        } catch (SQLException ex) {
            ControllerHelper.erroBanco(ex.getMessage());
        }
    }

    @FXML
    private void limpar() {
        nomeField.clear();
        finalidadeField.clear();
        estadoConservacaoField.clear();
        tabela.getSelectionModel().clearSelection();
        selecionado = null;
    }

    @FXML
    private void executar() {
        try {
            MascaraCerimonial objeto = new MascaraCerimonial(
                    ControllerHelper.texto(nomeField),
                    ControllerHelper.texto(finalidadeField),
                    ControllerHelper.texto(estadoConservacaoField)
            );
            String resultadoAtualizacao = objeto.atualizarConservacao(ControllerHelper.texto(estadoConservacaoField));
            resultadoLabel.setText(objeto.mostrarFicha()
                    + "\n" + resultadoAtualizacao
                    + "\nEstá bem conservada: " + (objeto.estaBemConservada() ? "Sim" : "Não"));
        } catch (IllegalArgumentException ex) {
            ControllerHelper.erroValidacao();
        }
    }

    @FXML
    private void voltar() throws IOException {
        App.setRoot("menu");
    }
}
