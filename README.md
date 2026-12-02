# ProjectHub

Android app (Kotlin, Jetpack Compose, Room) to manage several projects with a hybrid methodology:
**APQP phases + Stage-Gate reviews + Lean tools + PMI PMBOK management items.**

## Features
- Multi-project portfolio dashboard (overall progress, current gate, late tasks)
- Templates: Hybrid (default), APQP, Stage-Gate, Simple. They pre-fill phases (gates), deliverables and dates
- Task list per phase: responsible person, start/due dates, priority, status, completion % (5% steps), notes
- Automatic roll-up: task % -> phase % -> project % -> portfolio %
- Gate review per phase: Go / Hold / Recycle / Kill + notes
- Kanban view with a Lean WIP limit on "Doing"
- Lean tag on tasks (value-added or one of the 8 wastes)
- Risk register (probability x impact score, owner, mitigation)
- Team view: workload and progress per person
- French / English switch (FR | EN pill on the home screen), remembered between launches
- Animated UI: gradient header, progress rings and bars, staggered card entrance, pulsing late badges, risk heat map
- Works offline, data stored locally (Room)

## Get the APK from GitHub
1. Create a GitHub repository and push this folder to the `main` branch.
2. Open the **Actions** tab: the "Build APK" workflow runs on every push (about 5 minutes).
3. Open the finished run and download the **ProjectHub-apk** artifact (a zip containing `ProjectHub.apk`).
4. Copy the APK to your phone and install it (allow "install unknown apps" if asked).

For a permanent download link, push a tag: `git tag v1.0 && git push origin v1.0`.
The APK is then attached to a GitHub Release.

## Build locally
Open the folder in Android Studio and run, or with Gradle 8.9+ and JDK 17:

    gradle assembleDebug

The APK is in `app/build/outputs/apk/debug/`.
