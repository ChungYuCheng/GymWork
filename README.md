# GymWork

四天分化訓練（Push／Legs／Pull／胸＋肩，依課表順序循環，不限定星期）的健身菜單記錄 App。
Kotlin + Jetpack Compose + Room，資料全部存在手機本地。

## 功能
- **首頁**：自動帶出「下一次要練的課表」（依課表順序循環，完成後輪到下一日）（組數 × 次數範圍、目前 KG、上次紀錄），並依雙重漸進提示是否加重。
- **訓練紀錄**：預填重量與上次次數，可改 KG／次數／RIR、加減組；完成後自動更新菜單的目前重量。
- **動作要點**：點動作可看示意圖、要點、歷史紀錄與重量趨勢圖。
- **紀錄**：歷次訓練列表，可點入編輯或刪除。
- **菜單**：新增／移除／排序動作，修改組數、次數、重量、加重幅度；也能新增動作與編輯要點。

## 建置與安裝
```bash
./gradlew assembleDebug testDebugUnitTest
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

無線偵錯（手機：開發人員選項 → 無線偵錯）：
```bash
adb pair <IP>:<配對埠> <配對碼>   # 只需第一次
adb connect <IP>:<連線埠>
```

## 替換動作示意圖
目前圖片為 placeholder。把圖片放到 `app/src/main/res/drawable/`，檔名用 `ex_<key>`
（例如 `ex_chest_press.webp`），key 見 `app/src/main/java/com/gymwork/app/data/db/SeedData.kt`。
App 找到同名圖檔就會自動顯示，不需改程式。
