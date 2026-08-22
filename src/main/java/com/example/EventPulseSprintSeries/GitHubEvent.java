package com.example.EventPulseSprintSeries;

import com.google.gson.JsonElement;
import com.google.gson.annotations.SerializedName;

public class GitHubEvent {
    private String type;
    private String id;

    @SerializedName("created_at")
    private String createdAt;

    private Actor actor;
    private Repo repo;
    private JsonElement payload;

    public static class Actor{
        private String login;

        public String getLogin(){ return login; }
    }

    public static class Repo{
        private String name;

        public String getName(){
            return name;
        }
    }

    public String getType(){
        return type;
    }
    public String getId(){ return id; }
    public String getCreatedAt(){ return createdAt; }
    public Actor getActor(){ return actor; }
    public Repo getRepo(){ return repo; }
    public JsonElement getPayload(){ return payload; }
}
