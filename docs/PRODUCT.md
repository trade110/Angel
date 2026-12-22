# Angel product brief and engineering notes

## Problem and promise
A learner may understand a technical manual but hesitate when a supplier calls. Angel uses five to twenty minutes of available attention for a realistic spoken task. A successful session ends with a phrase the learner can use independently in a different situation. The product is a companion to courses. Active exercises are intended for safe situations away from driving.

## Experience
First get acquainted. Ask how the learner would like to be addressed. Start bilingually and accept mixed language. Estimate comprehension separately from spoken production. Offer a cue before supplying the full answer. Avoid impatient imperatives or correcting speech when recognition is uncertain. A professional might negotiate the lead time on a compressor, then apply the same structure to a replacement part a week later. The first exercise and review are implemented with a small fixed bank. Formal proficiency and robust speaker attribution remain research work.

## Architecture
- Main.java manages the Android UI, consent requests, scoped document selection, skill presets and memory. The front end is native Java. The English name is Angel and the Persian name is فرشته.
- Talk.java manages foreground tutoring, focus, recognition, TTS and pause. Brain.java holds the session credential in process memory, uses a rolling conversation window, and calls compatible chat endpoints. Use one model, a fallback for eligible errors, or an optional second reviewer. Two models behind a common gateway share its availability risks.
- Lesson.java implements keyword-based prompts and six review intervals. Learners confirm their own participation before saving. Accuracy here cannot establish fluency.
- Reader.java extracts text locally. Review it before sending for translation. The offline glossary handles exact saved phrase pairs. The translator splits longer text into chunks. Check numbers, prices and units against the original.
- Captions.java uses Android playback capture for allowed media, not telephone audio. It transcribes mono PCM locally. The audio source is upstream of speaker or Bluetooth playback. A capacity-one queue discards pending stale translations. A generation check suppresses late completions. The original source accompanies each translated pair. Speech models can miss lyrics and overlapping dialogue.
- Offline speech for tutoring needs device support. The two bundled Vosk models are used for media transcription. A separate local language engine is needed for generative conversation without a network.

## Subscriber service
Deploy server/main.py behind an authenticated pilot boundary and HTTPS reverse proxy. Install the models in the target network ahead of time. Set KAVENEGAR_KEY and KAVENEGAR_TEMPLATE through a secret manager. Set LOCAL_CHAT_URL to the private compatible chat completions endpoint and LOCAL_MODELS to comma-separated installed IDs. Set LOCAL_API_KEY only when needed. The default endpoint is loopback. Never expose the raw inference endpoint.

```sh
cd server
../.venv/bin/uvicorn main:app --host 127.0.0.1 --port 8090 --workers 1 --no-access-log
```

Proxy POST /send, /verify and /chat. The current design uses single-process OTP storage, a two-minute challenge, limited attempts, hashed session tokens and SQLite activity records. A restart invalidates pending codes. The personal test package is intentionally separate from mandatory subscriber login. Only the personal package exposes direct provider settings. An Iranian SMS contract and a live domestic model server have not been provisioned by this release.

## Consent and privacy
The media test sample is local. Enabling translation sends recognized text to the chosen service, which may log it or charge per request. In-flight calls may complete after closing. Media capture may include other allowed players. No app-level recording archive is created. System speech engines may process audio remotely unless local-only mode is available and selected. Memory backup is plaintext and manual. Defer hands-free wake words, cloning and voice identity until explicit consent, revocation, speaker uncertainty and child protection are addressed.

## Evidence and roadmap
1. Pilot on low-memory and high-end Android phones, old and new OS versions, speaker and Bluetooth, offline, domestic network and unstable internet. Record the fraction of failed starts and model latency by device class.
2. Measure independent performance on an unseen speaking task after 30 days. Keep all invited starters in the denominator. Report missing outcomes, dropouts before permissions, first-session exits and opt-in interviews separately. Avoid inferring a reason from telemetry alone.
3. Extend spaced recall to spontaneous speech and user-approved captions. Validate pronunciation feedback against a human-rated sample. Test provider cost per successful learning task, including failovers.
4. Explore authorized SIP or headset SDK integration as an optional module. Ordinary cellular calls are outside playback capture. Keep the Angel repository independent of the contact-center codebase.
5. Consider opt-in voice profiles and cloning, encrypted synchronization, an iOS client and organizational learning after the pilot. These are plans, not shipped features.

