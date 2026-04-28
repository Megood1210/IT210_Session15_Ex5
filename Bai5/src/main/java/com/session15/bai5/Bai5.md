1.Thiết kế CSDL (ERD)
*Các bảng chính 
-Bảng User
| Trường | Kiểu   | Ý nghĩa       |
| ------ | ------ | ------------- |
| id     | Long   | ID người dùng |
| name   | String | Tên           |

-Bảng Voucher
| Trường     | Kiểu     | Ý nghĩa           |
| ---------- | -------- | ----------------- |
| id         | Long     | ID voucher        |
| code       | String   | Mã voucher        |
| quantity   | int      | Số lượt còn lại   |
| status     | Enum     | ACTIVE / INACTIVE |
| expiryDate | DateTime | Ngày hết hạn      |
-Bảng User_Voucher
| Trường    | Kiểu | Ý nghĩa       |
| --------- | ---- | ------------- |
| id        | Long | ID            |
| userId    | Long | FK -> User    |
| voucherId | Long | FK -> Voucher |

*Quan hệ
-User (1) ---- (N) User_Voucher (N) ---- (1) Voucher
-Tương đương:
+1 User dùng nhiều Voucher
+1 Voucher được nhiều User dùng (nhưng có giới hạn)
*ERD
User
└── id (PK)

Voucher
└── id (PK)

User_Voucher
├── id (PK)
├── userId (FK)
└── voucherId (FK)

2.Phân tích lỗi Race Condition
-Lỗi "vượt quá số lượng" lại xảy ra vì nhiều luồng đồng thời đọc cùng một giá trị tồn kho 
trước khi cập nhật, khiến tất cả đều nghĩ còn hàng và cùng trừ số lượng mà không có cơ chế 
khóa (lock) hoặc kiểm soát giao dịch
3.Giải pháp giải quyết vấn đề 
*Dùng Optimistic Lock (@Version)
-Cách hoạt động:
+Thêm field version
+Khi update: Nếu version thay đổi thì sẽ lỗi