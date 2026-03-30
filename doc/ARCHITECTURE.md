# Mock Dashboard 架构文档

## 1. 项目概述

Mock Dashboard 是一个 Android 调试工具应用，用于模拟 AI 语音助手的环境配置。该应用允许开发者在不更改实际环境的情况下，测试 AI 助手在不同场景下的表现。

### 技术栈

| 技术 | 版本 |
|------|------|
| Android SDK | minSdk 21, targetSdk 30 |
| Java | 11 |
| AndroidX AppCompat | 1.3.1 |
| Material Design | 1.4.0 |
| AI Speech SDK | 8.0 |

---

## 2. 架构设计

### 2.1 架构模式

项目采用 **MVP (Model-View-Presenter)** 架构模式，实现关注点分离和可测试性。

```
┌─────────────────────────────────────────────────────────────┐
│                        UI Layer                              │
│  ┌─────────────────────────────────────────────────────┐    │
│  │              EnvironmentSandboxView                  │    │
│  │  - Spinner: TimeOfDay, Weather, Traffic, Language   │    │
│  └─────────────────────────────────────────────────────┘    │
└─────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────┐
│                     Presenter Layer                          │
│  ┌─────────────────────────────────────────────────────┐    │
│  │              EnvironmentPresenter                    │    │
│  │  - 处理环境变更逻辑                                    │    │
│  │  - 协调数据持久化                                      │    │
│  │  - 调用 AI SDK 配置更新                               │    │
│  └─────────────────────────────────────────────────────┘    │
└─────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────┐
│                      Model Layer                             │
│  ┌──────────────────┐  ┌──────────────────┐                 │
│  │ EnvironmentConfig │  │    MockState     │                 │
│  │ - TimeOfDay       │  │ - isPlaying      │                 │
│  │ - Weather         │  └──────────────────┘                 │
│  │ - Traffic         │                                       │
│  │ - Language        │                                       │
│  └──────────────────┘                                       │
└─────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────┐
│                     Data Layer                               │
│  ┌──────────────────┐  ┌──────────────────┐                 │
│  │SharedPreferencesUtil│ │  AiKeyManager   │                 │
│  │ - 本地持久化       │  │ - AI SDK 配置   │                 │
│  └──────────────────┘  └──────────────────┘                 │
└─────────────────────────────────────────────────────────────┘
```

### 2.2 模块结构

```
com.demo.mockdashboard/
├── contract/           # 契约接口层
│   └── MockContract.java
├── model/              # 数据模型层
│   ├── EnvironmentConfig.java
│   └── MockState.java
├── presenter/          # 表示器层
│   └── EnvironmentPresenter.java
├── service/            # 服务层
│   ├── MockDataProvider.java
│   └── AudioPlayerService.java
├── ui/                 # UI 组件层
│   ├── EnvironmentSandboxView.java
│   └── SimpleSelectionListener.java
└── util/               # 工具类层
    ├── AiLitBusinessInitializer.java
    ├── AiKeyManager.java
    ├── PermissionHelper.java
    └── SharedPreferencesUtil.java
```

---

## 3. 核心组件详解

### 3.1 契约接口 (MockContract)

`MockContract` 定义了 View 和 Presenter 之间的通信契约，采用双接口设计：

```java
public interface MockContract {
    // 媒体播放视图接口
    interface MediaView {
        void showAudioTitle(String title);
        void updatePlayState(boolean isPlaying);
        void updateProgress(int progress, int duration);
    }

    // 媒体播放表示器接口
    interface MediaPresenter {
        void onPickAudioRequested();
        void onPlayPauseRequested();
        void onSeekRequested(int progress);
        void onAudioSelected(AudioFile audioFile);
    }

    // 环境配置视图接口
    interface EnvironmentView {
        void showConfig(EnvironmentConfig config);
    }

    // 环境配置表示器接口
    interface EnvironmentPresenter {
        void onEnvironmentChanged(EnvironmentConfig config);
        EnvironmentConfig loadConfig();
    }
}
```

### 3.2 数据模型 (EnvironmentConfig)

`EnvironmentConfig` 是核心数据模型，包含四种可配置的环境参数：

| 参数 | 类型 | 可选值 |
|------|------|--------|
| TimeOfDay | Enum | MORNING, NORMAL, EVENING, LATE_NIGHT |
| Weather | Enum | SUNNY, HEAVY_RAIN, SNOW |
| Traffic | Enum | CLEAR, SEVERE_CONGESTION |
| Language | Enum | ENGLISH, GERMAN, FRENCH, SPANISH |

```java
// 默认配置
public static EnvironmentConfig defaults() {
    return new EnvironmentConfig(
        TimeOfDay.NORMAL,
        Weather.SUNNY,
        Traffic.CLEAR,
        Language.ENGLISH
    );
}
```

### 3.3 表示器 (EnvironmentPresenter)

`EnvironmentPresenter` 负责：
- 接收 View 层的环境变更事件
- 将配置持久化到 SharedPreferences
- 同步更新 AI SDK 的环境配置

```java
public class EnvironmentPresenter implements MockContract.EnvironmentPresenter {
    private final Context context;
    private final AiKeyWriter aiKeyWriter;

    @Override
    public void onEnvironmentChanged(EnvironmentConfig config) {
        // 1. 本地持久化
        SharedPreferencesUtil.saveEnvironment(context, config);
        // 2. 同步到 AI SDK
        if (aiKeyWriter != null) {
            aiKeyWriter.save(config);
        }
    }
}
```

