# Tomato Leaf Disease Offline Android

App Android nhận diện bệnh lá cà chua bằng YOLOv11, thiết kế để chạy offline trên máy Android giá rẻ.

## Yêu cầu đã chốt

- App không cần Internet để suy luận.
- Không chạy YOLO liên tục trên camera preview để tránh nóng máy, hao pin và lag trên máy yếu.
- Chỉ chạy YOLO sau khi người dùng chụp ảnh hoặc chọn ảnh trong máy.
- Ảnh đầu vào model luôn được resize về `640x640`.
- Chế độ `có ít lá trong ảnh`: đưa nguyên ảnh vào YOLO.
- Chế độ `có nhiều lá trong ảnh`: chia ảnh thành 4 ô, resize từng ô về `640x640`, rồi đưa từng ô vào YOLO.
- Khi chọn nhiều ảnh, xử lý xong ảnh nào thì lưu và hiện kết quả ảnh đó ngay.
- Kết quả được lưu trong kho ảnh nội bộ của app.

## Tích hợp model sau khi train

Sau khi train xong YOLOv11, export model sang NCNN và đặt file vào:

```text
app/src/main/assets/yolo11_tomato.param
app/src/main/assets/yolo11_tomato.bin
```

File nhãn hiện có ở:

```text
app/src/main/assets/labels.txt
```

Lớp `NcnnYoloDetector` đã tách sẵn native bridge. Khi thêm thư viện native `tomato_yolo_ncnn`, bridge cần trả về mảng detection theo format:

```text
[classId, confidence, left, top, right, bottom, ...]
```

Trong đó tọa độ box là pixel trên ảnh input `640x640`.

## Build

Mở thư mục này bằng Android Studio, hoặc build bằng Gradle wrapper:

```powershell
.\gradlew.bat :app:assembleDebug --offline
```

APK debug sau khi build nằm ở:

```text
app/build/outputs/apk/debug/app-debug.apk
```
