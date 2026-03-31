@echo off
REM Experiment launcher for Overtourism EWA model: SA

setlocal EnableDelayedExpansion

REM --- Central arrays for SA ---
set "output[0]=T_DELTA_PHI_SA"& set "saopt[0]=-SA_T_DELTA_PHI"
set "output[1]=ALPHA_DELTA_SA"& set "saopt[1]=-SA_ALPHA_DELTA"
set "output[2]=ALPHA_DELTA_PHI_SA"& set "saopt[2]=-SA_ALPHA_DELTA_PHI"

set "lastIndex=2"

REM --- EXPERIMENT DEFINITION ---
set "exp_modelFile[0]=./config/model/Theoretical/config/params_4900agents_REGULAR_Moore_nbhd_6Districts_Concentric_Ring.properties"
set "exp_modelData[0]=./config/model/Theoretical/data/Six_Districts_Concentric.json"
set "exp_suffix[0]=SC_1"
set "exp_districts[0]=6_D"

set "numExperiments=1"

:: SA experiments over delta and phi with alpha = 1

REM --- SA for alpha = 1 (100% of the attraction is affected by economic pressure) ---
echo !output[0]!_!exp_districts[0]!_!exp_suffix[0]! ^<-- !saopt[0]!
echo "SA for alpha = 1"

"C:\Program Files\Eclipse Adoptium\jdk-25.0.1+8\bin\java.exe" -jar "OvertourismModel.jar" ^
    -paramsFile "!exp_modelFile[0]!" ^
    -outputFile "!output[0]!_!exp_districts[0]!_!exp_suffix[0]!_E" ^
    -modelDataFile "!exp_modelData[0]!" ^
    -MCRuns 30 ^
    -alpha 1.0 ^
    -delta 1.0 ^
    -phi 0.0 ^
    -STmutProb 0.0 ^
    -numMigrationAlternatives 12 ^
    -satisfactionThreshold 4 ^
    -initialAttraction 1.0 ^
    -moveOnlyLT true ^
    -considerSameOwner true ^
    -speedOfMigration 1.0 ^
    -outputLattice false ^
    -outputLatticeStep 6 ^
    -metricsActive true ^
    -metricsVerbose false ^
    -metricsTimeStep 6 ^
    -statsVerbose false ^
    -modelEvaluation false ^
    -printFitness false ^
    -periodicity MONTHLY ^
    -theoreticalModel true ^
    !saopt[0]!
echo.

:: SA experiments over delta and phi with alpha = 0
REM --- SA for alpha = 0 (100% of the attraction is affected by tourist pressure) ---
echo !output[0]!_!exp_districts[0]!_!exp_suffix[0]! ^<-- !saopt[0]!
echo "SA for alpha = 0" 
"C:\Program Files\Eclipse Adoptium\jdk-25.0.1+8\bin\java.exe" -jar "OvertourismModel.jar" ^
    -paramsFile "!exp_modelFile[0]!" ^
    -outputFile "!output[0]!_!exp_districts[0]!_!exp_suffix[0]!_U" ^
    -modelDataFile "!exp_modelData[0]!" ^
    -MCRuns 30 ^
    -alpha 0.0 ^
    -delta 1.0 ^
    -phi 0.0 ^
    -STmutProb 0.0 ^
    -numMigrationAlternatives 12 ^
    -satisfactionThreshold 4 ^
    -initialAttraction 1.0 ^
    -moveOnlyLT true ^
    -considerSameOwner true ^
    -speedOfMigration 1.0 ^
    -outputLattice false ^
    -outputLatticeStep 6 ^
    -metricsActive true ^
    -metricsVerbose false ^
    -metricsTimeStep 6 ^
    -statsVerbose false ^
    -modelEvaluation false ^
    -printFitness false ^
    -periodicity MONTHLY ^
    -theoreticalModel true ^
    !saopt[0]!
echo.

:: SA experiments over alpha and delta with phi = 0.5
REM --- SA for variable alpha with fixed phi ---

echo !output[1]!_!exp_districts[0]!_!exp_suffix[0]! ^<-- !saopt[1]!
echo "SA for alpha and delta with phi = 0.5"
"C:\Program Files\Eclipse Adoptium\jdk-25.0.1+8\bin\java.exe" -jar "OvertourismModel.jar" ^
    -paramsFile "!exp_modelFile[0]!" ^
    -outputFile "!output[1]!_!exp_districts[0]!_!exp_suffix[0]!" ^
    -modelDataFile "!exp_modelData[0]!" ^
    -MCRuns 30 ^
    -alpha 0.0 ^
    -delta 1.0 ^
    -phi 0.5 ^
    -STmutProb 0.0 ^
    -numMigrationAlternatives 12 ^
    -satisfactionThreshold 4 ^
    -initialAttraction 1.0 ^
    -moveOnlyLT true ^
    -considerSameOwner true ^
    -speedOfMigration 1.0 ^
    -outputLattice false ^
    -outputLatticeStep 6 ^
    -metricsActive true ^
    -metricsVerbose false ^
    -metricsTimeStep 6 ^
    -statsVerbose false ^
    -modelEvaluation false ^
    -printFitness false ^
    -periodicity MONTHLY ^
    -theoreticalModel true ^
    !saopt[1]!
echo.

REM --- SA for alpha, delta, and phi ---
echo !output[0]!_!exp_districts[0]!_!exp_suffix[0]! ^<-- !saopt[2]!
echo "SA for alpha, delta, and phi"

"C:\Program Files\Eclipse Adoptium\jdk-25.0.1+8\bin\java.exe" -jar "OvertourismModel.jar" ^
    -paramsFile "!exp_modelFile[0]!" ^
    -outputFile "!output[2]!_!exp_districts[0]!_!exp_suffix[0]!_E" ^
    -modelDataFile "!exp_modelData[0]!" ^
    -MCRuns 30 ^
    -alpha 0.5 ^
    -delta 0.5 ^
    -phi 0.5 ^
    -STmutProb 0.0 ^
    -numMigrationAlternatives 12 ^
    -satisfactionThreshold 4 ^
    -initialAttraction 1.0 ^
    -moveOnlyLT true ^
    -considerSameOwner true ^
    -speedOfMigration 1.0 ^
    -outputLattice false ^
    -outputLatticeStep 6 ^
    -metricsActive true ^
    -metricsVerbose false ^
    -metricsTimeStep 6 ^
    -statsVerbose false ^
    -modelEvaluation false ^
    -printFitness false ^
    -periodicity MONTHLY ^
    -theoreticalModel true ^
    !saopt[2]!
echo.
endlocal
echo.
echo === EXPERIMENTS COMPLETED ===
pause