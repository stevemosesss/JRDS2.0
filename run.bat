@REM e:\aaaaaaaaaaaaaaxueguihua\Universal\dayixinsheng\someProjactFolder\testgit\JRDS2.0\build_run.bat
@REM @chcp 65865  还是用gbk吧
@echo off
rem ====== JRDS2.0 build & run (JDK17 + JavaFX17) ======
set JFX=E:\computer_major\java2\openjfx-17.0.18_windows-x64_bin-sdk\javafx-sdk-17.0.18\lib
set MAIN=com.jrds.app.Menu

rem 递归收集 src 下所有 .java 源文件（带包结构），编译输出到 bin 目录
dir /s /b src\*.java > build\sources.txt
if errorlevel 1 (
    echo [ERROR] 未找到 src 下的 .java 源文件
    exit /b 1
)

javac -encoding UTF-8 --module-path %JFX% --add-modules javafx.controls -d bin @build\sources.txt
if errorlevel 1 (
    echo [ERROR] javac 编译失败
    exit /b 1
) else (
    echo [INFO] 成功编译
)



java --module-path %JFX% --add-modules javafx.controls -cp bin %MAIN%
@REM java --module-path E:\computer_major\java2\openjfx-17.0.18_windows-x64_bin-sdk\javafx-sdk-17.0.18\lib --add-modules javafx.controls -cp bin com.jrds.app.Menu 
@REM 在项目src/bin同目录下运行，src全限定名开始

