package com.LuizFelip908;

import com.google.gson.Gson;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Scanner;
import java.util.concurrent.atomic.AtomicReference;

public class Main {

    private static final HttpClient CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    private static final Gson GSON = new Gson();

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        System.out.print("Informe o CEP (somente numeros): ");
        String cep = sc.nextLine().trim().replaceAll("\\D", "");

        if (cep.length() != 8) {
            System.out.println("CEP invalido. Informe exatamente 8 digitos.");
            return;
        }

        AtomicReference<ViaCepResponse> resultado = new AtomicReference<>(null);
        AtomicReference<Exception> erro = new AtomicReference<>(null);

        Thread worker = new Thread(() -> {
            try {
                ViaCepResponse resp = buscarCep(cep);
                resultado.set(resp);
            } catch (Exception e) {
                erro.set(e);
            }
        });

        worker.start();

        char[] spinner = {'|', '/', '-', '\\'};
        int i = 0;

        while (worker.isAlive()) {
            System.out.print("\rBuscando CEP na ViaCEP... " + spinner[i % spinner.length]);
            i++;
            try {
                Thread.sleep(120);
            } catch (InterruptedException ignored) {
            }
        }

        System.out.print("\r");
        System.out.println("Busca finalizada.                 ");

        if (erro.get() != null) {
            System.out.println("Erro ao buscar CEP: " + erro.get().getMessage());
            return;
        }

        ViaCepResponse r = resultado.get();
        if (r == null) {
            System.out.println("Resposta vazia.");
            return;
        }

        if (r.erro) {
            System.out.println("CEP nao encontrado na ViaCEP.");
            return;
        }

        System.out.println("Logradouro: " + safe(r.logradouro));
        System.out.println("Bairro: " + safe(r.bairro));
        System.out.println("Cidade: " + safe(r.localidade));
        System.out.println("UF: " + safe(r.uf));
    }

    private static ViaCepResponse buscarCep(String cep) throws Exception {
        String url = "https://viacep.com.br/ws/" + cep + "/json/";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(15))
                .GET()
                .build();

        HttpResponse<String> response = CLIENT.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new RuntimeException("HTTP " + response.statusCode());
        }

        return GSON.fromJson(response.body(), ViaCepResponse.class);
    }

    private static String safe(String s) {
        return (s == null || s.isBlank()) ? "(nao informado)" : s;
    }
}
