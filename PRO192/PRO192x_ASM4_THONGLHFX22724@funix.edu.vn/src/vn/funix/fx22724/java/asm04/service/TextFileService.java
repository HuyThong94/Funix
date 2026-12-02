package vn.funix.fx22724.java.asm04.service;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class TextFileService {
    private static final String COMMA_DELIMITER = ",";

    /**
     * Đọc file text (UTF-8), mỗi dòng tách theo dấu phẩy thành một danh sách giá trị đã trim.
     * Dòng trống được bỏ qua. File không tồn tại thì báo lỗi và trả về danh sách rỗng.
     */
    public static List<List<String>> readFile(String fileName) {
        List<List<String>> list = new ArrayList<>();
        try (Scanner scanner = new Scanner(new File(fileName), StandardCharsets.UTF_8)) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                if (line.trim().isEmpty()) {
                    continue;
                }
                List<String> values = new ArrayList<>();
                for (String value : line.split(COMMA_DELIMITER)) {
                    values.add(value.trim());
                }
                list.add(values);
            }
        } catch (FileNotFoundException e) {
            System.out.println("Tệp không tồn tại: " + fileName);
        } catch (IOException e) {
            System.out.println("Không đọc được tệp " + fileName + ": " + e.getMessage());
        }
        return list;
    }
}
