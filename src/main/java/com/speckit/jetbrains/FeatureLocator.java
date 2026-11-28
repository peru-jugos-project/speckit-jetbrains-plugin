package com.speckit.jetbrains;

import com.intellij.psi.PsiDirectory;
import com.intellij.psi.PsiFile;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Finds the Spec Kit feature a document belongs to. A feature is a folder {@code specs/<feature>/}
 * at any depth of the project; a document belongs to the nearest such folder above it.
 */
final class FeatureLocator {

    private static final String SPECS_FOLDER = "specs";

    private FeatureLocator() {
    }

    /** The {@code spec.md} of the feature containing {@code document}, or null if there is none. */
    static @Nullable PsiFile findSpec(@NotNull PsiFile document) {
        PsiDirectory directory = document.getOriginalFile().getContainingDirectory();
        while (directory != null) {
            PsiDirectory parent = directory.getParentDirectory();
            if (parent != null && SPECS_FOLDER.equals(parent.getName())) {
                return directory.findFile(RequirementIds.SPEC_FILE_NAME);
            }
            directory = parent;
        }
        return null;
    }
}
