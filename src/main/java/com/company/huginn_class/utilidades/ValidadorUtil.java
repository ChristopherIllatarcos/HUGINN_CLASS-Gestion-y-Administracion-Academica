package com.company.huginn_class.utilidades;

import java.text.NumberFormat;
import java.util.Locale;

public class ValidadorUtil {

    private ValidadorUtil() {
    }

    public static boolean esRutValido(String rut) {
        if (rut == null || rut.isBlank()) {
            return false;
        }
        String limpio = rut.replace(".", "").replace("-", "").trim().toUpperCase();
        if (limpio.length() < 8 || limpio.length() > 9) {
            return false;
        }

        String cuerpoStr = limpio.substring(0, limpio.length() - 1);
        char dvIngresado = limpio.charAt(limpio.length() - 1);

        int cuerpo;
        try {
            cuerpo = Integer.parseInt(cuerpoStr);
        } catch (NumberFormatException e) {
            return false;
        }

        char dvCalculado = calcularDigitoVerificador(cuerpo);
        return dvIngresado == dvCalculado;
    }

    public static String formatearRut(String rut) {
        if (rut == null || rut.isBlank()) {
            return "";
        }
        String limpio = rut.replace(".", "").replace("-", "").trim().toUpperCase();
        if (limpio.length() < 2) {
            return limpio;
        }

        String cuerpoStr = limpio.substring(0, limpio.length() - 1);
        String dv = limpio.substring(limpio.length() - 1);

        try {
            long cuerpo = Long.parseLong(cuerpoStr);
            NumberFormat nf = NumberFormat.getInstance(new Locale("es", "CL"));
            return nf.format(cuerpo) + "-" + dv;
        } catch (NumberFormatException e) {
            return rut.trim().toUpperCase();
        }
    }

    private static char calcularDigitoVerificador(int rut) {
        int m = 0;
        int s = 1;
        while (rut != 0) {
            s = (s + rut % 10 * (9 - m++ % 6)) % 11;
            rut /= 10;
        }
        return (char) (s != 0 ? s + 47 : 75);
    }

    public static boolean esNotaValida(double nota) {
        return nota >= 1.0 && nota <= 7.0;
    }

    public static Double parsearNota(String texto) {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        try {
            double valor = Double.parseDouble(texto.trim().replace(",", "."));
            return esNotaValida(valor) ? Math.round(valor * 10.0) / 10.0 : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static boolean esTextoVacio(String texto) {
        return texto == null || texto.trim().isEmpty();
    }
}