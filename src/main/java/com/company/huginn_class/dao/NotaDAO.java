package com.company.huginn_class.dao;

import com.company.huginn_class.conexion.ConexionBD;
import com.company.huginn_class.modelo.Nota;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class NotaDAO {

    public int insertar(Nota nota) throws SQLException {
        validarNota(nota.getCalificacion());

        String sql = "INSERT INTO notas (alumno_id, curso, asignatura, evaluacion, calificacion, ponderacion, fecha) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, nota.getAlumnoId());
            ps.setString(2, nota.getCurso().trim());
            ps.setString(3, nota.getAsignatura().trim());
            ps.setString(4, nota.getEvaluacion().trim());
            ps.setDouble(5, nota.getCalificacion());
            ps.setDouble(6, nota.getPonderacion());
            ps.setDate(7, Date.valueOf(nota.getFecha() != null ? nota.getFecha() : LocalDate.now()));

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    nota.setId(id);
                    return id;
                }
            }
        }
        return -1;
    }

    public boolean actualizar(Nota nota) throws SQLException {
        validarNota(nota.getCalificacion());

        String sql = "UPDATE notas SET asignatura = ?, evaluacion = ?, calificacion = ?, ponderacion = ?, fecha = ? " +
                     "WHERE id = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, nota.getAsignatura().trim());
            ps.setString(2, nota.getEvaluacion().trim());
            ps.setDouble(3, nota.getCalificacion());
            ps.setDouble(4, nota.getPonderacion());
            ps.setDate(5, Date.valueOf(nota.getFecha() != null ? nota.getFecha() : LocalDate.now()));
            ps.setInt(6, nota.getId());

            return ps.executeUpdate() > 0;
        }
    }

    public List<Nota> listarPorAlumno(int alumnoId) throws SQLException {
        List<Nota> lista = new ArrayList<>();
        String sql = "SELECT n.id, n.alumno_id, (al.nombre || ' ' || al.apellido) AS nombre_alumno, " +
                     "n.curso, n.asignatura, n.evaluacion, n.calificacion, n.ponderacion, n.fecha " +
                     "FROM notas n " +
                     "JOIN alumnos al ON al.id = n.alumno_id " +
                     "WHERE n.alumno_id = ? " +
                     "ORDER BY n.asignatura ASC, n.fecha DESC";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, alumnoId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearNota(rs));
                }
            }
        }
        return lista;
    }

    public double calcularPromedioPonderado(int alumnoId, String asignatura) throws SQLException {
        String sql = "SELECT " +
                     "SUM(calificacion * ponderacion) AS suma_ponderada, " +
                     "SUM(ponderacion) AS suma_pesos " +
                     "FROM notas WHERE alumno_id = ? AND asignatura = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, alumnoId);
            ps.setString(2, asignatura.trim());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    double sumaPesos = rs.getDouble("suma_pesos");
                    if (sumaPesos <= 0.0) {
                        return 0.0;
                    }
                    double promedio = rs.getDouble("suma_ponderada") / sumaPesos;
                    return Math.round(promedio * 10.0) / 10.0;
                }
            }
        }
        return 0.0;
    }

    private void validarNota(double calificacion) {
        if (calificacion < 1.0 || calificacion > 7.0) {
            throw new IllegalArgumentException("La calificación debe estar entre 1.0 y 7.0.");
        }
    }

    private Nota mapearNota(ResultSet rs) throws SQLException {
        Nota n = new Nota();
        n.setId(rs.getInt("id"));
        n.setAlumnoId(rs.getInt("alumno_id"));
        n.setNombreAlumno(rs.getString("nombre_alumno"));
        n.setCurso(rs.getString("curso"));
        n.setAsignatura(rs.getString("asignatura"));
        n.setEvaluacion(rs.getString("evaluacion"));
        n.setCalificacion(rs.getDouble("calificacion"));
        n.setPonderacion(rs.getDouble("ponderacion"));
        Date f = rs.getDate("fecha");
        if (f != null) {
            n.setFecha(f.toLocalDate());
        }
        return n;
    }
}