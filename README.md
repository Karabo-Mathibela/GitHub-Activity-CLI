# GitHub Activity CLI

A command-line tool that fetches and displays GitHub user activity.

## Project Status

### Sprint 0 — Basic Event Routing ✅ Complete

**What works:**
- Fetches user's recent GitHub events
- Routes events by type (PushEvent, WatchEvent, etc.)
- Displays formatted output with timestamps

**How to run:**
```bash
mvn clean install
export EVENTPULSE_TOKEN=<your-github-token>
mvn exec:java -Dexec.mainClass="com.example.EventPulseSprintSeries.EventPulseCLI" -Dexec.args="activity torvalds"
```

**Example output:**
