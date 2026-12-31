package com.example.n5study.data

/**
 * A single fill-in-the-blank grammar drill question.
 *
 * The [prompt] shows the Japanese sentence with the target particle/form
 * replaced by "___". [choices] always contains exactly 4 strings;
 * [answerIndex] is the 0-based index of the correct one.
 */
data class GrammarDrillQuestion(
    val prompt: String,         // sentence with ___ in place of the grammar point
    val choices: List<String>,  // exactly 4
    val answerIndex: Int,       // 0–3
    val explanation: String,    // pattern meaning + commonMistake guidance
    val patternId: String,
    val patternLabel: String,   // e.g. "〜は"
)

object GrammarDrillGenerator {

    /**
     * Generates one question per grammar example sentence by hiding the
     * pattern text in the sentence and offering 3 distractors drawn from
     * other patterns in the same set.
     *
     * Rules:
     * - Target text must appear in the sentence to produce a valid question;
     *   items with no match are skipped silently.
     * - Distractors are drawn from other patterns whose particle/form text
     *   is different from the correct answer.
     * - Choices are shuffled deterministically by [seed].
     * - Returns at most [limit] questions (default 20).
     */
    fun generate(
        items: List<GrammarItem>,
        seed: Long = 0L,
        limit: Int = 20,
    ): List<GrammarDrillQuestion> {
        val rand = java.util.Random(seed)
        val questions = mutableListOf<GrammarDrillQuestion>()

        for (item in items) {
            if (questions.size >= limit) break
            val correctForm = extractForm(item.pattern)
            for (example in item.examples) {
                if (questions.size >= limit) break
                val ja = example.ja
                if (!ja.contains(correctForm)) continue

                val prompt = ja.replaceFirst(correctForm, "___")
                val distractors = items
                    .filter { it.id != item.id }
                    .mapNotNull { extractForm(it.pattern).takeIf { f -> f != correctForm && f.isNotEmpty() } }
                    .distinct()
                    .shuffled(rand)
                    .take(3)
                if (distractors.size < 3) continue   // not enough variety, skip

                val allChoices = (listOf(correctForm) + distractors).shuffled(rand)
                val answerIndex = allChoices.indexOf(correctForm)

                questions.add(
                    GrammarDrillQuestion(
                        prompt = prompt,
                        choices = allChoices,
                        answerIndex = answerIndex,
                        explanation = "${item.pattern}：${item.meaning}\n${item.commonMistake}",
                        patternId = item.id,
                        patternLabel = item.pattern,
                    )
                )
                break  // one question per item is enough for the queue
            }
        }
        return questions
    }

    /**
     * Extracts the bare particle/form from a pattern label like "〜は", "〜ます",
     * "〜てください" by removing leading "〜" markers and anything after "（".
     */
    fun extractForm(pattern: String): String =
        pattern
            .trimStart('〜')
            .substringBefore('（')
            .substringBefore('/')
            .trim()
}
