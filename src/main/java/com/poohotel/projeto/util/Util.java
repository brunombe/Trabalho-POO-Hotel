package com.poohotel.projeto.util;

import corejava.Console;

import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;

public class Util {
    private static final Locale locale = Locale.of("pt", "BR");
    private static final NumberFormat formatador = NumberFormat.getNumberInstance(locale);
    private static final NumberFormat formatadorMoeda = NumberFormat.getCurrencyInstance(locale);
    private static final DateTimeFormatter formatadorDataHora = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    static {
        formatador.setMaximumFractionDigits(2);
        formatador.setMinimumFractionDigits(2);
        formatadorMoeda.setMaximumFractionDigits(2);
        formatadorMoeda.setMinimumFractionDigits(2);
    }

    public static String formatarNumero(double valor) {
        return formatador.format(valor);
    }

    public static String formatarMoeda(double valor) {
        return formatadorMoeda.format(valor);
    }

    public static String formatarDataHora(LocalDateTime dataHora) {
        if (dataHora == null) {
            return "-";
        }
        return dataHora.format(formatadorDataHora);
    }

    public static LocalDateTime lerDataHora(String mensagem) {
        while (true) {
            String texto = Console.readLine(mensagem + " (dd/MM/yyyy HH:mm): ");
            try {
                return LocalDateTime.parse(texto.trim(), formatadorDataHora);
            } catch (DateTimeParseException e) {
                System.out.println("Data e hora inválidas. Use o formato dd/MM/yyyy HH:mm.");
            }
        }
    }

    public static LocalDateTime lerDataHoraOuAgora(String mensagem) {
        while (true) {
            String texto = Console.readLine(mensagem + " (dd/MM/yyyy HH:mm ou Enter para agora): ");
            if (texto == null || texto.trim().isEmpty()) {
                return LocalDateTime.now();
            }
            try {
                return LocalDateTime.parse(texto.trim(), formatadorDataHora);
            } catch (DateTimeParseException e) {
                System.out.println("Data e hora inválidas. Use o formato dd/MM/yyyy HH:mm.");
            }
        }
    }
}
