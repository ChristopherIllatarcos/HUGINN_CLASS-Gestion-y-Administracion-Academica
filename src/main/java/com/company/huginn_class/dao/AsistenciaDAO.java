package com.company.huginn_class.dao;

import com.company.huginn_class.conexion.ConexionBD;
import com.company.huginn_class.modelo.Asistencia;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class AsistenciaDAO {

    public void guardarOActualizar(Asistencia asistencia) throws SQLException {
        String sql = "INSERT INTO asistencias (alumno_id, curso, fecha, estado, observacion) " +
                     "VALUES (?, ?, ?, ?, ?) " +
                     "ON CONFLICT (alumno_id, fecha) DO UPDATE SET " +
                     "curso = EXCLUDED.curso, " +
                     "estado = EXCLUDED.estado, " +
                     "observacion = EXCLUDED.observacion";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, asistencia.getAlumnoId());
            ps.setString(2, asistencia.getCurso().trim());
            ps.setDate(3, Date.valueOf(asistencia.getFecha()));
            ps.setString(4, asistencia.getEstado());
            ps.setString(5, asistencia.getObservacion());
            ps.executeUpdate();
        }
    }

    public List<Asistencia> listarPorCursoYFecha(String curso, LocalDate fecha) throws SQLException {
        List<Asistencia> lista = new ArrayList<>();
        String sql = "SELECT a.id, a.alumno_id, (al.nombre || ' ' || al.apellido) AS nombre_alumno, " +
                     "a.curso, a.fecha, a.estado, a.observacion " +
                     "FROM asistencias a " +
                     "JOIN alumnos al ON al.id = a.alumno_id " +
                     "WHERE a.curso = ? AND a.fecha = ? " +
                     "ORDER BY al.apellido ASC, al.nombre ASC";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, curso.trim());
            ps.setDate(2, Date.valueOf(fecha));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearAsistencia(rs));
                }
            }
        }
        return lista;
    }

    public List<Asistencia> listarPorAlumno(int alumnoId) throws SQLException {
        List<Asistencia> lista = new ArrayList<>();
        String sql = "SELECT a.id, a.alumno_id, (al.nombre || ' ' || al.apellido) AS nombre_alumno, " +
                     "a.curso, a.fecha, a.estado, a.observacion " +
                     "FROM asistencias a " +
                     "JOIN alumnos al ON al.id = a.alumno_id " +
                     "WHERE a.alumno_id = ? " +
                     "ORDER BY a.fecha DESC";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, alumnoId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearAsistencia(rs));
                }
            }
        }
        return lista;
    }

    public double calcularPorcentajeAsistencia(int alumnoId) throws SQLException {
        String sql = "SELECT " +
                     "COUNT(*) AS total, " +
                     "COUNT(*) FILTER (WHERE estado IN ('PRESENTE', 'JUSTIFICADO')) AS cubiertos " +
                     "FROM asistencias WHERE alumno_id = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, alumnoId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int total = rs.getInt("total");
                    if (total == 0) {
                        return 100.0;
                    }
                    int cubiertos = rs.getInt("cubiertos");
                    return Math.round((cubiertos * 1000.0) / total) / 10.0;
                }
            }
        }
        return 100.0;
    }

    private Asistencia mapearAsistencia(ResultSet rs) throws SQLException {
        Asistencia a = new Asistencia();
        a.setId(rs.getInt("id"));
        a.setAlumnoId(rs.getInt("alumno_id"));
        a.setNombreAlumno(rs.getString("nombre_alumno"));
        a.setCurso(rs.getString("curso"));
        Date f = rs.getDate("fecha");
        if (f != null) {
            a.setFecha(f.toLocalDate());
        }
        a.setEstado(rs.getString("estado"));
        a.setObservacion(rs.getString("observacion"));
        return a;
    }
}