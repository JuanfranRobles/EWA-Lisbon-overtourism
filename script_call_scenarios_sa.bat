@echo off
REM Experiment launcher for Overtourism EWA model: SA over scenarios

setlocal EnableDelayedExpansion

REM --- Scenario names arrays ---
:: SA for scenario 1.2
set "output[0]=SCENARIO_1.2.2"
set "output[1]=SCENARIO_1.2.3"
set "output[2]=SCENARIO_1.2.4"
set "output[3]=SCENARIO_1.2.5"
:: SA for scenario 2
set "output[4]=SCENARIO_2.2"
set "output[5]=SCENARIO_2.3"
set "output[6]=SCENARIO_2.4"
set "output[7]=SCENARIO_2.5"
:: SA for scenario 3.1
set "output[8]=SCENARIO_3.1.2"
set "output[9]=SCENARIO_3.1.3"
set "output[10]=SCENARIO_3.1.4"
set "output[11]=SCENARIO_3.1.5"
:: SA for scenario 3.2
set "output[12]=SCENARIO_3.2.1.2"
set "output[13]=SCENARIO_3.2.1.3"
set "output[14]=SCENARIO_3.2.1.4"
set "output[15]=SCENARIO_3.2.1.5"
set "output[16]=SCENARIO_3.2.2.1"
set "output[17]=SCENARIO_3.2.2.2"
set "output[18]=SCENARIO_3.2.2.3"
set "output[19]=SCENARIO_3.2.2.4"
set "output[20]=SCENARIO_3.2.2.5"
set "output[21]=SCENARIO_3.2.3.1"
set "output[22]=SCENARIO_3.2.3.2"
set "output[23]=SCENARIO_3.2.3.3"
set "output[24]=SCENARIO_3.2.3.4"
set "output[25]=SCENARIO_3.2.3.5"
set "output[26]=SCENARIO_3.2.4.1"
set "output[27]=SCENARIO_3.2.4.2"
set "output[28]=SCENARIO_3.2.4.3"
set "output[29]=SCENARIO_3.2.4.4"
set "output[30]=SCENARIO_3.2.4.5"
set "output[31]=SCENARIO_3.2.5.1"
set "output[32]=SCENARIO_3.2.5.2"
set "output[33]=SCENARIO_3.2.5.3"
set "output[34]=SCENARIO_3.2.5.4"
set "output[35]=SCENARIO_3.2.5.5"

set "lastIndex=35"

