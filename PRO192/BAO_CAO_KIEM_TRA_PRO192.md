# Báo cáo kiểm tra toàn bộ Assignment môn PRO192x (ASM1 – ASM4)

- **Thư mục gốc:** [PRO192](file:///d:/Work%20Space/workspace/Funix/PRO192)
- **Ngày kiểm tra:** 02/12/2026
- **Trình biên dịch kiểm tra:** OpenJDK 21 (`javac -encoding UTF-8 -Xlint:all`)

---

## Tổng quan kết quả Biên dịch & Unit Test

| Bài | Thư mục | Biên dịch (`javac -Xlint:all`) | Unit Test | Đánh giá nhanh |
|-----|---------|-------------------------------|-----------|----------------|
| **ASM1** | [PRO192x_ASM1_THONGLHFX22724@funix.edu.vn](file:///d:/Work%20Space/workspace/Funix/PRO192/PRO192x_ASM1_THONGLHFX22724@funix.edu.vn) | 0 lỗi, **1 warning** | Không có | **Có 1 lỗi nghiêm trọng (vòng lặp vô hạn)** ở menu chính + thiếu kiểm tra mã tỉnh CCCD. |
| **ASM2** | [PRO192x_ASM2_THONGLHFX22724@funix.edu.vn](file:///d:/Work%20Space/workspace/Funix/PRO192/PRO192x_ASM2_THONGLHFX22724@funix.edu.vn) | **0 lỗi, 0 warning** | Không có | Code sạch, chạy ổn định; chỉ có vài điểm nhỏ ở tầng model và tìm kiếm chuỗi rỗng. |
| **ASM3** | [PRO192x_ASM3_THONGLHFX22724@funix.edu.vn](file:///d:/Work%20Space/workspace/Funix/PRO192/PRO192x_ASM3_THONGLHFX22724@funix.edu.vn) | **0 lỗi, 0 warning** | **31/31 pass** | Nghiệp vụ tốt; lỗi cấu hình JUnit trong `.iml`, constructor `Account` chưa validate, khác biệt nhỏ ở bước chọn TK rút tiền. |
| **ASM4** | [PRO192x_ASM4_THONGLHFX22724@funix.edu.vn](file:///d:/Work%20Space/workspace/Funix/PRO192/PRO192x_ASM4_THONGLHFX22724@funix.edu.vn) | **0 lỗi, 0 warning** | **29/29 pass** | Đa luồng & I/O chạy tốt; cần bổ sung dùng `CustomerIdNotValidException` trong luồng chính và sửa `.iml`. |

---

## 1. Chi tiết Assignment 1 (`ASM1`)

### 1.1. [Nghiêm trọng] Lỗi vòng lặp vô hạn khi nhập số ngoài `0` và `1` ở menu chính
- **Vị trí:** [Asm1.java](file:///d:/Work%20Space/workspace/Funix/PRO192/PRO192x_ASM1_THONGLHFX22724@funix.edu.vn/src/vn/funix/fx22724/java/ASM1/Asm1.java#L23-L55)
- **Nguyên nhân:** Biến `int choice = getUserChoice(sc);` nằm **bên ngoài** vòng lặp `while (true)`. Khi người dùng nhập một số nguyên bất kỳ khác `0` và `1` (ví dụ `2`, `9`, `-1`), chương trình rơi vào nhánh `else`, in thông báo lỗi nhưng **không đọc lại `choice`**, dẫn đến in lặp vô hạn không dừng:
  ```java
  int choice = getUserChoice(sc); // <-- nằm ngoài vòng lặp!
  while (true) {
      if (choice == 0) { ... }
      else if (choice == 1) { ... }
      else {
          System.out.println("Dữ liệu không hợp lệ. Vui lòng nhập lại.");
          System.out.print("Chọn chức năng: ");
          // Thiếu: choice = getUserChoice(sc);
      }
  }
  ```

### 1.2. Chưa kiểm tra mã tỉnh hợp lệ trong `isValidCCCD()`
- **Vị trí:** [Asm1.java](file:///d:/Work%20Space/workspace/Funix/PRO192/PRO192x_ASM1_THONGLHFX22724@funix.edu.vn/src/vn/funix/fx22724/java/ASM1/Asm1.java#L213-L215)
- **Nguyên nhân:** `isValidCCCD()` chỉ kiểm tra đủ 12 chữ số (`\\d{12}`), chưa kiểm tra 3 chữ số đầu có thuộc danh sách 63 mã tỉnh/thành hợp lệ hay không (ví dụ nhập `999123456789` vẫn qua bước kiểm tra và in `Nơi sinh: Khong xac dinh`).
- **Cách sửa:** Kiểm tra thêm `!getProvince(cccd.substring(0, 3)).equals("Khong xac dinh")`.

### 1.3. Luồng nhập Mã xác thực & Cảnh báo biên dịch
- **Vị trí:** [Asm1.java](file:///d:/Work%20Space/workspace/Funix/PRO192/PRO192x_ASM1_THONGLHFX22724@funix.edu.vn/src/vn/funix/fx22724/java/ASM1/Asm1.java#L30-L47), [Asm1.java](file:///d:/Work%20Space/workspace/Funix/PRO192/PRO192x_ASM1_THONGLHFX22724@funix.edu.vn/src/vn/funix/fx22724/java/ASM1/Asm1.java#L71), [Asm1.java](file:///d:/Work%20Space/workspace/Funix/PRO192/PRO192x_ASM1_THONGLHFX22724@funix.edu.vn/src/vn/funix/fx22724/java/ASM1/Asm1.java#L106-L111)
- **Chi tiết:**
  - Nhập sai `mode` (khác `EASY`/`HARD`) tự quay lại hỏi mà không báo lỗi; nhập sai mã xác thực bị quay lại chọn lại `mode` thay vì cho nhập lại mã xác thực.
  - Dòng 71 lỗi chính tả `"không hơp lệ"` và bị in lặp lời nhắc cùng dòng 59 (`Nhập số CCCD:`).
  - Dòng 109 có warning `[fallthrough]` từ trình biên dịch do `case 0:` gọi `System.exit(0)` mà không có `break;` hoặc `return;`.

---

## 2. Chi tiết Assignment 2 (`ASM2`)

### 2.1. `Bank.addAccount()` chưa chặn trùng số tài khoản giữa hai khách hàng khác nhau
- **Vị trí:** [Bank.java](file:///d:/Work%20Space/workspace/Funix/PRO192/PRO192x_ASM2_THONGLHFX22724@funix.edu.vn/src/vn/funix/fx22724/java/ASM2/models/Bank.java#L40-L47)
- **Nguyên nhân:** Giao diện `Asm2.isAccountNumberUsed()` đã kiểm tra trùng trên toàn ngân hàng, nhưng phương thức `Bank.addAccount(customerId, account)` chỉ ủy quyền cho `customer.addAccount(account)` (vốn chỉ kiểm tra danh sách tài khoản của riêng khách hàng đó). Nếu gọi `bank.addAccount(...)` trực tiếp bằng code/test, hai khách hàng khác nhau có thể mang cùng một số tài khoản.

### 2.2. Setter của `Account` chưa chặt chẽ như `User`
- **Vị trí:** [Account.java](file:///d:/Work%20Space/workspace/Funix/PRO192/PRO192x_ASM2_THONGLHFX22724@funix.edu.vn/src/vn/funix/fx22724/java/ASM2/models/Account.java#L14-L33)
- **Nguyên nhân:** `setAccountNumber()` khi gặp chuỗi sai chỉ in thông báo và để `accountNumber = null` (có thể gây `NullPointerException` khi so sánh `account.getAccountNumber().equals(...)`), đồng thời `setBalance()` chưa kiểm tra điều kiện `>= 50_000`.

### 2.3. Tìm theo tên với từ khóa rỗng
- **Vị trí:** [Asm2.java](file:///d:/Work%20Space/workspace/Funix/PRO192/PRO192x_ASM2_THONGLHFX22724@funix.edu.vn/src/vn/funix/fx22724/java/ASM2/Asm2.java#L195-L214)
- **Nguyên nhân:** Nếu người dùng bấm Enter để trống từ khóa (`keyword = ""`), biểu thức `customer.getName().toLowerCase().contains("")` luôn đúng và in toàn bộ khách hàng thay vì yêu cầu nhập từ khóa không rỗng.

---

## 3. Chi tiết Assignment 3 (`ASM3`)

### 3.1. Lỗi đường dẫn thư viện JUnit trong IntelliJ & file `.class` cũ
- **Vị trí:** [PRO192x_ASM_FX22724.iml](file:///d:/Work%20Space/workspace/Funix/PRO192/PRO192x_ASM3_THONGLHFX22724@funix.edu.vn/PRO192x_ASM_FX22724.iml#L11-L51)
- **Nguyên nhân:**
  - File `.iml` khai báo cả `JUnit5.8.1` (`5.8.1` / `1.8.1`) và `JUnit5` (`5.14.0` / `1.14.0`), nhưng cả 2 phiên bản này **đều không có** trong `~/.m2/repository` trên máy hiện tại (máy đang có `5.8.2`, `5.10.2`, `5.11.4`, `5.12.2`...). Mở trong IntelliJ sẽ lỗi import JUnit ở [Asm3Test.java](file:///d:/Work%20Space/workspace/Funix/PRO192/PRO192x_ASM3_THONGLHFX22724@funix.edu.vn/src/vn/funix/fx22724/java/ASM3/Asm3Test.java).
  - Trong thư mục `out/` vẫn còn file cũ `ResportService.class` (từ trước khi đổi tên sang `ReportService.java`).

### 3.2. Constructor `Account` bỏ qua bước validate & `Bank.addAccount` chưa chặn trùng toàn cục
- **Vị trí:** [Account.java](file:///d:/Work%20Space/workspace/Funix/PRO192/PRO192x_ASM3_THONGLHFX22724@funix.edu.vn/src/vn/funix/fx22724/java/ASM3/models/Account.java#L17-L21), [Bank.java](file:///d:/Work%20Space/workspace/Funix/PRO192/PRO192x_ASM3_THONGLHFX22724@funix.edu.vn/src/vn/funix/fx22724/java/ASM3/models/Bank.java#L33-L36)
- **Nguyên nhân:**
  - `setAccountNumber()` có ném `IllegalArgumentException` nếu sai 6 chữ số, nhưng constructor `Account(accountNumber, balance, typeAccount)` lại gán thẳng `this.accountNumber = accountNumber` (khác với `User` có validate ngay trong constructor).
  - `Bank.addAccount()` chưa gọi kiểm tra trùng số tài khoản giữa các khách hàng khác nhau trong ngân hàng.

### 3.3. Chi tiết giao diện & lịch sử giao dịch cần lưu ý theo đề Funix
- **Chọn tài khoản khi rút tiền ([Asm3.java](file:///d:/Work%20Space/workspace/Funix/PRO192/PRO192x_ASM3_THONGLHFX22724@funix.edu.vn/src/vn/funix/fx22724/java/ASM3/Asm3.java#L139-L148)):** Đang chọn theo số thứ tự `(1..N)` thay vì nhập mã số tài khoản 6 chữ số như mô tả thường gặp của đề ASM3.
- **Lịch sử giao dịch & ngày giờ:** Khi tạo mới tài khoản chưa ghi giao dịch khởi tạo số dư ban đầu; giao dịch rút tiền đang lưu số dương `amount` thay vì `-amount`; biên lai dùng `dd/MM/yyyy HH:mm:ss` trong khi `Transaction` dùng `yyyy/MM/dd HH:mm:ss`.
- **Thông báo trùng khi thêm tài khoản:** `DigitalCustomer.addAccount()` đã in `"Thêm tài khoản thành công!"`, sau đó `Asm3` lại in thêm `"Đã thêm số tài khoản..."`.

---

## 4. Tóm tắt Assignment 4 (`ASM4`)
*(Chi tiết đầy đủ xem tại [ASM4_BAO_CAO_LOI.md](file:///d:/Work%20Space/workspace/Funix/PRO192/ASM4_BAO_CAO_LOI.md))*

1. **[PRO192x_ASM_FX22724.iml](file:///d:/Work%20Space/workspace/Funix/PRO192/PRO192x_ASM4_THONGLHFX22724@funix.edu.vn/PRO192x_ASM_FX22724.iml#L11-L24):** Trỏ tới JUnit `5.8.1` chưa có sẵn trong `~/.m2/repository`.
2. **`CustomerIdNotValidException`:** Chưa được ném/bắt trong luồng chạy chính (`Asm4`, `DigitalBank`, constructor `User`), dễ mất điểm tiêu chí Exception.
3. **[SavingsAccount.java](file:///d:/Work%20Space/workspace/Funix/PRO192/PRO192x_ASM4_THONGLHFX22724@funix.edu.vn/src/vn/funix/fx22724/java/asm04/model/SavingsAccount.java#L56-L65):** `transfer()` chưa tự chặn `receiveAccount == null` hoặc chuyển trùng số tài khoản gửi khi gọi trực tiếp bằng code.
4. **[Customer.java](file:///d:/Work%20Space/workspace/Funix/PRO192/PRO192x_ASM4_THONGLHFX22724@funix.edu.vn/src/vn/funix/fx22724/java/asm04/model/Customer.java#L223-L232) & [DigitalBank.java](file:///d:/Work%20Space/workspace/Funix/PRO192/PRO192x_ASM4_THONGLHFX22724@funix.edu.vn/src/vn/funix/fx22724/java/asm04/model/DigitalBank.java#L74-L76):** Hỏi xác nhận `(Y/N)` trước khi kiểm tra `isAccepted(amount)`; tạo giao dịch `DEPOSIT` kể cả khi lưu tài khoản lỗi.
5. **Đồng bộ dữ liệu & I/O:** Lệch định dạng ngày giờ giữa biên lai và lịch sử; `Bank.setCustomers()` rỗng; `TextFileService` thiếu `UTF-8` và lọc dòng trống.

---

## 5. Lưu ý chung về các file nén `.zip`
Các tệp nén hiện có trong [PRO192](file:///d:/Work%20Space/workspace/Funix/PRO192) gồm:
- [PRO192x_ASM1_THONGLHFX22724@funix.edu.vn.zip](file:///d:/Work%20Space/workspace/Funix/PRO192/PRO192x_ASM1_THONGLHFX22724@funix.edu.vn.zip) (`13/11/2024` — cũ hơn `Asm1.java` `24/04/2025`)
- [PRO192x_ASM3_THONGLHFX22724@funix.edu.vn.zip](file:///d:/Work%20Space/workspace/Funix/PRO192/PRO192x_ASM3_THONGLHFX22724@funix.edu.vn.zip) (`24/04/2025` — cũ hơn bản sửa `02/12/2026`)
- [PRO192x_ASM4_THONGLHFX22724@funix.edu.vn.zip](file:///d:/Work%20Space/workspace/Funix/PRO192/PRO192x_ASM4_THONGLHFX22724@funix.edu.vn.zip) (`24/04/2025` — cũ hơn bản sửa `02/12/2026`)
- **ASM2** hiện chưa có file `.zip`.

Nếu bạn cần nộp lại bài nào, hãy nhớ nén lại thư mục mã nguồn mới nhất sau khi sửa lỗi!
