package com.speckit.jetbrains;

import com.intellij.openapi.util.Key;
import com.intellij.psi.PsiFile;
import com.intellij.psi.util.CachedValue;
import com.intellij.psi.util.CachedValueProvider;
import com.intellij.psi.util.CachedValuesManager;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The definitions of one identifier kind in one file: each ID mapped to the offsets of the ID on
 * its defining lines. Cached per file and per kind; any modification of the file, including
 * unsaved edits, drops every kind's definitions for it.
 */
final class IdentifierDefinitions {

    /**
     * One cache key per kind, so each cached value is final once built: the platform may rebuild
     * a cached value and expect an equal result.
     */
    private static final Map<IdentifierKind, Key<CachedValue<Map<String, List<Integer>>>>> KEYS =
            new ConcurrentHashMap<>();

    private IdentifierDefinitions() {
    }

    /** The requirement definitions of a {@code spec.md}. */
    static @NotNull Map<String, List<Integer>> of(@NotNull PsiFile spec) {
        return of(spec, IdentifierKinds.REQUIREMENT);
    }

    static @NotNull Map<String, List<Integer>> of(@NotNull PsiFile file, @NotNull IdentifierKind kind) {
        Key<CachedValue<Map<String, List<Integer>>>> key = KEYS.computeIfAbsent(kind,
                k -> Key.create("IdentifierDefinitions " + k.mention().pattern()));
        return CachedValuesManager.getManager(file.getProject()).getCachedValue(file, key,
                () -> CachedValueProvider.Result.create(parse(file.getText(), kind.definition()), file), false);
    }

    private static Map<String, List<Integer>> parse(CharSequence text, Pattern definition) {
        Map<String, List<Integer>> definitions = new LinkedHashMap<>();
        int lineStart = 0;
        while (lineStart <= text.length()) {
            int lineEnd = lineStart;
            while (lineEnd < text.length() && text.charAt(lineEnd) != '\n') {
                lineEnd++;
            }
            Matcher matcher = definition.matcher(text.subSequence(lineStart, lineEnd));
            if (matcher.find()) {
                definitions.computeIfAbsent(matcher.group(1), id -> new ArrayList<>())
                        .add(lineStart + matcher.start(1));
            }
            lineStart = lineEnd + 1;
        }
        return definitions;
    }
}
