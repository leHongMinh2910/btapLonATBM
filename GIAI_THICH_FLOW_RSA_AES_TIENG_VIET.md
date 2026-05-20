# GIẢI THÍCH CHI TIẾT FLOW MÃ HÓA LAI AES - RSA

Tài liệu này giải thích chi tiết hệ thống gửi nhận file an toàn sử dụng mã hóa lai AES - RSA. Nội dung tập trung vào phần người nhận, đặc biệt là người 2 và người 3, nhưng vẫn giải thích cả phía Sender để hiểu rõ `key.rsa` được tạo ra như thế nào.

Mục tiêu trả lời được các câu hỏi:

- `public.key` là gì?
- `private.key` là gì?
- `key.rsa` là gì?
- `n`, `e`, `d`, `m`, `c` trong RSA là gì?
- Vì sao Sender chỉ có `public.key` vẫn mã hóa được AES key?
- Vì sao Receiver dùng `private.key` lại giải mã được `key.rsa`?
- AES key sau khi lấy lại dùng để giải mã file/text như thế nào?
- AES/CBC/PKCS5Padding dùng IV, padding và XOR ra sao?

---

## 1. Tổng Quan Hệ Thống

Hệ thống dùng mã hóa lai, nghĩa là kết hợp hai thuật toán:

```text
RSA: dùng để mã hóa khóa AES KB
AES: dùng để mã hóa nội dung file hoặc text
```

Lý do không dùng RSA để mã hóa trực tiếp file lớn:

- RSA xử lý chậm và chỉ mã hóa được dữ liệu nhỏ.
- AES xử lý nhanh, phù hợp để mã hóa file hoặc văn bản dài.
- Vì vậy, AES mã hóa dữ liệu chính, còn RSA chỉ bảo vệ khóa AES.

Flow tổng quát:

```text
Receiver tạo khóa:
public.key + private.key

Sender nhận public.key.
Sender nhập AES key KB.
Sender mã hóa file/text bằng AES:
file/text + KB + IV => mahoa.aes

Sender mã hóa KB bằng RSA public.key:
KB + public.key => key.rsa

Receiver dùng private.key giải mã key.rsa:
key.rsa + private.key => KB

Receiver dùng KB và IV giải mã mahoa.aes:
mahoa.aes + KB + iv.bin => file/text gốc
```

---

## 2. Các File Output Và Ý Nghĩa

Sau khi chạy đầy đủ, thư mục `output` có thể có:

```text
public.key
private.key
mahoa.aes
key.rsa
iv.bin
decrypted_file
```

Ý nghĩa:

```text
public.key
```

Là khóa công khai của Receiver. Sender dùng file này để mã hóa AES key KB.

```text
private.key
```

Là khóa bí mật của Receiver. Receiver dùng file này để giải mã `key.rsa` và lấy lại AES key KB.

```text
mahoa.aes
```

Là file/text gốc đã được mã hóa bằng AES.

```text
key.rsa
```

Là AES key KB đã được mã hóa bằng RSA public key.

```text
iv.bin
```

Là IV 16 byte dùng cho AES/CBC. Khi giải mã bắt buộc phải dùng đúng IV này.

---

## 3. RSA Key Gồm Những Gì?

Khi Receiver bấm `Generate RSA Key`, chương trình sinh ra một cặp khóa RSA.

Về mặt toán học:

```text
public.key  = (n, e)
private.key = (n, d)
```

Trong đó:

- `n` là modulus RSA, dùng chung trong public key và private key.
- `e` là public exponent, dùng để mã hóa.
- `d` là private exponent, dùng để giải mã.

Trong log, ta thường thấy:

```text
n bit length: 2048
e decimal: 65537
PUBLIC KEY = (n, e)
PRIVATE KEY = (n, d)
```

### 3.1 Vì Sao Sinh Ra n, e, d?

RSA sinh khóa theo ý tưởng:

1. Chọn hai số nguyên tố lớn:

```text
p và q
```

2. Tính:

```text
n = p * q
```

`n` là modulus. Trong project này `n` dài 2048 bit.

