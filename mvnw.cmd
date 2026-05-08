@REM ----------------------------------------------------------------------------
@REM Maven Wrapper startup script for Windows
@REM ----------------------------------------------------------------------------

@REM Resolve links: %0 may be a link
program=%0
while [%1] != [] do (
    set "arg=%1"
    shift
    if "%arg%" == "" (
        goto end
    )
    set "program=%program% %arg%"
)

:resolve_links
set "link=%~dp0%"
set "link=%link:~0,-1%"
if exist "%link%\maven-wrapper.jar" (
    set "CLASSPATH=%link%\maven-wrapper.jar"
) else (
    echo Downloading Maven Wrapper...
    powershell -Command "(New-Object Net.WebClient).DownloadFile('%MVNW_REPOURL%/org/apache/maven/wrapper/maven-wrapper/%MVNW_VERSION%/maven-wrapper.jar', '%link%\maven-wrapper.jar')"
    set "CLASSPATH=%link%\maven-wrapper.jar"
)

@REM Determine the Java command to use to start the JVM.
if [ -n "$JAVA_HOME" ] ; then
    if [ -x "$JAVA_HOME/jre/sh/java" ] ; then
        JAVACMD="$JAVA_HOME/jre/sh/java"
    else
        JAVACMD="$JAVA_HOME/bin/java"
    fi
    if [ ! -x "$JAVACMD" ] ; then
        die "ERROR: JAVA_HOME is set to an invalid directory: $JAVA_HOME"
    fi
else
    JAVACMD="java"
    which java >/dev/null 2>&1 || die "ERROR: JAVA_HOME is not set and no 'java' command could be found in your PATH."
fi

exec "%JAVACMD%" %DEFAULT_JVM_OPTS% %JAVA_OPTS% %MAVEN_OPTS% "-Dorg.gradle.appname=%APP_BASE_NAME%" -classpath "%CLASSPATH%" org.apache.maven.wrapper.MavenWrapperMain %*