REM --- EXPERIMENT DEFINITION ---
set "exp_modelFile=./config/model/Lisbon/config/params_Lisbon_base.properties"
:: Experiments for scenario 1.2: ST redistribution from districts under pressure to the rest
set "exp_modelData[0]=./config/model/Lisbon/sa_scenarios/1.2/Scenario_1.2.2.json"
set "exp_modelData[1]=./config/model/Lisbon/sa_scenarios/1.2/Scenario_1.2.3.json"
set "exp_modelData[2]=./config/model/Lisbon/sa_scenarios/1.2/Scenario_1.2.4.json"
set "exp_modelData[3]=./config/model/Lisbon/sa_scenarios/1.2/Scenario_1.2.5.json"
:: Experiments for scenario 2 (rent price reduction for districts under pressure)
set "exp_modelData[4]=./config/model/Lisbon/sa_scenarios/2/Scenario_2.2.json"
set "exp_modelData[5]=./config/model/Lisbon/sa_scenarios/2/Scenario_2.3.json"
set "exp_modelData[6]=./config/model/Lisbon/sa_scenarios/2/Scenario_2.4.json"
set "exp_modelData[7]=./config/model/Lisbon/sa_scenarios/2/Scenario_2.5.json"
:: Experiments for scenario 3.1 (ban increase of ST licenses from 2018 and rent price reduction for districts under pressure)
set "exp_modelData[8]=./config/model/Lisbon/sa_scenarios/3.1/Scenario_3.1.2.json"
set "exp_modelData[9]=./config/model/Lisbon/sa_scenarios/3.1/Scenario_3.1.3.json"
set "exp_modelData[10]=./config/model/Lisbon/sa_scenarios/3.1/Scenario_3.1.4.json"
set "exp_modelData[11]=./config/model/Lisbon/sa_scenarios/3.1/Scenario_3.1.5.json"
:: Experiments for scenario 3.2 (ST redistribution from districts under pressure to other areas, along with rent price reductions in those districts)
set "exp_modelData[12]=./config/model/Lisbon/sa_scenarios/3.2/Scenario_3.2.1.2.json"
set "exp_modelData[13]=./config/model/Lisbon/sa_scenarios/3.2/Scenario_3.2.1.3.json"
set "exp_modelData[14]=./config/model/Lisbon/sa_scenarios/3.2/Scenario_3.2.1.4.json"
set "exp_modelData[15]=./config/model/Lisbon/sa_scenarios/3.2/Scenario_3.2.1.5.json"
set "exp_modelData[16]=./config/model/Lisbon/sa_scenarios/3.2/Scenario_3.2.2.1.json"
set "exp_modelData[17]=./config/model/Lisbon/sa_scenarios/3.2/Scenario_3.2.2.2.json"
set "exp_modelData[18]=./config/model/Lisbon/sa_scenarios/3.2/Scenario_3.2.2.3.json"
set "exp_modelData[19]=./config/model/Lisbon/sa_scenarios/3.2/Scenario_3.2.2.4.json"
set "exp_modelData[20]=./config/model/Lisbon/sa_scenarios/3.2/Scenario_3.2.2.5.json"
set "exp_modelData[21]=./config/model/Lisbon/sa_scenarios/3.2/Scenario_3.2.3.1.json"
set "exp_modelData[22]=./config/model/Lisbon/sa_scenarios/3.2/Scenario_3.2.3.2.json"
set "exp_modelData[23]=./config/model/Lisbon/sa_scenarios/3.2/Scenario_3.2.3.3.json"
set "exp_modelData[24]=./config/model/Lisbon/sa_scenarios/3.2/Scenario_3.2.3.4.json"
set "exp_modelData[25]=./config/model/Lisbon/sa_scenarios/3.2/Scenario_3.2.3.5.json"
set "exp_modelData[26]=./config/model/Lisbon/sa_scenarios/3.2/Scenario_3.2.4.1.json"
set "exp_modelData[27]=./config/model/Lisbon/sa_scenarios/3.2/Scenario_3.2.4.2.json"
set "exp_modelData[28]=./config/model/Lisbon/sa_scenarios/3.2/Scenario_3.2.4.3.json"
set "exp_modelData[29]=./config/model/Lisbon/sa_scenarios/3.2/Scenario_3.2.4.4.json"
set "exp_modelData[30]=./config/model/Lisbon/sa_scenarios/3.2/Scenario_3.2.4.5.json"
set "exp_modelData[31]=./config/model/Lisbon/sa_scenarios/3.2/Scenario_3.2.5.1.json"
set "exp_modelData[32]=./config/model/Lisbon/sa_scenarios/3.2/Scenario_3.2.5.2.json"
set "exp_modelData[33]=./config/model/Lisbon/sa_scenarios/3.2/Scenario_3.2.5.3.json"
set "exp_modelData[34]=./config/model/Lisbon/sa_scenarios/3.2/Scenario_3.2.5.4.json"
set "exp_modelData[35]=./config/model/Lisbon/sa_scenarios/3.2/Scenario_3.2.5.5.json"

set "exp_suffix[0]=SC_1"
set "exp_districts[0]=6_D"

set "numExperiments=36"

:: SA experiments for scenarios

:: SA experiments for scenarios
REM --- MAIN LOOP: one experiment per iteration ---
for /L %%e in (1,1,%numExperiments%) do (
    echo ========================================
    echo SA %%e: !output[%%e]!
    echo ModelFile: !exp_modelFile[%%e]!
    echo ModelData: !exp_modelData[%%e]!
    echo ========================================
    
    "C:\Program Files\Eclipse Adoptium\jdk-25.0.1+8\bin\java.exe" -jar "OvertourismModel.jar" ^
        -paramsFile "!exp_modelFile!" ^
        -outputFile "!output[%%e]!" ^
        -modelDataFile "!exp_modelData[%%e]!" ^
        -MCRuns 30 ^
        -alpha 0.36 ^
        -delta 0.2 ^
        -phi 0.5 ^
        -STmutProb 0.0 ^
        -numMigrationAlternatives 60 ^
        -satisfactionThreshold 4 ^
        -initialAttraction 0.93 ^
        -moveOnlyLT true ^
        -considerSameOwner true ^
        -speedOfMigration 1.0 ^
        -outputLattice false ^
        -outputLatticeStep 6 ^
        -metricsActive true ^
        -metricsVerbose false ^
        -metricsTimeStep 6 ^
        -modelEvaluation false ^
        -printFitness false ^
        -periodicity MONTHLY
    echo.
)

endlocal
echo.
echo === TODOS LOS EXPERIMENTOS COMPLETADOS ===
pause