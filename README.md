# Spring Batch 批次處理範例專案

## 專案概述

這是一個使用 Spring Boot 和 Spring Batch 框架建立的批次處理示範應用程式。此專案展示如何從 CSV 檔案讀取客戶資料，處理資料，並將其批次寫入 MySQL 資料庫。

## 功能特色

- **CSV 檔案讀取**: 從 CSV 檔案中讀取客戶資料
- **資料處理**: 使用自訂的 CustomerProcessor 處理客戶資料
- **批次寫入**: 將處理後的資料批次寫入 MySQL 資料庫
- **REST API**: 提供 REST 端點觸發批次作業
- **非同步處理**: 支援多執行緒批次處理以提高效能

## 技術架構

- **Java 21**: 使用最新的 Java LTS 版本
- **Spring Boot 3.4.0**: 提供應用程式框架和自動配置
- **Spring Batch**: 批次處理框架
- **Spring Data JPA**: 資料持久層
- **MySQL**: 關聯式資料庫
- **Maven**: 專案建置工具

## 專案結構

```
src/
├── main/
│   ├── java/
│   │   └── com/javatechie/spring/batch/
│   │       ├── BatchProcessingDemoApplication.java    # 主應用程式類別
│   │       ├── config/
│   │       │   ├── CustomerProcessor.java             # 資料處理器
│   │       │   └── SpringBatchConfig.java             # Batch 配置
│   │       ├── controller/
│   │       │   └── JobController.java                 # REST 控制器
│   │       ├── entity/
│   │       │   └── Customer.java                      # 客戶實體類別
│   │       └── repository/
│   │           └── CustomerRepository.java            # 資料存取層
│   └── resources/
│       ├── application.properties                     # 應用程式配置
│       └── customers.csv                              # 範例 CSV 資料
```

## 環境需求

- Java 21 或以上版本
- MySQL 8.0 或以上版本
- Maven 3.6 或以上版本

## 安裝與設定

### 1. 複製專案

```bash
git clone <repository-url>
cd spring-batch-example
```

### 2. 資料庫設定

在 MySQL 中建立資料庫：

```sql
CREATE DATABASE batch;
```

### 3. 配置檔案設定

修改 `src/main/resources/application.properties` 檔案中的資料庫連線設定：

```properties
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
spring.datasource.url=jdbc:mysql://localhost:3306/batch
spring.datasource.username=root
spring.datasource.password=your_password
```

### 4. 編譯與執行

```bash
# 編譯專案
mvn clean compile

# 執行應用程式
mvn spring-boot:run
```

應用程式將在 `http://localhost:9191` 上啟動。

## API 使用方式

### 觸發批次作業

使用 POST 請求觸發批次處理作業：

```bash
curl -X POST http://localhost:9191/jobs/importCustomers
```

此 API 會啟動批次作業，讀取 `customers.csv` 檔案中的資料並將其匯入到 `CUSTOMERS_INFO` 資料表中。

## 批次處理流程

1. **讀取階段**: `FlatFileItemReader` 從 CSV 檔案讀取客戶資料
2. **處理階段**: `CustomerProcessor` 處理每筆客戶資料（可加入驗證或轉換邏輯）
3. **寫入階段**: `RepositoryItemWriter` 將資料批次寫入 MySQL 資料庫

## 資料庫表結構

應用程式會自動建立 `CUSTOMERS_INFO` 資料表，包含以下欄位：

- `CUSTOMER_ID` (主鍵)
- `FIRST_NAME` (名字)
- `LAST_NAME` (姓氏)
- `EMAIL` (電子郵件)
- `GENDER` (性別)
- `CONTACT` (聯絡電話)
- `COUNTRY` (國家)
- `DOB` (出生日期)

## 設定說明

### 批次配置重點

- **Chunk Size**: 設定為每次處理 10 筆記錄
- **Task Executor**: 使用 `SimpleAsyncTaskExecutor` 進行非同步處理
- **Transaction Management**: 每個 chunk 作為一個交易處理

### CSV 檔案格式

CSV 檔案應包含以下欄位（第一行為標題）：

```csv
id,firstName,lastName,email,gender,contactNo,country,dob
```

## 測試

執行單元測試：

```bash
mvn test
```

## 監控與日誌

- 應用程式會在控制台顯示 SQL 執行日誌
- Spring Batch 提供作業執行狀態和統計資訊
- 可透過 Spring Boot Actuator 進行健康檢查和監控

## 擴展功能

此專案可進一步擴展以包含：

- 多種檔案格式支援（Excel、JSON 等）
- 資料驗證和錯誤處理
- 作業排程功能
- 效能監控和警告
- 分散式批次處理

## 疑難排解

### 常見問題

1. **資料庫連線失敗**: 檢查 MySQL 服務是否啟動，以及連線參數是否正確
2. **檔案找不到**: 確認 `customers.csv` 檔案位於 `src/main/resources/` 目錄下
3. **記憶體不足**: 調整 JVM 記憶體設定或減少 chunk size
