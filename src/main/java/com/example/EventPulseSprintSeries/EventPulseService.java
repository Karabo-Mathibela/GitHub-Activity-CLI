package com.example.EventPulseSprintSeries;

import com.example.TechFlowSprintSeries.TechApiException;
import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;

public class EventPulseService {
    private static final String BASE_URL = "https://api.github.com";
    private static final  String API_VERSION = "2022-11-28";
    private static final String ACCEPT = "application/vnd.github+json";
    private static final String USER_AGENT = "eventpulse-cli";

    private final HttpClient client;
    private final Gson gson;
    private final String token;

    public EventPulseService(String token){
        this.token = token;
        this.client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();
        this.gson = new Gson();
    }

    public List<Commits> fetchRepoCommits(String username, String repo){
        // Validate username + repo -> send requests -> deserialize

        validateUsername(username);
        validateRepo(repo);

        String fullUrl = BASE_URL + "/repos/" + username + "/" + repo + "/commits";

        // Consider a help method for this repeating step:
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(fullUrl))
                .header("Accept", ACCEPT)
                .header("User-Agent", USER_AGENT)
                .header("Authorization", "Bearer " + token)
                .header("X-GitHub-Api-Version", API_VERSION)
                .GET()
                .timeout(Duration.ofSeconds(10))
                .build();

        HttpResponse<String> response;
        try{
            response = client.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );
            checkRateLimit(response);
            handleResponse(response, username);
        }catch(IOException ex){
            throw new EventPulseApiException("[ERROR] Network error - ", 8);
        }catch(InterruptedException ex){
            Thread.currentThread().interrupt();
            throw new EventPulseApiException("[ERROR] Request interrupted - ", 8);
        }

        try{
            return gson.fromJson(
                    response.body(),
                    new TypeToken<List<Commits>>() {}.getType()
            );
        }catch(JsonSyntaxException ex){
            throw new EventPulseApiException("[ERROR] GitHub repo commits deserialization failed - " + ex.getMessage(), 5);
        }
    }
    public List<GitHubEvent> fetchUserEvents(String username){
        // Validate username -> send request -> deserialize

        validateUsername(username);

        String fullUrl = BASE_URL + "/users/" + username + "/events?per_page=10";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(fullUrl))
                .header("Accept", ACCEPT)
                .header("User-Agent", USER_AGENT)
                .header("Authorization", "Bearer " + token)
                .header("X-GitHub-Api-Version", API_VERSION)
                .GET()
                .timeout(Duration.ofSeconds(10))
                .build();

        HttpResponse<String> response;
        try{
            response = client.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );
            checkRateLimit(response);
            handleResponse(response, username);
        }catch(IOException ex){
            throw new EventPulseApiException("[ERROR] Network error - " + ex.getMessage(), 8);
        }catch(InterruptedException ex){
            Thread.currentThread().interrupt();
            throw new EventPulseApiException("[ERROR] Request interrupted - " + ex.getMessage(), 8);
        }

        try{
            return gson.fromJson(
                    response.body(),
                    new TypeToken<List<GitHubEvent>>() {}.getType()
            );
        }catch(JsonSyntaxException ex){
            throw new EventPulseApiException("[ERROR] GitHub event JSON deserialization error - " + ex.getMessage(), 5);
        }
    }
    private void handleResponse(HttpResponse<String> response, String username){
        int statusCode = response.statusCode();
        switch(statusCode){
            case 200, 304 -> {}
            case 401 -> { throw new EventPulseApiException("[ERROR] Invalid token (" + statusCode + "). Inspect the token", 6); }
            case 403 -> {
                String remaining = response.headers().firstValue("X-RateLimit-Remaining").orElse("Unknown");
                if(remaining.equals("0")){
                    throw new EventPulseApiException("[ERROR] Rate limit exceeded (" + statusCode + ")", 6);
                }else{
                    throw new EventPulseApiException("[ERROR] Access forbidden (" + statusCode + "). Inspect token access permissions", 6);
                }
            }
            case 404 -> { throw new EventPulseApiException("[ERROR] Resource belonging to " + username + " not found (" + statusCode + ")", 5); }
            case 422 -> { throw new EventPulseApiException("[ERROR] Malformed request (" + statusCode + "). Inspect username format", 6); }
            case 500, 502, 503 -> { throw new EventPulseApiException("[ERROR] GitHub server error (" + statusCode + ")", 7); }
            default -> { throw new EventPulseApiException("[ERROR] Unexpected response (" + statusCode + ")", 7); }
        }
    }
    private void checkRateLimit(HttpResponse<String> response){
        response.headers()
                .firstValue("X-RateLimit-Remaining")
                .ifPresent(remaining -> {
                    try{
                        if(Integer.parseInt(remaining) < 10){
                            System.out.println("[WARNING] Only " + remaining + " GitHub API requests remaining this hour");
                        }
                    }catch(NumberFormatException ignored){}
                });
    }
    private void validateUsername(String owner){
        if(owner == null || owner.isEmpty()){
            throw new EventPulseApiException("[ERROR] Username cannot be empty", 4);
        }

        if(owner.length() > 39){
            throw new EventPulseApiException("[ERROR] Username exceeds 39 characters", 4);
        }

        if(!owner.matches("^[a-zA-Z0-9]([a-zA-Z0-9-]*[a-zA-Z0-9])?$")){
            throw new EventPulseApiException("[ERROR] Invalid username format", 4);
        }
    }
    private void validateRepo(String repo){
        if (repo == null || repo.isEmpty()) {
            throw new EventPulseApiException("[ERROR] Repo required", 5);
        }
        if (repo.length() > 100) {
            throw new EventPulseApiException("[ERROR] Repo name too long", 5);
        }
        if (!repo.matches("^[a-zA-Z0-9]([a-zA-Z0-9._-]*[a-zA-Z0-9])?$")) {
            throw new EventPulseApiException("[ERROR] Invalid repo name", 5);
        }
    }
}
