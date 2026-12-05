package cl.levelup.levelupbackend.util;

import java.util.Locale;

public class ValidarRut {

    public static String normalizar(String rut) {
        return rut == null ? null : rut.trim().replace(".", "").replace("-", "").toUpperCase(Locale.ROOT);
    }

    public static boolean esValido(String rut) {
        String normalizado = normalizar(rut);
        if (normalizado == null || !normalizado.matches("[1-9][0-9]{5,7}[0-9K]")) return false;
        int suma = 0;
        int factor = 2;
        for (int indice = normalizado.length() - 2; indice >= 0; indice--) {
            suma += (normalizado.charAt(indice) - '0') * factor;
            factor = factor == 7 ? 2 : factor + 1;
        }
        int resto = 11 - suma % 11;
        char verificador = resto == 11 ? '0' : resto == 10 ? 'K' : (char) ('0' + resto);
        return normalizado.charAt(normalizado.length() - 1) == verificador;
    }
}
