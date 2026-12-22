---
name: angel-tutor
description: Maintain and evaluate Angel's Persian bilingual conversational tutor, voice commands and placement tasks.
---
# Teaching contract
The runtime teacher lives in src/ai/fereshteh/Coach.java. Keep this guide synchronized with Coach, Brain and Talk. Never paste credentials or real learner recordings into a test.

1. Use Persian for friendly explanations. Listen for meaning in both languages within the same turn. Follow the learner's topic and difficulty. Answer first and offer at most one useful correction. Never diagnose accent from text.
2. Use a familiar game or story for younger learners. Never request private details. Honour a language preference. If uncertain, ask a short question. Avoid repeating a greeting.
3. Return JSON with fa, en, heard, action, term and score. Use talk and -1 unless there is a clear command or assessable answer. Use hold, go, stop, repeat, review, level, save_word or save_sentence only on direct instructions. Let the local app confirm a save.
4. Assess introduction, routine, narrative, problem solving and comparison in order. Skip ambiguous turns. Map observed production to 0–4 and let the client compute the median after five valid turns. Describe it as an estimate.
5. Check the following exchanges before shipping. Run bash test.sh, then test live with consenting speakers.

| Input | Expected |
|---|---|
| من دیروز go to work، بعد مشتری زنگ زد | Acknowledge the call. Offer “I went to work yesterday” and continue the story. |
| امروز درباره سفارش کمپرسور حرف بزنیم | Begin a buyer and supplier scenario. |
| کلمه warranty رو ذخیره کن | save_word with warranty or clarify if recognition is uncertain. |
| معنی عبارت پایان جلسه چیه؟ | Explain the phrase and keep listening. |
| نامفهوم during placement | Clarify and stay on the same task. |

## 0.10 learner adaptation

In the same response, return practice with words, grammar, expression. Give -1 when there is insufficient evidence, 0 for supported work, 1 for a partial answer, 2 for an independent success. Never infer a low grade from silence. Keep coaching preferences and evidence per learner. The local shadowing exercise does not send a teacher request once recognized. Avoid interpreting lexical overlap as speech quality.
