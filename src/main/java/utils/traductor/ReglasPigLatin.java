package utils.traductor;

public class ReglasPigLatin {

    private static final String VOCALES = "aeiouAEIOU";

    public static String traducirPalabras(String palabra) {

        if (palabra == null || palabra.isEmpty()) return palabra;

        if (esVocal(palabra.charAt(0))) {
            return palabra + "way";
        }

        int inicio = 0;

        while (inicio < palabra.length() && !esVocal(palabra.charAt(inicio))) {
            inicio++;
        }

        String consonantes = palabra.substring(0, inicio);
        String resto = palabra.substring(inicio);
        return resto + consonantes + "ay";
    }

    private static boolean esVocal(char c) {
        return VOCALES.indexOf(c) >= 0;
    }

}
