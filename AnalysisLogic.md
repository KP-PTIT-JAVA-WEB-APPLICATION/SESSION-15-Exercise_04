# [Bài tập] Tối ưu hóa tính năng Cập nhật giá hàng loạt

# Phần A - Phân tích & Đề xuất

# 1. Phân tích I/O

## Input

Dữ liệu từ Controller truyền xuống Service:

| Parameter | Ý nghĩa |
|---|---|
| categoryName | Tên danh mục |
| discountPercentage | Phần trăm giảm giá |

Ví dụ:

```text
categoryName = Laptop
discountPercentage = 15
```

---

## Output

### Thành công

```text
Cập nhật giá thành công cho 50000 sản phẩm
```

---

### Thất bại

#### Discount không hợp lệ

```text
Phần trăm giảm giá phải nằm trong khoảng 0 - 100
```

---

#### Không tìm thấy sản phẩm

```text
Không tìm thấy sản phẩm nào để cập nhật
```

---

# 2. Đề xuất giải pháp

# Giải pháp 1 - Load Entity lên RAM

## Ý tưởng

1. Dùng:
   ```java
   findByCategoryAndStatus()
   ```
2. Lấy toàn bộ 50.000 Product lên bộ nhớ
3. Dùng vòng lặp:
   ```java
   for
   ```
4. Tính giá mới
5. Gọi:
   ```java
   saveAll()
   ```

---

## Ưu điểm

- Dễ code
- Dễ debug
- Dễ áp dụng business logic phức tạp

---

## Nhược điểm

- Tốn RAM
- Chậm
- Hibernate tạo rất nhiều SQL UPDATE
- Dễ gây Full GC với dữ liệu lớn

---

# Giải pháp 2 - UPDATE trực tiếp bằng JPQL

## Ý tưởng

Sử dụng:

```java
@Modifying
@Query
```

để UPDATE trực tiếp xuống Database.

Ví dụ:

```java
UPDATE Product p
SET p.price = ...
WHERE ...
```

---

## Ưu điểm

- Không load 50.000 entity vào RAM
- Chỉ tạo 1 câu SQL UPDATE
- Hiệu năng cao
- Phù hợp dữ liệu lớn

---

## Nhược điểm

- Không kích hoạt Dirty Checking
- Persistence Context có thể bị lệch dữ liệu

---

# Phần B - So sánh và Lựa chọn

| Tiêu chí | Giải pháp 1 | Giải pháp 2 |
|---|---|---|
| Tiêu tốn RAM | Rất cao | Thấp |
| Tốc độ thực thi | Chậm | Rất nhanh |
| Số lượng SQL | Rất nhiều | 1 câu UPDATE |
| Hiệu năng với 50.000 record | Kém | Tốt |
| Dirty Checking | Có | Không |
| Rủi ro lệch Persistence Context | Thấp | Có |
| Phù hợp dữ liệu lớn | Không | Có |

---

# Chốt lựa chọn

Chọn:

```text
Giải pháp 2 - UPDATE trực tiếp bằng JPQL
```

Lý do:

- Hiệu năng cao
- Ít tốn RAM
- Phù hợp xử lý 50.000 sản phẩm
- Giảm số lượng SQL Query sinh ra

---

# Phần C - Thiết kế luồng logic

# Các bước xử lý tại Service

## Bước 1

Nhận:

- categoryName
- discountPercentage

---

## Bước 2 - Chặn bẫy dữ liệu 1

Kiểm tra:

```text
discountPercentage < 0
hoặc
discountPercentage > 100
```

Nếu đúng:

```text
Throw Exception
```

---

## Bước 3

Kiểm tra số lượng sản phẩm tồn tại:

```java
countByCategoryAndStatus()
```

---

## Bước 4 - Chặn bẫy dữ liệu 2

Nếu:

```text
count == 0
```

thì:

```text
Throw Exception
```

---

## Bước 5

Gọi Repository UPDATE hàng loạt bằng JPQL

---

## Bước 6

Commit Transaction

---

# Kết luận

Sử dụng:

```text
@Modifying + JPQL UPDATE
```

là giải pháp tối ưu nhất cho bài toán cập nhật giá hàng loạt với dữ liệu lớn.