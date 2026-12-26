#!/bin/bash
# Compila y firma la app sin Gradle. Uso: bash compilar.sh
# Necesita JDK 17 en $JAVA_HOME y el SDK de Android en $ANDROID_HOME con platforms;android-30 y build-tools;34.0.0
# Firma: crea firma.p12 la primera vez. Guardala: sin ella no podras actualizar la app instalada. Clave en $FIRMA_CLAVE.
set -e
cd "$(dirname "$0")"
: "${JAVA_HOME:?Define JAVA_HOME}" "${ANDROID_HOME:?Define ANDROID_HOME}" "${FIRMA_CLAVE:?Define FIRMA_CLAVE, la clave de firma.p12}"
if command -v cygpath >/dev/null; then JAVA_HOME="$(cygpath -u "$JAVA_HOME")"; ANDROID_HOME="$(cygpath -u "$ANDROID_HOME")"; n() { cygpath -m "$1"; }; S=';'; else n() { echo "$1"; }; S=':'; fi
export JAVA_HOME FIRMA_CLAVE; export PATH="$JAVA_HOME/bin:$PATH"
B="$ANDROID_HOME/build-tools/34.0.0"; J="$(n "$ANDROID_HOME/platforms/android-30/android.jar")"
rm -rf salida; mkdir -p salida/gen salida/clases salida/dex
"$B/aapt2" compile --dir res -o salida/res.zip
"$B/aapt2" link -I "$J" --manifest AndroidManifest.xml --java salida/gen -o salida/base.apk salida/res.zip
javac -nowarn -Xlint:-options -encoding UTF-8 -source 8 -target 8 -bootclasspath "$(n "$B/core-lambda-stubs.jar")$S$J" -d salida/clases $(find src salida/gen -name '*.java')
java -cp "$(n "$B/lib/d8.jar")" com.android.tools.r8.D8 --release --min-api 28 --lib "$J" --output salida/dex $(find salida/clases -name '*.class')
cp salida/base.apk salida/u.apk; jar uf salida/u.apk -C salida/dex classes.dex
"$B/zipalign" -f 4 salida/u.apk salida/a.apk
[ -f firma.p12 ] || keytool -genkeypair -keystore firma.p12 -storetype PKCS12 -storepass:env FIRMA_CLAVE -alias inicio -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Inicio HY300"
java -jar "$(n "$B/lib/apksigner.jar")" sign --ks firma.p12 --ks-pass env:FIRMA_CLAVE --out inicio.apk salida/a.apk
ls -l inicio.apk
