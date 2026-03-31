@echo off
REM Experiment launcher for Overtourism EWA model: SA over calibrated model to measure fitness imbalance

setlocal EnableDelayedExpansion

REM --- Central arrays for SA ---
set "output[0]=CAL_ALPHA_SA"      & set "saopt[0]=-SA_CAL_ALPHA"
set "output[1]=CAL_DELTA_SA"      & set "saopt[1]=-SA_CAL_DELTA"
set "output[2]=CAL_PHI_SA"        & set "saopt[2]=-SA_CAL_PHI"
set "output[3]=CAL_T_SA"    & set "saopt[3]=-SA_CAL_SATISFACTION_THRESHOLD"
set "output[4]=CAL_ALPHA_DELTA_SA"& set "saopt[4]=-SA_CAL_ALPHA_DELTA"
set "output[5]=CAL_ALPHA_T_SA"    & set "saopt[5]=-SA_CAL_ALPHA_SATISFACTION_THRESHOLD"
set "output[6]=CAL_DELTA_PHI_SA"  & set "saopt[6]=-SA_CAL_DELTA_PHI"
set "lastIndex=6"

REM --- EXPERIMENT DEFINITION ---
set "exp_modelFile[0]=./config/model/Lisbon/config/params_Lisbon_base.properties"
set "exp_modelData[0]=./config/model/Lisbon/data/LisbonData.json"
set "exp_suffix[0]=LISBON_CALIBRATION"

set "numExperiments=1"

REM --- MAIN LOOP: one experiment per iteration ---
for /L %%e in (0,1,%numExperiments%) do (
    echo ========================================
    echo EXPERIMENTO %%e: !exp_suffix[%%e]!
    echo ModelFile: !exp_modelFile[%%e]!
    echo ModelData: !exp_modelData[%%e]!
    echo ========================================

    REM --- Sub-bucle: 6 SA para este experimento ---
    for /L %%i in (0,1,%lastIndex%) do (
        echo [%%e.%%i] !output[%%i]!_!exp_suffix[%%e]! ^<-- !saopt[%%i]!
        
        "C:\Program Files\Eclipse Adoptium\jdk-25.0.1+8\bin\java.exe" -jar "OvertourismModel.jar" ^
            -paramsFile "!exp_modelFile[%%e]!" ^
            -outputFile "!output[%%i]!_!exp_suffix[%%e]!" ^
            -modelDataFile "!exp_modelData[%%e]!" ^
            -MCRuns 1 ^
            -alpha 0.25 ^
            -delta 0.12 ^
            -phi 0.31 ^
            -STmutProb 0.0 ^
            -numMigrationAlternatives 66 ^
            -satisfactionThreshold 4 ^
            -initialAttraction 0.95 ^
            -moveOnlyLT true ^
            -considerSameOwner true ^
            -speedOfMigration 1.0 ^
            -outputLattice false ^
            -outputLatticeStep 6 ^
            -metricsActive true ^
            -metricsVerbose false ^
            -metricsTimeStep 6 ^
            -modelEvaluation true ^
            -printFitness true ^
            -periodicity MONTHLY ^
            !saopt[%%i]!
    )
    echo.
)

endlocal
echo.
echo === EXPERIMENTS COMPLETED ===
pause