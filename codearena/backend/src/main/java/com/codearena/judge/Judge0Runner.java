package com.codearena.judge;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/** Executes code in a Judge0 sandbox (isolate: cgroups, no network, resource limits). */
@Component
public class Judge0Runner implements CodeRunner {

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Status(int id, String description) {}
    @JsonIgnoreProperties(ignoreUnknown = true)
    record Result(String stdout, String stderr, String compile_output, String message, Status status, String time, Integer memory) {}

    private final RestClient client;

    public Judge0Runner(@Value("${app.judge.url}") String url, @Value("${app.judge.auth-token}") String token) {
        var f = new SimpleClientHttpRequestFactory();
        f.setConnectTimeout(5_000);
        f.setReadTimeout(60_000);
        var b = RestClient.builder().baseUrl(url).requestFactory(f);
        if (token != null && !token.isBlank()) b.defaultHeader("X-Auth-Token", token);
        this.client = b.build();
    }

    @Override
    public Verdict run(RunRequest r) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("language_id", r.languageId());
        body.put("source_code", b64(r.source()));
        body.put("stdin", b64(r.stdin()));
        body.put("expected_output", b64(r.expected()));
        body.put("cpu_time_limit", r.timeLimitMs() / 1000.0);
        body.put("wall_time_limit", Math.min(20.0, r.timeLimitMs() / 1000.0 * 3 + 2));
        body.put("memory_limit", r.memoryLimitKb());
        Result res;
        try {
            res = client.post().uri("/submissions?base64_encoded=true&wait=true").body(body).retrieve().body(Result.class);
        } catch (RestClientException e) {
            throw new UnavailableException("Judge0 unreachable or errored", e);
        }
        if (res == null || res.status() == null) throw new UnavailableException("Empty Judge0 response", null);

        Integer ms = res.time() == null ? null : (int) Math.round(Double.parseDouble(res.time()) * 1000);
        Outcome o = switch (res.status().id()) {
            case 3 -> Outcome.PASSED;
            case 4 -> Outcome.WRONG_ANSWER;
            case 5 -> Outcome.TIME_LIMIT;
            case 6 -> Outcome.COMPILE_ERROR;
            case 7, 8, 9, 10, 11, 12, 14 -> Outcome.RUNTIME_ERROR;
            case 1, 2 -> throw new UnavailableException("Judge0 returned an unfinished result", null);
            default -> Outcome.INTERNAL_ERROR;
        };
        String err = d(res.stderr());
        if ((err == null || err.isBlank()) && o == Outcome.RUNTIME_ERROR) err = res.status().description();
        return new Verdict(o, d(res.stdout()), err, d(res.compile_output()), ms, res.memory());
    }

    private static String b64(String s) { return Base64.getEncoder().encodeToString((s == null ? "" : s).getBytes(StandardCharsets.UTF_8)); }
    private static String d(String s) { return s == null ? null : new String(Base64.getMimeDecoder().decode(s), StandardCharsets.UTF_8); }
}
