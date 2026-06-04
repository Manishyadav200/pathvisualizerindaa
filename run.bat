@echo off
echo Compiling Pathfinding Visualizer...
javac Node.java AlgoBFS.java AlgoDFS.java AlgoDijkstra.java AlgoAStar.java Main.java
if %errorlevel% neq 0 (
    echo.
    echo COMPILE FAILED — Make sure JDK is installed!
    echo Download from: https://www.oracle.com/java/technologies/downloads/
    pause
    exit
)
echo Done! Starting project...
java Main
pause
