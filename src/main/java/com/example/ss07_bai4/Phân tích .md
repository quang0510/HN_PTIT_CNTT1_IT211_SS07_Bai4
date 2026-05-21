# BẢNG PHÂN TÍCH ƯU NHƯỢC ĐIỂM: @RestControllerAdvice VS @AfterThrowing

Để giúp bạn và trưởng nhóm có một cái nhìn sâu sắc, rạch ròi về mặt kiến trúc, 
dưới đây là bảng phân tích chi tiết ưu nhược điểm của hai công cụ dựa trên các tiêu chí yêu cầu.

---

## 1. Bảng So Sánh Chi Tiết

| Tiêu chí phân tích             | `@RestControllerAdvice` (Global Exception Handler)                                                                                                                                                                                            | `@AfterThrowing` (AOP Advice thông thường)                                                                                                                                                                                                  |
|:-------------------------------|:----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|:--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| **Bản chất kiến trúc**         | Là một giải pháp **chuyên biệt (Built-in)** được Spring Web dựng sẵn để xử lý lỗi ở tầng giao tiếp (Web Layer).                                                                                                                               | Là một giải pháp **tổng quát (General AOP)** dùng để can thiệp vào hành vi hệ thống dựa trên mô hình AspectJ.                                                                                                                               |
| **Phạm vi hoạt động**          | **Hẹp và hướng ngoại**: Chỉ bắt được các ngoại lệ (Exception) bị ném ra từ tầng **Controller** (hoặc bay từ tầng dưới lên tới Controller rồi thoát ra ngoài).                                                                                 | **Rộng và linh hoạt**: Có thể cấu hình Pointcut để cắm chốt ở bất kỳ đâu (tầng Service, Repository, Component nội bộ, hoặc thậm chí là thư viện bên thứ ba).                                                                                |
| **Ưu điểm**                    | - **Toàn quyền kiểm soát HTTP**: Thay đổi dễ dàng HTTP Status Code (`404`, `400`, `500`...) và tùy biến cấu trúc JSON trả về.<br>- Giấu hoàn toàn StackTrace bảo mật.<br>- Đóng vai trò như một bộ lọc chặn cuối cùng (Last Line of Defense). | - **Không can thiệp luồng chính**: Hoạt động như một "camera ẩn", không làm thay đổi logic chạy của ứng dụng.<br>- **Lấy được ngữ cảnh gốc**: Biết chính xác hàm nào ở tầng Service bị sập, tham số truyền vào lúc lỗi là gì.               |
| **Nhược điểm**                 | - **Mất ngữ cảnh chi tiết**: Khi lỗi lên tới tầng Controller, bạn không còn biết chính xác tại dòng code thứ bao nhiêu trong Service đã làm sập hệ thống (trừ khi đọc StackTrace).                                                            | - **Bất lực trước HTTP Response**: Không thể trực tiếp chặn luồng trả về để đổi cấu trúc JSON hoặc sửa mã HTTP Status Code.<br>- Lỗi đi qua đây vẫn tiếp tục bay tiếp lên trên, ứng dụng vẫn có nguy cơ bị crash nếu tầng trên không xử lý. |
| **Khả năng đổi cấu trúc JSON** | **Tuyệt vời (10/10)**: Mục đích sinh ra là để nhào nặn đối tượng lỗi thành JSON sạch đẹp (ví dụ: `{"status": 404, "message": "Không tìm thấy"}`) trước khi gửi đi.                                                                            | **Không thể (0/10)**: Phương thức trả về của `@AfterThrowing` bắt buộc phải là kiểu `void`. Bạn không thể return về một JSON hay đối tượng nào cho Client.                                                                                  |
| **Khả năng ghi Log ngầm**      | **Trung bình**: Làm được (bằng cách gọi Logger bên trong hàm), nhưng nếu nhét quá nhiều log kỹ thuật chi tiết vào đây sẽ làm vi phạm nguyên tắc Đơn nhiệm (Single Responsibility), biến tầng Web thành nơi chứa log hạ tầng.                  | **Tối ưu nhất (10/10)**: Được sinh ra cho việc này. Giúp thực hiện các tác vụ phụ (Side-effects) như ghi log chi tiết, bắn cảnh báo lỗi về hệ thống quản lý tập trung một cách âm thầm.                                                     |

---

## 2. Phân Vai & Lựa Chọn Công Cụ (Kết Luận)

Dựa trên bảng phân tích ưu nhược điểm ở trên, để đạt được mục tiêu **"vẹn cả đôi đường"** 
của Trưởng nhóm, chúng ta phân vai chính xác cho từng công cụ như sau:

###  Công cụ dùng để làm HTTP Response: `@RestControllerAdvice`
* **Lý do chọn:** Vì đây là công cụ duy nhất có khả năng can thiệp vào luồng Response vật lý 
* của giao thức HTTP. Nó hoạt động giống như một **"Lớp mặt tiền (Front Gate)"**. 
* Khi có bất kỳ lỗi nào từ bên trong đẩy ra, nó sẽ tịch thu mớ StackTrace loằng ngoằng,
* bọc lỗi lại thành cấu trúc JSON chuẩn `{"status": 404, "message": "..."}` để trả về cho Frontend,
* đảm bảo an toàn thông tin tuyệt đối cho hệ thống.

###  Công cụ dùng để Audit Log / Debug nội bộ: `@AfterThrowing`
* **Lý do chọn:** Vì công cụ này hoạt động độc lập theo cơ chế AspectJ ngầm bên dưới, đóng vai trò như một
* **"Hộp đen máy bay (Blackbox)"**. Nó cắm chốt ngay tại tầng Service. Khi có lỗi xảy ra, 
* nó sẽ lập tức trích xuất toàn bộ dữ liệu bao gồm: Tên Class, Tên hàm bị lỗi, 
* mảng tham số đầu vào và toàn bộ StackTrace chi tiết để ghi vào file log trên server.
* Quá trình này diễn ra âm thầm, không can thiệp vào luồng xử lý lỗi của API, 
* \giúp lập trình viên có đủ tư liệu để debug mà không làm rác mã nguồn nghiệp vụ.