3. Tính:

```text
phi(n) = (p - 1) * (q - 1)
```

4. Chọn `e` sao cho:

```text
gcd(e, phi(n)) = 1
```

Thường `e` được chọn là:

```text
e = 65537
```

Viết ở hệ 16:

```text
e = 0x10001
```

5. Tính `d` sao cho:

```text
e * d ≡ 1 mod phi(n)
```

Nghĩa là `d` là nghịch đảo modular của `e` theo modulo `phi(n)`.

Chính quan hệ này làm cho RSA có tính chất:

```text
(m^e)^d mod n = m
```

với mọi thông điệp `m` hợp lệ.

### 3.2 Tại Sao Lúc Tạo Khóa Chưa Biết m Vẫn Dùng Được?

Khi tạo `public.key` và `private.key`, chương trình chưa cần biết người dùng sẽ nhập dữ liệu gì.

Cặp khóa RSA được tạo để đúng với mọi `m` hợp lệ:

```text
0 <= m < n
```

Vì vậy hôm nay Sender nhập AES key:

```text
1234567890abcdef
```

thì giải mã được.

Ngày mai Sender nhập AES key khác:

```text
abcdefghijklmnop
```

cũng vẫn giải mã được, miễn là dữ liệu sau padding nhỏ hơn `n`.

---

## 4. Sender Tạo key.rsa Như Thế Nào?

Giả sử Sender nhập AES key:

```text
1234567890abcdef
```

Đây chính là khóa AES KB.

### 4.1 Code Lấy AES Key Từ Giao Diện

Trong `SenderUI.java`:

```java
String aesKey = aesKeyField.getText();
```

Dòng này lấy chuỗi người dùng nhập ở ô AES key.

Trong `SenderController.java`:

```java
byte[] aesKeyBytes = aesKey.getBytes(StandardCharsets.UTF_8);
AESUtil.validateAESKey(aesKeyBytes);
```

Ý nghĩa:

```text
Chuỗi người dùng nhập
=> đổi sang byte[]
=> kiểm tra đúng 16 byte
```

### 4.2 Chuỗi Chữ Chuyển Thành Byte

AES key:

```text
1234567890abcdef
```

Đổi sang ASCII/UTF-8:

```text
'1' = 31 hex
'2' = 32 hex
'3' = 33 hex
'4' = 34 hex
'5' = 35 hex
'6' = 36 hex
'7' = 37 hex
'8' = 38 hex
'9' = 39 hex
'0' = 30 hex
'a' = 61 hex
'b' = 62 hex
'c' = 63 hex
'd' = 64 hex
'e' = 65 hex
'f' = 66 hex
```

Vậy:

```text
1234567890abcdef
=> 31 32 33 34 35 36 37 38 39 30 61 62 63 64 65 66
```

Dãy này có đúng 16 byte, tức 128 bit:

```text
AES-128 = 128 bit = 16 byte
```

### 4.3 Tại Sao Chữ Lại Tính Mũ Được Trong RSA?

RSA không tính trực tiếp trên chữ. RSA tính trên số nguyên lớn.

Dãy byte:

```text
31 32 33 34 35 36 37 38 39 30 61 62 63 64 65 66
```

có thể ghép thành một số hệ 16:

```text
0x31323334353637383930616263646566
```

Đổi sang hệ 10 là:

```text
65392825175610191965543995451081786726
```

Vậy về mặt toán học, dữ liệu chữ được chuyển thành byte, rồi byte được hiểu như một số nguyên lớn.

Tuy nhiên, Java RSA không mã hóa trực tiếp số này. Nó thêm padding PKCS#1 trước.

---

## 5. Padding PKCS#1 Trong RSA

RSA cần padding để tăng an toàn. Nếu không padding, cùng một AES key sẽ luôn tạo ra cùng một `key.rsa`. Padding thêm dữ liệu ngẫu nhiên để mỗi lần mã hóa có kết quả khác nhau.

Dạng block PKCS#1 khi mã hóa RSA:

