package com.speckit.jetbrains;

import com.intellij.openapi.command.WriteCommandAction;
import com.intellij.openapi.editor.Document;
import com.intellij.psi.PsiDocumentManager;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiFile;

import java.util.List;

/** Covers FR-006 (every defining line is offered) and FR-008 (unsaved edits are followed). */
public class DuplicateAndLiveEditTest extends NavigationTestCase {

    private static final String SPEC = "specs/001-demo/spec.md";
    private static final String PLAN = "specs/001-demo/plan.md";

    public void testIdDefinedTwiceOffersBothLines() {
        loadScenario("duplicateAndLiveEdit");
        List<PsiElement> targets = targetsOn(PLAN, "FR-001");
        assertEquals(List.of(3, 5), targets.stream().map(this::lineOf).sorted().toList());
    }

    public void testNavigationFollowsAnUnsavedEditOfSpec() {
        loadScenario("duplicateAndLiveEdit");
        assertEquals(List.of(4), targetsOn(PLAN, "FR-002").stream().map(this::lineOf).toList());

        PsiFile spec = open(SPEC);
        Document document = PsiDocumentManager.getInstance(getProject()).getDocument(spec);
        WriteCommandAction.runWriteCommandAction(getProject(), () -> document.insertString(0, "Inserted line\n"));
        PsiDocumentManager.getInstance(getProject()).commitAllDocuments();

        assertEquals(List.of(5), targetsOn(PLAN, "FR-002").stream().map(this::lineOf).toList());
    }
}
