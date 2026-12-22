# Angel | فرشته
**A bilingual voice tutor for Persian speakers** · Android 0.10 test build · Private development

[فارسی](docs/README-fa.md) · [Product and architecture](docs/PRODUCT.md) · [Test checklist](docs/TEST.md) · [Changes](CHANGELOG.md)

Angel helps people practice English in short breaks and on walks. The first exchange starts in Persian and English. A learner can take the role of a buyer asking a supplier about price, delivery and warranty, hear a correction, and revisit the expression later. The brand draws on the image of a gentle whisper in the ear. Learners choose the pace and closeness of the conversation.

## Hands-free pilot
Start a session while stationary with English selected and a headset already paired. A microphone foreground service feeds the same mono samples into Persian and English Vosk recognizers and a constrained command decoder. Recognized commands run locally. Say “تمرین جمله” after a tutor response to repeat up to ten English words offline. The app compares word order without grading accent. Mixed speech is experimental. The tutor may receive more than one text hypothesis for an ambiguous utterance. The service does not save raw microphone recordings. Nearby voices can be picked up. Do not use in safety-critical situations.

Say “فرشته مکث” to hold the dialogue, “فرشته ادامه بده” to resume or “پایان جلسه” to end capture. Voice hold keeps listening for controls. The on-screen microphone mute releases the microphone. Background listening is scoped to an active user-started session. Silence does not end it. The app attempts communication routing on supported Bluetooth devices. Actual routing and screen-off behavior need phone tests.

Say “این کلمه رو ذخیره کن” then say the English term if prompted. “این جمله رو ذخیره کن” saves the current English tutor sentence. “مرور کن” retrieves the earliest card. Respond with “یادم بود” or “یادم نبود”. First review is due in ten minutes or on the next active listening turn after that deadline. No out-of-session alarm is set. Cards are local to the pilot profile and excluded from JSON backup. Remove them under Practice.

## Try the Android build
Personal 0.10 updates Personal 0.9. Enter a name, an eleven-digit Iranian mobile number starting with 09 and the fixed pilot code 54321. The code is checked locally at registration and after explicit logout. Anyone with it can enter. The test code does not prove phone ownership. Family profiles share billing and have no access PIN. Anyone using the app can switch profiles. Use test data. No SMS is sent. The separate subscriber server flow still requires deployment.

Choose system, light or dark appearance and text size on first use. Age and gender are optional. The age band selects child-friendly instructions. Use + for a photo or 40 drawn avatar variants. Choose a learner from Profile. Each learner has separate teaching preferences, scores, photo, cards, and notes. Only missing permissions are requested.

Tap Start conversation or Placement to activate the teacher. Supply a personal AvalAI key once. Activation sends a small billable test request. Android Keystore protects the key until removal or logout. The personal build uses Gemini 3.6 Flash with Gemini 3.5 Flash Lite fallback. Availability depends on the gateway and account. Review billing from the subscription menu. No provider key ships in the APK.

English sessions default to transcript sharing. With consent, per-turn audio goes to the gateway along with text and learning preferences. Bystanders can be heard. Disable audio sharing in the sound menu. The placement estimate uses five scored answers and is stored per language. See [Google integration notes in Persian](docs/GOOGLE-FA.md) and [teacher contract](skills/angel-tutor/SKILL.md).

The bottom bar opens conversation, practice, translation, captions and profile. Active audio sessions use their own controls. The AI tutor supports ten target language prompts with Persian help. Device voices and speech recognition support vary. Structured lessons, OCR and subtitles are limited to English and Persian. The app includes offline Persian synthesis, 31 English recordings and Vosk for local Persian and English input. Allow extra space for model extraction. The operating system may use a cloud speech service when enabled.

Install the personal test APK alongside version 0.4. The new app has a separate data directory. Export your learning memory from 0.4 and import it in Angel if you want to transfer your saved entries. Keep the old app until you verify the import. The interface currently uses Persian with English learning content.

1. Open live subtitles. Run the English sample check before granting capture permission. Its audio is bundled and no network request is made.
2. On Android 10+, choose the language, grant overlay permission, then approve media capture. Play an unprotected dialogue clip in a compatible player. The panel can move to the top or bottom. End capture with the close button or notification.
3. For translation, connect a model before starting. The main line follows speech. The checked pair shows the source and translation of a completed segment. Delayed results can be skipped. Translation uses model quota.
4. For coaching, choose a topic and start a structured exercise or connect a model for open conversation. Tap pause for text input. Stop ends the session.

## What runs where
| Feature | Runtime | Dependency |
|---|---|---|
| Structured practice and review | Phone | Bundled audio and Vosk or manual text |
| Media captions | Phone | Bundled English and Persian Vosk models, player permission |
| Photo text extraction | Phone | Tesseract, English and Persian models |
| Free translation and open tutor | Selected endpoint | Personal teacher key or configured subscriber backend |
| Subscriber access | Private backend | Iran mobile number, Kavenegar, TLS and installed model |
| Backup | User-selected JSON file | Storage picker, optionally Drive |

## Reproduce the build
Use Linux, JDK 21, unzip, zip, Android platform 35 and Build Tools 35.0.0. The personal and subscriber packages target SDK 34 and have minimum SDK 26. Set the variables below to installed files. From GitHub, restore the voice models and other dependencies using the first command below. The first download requires network access. The bootstrap script verifies the downloadable dependencies. The full source archive already contains these files.

```sh
python3 fetch_assets.py
export ANDROID_JAR="$ANDROID_HOME/platforms/android-35/android.jar"
export BUILD_TOOLS="$ANDROID_HOME/build-tools/35.0.0"
export ECJ=/path/to/ecj-3.37.0.jar
export JSON=/path/to/json-20240303.jar
bash test.sh
bash build.sh personal
bash build.sh subscriber
python3 -m venv .venv
.venv/bin/pip install -r server/requirements.txt
.venv/bin/python server/test_api.py
```

The build writes test APKs to the parent directory. The script generates a development key under out/ on first use. Keep the same private signing key outside Git for in-place updates. Use a managed release signer before distribution. See [server setup](docs/PRODUCT.md#subscriber-service) and [Persian setup](docs/README-fa.md).

## Publication boundary
Keep this repository private until the owner explicitly authorizes publication. Do not commit keys, OTPs, databases, real conversations, customer data or installers. No open-source license is granted for the project by this document. Third-party components retain their licenses in assets/. Review licenses, retention, consent, endpoint controls, physical-device results and release signing before a public launch.
