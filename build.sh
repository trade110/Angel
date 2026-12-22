#!/bin/bash
set -eu
SDK=${ANDROID_HOME:-/tmp/sdk}
B=${BUILD_TOOLS:-$SDK/android-15}
A=${ANDROID_JAR:-$SDK/android-35/android.jar}
flavor=${1:-personal}
case "$flavor" in personal|subscriber) ;; *) exit 2;; esac
rm -rf out/classes out/source out/gen
mkdir -p out/classes
sed "s/ai.fereshteh.personal.shot/ai.fereshteh.beta.$flavor.shot/" AndroidManifest.xml > out/AndroidManifest.xml
unzip -p deps/ocr.aar classes.jar > out/tess.jar
unzip -oq deps/ocr.aar "jni/*" -d out
for dep in vosk jna sherpa; do
 unzip -p "deps/$dep.aar" classes.jar > "out/$dep.jar"
 unzip -oq "deps/$dep.aar" "jni/arm64-v8a/*" "jni/armeabi-v7a/*" "jni/x86/*" "jni/x86_64/*" -d out
done
mkdir -p out/lib; cp -r out/jni/. out/lib/
cp -r src/. out/source/
if [ "$flavor" = subscriber ]; then
 sed -i 's/boolean PERSONAL=true/boolean PERSONAL=false/' out/source/ai/fereshteh/Main.java
fi
"$B/aapt2" compile --dir res -o out/res.zip
"$B/aapt2" link -0 zip -I "$A" --rename-manifest-package ai.fereshteh.beta.$flavor --java out/gen --manifest out/AndroidManifest.xml -A assets --min-sdk-version 26 --target-sdk-version 34 -o out/app.apk out/res.zip
java -jar "${ECJ:-$SDK/ecj.jar}" -proc:none -nowarn -8 -classpath "$A:out/tess.jar:out/jna.jar:out/vosk.jar:out/sherpa.jar:deps/kotlin.jar" -d out/classes $(find out/source out/gen -name '*.java')
"$B/d8" --min-api 26 --lib "$A" --output out out/tess.jar out/jna.jar out/vosk.jar out/sherpa.jar deps/kotlin.jar $(find out/classes -name '*.class')
(cd out && zip -qr app.apk classes.dex lib)
"$B/zipalign" -f 4 out/app.apk out/aligned.apk
test -f out/debug.jks || keytool -genkeypair -keystore out/debug.jks -storepass android -keypass android -alias demo -keyalg RSA -validity 3650 -dname CN=Preview
"$B/apksigner" sign --ks out/debug.jks --ks-pass pass:android --out ../Angel-$flavor-0.10.apk out/aligned.apk
"$B/apksigner" verify --verbose ../Angel-$flavor-0.10.apk
