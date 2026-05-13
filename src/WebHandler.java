import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public class WebHandler implements HttpHandler {
    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();

        if ("POST".equalsIgnoreCase(method)) {
            byte[] requestBytes = exchange.getRequestBody().readAllBytes();
            String rawData = new String(requestBytes, StandardCharsets.UTF_8);

            String xmlContent = "";
            if (rawData.contains("xmlInput=")) {
                String[] parts = rawData.split("xmlInput=");
                if (parts.length > 1) {
                    xmlContent = parts[1];
                    xmlContent = java.net.URLDecoder.decode(xmlContent, StandardCharsets.UTF_8);
                }
            }

            StringBuilder logBuilder = new StringBuilder();
            String statusMessage;
            boolean success = false;

            try {
                // Calling our modularized logic engine
                XmlParser.parse(xmlContent, logBuilder);
                statusMessage = "Parsing finished successfully! XML structure layout is well-formed.";
                success = true;
            } catch (Exception e) {
                statusMessage = "XML Structural Syntax Error: " + e.getMessage();
            }

            // Requesting view UI from rendering layout template class
            String responseHtml = HtmlTemplate.getResultHtml(xmlContent, logBuilder.toString(), statusMessage, success);
            sendHtmlResponse(exchange, responseHtml);

        } else {
            String responseHtml = HtmlTemplate.getIndexHtml("", "", "", false, false);
            sendHtmlResponse(exchange, responseHtml);
        }
    }

    private void sendHtmlResponse(HttpExchange exchange, String html) throws IOException {
        byte[] responseBytes = html.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
        exchange.sendResponseHeaders(200, responseBytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(responseBytes);
        }
    }
}
