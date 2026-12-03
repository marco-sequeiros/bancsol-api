# Dot-source: . ./scripts/use-java21.ps1
$oracleJdk = 'C:/Program Files/Java/jdk-21.0.13.1'
if (-not (Test-Path -LiteralPath "$oracleJdk/bin/javac.exe")) {
    throw "No se encontró Oracle JDK 21 en $oracleJdk. Ajuste la ruta."
}
$env:JAVA_HOME = $oracleJdk
$env:Path = "$oracleJdk/bin;$env:Path"
& "$env:JAVA_HOME/bin/java.exe" -version
