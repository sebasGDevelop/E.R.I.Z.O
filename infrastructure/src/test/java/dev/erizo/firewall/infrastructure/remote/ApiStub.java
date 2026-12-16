package dev.erizo.firewall.infrastructure.remote;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import okhttp3.mockwebserver.Dispatcher;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import okhttp3.mockwebserver.SocketPolicy;

/** A MockWebServer that answers each path with a canned JSON response, for the HTTP adapter tests. */
final class ApiStub implements AutoCloseable {

    private static final Duration SHORT_TIMEOUT = Duration.ofMillis(300);

    private final MockWebServer server = new MockWebServer();
    private final Map<String, MockResponse> responses = new HashMap<>();

    ApiStub() {
        server.setDispatcher(new Dispatcher() {
            @Override
            public MockResponse dispatch(RecordedRequest request) {
                String path = request.getPath().replaceFirst("^/api/v1/", "").replaceFirst("\\?.*", "");
                return responses.getOrDefault(path, problem(404, "not-found", "Nothing found"));
            }
        });
        try {
            server.start();
        } catch (IOException cause) {
            throw new UncheckedIOException(cause);
        }
    }

    static MockResponse json(int status, String body) {
        return new MockResponse().setResponseCode(status).setHeader("Content-Type", "application/json").setBody(body);
    }

    static MockResponse problem(int status, String kind, String detail) {
        return new MockResponse().setResponseCode(status).setHeader("Content-Type", "application/problem+json")
                .setBody("{\"type\":\"/problems/" + kind + "\",\"title\":\"t\",\"status\":" + status
                        + ",\"detail\":\"" + detail + "\",\"instance\":\"/x\"}");
    }

    ApiStub answer(String path, MockResponse response) {
        responses.put(path, response);
        return this;
    }

    ApiStub answer(String path, String body) {
        return answer(path, json(200, body));
    }

    /** Makes the path accept the request and never answer it. */
    ApiStub silent(String path) {
        return answer(path, new MockResponse().setSocketPolicy(SocketPolicy.NO_RESPONSE));
    }

    ApiClient client() {
        return new ApiClient(server.url("/api/v1").toString());
    }

    /** A client that gives up on a request after a fraction of a second. */
    ApiClient impatientClient() {
        return new ApiClient(server.url("/api/v1").toString(), TrustStores.systemDefault(), SHORT_TIMEOUT);
    }

    RecordedRequest takeRequest() {
        try {
            return server.takeRequest();
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(interrupted);
        }
    }

    @Override
    public void close() throws IOException {
        server.shutdown();
    }
}
