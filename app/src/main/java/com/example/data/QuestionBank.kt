package com.example.data

import kotlin.random.Random

object QuestionBank {

    val EASY_LIST: List<List<String>> = listOf(
        listOf("river", "apple", "mango", "cloud"),
        listOf("pencil", "bottle", "ruler", "eraser"),
        listOf("happy", "Brave", "kind", "smart"),
        listOf("garden", "forest", "desert", "island"),
        listOf("table", "chair", "bench", "sofa"),
        listOf("tiger", "zebra", "lion", "eagle"),
        listOf("water", "sugar", "milk", "bread"),
        listOf("dance", "drink", "dream", "drop"),
        listOf("school", "market", "temple", "office"),
        listOf("stone", "smile", "snake", "sleep"),
    )

    val MEDIUM_LIST: List<List<String>> = listOf(
        listOf("Humanity", "humble", "kinder", "honour"),
        listOf("weak", "window", "war", "weapon"),
        listOf("Single", "silent", "silver", "signal"),
        listOf("cheese", "Choice", "chair", "cheek"),
        listOf("blanket", "branch", "bright", "brother"),
        listOf("clean", "clear", "climb", "clock"),
        listOf("butter", "bundle", "build", "bubble"),
        listOf("plant", "plate", "plane", "place"),
        listOf("grain", "grade", "grass", "grand"),
        listOf("knife", "knock", "know", "kneel"),
    )

    val HARD_LIST: List<List<String>> = listOf(
        listOf("prepare", "present", "preserve", "pressure"),
        listOf("nation", "nature", "natural", "national"),
        listOf("friend", "friendly", "freeze", "fresh"),
        listOf("write", "wrong", "wrist", "wreck"),
        listOf("letter", "lesser", "lesson", "least"),
        listOf("Accept", "accent", "access", "accuse"),
        listOf("car", "carpet", "care", "card"),
        listOf("honest", "hour", "holiday", "honour"),
        listOf("desert", "design", "desire", "dessert"),
        listOf("beauty", "beautiful", "beach", "beast"),
    )

    fun sortAlphabetically(words: List<String>): List<String> =
        words.sortedWith(compareBy({ it.lowercase() }, { it }))

    fun generateSession(difficulty: Difficulty, count: Int, random: Random = Random.Default): List<QuizQuestion> {
        val pool: List<Pair<Difficulty, List<String>>> = when (difficulty) {
            Difficulty.EASY -> EASY_LIST.map { Difficulty.EASY to it }
            Difficulty.MEDIUM -> MEDIUM_LIST.map { Difficulty.MEDIUM to it }
            Difficulty.HARD -> HARD_LIST.map { Difficulty.HARD to it }
            Difficulty.MIX -> {
                val e = EASY_LIST.shuffled(random).take(4).map { Difficulty.EASY to it }
                val m = MEDIUM_LIST.shuffled(random).take(4).map { Difficulty.MEDIUM to it }
                val h = HARD_LIST.shuffled(random).take(4).map { Difficulty.HARD to it }
                (e + m + h)
            }
        }
        return pool.shuffled(random).take(count).mapIndexed { index, (diff, words) ->
            val shuffledWords = ensureNotAlreadySorted(words, random)
            buildQuestion(id = "${diff.key}_${index}_${words.first()}", difficulty = diff, words = shuffledWords, random = random)
        }
    }

    fun rebuildForPractice(question: QuizQuestion, random: Random = Random.Default): QuizQuestion {
        val shuffledWords = ensureNotAlreadySorted(question.originalWords, random)
        return buildQuestion(
            id = "${question.id}_practice",
            difficulty = question.difficulty,
            words = shuffledWords,
            random = random,
        )
    }

    private fun ensureNotAlreadySorted(words: List<String>, random: Random): List<String> {
        val sorted = sortAlphabetically(words)
        var candidate = words.shuffled(random)
        var guard = 0
        while (candidate == sorted && guard < 10) {
            candidate = words.shuffled(random)
            guard++
        }
        return candidate
    }

    private fun buildQuestion(
        id: String,
        difficulty: Difficulty,
        words: List<String>,
        random: Random,
    ): QuizQuestion {
        val correct = sortAlphabetically(words)
        val distractors = generateDistractors(correct, random)
        val labels = listOf("A", "B", "C", "D")
        val combined = (listOf(correct) + distractors).shuffled(random)
        val options = combined.mapIndexed { idx, optWords ->
            McqOption(
                label = labels[idx],
                words = optWords,
                isCorrect = optWords == correct,
            )
        }
        return QuizQuestion(
            id = id,
            difficulty = difficulty,
            originalWords = words,
            correctOrder = correct,
            mcqOptions = options,
        )
    }

