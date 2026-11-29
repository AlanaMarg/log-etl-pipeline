package com.alana;

import java.time.DateTimeException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class LogParser {

    private static final DateTimeFormatter FORMATO =
            DateTimeFormatter.ofPattern("dd/MMM/yyyy:HH:mm:ss Z", Locale.ENGLISH);

    public LogEntry parse(String linha) {
        Pattern padrao = Pattern.compile("^(\\S+) \\S+ \\S+ \\[([^]]+)] \"(\\S+) (\\S+)[^\"]*\" (\\d{3})"); //cria o molde da regex
        Matcher matcher = padrao.matcher(linha);

        if(matcher.find()) {
            try {
                String ip = matcher.group(1);
                LocalDateTime time = LocalDateTime.parse(matcher.group(2), FORMATO);
                String method = matcher.group(3);
                String endpoint = matcher.group(4);
                int statusCode = Integer.parseInt(matcher.group(5));

                return new LogEntry(ip, time, method, endpoint, statusCode);
            } catch (DateTimeException e) {
                return null;
            }
        }

        return null;
    }
}
