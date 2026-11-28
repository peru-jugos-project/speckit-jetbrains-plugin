package com.speckit.jetbrains;

import java.util.regex.Pattern;

/** The textual patterns the plugin recognizes in Spec Kit artifacts. */
final class RequirementIds {

    /** A functional requirement ID such as {@code FR-001}; case-sensitive and word-bounded. */
    static final Pattern MENTION = Pattern.compile("\\bFR-\\d+\\b");

    /**
     * A definition line in {@code spec.md}: a list item whose first token is the bold ID, as Spec
     * Kit generates it ({@code - **FR-001**: System MUST ...}). Group 1 is the ID.
     */
    static final Pattern DEFINITION = Pattern.compile("^\\s*[-*+]\\s+\\*\\*(FR-\\d+)\\*\\*");

    static final String SPEC_FILE_NAME = "spec.md";

    private RequirementIds() {
    }
}
