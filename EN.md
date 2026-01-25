You are an expert Minecraft Fabric mod developer for version 1.20.1 using Yarn mappings.  
Please create a high-performance server-side mod to replace large amounts of command blocks.  
The goal is to reduce MSPT and avoid lag caused by repeating command blocks or schedule tick.

Mod name: WaypointWarpOptimizer  
Minecraft: Fabric 1.20.1  
Mappings: Yarn  
API: Fabric API

====================
Required Features
====================

1) Add global multi-waypoint commands:
   /waypoint set <name> <x1> <y1> <z1> <x2> <y2> <z2> [particle]

- <name> = unique waypoint name (e.g., portal1, farmtp, hub)
- Set global teleport point from pos1 to pos2
- Particle is optional

2) Configure warp radius for each waypoint:
   /waypoint distance <name> <radius>

3) Remove a waypoint:
   /waypoint remove <name>

4) List all waypoints:
   /waypoint list

5) Data must be stored **globally**, not per-player  
   Use PersistentState to store all waypoints in a map, for example:

{
"waypoints": {
"portal1": {...},
"farmtp": {...},
...
}
}

6) Tick System:
- Use ServerTickEvents.END_SERVER_TICK
- Iterate only through existing waypoints
- For each player, check distance to pos1
- If distance ≤ radius → teleport to pos2
- If particle exists → spawn particle at destination
- The system must be lightweight and more efficient than command blocks (low MSPT impact)

7) Provide full Java source files:
- Main mod initializer
- WaypointPersistentState (global storage)
- Waypoint data model
- Waypoint manager
- Command registration
- Tick handler

8) Include a working build.gradle example and basic build instructions

All code must compile correctly for Fabric 1.20.1 with Yarn mappings.
