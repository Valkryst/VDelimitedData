package com.valkryst.VDelimitedData.DDWriterTest;

import com.github.javafaker.Faker;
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
public class WriteUnitTest {
	private FileSystem fileSystem = Jimfs.newFileSystem(Configuration.windows());
	private Path filePath = fileSystem.getPath("test.dd");

	private Faker faker = new Faker();

	@AfterAll
	public void teardown() throws IOException {
		fileSystem.close();
	}

	@AfterEach
	private void cleanup() throws IOException {
		Files.deleteIfExists(filePath);
	}

	@Test
	public void succeedsIfUnitIsNull() throws IOException {
		final var writer = new DDWriter(Files.newOutputStream(filePath), TestData.getColumnNamesAsArray());
		writer.writeUnit(null).writeUnit(null).writeUnit(null);
		writer.close();
	}

	@Test
	public void succeedsIfUnitIsNotNull() throws IOException {
		final var writer = new DDWriter(Files.newOutputStream(filePath), TestData.getColumnNamesAsArray());
		writer.writeUnit(String.valueOf(faker.number().randomNumber()));
		writer.writeUnit(faker.name().fullName());
		writer.writeUnit(faker.address().fullAddress());
		writer.close();
	}

	@Test
	public void producesValidFileIfItSucceeds() throws IOException {
		final String id = String.valueOf(faker.number().randomNumber());
		final String name = faker.name().fullName();
		final String address = faker.address().fullAddress();

		final var writer = new DDWriter(Files.newOutputStream(filePath), TestData.getColumnNamesAsArray());
		writer.writeUnit(id).writeUnit(name).writeUnit(address);
		writer.writeUnit(null).writeUnit(null).writeUnit(null);
		writer.close();

		final var stringBuilder = new StringBuilder();
		stringBuilder.append(TestData.getColumnNamesAsDelimitedString());
		stringBuilder.appendCodePoint(FieldSeparator.UNIT.getCodePoint());
		stringBuilder.append(id);
		stringBuilder.appendCodePoint(FieldSeparator.UNIT.getCodePoint());
		stringBuilder.append(name);
		stringBuilder.appendCodePoint(FieldSeparator.UNIT.getCodePoint());
		stringBuilder.append(address);
		stringBuilder.appendCodePoint(FieldSeparator.RECORD.getCodePoint());
		stringBuilder.appendCodePoint(FieldSeparator.UNIT.getCodePoint());
		stringBuilder.append((String) null);
		stringBuilder.appendCodePoint(FieldSeparator.UNIT.getCodePoint());
		stringBuilder.append((String) null);
		stringBuilder.appendCodePoint(FieldSeparator.UNIT.getCodePoint());
		stringBuilder.append((String) null);
		stringBuilder.appendCodePoint(FieldSeparator.RECORD.getCodePoint());
		stringBuilder.appendCodePoint(FieldSeparator.FILE.getCodePoint());

		final var expected = stringBuilder.toString();
		final var actual = Files.readAllLines(filePath, StandardCharsets.UTF_16).get(0);
		Assertions.assertEquals(expected, actual);
	}
}
