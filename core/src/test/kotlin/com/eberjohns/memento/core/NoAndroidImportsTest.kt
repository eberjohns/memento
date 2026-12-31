package com.eberjohns.memento.core

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class NoAndroidImportsTest {

    @Test
    fun coreMainSourceHasNoAndroidImports() {
        val mainDir = File("src/main").let {
            if (it.exists()) it else File("core/src/main")
        }
        assertTrue("Expected core/src/main to exist at ${mainDir.absolutePath}", mainDir.exists())

        val violations = mutableListOf<String>()
        mainDir.walkTopDown()
            .filter { it.isFile && it.extension == "kt" }
            .forEach { file ->
                file.readLines().forEachIndexed { index, line ->
                    val trimmed = line.trim()
                    if (trimmed.startsWith("import android.") || trimmed.startsWith("import androidx.")) {
                        violations += "${file.path}:${index + 1}: $trimmed"
                    }
                }
            }

        assertTrue("Found forbidden Android imports in :core:\n${violations.joinToString("\n")}", violations.isEmpty())
    }
}
