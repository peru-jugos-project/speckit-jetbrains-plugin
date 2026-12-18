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
import java.util.Objects;
import java.util.regex.Matcher;

/**
 * Navigates from an identifier mentioned in a feature's Markdown file to the lines of the same
 * feature that define it, for every registered {@link IdentifierKind}. It works on the text under
 * the caret, so it behaves the same in paragraphs, lists, tables, headings, inline code and code
 * blocks (research R3 of the requirement ID navigation feature).
 */
public final class IdentifierGotoDeclarationHandler implements GotoDeclarationHandler {

    private final List<IdentifierKind> kinds;

    public IdentifierGotoDeclarationHandler() {
        this(IdentifierKinds.all());
    }

    IdentifierGotoDeclarationHandler(List<IdentifierKind> kinds) {
        this.kinds = List.copyOf(kinds);
    }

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
        String text = file.getText();
        for (IdentifierKind kind : kinds) {
            String id = mentionAt(text, offset, kind);
            if (id != null) {
                return targets(file, kind, id, offset);
            }
        }
        return null;
    }

    @Override
    public @Nullable String getActionText(@NotNull DataContext context) {
        return null;
    }

    private static PsiElement @Nullable [] targets(PsiFile file, IdentifierKind kind, String id, int offset) {
        PsiFile definingFile = FeatureLocator.findDefiningFile(file, kind.definingFileName());
        if (definingFile == null) {
            return null;
        }
        List<Integer> definitions = IdentifierDefinitions.of(definingFile, kind).get(id);
        if (definitions == null || isDefiningOccurrence(file, definingFile, definitions, id.length(), offset)) {
            return null;
        }
        return definitions.stream()
                .map(definingFile::findElementAt)
                .filter(Objects::nonNull)
                .toArray(PsiElement[]::new);
    }

    /** The ID of {@code kind} whose text covers {@code offset}, or null. */
    private static @Nullable String mentionAt(CharSequence text, int offset, IdentifierKind kind) {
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
        Matcher matcher = kind.mention().matcher(text.subSequence(lineStart, lineEnd));
        while (matcher.find()) {
            if (lineStart + matcher.start() <= offset && offset < lineStart + matcher.end()) {
                return matcher.group();
            }
        }
        return null;
    }

    /** The ID on its defining line is the destination itself, so there is nowhere to navigate. */
    private static boolean isDefiningOccurrence(PsiFile file, PsiFile definingFile, List<Integer> definitions,
                                                int idLength, int offset) {
        if (!file.getOriginalFile().equals(definingFile.getOriginalFile())) {
            return false;
        }
        return definitions.stream().anyMatch(start -> start <= offset && offset < start + idLength);
    }
}
