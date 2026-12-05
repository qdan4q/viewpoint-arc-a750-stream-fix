# Viewpoint - Arc A750 Stream Fix

A ZombieBuddy add-on for Project Zomboid 42.22.2 and Project Viewpoint 0.1.7. It addresses a first-person freeze observed on Intel Arc A750 when Viewpoint reused the start of its frame-stream buffer. The add-on rotates the buffer between frames and disables the extra frames Viewpoint draws between regular game frames.

## Requirements

- Project Zomboid 42.22.2
- ZombieBuddy 2.3.4
- Project Viewpoint 0.1.7
- Viewpoint Intel Arc Compatibility Patch 1.0.0

Keep the original ArcPatch enabled. It provides the broader Intel Arc rendering compatibility used by the tested setup.

## Build

Install JDK 25 and make sure `javac` and `jar` are on PATH. Pass the path to the ZombieBuddy JAR from your game installation.

```powershell
.\build.ps1 -ZombieBuddyJar 'C:\path\to\ProjectZomboid\ZombieBuddy.jar'
```

Copy the generated `build/Viewpoint_ArcA750_StreamFix` folder to `%USERPROFILE%\Zomboid\mods`, then enable the add-on. If the earlier Java-agent version is installed, remove its `-javaagent:ViewpointArcFramePacing.jar` launch argument before enabling this add-on.

## Test status

The earlier Java-agent version completed a two-minute test at 2560×1440 on Intel Arc A750, including movement in first person in the save that had previously frozen. This separate ZombieBuddy add-on was built and its Workshop package passed the in-game content validator. Its behavior still needs a separate in-game test.

This repository contains the add-on's source and build files.

Version 1.0.1 no longer checks exact class fingerprints. The add-on still relies on Viewpoint's internal fields and methods. Updates can change their behavior even when their names stay the same.
