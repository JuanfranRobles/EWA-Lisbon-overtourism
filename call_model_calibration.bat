@echo off
REM Experiment launcher for 10 independent calibration runs
REM Based on GA calibration configuration for the Overtourism EWA model

setlocal EnableDelayedExpansion

REM --- Java and JAR paths ---
set "javaExe=C:\Program Files\Eclipse Adoptium\jdk-25.0.1+8\bin\java.exe"
set "jarFile=OvertourismModel.jar"

REM --- Calibration configuration file and model inputs ---
set "paramsFile=./config/model/Lisbon/config/params_GA_calibration.properties"
set "modelDataFile=./config/model/Lisbon/data/LisbonData.json"

REM --- Base name for outputs ---
set "outputPrefix=CALIB_LISBON_GA"

REM --- 10 independent seeds ---
set "seed[0]=182521213001"
set "seed[1]=866800226917"
set "seed[2]=204702034883"
set "seed[3]=813131485121"
set "seed[4]=269381166293"
set "seed[5]=920638243817"
set "seed[6]=674558308759"
set "seed[7]=541004417593"
set "seed[8]=985267852319"
set "seed[9]=810705904901"

set "lastIndex=9"

echo ========================================
echo STARTING 10 INDEPENDENT CALIBRATION RUNS
echo ========================================
echo.

for /L %%i in (0,1,%lastIndex%) do (
    echo ----------------------------------------
    echo RUN %%i
    echo Seed: !seed[%%i]!
    echo Output: !outputPrefix!_RUN%%i
    echo ----------------------------------------

    "%javaExe%" -jar "%jarFile%" ^
        -paramsFile "%paramsFile%" ^
        -outputFile "!outputPrefix!_RUN%%i" ^
        -modelDataFile "%modelDataFile%" ^
        -seed !seed[%%i]!
)

endlocal
echo.
echo === CALIBRATION RUNS COMPLETED ===
pause