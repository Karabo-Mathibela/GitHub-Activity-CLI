package com.example.EventPulseSprintSeries;

public class EventPulseFormatter {

    public String formatEvent(GitHubEvent event){
        String timestamp = event.getCreatedAt();
        String repoName = event.getRepo().getName();

        String action = switch(event.getType()) {
            case "PushEvent" -> "Pushed commits to " + repoName;
            case "WatchEvent" -> "Starred " + repoName;
            case "IssueEvent" -> "Opened/closed issue in " + repoName;
            case "CreateEvent" -> "Created a branch/tag in " + repoName;
            case "DeleteEvent" -> "deleted a branch/tag in " + repoName;
            case "IssueCommentEvent" -> "Commented on issue in " + repoName;
            case "PullRequestEvent" -> "Opened/closed pull request in " + repoName;
            case "PullRequestReviewEvent" -> "Reviewed pull request in " + repoName;
            case "ForkEvent" -> "Forked " + repoName;
            default -> "Performed unknown action";
        };

        return "[" + timestamp + "] " + action;

    }
}
