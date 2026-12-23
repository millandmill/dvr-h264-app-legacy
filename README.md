# DVR-old สำหรับ Android

<p align="center">
  <img src="https://raw.githubusercontent.com/millandmill/dvr-h264-app-legacy/refs/heads/main/android-app/icon-app.png" alt="icon-app" width="200">
</p>

# Screenshot

<p align="center">
  <img src="https://raw.githubusercontent.com/millandmill/dvr-h264-app-legacy/refs/heads/main/screenshot/01.png" alt="Screenshot01" width="280">
  <img src="https://raw.githubusercontent.com/millandmill/dvr-h264-app-legacy/refs/heads/main/screenshot/02.png" alt="Screenshot02" width="280">
</p>


แอปดูภาพ DVR/NVR สำหรับ Android 8 ขึ้นไป ใช้ parser และ native decoder พร้อมหน้าตาที่อ้างอิงจากภาพตัวอย่าง โปรเจกต์นี้เป็นแอปแยกใน `android-app` และไม่ใช้ Google Mobile Services (GMS)

## คุณสมบัติในแอปเวอร์ชันนี้

- แสดงหน้า Splash พื้นหลังสีดำพร้อมรูปจาก `android-app/icon-app.png` ระหว่างเริ่มแอป
- ตั้งชื่ออุปกรณ์, IP/Domain, **Media Port**, ชื่อผู้ใช้ และรหัสผ่าน
- เลือกจำนวนช่องสูงสุด 1, 4, 8 หรือ 16 ช่อง และเปลี่ยนช่องจากหน้าดูภาพ
- ดูภาพสดทีละช่อง และค้นหา/เล่นรายการบันทึกย้อนหลังจาก DVR ผ่าน parser
- ถ่ายภาพนิ่งเป็น JPEG ลงคลังภาพส่วนกลางใน `Pictures/DVR-old`
- เมื่อมีข้อมูล DVR ที่บันทึกไว้ แอปจะเริ่มเล่นกล้อง 2 โดยอัตโนมัติเมื่อเปิดแอป
- ปัดซ้าย/ขวาบนปุ่มเลือกกล้อง หรือใช้ปุ่มลูกศร เพื่อสลับระหว่างกล้อง 1–8 และ 9–16
- บันทึกสตรีมที่กำลังดูเป็นไฟล์ `.dvr` ของแอป และเปิดไฟล์นั้นย้อนหลังในแอป
- เข้ารหัสรหัสผ่านที่เก็บในเครื่องด้วย Android Keystore (AES-GCM)
- เลือก parser อัตโนมัติตาม Media Port ที่รู้จัก หรือบังคับใช้ parser สำหรับ DVR รุ่นเก่า

### ค่าเริ่มต้นของแอป

คลาส [DeviceConfig.java](android-app/app/src/main/java/com/dvrold/viewer/DeviceConfig.java) กำหนดค่าเริ่มต้นของการตั้งค่าอุปกรณ์เมื่อแอปยังไม่มีค่าที่ผู้ใช้บันทึกไว้ ได้แก่ ชื่ออุปกรณ์ `DVR-old`, IP/Domain ว่าง, Media Port `34567`, username `admin`, password ว่าง, จำนวนช่อง `16` และไม่บังคับใช้ parser สำหรับอุปกรณ์รุ่นเก่า ค่าเหล่านี้เป็นเพียงค่าเริ่มต้นของแอป ไม่ใช่ข้อมูลรับรองหรือค่าที่ใช้ได้กับ DVR ทุกเครื่อง

หลังผู้ใช้กด **Save** แอปจะอ่านค่าที่บันทึกไว้จากเครื่องแทนค่าเริ่มต้น ดังนั้นการแก้ `DeviceConfig.java` จะไม่เขียนทับการตั้งค่าที่บันทึกอยู่แล้วในโทรศัพท์ แอปเริ่มเล่นกล้อง 2 โดยอัตโนมัติเมื่อมีข้อมูล DVR; หากกำหนดจำนวนช่องไว้เพียง 1 ช่อง จะเริ่มที่กล้อง 1

