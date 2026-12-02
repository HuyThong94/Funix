package vn.funix.fx22724.java.asm04.service;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class BinaryFileService {

    /**
     * Đọc toàn bộ object trong file nhị phân.
     * File chưa tồn tại hoặc rỗng nghĩa là chưa có dữ liệu, trả về danh sách rỗng.
     */
    @SuppressWarnings("unchecked")
    public static <T> List<T> readFile(String fileName) {
        List<T> objects = new ArrayList<>();
        File file = new File(fileName);
        if (!file.exists() || file.length() == 0) {
            return objects;
        }
        try (ObjectInputStream in = new ObjectInputStream(new BufferedInputStream(new FileInputStream(file)))) {
            while (true) {
                try {
                    objects.add((T) in.readObject());
                } catch (EOFException e) {
                    break;
                }
            }
        } catch (EOFException e) {
            return new ArrayList<>();
        } catch (IOException e) {
            System.out.println("Không đọc được tệp " + fileName + ": " + e.getMessage());
        } catch (ClassNotFoundException e) {
            System.out.println("Dữ liệu trong tệp " + fileName + " không đúng định dạng: " + e.getMessage());
        }
        return objects;
    }

    public static <T> void writeFile(String fileName, List<T> objects) throws IOException {
        File file = new File(fileName);
        File parent = file.getAbsoluteFile().getParentFile();
        if (parent != null && !parent.exists() && !parent.mkdirs()) {
            throw new IOException("Không tạo được thư mục " + parent);
        }
        try (ObjectOutputStream out = new ObjectOutputStream(new BufferedOutputStream(new FileOutputStream(file)))) {
            for (T object : objects) {
                out.writeObject(object);
            }
        }
    }
}
