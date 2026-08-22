package com.example.EventPulseSprintSeries;

import com.example.CodeWatchSprintSeries.CodeWatchApiException;

import java.util.List;

public class EventPulseCLI {

    public static void main(String[] args){

        if(args.length < 1){
            System.err.println("[ERROR] No subcommand found");
            printHelp(System.err);
            System.exit(1);
        }

        if(args[0].equals("--help") || args[0].equals("-h")){
            printHelp(System.out);
            System.exit(0);
        }

        if(args.length > 1 && (args[1].equals("--help") || args[1].equals("-h"))){
            printSpecificHelp(System.out, args[0]);
            System.exit(0);
        }

        String subcommand = args[0].toLowerCase();

        String token = readAndValidateEnvVar("EVENTPULSE_TOKEN");

        switch(subcommand){
            case "activity" -> userEvents(token, args);
            // More case to come
            default -> {
                System.err.println("[ERROR] Unknown subcommand: " + subcommand);
                System.exit(2);
            }
        }
    }
    private static void userEvents(String token, String[] args){
        if(args.length < 3){
            System.err.println("[ERROR] The 'activity' subcommand requires a <username> and <repo>");
            System.exit(4);
        }

        EventPulseService service = new EventPulseService(token);
        String username = args[1], repo = args[2];

        List<GitHubEvent> events;
        try{
            events = service.fetchUserEvents(username);
        }catch(EventPulseApiException ex){
            System.err.println(ex.getMessage());
            System.exit(ex.getExitCode());
            return;
        }

        EventPulseFormatter formatter = new EventPulseFormatter();

        if(events.isEmpty()){
            System.out.println("No recent events found for " + username);
        }else{
            System.out.println("Recent Activity for " + username + " (" + events.size() + " event(s))");
            System.out.println();
            for(int i = 0; i < events.size(); i++){
                System.out.println((i + 1) + ". " + formatter.formatEvent(events.get(i), token, repo));
            }
        }
    }
    private static String readAndValidateEnvVar(String envVar){
        String envVariable =  System.getenv(envVar);

        if(envVariable == null || envVariable.isEmpty()){
            System.err.println(envVar + " is missing");
            System.exit(3);
        }

        return envVariable;
    }
    private static void printHelp(java.io.PrintStream out){
        out.println();
        out.println("Usage: eventpulse-cli <username> [--help]");
        out.println();
        out.println("A small internal CLI that fetches a user's recent GitHub events and displays them in a readable format");
        out.println();
        out.println("Subcommands:");
        out.println("   activity       -> Fires a GET to the GitHub events endpoint");
        out.println();
        out.println("Arguments:");
        out.println("   <username>  -> The username of the GitHub account to be verified");
        out.println();
        out.println("Options:");
        out.println("   --help      -> Prints the CLI help screen");
        out.println();
        out.println("Environment Variables:");
        out.println("   EVENTPULSE_TOKEN    -> Required. Any non-empty string");
        out.println();
        out.println("Exit Codes:");
        out.println("   0   Success");
        out.println("   1   No subcommand");
        out.println("   2   Unknown subcommand");
        out.println("   3   Missing environment variable");
        out.println("   4   Missing or invalid username");
        out.println("   5   User not found or JSON parsing failed");
        out.println("   6   Access denied");
        out.println("   7   Server error");
        out.println("   8   Network error");
        out.println();
        out.println("Examples:");
        out.println("   eventpulse-cli activity Karabo-Mathibela");
        out.println("   eventpulse-cli activity --help");
    }
    private static void printSpecificHelp(java.io.PrintStream out, String subcommand){
        // This approach will allow me to cater for more subcommands as they come

        String description = switch(subcommand){
            case "user" -> "Fires a GET request to the GitHub events endpoint to pull the user's recent events";
            // More cases to follow
            default -> {
                // This default case needs to be modified
                throw new RuntimeException("[ERROR] Unhandled subcommand: " + subcommand);
            }
        };

        String usage = switch(subcommand){
            case "activity" -> "Usage: eventpulse-cli activity <username>";
            // More usage cases to follow
            default -> {
                // This default case needs to be modified
                throw new RuntimeException("[ERROR] Unhandled subcommand: " + subcommand);
            }
        };

        out.println();
        out.println(usage);
        out.println();
        out.println(description);
        out.println();
        out.println("Options:");
        out.println("   --help      -> Prints the subcommand help screen");
        out.println();
        out.println("Environment Variables:");
        out.println("   EVENTPULSE_TOKEN    -> Required. Any non-empty string");
    }
}
