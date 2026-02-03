package com.valkryst.VDelimitedData;

import lombok.NonNull;

import java.io.*;
import java.nio.charset.StandardCharsets;

public class DDWriter implements AutoCloseable, Flushable {
    private final OutputStreamWriter writer;
    private final StringBuilder stringBuilder = new StringBuilder();

    private final int totalColumns;
    private int unitsWrittenToCurrentRecord;

    public DDWriter(final @NonNull OutputStream outputStream, final @NonNull String[] columnNames) throws IOException {
    	if (columnNames.length == 0) {
    		throw new IllegalArgumentException("At least one column name must be specified.");
		}

        writer = new OutputStreamWriter(outputStream, StandardCharsets.UTF_16);
        totalColumns = columnNames.length;

        for (final String name : columnNames) {
            writeUnit(name);
        }
    }

    public DDWriter writeUnit(final String unit) {
		stringBuilder.appendCodePoint(FieldSeparator.UNIT.getCodePoint());
        stringBuilder.append(unit);

		if ((++unitsWrittenToCurrentRecord) == totalColumns) {
			stringBuilder.appendCodePoint(FieldSeparator.RECORD.getCodePoint());
			unitsWrittenToCurrentRecord = 0;
		}
        return this;
    }

    public DDWriter writeGroup(final String... units) {
		stringBuilder.appendCodePoint(FieldSeparator.GROUP.getCodePoint());
        for (final String unit : units) {
            writeUnit(unit);
        }
		stringBuilder.appendCodePoint(FieldSeparator.GROUP.getCodePoint());

        if ((++unitsWrittenToCurrentRecord) == totalColumns) {
			stringBuilder.appendCodePoint(FieldSeparator.RECORD.getCodePoint());
        	unitsWrittenToCurrentRecord = 0;
		}
        return this;
    }

    @Override
    public void close() throws IOException {
    	if (unitsWrittenToCurrentRecord != 0) {
    		final var totalMissingUnits = (totalColumns - unitsWrittenToCurrentRecord);
			throw new IllegalStateException("The last record is missing " + totalMissingUnits + " units.");
		}

		stringBuilder.appendCodePoint(FieldSeparator.FILE.getCodePoint());
        writer.append(stringBuilder.toString());
        stringBuilder.delete(0, stringBuilder.length());

        writer.flush();
        writer.close();
    }

    @Override
    public void flush() throws IOException {
        writer.flush();
    }
}
