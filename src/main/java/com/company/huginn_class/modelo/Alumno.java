package com.company.huginn_class.modelo;

public class Alumno {

    private int id;
    private String rut;
    private String nombre;
    private String apellido;
    private String curso;
    private String telefonoApoderado;
    private String correoApoderado;
    private String estado; // ACTIVO, RETIRADO, LICENCIA

    public Alumno() {
    }

    public Alumno(int id, String rut, String nombre, String apellido, String curso,
                  String telefonoApoderado, String correoApoderado, String estado) {
        this.id = id;
        this.rut = rut;
        this.nombre = nombre;
        this.apellido = apellido;
        this.curso = curso;
        this.telefonoApoderado = telefonoApoderado;
        this.correoApoderado = correoApoderado;
        this.estado = estado;
    }

    public String getNombreCompleto() {
        String n = nombre != null ? nombre.trim() : "";
        String a = apellido != null ? apellido.trim() : "";
        return (n + " " + a).trim();
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        this.rut = rut;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getApellido() {
        return apellido;
    }

    public void setApellido(String apellido) {
        this.apellido = apellido;
    }

    public String getCurso() {
        return curso;
    }

    public void setCurso(String curso) {
        this.curso = curso;
    }

    public String getTelefonoApoderado() {
        return telefonoApoderado;
    }

    public void setTelefonoApoderado(String telefonoApoderado) {
        this.telefonoApoderado = telefonoApoderado;
    }

    public String getCorreoApoderado() {
        return correoApoderado;
    }

    public void setCorreoApoderado(String correoApoderado) {
        this.correoApoderado = correoApoderado;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    @Override
    public String toString() {
        return getNombreCompleto() + (rut != null && !rut.isBlank() ? " (" + rut + ")" : "");
    }
}