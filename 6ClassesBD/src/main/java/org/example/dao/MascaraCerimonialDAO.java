package org.example.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import org.example.MascaraCerimonial;
import org.example.db.DatabaseConnection;

public class MascaraCerimonialDAO {

    public void inserir(MascaraCerimonial mascara) throws SQLException {
        String sql = "INSERT INTO mascara_cerimonial (nome, finalidade, estado_conservacao) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, mascara.getNome());
            stmt.setString(2, mascara.getFinalidade());
            stmt.setString(3, mascara.getEstadoConservacao());
            stmt.executeUpdate();
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    mascara.setId(keys.getInt(1));
                }
            }
        }
    }

    public List<MascaraCerimonial> listarTodos() throws SQLException {
        String sql = "SELECT id, nome, finalidade, estado_conservacao FROM mascara_cerimonial ORDER BY id DESC";
        List<MascaraCerimonial> lista = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                lista.add(new MascaraCerimonial(
                        rs.getInt("id"),
                        rs.getString("nome"),
                        rs.getString("finalidade"),
                        rs.getString("estado_conservacao")
                ));
            }
        }
        return lista;
    }

    public void atualizar(MascaraCerimonial mascara) throws SQLException {
        String sql = "UPDATE mascara_cerimonial SET nome = ?, finalidade = ?, estado_conservacao = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, mascara.getNome());
            stmt.setString(2, mascara.getFinalidade());
            stmt.setString(3, mascara.getEstadoConservacao());
            stmt.setInt(4, mascara.getId());
            stmt.executeUpdate();
        }
    }

    public void excluir(int id) throws SQLException {
        String sql = "DELETE FROM mascara_cerimonial WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }
}
