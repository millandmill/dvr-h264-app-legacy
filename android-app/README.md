# DVR-old สำหรับ Android

แอปดูภาพ DVR/NVR สำหรับ Android 8 ขึ้นไป ใช้ parser และ native decoder ที่คัดลอกมาจาก ASee พร้อมหน้าตาที่อ้างอิงจากภาพตัวอย่าง โปรเจกต์นี้เป็นแอปแยกใน `android-app` และไม่ต้องใช้โฟลเดอร์ `code-apk-asee` หรือ Google Mobile Services (GMS)

## คุณสมบัติในแอปเวอร์ชันนี้

- ตั้งชื่ออุปกรณ์, IP/Domain, **Media Port**, ชื่อผู้ใช้ และรหัสผ่าน
- เลือกจำนวนช่องสูงสุด 1, 4, 8 หรือ 16 ช่อง และเปลี่ยนช่องจากหน้าดูภาพ
- ดูภาพสดทีละช่อง และค้นหา/เล่นรายการบันทึกย้อนหลังจาก DVR ผ่าน parser ของ ASee
- ถ่ายภาพนิ่งเป็น JPEG ลงคลังภาพส่วนกลางใน `Pictures/DVR-old`
- บันทึกสตรีมที่กำลังดูเป็นไฟล์ `.dvr` ของแอป และเปิดไฟล์นั้นย้อนหลังในแอป
- เข้ารหัสรหัสผ่านที่เก็บในเครื่องด้วย Android Keystore (AES-GCM)
- เลือก parser อัตโนมัติตาม Media Port ที่รู้จัก หรือบังคับใช้ parser สำหรับ DVR รุ่นเก่า

### ค่าเริ่มต้นของแอป

คลาส [DeviceConfig.java](app/src/main/java/com/dvrold/viewer/DeviceConfig.java) กำหนดค่าเริ่มต้นของการตั้งค่าอุปกรณ์เมื่อแอปยังไม่มีค่าที่ผู้ใช้บันทึกไว้ ได้แก่ ชื่ออุปกรณ์ `DVR-old`, IP/Domain ว่าง, Media Port `34567`, username `admin`, password ว่าง, จำนวนช่อง `16` และไม่บังคับใช้ parser สำหรับอุปกรณ์รุ่นเก่า ค่าเหล่านี้เป็นเพียงค่าเริ่มต้นของแอป ไม่ใช่ข้อมูลรับรองหรือค่าที่ใช้ได้กับ DVR ทุกเครื่อง

หลังผู้ใช้กด **Save** แอปจะอ่านค่าที่บันทึกไว้จากเครื่องแทนค่าเริ่มต้น ดังนั้นการแก้ `DeviceConfig.java` จะไม่เขียนทับการตั้งค่าที่บันทึกอยู่แล้วในโทรศัพท์

### การเลือก parser ตาม Media Port

เมื่อไม่เลือก **Only Support old device** แอปเลือก parser ตามพอร์ตตาม logic ที่ถอดจาก ASee:

| Media Port | Parser type |
|---:|---:|
| 34567 | 4 |
| 37777 | 7 |
| 8000 | 8 |
| 8101 | 2 |
| 5800 | 29 |
| พอร์ตอื่น | 0 |

DVR รุ่นเก่าบางรุ่นอาจใช้พอร์ตเดียวกับรุ่นใหม่และถูกเลือก parser ผิด หากเชื่อมต่อไม่ได้ ให้เปิดหน้า **Device Detail**, กด **Edit**, เลือก **Only Support old device**, แล้วกด **Save** การตั้งค่ามีผลกับการเชื่อมต่อครั้งถัดไป ไม่จำเป็นต้องออกจากแอปแล้วเปิดใหม่

## ข้อกำหนดและข้อจำกัด

