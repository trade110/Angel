# Test notes for Angel 0.10

Host checks cover lesson flow, local phrase lookup, model routing with a fake provider, server authentication with fake SMS and chat, and the extraction of both offline speech archives. The caption tests remove a model graph, reinstall the asset and check stale and expired result rejection. Run bash test.sh with assertions enabled, then server/test_api.py inside the environment described in README.

Device checks are pending. Run the offline sample first. It should recognize “one zero” in the bundled English PCM clip without permissions. It does not test playback capture. Then use an allowed dialogue clip, deny and re-grant capture, test Bluetooth and speaker, stop from the notification while backgrounded and return to the app. Confirm the original sentence travels with the translated pair and old lines clear. Test portrait, landscape, silent media and slow service. Test both languages and mark missing results and early exits. Do not send credentials, raw audio or private transcripts with reports.

Subscriber checks require a pilot deployment and a real SMS provider. No public deployment has been made.

## Personal 0.6
Run bash test.sh for mock GET, authorization, redirect rejection, HTTP errors, balance formatting, missing data and session reset. The primary endpoint follows https://docs.avalai.org/en/api-reference/user with /user/1/credit on HTTP 404 only.
Pending device checks with a personal test key include update from 0.5, compare the amount with the dashboard, refresh offline, switch keys during a request, verify logout, then confirm chat separately with an enabled model.

## Personal 0.7
Run bash test.sh for mobile prefix and length, three digit scripts for the test code, invalid logins, age omission, language arrays, audio assets, extraction, existing API routing and study logic. Test package installation over 0.6 with retained signing key. Verify a wrong code stays on login. Leave both optional fields empty. Change theme, deny permissions, re-enable microphone, test Persian playback and input, then select the five tabs. Confirm the avatar persists after relaunch. Repeat on a real phone with Bluetooth and a personally configured endpoint. Measure time to first synthesized response, memory pressure, missed phrases and dropouts. Record failures as well as successful sessions. No live SMS or real model charges are needed for local tests.

## Personal 0.8
Run bash test.sh including VoiceTests. Synthetic desktop replay tested two Vosk models and the command grammar with 100 ms blocks. Save, hold, named resume, repeat, review and end were classified as intended in this small replay. A synthetic mixed utterance retained “a better price” but substituted a Persian verb ending. This is development input, not an independent accuracy measurement.

Device tests pending. Check a wired headset and Bluetooth separately while stationary, screen off after start, then 30 seconds of silence. Test voice hold, resume, replay, saving a spoken word, reviewing after ten minutes, dismissing a prompt, stopping through the notification and permission revocation. Confirm the microphone indicator clears on exit. Measure thermal and battery impact, false activations with background speech, recognition latency during playback, phone-call interruptions and API outages. No live driving tests.

## 0.9 personal checks
Passed host suites via bash test.sh, including skip/median placement, child prompts, JSON, opt-in WAV packaging, voice commands and mock routing. The backend passed nine mocked checks. After bash build.sh personal, use bash tests/ui/run.sh with UI_JARS pointing at a flat directory of Robolectric 4.14.1, JUnit 4, native graphics, AndroidX test classes, dependencies and Android 15 android-all jars. The SDK 35 run verified restored registration with the in-process flag cleared, missing permission prompts after grant, noncollapsed language choice, avatar dialog and activation route. Generated previews use fictitious data. APK v2 and v3, package, alignment and archive checked.

Pending device tests include install over 0.8, encrypted credential restoration after force stop, deletion after logout, account-specific model availability, speech timing on headset, lock-screen use and actual code-switching. Test with informed adult speakers before child trials. In English, request a different subject, ask a question mid-story, ask to save a word, repeat the prompt, stop and check the card. Compare consent on and off. Verify no clip sent when sharing is off. Confirm five valid placement turns save only the target language estimate. Do not carry out device tests while driving.

## 0.10 test plan

Run bash test.sh, python server/test_api.py and bash tests/ui/run.sh after a personal build. Check unscored skill data, command exclusion, restoring progress, detection of the weakest assessed skill and response to new evidence. Check ordered word overlap and punctuation. On SDK 35 create a second profile and check that teacher preference, notes and level stay separate. Inspect light and dark memory and caption previews. Run a cold start with a saved profile and check control contrast after changing the device theme.

Device work still needed: install over personal 0.9, check Google engine selection with and without an installed English voice, exercise external intents with Translate installed and absent, compare three live practice loops against billing, verify microphone routing with Bluetooth, run a family trial switching users between sessions. Use two separate profiles and verify cards, photos, background tasks, voice consent and teacher adaptation. The sample word match is not a pronunciation or accent test. No real Google Practice result import is provided.

## Private GitHub snapshot
Run python3 fetch_assets.py on a populated 0.10 checkout to verify all 11 dependencies and two voice archives. The private source snapshot excludes those 13 reproducible downloads. Test a network bootstrap separately. Voice verification uses sorted file names and file-content digests. An upstream mismatch must halt the build. Local Android checks and device limitations above still apply.
