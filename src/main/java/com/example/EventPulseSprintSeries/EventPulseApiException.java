package com.example.EventPulseSprintSeries;

public class EventPulseApiException extends RuntimeException {
    private int exitCode;

    public EventPulseApiException(String message, int exitCode){
        super(message);
        this.exitCode = exitCode;
    }

    public int getExitCode(){
        return exitCode;
    }
}
