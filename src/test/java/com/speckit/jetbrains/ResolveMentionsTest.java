package com.speckit.jetbrains;

import com.intellij.psi.PsiElement;

import java.util.List;

/** Covers FR-001, FR-002 and FR-007: a mention resolves to the line that defines it. */
public class ResolveMentionsTest extends NavigationTestCase {

    private static final String FEATURE = "specs/001-demo/";

    public void testMentionInTasksResolvesToItsDefinitionLine() {
        loadScenario("resolveMentions");
        assertSingleTargetOnSpecLine(targetsOn(FEATURE + "tasks.md", "FR-002"), 6);
    }

    public void testEachMentionOnTheSameLineResolvesIndependently() {
        loadScenario("resolveMentions");
        assertSingleTargetOnSpecLine(targetsOn(FEATURE + "tasks.md", "FR-001"), 5);
        assertSingleTargetOnSpecLine(targetsOn(FEATURE + "tasks.md", "FR-002", 1), 6);
    }

    public void testMentionInPlanResolves() {
        loadScenario("resolveMentions");
        assertSingleTargetOnSpecLine(targetsOn(FEATURE + "plan.md", "FR-001"), 5);
    }

    public void testMentionInResearchResolves() {
        loadScenario("resolveMentions");
        assertSingleTargetOnSpecLine(targetsOn(FEATURE + "research.md", "FR-002"), 6);
    }

    public void testMentionInChecklistResolves() {
        loadScenario("resolveMentions");
        assertSingleTargetOnSpecLine(targetsOn(FEATURE + "checklists/requirements.md", "FR-001"), 5);
    }

    public void testNonDefiningMentionInsideSpecResolvesToTheDefinition() {
        loadScenario("resolveMentions");
        // "see also FR-001" on the FR-002 line is the second FR-001 occurrence in spec.md.
        assertSingleTargetOnSpecLine(targetsOn(FEATURE + "spec.md", "FR-001", 1), 5);
    }

    public void testDefiningOccurrenceIsNotNavigable() {
        loadScenario("resolveMentions");
        assertTrue(targetsOn(FEATURE + "spec.md", "FR-001", 0).isEmpty());
    }

    private void assertSingleTargetOnSpecLine(List<PsiElement> targets, int expectedLine) {
        assertEquals(1, targets.size());
        assertEquals("spec.md", targets.get(0).getContainingFile().getName());
        assertEquals(expectedLine, lineOf(targets.get(0)));
    }
}
