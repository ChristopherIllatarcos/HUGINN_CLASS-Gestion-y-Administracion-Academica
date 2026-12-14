package com.company.huginn_class.modelo;

import java.time.LocalDate;

public class Asistencia {

    private int id;
    private int alumnoId;
    private String nombreAlumno;
    private String curso;
    private LocalDate fecha;
    private String estado; // PRESENTE, AUSENTE, ATRASO, JUSTIFICADO
    private String observacion;

    public Asistencia() {
    }

    public Asistencia(int id, int alumnoId, String nombreAlumno, String curso,
                      LocalDate fecha, String estado, String observacion) {
        this.id = id;
        this.alumnoId = alumnoId;
        this.nombreAlumno = nombreAlumno;
        this.curso = curso;
        this.fecha = fecha;
        this.estado = estado;
        this.observacion = observacion;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getAlumnoId() {
        return alumnoId;
    }

    public void setAlumnoId(int alumnoId) {
        this.alumnoId = alumnoId;
    }

    public String getNombreAlumno() {
        return nombreAlumno;
    }

    public void setNombreAlumno(String nombreAlumno) {
        this.nombreAlumno = nombreAlumno;
    }

    public String getCurso() {
        return curso;
    }

    public void setCurso(String curso) {
        this.curso = curso;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getObservacion() {
        return observacion;
    }

    public void setObservacion(String observacion) {
        this.observacion = observacion;
    }
}