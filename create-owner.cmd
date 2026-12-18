@echo off
setlocal
cd /d "%~dp0"
if not exist "target\SmartBusinessManagement\WEB-INF\lib\spring-security-crypto-*.jar" (
    echo Run Maven package before starting first-owner setup.
    exit /b 1
)
java -cp "src\main\resources;target\classes;target\SmartBusinessManagement\WEB-INF\lib\*" src\test\java\com\erp\setup\FirstOwner.java
