package com.example.EventPulseSprintSeries;

import java.time.Instant;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

public class EventPulseFormatter {

    public static String formatEvent(GitHubEvent event, String token, String repo){
        String timestamp = event.getCreatedAt();
        String username = (event.getActor().getLogin() != null ? event.getActor().getLogin() : "Unknown");

        String action = switch(event.getType()) {
            case "PushEvent" -> {
                EventPulseService service = new EventPulseService(token);
                List<Commits> commits = null;
                // In the event the below statement throws an exception, it will propagate up to the CLI
                commits = service.fetchRepoCommits(username, repo);

                yield "Pushed " + extractCommitCount(commits) + " commit(s) to " + repo;
            }
            case "WatchEvent" -> {
                yield "Starred " + repo;
            }
            case "IssuesEvent" -> {
                yield "Opened/closed issue in " + repo + " (action: " + extractIssueAction(event) + ")";
            }
            case "CreateEvent" -> {
                yield "Created a branch/tag in " + repo;
            }
            case "DeleteEvent" -> {
                yield "Deleted a branch/tag in " + repo;
            }
            case "IssueCommentEvent" -> {
                yield "Commented on issue in " + repo;
            }
            case "PullRequestEvent" -> {
                String prTitle = extractPullRequestTitle(event);
                yield "Opened/Closed pull request in " + repo + " (title: " + prTitle + ")";
            }
            case "PullRequestReviewEvent" -> {
                yield "Reviewed pull request in " + repo;
            }
            case "ForkEvent" -> {
                yield "Forked " + repo;
            }
            default -> {
                yield "Performed unknown action";
            }
        };

        // The following bit of code will extract the date from the timestamp:
        OffsetDateTime rawDate = OffsetDateTime.parse(timestamp);
        LocalDate finalDate = rawDate.toLocalDate();

        return "[" + finalDate + "] " + action;
    }
    public static String categorizeEvent(GitHubEvent event){
        // This new addition will categorize the grouped GitHub event types by specific catgory
        return switch (event.getType()){
            case "PushEvent", "CreateEvent", "DeleteEvent" -> "Development";
            case "PullRequestEvent", "PullRequestReviewEvent", "IssueCommentEvent" -> "Collaboration";
            case "WatchEvent", "ForkEvent" -> "Interest";
            case "IssuesEvent" -> "Discussion";
            default -> "Unknown";
        };
    }
    private static int extractCommitCount(List<Commits> commits){
        // This method's only job is to extract the commit count of particular repository. NOTHING MORE!

        return commits.size();
    }
    private static String extractIssueAction(GitHubEvent event){
        try{
            if(event.getPayload() != null && event.getPayload().isJsonObject()){
                return event.getPayload()
                        .getAsJsonObject()
                        .get("action")
                        .getAsString();
            }
        }catch(Exception ex){}

        return "Unknown";
    }
    private static String extractPullRequestTitle(GitHubEvent event){
        try{
            if(event.getPayload() != null && event.getPayload().isJsonObject()){
                return event.getPayload()
                        .getAsJsonObject()
                        .get("pull_request")
                        .getAsJsonObject()
                        .get("title")
                        .getAsString();
            }
        }catch(Exception ex){}

        return "Unknown";
    }
}
