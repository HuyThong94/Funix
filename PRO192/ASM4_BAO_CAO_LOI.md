# Báo cáo kiểm tra lỗi Assignment 4 (PRO192x)

- **Thư mục kiểm tra:** [PRO192x_ASM4_THONGLHFX22724@funix.edu.vn](file:///d:/Work%20Space/workspace/Funix/PRO192/PRO192x_ASM4_THONGLHFX22724@funix.edu.vn)
- **Ngày kiểm tra:** 02/12/2026
- **Kết quả biên dịch (`javac -encoding UTF-8 -Xlint:all`):** Thành công (**0 lỗi, 0 cảnh báo**)
- **Kết quả Unit Test ([Asm4Test.java](file:///d:/Work%20Space/workspace/Funix/PRO192/PRO192x_ASM4_THONGLHFX22724@funix.edu.vn/src/vn/funix/fx22724/java/asm04/Asm4Test.java)):** **29/29 test pass**
- **Dữ liệu mẫu ([customers.dat](file:///d:/Work%20Space/workspace/Funix/PRO192/PRO192x_ASM4_THONGLHFX22724@funix.edu.vn/store/customers.dat)):** Đọc thành công 3 khách hàng hợp lệ

---

## Bảng tổng hợp các vấn đề phát hiện

| # | Mức độ | Hạng mục | File liên quan | Tóm tắt vấn đề |
|---|--------|----------|----------------|----------------|
| 1 | Cao | Cấu hình IDE | [PRO192x_ASM_FX22724.iml](file:///d:/Work%20Space/workspace/Funix/PRO192/PRO192x_ASM4_THONGLHFX22724@funix.edu.vn/PRO192x_ASM_FX22724.iml#L11-L24) | Trỏ tới JUnit `5.8.1` / Platform `1.8.1` chưa có sẵn trong `~/.m2/repository` trên máy. |
| 2 | Cao (Tiêu chí chấm) | Xử lý ngoại lệ | [User.java](file:///d:/Work%20Space/workspace/Funix/PRO192/PRO192x_ASM4_THONGLHFX22724@funix.edu.vn/src/vn/funix/fx22724/java/asm04/model/User.java#L14-L17), [Asm4.java](file:///d:/Work%20Space/workspace/Funix/PRO192/PRO192x_ASM4_THONGLHFX22724@funix.edu.vn/src/vn/funix/fx22724/java/asm04/Asm4.java#L98-L101), [DigitalBank.java](file:///d:/Work%20Space/workspace/Funix/PRO192/PRO192x_ASM4_THONGLHFX22724@funix.edu.vn/src/vn/funix/fx22724/java/asm04/model/DigitalBank.java#L43-L45) | `CustomerIdNotValidException` không được ném/bắt trong luồng chính; constructor `User` bỏ qua kiểm tra CCCD. |
| 3 | Trung bình | Logic nghiệp vụ | [SavingsAccount.java](file:///d:/Work%20Space/workspace/Funix/PRO192/PRO192x_ASM4_THONGLHFX22724@funix.edu.vn/src/vn/funix/fx22724/java/asm04/model/SavingsAccount.java#L56-L65) | `transfer()` không tự chặn `receiveAccount == null` hoặc chuyển trùng số tài khoản gửi khi gọi trực tiếp bằng code. |
| 4 | Trung bình | Luồng nhập & lưu giao dịch | [Customer.java](file:///d:/Work%20Space/workspace/Funix/PRO192/PRO192x_ASM4_THONGLHFX22724@funix.edu.vn/src/vn/funix/fx22724/java/asm04/model/Customer.java#L170-L172), [DigitalBank.java](file:///d:/Work%20Space/workspace/Funix/PRO192/PRO192x_ASM4_THONGLHFX22724@funix.edu.vn/src/vn/funix/fx22724/java/asm04/model/DigitalBank.java#L74-L76) | Hỏi xác nhận `(Y/N)` trước khi kiểm tra `isAccepted(amount)`; tạo giao dịch `DEPOSIT` kể cả khi lưu tài khoản lỗi. |
| 5 | Thấp | Đồng bộ dữ liệu & I/O | [Account.java](file:///d:/Work%20Space/workspace/Funix/PRO192/PRO192x_ASM4_THONGLHFX22724@funix.edu.vn/src/vn/funix/fx22724/java/asm04/model/Account.java#L155-L158), [Bank.java](file:///d:/Work%20Space/workspace/Funix/PRO192/PRO192x_ASM4_THONGLHFX22724@funix.edu.vn/src/vn/funix/fx22724/java/asm04/model/Bank.java#L35), [TextFileService.java](file:///d:/Work%20Space/workspace/Funix/PRO192/PRO192x_ASM4_THONGLHFX22724@funix.edu.vn/src/vn/funix/fx22724/java/asm04/service/TextFileService.java#L15-L23) | Lệch định dạng ngày giờ giữa biên lai và lịch sử; `Bank.setCustomers()` rỗng; đọc file `.txt` thiếu UTF-8 và lọc dòng trống. |
| 6 | Lưu ý nộp bài | Đóng gói `.zip` | [PRO192x_ASM4_THONGLHFX22724@funix.edu.vn.zip](file:///d:/Work%20Space/workspace/Funix/PRO192/PRO192x_ASM4_THONGLHFX22724@funix.edu.vn.zip) | Bản `.zip` bên ngoài là bản cũ (`24/04/2025`), chưa cập nhật code mới nhất. |

---

## Chi tiết từng lỗi và hướng khắc phục

### 1. Lỗi cấu hình thư viện JUnit trong IntelliJ
- **Vị trí:** [PRO192x_ASM_FX22724.iml](file:///d:/Work%20Space/workspace/Funix/PRO192/PRO192x_ASM4_THONGLHFX22724@funix.edu.vn/PRO192x_ASM_FX22724.iml#L11-L24)
- **Nguyên nhân:** File `.iml` khai báo các jar `junit-jupiter-*:5.8.1` và `junit-platform-*:1.8.1` trong `$MAVEN_REPOSITORY$`. Trên máy hiện tại không có phiên bản `5.8.1` / `1.8.1` (chỉ có `5.8.2`, `5.10.2`, `5.11.4`, `5.12.2`...), nên IntelliJ sẽ báo lỗi thiếu `org.junit.jupiter.api.*` trong `Asm4Test.java` nếu chưa tải lại thư viện.
- **Cách sửa:** Đổi phiên bản trong `.iml` sang bản đã có sẵn trong `~/.m2/repository` (ví dụ `5.10.2` / `1.10.2` hoặc `5.8.2` / `1.8.2`), hoặc bấm *Resolve* trong Project Structure của IntelliJ.

---

### 2. Ngoại lệ `CustomerIdNotValidException` chưa dùng trong luồng chính
- **Vị trí:**
  - [User.java](file:///d:/Work%20Space/workspace/Funix/PRO192/PRO192x_ASM4_THONGLHFX22724@funix.edu.vn/src/vn/funix/fx22724/java/asm04/model/User.java#L14-L17)
  - [Asm4.java](file:///d:/Work%20Space/workspace/Funix/PRO192/PRO192x_ASM4_THONGLHFX22724@funix.edu.vn/src/vn/funix/fx22724/java/asm04/Asm4.java#L98-L101)
  - [DigitalBank.java](file:///d:/Work%20Space/workspace/Funix/PRO192/PRO192x_ASM4_THONGLHFX22724@funix.edu.vn/src/vn/funix/fx22724/java/asm04/model/DigitalBank.java#L43-L45)
- **Nguyên nhân:**
  1. Constructor `User(String name, String customerId)` gán trực tiếp `this.customerId = customerId;` thay vì gọi `setCustomerId(customerId)`, nên `new Customer("Ten", "abc")` vẫn khởi tạo thành công mà không ném `CustomerIdNotValidException`.
  2. Trong `Asm4.inputExistingCustomerId()` và `DigitalBank.addCustomers()`, code đang dùng `if (!CommonValid.isValidCustomerId(...))` thay vì bắt `CustomerIdNotValidException`. Hiện tại class ngoại lệ này chỉ được gọi trong `Asm4Test`, rất dễ bị trừ điểm tiêu chí Custom Exception của ASM4.
- **Cách sửa:**
  - Gọi `setCustomerId(customerId)` trong constructor `User(String name, String customerId)` (hoặc gọi `CommonValid.validateCustomerId(customerId)` khi nhập/tạo khách hàng) và dùng `try-catch (CustomerIdNotValidException e)` tại `Asm4.inputExistingCustomerId()` cũng như `DigitalBank.addCustomers()`.

---

### 3. Lỗi logic trong `SavingsAccount.transfer()` khi gọi trực tiếp bằng code
- **Vị trí:** [SavingsAccount.java](file:///d:/Work%20Space/workspace/Funix/PRO192/PRO192x_ASM4_THONGLHFX22724@funix.edu.vn/src/vn/funix/fx22724/java/asm04/model/SavingsAccount.java#L56-L65)
- **Nguyên nhân:**
  ```java
  setBalance(getBalance() - amount);
  receiveAccount.setBalance(receiveAccount.getBalance() + amount);
  AccountDao.update(receiveAccount);
  AccountDao.update(this);
  ```
  - Nếu `receiveAccount == null`, tài khoản gửi bị trừ tiền trước khi phát sinh `NullPointerException`.
  - Nếu gọi `transfer()` trực tiếp (ví dụ qua test chấm tự động) với `receiveAccount` có cùng `accountNumber` với `this`, lệnh `AccountDao.update(this)` chạy sau sẽ ghi đè số dư đã trừ lên file `accounts.dat`, làm mất số tiền vừa cộng cho `receiveAccount`.
- **Cách sửa:** Kiểm tra ở đầu hàm `transfer()`:
  ```java
  if (receiveAccount == null || getAccountNumber() == null
          || getAccountNumber().equals(receiveAccount.getAccountNumber())) {
      System.out.println("Tài khoản nhận không hợp lệ!");
      return false;
  }
  ```

---

### 4. Luồng nhập số tiền chuyển/rút & ghi giao dịch mở tài khoản
- **Vị trí:**
  - [Customer.java](file:///d:/Work%20Space/workspace/Funix/PRO192/PRO192x_ASM4_THONGLHFX22724@funix.edu.vn/src/vn/funix/fx22724/java/asm04/model/Customer.java#L170-L172) và [Customer.java](file:///d:/Work%20Space/workspace/Funix/PRO192/PRO192x_ASM4_THONGLHFX22724@funix.edu.vn/src/vn/funix/fx22724/java/asm04/model/Customer.java#L223-L232)
  - [DigitalBank.java](file:///d:/Work%20Space/workspace/Funix/PRO192/PRO192x_ASM4_THONGLHFX22724@funix.edu.vn/src/vn/funix/fx22724/java/asm04/model/DigitalBank.java#L74-L76)
- **Nguyên nhân:**
  1. `Customer.inputAmount()` chỉ kiểm tra chuỗi số dương, chưa kiểm tra điều kiện rút/chuyển `isAccepted(amount)` (>= 50.000đ, bội số 10.000đ, hạn mức tài khoản thường 5.000.000đ, số dư còn lại >= 50.000đ). Vì vậy ở chức năng chuyển tiền, người dùng nhập số tiền vượt quá số dư vẫn bị hỏi `Xác nhận thực hiện chuyển ... (Y/N)`, chọn `Y` xong mới báo thất bại và thoát thẳng về menu chính thay vì cho nhập lại số tiền.
  2. Trong `DigitalBank.addSavingAccount()`, lệnh `account.createTransaction(..., "DEPOSIT")` luôn chạy kể cả khi `customer.addAccount(account)` trước đó gặp `IOException` hoặc bị trùng số tài khoản.
- **Cách sửa:**
  - Kiểm tra `SavingsAccount.fromAccount(accountSend).isAccepted(amount)` ngay trong vòng lặp nhập số tiền rút/chuyển để cho người dùng nhập lại khi sai hạn mức/số dư.
  - Cho `Customer.addAccount(Account)` trả về `boolean` (hoặc tạo giao dịch `DEPOSIT` bên trong `addAccount` sau khi `AccountDao.save(...)` thành công).

---

### 5. Lệch định dạng ngày giờ, hàm bỏ trống và đọc file text
- **Định dạng ngày giờ không thống nhất:**
  - [Account.java](file:///d:/Work%20Space/workspace/Funix/PRO192/PRO192x_ASM4_THONGLHFX22724@funix.edu.vn/src/vn/funix/fx22724/java/asm04/model/Account.java#L155-L158): `getDateTime()` trả về `dd/MM/yyyy HH:mm:ss` (dùng trên biên lai `SavingsAccount.log()`).
  - [SavingsAccount.java](file:///d:/Work%20Space/workspace/Funix/PRO192/PRO192x_ASM4_THONGLHFX22724@funix.edu.vn/src/vn/funix/fx22724/java/asm04/model/SavingsAccount.java#L37-L39) & [DigitalBank.java](file:///d:/Work%20Space/workspace/Funix/PRO192/PRO192x_ASM4_THONGLHFX22724@funix.edu.vn/src/vn/funix/fx22724/java/asm04/model/DigitalBank.java#L75): lưu vào `Transaction` theo định dạng `yyyy/MM/dd HH:mm:ss` (giúp sort chuỗi đúng thứ tự thời gian ở `Account.getTransactions()`).
  - Ngoài ra `log()` gọi lại `getDateTime()` thay vì dùng cùng mốc thời gian vừa ghi vào `Transaction`, có thể lệch 1 giây. Nên thống nhất dùng chung một định dạng `yyyy/MM/dd HH:mm:ss` (hoặc truyền timestamp vào biên lai).
- **Setter rỗng trong `Bank`:**
  - [Bank.java](file:///d:/Work%20Space/workspace/Funix/PRO192/PRO192x_ASM4_THONGLHFX22724@funix.edu.vn/src/vn/funix/fx22724/java/asm04/model/Bank.java#L35): `public void setCustomers(List<Customer> customers) {}` chưa gán `this.customers = customers;`.
- **Đọc file văn bản chưa chặt chẽ:**
  - [TextFileService.java](file:///d:/Work%20Space/workspace/Funix/PRO192/PRO192x_ASM4_THONGLHFX22724@funix.edu.vn/src/vn/funix/fx22724/java/asm04/service/TextFileService.java#L15-L23): Nên truyền `StandardCharsets.UTF_8` vào `new Scanner(new File(fileName), StandardCharsets.UTF_8)`, bỏ qua dòng trống (`if (customerText.trim().isEmpty()) continue;`), và xóa dòng thừa `scanner.useDelimiter(COMMA_DELIMITER);` (vì bên dưới đang đọc theo `nextLine()` rồi `split`).
  - [DigitalBank.java](file:///d:/Work%20Space/workspace/Funix/PRO192/PRO192x_ASM4_THONGLHFX22724@funix.edu.vn/src/vn/funix/fx22724/java/asm04/model/DigitalBank.java#L43-L51): Nên kiểm tra thêm tên khách hàng không rỗng (`!customer.getName().isEmpty()`) phòng trường hợp dòng dữ liệu có dạng `"042094005195,   "`.
  - [Customer.java](file:///d:/Work%20Space/workspace/Funix/PRO192/PRO192x_ASM4_THONGLHFX22724@funix.edu.vn/src/vn/funix/fx22724/java/asm04/model/Customer.java#L120-L133): Trong `displayTransactionInformation()`, nếu khách hàng chưa có tài khoản nào (`accountList.isEmpty()`), nên in thông báo rõ ràng thay vì chỉ in mỗi dòng tiêu đề khách hàng.

---

### 6. Lưu ý về file nén `.zip`
- File [PRO192x_ASM4_THONGLHFX22724@funix.edu.vn.zip](file:///d:/Work%20Space/workspace/Funix/PRO192/PRO192x_ASM4_THONGLHFX22724@funix.edu.vn.zip) hiện có thời gian sửa đổi là `24/04/2025`, trong khi mã nguồn trong thư mục [PRO192x_ASM4_THONGLHFX22724@funix.edu.vn](file:///d:/Work%20Space/workspace/Funix/PRO192/PRO192x_ASM4_THONGLHFX22724@funix.edu.vn) đã được cập nhật mới hơn. Trước khi nộp bài, cần nén lại thư mục mới (và loại bỏ thư mục `out/` nếu quy định nộp bài yêu cầu chỉ nộp mã nguồn).
