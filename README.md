# Job Test Project
==========================================

基本資訊(面試用簡易專案)
---
## 設計架構
- **Single Activity + Navigation Component** → 全頁面由 Fragment 組成，透過 Navigation Graph 管理流程
- **MVVM** → ViewModel + StateFlow/SharedFlow 驅動 UI，單向資料流
- **App Architecture** → Modularization 模組化管理
- **Clean Architecture** → Domain / Data / UI 三層分離
    - `domain` → Repository Interface、UseCase、Domain Model
    - `data` → Repository Impl、RemoteDataSource、DataStore
    - `ui` → Activity、Fragment、ViewModel
- **Hilt (DI)** → 依賴注入管理 Network、Repository、DataStore 等元件
- **Coroutine + Flow** → 非同步操作與響應式資料流

## 工具使用
- Map → Osmdroid
- DB → Room
- Preferences → DataStore + Google Tink (AES-GCM 加密)
- Network → Retrofit + OkHttp + Moshi
- Log → Timber
- Memory Leak → LeakCanary


## 模組分層

- **Core 工具 類**
  - `core:common` → 共用工具 / 狀態 / 權限 / Logger
  - `core:domain` → Repository / UseCase / Domain Model，負責業務規則(功能定義)，不直接依賴 Android 或資料實作
  - `core:network` → API 功能
  - `core:datastore` → 本機偏好設定與敏感資料儲存 / 加密儲存
  - `core:common-ui` → 共用 UI 基礎元件 / Base 類 / Dialog / Snack / Loader
  - `core:data` → RepositoryImpl，負責串接 network / database / datastore / controller，負責資料層實作(功能實現)，將資料來源整合後提供給 domain
  - `core:database` → Room DB 功能
  - `core:map` → 地圖顯示 / renderer / tile type
  - `core:location` → GPS 位置取得 / 位置監聽
  - `core:bluetooth` → 藍芽掃描 / 配對裝置
  - `core:sensor` → 感測器清單 / 監聽感測器數值
  - `core:camera` → 相機資訊讀取
  - `core:battery` → 電池資訊讀取
  - `core:device` → 裝置 / 記憶體 / 儲存空間資訊

- **Feature UI 類**
  - `feature:ui_auth` → 登入流程
  - `feature:ui_bluetooth` → 藍芽頁功能
  - `feature:ui_location` → 軌跡紀錄 / 清單 / 地圖
  - `feature:ui_sensor` → 感測器頁功能

- **資料分工**
  - `Android 功能` → Controller / Provider
  - `業務資料` → Repository / DataSource / UseCase
  - `畫面顯示資料` → UiState / UiModel / Mapper
