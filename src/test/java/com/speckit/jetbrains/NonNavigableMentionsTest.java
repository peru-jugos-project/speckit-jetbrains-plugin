package com.speckit.jetbrains;

/** Covers FR-004 and FR-009: undefined IDs and other identifiers are not navigable. */
public class NonNavigableMentionsTest extends NavigationTestCase {

    private static final String PLAN = "specs/001-demo/plan.md";

    public void testUndefinedIdHasNoTarget() {
        loadScenario("nonNavigable");
        assertTrue(targetsOn(PLAN, "FR-099").isEmpty());
    }

    public void testFeatureWithoutSpecHasNoTarget() {
        loadScenario("nonNavigable");
        assertTrue(targetsOn("specs/002-nospec/plan.md", "FR-001").isEmpty());
    }

    public void testFileOutsideAFeatureHasNoTarget() {
        loadScenario("nonNavigable");
        assertTrue(targetsOn("docs/outside.md", "FR-001").isEmpty());
    }

    public void testSuccessCriteriaIdIsNotNavigable() {
        loadScenario("nonNavigable");
        assertTrue(targetsOn(PLAN, "SC-001").isEmpty());
    }

    public void testTaskIdIsNotNavigable() {
        loadScenario("nonNavigable");
        assertTrue(targetsOn(PLAN, "T001").isEmpty());
    }

    public void testLowercaseIdIsNotNavigable() {
        loadScenario("nonNavigable");
        assertTrue(targetsOn(PLAN, "fr-001").isEmpty());
    }

    public void testIdInsideALongerWordIsNotNavigable() {
        loadScenario("nonNavigable");
        assertTrue(targetsOn(PLAN, "AFR-001").isEmpty());
        assertTrue(targetsOn(PLAN, "FR-0012x").isEmpty());
    }
}
