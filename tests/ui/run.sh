set -e
mkdir -p out/tUI/com/android/tools/test_config
cat >out/tUI/com/android/tools/test_config.properties <<PROPS
android_merged_manifest=$PWD/out/AndroidManifest.xml
android_merged_assets=$PWD/assets
android_merged_resources=$PWD/res
android_resource_apk=$PWD/out/app.apk
android_custom_package=ai.fereshteh.beta.personal
PROPS
cp=out/tUI:out/classes:out/tess.jar:out/jna.jar:out/vosk.jar:out/sherpa.jar:deps/kotlin.jar:$(echo ${UI_JARS:-/tmp/ui}/*.jar|tr ' ' ':')
java -jar /tmp/sdk/ecj.jar -proc:none -nowarn -8 -classpath "$cp" -d out/tUI tests/ui/TestScreens.java
java -Drobolectric.offline=true -Drobolectric.usePreinstrumentedJars=false -Drobolectric.dependency.dir=${UI_JARS:-/tmp/ui} -classpath "$cp" org.junit.runner.JUnitCore ai.fereshteh.TestScreens
