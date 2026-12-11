package cesur.dam.g1.services;

import cesur.dam.g1.models.MascotaJson;
import cesur.dam.g1.models.VisitaJson;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class JdbcService {

    private static final String URL = "jdbc:mysql://localhost:3308/veterinaria";
    private static final String USER = "root";
    private static final String PASSWORD = "pwd";

    public int importarMascotas(List<MascotaJson> mascotas) throws SQLException {
        int insertadas = 0;

        try (Connection con = DriverManager.getConnection(URL, USER, PASSWORD)) {
            con.setAutoCommit(false);
            try {
                for (MascotaJson m : mascotas) {
                    if (existe(con, m)) {
                        continue;
                    }
                    int id = insertarMascota(con, m);
                    for (VisitaJson v : m.visitas()) {
                        insertarVisita(con, id, v.fecha(), v.motivo(), v.importe());
                    }
                    insertadas++;
                }
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
        return insertadas;
    }

    public void registrarVisita(int idMascota, LocalDate fecha, String motivo, BigDecimal importe) throws SQLException {
        try (Connection con = DriverManager.getConnection(URL, USER, PASSWORD)) {
            con.setAutoCommit(false);
            try {
                insertarVisita(con, idMascota, fecha, motivo, importe);

                // Alternativa: MAX(fecha) para no retroceder si la visita es anterior a la última
                try (PreparedStatement ps = con.prepareStatement(
                        "UPDATE mascota SET ultima_visita = ? WHERE id = ?")) {
                    ps.setDate(1, Date.valueOf(fecha));
                    ps.setInt(2, idMascota);
                    ps.executeUpdate();
                }
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    public Map<Integer, BigDecimal> facturacionPorMascota() throws SQLException {
        Map<Integer, BigDecimal> facturacion = new LinkedHashMap<>();
        String sql = "SELECT m.id, COALESCE(SUM(v.importe), 0) AS total "
                + "FROM mascota m LEFT JOIN visita v ON v.mascota_id = m.id "
                + "GROUP BY m.id ORDER BY m.id";

        try (Connection con = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                facturacion.put(rs.getInt("id"), rs.getBigDecimal("total"));
            }
        }
        return facturacion;
    }

    // Alternativa: UNIQUE(nombre, nombre_dueno) en la tabla e INSERT IGNORE
    private boolean existe(Connection con, MascotaJson m) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT COUNT(*) FROM mascota WHERE nombre = ? AND nombre_dueno = ?")) {
            ps.setString(1, m.nombre());
            ps.setString(2, m.nombreDueno());
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    private int insertarMascota(Connection con, MascotaJson m) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
                "INSERT INTO mascota (nombre, especie, fecha_nacimiento, nombre_dueno, telefono_dueno, ultima_visita) "
                        + "VALUES (?, ?, ?, ?, ?, ?)", Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, m.nombre());
            ps.setString(2, m.especie());
            ps.setObject(3, m.fechaNacimiento());
            ps.setString(4, m.nombreDueno());
            ps.setString(5, m.telefonoDueno());
            ps.setObject(6, m.ultimaVisita());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        }
    }

    private void insertarVisita(Connection con, int idMascota, LocalDate fecha, String motivo, BigDecimal importe) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
                "INSERT INTO visita (fecha, motivo, importe, mascota_id) VALUES (?, ?, ?, ?)")) {
            ps.setDate(1, Date.valueOf(fecha));
            ps.setString(2, motivo);
            ps.setBigDecimal(3, importe);
            ps.setInt(4, idMascota);
            ps.executeUpdate();
        }
    }
}