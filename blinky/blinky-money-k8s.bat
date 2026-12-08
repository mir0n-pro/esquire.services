@echo off
rem blinky-money.bat on local k8s (either shape): blinky-money-k8s.bat [account] [amount]
call "%~dp0blinky-money.bat" k8s %*