## Personal pilot 0.7
Five destinations keep settings out of the lesson. The teacher uses Persian for guidance and one of ten target languages for role play. Learners switch the expected answer language explicitly. The app bundles a male Persian voice and a female English prompt set. Dynamic target speech uses the device. Local recognition uses one active Vosk model per session. The profile and learning history stay on the device. Treat the fixed access code as a prototype gate. Before wider distribution replace it with verified authentication, isolate accounts, review voice quality and complete redistribution review for eSpeak NG and the bundled native runtimes.

## Personal pilot 0.8
An English lesson owns one foreground microphone session. AudioRecord feeds 16 kHz frames to two language decoders and a Persian command recognizer. A time-aligned selection heuristic combines spans with confidence and context. This is not speaker identification. A named interrupt is required during playback. Network errors allow a voice retry. A partial wake lock is released on manual mute, focus loss and service teardown. Persian and English speech have bundled synthesis. There is no automatic wake from a terminated application. The other target languages still use the earlier recognition path.

## Personal pilot 0.9
The current personal path is a single learner profile. Registration persists through process recreation. Only explicit logout resets the local gate. Activation checks a real completion. The device keeps the encrypted personal key, with no shared credentials. The provider is fixed in Brain.java. Chargeable services include activation, conversation, online translation and placement.

Coach.java is the runtime tutor. A bounded window holds eight exchanges in memory. The model can return a local action and a transcription. The foreground service executes supported voice actions for English sessions. The local recognizers remain responsible for early controls. When enabled, voice input uses per-turn WAV data with native generateContent. Selected format errors retry using text. Network or gateway failure can interrupt the lesson. No paid endpoint was verified for this build.

The five production tasks progress from introductions to comparison. A response graded -1 leaves the current task in place. The median of five valid ordinal grades sets the next session's provisional level for the target language. This measures neither formal CEFR proficiency nor pronunciation. Age under eighteen selects instructions for younger learners. Anonymous age uses general instructions.

## Personal pilot 0.10
Profiles share device billing. The first learner retains the old preview store and avatar photo. Additional learners have UUID-specific stores, teacher styles, per-language levels and discounted skill estimates. Switching is for trusted families and does not authenticate the person. The same underlying AI model serves all tutor styles. No new training dataset or raw audio history is saved. A practice event may include per-skill ratings in the same model response. Last three exchanges are sent normally, two for placement, from an in-memory history of up to eight.

English uses the installed Google TTS engine when preferred and available, with local synthesis fallback. The external Google Translate launch is conditional. Google Practice has no documented score exchange here. Voice shadowing runs on locally recognized words using normalized ordered overlap with an 85 percent threshold. This is not phonetic scoring.

## Product decisions and open work

Angel is a private voice tutor for short breaks, walking and other hands-busy contexts. The core acceptance test is a multi-turn Persian/English exchange with the phone put away after setup. Interrupt, save a word, review it and end capture by voice. Test in a safe stationary environment. Avoid distracting the learner. No assurance of safe use in traffic or around machinery is implied.

- First meeting. Greet gently in both languages, invite the learner to share interests voluntarily and estimate ability through conversation. Use one relevant correction. Avoid patronizing language.
- Value. Help learners use language in context. A business learner should be able to negotiate a delivery, then apply the same expressions to a new supplier. A future course companion could help practice material from academic courses. Certification is outside the pilot.
- Reliability. Keep local practice useful during a network interruption. An Iranian gateway does not guarantee that an upstream international model stays available. Validate a domestic inference endpoint with international connectivity disabled before promising continuity.
- Family. Profiles are selected explicitly. Speaker verification, encrypted cross-device memory, consent-based family voices and reliable interruption during playback require additional work. Never infer a family relationship solely from voice.
- Translation. Keep original book photos local. Test media capture with permitted players. SIM call translation and protected media capture are outside this build.
- Evaluation. Count failed activations, learners who leave after their first turn, low-end phones and noisy environments. Compare these with returning learners to reduce survivorship bias. Measure first useful conversation, errors per command, time to first audio, return visits, cost per successful minute and transfer to an unfamiliar role play. No retention or market-size claim has been established.
