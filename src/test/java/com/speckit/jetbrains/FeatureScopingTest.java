package com.speckit.jetbrains;

import com.intellij.psi.PsiElement;

import java.util.List;

/** Covers FR-001 and FR-005: a mention resolves inside its own feature only. */
public class FeatureScopingTest extends NavigationTestCase {

    public void testSameIdInAnotherFeatureIsIgnored() {
        loadScenario("featureScoping");
        List<PsiElement> targets = targetsOn("specs/002-b/plan.md", "FR-001");
        assertEquals(1, targets.size());
        assertTrue(targets.get(0).getContainingFile().getVirtualFile().getPath().endsWith("specs/002-b/spec.md"));
        assertEquals(5, lineOf(targets.get(0)));
    }

    public void testIdDefinedOnlyInAnotherFeatureHasNoTarget() {
        loadScenario("featureScoping");
        assertTrue(targetsOn("specs/002-b/plan.md", "FR-005").isEmpty());
    }

    public void testModulesResolveIndependently() {
        loadScenario("featureScoping");
        List<PsiElement> inA = targetsOn("module-a/specs/001-x/plan.md", "FR-001");
        List<PsiElement> inB = targetsOn("module-b/specs/001-x/plan.md", "FR-001");
        assertEquals(1, inA.size());
        assertEquals(1, inB.size());
        assertTrue(inA.get(0).getContainingFile().getVirtualFile().getPath().contains("module-a/"));
        assertTrue(inB.get(0).getContainingFile().getVirtualFile().getPath().contains("module-b/"));
        assertEquals(7, lineOf(inA.get(0)));
        assertEquals(9, lineOf(inB.get(0)));
    }
}