```text
00 02 [padding ngẫu nhiên] 00 [dữ liệu thật]
```

Trong đó:

- `00 02`: đánh dấu block RSA encryption.
- `padding ngẫu nhiên`: các byte ngẫu nhiên khác `00`.
- `00`: byte phân cách.
- `dữ liệu thật`: AES key KB.

### 5.1 Ví Dụ Padding Cụ Thể

AES key:

```text
1234567890abcdef
```

AES key dạng hex:

```text
31 32 33 34 35 36 37 38 39 30 61 62 63 64 65 66
```

Giả sử padding ngẫu nhiên là:

```text
A7 9C 44 21 8F
```

Block trước khi RSA mã hóa sẽ là:

```text
00 02 A7 9C 44 21 8F 00 31 32 33 34 35 36 37 38 39 30 61 62 63 64 65 66
```

Phân tích:

```text
00 02
```

Là phần đánh dấu PKCS#1.

```text
A7 9C 44 21 8F
```

Là padding ngẫu nhiên.

```text
00
```

Là byte phân cách.

```text
31 32 33 34 35 36 37 38 39 30 61 62 63 64 65 66
```

Là AES key thật.

### 5.2 m_padded Là Gì?

Toàn bộ block:

```text
00 02 A7 9C 44 21 8F 00 31 32 33 34 35 36 37 38 39 30 61 62 63 64 65 66
```

được xem như một số nguyên lớn:

```text
m_padded = 0x0002A79C44218F0031323334353637383930616263646566
```

Sau đó RSA tính:

```text
c = m_padded^e mod n
```

Kết quả `c` chính là bản mã RSA. Trong project, `c` được lưu vào:

```text
output/key.rsa
```

### 5.3 Code Nào Tạo key.rsa?

Trong `RSAEncrypt.java`:

```java
Cipher cipher = Cipher.getInstance("RSA");
cipher.init(Cipher.ENCRYPT_MODE, publicKey);
byte[] encryptedAESKey = cipher.doFinal(aesKeyBytes);
```

Dòng:

```java
cipher.doFinal(aesKeyBytes)
```

làm ngầm các bước:

```text
1. Nhận AES key dạng byte[]
2. Tạo block PKCS#1:
   00 02 + padding ngẫu nhiên + 00 + AES key
3. Coi block là số nguyên lớn m_padded
4. Tính c = m_padded^e mod n
5. Trả về c dạng byte[]
```

---

## 6. Receiver Giải Mã key.rsa Như Thế Nào?

Receiver có:

```text
key.rsa
private.key
```

Về mặt toán học:

```text
key.rsa = c
private.key = (n, d)
```

Receiver tính:

```text
m_padded = c^d mod n
```

### 6.1 Vì Sao Giải Mã Lại Ra Được m_padded?

Bên Sender:

```text
c = m_padded^e mod n
```

Bên Receiver:

```text
m_padded' = c^d mod n
```

Thay `c` vào:

```text
m_padded' = (m_padded^e mod n)^d mod n
```

Theo tính chất modulo:

```text
(a mod n)^d mod n = a^d mod n
```

nên:

```text
m_padded' = (m_padded^e)^d mod n
          = m_padded^(e*d) mod n
```

Do RSA sinh `e` và `d` sao cho:

```text
e * d ≡ 1 mod phi(n)
```

nên kết quả quay lại:

```text
m_padded' = m_padded
```

### 6.2 Code Giải Mã key.rsa

Trong `RSADecrypt.java`:

```java
PrivateKey privateKey = KeyManager.loadPrivateKey(privateKeyFile);
byte[] encryptedKey = Files.readAllBytes(encryptedKeyFile.toPath());

Cipher cipher = Cipher.getInstance("RSA");
cipher.init(Cipher.DECRYPT_MODE, privateKey);
byte[] aesKeyBytes = cipher.doFinal(encryptedKey);
```

Ý nghĩa:

```text
encryptedKey = c đọc từ key.rsa
privateKey = (n, d)
cipher.doFinal(encryptedKey) thực hiện c^d mod n
sau đó tự bỏ padding PKCS#1
kết quả trả về là AES key 16 byte
```