- Android ขั้นต่ำ API 26 (Android 8)
- native parser ในชุดนี้มีเฉพาะ ABI `armeabi` แบบ ARM 32-bit ต้องใช้โทรศัพท์/แท็บเล็ตที่รองรับแอป ARM 32-bit; Android x86/x86_64 emulator และอุปกรณ์ 64-bit-only ใช้ native parser ชุดนี้ไม่ได้
- ไฟล์ `libAllStreamParser.so` ที่แนบมามี text relocations; Android ปฏิเสธไลบรารีนี้เมื่อแอป target API 23 ขึ้นไป ดังนั้น build ที่มีให้ใช้มีเพียง `legacyParser` ซึ่ง target API 22 สำหรับทดสอบแบบ sideload บน Android 8–13 เท่านั้น แอปติดตั้งด้วย package `com.dvrold.viewer.legacy` และต้องตั้งค่า DVR ใหม่; Android 14 ขึ้นไปต้องใช้ native parser ที่ rebuild จาก source ด้วย `-fPIC`
- แม้หน้าเลือกจำนวนช่องกำหนดได้สูงสุด 16 แต่หน้าดูภาพแสดงสตรีมทีละช่อง ไม่ใช่ภาพ 16 ช่องพร้อมกัน
- รุ่นนี้จัดเก็บการตั้งค่าอุปกรณ์ไว้หนึ่งชุด ยังไม่มีรายการจัดการ DVR หลายเครื่อง และยังไม่มีปุ่มควบคุม PTZ ในหน้าจอ
- การบันทึกในเครื่องเป็น container เฉพาะของ DVR-old (`.dvr`) ไม่ใช่ MP4; ภาพนิ่งเป็น JPEG ที่บันทึกลงคลังภาพส่วนกลางใน `Pictures/DVR-old` และยังอยู่หลังถอนการติดตั้งแอป
- การค้นหา/เล่นย้อนหลังจากอุปกรณ์ขึ้นกับความเข้ากันได้ของ ASee parser, Media Port และ firmware ของ DVR; ยังต้องทดสอบกับอุปกรณ์จริง
- แอปนี้ใช้ ASee `AllStreamParser` ไม่ใช่ Glnk SDK และไม่อ้างว่ารองรับ DVR ทุกยี่ห้อหรือทุกรุ่น

## เครื่องมือสำหรับ build

- Android Studio รุ่นที่รองรับ Android Gradle Plugin 8.10.1
- JDK 17
- Android SDK Platform 35 และ Android Build Tools
- Gradle 8.14.5 (ใช้ build configuration ปัจจุบัน)

เปิดโฟลเดอร์ `android-app` ใน Android Studio แล้วรอ Gradle Sync ให้เสร็จก่อน build

## Build เป็นไฟล์ APK สำหรับทดสอบ

โปรเจกต์นี้มี build variant เดียวคือ `legacyParser`. ใน Android Studio เลือก variant `legacyParserDebug` แล้วเลือก **Build > Build Bundle(s) / APK(s) > Build APK(s)** ไฟล์ debug APK จะอยู่ที่:

`app/build/outputs/apk/legacyParser/debug/app-legacyParser-debug.apk`

หากมี Gradle 8.14.5 อยู่ใน PATH สามารถ build จาก PowerShell ที่โฟลเดอร์หลักของ repository ด้วย:

```powershell
gradle -p .\android-app assembleLegacyParserDebug
```

APK นี้ใช้ target API 22 สำหรับทดสอบแบบ sideload บน Android 8–13 เท่านั้น; อย่าเผยแพร่และอย่าใช้บน Android 14 ขึ้นไป

### Build จาก VS Code

1. เปิดโฟลเดอร์หลักของ repository (`dvr-h264-app-legacy`) ใน VS Code ไม่ใช่เปิดเฉพาะโฟลเดอร์ `android-app`
2. เลือก **Terminal > Run Task... > Build DVR-old Android APK** เพื่อ build variant `legacyParserDebug`
3. รอข้อความ `BUILD SUCCESSFUL`; ไฟล์ APK จะอยู่ในโฟลเดอร์ตาม variant ที่เลือก

