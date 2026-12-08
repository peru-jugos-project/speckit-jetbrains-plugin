package com.speckit.jetbrains;

import com.intellij.psi.PsiElement;

import java.util.List;

/**
 * Covers SC-004 and constitution Principle VI: with 50 features of 100 requirements each,
 * navigation stays well under one second and does not depend on the number of features.
 */
public class ScaleTest extends NavigationTestCase {

    private static final int FEATURES = 50;
    private static final int REQUIREMENTS = 100;

    public void testNavigationIsFastInALargeProject() {
        for (int feature = 0; feature < FEATURES; feature++) {
            String dir = String.format("specs/%03d-feature/", feature);
            StringBuilder spec = new StringBuilder("# Feature Specification: Generated\n\n");
            for (int number = 1; number <= REQUIREMENTS; number++) {
                spec.append(String.format("- **FR-%03d**: Requirement %d of feature %d.%n", number, number, feature));
            }
            myFixture.addFileToProject(dir + "spec.md", spec.toString());
            myFixture.addFileToProject(dir + "tasks.md", "# Tasks\n\n- [ ] T001 Implement FR-100 and FR-050\n");
        }

        long worst = 0;
        for (int feature : new int[]{0, 25, 49}) {
            String path = String.format("specs/%03d-feature/tasks.md", feature);
            long start = System.nanoTime();
            List<PsiElement> targets = targetsOn(path, "FR-100");
            worst = Math.max(worst, (System.nanoTime() - start) / 1_000_000);
            assertEquals(1, targets.size());
            assertTrue(targets.get(0).getContainingFile().getVirtualFile().getPath()
                    .contains(String.format("specs/%03d-feature/", feature)));
            assertEquals(2 + REQUIREMENTS, lineOf(targets.get(0)));
        }
        assertTrue("slowest navigation took " + worst + " ms", worst < 1000);
    }
}
