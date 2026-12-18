package com.speckit.jetbrains;

import com.intellij.codeInsight.navigation.actions.GotoDeclarationHandler;
import com.intellij.openapi.command.WriteCommandAction;
import com.intellij.openapi.editor.Document;
import com.intellij.psi.PsiDocumentManager;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiFile;
import com.intellij.testFramework.ExtensionTestUtil;

import java.util.List;
import java.util.regex.Pattern;

/**
 * Registers test-only kinds next to the requirement kind, through the same handler the IDE uses:
 * a task-like kind defined in {@code tasks.md}, and a success-criteria-like kind that shares
 * {@code spec.md} with requirements. Public because JUnit 3 only runs public test classes.
 */
public class IdentifierKindsTest extends NavigationTestCase {

    private static final IdentifierKind TASK = new IdentifierKind(
            "tasks.md",
            Pattern.compile("\\bT\\d+\\b"),
            Pattern.compile("^\\s*[-*+]\\s+\\[[ xX]\\]\\s+(T\\d+)\\b"));

    private static final IdentifierKind SUCCESS = new IdentifierKind(
            "spec.md",
            Pattern.compile("\\bSC-\\d+\\b"),
            Pattern.compile("^\\s*[-*+]\\s+\\*\\*(SC-\\d+)\\*\\*"));

    private static final String PLAN_A = "specs/001-a/plan.md";
    private static final String TASKS_A = "specs/001-a/tasks.md";
    private static final String SPEC_A = "specs/001-a/spec.md";

    @Override
    protected void setUp() throws Exception {
        super.setUp();
        ExtensionTestUtil.maskExtensions(GotoDeclarationHandler.EP_NAME,
                List.of(new IdentifierGotoDeclarationHandler(List.of(IdentifierKinds.REQUIREMENT, TASK, SUCCESS))),
                getTestRootDisposable());
        loadScenario("identifierKinds");
    }

    public void testKindDefinedInAnotherFileResolvesThere() {
        assertTargets(targetsOn(PLAN_A, "T001"), "001-a/tasks.md", 3);
        assertTargets(targetsOn(PLAN_A, "T002"), "001-a/tasks.md", 4);
        assertTargets(targetsOn(PLAN_A, "T003"), "001-a/tasks.md", 5, 9);
    }

    public void testKindsSharingAFileFindOnlyTheirOwnDefinitions() {
        assertTargets(targetsOn(PLAN_A, "FR-001"), "001-a/spec.md", 5);
        assertTargets(targetsOn(PLAN_A, "SC-001"), "001-a/spec.md", 6);
    }

    public void testMentionInsideTheDefiningFile() {
        assertTargets(targetsInContext(TASKS_A, "finish T001", "T001"), "001-a/tasks.md", 3);
        assertTrue(targetsOn(TASKS_A, "T001").isEmpty());
    }

    public void testUndefinedIdsHaveNoTarget() {
        assertTrue(targetsOn(PLAN_A, "T099").isEmpty());
        assertTrue(targetsOn(PLAN_A, "SC-099").isEmpty());
    }

    public void testFeatureWithoutTheDefiningFile() {
        assertTrue(targetsOn("specs/003-notasks/plan.md", "T001").isEmpty());
        assertTargets(targetsOn("specs/003-notasks/plan.md", "FR-001"), "003-notasks/spec.md", 3);
    }

    public void testFolderWithoutSpecIsNotAFeature() {
        assertTrue(targetsOn("specs/004-nospec/plan.md", "T001").isEmpty());
    }

    public void testResolutionStaysInTheFeature() {
        assertTargets(targetsOn("specs/002-b/plan.md", "T001"), "002-b/tasks.md", 5);
    }

    public void testUnsavedEditOfTheDefiningFileIsFollowed() {
        insertLineAtStart(TASKS_A);
        assertTargets(targetsOn(PLAN_A, "T001"), "001-a/tasks.md", 4);
        assertTargets(targetsOn(PLAN_A, "FR-001"), "001-a/spec.md", 5);
    }

    public void testUnsavedEditOfASharedFileIsFollowedByEveryKind() {
        assertTargets(targetsOn(PLAN_A, "FR-001"), "001-a/spec.md", 5);
        assertTargets(targetsOn(PLAN_A, "SC-001"), "001-a/spec.md", 6);

        insertLineAtStart(SPEC_A);

        assertTargets(targetsOn(PLAN_A, "SC-001"), "001-a/spec.md", 7);
        assertTargets(targetsOn(PLAN_A, "FR-001"), "001-a/spec.md", 6);
    }

    private void insertLineAtStart(String path) {
        PsiFile file = open(path);
        Document document = PsiDocumentManager.getInstance(getProject()).getDocument(file);
        assertNotNull(document);
        WriteCommandAction.runWriteCommandAction(getProject(), () -> document.insertString(0, "Inserted line\n"));
        PsiDocumentManager.getInstance(getProject()).commitAllDocuments();
    }

    private void assertTargets(List<PsiElement> targets, String fileSuffix, Integer... lines) {
        assertEquals(List.of(lines), targets.stream().map(this::lineOf).sorted().toList());
        for (PsiElement target : targets) {
            String path = target.getContainingFile().getVirtualFile().getPath();
            assertTrue(path + " should end with " + fileSuffix, path.endsWith(fileSuffix));
        }
    }
}
