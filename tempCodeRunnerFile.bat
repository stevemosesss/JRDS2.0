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
)