### การเลือก parser ตาม Media Port

เมื่อไม่เลือก **Only Support old device** แอปเลือก parser ตามพอร์ตตาม logic:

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
- การบันทึกในเครื่องเป็น container เฉพาะของ DVR-old (`.dvr`) ไม่ใช่ MP4; ภาพนิ่งเป็น JPEG ในคลังภาพส่วนกลาง `Pictures/DVR-old` และยังอยู่หลังถอนการติดตั้งแอป
- การค้นหา/เล่นย้อนหลังจากอุปกรณ์ขึ้นกับความเข้ากันได้ของ parser, Media Port และ firmware ของ DVR; ยังต้องทดสอบกับอุปกรณ์จริง
- แอปนี้ใช้ `AllStreamParser` และไม่อ้างว่ารองรับ DVR ทุกยี่ห้อหรือทุกรุ่น

## เครื่องมือสำหรับ build

- Android Studio รุ่นที่รองรับ Android Gradle Plugin 8.10.1
- JDK 17
- Android SDK Platform 35 และ Android Build Tools
- Gradle 8.14.5 (ใช้ build configuration ปัจจุบัน)

เปิดโฟลเดอร์ `android-app` ใน Android Studio แล้วรอ Gradle Sync ให้เสร็จก่อน build

## Build เป็นไฟล์ APK สำหรับทดสอบ

โปรเจกต์นี้มี build variant เดียวคือ `legacyParser`. ใน Android Studio เลือก variant `legacyParserDebug` แล้วเลือก **Build > Build Bundle(s) / APK(s) > Build APK(s)** ไฟล์ debug APK จะอยู่ที่:

`android-app/app/build/outputs/apk/legacyParser/debug/app-legacyParser-debug.apk`

หากมี Gradle 8.14.5 อยู่ใน PATH สามารถ build จาก PowerShell ที่โฟลเดอร์หลักของ repository ด้วย:

```powershell
gradle -p .\android-app assembleLegacyParserDebug
```

APK นี้ใช้ target API 22 สำหรับทดสอบแบบ sideload บน Android 8–13 เท่านั้น; Android อาจแสดงคำเตือน native libraries เนื่องจากไฟล์ `.so` เดิมมี text relocations; อย่าเผยแพร่และอย่าใช้บน Android 14 ขึ้นไป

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

ถ้า Terminal เปิดอยู่ในโฟลเดอร์ `android-app` ให้ใช้คำสั่งติดตั้งนี้:

```powershell
adb install -r .\app\build\outputs\apk\legacyParser\debug\app-legacyParser-debug.apk
```

### เก็บ Log อัตโนมัติบนคอมพิวเตอร์ผ่าน ADB

ไม่ต้องกดปุ่มส่งในแอป: ต่อโทรศัพท์ด้วย USB, ยืนยันว่า `adb devices` แสดงสถานะ `device`, แล้วใน VS Code เลือก **Terminal > Run Task... > Capture DVR-old logs to PC over ADB** ก่อนลองเปิดวิดีโอ (ถ้าแอปเด้งไปแล้ว ก็เริ่ม task ทันทีเพื่อดึงเหตุการณ์ล่าสุดจาก logcat) task จะเขียน Log ลง `android-app/logs/dvr-old-adb.log` ระหว่างที่ทำงาน กด **Ctrl+C** ใน Terminal เพื่อหยุดจับ Log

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

---

# DVR-old for Android (English)

DVR/NVR viewer for Android 8 and later. The app uses the parser and native decoder and is maintained as a standalone project in `android-app`. Google Mobile Services (GMS) is not required.

## Features

