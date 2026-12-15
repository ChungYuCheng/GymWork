# GymWork

健身菜單記錄 App：內建 60 個動作、17 套菜單組合（推／拉／腿臀／上肢／全身／專項），每次自由挑一套練，不綁固定順序。
Kotlin + Jetpack Compose + Room，資料全部存在手機本地。

## 功能
- **首頁**：依類型列出所有菜單組合，頂部推薦「最久沒練到的類型」中最久沒練的一套；點進組合可看動作（組數 × 次數範圍、目前 KG、上次紀錄、加重提示）並開始訓練。
- **訓練紀錄**：預填重量與上次次數，可改 KG／次數／RIR、加減組；完成後自動更新所有組合中該動作的目前重量。
- **動作要點**：點動作可看示意圖、要點、歷史紀錄與重量趨勢圖。
- **紀錄**：歷次訓練列表，可點入編輯或刪除。
- **組合編輯**：新增／改名／刪除組合（有訓練紀錄的組合不能刪）；新增／移除／排序動作，依部位篩選動作庫；修改組數、次數、重量、加重幅度；也能新增動作與編輯要點。

## 新增內建內容
內容在 `app/src/main/java/com/gymwork/app/data/db/SeedData.kt`。新增動作或組合時，把 `VERSION` 加 1，
新項目的 `since` 設成新版本；已安裝的 App 下次啟動就會補上（以 key 對應，不覆蓋使用者改過的內容，也不會補回使用者刪掉的組合）。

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

## 動作示意圖
每個內建動作都有示意圖，放在 `app/src/main/res/drawable-nodpi/`，檔名為 `ex_<key>`
（`.png` 或 `.webp`），key 見 `app/src/main/java/com/gymwork/app/data/db/SeedData.kt`。
App 依名稱找圖，找到同名圖檔就會自動顯示，找不到才顯示 placeholder，不需改程式。
新增內建動作時要一併補圖，否則 `SeedDataTest.everyExerciseHasIllustration` 會失敗。

圖片以 Codex CLI 的圖片生成產出，風格統一為：深藍底扁平插畫、同一位穿黑色上衣的男性、
目標肌群以橘紅色標示、1536×1024（3:2）。產新圖時附上任一張既有圖當風格參考即可。
