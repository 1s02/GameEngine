# Java 2D Game Engine

**Version 1.0.0**

A lightweight 2D game engine developed from scratch using Java, Swing and Java2D, without external game engine dependencies.

## Features

- Fixed-timestep game loop
- 2D vector mathematics
- Physics simulation with gravity, forces, mass and restitution
- Box and circle collision detection
- Collision triggers
- Sprite rendering and animation
- Camera tracking and zoom
- Keyboard and mouse input management
- UI components and HUDs
- Audio playback, looping and volume control
- Scene management
- Particle systems and continuous emitters
- Tile maps with collision generation and render culling
- Persistent save data
- FPS and UPS monitoring
- Debug collider visualization

## Performance

Preliminary testing on the development machine:

| Objects | Approximate FPS |
|---|---:|
| 100 | 60 |
| 500 | 50 |
| 1,000 | 30+ |

Performance varies depending on hardware, object complexity and collision workload.

## Known Limitations

- Pairwise collision detection
- No rotational physics
- No continuous collision detection
- Basic tile collision generation
- Desktop-only support
- No visual level editor

## Future Development

Version 2.0 will focus on advanced 2D physics, spatial partitioning, improved architecture, gameplay systems and performance optimization.

## Technologies

- Java
- Swing
- Java2D
- Java Sound
- Visual Studio Code