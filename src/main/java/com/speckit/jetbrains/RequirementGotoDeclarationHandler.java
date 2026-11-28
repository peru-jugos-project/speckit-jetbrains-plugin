package com.speckit.jetbrains;

import com.intellij.codeInsight.navigation.actions.GotoDeclarationHandler;
import com.intellij.openapi.actionSystem.DataContext;
import com.intellij.openapi.editor.Editor;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiFile;
import org.intellij.plugins.markdown.lang.MarkdownLanguage;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.regex.Matcher;

/**
 * Navigates from a requirement ID mentioned in a feature's Markdown file to the lines of that
 * feature's {@code spec.md} that define it. It works on the text under the caret, so it behaves the
 * same in paragraphs, lists, tables, headings, inline code and code blocks (research R3).
 */
public final class RequirementGotoDeclarationHandler implements GotoDeclarationHandler {

    @Override
    public PsiElement @Nullable [] getGotoDeclarationTargets(@Nullable PsiElement sourceElement,
                                                             int offset, Editor editor) {
        if (sourceElement == null) {
            return null;
        }
        PsiFile file = sourceElement.getContainingFile();
        if (file == null || !file.getLanguage().isKindOf(MarkdownLanguage.INSTANCE)) {
            return null;
        }
        String id = mentionAt(file.getText(), offset);
        if (id == null) {
            return null;
        }
        PsiFile spec = FeatureLocator.findSpec(file);
        if (spec == null) {
            return null;
        }
        List<Integer> definitions = RequirementDefinitions.of(spec).get(id);
        if (definitions == null || isDefiningOccurrence(file, spec, definitions, offset)) {
            return null;
        }
        return definitions.stream()
                .map(spec::findElementAt)
                .filter(target -> target != null)
                .toArray(PsiElement[]::new);
    }

    @Override
    public @Nullable String getActionText(@NotNull DataContext context) {
        return null;
    }

    /** The requirement ID whose text covers {@code offset}, or null. */
    private static @Nullable String mentionAt(CharSequence text, int offset) {
        if (offset < 0 || offset >= text.length()) {
            return null;
        }
        int lineStart = offset;
        while (lineStart > 0 && text.charAt(lineStart - 1) != '\n') {
            lineStart--;
        }
        int lineEnd = offset;
        while (lineEnd < text.length() && text.charAt(lineEnd) != '\n') {
            lineEnd++;
        }
        Matcher matcher = RequirementIds.MENTION.matcher(text.subSequence(lineStart, lineEnd));
        while (matcher.find()) {
            if (lineStart + matcher.start() <= offset && offset < lineStart + matcher.end()) {
                return matcher.group();
            }
        }
        return null;
    }

    /** The ID on its defining line is the destination itself, so there is nowhere to navigate. */
    private static boolean isDefiningOccurrence(PsiFile file, PsiFile spec, List<Integer> definitions, int offset) {
        if (!file.getOriginalFile().equals(spec.getOriginalFile())) {
            return false;
        }
        return definitions.stream().anyMatch(start -> start <= offset && offset < start + idLength(spec, start));
    }

    private static int idLength(PsiFile spec, int start) {
        Matcher matcher = RequirementIds.MENTION.matcher(spec.getText().substring(start));
        return matcher.lookingAt() ? matcher.end() : 0;
    }
}
