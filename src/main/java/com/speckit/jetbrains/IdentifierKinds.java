package com.speckit.jetbrains;

import java.util.List;
import java.util.regex.Pattern;

/** The identifier kinds the plugin recognizes: navigation reads them only from {@link #all()}. */
final class IdentifierKinds {

    /**
     * Functional requirements. A mention is an ID such as {@code FR-001}; a definition is a line
     * of {@code spec.md} that starts a list item with the bold ID, as Spec Kit generates it
     * ({@code - **FR-001**: System MUST ...}).
     */
    static final IdentifierKind REQUIREMENT = new IdentifierKind(
            "spec.md",
            Pattern.compile("\\bFR-\\d+\\b"),
            Pattern.compile("^\\s*[-*+]\\s+\\*\\*(FR-\\d+)\\*\\*"));

    private IdentifierKinds() {
    }

    static List<IdentifierKind> all() {
        return List.of(REQUIREMENT);
    }
}
