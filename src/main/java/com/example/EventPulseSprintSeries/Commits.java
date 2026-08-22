package com.example.EventPulseSprintSeries;

public class Commits {
    private Commit commit;

    public static class Commit {
        private String message;

        public String getMessage(){
            return message;
        }
    }

    public Commit getCommit(){
        return commit;
    }
}
