package org.example.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import org.example.MascaraMadeira;
import org.example.db.DatabaseConnection;

public class MascaraMadeiraDAO {

    public void inserir(MascaraMadeira mascara) throws SQLException {
        String sql = "INSERT INTO mascara_madeira (origem, tipo_madeira, altura_cm) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, mascara.getOrigem());
            stmt.setString(2, mascara.getTipoMadeira());
            stmt.setDouble(3, mascara.getAlturaCm());
            stmt.executeUpdate();
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    mascara.setId(keys.getInt(1));
                }
            }
        }
    }

    public List<MascaraMadeira> listarTodos() throws SQLException {
        String sql = "SELECT id, origem, tipo_madeira, altura_cm FROM mascara_madeira ORDER BY id DESC";
        List<MascaraMadeira> lista = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                lista.add(new MascaraMadeira(
                        rs.getInt("id"),
                        rs.getString("origem"),
                        rs.getString("tipo_madeira"),
                        rs.getDouble("altura_cm")
                ));
            }
        }
        return lista;
    }

    public void atualizar(MascaraMadeira mascara) throws SQLException {
        String sql = "UPDATE mascara_madeira SET origem = ?, tipo_madeira = ?, altura_cm = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, mascara.getOrigem());
            stmt.setString(2, mascara.getTipoMadeira());
            stmt.setDouble(3, mascara.getAlturaCm());
            stmt.setInt(4, mascara.getId());
            stmt.executeUpdate();
        }
    }

    public void excluir(int id) throws SQLException {
        String sql = "DELETE FROM mascara_madeira WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }
}
