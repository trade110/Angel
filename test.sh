set -eu
mkdir -p out/tests
java -jar "${ECJ:-/tmp/sdk/ecj.jar}" -proc:none -8 -d out/tests src/ai/fereshteh/Lesson.java tests/Check.java
java -cp out/tests ai.fereshteh.Check
JSON=${JSON:-/tmp/sdk/json.jar}
java -jar "${ECJ:-/tmp/sdk/ecj.jar}" -proc:none -8 -cp "$JSON" -d out/tests src/ai/fereshteh/Progress.java src/ai/fereshteh/Coach.java src/ai/fereshteh/Brain.java src/ai/fereshteh/Languages.java tests/Route.java src/ai/fereshteh/AvalAI.java tests/CreditTests.java tests/Onboarding.java tests/CoachTests.java
java -ea -cp "out/tests:$JSON" ai.fereshteh.Route
java -ea -cp "out/tests:$JSON" ai.fereshteh.CreditTests
java -ea -cp "out/tests:$JSON" ai.fereshteh.Onboarding
java -ea -cp "out/tests:$JSON" ai.fereshteh.CoachTests
java -jar "${ECJ:-/tmp/sdk/ecj.jar}" -proc:none -8 -d out/tests src/ai/fereshteh/Local.java tests/LocalTests.java
java -ea -cp out/tests ai.fereshteh.LocalTests
java -jar "${ECJ:-/tmp/sdk/ecj.jar}" -proc:none -8 -d out/tests src/ai/fereshteh/CaptionLogic.java tests/CaptionTests.java
java -ea -cp out/tests ai.fereshteh.CaptionTests
java -jar "${ECJ:-/tmp/sdk/ecj.jar}" -proc:none -8 -cp "$JSON" -d out/tests src/ai/fereshteh/Voice.java src/ai/fereshteh/Cards.java tests/VoiceTests.java
java -ea -cp "out/tests:$JSON" ai.fereshteh.VoiceTests
