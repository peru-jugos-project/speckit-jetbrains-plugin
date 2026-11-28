package com.speckit.jetbrains;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.command.WriteCommandAction;
import com.intellij.openapi.editor.Document;
import com.intellij.psi.PsiDocumentManager;
import com.intellij.psi.PsiFile;

import java.util.List;
import java.util.Map;

/** Covers FR-003 (what is a definition), FR-006 (duplicates) and FR-008 (live edits). */
public class RequirementDefinitionsTest extends NavigationTestCase {

    private static final String SPEC = "specs/001-demo/spec.md";

    public void testBoldIdAtStartOfListItemIsADefinition() {
        loadScenario("requirementDefinitions");
        PsiFile spec = open(SPEC);
        Map<String, List<Integer>> definitions = RequirementDefinitions.of(spec);
        assertEquals(List.of(3), lines(spec, definitions.get("FR-001")));
    }

    public void testDuplicateDefinitionsKeepEveryLineInOrder() {
        loadScenario("requirementDefinitions");
        PsiFile spec = open(SPEC);
        assertEquals(List.of(4, 6), lines(spec, RequirementDefinitions.of(spec).get("FR-002")));
    }

    public void testMentionsAndMalformedLinesAreNotDefinitions() {
        loadScenario("requirementDefinitions");
        Map<String, List<Integer>> definitions = RequirementDefinitions.of(open(SPEC));
        assertNull(definitions.get("FR-003"));
        assertNull(definitions.get("FR-004"));
        assertEquals(2, definitions.size());
    }

    public void testUnsavedEditsAreReflected() {
        loadScenario("requirementDefinitions");
        PsiFile spec = open(SPEC);
        assertEquals(List.of(3), lines(spec, RequirementDefinitions.of(spec).get("FR-001")));

        Document document = PsiDocumentManager.getInstance(getProject()).getDocument(spec);
        WriteCommandAction.runWriteCommandAction(getProject(), () -> document.insertString(0, "Inserted line\n"));
        PsiDocumentManager.getInstance(getProject()).commitAllDocuments();

        assertEquals(List.of(4), lines(spec, RequirementDefinitions.of(spec).get("FR-001")));
    }

    private List<Integer> lines(PsiFile spec, List<Integer> offsets) {
        assertNotNull(offsets);
        Document document = PsiDocumentManager.getInstance(getProject()).getDocument(spec);
        return offsets.stream().map(offset -> document.getLineNumber(offset) + 1).toList();
    }
}
