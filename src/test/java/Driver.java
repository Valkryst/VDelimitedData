import com.github.javafaker.Faker;
import com.google.common.jimfs.Configuration;
import com.google.common.jimfs.Jimfs;
import com.valkryst.VDelimitedData.DDReader;
import com.valkryst.VDelimitedData.DDWriter;

import java.io.*;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class Driver {
    private final static boolean WRITE_TO_DISK = false;
    private final static boolean PRINT_DATA = false;
    private final static int TOTAL_RECORDS = 1_000_000;

    public static void main(final String[] args) throws IOException {
        final var fileSystem = WRITE_TO_DISK ? FileSystems.getDefault() : Jimfs.newFileSystem(Configuration.windows());
        final var filePath = fileSystem.getPath("data.dd");

        final var driver = new Driver();
        driver.writeToFile(filePath);
        driver.readFromFile(filePath);

        Files.delete(filePath);

        if (!WRITE_TO_DISK) {
            fileSystem.close();
        }
    }

    public void writeToFile(final Path filePath) {
        final var writeUnitTimes = new ArrayList<Integer>();
        final var writeGroupTimes = new ArrayList<Integer>();

        final var columnNames = new String[]{"ID", "Name", "Friend Names"};

        try (
            final var fileOutputStream = Files.newOutputStream(filePath);
            final var writer = new DDWriter(fileOutputStream, columnNames);
        ) {
            final var faker = new Faker();

            for (int i = 0 ; i < TOTAL_RECORDS ; i++) {
                final var id = String.valueOf(i);
                final var name = faker.name().fullName();
                final var friendNames = new String[]{
                        faker.name().fullName(),
                        faker.name().fullName(),
                        faker.name().fullName()
                };

                long before = System.nanoTime();
                writer.writeUnit(id);
                writeUnitTimes.add((int) (System.nanoTime() - before));

                before = System.nanoTime();
                writer.writeUnit(name);
                writeUnitTimes.add((int) (System.nanoTime() - before));

                before = System.nanoTime();
                writer.writeGroup(friendNames);
                writeGroupTimes.add((int) (System.nanoTime() - before));
            }
        } catch (final IOException e) {
            e.printStackTrace();
        }

        System.out.println("Write Unit");
        printStats(writeUnitTimes);

        System.out.println("Write Group");
        printStats(writeGroupTimes);
    }

    public void readFromFile(final Path filePath) {
        final var readRecordTimes = new ArrayList<Integer>();

        try (
            final var fileInputStream = Files.newInputStream(filePath);
            final var reader = new DDReader(fileInputStream);
        ) {
            long startTime = System.nanoTime();
            List<Object> data;
            while ((data = reader.nextRecord()).size() > 0) {
                readRecordTimes.add((int) (System.nanoTime() - startTime));

                if (PRINT_DATA) {
                    data.forEach(System.out::println);
                    System.out.println();
                }

                startTime = System.nanoTime();
            }
        } catch (final IOException e) {
            e.printStackTrace();
        }

        System.out.println("Read Record");
        printStats(readRecordTimes);
    }

    private void printStats(final List<Integer> data) {
        final var stats = data.stream().mapToInt(Integer::intValue).summaryStatistics();
        System.out.println("\tCount:\t" + stats.getCount());
        System.out.printf("\tAvg:\t%fms\n", (stats.getAverage() / 1_000_000f));
    }
}
