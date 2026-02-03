package com.valkryst.VDelimitedData;

public class TestData {
	public static String[] getColumnNamesAsArray() {
		return new String[] { "ID", "Name", "Address" };
	}

	public static String getColumnNamesAsDelimitedString() {
		final var columnNames = getColumnNamesAsArray();
		final var stringBuilder = new StringBuilder();

		stringBuilder.appendCodePoint(FieldSeparator.UNIT.getCodePoint());
		for (int i = 0 ; i < columnNames.length ; i++) {
			stringBuilder.append(columnNames[i]);

			if (i != columnNames.length - 1) {
				stringBuilder.appendCodePoint(FieldSeparator.UNIT.getCodePoint());
			}
		}
		stringBuilder.appendCodePoint(FieldSeparator.RECORD.getCodePoint());

		return stringBuilder.toString();
	}
}
