package com.company.huginn_class.dao;

import com.company.huginn_class.conexion.ConexionBD;
import com.company.huginn_class.modelo.Observacion;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ObservacionDAO {

    public int insertar(Observacion obs) throws SQLException {
        String sql = "INSERT INTO observaciones (alumno_id, curso, fecha, categoria, autor, detalle, estado) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, obs.getAlumnoId());
            ps.setString(2, obs.getCurso().trim());
            ps.setDate(3, Date.valueOf(obs.getFecha() != null ? obs.getFecha() : LocalDate.now()));
            ps.setString(4, obs.getCategoria());
            ps.setString(5, obs.getAutor().trim());
            ps.setString(6, obs.getDetalle().trim());
            ps.setString(7, obs.getEstado() != null ? obs.getEstado() : "ABIERTA");

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    obs.setId(id);
                    return id;
                }
            }
        }
        return -1;
    }

    public List<Observacion> listarPorAlumno(int alumnoId) throws SQLException {
        List<Observacion> lista = new ArrayList<>();
        String sql = "SELECT o.id, o.alumno_id, (al.nombre || ' ' || al.apellido) AS nombre_alumno, " +
                     "o.curso, o.fecha, o.categoria, o.autor, o.detalle, o.estado " +
                     "FROM observaciones o " +
                     "JOIN alumnos al ON al.id = o.alumno_id " +
                     "WHERE o.alumno_id = ? " +
                     "ORDER BY o.fecha DESC, o.id DESC";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, alumnoId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearObservacion(rs));
                }
            }
        }
        return lista;
    }

    public boolean cambiarEstado(int observacionId, String nuevoEstado) throws SQLException {
        String sql = "UPDATE observaciones SET estado = ? WHERE id = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, nuevoEstado);
            ps.setInt(2, observacionId);
            return ps.executeUpdate() > 0;
        }
    }

    private Observacion mapearObservacion(ResultSet rs) throws SQLException {
        Observacion o = new Observacion();
        o.setId(rs.getInt("id"));
        o.setAlumnoId(rs.getInt("alumno_id"));
        o.setNombreAlumno(rs.getString("nombre_alumno"));
        o.setCurso(rs.getString("curso"));
        Date f = rs.getDate("fecha");
        if (f != null) {
            o.setFecha(f.toLocalDate());
        }
        o.setCategoria(rs.getString("categoria"));
        o.setAutor(rs.getString("autor"));
        o.setDetalle(rs.getString("detalle"));
        o.setEstado(rs.getString("estado"));
        return o;
    }
}