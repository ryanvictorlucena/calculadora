package backend;
import java.io.IOException;
import java.io.InputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

public class Main {
    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        Funcoes funcoes = new Funcoes();
        server.createContext("api/calcular",  exchange -> handleCalcular(exchange, funcoes));
        server.setExecutor(null);
        server.start();
        System.out.println("Servidor rodando em http://localhost:8080/api/calcular");
    }

    public static void handleCalcular(HttpExchange exchange, Funcoes funcoes) throws IOException {
        Headers responseHeaders = exchange.getResponseHeaders();
        responseHeaders.set("Access-Control-Allow-Origin", "*");
        responseHeaders.set("Access-Control-Allow-Origin", "POST, OPTIONS");
        responseHeaders.set("Access-Control-Allow-Origin", "Content-Type");
        responseHeaders.set("Content-Type", "application/json; charset=UTF-8"); 

        String method = exchange.getRequestMethod();

        if ("OPTIONS".equalsIgnoreCase(method)) {
            exchange.sendResponseHeaders(204, -1);
            return;
        }

        if (!"POST".equalsIgnoreCase(method)) {
            enviarJson(exchange, 405, "{\"erro\":\"Método não permitido. Use o POST.\"}");
            return;
        }
        
        String body;
        try (InputStream is = exchange.getRequestBody()) {
            body = new String(is.readAllBytes(), StandardCharsets.UTF_8);
        }

        try {
            double a = extractNumber(body, "a");
            double b = extractNumber(body, "b");
            String operacao = extractText(body, "operacao");

            double resultado = switch (operacao) {
                case "soma" -> funcoes.soma(a, b);
                case "subtracao" -> funcoes.subtracao(a, b);
                case "multiplicacao" -> funcoes.multiplicacao(a, b);
                case "divisao" -> funcoes.divisao(a, b);
                default -> throw new IllegalArgumentException("Operação inválida: " + operacao);
            };

            String jsonResposta = String.format(Locale.US, "{\"resultado\":%s}", formatNumber(resultado));
            enviarJson(exchange, 200, jsonResposta);
        } catch (IllegalArgumentException e) {
            String msg = escaparJson(e.getMessage());
            enviarJson(exchange, 400, "{\"erro\":\"" + msg + "\"}");
        } catch (Exception e) {
            enviarJson(exchange, 400, "{\"erro\":\"JSON inválido ou campos ausentes.\"}");
        }
    }

    public static void enviarJson(HttpExchange exchange, int status, String json) {

    }

    public static double extractNumber(String json, String key) {
        Matcher m = Pattern.compile("\"" + key + "\"\\a*:\\s*(-?\\d+(?:\\.\\d+)?)").matcher(json);
        if (!m.find()) {
            throw new IllegalArgumentException("Campo númerico ausente ou inválido: " + key);
        }
        return Double.parseDouble(m.group(1));
    }

    public static String extractText(String json, String operacao) {
        
        return "";
    }

    public static double formatNumber(double resultado) {
        return -1;
    }

    public static String escaparJson(String a) {
        return "";
    }
}
