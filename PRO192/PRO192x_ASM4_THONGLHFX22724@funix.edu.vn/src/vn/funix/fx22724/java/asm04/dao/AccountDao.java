package vn.funix.fx22724.java.asm04.dao;

import vn.funix.fx22724.java.asm04.model.Account;
import vn.funix.fx22724.java.asm04.service.BinaryFileService;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class AccountDao {
    private static final String FILE_PATH = "store/accounts.dat";
    private static final int MAX_THREAD = 4;

    public static void save(List<Account> accounts) throws IOException {
        BinaryFileService.writeFile(FILE_PATH, accounts);
    }

    public static List<Account> list() {
        return BinaryFileService.readFile(FILE_PATH);
    }

    /**
     * Cập nhật tài khoản có cùng số tài khoản (thay bản cũ bằng bản mới), nếu chưa có thì thêm mới.
     * Việc so sánh từng phần tử được chia cho nhiều luồng xử lý song song.
     */
    public static void update(Account editAccount) {
        List<Account> accounts = list();
        ExecutorService executorService = Executors.newFixedThreadPool(MAX_THREAD);
        try {
            List<Future<Boolean>> matches = new ArrayList<>();
            for (Account account : accounts) {
                matches.add(executorService.submit(
                        () -> account.getAccountNumber().equals(editAccount.getAccountNumber())));
            }

            List<Account> updatedAccounts = new ArrayList<>();
            boolean found = false;
            for (int i = 0; i < accounts.size(); i++) {
                if (matches.get(i).get()) {
                    updatedAccounts.add(editAccount);
                    found = true;
                } else {
                    updatedAccounts.add(accounts.get(i));
                }
            }
            if (!found) {
                updatedAccounts.add(editAccount);
            }
            save(updatedAccounts);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Cập nhật tài khoản bị gián đoạn: " + e.getMessage());
        } catch (ExecutionException e) {
            System.out.println("Lỗi khi cập nhật tài khoản: " + e.getCause());
        } catch (IOException e) {
            System.out.println("Không thể lưu tài khoản: " + e.getMessage());
        } finally {
            executorService.shutdown();
        }
    }
}
