package com.company.huginn_class.dao;

import com.company.huginn_class.conexion.ConexionBD;
import com.company.huginn_class.modelo.Alumno;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class AlumnoDAO {

    public List<Alumno> listarTodos() throws SQLException {
        List<Alumno> lista = new ArrayList<>();
        String sql = "SELECT id, rut, nombre, apellido, curso, telefono_apoderado, correo_apoderado, estado " +
                     "FROM alumnos ORDER BY curso ASC, apellido ASC, nombre ASC";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapearAlumno(rs));
            }
        }
        return lista;
    }

    public List<Alumno> buscarPorCursoYTexto(String curso, String filtroTexto) throws SQLException {
        List<Alumno> lista = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT id, rut, nombre, apellido, curso, telefono_apoderado, correo_apoderado, estado " +
                "FROM alumnos WHERE 1=1 "
        );

        List<Object> params = new ArrayList<>();

        if (curso != null && !curso.isBlank() && !"TODOS".equalsIgnoreCase(curso.trim())) {
            sql.append("AND curso = ? ");
            params.add(curso.trim());
        }

        if (filtroTexto != null && !filtroTexto.isBlank()) {
            String patron = "%" + filtroTexto.trim().toLowerCase() + "%";
            sql.append("AND (LOWER(rut) LIKE ? OR LOWER(nombre) LIKE ? OR LOWER(apellido) LIKE ?) ");
            params.add(patron);
            params.add(patron);
            params.add(patron);
        }

        sql.append("ORDER BY apellido ASC, nombre ASC");

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearAlumno(rs));
                }
            }
        }
        return lista;
    }

    public List<String> listarCursos() throws SQLException {
        List<String> cursos = new ArrayList<>();
        String sql = "SELECT DISTINCT curso FROM alumnos WHERE curso IS NOT NULL AND TRIM(curso) <> '' ORDER BY curso ASC";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                cursos.add(rs.getString("curso"));
            }
        }
        return cursos;
    }

    public int insertar(Alumno alumno) throws SQLException {
        String sql = "INSERT INTO alumnos (rut, nombre, apellido, curso, telefono_apoderado, correo_apoderado, estado) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, alumno.getRut().trim());
            ps.setString(2, alumno.getNombre().trim());
            ps.setString(3, alumno.getApellido().trim());
            ps.setString(4, alumno.getCurso().trim());
            ps.setString(5, alumno.getTelefonoApoderado());
            ps.setString(6, alumno.getCorreoApoderado());
            ps.setString(7, alumno.getEstado() != null ? alumno.getEstado() : "ACTIVO");

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int idGenerado = keys.getInt(1);
                    alumno.setId(idGenerado);
                    return idGenerado;
                }
            }
        }
        return -1;
    }

    public boolean actualizar(Alumno alumno) throws SQLException {
        String sql = "UPDATE alumnos SET rut = ?, nombre = ?, apellido = ?, curso = ?, " +
                     "telefono_apoderado = ?, correo_apoderado = ?, estado = ? WHERE id = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, alumno.getRut().trim());
            ps.setString(2, alumno.getNombre().trim());
            ps.setString(3, alumno.getApellido().trim());
            ps.setString(4, alumno.getCurso().trim());
            ps.setString(5, alumno.getTelefonoApoderado());
            ps.setString(6, alumno.getCorreoApoderado());
            ps.setString(7, alumno.getEstado());
            ps.setInt(8, alumno.getId());

            return ps.executeUpdate() > 0;
        }
    }

    public boolean cambiarEstado(int alumnoId, String nuevoEstado) throws SQLException {
        String sql = "UPDATE alumnos SET estado = ? WHERE id = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, nuevoEstado);
            ps.setInt(2, alumnoId);
            return ps.executeUpdate() > 0;
        }
    }

    private Alumno mapearAlumno(ResultSet rs) throws SQLException {
        Alumno a = new Alumno();
        a.setId(rs.getInt("id"));
        a.setRut(rs.getString("rut"));
        a.setNombre(rs.getString("nombre"));
        a.setApellido(rs.getString("apellido"));
        a.setCurso(rs.getString("curso"));
        a.setTelefonoApoderado(rs.getString("telefono_apoderado"));
        a.setCorreoApoderado(rs.getString("correo_apoderado"));
        a.setEstado(rs.getString("estado"));
        return a;
    }
}