    private fun generateDistractors(correct: List<String>, random: Random): List<List<String>> {
        val seen = mutableSetOf(correct)
        val results = mutableListOf<List<String>>()

        // 1. Swap adjacent pair (classic subtle mistake)
        val candidates = listOf(
            swap(correct, 0, 1),
            swap(correct, 1, 2),
            swap(correct, 2, 3),
            swap(correct, 0, 2),
            swap(correct, 1, 3),
            correct.reversed(),
        ).shuffled(random)

        for (c in candidates) {
            if (results.size >= 3) break
            if (seen.add(c)) results.add(c)
        }
        while (results.size < 3) {
            val s = correct.shuffled(random)
            if (seen.add(s)) results.add(s)
        }
        return results
    }

    private fun swap(list: List<String>, i: Int, j: Int): List<String> {
        val m = list.toMutableList()
        val tmp = m[i]
        m[i] = m[j]
        m[j] = tmp
        return m
    }
}

object AlphabetCoachEngine {

    fun firstDiffIndex(a: String, b: String): Int {
        val la = a.lowercase()
        val lb = b.lowercase()
        val minLen = minOf(la.length, lb.length)
        for (i in 0 until minLen) {
            if (la[i] != lb[i]) return i
        }
        return minLen
    }

    fun analyze(
        originalWords: List<String>,
        correctOrder: List<String>,
        userOrder: List<String>,
    ): QuestionAnalysis {
        val hasCapitalTrap = originalWords.any { it.isNotEmpty() && it[0].isUpperCase() }
        var hasPrefixTrap = false

        val silentStarts = setOf("kn", "wr", "ho")
        val hasSilentLeadTrap = originalWords.any { w ->
            val lw = w.lowercase()
            silentStarts.any { lw.startsWith(it) }
        }

        val decisiveIndices = MutableList(correctOrder.size) { 0 }
        val reasons = MutableList(correctOrder.size) { PairReason.FIRST_WORD }
        val comparedWith = MutableList<String?>(correctOrder.size) { null }

        for (i in 1 until correctOrder.size) {
            val prev = correctOrder[i - 1]
            val curr = correctOrder[i]
            val diff = firstDiffIndex(prev, curr)
            val prevLow = prev.lowercase()
            val currLow = curr.lowercase()
            comparedWith[i] = prev
            if (diff == prevLow.length && currLow.startsWith(prevLow)) {
                hasPrefixTrap = true
                reasons[i] = PairReason.PREFIX_SHORTER
                decisiveIndices[i] = (diff - 1).coerceAtLeast(0)
            } else {
                reasons[i] = PairReason.LETTER_DIFF
                decisiveIndices[i] = diff
            }
        }
        // Highlight row 0's deciding column against row 1 as well
        if (correctOrder.size >= 2) {
            val d0 = firstDiffIndex(correctOrder[0], correctOrder[1])
            decisiveIndices[0] = d0.coerceAtMost(correctOrder[0].lastIndex.coerceAtLeast(0))
            comparedWith[0] = correctOrder[1]
        }

        val maxDecisive = decisiveIndices.maxOrNull() ?: 0
        val maxWordLen = correctOrder.maxOfOrNull { it.length } ?: 1
        val maxShown = (maxDecisive + 2).coerceIn(3, 6).coerceAtMost(maxWordLen)

        val rows = correctOrder.mapIndexed { idx, word ->
            ComparisonRow(
                rank = idx + 1,
                word = word,
                letters = word.take(maxShown).lowercase().toList(),
                decisiveIndex = decisiveIndices[idx].coerceAtMost((word.take(maxShown).length - 1).coerceAtLeast(0)),
                reasonCode = reasons[idx],
                comparedWith = comparedWith[idx],
                isCapitalized = word.isNotEmpty() && word[0].isUpperCase(),
            )
        }

        val mistake = if (userOrder.size == correctOrder.size && userOrder != correctOrder) {
            var mismatch = 0
            for (i in correctOrder.indices) {
                if (userOrder[i] != correctOrder[i]) {
                    mismatch = i
                    break
                }
            }
            val uWord = userOrder[mismatch]
            val cWord = correctOrder[mismatch]
            val diff = firstDiffIndex(cWord, uWord)
            val isPrefix = (diff == cWord.length && uWord.lowercase().startsWith(cWord.lowercase()))
            val isCapTrap = hasCapitalTrap && (
                (uWord.firstOrNull()?.isUpperCase() == true) ||
                    (cWord.firstOrNull()?.isUpperCase() == true)
                )
            val okCh = cWord.lowercase().getOrNull(diff)
            val badCh = uWord.lowercase().getOrNull(diff)
            MistakeDiagnosis(
                mismatchIndex = mismatch,
                userWord = uWord,
                correctWord = cWord,
                diffIndex = diff,
                isPrefixMistake = isPrefix,
                isCapitalTrap = isCapTrap,
                badChar = badCh,
                okChar = okCh,
            )
        } else {
            null
        }

        return QuestionAnalysis(
            rows = rows,
            maxShownLetters = maxShown,
            hasCapitalTrap = hasCapitalTrap,
            hasPrefixTrap = hasPrefixTrap,
            hasSilentLeadTrap = hasSilentLeadTrap,
            mistake = mistake,
        )
    }
}