### 3.4 自定义视图 (EnvironmentSandboxView)

`EnvironmentSandboxView` 是一个自定义 LinearLayout，包含四个 Spinner 控件：

```
┌────────────────────────────────────────┐
│         EnvironmentSandboxView          │
├────────────────────────────────────────┤
│  Time of Day:  [08:30 ▼]               │
│  Weather:       [Sunny ▼]              │
│  Traffic:       [Clear ▼]              │
│  Language:      [English ▼]            │
└────────────────────────────────────────┘
```

**关键特性**：
- 使用 `isBinding` 标志防止循环触发
- 自动加载和绑定已有配置
- 选项变更时自动通知 Presenter

---

## 4. 数据流

### 4.1 环境配置数据流

```
用户操作 Spinner
        │
        ▼
EnvironmentSandboxView.setupListener()
        │
        ▼
EnvironmentPresenter.onEnvironmentChanged()
        │
        ├──▶ SharedPreferencesUtil.saveEnvironment()
        │           │
        │           ▼
        │     SharedPreferences (XML)
        │
        └──▶ AiKeyManager.saveEnvironment()
                    │
                    ▼
              AI Speech SDK
```

### 4.2 配置加载流程

```
Application 启动
        │
        ▼
EnvironmentSandboxView.setPresenter()
        │
        ▼
EnvironmentPresenter.loadConfig()
        │
        ▼
SharedPreferencesUtil.loadEnvironment()
        │
        ▼
EnvironmentSandboxView.bindConfig()
        │
        ▼
更新 Spinner 选中项
```

---

## 5. 依赖关系

### 5.1 外部依赖 (libs/*.jar)

| JAR 包 | 用途 |
|--------|------|
| aiContract_8.0 | AI 语音契约接口 |
| aiEngineJar_8.0 | AI 引擎核心 |
| aiLitBiz_8.0 | AI 业务逻辑 |
| aiLitPro_8.0 | AI 专业版功能 |
| aiLit_8.0 | AI 基础库 |
| aiConfigContract_1.0 | 配置契约 |
| aiUiContract_1.0 | UI 契约 |
| aiTtsPlayService_1.0 | TTS 播放服务 |
| aiuisdk_8.0 | AI UI SDK |

### 5.2 Gradle 依赖

```groovy
dependencies {
    implementation 'androidx.appcompat:appcompat:1.3.1'
    implementation 'com.google.android.material:material:1.4.0'

    // 测试依赖
    testImplementation 'junit:junit:4.13.2'
    testImplementation 'org.robolectric:robolectric:4.11.1'
    testImplementation 'androidx.test:core:1.5.0'
}
```

---

## 6. 测试策略

### 6.1 单元测试

项目使用 **JUnit 4** + **Robolectric** 进行单元测试：

```
app/src/test/java/com/demo/mockdashboard/
├── EnvironmentConfigTest.java      # 模型测试
├── EnvironmentPresenterTest.java   # 表示器测试
└── SharedPreferencesUtilTest.java  # 工具类测试
```

### 6.2 测试示例

```java
@Test
public void presenterWritesAndReadsConfig() {
    Context context = ApplicationProvider.getApplicationContext();
    EnvironmentPresenter presenter = new EnvironmentPresenter(context, config -> {});

    EnvironmentConfig config = new EnvironmentConfig(
        TimeOfDay.MORNING,
        Weather.HEAVY_RAIN,
        Traffic.CLEAR,
        Language.SPANISH
    );

    presenter.onEnvironmentChanged(config);
    EnvironmentConfig loaded = SharedPreferencesUtil.loadEnvironment(context);

    assertEquals(config.getTimeOfDay(), loaded.getTimeOfDay());
    assertEquals(config.getWeather(), loaded.getWeather());
}
```

---

## 7. 扩展指南

### 7.1 添加新的环境参数

1. 在 `EnvironmentConfig` 中添加新的枚举类型和字段
2. 更新 `MockDataProvider` 添加选项数据
3. 在 `EnvironmentSandboxView` 中添加对应的 Spinner
4. 更新 `SharedPreferencesUtil` 的序列化/反序列化逻辑

### 7.2 添加新的功能模块

1. 在 `MockContract` 中定义新的 View/Presenter 接口
2. 创建对应的 Presenter 实现类
3. 创建对应的 View 组件
4. 在 `MainActivity` 中组装各模块

---

## 8. 目录结构总览

```
DemoDebugUI/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/demo/mockdashboard/
│   │   │   │   ├── contract/         # 契约接口
│   │   │   │   ├── model/            # 数据模型
│   │   │   │   ├── presenter/        # 表示器
│   │   │   │   ├── service/          # 后台服务
│   │   │   │   ├── ui/               # UI 组件
│   │   │   │   └── util/             # 工具类
│   │   │   ├── res/
│   │   │   │   ├── drawable/         # 图标资源
│   │   │   │   ├── layout/           # 布局文件
│   │   │   │   └── xml/              # XML 配置
│   │   │   └── AndroidManifest.xml
│   │   └── test/                     # 单元测试
│   └── build.gradle
├── libs/                             # AI SDK 库
├── doc/                              # 文档目录
├── build.gradle
└── settings.gradle
```

---

## 9. 版本历史

| 版本 | 日期 | 变更说明 |
|------|------|----------|
| 1.0 | 2026-03 | 初始版本，支持环境沙盒配置 |

---

*文档由司马迁 (SimaQian) 自动生成*
*生成时间: 2026-03-25*
