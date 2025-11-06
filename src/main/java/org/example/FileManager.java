package org.example;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class FileManager {

    public void writeDataToFile(String filename, String data) throws ExceptionFileOperation {
        System.out.println("\nЗаписываем Ваши данные в файл " + filename);
        Path path = Paths.get(filename);

        try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            writer.write(data);
            System.out.println("\nМои поздравления! Данные успешно записаны.");
        } catch (IOException e) {
            throw new ExceptionFileOperation("\nОшибка при записи в файл " + filename, e);
        }
    }

    public String readDataFromFile(String filename) throws ExceptionFileOperation {
        System.out.println("\nЧитаем Ваши данные из файла " + filename);
        Path path = Paths.get(filename);

        try {
            String content = Files.readString(path, StandardCharsets.UTF_8);
            System.out.println("\nМои поздравления! Данные успешно прочитаны.");
            return content;
        } catch (IOException e) {
            throw new ExceptionFileOperation("\nОшибка при чтении файла " + filename, e);
        }
    }
}