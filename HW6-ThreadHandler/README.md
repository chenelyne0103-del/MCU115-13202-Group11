# HW6 — ThreadHandler and Circular Progress Bar with Music

## Android Studio
解壓縮後開啟本資料夾（settings.gradle 所在位置），使用 JDK 17、Android SDK 34，等待 Gradle Sync，選擇 Android 6.0 以上模擬器或手機，按 Run。

## 展示方式
1. Start 分頁選「選擇背景音樂」，選擇你擁有或有使用權的本機音檔（若用模擬器，可先將自己的音檔傳入模擬器 Downloads）。
2. 按 Start，進入 Progress 分頁顯示「準備中…」，約 5 秒後開始進度 0–100%，若選了音檔便播放；切換 Result 顯示「工作中」。
3. 完成時兩頁同步顯示「背景工作結束」，圓形進度 100%，音樂停止。
4. 再次 Start，在準備中或工作中滑回 Start 按 Cancel，確認 Progress 和 Result 同步顯示「背景工作中斷」，音樂停止且百分比不再上升。

老師題目原始碼是 Kotlin；此版用 Java、AndroidX ViewPager2、一個 Activity、三個 Fragment、HandlerThread、共享 ViewModel/LiveData。示範時間可在 WorkViewModel 的 PREPARE_MS / STEP_MS 調整。本專案不附第三方音樂，利用 Android 檔案選擇器選擇有使用權音檔；沒有音檔時工作仍可測試，音樂功能須選音檔才能測試。
