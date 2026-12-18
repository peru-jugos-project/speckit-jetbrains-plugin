package com.speckit.jetbrains;

import java.util.regex.Pattern;

/**
 * A family of Spec Kit identifiers that the plugin makes navigable, such as functional
 * requirements.
 *
 * @param definingFileName file holding the definitions, relative to the feature folder
 *                         ({@code spec.md}, {@code tasks.md}, ...)
 * @param mention          pattern of a mention; case-sensitive, word-bounded, and with a prefix no
 *                         other registered kind uses
 * @param definition       pattern of a defining line; matches a single line, and group 1 captures
 *                         the ID exactly as mentions write it
 */
record IdentifierKind(String definingFileName, Pattern mention, Pattern definition) {
}