### 6.3 Ví Dụ Kết Quả Sau Giải Mã RSA

Sau khi tính:

```text
m_padded = c^d mod n
```

có thể thu được block dạng:

```text
00 02 4D 1C B5 20 2C 11 ... 7F 00 31 32 33 34 35 36 37 38 39 30 61 62 63 64 65 66
```

Phân tích:

```text
00 02 4D 1C B5 20 2C 11 ... 7F 00
```

Là padding PKCS#1.

Phần sau byte `00` phân cách là:

```text
31 32 33 34 35 36 37 38 39 30 61 62 63 64 65 66
```

Đổi về text:

```text
1234567890abcdef
```

Đây chính là AES key KB ban đầu.

---

## 7. AES Mã Hóa Text "xin chao" Như Thế Nào?

RSA chỉ dùng để bảo vệ AES key. File/text thật sự được mã hóa bằng AES.

Giả sử text cần mã hóa là:

```text
xin chao
```

AES key:

```text
1234567890abcdef
```

IV ví dụ:

```text
0000000000000000
```

Trong project thật, IV được sinh ngẫu nhiên. Ở đây dùng IV cố định để dễ tính.

### 7.1 Text Chuyển Thành Byte

Text:

```text
xin chao
```

Đổi sang UTF-8:

```text
x        = 78
i        = 69
n        = 6E
dấu cách = 20
c        = 63
h        = 68
a        = 61
o        = 6F
```

Vậy plaintext là:

```text
78 69 6E 20 63 68 61 6F
```

### 7.2 AES Key Chuyển Thành Byte

Key:

```text
1234567890abcdef
```

thành:

```text
31 32 33 34 35 36 37 38 39 30 61 62 63 64 65 66
```

Đây là 16 byte, đúng AES-128.

### 7.3 Padding PKCS5 Trong AES

AES có block size 16 byte. Text `"xin chao"` chỉ có 8 byte:

```text
78 69 6E 20 63 68 61 6F
```

Thiếu 8 byte để đủ 16 byte. PKCS5Padding thêm 8 byte, mỗi byte có giá trị `08`:

```text
08 08 08 08 08 08 08 08
```

Block sau padding:

```text
78 69 6E 20 63 68 61 6F 08 08 08 08 08 08 08 08
```

### 7.4 CBC XOR Với IV

Trong chế độ CBC, block đầu tiên không được đưa thẳng vào AES. Nó phải XOR với IV trước.

Công thức block đầu tiên:

```text
input_cho_AES = plaintext_block XOR IV
C1 = AES_encrypt(input_cho_AES, key)
```

IV ví dụ là chuỗi:

```text
0000000000000000
```

Mỗi ký tự `'0'` có mã hex là `30`, nên IV bytes là:

```text
30 30 30 30 30 30 30 30 30 30 30 30 30 30 30 30
```

Plaintext block sau padding:

```text
78 69 6E 20 63 68 61 6F 08 08 08 08 08 08 08 08
```

Thực hiện XOR từng byte:

```text
78 XOR 30 = 48
69 XOR 30 = 59
6E XOR 30 = 5E
20 XOR 30 = 10
63 XOR 30 = 53
68 XOR 30 = 58
61 XOR 30 = 51
6F XOR 30 = 5F
08 XOR 30 = 38
08 XOR 30 = 38
08 XOR 30 = 38
08 XOR 30 = 38
08 XOR 30 = 38
08 XOR 30 = 38
08 XOR 30 = 38
08 XOR 30 = 38
```

Kết quả XOR:

```text
48 59 5E 10 53 58 51 5F 38 38 38 38 38 38 38 38
```

Sau đó AES core mã hóa block này bằng key:

```text
AES_encrypt(
  48 59 5E 10 53 58 51 5F 38 38 38 38 38 38 38 38,
  key
)
```

Kết quả ví dụ:

```text
7A 91 65 E5 25 8A 6F 91 8B A8 3E EC B9 D5 76 B5
```

Đây là ciphertext, được ghi vào:

