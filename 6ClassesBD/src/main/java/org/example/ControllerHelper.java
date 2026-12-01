package org.example;

import javafx.scene.control.Alert;
import javafx.scene.control.TextField;

/**
 * Utilitário compartilhado pelos controllers para validação de campos e exibição de alertas.
 */
public class ControllerHelper {

    private ControllerHelper() {
    }

    public static String texto(TextField campo) {
        String valor = campo.getText();
        if (valor == null || valor.trim().isEmpty()) {
            throw new IllegalArgumentException("Campo obrigatório");
        }
        return valor.trim();
    }

    public static double decimal(TextField campo) {
        return Double.parseDouble(texto(campo).replace(',', '.'));
    }

    public static int inteiro(TextField campo) {
        return Integer.parseInt(texto(campo));
    }

    public static void erroValidacao() {
        mostrarAlerta(
                Alert.AlertType.ERROR,
                "Dados inválidos",
                "Confira os campos preenchidos",
                "Preencha todos os campos. Nos campos numéricos, use apenas números (pode usar vírgula ou ponto nos decimais)."
        );
    }

    public static void erroBanco(String mensagem) {
        mostrarAlerta(
                Alert.AlertType.ERROR,
                "Erro no Banco de Dados",
                "Não foi possível concluir a operação no MySQL",
                "Verifique se o container Docker do MySQL está rodando.\nDetalhes: " + mensagem
        );
    }

    public static void avisoSelecao() {
        mostrarAlerta(
                Alert.AlertType.WARNING,
                "Nenhum registro selecionado",
                "Selecione um item na tabela",
                "Clique em uma linha da tabela antes de atualizar ou excluir."
        );
    }

    private static void mostrarAlerta(Alert.AlertType tipo, String titulo, String cabecalho, String conteudo) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(cabecalho);
        alerta.setContentText(conteudo);
        alerta.showAndWait();
    }
}
