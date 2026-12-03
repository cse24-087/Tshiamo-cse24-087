$ErrorActionPreference = 'Stop'

$javaHome = $env:JAVA_HOME
if (-not $javaHome -or -not (Test-Path (Join-Path $javaHome 'bin\javac.exe'))) {
    $jdk = Get-ChildItem 'C:\Program Files\Java' -Directory -Filter 'jdk-*' -ErrorAction SilentlyContinue |
        Sort-Object Name -Descending | Select-Object -First 1
    if (-not $jdk) { throw 'JDK 21 or newer was not found. Install a JDK and set JAVA_HOME.' }
    $javaHome = $jdk.FullName
}

$javaFxSdk = Get-ChildItem 'C:\Program Files\Java' -Directory -Filter 'javafx-sdk-*' -ErrorAction SilentlyContinue |
    Sort-Object Name -Descending | Select-Object -First 1
if (-not $javaFxSdk) { throw 'JavaFX SDK was not found under C:\Program Files\Java.' }
$javaFxLib = Join-Path $javaFxSdk.FullName 'lib'

$mavenRepository = Join-Path $env:USERPROFILE '.m2\repository'
$sqlite = Get-ChildItem (Join-Path $mavenRepository 'org\xerial\sqlite-jdbc') -Recurse -Filter 'sqlite-jdbc-*.jar' -ErrorAction SilentlyContinue |
    Sort-Object FullName -Descending | Select-Object -First 1
$slf4j = Get-ChildItem (Join-Path $mavenRepository 'org\slf4j\slf4j-api') -Recurse -Filter 'slf4j-api-*.jar' -ErrorAction SilentlyContinue |
    Sort-Object FullName -Descending | Select-Object -First 1
if (-not $sqlite -or -not $slf4j) { throw 'SQLite JDBC dependencies are missing from the Maven cache. Import pom.xml in IntelliJ and reload Maven first.' }

$classes = Join-Path $PSScriptRoot 'target\classes'
New-Item -ItemType Directory -Force -Path $classes | Out-Null
$sources = Get-ChildItem (Join-Path $PSScriptRoot 'src\main\java') -Recurse -Filter '*.java' | ForEach-Object FullName
$classPath = "$javaFxLib\*;$($sqlite.FullName);$($slf4j.FullName)"
& (Join-Path $javaHome 'bin\javac.exe') --release 21 -classpath $classPath -d $classes $sources
if ($LASTEXITCODE -ne 0) { throw 'Java compilation failed. See the compiler message above.' }

$resources = Join-Path $PSScriptRoot 'src\main\resources'
if (Test-Path $resources) { Copy-Item (Join-Path $resources '*') $classes -Recurse -Force }
$runtimePath = "$classes;$($sqlite.FullName);$($slf4j.FullName)"
& (Join-Path $javaHome 'bin\java.exe') --module-path $javaFxLib --add-modules javafx.controls -classpath $runtimePath banking.Main
exit $LASTEXITCODE