package com.speckit.jetbrains;

import junit.framework.TestCase;
import org.w3c.dom.Document;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilderFactory;
import java.io.File;
import java.util.HashSet;
import java.util.Set;

/** Covers constitution Principle IV: the plugin depends only on the platform and the Markdown plugin. */
public class PluginDescriptorTest extends TestCase {

    public void testDeclaresOnlyPlatformAndMarkdownDependencies() throws Exception {
        Document descriptor = DocumentBuilderFactory.newInstance().newDocumentBuilder()
                .parse(new File("src/main/resources/META-INF/plugin.xml"));
        NodeList depends = descriptor.getElementsByTagName("depends");
        Set<String> ids = new HashSet<>();
        for (int i = 0; i < depends.getLength(); i++) {
            ids.add(depends.item(i).getTextContent().trim());
        }
        assertEquals(Set.of("com.intellij.modules.platform", "org.intellij.plugins.markdown"), ids);
    }
}
