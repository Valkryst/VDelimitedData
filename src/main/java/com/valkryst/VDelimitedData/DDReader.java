package com.valkryst.VDelimitedData;

import lombok.NonNull;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class DDReader implements AutoCloseable {
    private final InputStreamReader reader;

    public DDReader(final @NonNull InputStream inputStream) throws IOException {
        reader = new InputStreamReader(inputStream, StandardCharsets.UTF_16);
    }

    public List<Object> nextRecord() throws IOException {
        final var record = new ArrayList<>();
        var group = new ArrayList<>();
        boolean readingGroup = false;
        final var stringBuilder = new StringBuilder();

        while (true) {
            final int character = reader.read();

            if (FieldSeparator.UNIT.equals(character)) {
                if (readingGroup) {
                    group.add(stringBuilder.toString());
                } else {
                    record.add(stringBuilder.toString());
                }

                stringBuilder.delete(0, stringBuilder.length());

                continue;
            }

            if (FieldSeparator.GROUP.equals(character)) {
                if (readingGroup) {
                    group.add(stringBuilder.toString());
                    record.add(group.toArray(new Object[0]));
                    group.clear();
                } else {
                    record.add(stringBuilder.toString());
                }

                stringBuilder.delete(0, stringBuilder.length());

                readingGroup = !readingGroup;

                continue;
            }

            if (FieldSeparator.RECORD.equals(character) || FieldSeparator.FILE.equals(character)) {
				record.add(stringBuilder.toString());
                break;
            }

            if (character == -1) {
                break;
            }

            stringBuilder.appendCodePoint(character);
        }

        return record;
    }

    @Override
    public void close() throws IOException {
        reader.close();
    }
}
