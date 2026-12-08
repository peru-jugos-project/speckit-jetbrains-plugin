package com.speckit.jetbrains;

import com.intellij.psi.PsiElement;

import java.util.List;

/** Covers FR-001: a mention navigates from every Markdown context, code included. */
public class MarkdownContextsTest extends NavigationTestCase {

    private static final String PLAN = "specs/001-demo/plan.md";

    public void testParagraph() {
        assertNavigatesFrom("Paragraph mention of FR-001");
    }

    public void testListItem() {
        assertNavigatesFrom("List item mentioning FR-001");
    }

    public void testTableCell() {
        assertNavigatesFrom("| FR-001 |");
    }

    public void testHeading() {
        assertNavigatesFrom("Plan for FR-001");
    }

    public void testInlineCode() {
        assertNavigatesFrom("`FR-001`");
    }

    public void testFencedCodeBlock() {
        assertNavigatesFrom("Fenced code mentions FR-001");
    }

    private void assertNavigatesFrom(String context) {
        loadScenario("markdownContexts");
        List<PsiElement> targets = targetsInContext(PLAN, context, "FR-001");
        assertEquals("no navigation from: " + context, 1, targets.size());
        assertEquals("spec.md", targets.get(0).getContainingFile().getName());
        assertEquals(3, lineOf(targets.get(0)));
    }
}