```text
mahoa.aes
```

### 7.5 Nếu Có Nhiều Block Thì Sao?

CBC dùng công thức:

```text
C1 = AES_encrypt(P1 XOR IV, key)
C2 = AES_encrypt(P2 XOR C1, key)
C3 = AES_encrypt(P3 XOR C2, key)
```

Nghĩa là:

- Block đầu XOR với IV.
- Block thứ hai XOR với ciphertext block thứ nhất.
- Block thứ ba XOR với ciphertext block thứ hai.

Mục đích là làm cho các block giống nhau không tạo ra ciphertext giống nhau.

---

## 8. AES Giải Mã Text "xin chao" Như Thế Nào?

Receiver có:

```text
mahoa.aes = 7A 91 65 E5 25 8A 6F 91 8B A8 3E EC B9 D5 76 B5
AES key = 1234567890abcdef
IV = 0000000000000000
```

### 8.1 Giải Mã AES Core

Với CBC block đầu tiên:

```text
AES_decrypt(C1, key) = P1 XOR IV
```

Ví dụ:

```text
AES_decrypt(7A 91 65 E5 25 8A 6F 91 8B A8 3E EC B9 D5 76 B5, key)
=> 48 59 5E 10 53 58 51 5F 38 38 38 38 38 38 38 38
```

### 8.2 XOR Lại Với IV Để Lấy Plaintext

Công thức:

```text
P1 = AES_decrypt(C1, key) XOR IV
```

Tính từng byte:

```text
48 XOR 30 = 78
59 XOR 30 = 69
5E XOR 30 = 6E
10 XOR 30 = 20
53 XOR 30 = 63
58 XOR 30 = 68
51 XOR 30 = 61
5F XOR 30 = 6F
38 XOR 30 = 08
38 XOR 30 = 08
```

Kết quả:

```text
78 69 6E 20 63 68 61 6F 08 08 08 08 08 08 08 08
```

### 8.3 Bỏ Padding

Byte cuối là:

```text
08
```

Nghĩa là có 8 byte padding:

```text
08 08 08 08 08 08 08 08
```

Bỏ 8 byte này, còn:

```text
78 69 6E 20 63 68 61 6F
```

Đổi về UTF-8:

```text
xin chao
```

---

## 9. Trong Project Thật, Dữ Liệu AES Không Chỉ Là Text Thô

Trong project, Sender không mã hóa mỗi chuỗi text trần. Trước khi mã hóa, Sender tạo payload có header.

Trong `SenderController.java`:

```java
dataOutputStream.writeUTF(MAGIC);
dataOutputStream.writeUTF(type);
dataOutputStream.writeUTF(fileName == null ? "" : fileName);
dataOutputStream.writeInt(data.length);
dataOutputStream.write(data);
```

Payload gồm:

```text
MAGIC
TYPE = TEXT hoặc FILE
FILENAME
DATA_LENGTH
DATA
```

Lý do cần header:

- Receiver biết dữ liệu gốc là text hay file.
- Nếu là file thì biết tên file gốc.
- Biết chính xác độ dài dữ liệu cần đọc.

Sau khi AES decrypt, `ReceiverController` đọc payload:

```java
String magic = dataInputStream.readUTF();
String type = dataInputStream.readUTF();
String originalFileName = dataInputStream.readUTF();
int length = dataInputStream.readInt();
byte[] data = new byte[length];
dataInputStream.readFully(data);
```

Nếu type là `TEXT`:

```java
String text = new String(data, StandardCharsets.UTF_8);
```

Nếu type là `FILE`:

```java
Files.write(outputFile.toPath(), data);
```

---

## 10. Input Và Output Từng Phần Của Người Nhận

### 10.1 Người 2 - RSADecrypt.java

Input:

```text
key.rsa
private.key
```

Xử lý:

```text
key.rsa -> byte[] -> c
private.key -> lấy n, d
m_padded = c^d mod n
bỏ padding PKCS#1
```

Output:

```text
AES key KB 16 byte
```

Ví dụ output:

