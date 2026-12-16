package dev.erizo.firewall.infrastructure.remote;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;
import javax.net.ssl.SSLContext;

/** Sends JSON requests to the API and turns its answers into JSON trees or typed problems. */
public final class ApiClient {

    private static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(2);
    private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(5);
    private static final int FIRST_SERVER_ERROR = 500;
    private static final int FIRST_CLIENT_ERROR = 400;
    private static final String JSON = "application/json";
    private static final int PAGE_SIZE = 100;

    private final URI baseUri;
    private final HttpClient http;
    private final Duration requestTimeout;
    private final Optional<Supplier<String>> accessToken;
    private final ObjectMapper objectMapper = new ObjectMapper();

    /** A client for the API rooted at the given base URL that trusts the JVM's default certificates. */
    public ApiClient(String baseUrl) {
        this(baseUrl, TrustStores.systemDefault());
    }

    /** A client for the API rooted at the given base URL, such as https://localhost:8443/api/v1. */
    public ApiClient(String baseUrl, SSLContext tls) {
        this(baseUrl, tls, REQUEST_TIMEOUT);
    }

    /** A client for the API at the base URL that gives up on any request taking longer than the timeout. */
    public ApiClient(String baseUrl, SSLContext tls, Duration requestTimeout) {
        this.baseUri = URI.create(baseUrl.endsWith("/") ? baseUrl : baseUrl + "/");
        this.http = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_1_1)
                .connectTimeout(CONNECT_TIMEOUT)
                .sslContext(tls)
                .build();
        this.requestTimeout = requestTimeout;
        this.accessToken = Optional.empty();
    }

    private ApiClient(URI baseUri, HttpClient http, Duration requestTimeout, Supplier<String> accessToken) {
        this.baseUri = baseUri;
        this.http = http;
        this.requestTimeout = requestTimeout;
        this.accessToken = Optional.of(accessToken);
    }

    /** A client for the same API that sends the supplied access token as a bearer token with every request. */
    public ApiClient withAccessToken(Supplier<String> token) {
        return new ApiClient(baseUri, http, requestTimeout, token);
    }

    /** Reads the resource at the path below the base URL. */
    public JsonNode get(String path) {
        return send(request(path).GET());
    }

    /** Reads every item of a paginated collection, page by page. */
    public List<JsonNode> getAll(String path) {
        List<JsonNode> items = new ArrayList<>();
        int page = 0;
        int totalPages;
        do {
            JsonNode body = get(path + (path.contains("?") ? "&" : "?") + "page=" + page + "&size=" + PAGE_SIZE);
            body.path("content").forEach(items::add);
            totalPages = body.path("totalPages").asInt(0);
            page++;
        } while (page < totalPages);
        return List.copyOf(items);
    }

    /** A value made safe to use as one path segment or query value. */
    public static String encoded(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8).replace("+", "%20");
    }

    /** Posts a JSON body with the given headers and reads the answer. */
    public JsonNode post(String path, Object body, Map<String, String> headers) {
        HttpRequest.Builder request = request(path)
                .header("Content-Type", JSON)
                .POST(HttpRequest.BodyPublishers.ofString(write(body)));
        headers.forEach(request::header);
        return send(request);
    }

    /** Deletes the resource at the path. */
    public void delete(String path) {
        send(request(path).DELETE());
    }

    private HttpRequest.Builder request(String path) {
        String relative = path.startsWith("/") ? path.substring(1) : path;
        HttpRequest.Builder request = HttpRequest.newBuilder(baseUri.resolve(relative))
                .timeout(requestTimeout)
                .header("Accept", JSON);
        accessToken.ifPresent(token -> request.header("Authorization", "Bearer " + token.get()));
        return request;
    }

    private JsonNode send(HttpRequest.Builder request) {
        HttpResponse<String> response = exchange(request.build());
        if (response.statusCode() >= FIRST_SERVER_ERROR) {
            throw new ApiUnavailableException("The API failed with status " + response.statusCode());
        }
        JsonNode body = read(response.body());
        if (response.statusCode() >= FIRST_CLIENT_ERROR) {
            throw new ApiProblemException(response.statusCode(), body.path("type").asText(""),
                    body.path("detail").asText("The API refused the request"));
        }
        return body;
    }

    private HttpResponse<String> exchange(HttpRequest request) {
        try {
            return http.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException unreachable) {
            throw new ApiUnavailableException("The API at " + baseUri + " cannot be reached", unreachable);
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            throw new ApiUnavailableException("The request to the API was interrupted", interrupted);
        }
    }

    private JsonNode read(String body) {
        if (body == null || body.isBlank()) {
            return objectMapper.createObjectNode();
        }
        try {
            return objectMapper.readTree(body);
        } catch (JsonProcessingException garbled) {
            throw new ApiUnavailableException("The API answered with something that is not JSON", garbled);
        }
    }

    private String write(Object body) {
        try {
            return objectMapper.writeValueAsString(body);
        } catch (JsonProcessingException cause) {
            throw new IllegalArgumentException("The request body cannot be written as JSON", cause);
        }
    }

}
