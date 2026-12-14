package com.company.huginn_class.modelo;

import java.time.LocalDate;

public class Nota {

    private int id;
    private int alumnoId;
    private String nombreAlumno;
    private String curso;
    private String asignatura;
    private String evaluacion;
    private double calificacion;
    private double ponderacion; // Ej.: 20.0 para 20%
    private LocalDate fecha;

    public Nota() {
    }

    public Nota(int id, int alumnoId, String nombreAlumno, String curso, String asignatura,
                String evaluacion, double calificacion, double ponderacion, LocalDate fecha) {
        this.id = id;
        this.alumnoId = alumnoId;
        this.nombreAlumno = nombreAlumno;
        this.curso = curso;
        this.asignatura = asignatura;
        this.evaluacion = evaluacion;
        this.calificacion = calificacion;
        this.ponderacion = ponderacion;
        this.fecha = fecha;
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

    public String getAsignatura() {
        return asignatura;
    }

    public void setAsignatura(String asignatura) {
        this.asignatura = asignatura;
    }

    public String getEvaluacion() {
        return evaluacion;
    }

    public void setEvaluacion(String evaluacion) {
        this.evaluacion = evaluacion;
    }

    public double getCalificacion() {
        return calificacion;
    }

    public void setCalificacion(double calificacion) {
        this.calificacion = calificacion;
    }

    public double getPonderacion() {
        return ponderacion;
    }

    public void setPonderacion(double ponderacion) {
        this.ponderacion = ponderacion;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }
}