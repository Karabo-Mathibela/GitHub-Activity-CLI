# GitHub Activity CLI

A command-line tool that fetches and displays GitHub user activity. This current version displays only the top 10 recent events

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
**Ouput example:**
```bash
Recent Activity for torvalds (10 event(s))

1. [2026-08-19T19:53:10Z] Pushed commits to torvalds/linux
2. [2026-08-19T18:39:34Z] Pushed commits to torvalds/linux
3. [2026-08-19T17:15:26Z] Pushed commits to torvalds/linux
4. [2026-08-19T15:51:50Z] Pushed commits to torvalds/linux
5. [2026-08-19T02:54:48Z] Pushed commits to torvalds/linux
6. [2026-08-19T02:32:10Z] Pushed commits to torvalds/linux
7. [2026-08-19T01:09:38Z] Pushed commits to torvalds/linux
8. [2026-08-18T22:00:43Z] Pushed commits to torvalds/linux
9. [2026-08-18T19:13:22Z] Pushed commits to torvalds/linux
10. [2026-08-18T17:07:37Z] Pushed commits to torvalds/GuitarPedal
```