- Show a splash screen with a black background and the image from `android-app/icon-app.png` while the app starts.
- Configure the device name, IP/domain, **Media Port**, username, and password.
- Choose up to 1, 4, 8, or 16 channels.
- View one live channel at a time and search or play DVR recordings through the parser.
- Save still images as JPEG files in the shared photo collection at `Pictures/DVR-old`.
- Automatically start Camera 2 when the app opens if DVR settings have been saved. If only one channel is configured, Camera 1 is selected.
- Swipe left or right across a camera button, or use the arrow buttons, to switch between cameras 1–8 and 9–16.
- Record the current stream in the app-specific `.dvr` format and play it back in the app.
- Encrypt the locally stored password with Android Keystore (AES-GCM).
- Automatically select a parser for recognized Media Ports, or force the parser for older DVRs.

## Default device settings

[DeviceConfig.java](android-app/app/src/main/java/com/dvrold/viewer/DeviceConfig.java) defines the initial settings used when no saved settings exist: device name `DVR-old`, blank IP/domain, Media Port `34567`, username `admin`, blank password, 16 channels, and no forced legacy-device parser. These are app defaults, not credentials or settings guaranteed to work with every DVR.

After the user presses **Save**, the app uses the settings saved on the device; changing `DeviceConfig.java` does not overwrite existing saved settings. Once a DVR is configured, the app starts Camera 2 automatically on launch (or Camera 1 when the configured channel count is one).

## Parser selection by Media Port

Unless **Only Support old device** is selected, the app chooses a parser using this mapping:

| Media Port | Parser type |
|---:|---:|
| 34567 | 4 |
| 37777 | 7 |
| 8000 | 8 |
| 8101 | 2 |
| 5800 | 29 |
| Other ports | 0 |

Some older DVRs may use a port also used by newer models and may be assigned the wrong parser. If connection fails, open **Device Detail**, select **Edit**, enable **Only Support old device**, and press **Save**. The setting applies to the next connection; restarting the app is not required.

## Requirements and limitations

- Minimum Android version: API 26 (Android 8).
- The bundled native parser supports only the `armeabi` ARM 32-bit ABI. The device must support 32-bit ARM apps; Android x86/x86_64 emulators and 64-bit-only devices are not supported.
- The bundled `libAllStreamParser.so` contains text relocations, which Android rejects when an app targets API 23 or later. Therefore, the only available build is `legacyParser`, targeting API 22 for sideload testing on Android 8–13. Android may show a native-library warning for the legacy `.so` files. The app ID is `com.dvrold.viewer.legacy`; configure the DVR again after installing this separate app. Android 14 and later require native libraries rebuilt from source with `-fPIC`.
- The channel selector supports up to 16 channels, but the live-view screen displays one stream at a time.
- The app stores one DVR configuration. Managing multiple DVRs and PTZ controls are not available.
- Local recordings use DVR-old’s `.dvr` container, not MP4. Still images are saved in the shared `Pictures/DVR-old` photo folder and remain after uninstalling the app.
- Remote search and playback depend on parser, Media Port, and DVR firmware compatibility and should be tested with the actual device.
- This app uses `AllStreamParser` and does not claim compatibility with every DVR brand or model.

## Build tools

- Android Studio with support for Android Gradle Plugin 8.10.1
- JDK 17
- Android SDK Platform 35 and Android Build Tools
- Gradle 8.14.5 for the current build configuration

Open the `android-app` folder in Android Studio and wait for Gradle Sync to finish.

## Build a test APK

The project has one build variant: `legacyParser`. In Android Studio, select `legacyParserDebug`, then choose **Build > Build Bundle(s) / APK(s) > Build APK(s)**. The debug APK is written to:

`android-app/app/build/outputs/apk/legacyParser/debug/app-legacyParser-debug.apk`

From PowerShell at the repository root, if Gradle 8.14.5 is on `PATH`, run:

```powershell
gradle -p .\android-app assembleLegacyParserDebug
```

This target-API-22 APK is for sideload testing on Android 8–13 only. Do not distribute it or use it on Android 14 and later.

### Build from VS Code

1. Open the repository root (`dvr-h264-app-legacy`) in VS Code, not just `android-app`.
2. Select **Terminal > Run Task... > Build DVR-old Android APK** to build `legacyParserDebug`.
3. Wait for `BUILD SUCCESSFUL`. The APK is saved in the variant’s output folder.

