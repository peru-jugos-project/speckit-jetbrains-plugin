package com.speckit.jetbrains;

import com.intellij.codeInsight.navigation.actions.GotoDeclarationAction;
import com.intellij.lang.injection.InjectedLanguageManager;
import com.intellij.openapi.editor.Editor;
import com.intellij.injected.editor.DocumentWindow;
import com.intellij.psi.impl.source.tree.injected.InjectedLanguageUtil;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiFile;

import java.util.List;

/** Covers FR-001: IDs in code blocks whose language is injected are navigable too. */
public class InjectedCodeFenceTest extends NavigationTestCase {

    public void testIdInsideInjectedCodeFenceNavigates() {
        loadScenario("injectedCodeFence");
        PsiFile plan = open("specs/001-demo/plan.md");
        int offset = offsetOf(plan, "FR-001", 0) + 3;
        PsiElement injected = InjectedLanguageManager.getInstance(getProject()).findInjectedElementAt(plan, offset);
        assertNotNull("the xml fence is expected to be an injected language fragment", injected);

        List<PsiElement> targets = targetsOn("specs/001-demo/plan.md", "FR-001");
        assertEquals(1, targets.size());
        assertEquals("spec.md", targets.get(0).getContainingFile().getName());
        assertEquals(3, lineOf(targets.get(0)));
    }

    public void testIdIsNavigableFromTheInjectedEditorUsedByTheIde() {
        loadScenario("injectedCodeFence");
        PsiFile plan = open("specs/001-demo/plan.md");
        int hostOffset = offsetOf(plan, "FR-001", 0) + 3;
        myFixture.getEditor().getCaretModel().moveToOffset(hostOffset);

        Editor injectedEditor = InjectedLanguageUtil.getEditorForInjectedLanguageNoCommit(
                myFixture.getEditor(), plan, hostOffset);
        assertNotSame("expected an injected editor for the xml fence", myFixture.getEditor(), injectedEditor);
        int injectedOffset = ((DocumentWindow) injectedEditor.getDocument()).hostToInjected(hostOffset);

        PsiElement[] targets = GotoDeclarationAction.findAllTargetElements(getProject(), injectedEditor, injectedOffset);
        assertNotNull(targets);
        assertEquals(1, targets.length);
        assertEquals("spec.md", targets[0].getContainingFile().getName());
        assertEquals(3, lineOf(targets[0]));
    }
}
