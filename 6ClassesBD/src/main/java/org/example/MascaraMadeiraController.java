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
import org.example.dao.MascaraMadeiraDAO;

public class MascaraMadeiraController {
    @FXML private TextField origemField;
    @FXML private TextField tipoMadeiraField;
    @FXML private TextField alturaCmField;
    @FXML private Label resultadoLabel;
    @FXML private TableView<MascaraMadeira> tabela;
    @FXML private TableColumn<MascaraMadeira, Integer> colId;
    @FXML private TableColumn<MascaraMadeira, String> colOrigem;
    @FXML private TableColumn<MascaraMadeira, String> colTipoMadeira;
    @FXML private TableColumn<MascaraMadeira, Double> colAlturaCm;

    private final MascaraMadeiraDAO dao = new MascaraMadeiraDAO();
    private MascaraMadeira selecionado;

    @FXML
    private void initialize() {
        colId.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getId()));
        colOrigem.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getOrigem()));
        colTipoMadeira.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getTipoMadeira()));
        colAlturaCm.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getAlturaCm()));

        tabela.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            selecionado = newVal;
            if (newVal != null) {
                origemField.setText(newVal.getOrigem());
                tipoMadeiraField.setText(newVal.getTipoMadeira());
                alturaCmField.setText(String.valueOf(newVal.getAlturaCm()));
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
            MascaraMadeira objeto = new MascaraMadeira(
                    ControllerHelper.texto(origemField),
                    ControllerHelper.texto(tipoMadeiraField),
                    ControllerHelper.decimal(alturaCmField)
            );
            dao.inserir(objeto);
            carregarTabela();
            limpar();
            resultadoLabel.setText("Máscara de madeira salva com ID " + objeto.getId() + ".");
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
            selecionado.setOrigem(ControllerHelper.texto(origemField));
            selecionado.setTipoMadeira(ControllerHelper.texto(tipoMadeiraField));
            selecionado.setAlturaCm(ControllerHelper.decimal(alturaCmField));
            dao.atualizar(selecionado);
            carregarTabela();
            resultadoLabel.setText("Máscara de madeira ID " + selecionado.getId() + " atualizada.");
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
            resultadoLabel.setText("Máscara de madeira ID " + id + " excluída.");
        } catch (SQLException ex) {
            ControllerHelper.erroBanco(ex.getMessage());
        }
    }

    @FXML
    private void limpar() {
        origemField.clear();
        tipoMadeiraField.clear();
        alturaCmField.clear();
        tabela.getSelectionModel().clearSelection();
        selecionado = null;
    }

    @FXML
    private void executar() {
        try {
            MascaraMadeira objeto = new MascaraMadeira(
                    ControllerHelper.texto(origemField),
                    ControllerHelper.texto(tipoMadeiraField),
                    ControllerHelper.decimal(alturaCmField)
            );
            resultadoLabel.setText(objeto.mostrarFicha()
                    + "\n" + objeto.descreverMaterial()
                    + "\nAltura em metros: " + objeto.calcularAlturaEmMetros());
        } catch (IllegalArgumentException ex) {
            ControllerHelper.erroValidacao();
        }
    }

    @FXML
    private void voltar() throws IOException {
        App.setRoot("menu");
    }
}
