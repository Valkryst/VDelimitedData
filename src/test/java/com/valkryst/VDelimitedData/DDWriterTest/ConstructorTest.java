package com.valkryst.VDelimitedData.DDWriterTest;

import com.google.common.jimfs.Configuration;
import com.google.common.jimfs.Jimfs;
import com.valkryst.VDelimitedData.DDWriter;
import com.valkryst.VDelimitedData.FieldSeparator;
import com.valkryst.VDelimitedData.TestData;
import org.junit.jupiter.api.*;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileSystem;
import java.nio.file.Files;
import java.nio.file.Path;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class ConstructorTest {
	private FileSystem fileSystem = Jimfs.newFileSystem(Configuration.windows());
	private Path filePath = fileSystem.getPath("test.dd");

	@AfterAll
	public void teardown() throws IOException {
		fileSystem.close();
	}

	@AfterEach
	private void cleanup() throws IOException {
		Files.deleteIfExists(filePath);
	}

	@Test
	public void failsIfOutputStreamIsNull() {
		Assertions.assertThrows(NullPointerException.class, () -> {
			new DDWriter(null, TestData.getColumnNamesAsArray());
		});
	}

	@Test
	public void failsIfColumnNamesIsNull() {
		Assertions.assertThrows(NullPointerException.class, () -> {
			new DDWriter(Files.newOutputStream(filePath), null);
		});
	}

	@Test
	public void failsIfNoColumnNamesAreGiven() {
		Assertions.assertThrows(IllegalArgumentException.class, () -> {
			new DDWriter(Files.newOutputStream(filePath), new String[0]);
		});
	}

	@Test
	public void succeedsIfAllParametersAreValid() throws IOException {
		final var writer = new DDWriter(Files.newOutputStream(filePath), TestData.getColumnNamesAsArray());
		writer.close();
	}

	@Test
	public void producesValidFileIfItSucceeds() throws IOException {
		final var writer = new DDWriter(Files.newOutputStream(filePath), TestData.getColumnNamesAsArray());
		writer.close();

		final var sb = new StringBuilder();
		sb.append(TestData.getColumnNamesAsDelimitedString());
		sb.appendCodePoint(FieldSeparator.FILE.getCodePoint());

		final var expected = sb.toString();
		final var actual = Files.readAllLines(filePath, StandardCharsets.UTF_16).get(0);
		Assertions.assertEquals(expected, actual);
	}
}
