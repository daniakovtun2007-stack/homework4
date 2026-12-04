import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Scanner;

public class FileCopier {

    private static final int BUFFER_SIZE = 4096; // 4 КБ

    /**
     * Копирует один файл через буфер размером 4 КБ и возвращает число скопированных байт.
     */
    public long copyFile(File source, File target) throws IOException {
        if (source == null || target == null) {
            throw new IllegalArgumentException("Исходный или целевой файл не задан.");
        }
        if (!source.exists() || !source.isFile()) {
            throw new IOException("Файл не найден: " + source.getPath());
        }
        if (!source.canRead()) {
            throw new IOException("Файл недоступен для чтения: " + source.getPath());
        }

        byte[] buffer = new byte[BUFFER_SIZE];
        long totalBytesCopied = 0;

        try (FileInputStream in = new FileInputStream(source);
             FileOutputStream out = new FileOutputStream(target)) {

            int bytesRead;
            while ((bytesRead = in.read(buffer)) != -1) {
                out.write(buffer, 0, bytesRead);
                totalBytesCopied += bytesRead;
            }
        }

        return totalBytesCopied;
    }

    /**
     * Копирует из папки sourceDir все файлы с заданным расширением в targetDir.
     * Возвращает количество успешно скопированных файлов.
     */
    public int copyByExtension(File sourceDir, File targetDir, String extension) {
        if (sourceDir == null || !sourceDir.exists() || !sourceDir.isDirectory()) {
            System.out.println("Ошибка: исходная папка не существует или не является директорией: "
                    + (sourceDir != null ? sourceDir.getPath() : "null"));
            return 0;
        }

        if (!sourceDir.canRead()) {
            System.out.println("Ошибка: исходная папка недоступна для чтения: " + sourceDir.getPath());
            return 0;
        }

        if (!targetDir.exists() && !targetDir.mkdirs()) {
            System.out.println("Ошибка: не удалось создать папку назначения: " + targetDir.getPath());
            return 0;
        }

        String normalizedExt = extension.startsWith(".") ? extension : "." + extension;

        File[] files = sourceDir.listFiles();
        if (files == null) {
            System.out.println("Ошибка: не удалось прочитать содержимое папки " + sourceDir.getPath());
            return 0;
        }

        int copiedCount = 0;
        long totalBytesAllFiles = 0;

        for (File file : files) {
            if (!file.isFile() || !file.getName().endsWith(normalizedExt)) {
                continue;
            }

            if (!file.canRead()) {
                System.out.println("Предупреждение: файл недоступен для чтения и пропущен — " + file.getName());
                continue;
            }

            File targetFile = new File(targetDir, file.getName());
            long startTime = System.currentTimeMillis();

            try {
                long bytesCopied = copyFile(file, targetFile);
                long elapsedMs = System.currentTimeMillis() - startTime;

                copiedCount++;
                totalBytesAllFiles += bytesCopied;

                System.out.printf("%s — %,d байт — %d мс%n", file.getName(), bytesCopied, elapsedMs);
            } catch (IOException e) {
                System.out.println("Ошибка при копировании файла " + file.getName() + ": " + e.getMessage());
            }
        }

        System.out.printf("Скопировано файлов: %d, всего %,d байт%n", copiedCount, totalBytesAllFiles);
        return copiedCount;
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.print("Исходная папка: ");
        String sourcePath = scanner.nextLine().trim();

        System.out.print("Папка назначения: ");
        String targetPath = scanner.nextLine().trim();

        System.out.print("Расширение: ");
        String extension = scanner.nextLine().trim();

        if (sourcePath.isEmpty() || targetPath.isEmpty() || extension.isEmpty()) {
            System.out.println("Ошибка: путь к папке и расширение не должны быть пустыми.");
            return;
        }

        FileCopier copier = new FileCopier();
        copier.copyByExtension(new File(sourcePath), new File(targetPath), extension);
    }
}