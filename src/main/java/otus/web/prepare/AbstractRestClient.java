package otus.web.prepare;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpConnectTimeoutException;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;

import org.openqa.selenium.json.Json;

public abstract class AbstractRestClient {

    private static final int CONNECT_ATTEMPTS = 3;

    private final String apiBaseUrl = System.getProperty("api.base.url");
    private final HttpClient sharedClient;

    protected AbstractRestClient() {
        this(null);
    }

    protected AbstractRestClient(HttpClient sharedClient) {
        this.sharedClient = sharedClient;
    }

    protected HttpResponse<String> post(String path, String body) throws IOException, InterruptedException {
        return post(path, body, null);
    }

    private HttpResponse<String> post(String path, String body, String token)
            throws IOException, InterruptedException {
        HttpRequest.Builder request = HttpRequest.newBuilder()
                .uri(URI.create(apiBaseUrl + path))
                .timeout(Duration.ofSeconds(20))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body));
        if (token != null) {
            request.header("Authorization", "Bearer " + token);
        }

        HttpRequest httpRequest = request.build();
        if (sharedClient != null) {
            return send(sharedClient, httpRequest);
        }
        try (HttpClient client = HttpClient.newHttpClient()) {
            return send(client, httpRequest);
        }
    }

    private HttpResponse<String> send(HttpClient client, HttpRequest request)
            throws IOException, InterruptedException {
        for (int attempt = 1; ; attempt++) {
            try {
                return client.send(request, HttpResponse.BodyHandlers.ofString());
            } catch (HttpConnectTimeoutException exception) {
                if (attempt == CONNECT_ATTEMPTS) {
                    throw exception;
                }
            }
        }
    }

    protected String postJson(String path, Map<String, ?> payload, String token)
            throws IOException, InterruptedException {
        HttpResponse<String> response = post(path, new Json().toJson(payload), token);
        int status = response.statusCode();
        if (status < 200 || status >= 300) {
            throw new IOException("POST " + path + " завершился с HTTP " + status);
        }
        return response.body();
    }

    protected String requiredString(String body, String field) throws IOException {
        Map<?, ?> response = new Json().toType(body, Map.class);
        Object value = response.get(field);
        if (value instanceof String text && !text.isBlank()) {
            return text;
        }
        throw new IOException("В ответе API отсутствует строковое поле " + field);
    }
}
