package com.speckit.jetbrains;

import com.intellij.psi.PsiDirectory;
import com.intellij.psi.PsiFile;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Finds the Spec Kit feature a document belongs to. A feature is a folder {@code specs/<feature>/}
 * at any depth of the project that contains a {@code spec.md}, since every Spec Kit feature starts
 * with its specification; a document belongs to the nearest such folder above it.
 */
final class FeatureLocator {

    private static final String SPECS_FOLDER = "specs";
    private static final String SPEC_FILE_NAME = "spec.md";

    private FeatureLocator() {
    }

    /** The {@code spec.md} of the feature containing {@code document}, or null if there is none. */
    static @Nullable PsiFile findSpec(@NotNull PsiFile document) {
        return findDefiningFile(document, SPEC_FILE_NAME);
    }

    /**
     * The file named {@code fileName} in the feature folder containing {@code document}, or null
     * when the document is in no feature or the feature has no such file.
     */
    static @Nullable PsiFile findDefiningFile(@NotNull PsiFile document, @NotNull String fileName) {
        PsiDirectory directory = document.getOriginalFile().getContainingDirectory();
        while (directory != null) {
            PsiDirectory parent = directory.getParentDirectory();
            if (parent != null && SPECS_FOLDER.equals(parent.getName())) {
                return directory.findFile(SPEC_FILE_NAME) == null ? null : directory.findFile(fileName);
            }
            directory = parent;
        }
        return null;
    }
}
