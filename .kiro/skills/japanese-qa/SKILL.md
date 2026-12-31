---
name: japanese-qa
description: Use when writing or reviewing any Japanese text (readings, particles, conjugations, example sentences) for the app.
---

# Japanese QA rules

- Verify readings against JMdict (words) and KANJIDIC2 (kanji); never guess a reading.
- Check particle usage (は が を に で へ と も の か や から まで より ね よ) against the grammar source.
- Check conjugations of verb groups and い/な adjectives (past, negative, joined forms) before writing examples.
- Every question must have exactly one correct answer among its choices, with an explanation referencing source item ids.
- Keep all Japanese within N5 scope: vocabulary, kanji and grammar.
- Mark new or unchecked Japanese content `"reviewed": false`; only a human Japanese speaker flips it to true.
- Cross-check the grammar checklist in instructions.md section 4 against the grammar source and report differences.
