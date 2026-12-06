package com.alana;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Main {
    static void main() throws Exception {
        LogParser parser = new LogParser();
        List<String> linhas = Files.readAllLines(Path.of("data/access.log"));
        List<LogEntry> entries = new ArrayList<>(); //guarda os ips válidos

        for(String linha : linhas) {
            LogEntry entry = parser.parse(linha);

            if(entry != null) {
                entries.add(entry); //guarda os logs válidos
            }
        }

        imprimirResumo(linhas, entries);
        imprimirTop3(entries);
        imprimirRotaMaisAcessada(entries);
        gravarNoBanco(entries);
    }

    static void imprimirResumo(List<String> linhas, List<LogEntry> entries) {
        System.out.println("------RESUMO------");
        System.out.println("Quantidade de logs lidos: " + linhas.size());
        System.out.println("Quantidade de logs validos: " + entries.size());
        System.out.println("Quantidade de logs invalidos: " + (linhas.size() - entries.size()));
    }

    static void imprimirTop3(List<LogEntry> entries) {
        List<Map.Entry<String, Integer>> lista = contarErrosPorIp(entries);
        lista.sort((a, b) -> b.getValue() - a.getValue()); //ordena por quantidade de erros

        int limite = Math.min(3, lista.size());
        System.out.println("\n-----TOP 3 IPs COM MAIS ERROS-----");
        for(int i = 0; i < limite; i++) {
            Map.Entry<String, Integer> par = lista.get(i);
            System.out.println((i + 1) + ". " + par.getKey() + " - " + par.getValue() + " erros.");
        }
    }

    private static List<Map.Entry<String, Integer>> contarErrosPorIp(List<LogEntry> entries) {
        Map<String, Integer> errosPorIp = new HashMap<>(); //guarda o ip e a quantidade de erros

        for(LogEntry e : entries) {
            if(e.getStatusCode() >= 400) {
                if(errosPorIp.containsKey(e.getIp())) {
                    errosPorIp.put(e.getIp(), errosPorIp.get(e.getIp()) + 1);
                } else {
                    errosPorIp.put(e.getIp(), 1);
                }
            }
        }

        List<Map.Entry<String, Integer>> lista = new ArrayList<>(errosPorIp.entrySet()); //transforma o hashmap em lista
        return lista;
    }

    static void imprimirRotaMaisAcessada(List<LogEntry> entries) {
        List<Map.Entry<String, Integer>> listaRota = contarAcessosPorRota(entries);
        listaRota.sort((c, d) -> d.getValue() - c.getValue()); //ordenação da lista

        System.out.println("\n-----ROTA MAIS ACESSADA-----");
        if (!listaRota.isEmpty()) {
            Map.Entry<String, Integer> par2 = listaRota.getFirst();
            System.out.println(par2.getKey() + " - " + par2.getValue() + " acessos.");
        }
    }

    private static List<Map.Entry<String, Integer>> contarAcessosPorRota(List<LogEntry> entries) {
        Map<String, Integer> acessosPorRota = new HashMap<>(); //guarda o endpoint e acessos por rota

        for(LogEntry e : entries) {
            if(e.getStatusCode() == 200) {
                if(acessosPorRota.containsKey(e.getEndpoint())) {
                    acessosPorRota.put(e.getEndpoint(), acessosPorRota.get(e.getEndpoint())+ 1);
                } else {
                    acessosPorRota.put(e.getEndpoint(), 1);
                }
            }
        }

        List<Map.Entry<String, Integer>> listaRota = new ArrayList<>(acessosPorRota.entrySet()); //hash em lista
        return listaRota;
    }

    static void gravarNoBanco(List<LogEntry> entries) {
        System.out.println("\n-----GRAVACAO NO BANCO-----");
        LogRepository repo = new LogRepository();

        try (Connection conn = Conexao.conectar()){
            for(LogEntry e : entries) {
                repo.inserir(conn, e);
            }
            System.out.println("Gravados no banco: " + entries.size());
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }
}