@echo off
rem blinky-money.bat on docker (either compose shape): blinky-money-docker.bat [account] [amount]
call "%~dp0blinky-money.bat" docker %*
