@REM e:\aaaaaaaaaaaaaaxueguihua\Universal\dayixinsheng\someProjactFolder\testgit\JRDS2.0\build_run.bat
@echo off
rem ====== JRDS2.0 build & run (JDK17 + JavaFX17) ======
set JFX=E:\computer_major\java2\openjfx-17.0.18_windows-x64_bin-sdk\javafx-sdk-17.0.18\lib
set MAIN=com.jrds.app.Menu
java --module-path %JFX% --add-modules javafx.controls -cp bin %MAIN%
@REM java --module-path E:\computer_major\java2\openjfx-17.0.18_windows-x64_bin-sdk\javafx-sdk-17.0.18\lib --add-modules javafx.controls -cp bin com.jrds.app.Menu 
@REM 在项目src/bin同目录下运行，src全限定名开始

