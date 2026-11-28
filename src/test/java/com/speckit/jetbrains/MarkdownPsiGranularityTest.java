package com.speckit.jetbrains;

import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiFile;

/**
 * Documents (research R3) how the Markdown plugin structures the PSI around a requirement ID:
 * in every context the full ID must lie inside one PSI element.
 *
 * <p>Outcome: the ID is never split. But only {@code MarkdownParagraph} hosts references; table
 * cells, header content and code fence content do not, and leaf elements return no references
 * from registered contributors. That is why navigation uses a {@code GotoDeclarationHandler}.
 */
public class MarkdownPsiGranularityTest extends NavigationTestCase {

    public void testFullIdIsInsideOneElementInEveryContext() {
        loadScenario("granularity");
        PsiFile file = open("specs/001-demo/plan.md");
        String[] contexts = {"Plan for FR-001", "Paragraph mention of FR-001", "List item mentioning FR-001",
                "| FR-001 |", "`FR-001`", "Fenced code mentions FR-001"};
        for (String context : contexts) {
            int offset = offsetOf(file, context, 0) + context.indexOf("FR-001");
            PsiElement leaf = file.findElementAt(offset);
            assertNotNull(context, leaf);
            int start = leaf.getTextRange().getStartOffset();
            int end = leaf.getTextRange().getEndOffset();
            assertTrue("ID split across tokens in context '" + context + "', leaf='" + leaf.getText()
                    + "' type=" + leaf.getNode().getElementType() + " parent=" + leaf.getParent().getClass().getSimpleName(),
                    start <= offset && offset + "FR-001".length() <= end);
        }
    }
}
