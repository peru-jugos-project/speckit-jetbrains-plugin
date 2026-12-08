package com.speckit.jetbrains;

import com.intellij.codeInsight.navigation.actions.GotoDeclarationAction;
import com.intellij.openapi.editor.Document;
import com.intellij.psi.PsiDocumentManager;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiFile;
import com.intellij.testFramework.fixtures.BasePlatformTestCase;

import java.io.File;
import java.util.List;

/**
 * Base class for the navigation tests. A scenario is a directory under
 * {@code src/test/testData} that is copied into the test project, so every test works on real
 * Spec Kit style files ({@code specs/<feature>/spec.md}, {@code plan.md}, ...).
 */
public abstract class NavigationTestCase extends BasePlatformTestCase {

    @Override
    protected String getTestDataPath() {
        return new File("src/test/testData").getAbsolutePath();
    }

    /** Copies the scenario directory into the root of the test project. */
    protected void loadScenario(String scenario) {
        myFixture.copyDirectoryToProject(scenario, "");
    }

    /** Opens the project file at {@code path} and returns its PSI file. */
    protected PsiFile open(String path) {
        myFixture.configureFromTempProjectFile(path);
        return myFixture.getFile();
    }

    /** Offset of the {@code occurrence}-th (0-based) match of {@code text} in the open file. */
    protected int offsetOf(PsiFile file, String text, int occurrence) {
        String content = file.getText();
        int index = -1;
        for (int i = 0; i <= occurrence; i++) {
            index = content.indexOf(text, index + 1);
            assertTrue("'" + text + "' occurrence " + i + " not found in " + file.getName(), index >= 0);
        }
        return index;
    }

    /**
     * Targets Go to Declaration reaches from the middle of the {@code occurrence}-th (0-based)
     * match of {@code mention} in {@code path}; empty when the IDE would not navigate anywhere.
     */
    protected List<PsiElement> targetsOn(String path, String mention, int occurrence) {
        PsiFile file = open(path);
        int offset = offsetOf(file, mention, occurrence) + mention.length() / 2;
        myFixture.getEditor().getCaretModel().moveToOffset(offset);
        PsiElement[] targets = GotoDeclarationAction.findAllTargetElements(getProject(), myFixture.getEditor(), offset);
        return targets == null ? List.of() : List.of(targets);
    }

    /** Like {@link #targetsOn} for the {@code mention} found inside the first {@code context} text. */
    protected List<PsiElement> targetsInContext(String path, String context, String mention) {
        PsiFile file = open(path);
        int offset = offsetOf(file, context, 0) + context.indexOf(mention) + mention.length() / 2;
        myFixture.getEditor().getCaretModel().moveToOffset(offset);
        PsiElement[] targets = GotoDeclarationAction.findAllTargetElements(getProject(), myFixture.getEditor(), offset);
        return targets == null ? List.of() : List.of(targets);
    }

    protected List<PsiElement> targetsOn(String path, String mention) {
        return targetsOn(path, mention, 0);
    }

    /** 1-based line number of an element's start offset in its file. */
    protected int lineOf(PsiElement element) {
        PsiFile file = element.getContainingFile();
        Document document = PsiDocumentManager.getInstance(getProject()).getDocument(file);
        assertNotNull(document);
        return document.getLineNumber(element.getTextOffset()) + 1;
    }
}
