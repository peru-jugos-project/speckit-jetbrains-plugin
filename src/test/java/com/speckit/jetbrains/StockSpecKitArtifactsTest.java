package com.speckit.jetbrains;

import com.intellij.openapi.editor.Document;
import com.intellij.psi.PsiDocumentManager;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiFile;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Covers FR-010 and SC-005: navigation works on unmodified Spec Kit generated files. The test data
 * is a snapshot of this repository's own feature documents, exactly as Spec Kit produced them.
 */
public class StockSpecKitArtifactsTest extends NavigationTestCase {

    private static final String FEATURE = "specs/001-requirement-id-navigation/";

    public void testEveryRequirementMentionedInTasksNavigatesToItsDefinition() {
        loadScenario("stockSpecKit");
        PsiFile spec = open(FEATURE + "spec.md");
        Document specDocument = PsiDocumentManager.getInstance(getProject()).getDocument(spec);
        int checked = 0;
        for (int number = 1; number <= 10; number++) {
            String id = String.format("FR-%03d", number);
            String definition = "- **" + id + "**:";
            int definitionOffset = spec.getText().indexOf(definition);
            assertTrue(id + " is defined in the snapshot", definitionOffset >= 0);
            int expectedLine = specDocument.getLineNumber(definitionOffset) + 1;

            List<PsiElement> targets = targetsOn(FEATURE + "tasks.md", id);
            assertEquals("targets of " + id, 1, targets.size());
            assertEquals("spec.md", targets.get(0).getContainingFile().getName());
            assertEquals("line of " + id, expectedLine, lineOf(targets.get(0)));
            checked++;
        }
        assertEquals(10, checked);
    }

    public void testMentionsInOtherSpecKitDocumentsNavigate() {
        loadScenario("stockSpecKit");
        int navigated = 0;
        for (String document : List.of("plan.md", "research.md", "data-model.md", "quickstart.md", "checklists/requirements.md")) {
            Matcher matcher = Pattern.compile("FR-0(0[1-9]|10)").matcher(open(FEATURE + document).getText());
            if (matcher.find()) {
                String mention = matcher.group();
                assertEquals(document + " mention " + mention, 1, targetsOn(FEATURE + document, mention).size());
                navigated++;
            }
        }
        assertTrue("at least one other document mentions a requirement", navigated > 0);
    }
}