The task uses Gradle 8.14.5 from the current Windows user’s Gradle cache. On another computer, install Gradle 8.14.5 and update the task’s `command` in `.vscode/tasks.json`, or use `gradle` if it is on `PATH`.

## Build a signed APK

In Android Studio, choose **Build > Generate Signed Bundle / APK... > APK**:

1. Create or select a keystore and enter the signing details.
2. Select the `legacyParserRelease` build variant.
3. Select **Create** to build the signed APK.
4. Keep the keystore and its password secure. Losing them prevents updates signed with the same key.

Do not commit a keystore, its password, or DVR credentials to the repository.

## Install and test on a physical phone

### Using Android Studio

1. Enable **Developer options** and **USB debugging** on the phone.
2. Connect the phone and approve the USB debugging prompt.
3. Select the phone in Android Studio and press **Run** to build, install, and launch the app.
4. Enter the IP/domain, Media Port, and account for a DVR you are authorized to access. After saving, the app automatically starts Camera 2 when available.

### Using VS Code and ADB

1. Enable **USB debugging**, connect the phone, and approve **Allow USB debugging**.
2. In the VS Code terminal, check that `adb devices` lists the phone as `device`. If several devices are connected, leave only the target phone connected or specify its serial with `adb -s <serial>`.
3. Select **Terminal > Run Task... > Install DVR-old on connected phone**. This task builds and installs `legacyParserDebug`.
4. Select **Launch DVR-old on connected phone**.
5. Ensure Android SDK Platform-Tools are on VS Code’s `PATH`; restart VS Code after changing `PATH` if needed.

Commands for a VS Code terminal at the repository root:

```powershell
adb devices
adb install -r .\android-app\app\build\outputs\apk\legacyParser\debug\app-legacyParser-debug.apk
adb shell am start -n com.dvrold.viewer.legacy/com.dvrold.viewer.SplashActivity
```

If the terminal is in `android-app`, use this install command:

```powershell
adb install -r .\app\build\outputs\apk\legacyParser\debug\app-legacyParser-debug.apk
```

### Capture logs over ADB

Connect the phone, confirm `adb devices` reports `device`, then select **Terminal > Run Task... > Capture DVR-old logs to PC over ADB** before reproducing a video issue. The task writes logs to `android-app/logs/dvr-old-adb.log`; press **Ctrl+C** in the terminal to stop capture.

The filtered log contains parser/decoder events, Java errors, and Android crashes. The app does not log the IP/domain, Media Port, username, or password. Review logs before sharing them.

### Troubleshoot `device unauthorized`

`unauthorized` means the phone has not approved this computer for ADB:

1. Unlock the phone and reconnect a data-capable USB cable.
2. Make sure **Developer options > USB debugging** is enabled; select **File transfer (MTP)** if available.
3. Approve **Allow USB debugging?** on the phone. On a personal computer, you may select **Always allow from this computer**.
4. Run `adb devices` again and wait for the status to become `device` before installing.
5. If the prompt does not appear, use **Revoke USB debugging authorizations**, toggle USB debugging off and on, reconnect, and approve the RSA prompt.
6. If needed, run `adb kill-server` followed by `adb start-server`, try another USB port/cable, or install the phone manufacturer’s Windows USB driver.

Do not delete `adbkey` as a first step. Once ADB reports `device`, install the APK by specifying its path; `adb install -r` without an APK path cannot install anything.

### Install an APK manually

1. Copy `app-legacyParser-debug.apk` to the phone.
2. If prompted, allow installation from that source in Android Settings.
3. Open the APK and confirm installation.
4. If installation succeeds but connection fails, verify 32-bit ARM support, the Media Port, network access to the DVR, and account permissions.

## File locations

- `.dvr` recordings: `Android/data/com.dvrold.viewer.legacy/files/Movies/DVR-old/`
- Gallery JPEG images: `Pictures/DVR-old/` in the phone’s shared photo storage.

Some Android file managers hide `Android/data`. Use the system file manager or Android Studio Device Explorer to access that folder.
