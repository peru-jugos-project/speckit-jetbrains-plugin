package com.speckit.jetbrains;

import com.intellij.psi.PsiFile;
import com.intellij.psi.util.CachedValueProvider;
import com.intellij.psi.util.CachedValuesManager;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;

/**
 * The requirement definitions of one {@code spec.md}: each ID mapped to the offsets of the ID on
 * its defining lines. Cached per file and invalidated by any modification, including unsaved edits.
 */
final class RequirementDefinitions {

    private RequirementDefinitions() {
    }

    static @NotNull Map<String, List<Integer>> of(@NotNull PsiFile spec) {
        return CachedValuesManager.getCachedValue(spec, () ->
                CachedValueProvider.Result.create(parse(spec.getText()), spec));
    }

    private static Map<String, List<Integer>> parse(CharSequence text) {
        Map<String, List<Integer>> definitions = new LinkedHashMap<>();
        int lineStart = 0;
        while (lineStart <= text.length()) {
            int lineEnd = lineStart;
            while (lineEnd < text.length() && text.charAt(lineEnd) != '\n') {
                lineEnd++;
            }
            Matcher matcher = RequirementIds.DEFINITION.matcher(text.subSequence(lineStart, lineEnd));
            if (matcher.find()) {
                definitions.computeIfAbsent(matcher.group(1), id -> new ArrayList<>())
                        .add(lineStart + matcher.start(1));
            }
            lineStart = lineEnd + 1;
        }
        return definitions;
    }
}
