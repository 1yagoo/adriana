package org.example.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import org.example.PenteadoCurto;
import org.example.db.DatabaseConnection;

public class PenteadoCurtoDAO {

    public void inserir(PenteadoCurto penteado) throws SQLException {
        String sql = "INSERT INTO penteado_curto (cor, textura, comprimento_cm) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, penteado.getCor());
            stmt.setString(2, penteado.getTextura());
            stmt.setDouble(3, penteado.getComprimentoCm());
            stmt.executeUpdate();
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    penteado.setId(keys.getInt(1));
                }
            }
        }
    }

    public List<PenteadoCurto> listarTodos() throws SQLException {
        String sql = "SELECT id, cor, textura, comprimento_cm FROM penteado_curto ORDER BY id DESC";
        List<PenteadoCurto> lista = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                lista.add(new PenteadoCurto(
                        rs.getInt("id"),
                        rs.getString("cor"),
                        rs.getString("textura"),
                        rs.getDouble("comprimento_cm")
                ));
            }
        }
        return lista;
    }

    public void atualizar(PenteadoCurto penteado) throws SQLException {
        String sql = "UPDATE penteado_curto SET cor = ?, textura = ?, comprimento_cm = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, penteado.getCor());
            stmt.setString(2, penteado.getTextura());
            stmt.setDouble(3, penteado.getComprimentoCm());
            stmt.setInt(4, penteado.getId());
            stmt.executeUpdate();
        }
    }

    public void excluir(int id) throws SQLException {
        String sql = "DELETE FROM penteado_curto WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }
}