Task นี้เรียกใช้ Gradle 8.14.5 ที่อยู่ใน Gradle cache ของเครื่อง Windows ปัจจุบัน หากใช้คอมพิวเตอร์เครื่องอื่น ให้ติดตั้ง/ดาวน์โหลด Gradle 8.14.5 แล้วแก้ path ใน `command` ของ task **Build DVR-old Android APK** ใน `.vscode/tasks.json` ให้ตรงกับเครื่องนั้น หรือแก้ `command` เป็น `gradle` หาก Gradle อยู่ใน `PATH` หาก VS Code ยังไม่พบ task ให้เปิดโฟลเดอร์หลักของ repository (`dvr-h264-app-legacy`) เป็น workspace แล้วเลือก **Terminal > Run Task...**

## Build APK สำหรับแจกจ่าย

ใน Android Studio เลือก **Build > Generate Signed Bundle / APK... > APK** แล้ว:

1. สร้างหรือเลือก keystore และกรอกข้อมูล signing
2. เลือก build variant `legacyParserRelease`
3. กด **Create** เพื่อ build signed APK
4. เก็บ keystore และรหัสผ่านไว้อย่างปลอดภัย หากสูญหายจะอัปเดตแอปที่ลงชื่อด้วย keystore เดิมไม่ได้

อย่าใส่ keystore, รหัสผ่าน keystore หรือ credentials ของ DVR ลงใน repository

## ติดตั้งและทดสอบบนโทรศัพท์จริง

### วิธีผ่าน Android Studio

1. เปิด **Developer options** และเปิด **USB debugging** บนโทรศัพท์
2. ต่อโทรศัพท์เข้าคอมพิวเตอร์ และยืนยันข้อความอนุญาต USB debugging บนโทรศัพท์
3. ใน Android Studio เลือกโทรศัพท์จากรายการอุปกรณ์ แล้วกด **Run** เพื่อ build, install และเปิดแอป
4. กรอก IP/Domain, Media Port, บัญชี และจำนวนช่องของ DVR ที่คุณมีสิทธิ์ใช้ จากนั้นเริ่มเลือกช่องเพื่อดูภาพ

### ติดตั้งและเปิดแอปจาก VS Code

1. เปิด **Developer options** และเปิด **USB debugging** บนโทรศัพท์ ต่อสาย USB แล้วกดยืนยัน **Allow USB debugging**
2. เปิด Terminal ใน VS Code แล้วตรวจว่าพบโทรศัพท์ด้วย `adb devices` (หากมีหลายอุปกรณ์ ให้เหลือโทรศัพท์เป้าหมายเพียงเครื่องเดียว หรือระบุ serial ด้วย `adb -s <serial>`)
3. เลือก **Terminal > Run Task... > Install DVR-old on connected phone**; task จะ build APK แล้วติดตั้ง variant `legacyParserDebug`
4. เปิดแอปด้วย **Launch DVR-old on connected phone**
5. ตรวจให้ `adb` จาก Android SDK Platform-Tools อยู่ใน `PATH` ของ VS Code หากยังเรียก `adb` ไม่ได้ ให้เพิ่มโฟลเดอร์ `platform-tools` ของ Android SDK ลงใน `PATH` แล้วเปิด VS Code ใหม่

คำสั่งทำงานผ่าน Terminal ใน VS Code ได้เช่นกัน เมื่อ `adb` อยู่ใน PATH:

```powershell
adb devices
adb install -r .\android-app\app\build\outputs\apk\legacyParser\debug\app-legacyParser-debug.apk
adb shell am start -n com.dvrold.viewer.legacy/com.dvrold.viewer.SplashActivity
```

ถ้า Terminal เปิดอยู่ในโฟลเดอร์ `android-app` ให้ใช้ path นี้:

```powershell
adb install -r .\app\build\outputs\apk\legacyParser\debug\app-legacyParser-debug.apk
```

### เก็บ Log อัตโนมัติบนคอมพิวเตอร์ผ่าน ADB

ไม่ต้องกดปุ่มส่งในแอป: ต่อโทรศัพท์ด้วย USB, ยืนยันว่า `adb devices` แสดงสถานะ `device`, แล้วใน VS Code เลือก **Terminal > Run Task... > Capture DVR-old logs to PC over ADB** ก่อนลองเปิดวิดีโอ (ถ้าแอปเด้งไปแล้ว ก็เริ่ม task ทันทีเพื่อดึงเหตุการณ์ล่าสุดจาก logcat) task จะเขียน Log ลง [dvr-old-adb.log](logs/dvr-old-adb.log) ระหว่างที่ทำงาน กด **Ctrl+C** ใน Terminal เพื่อหยุดจับ Log