```text
31 32 33 34 35 36 37 38 39 30 61 62 63 64 65 66
```

Đổi sang text:

```text
1234567890abcdef
```

### 10.2 Người 3 - AESDecrypt.java

Input:

```text
mahoa.aes
AES key KB
iv.bin
```

Xử lý:

```text
AES/CBC/PKCS5Padding decrypt
```

Output:

```text
plainPayload
```

### 10.3 Người 3 - ReceiverController.java

Input:

```text
plainPayload
```

Xử lý:

```text
Đọc MAGIC
Đọc TYPE
Đọc FILENAME
Đọc DATA_LENGTH
Đọc DATA
```

Output:

```text
Nếu TYPE = TEXT: hiển thị text
Nếu TYPE = FILE: lưu output/decrypted_file
```

---

## 11. Câu Trả Lời Mẫu Khi Thầy Hỏi

### Câu hỏi: public.key và private.key là gì?

Trả lời:

```text
public.key về mặt toán học là cặp (n, e), private.key là cặp (n, d).
n là modulus dùng chung. e dùng để mã hóa, d dùng để giải mã.
Trong log, em in ra e = 65537 và n dài 2048 bit.
```

### Câu hỏi: Sender chỉ có public.key sao tạo được key.rsa?

Trả lời:

```text
Sender không cần private.key. Sender chỉ cần public.key = (n, e).
Sender lấy AES key KB, thêm padding PKCS#1 tạo m_padded,
sau đó tính c = m_padded^e mod n.
c được ghi ra key.rsa.
```

### Câu hỏi: Receiver giải mã key.rsa thế nào?

Trả lời:

```text
Receiver đọc key.rsa thành bản mã c.
Receiver đọc private.key để lấy n và d.
Sau đó tính m_padded = c^d mod n.
Kết quả m_padded có dạng 00 02 [padding] 00 [AES key].
Bỏ padding thì lấy được AES key 16 byte ban đầu.
```

### Câu hỏi: Chuỗi người dùng nhập sao tính lũy thừa được?

Trả lời:

```text
Chuỗi không được tính trực tiếp. Chuỗi được đổi thành byte.
Ví dụ "1234567890abcdef" thành:
31 32 33 34 35 36 37 38 39 30 61 62 63 64 65 66.
Dãy byte này được xem như số hex:
0x31323334353637383930616263646566.
Sau khi thêm padding, cả block được xem như số nguyên lớn m_padded.
RSA tính trên số nguyên lớn đó.
```

### Câu hỏi: AES mã hóa file/text thế nào?

Trả lời:

```text
File hoặc text được đọc thành byte[].
AES dùng key 16 byte và IV 16 byte.
Với CBC, block đầu tiên được XOR với IV trước khi AES encrypt.
Nếu dữ liệu không đủ block 16 byte thì PKCS5Padding thêm padding.
Ciphertext được ghi ra mahoa.aes.
Khi giải mã, dùng cùng AES key và IV để lấy lại byte gốc.
```

### Câu hỏi: Tại sao cần iv.bin?

Trả lời:

```text
AES/CBC cần IV cho block đầu tiên.
Khi mã hóa: C1 = AES_encrypt(P1 XOR IV, key).
Khi giải mã: P1 = AES_decrypt(C1, key) XOR IV.
Nếu không có đúng IV thì block đầu giải mã sai.
```

---

## 12. Kết Luận

Mã hóa lai trong project có thể tóm tắt:

```text
RSA bảo vệ khóa AES.
AES bảo vệ dữ liệu file/text.
```

Bên Sender:

```text
KB --RSA public.key--> key.rsa
file/text --AES KB + IV--> mahoa.aes
```

Bên Receiver:

```text
key.rsa --RSA private.key--> KB
mahoa.aes --AES KB + IV--> file/text gốc
```

Công thức RSA:

```text
c = m_padded^e mod n
m_padded = c^d mod n
```

Công thức AES/CBC:

```text
C1 = AES_encrypt(P1 XOR IV, key)
P1 = AES_decrypt(C1, key) XOR IV
```
