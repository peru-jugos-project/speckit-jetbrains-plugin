package com.speckit.jetbrains;

import com.intellij.psi.PsiFile;

/** Covers FR-001 and FR-005: a document belongs to the feature folder that contains it. */
public class FeatureLocatorTest extends NavigationTestCase {

    public void testFindsSpecFromFeatureDocument() {
        loadScenario("featureLocator");
        PsiFile spec = FeatureLocator.findSpec(open("specs/001-demo/plan.md"));
        assertNotNull(spec);
        assertEquals("specs/001-demo/spec.md", relativePath(spec));
    }

    public void testFindsSpecFromNestedFolder() {
        loadScenario("featureLocator");
        PsiFile spec = FeatureLocator.findSpec(open("specs/001-demo/checklists/requirements.md"));
        assertNotNull(spec);
        assertEquals("specs/001-demo/spec.md", relativePath(spec));
    }

    public void testFindsSpecWhenSpecsFolderIsNotAtTheRoot() {
        loadScenario("featureLocator");
        PsiFile spec = FeatureLocator.findSpec(open("module-a/specs/002-mod/tasks.md"));
        assertNotNull(spec);
        assertEquals("module-a/specs/002-mod/spec.md", relativePath(spec));
    }

    public void testFindsSpecFromTheSpecItself() {
        loadScenario("featureLocator");
        PsiFile spec = open("specs/001-demo/spec.md");
        assertEquals(spec.getVirtualFile(), FeatureLocator.findSpec(spec).getVirtualFile());
    }

    public void testNoSpecWhenFeatureHasNone() {
        loadScenario("featureLocator");
        assertNull(FeatureLocator.findSpec(open("specs/003-nospec/plan.md")));
    }

    public void testNoSpecOutsideAFeatureFolder() {
        loadScenario("featureLocator");
        assertNull(FeatureLocator.findSpec(open("docs/notes.md")));
    }

    private String relativePath(PsiFile file) {
        String path = file.getVirtualFile().getPath();
        int module = path.indexOf("module-a/");
        return module >= 0 ? path.substring(module) : path.substring(path.indexOf("specs/"));
    }
}