Log มีเหตุการณ์ parser/decoder, ข้อผิดพลาด Java และ Android crash ที่เลือกกรองไว้; IP/Domain, Media Port, username และ password จะไม่ถูกบันทึกในข้อความจากแอป ไฟล์ Log ถูกยกเว้นจาก Git และควรตรวจดูเนื้อหาก่อนส่งต่อ

### แก้ปัญหา `device unauthorized`

ข้อความ `unauthorized` หมายถึงโทรศัพท์ยังไม่ได้อนุญาตคอมพิวเตอร์เครื่องนี้ผ่าน ADB ให้ทำตามนี้:

1. ปลดล็อกหน้าจอโทรศัพท์ คงหน้าจอไว้ แล้วถอด/เสียบสาย USB ใหม่ ใช้สายที่ส่งข้อมูลได้
2. ตรวจว่า **Developer options > USB debugging** เปิดอยู่ และเลือกโหมด USB เป็น **File transfer (MTP)** หากมีตัวเลือก
3. เมื่อมีหน้าต่าง **Allow USB debugging?** บนโทรศัพท์ ให้เลือก **Allow** (เลือก **Always allow from this computer** ได้ถ้าเป็นเครื่องส่วนตัว)
4. รัน `adb devices` อีกครั้ง สถานะของ serial ต้องเปลี่ยนเป็น `device` ก่อนติดตั้ง APK
5. ถ้าไม่มีหน้าต่างอนุญาต ให้เข้า Developer options แล้วกด **Revoke USB debugging authorizations** จากนั้นปิด/เปิด USB debugging, เสียบสายใหม่ และกดยืนยัน RSA prompt
6. ถ้ายังไม่พบ prompt ให้รัน `adb kill-server` แล้ว `adb start-server`, เปลี่ยนพอร์ต/สาย USB หรือ ติดตั้ง USB driver ของผู้ผลิตโทรศัพท์บน Windows แล้วลองใหม่

อย่าลบไฟล์ `adbkey` ด้วยตนเองในขั้นแรก เพราะเป็นกุญแจที่ ADB ใช้จดจำคอมพิวเตอร์ เมื่อสถานะเป็น `device` แล้วจึงติดตั้งโดยระบุไฟล์ APK เช่น `adb install -r .\android-app\app\build\outputs\apk\legacyParser\debug\app-legacyParser-debug.apk` (เมื่ออยู่ที่ repository root) หรือ `adb install -r .\app\build\outputs\apk\legacyParser\debug\app-legacyParser-debug.apk` (เมื่ออยู่ใน `android-app`); คำสั่ง `adb install -r` ที่ไม่มี path ไฟล์ APK ยังติดตั้งไม่ได้

### วิธีติดตั้ง APK ด้วยตนเอง

1. คัดลอก `app-legacyParser-debug.apk` ไปยังโทรศัพท์
2. อนุญาตการติดตั้งแอปจากแหล่งที่ใช้ในหน้า Android Settings หากระบบร้องขอ
3. เปิด APK และกดยืนยันติดตั้ง
4. หากติดตั้งได้แต่เชื่อมต่อไม่ได้ ให้ตรวจสอบก่อนว่าโทรศัพท์รองรับ ARM 32-bit, Media Port ถูกต้อง, เครือข่ายเข้าถึง DVR ได้ และบัญชีมีสิทธิ์ใช้งาน

## ตำแหน่งไฟล์ในเครื่อง

- วิดีโอ `.dvr`: `Android/data/com.dvrold.viewer.legacy/files/Movies/DVR-old/`
- ภาพ JPEG ในคลังภาพ: `Pictures/DVR-old/` (โฟลเดอร์สาธารณะของรูปภาพในเครื่อง)

Android บางรุ่นซ่อนโฟลเดอร์ `Android/data`; เปิดดูได้ผ่านตัวเลือกจัดการไฟล์ของระบบหรือดึงไฟล์ผ่าน Android Studio Device Explorer
