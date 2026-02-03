package com.valkryst.VDelimitedData;

import lombok.Getter;

/**
 * A representation of the C0 field separators.
 *
 * <strong>Sources</strong>
 * <ul>
 *     <li>https://ronaldduncan.wordpress.com/category/software/file-formats/</li>
 *     <li>https://en.wikipedia.org/wiki/Delimiter#ASCII_delimited_text</li>
 *     <li>https://en.wikipedia.org/wiki/C0_and_C1_control_codes#Field_separators</li>
 * </ul>
 */
public enum FieldSeparator {
    FILE(28),
    GROUP(29),
    RECORD(30),
    UNIT(31);

    /** The UTF-16 code point of the separator. */
    @Getter private final int codePoint;

    /**
     * Constructs a new FieldSeparator.
     *
     * @param codePoint
     *          The UTF-16 code point of the separator.
     */
    FieldSeparator(final int codePoint) {
        this.codePoint = codePoint;
    }

    /**
     * Whether the given code point is equal to the code point of this
     * separator.
     *
     * @param codePoint
     *          The given UTF-16 code point.
     *
     * @return
     *          Whether the code points are equal.
     */
    public boolean equals(final int codePoint) {
        return this.codePoint == codePoint;
    }

    public String getCodePointAsString() {
        return Character.toString(codePoint);
    }
}
