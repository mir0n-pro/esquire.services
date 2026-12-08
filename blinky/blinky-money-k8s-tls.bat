@echo off
rem blinky-money.bat on local k8s on the loadBalancer edge (wss://, port 7443): blinky-money-k8s-tls.bat [account] [amount]
call "%~dp0blinky-money.bat" k8s-tls %*
