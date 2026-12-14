package com.company.huginn_class.modelo;

import java.time.LocalDate;

public class Observacion {

    private int id;
    private int alumnoId;
    private String nombreAlumno;
    private String curso;
    private LocalDate fecha;
    private String categoria; // POSITIVA, ACADEMICA, CONVIVENCIA
    private String autor;
    private String detalle;
    private String estado; // ABIERTA, RESUELTA

    public Observacion() {
    }

    public Observacion(int id, int alumnoId, String nombreAlumno, String curso, LocalDate fecha,
                       String categoria, String autor, String detalle, String estado) {
        this.id = id;
        this.alumnoId = alumnoId;
        this.nombreAlumno = nombreAlumno;
        this.curso = curso;
        this.fecha = fecha;
        this.categoria = categoria;
        this.autor = autor;
        this.detalle = detalle;
        this.estado = estado;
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

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public String getAutor() {
        return autor;
    }

    public void setAutor(String autor) {
        this.autor = autor;
    }

    public String getDetalle() {
        return detalle;
    }

    public void setDetalle(String detalle) {
        this.detalle = detalle;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
}