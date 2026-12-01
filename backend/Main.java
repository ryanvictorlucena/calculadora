package backend;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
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
        HttpServer server = HttpServer.create(new InetSocketAddress(8081), 0);
        Funcoes funcoes = new Funcoes();
        server.createContext("/api/calcular",  exchange -> handleCalcular(exchange, funcoes));
        server.setExecutor(null);
        server.start();
        System.out.println("Servidor rodando em http://localhost:8081/api/calcular");
    }

    public static void handleCalcular(HttpExchange exchange, Funcoes funcoes) throws IOException {
        Headers responseHeaders = exchange.getResponseHeaders();
        responseHeaders.set("Access-Control-Allow-Origin", "*");
        responseHeaders.set("Access-Control-Allow-Methods", "POST, OPTIONS");
        responseHeaders.set("Access-Control-Allow-Headers", "Content-Type");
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
                case "soma" -> Funcoes.soma(a, b);
                case "subtracao" -> Funcoes.subtracao(a, b);
                case "multiplicacao" -> Funcoes.multiplicacao(a, b);
                case "divisao" -> Funcoes.divisao(a, b);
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

    public static void enviarJson(HttpExchange exchange, int status, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    public static double extractNumber(String json, String key) {
        Matcher m = Pattern.compile("\"" + key + "\"\\s*:\\s*(-?\\d+(?:\\.\\d+)?)").matcher(json);
        if (!m.find()) {
            throw new IllegalArgumentException("Campo númerico ausente ou inválido: " + key);
        }
        return Double.parseDouble(m.group(1));
    }

    public static String extractText(String json, String key) {
        Matcher m = Pattern.compile("\"" + key + "\"\\s*:\\s*\"([^\"]+)\"").matcher(json);
        if (!m.find()) {
            throw new IllegalArgumentException("Campo númerico ausente ou inválido: " + key);
        }
        return m.group(1);
    }

    public static String formatNumber(double value) {
        if (value == Math.rint(value) && !Double.isInfinite(value)) {
            return Long.toString((long) value);
        }
        return Double.toString(value);
    }

    public static String escaparJson(String text) {
        if (text == null) {
            return "ERRO";
        }
        return text.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
