# Android Mock 控制台 (Demo Debug UI) 实施计划

## 项目概述

为满足路演及研发断点测试，开发一个 Android 原生 Java 应用，通过桌面图标进入主 Activity，提供 Mock Dashboard 用于模拟和覆盖系统底层 API 数据。

---

## 技术栈

| 层级 | 技术选型 |
|------|---------|
| 语言 | Java 11 |
| 最低 SDK | Android 5.0 (API 21) |
| 目标 SDK | Android 11 (API 30) |
| 构建工具 | Gradle (Groovy DSL) - 本地路径 |
| 架构模式 | MVP (Model-View-Presenter) |
| 入口方式 | 桌面图标启动主 Activity |

---

## 项目结构

```
DemoDebugUI/
├── app/
│   ├── src/main/
│   │   ├── java/com/demo/mockdashboard/
│   │   │   ├── MainActivity.java              # 主入口 Activity
│   │   │   ├── model/
│   │   │   │   ├── MockState.java             # Mock 状态模型
│   │   │   │   ├── AudioFile.java             # 音频文件模型
│   │   │   │   └── EnvironmentConfig.java     # 环境配置
│   │   │   ├── ui/
│   │   │   │   ├── MediaControlView.java      # 音频接管区
│   │   │   │   ├── EnvironmentSandboxView.java  # 环境沙盒区
│   │   │   │   └── adapter/
│   │   │   │       └── EnvironmentAdapter.java
│   │   │   ├── presenter/
│   │   │   │   ├── MediaPresenter.java
│   │   │   │   └── EnvironmentPresenter.java
│   │   │   ├── service/
│   │   │   │   ├── AudioPlayerService.java    # 音频播放服务
│   │   │   │   └── MockDataProvider.java      # Mock 数据提供者
│   │   │   ├── util/
│   │   │   │   ├── PermissionHelper.java
│   │   │   │   ├── SharedPreferencesUtil.java
│   │   │   │   ├── AiKeyManager.java          # AiKey 写入管理
│   │   │   │   └── AiLitBusinessInitializer.java  # AiLitBusiness 初始化
│   │   │   ├── constant/
│   │   │   │   └── SettingKeys.java           # AiKey 常量定义
│   │   │   └── contract/
│   │   │       └── MockContract.java          # MVP 契约接口
│   │   ├── res/
│   │   │   ├── layout/
│   │   │   │   ├── activity_main.xml
│   │   │   │   ├── layout_media_control.xml
│   │   │   │   └── layout_environment_sandbox.xml
│   │   │   ├── values/
│   │   │   │   ├── colors.xml
│   │   │   │   ├── strings.xml
│   │   │   │   ├── styles.xml
│   │   │   │   └── dimens.xml
│   │   │   ├── drawable/
│   │   │   │   ├── bg_panel_rounded.xml
│   │   │   │   ├── ic_play.xml
│   │   │   │   ├── ic_pause.xml
│   │   │   │   └── ic_upload.xml
│   │   │   └── xml/
│   │   │       └── network_security_config.xml
│   │   └── AndroidManifest.xml
│   └── build.gradle
├── libs/
│   ├── aiConfigContract_1.0_20260317.jar      # AiKey 配置契约
│   └── aiLitBiz_8.0_20260317.jar              # AiLitBusiness SDK
├── gradle/
│   └── wrapper/
│       └── gradle-wrapper.properties
├── build.gradle
├── settings.gradle
└── gradle.properties
```

---

## 核心功能模块

### 模块 1: 音频接管区 (Media Control)

**功能清单:**
- [x] 本地上传 .mp3 测试文件 (文件选择器)
- [x] Audio Title 输入框 (手动输入 Metadata)
- [x] 播控组件: 进度条 (SeekBar)
- [x] 播放 [▶] / 暂停 [⏸] 按钮

**关键类:**
- `MediaControlView.java` - 音频控制 UI
- `AudioPlayerService.java` - MediaPlayer 封装
- `AudioFile.java` - 音频文件模型

**实现要点:**
```java
// 音频播放核心逻辑
public class AudioPlayerService extends Service {
    private MediaPlayer mediaPlayer;

    public void play(String filePath) { ... }
    public void pause() { ... }
    public void seekTo(int progress) { ... }
    public int getDuration() { ... }
    public int getCurrentPosition() { ... }
}
```

---

### 模块 2: 环境沙盒区 (Environment Sandbox)

**功能清单:**
- [x] 时空选择: 08:30 / 13:00 / 19:00 / 23:30
- [x] 天气选择: Sunny / Heavy Rain / Snow
- [x] 路况选择: Clear / Severe Congestion
- [x] 语种选择: English / German / French / Spanish

**关键类:**
- `EnvironmentSandboxView.java` - 环境选择 UI
- `EnvironmentConfig.java` - 环境配置模型
- `EnvironmentPresenter.java` - 环境切换逻辑

**枚举定义:**
```java
public enum TimeOfDay { MORNING, NORMAL, EVENING, LATE_NIGHT }
public enum Weather { SUNNY, HEAVY_RAIN, SNOW }
public enum Traffic { CLEAR, SEVERE_CONGESTION }
public enum Language { ENGLISH, GERMAN, FRENCH, SPANISH }
```

---

## 实施步骤

### Phase 1: 项目初始化 (基础框架)

| 步骤 | 任务 | 产出文件 |
|------|------|---------|
| 1.1 | ✅ 创建 Android 项目结构 | `settings.gradle`, `build.gradle` |
| 1.2 | ✅ 配置 AndroidManifest.xml | `AndroidManifest.xml` |
| 1.3 | ✅ 创建基础包结构 | `com.demo.mockdashboard.*` |
| 1.4 | ✅ 实现权限请求工具类 | `PermissionHelper.java` |
| 1.5 | ✅ 集成 aiLitBiz SDK 依赖 | `libs/*.jar` |
| 1.6 | ✅ 初始化 AiLitBusiness | `AiLitBusinessInitializer.java` |

**所需权限:**
```xml
<uses-permission android:name="android.permission.FOREGROUND_SERVICE" />
```

**Gradle 配置 (如需使用本地 Gradle 分发包):**
```properties
# gradle/wrapper/gradle-wrapper.properties
# 将 distributionUrl 指向本地分发包路径
distributionUrl=file:/C:/Users/admin/Desktop/myAI/DemoDebugUI/gradle/gradle-7.6-bin.zip
```

**依赖配置 (build.gradle):**
```groovy
android {
    compileSdkVersion 30
    buildToolsVersion "30.0.3"
    
    defaultConfig {
        minSdkVersion 21
        targetSdkVersion 30
    }
}

dependencies {
    // aiLitBiz SDK 依赖
    implementation files('libs/aiConfigContract_1.0_20260317.jar')
    implementation files('libs/aiLitBiz_8.0_20260317.jar')
    // 其他依赖
    implementation 'androidx.appcompat:appcompat:1.6.1'
    implementation 'com.google.android.material:material:1.9.0'
}
```

**AiLitBusiness 初始化 (参考文档: car.aispeech.com/docs/ailitbiz):**
```java
public class AiLitBusinessInitializer {
    public static void init(Application application) {
        // 参考: http://car.aispeech.com/docs/ailitbiz/1.%20Getting%20Started/1.4%20%E5%88%9D%E5%A7%8B%E5%8C%96.html
        // 初始化 AiLitBusiness
        AiLitBusiness.initialize(application);
    }
}
```

---

### Phase 2: 音频接管区

| 步骤 | 任务 | 产出文件 |
|------|------|---------|
| 2.1 | ✅ 创建音频播放服务 | `AudioPlayerService.java` |
| 2.2 | ✅ 实现文件选择功能 | `MediaControlView.java` |
| 2.3 | ✅ 实现播控 UI | `layout_media_control.xml` |
| 2.4 | ✅ 实现 MediaPlayer 封装 | `AudioPlayerService.java` |

---

### Phase 3: 环境沙盒区 (双重写入)

| 步骤 | 任务 | 产出文件 |
|------|------|---------|
| 3.1 | ✅ 定义枚举模型 | `EnvironmentConfig.java` |
| 3.2 | ✅ 实现环境选择 UI | `EnvironmentSandboxView.java` |
| 3.3 | ✅ 创建环境布局 | `layout_environment_sandbox.xml` |
| 3.4 | ✅ 实现环境切换逻辑 | `EnvironmentPresenter.java` |
| 3.5 | ✅ 实现 SharedPreferences 读写 | `SharedPreferencesUtil.java` |
| 3.6 | ✅ 实现 AiKey 写入接口 | `AiKeyManager.java` |
| 3.7 | ✅ 实现界面刷新加载逻辑 | `EnvironmentSandboxView.java` |

**实现要点:**
```java
// EnvironmentPresenter.java - 环境切换双重写入
public class EnvironmentPresenter {
    public void onEnvironmentChanged(EnvironmentConfig config) {
        // 1. 写入 SharedPreferences (本地持久化)
        saveToSharedPreferences(config);

        // 2. 通过 AiKey 写入 (跨进程通信)
        saveToAiKey(config);
    }

    private void saveToSharedPreferences(EnvironmentConfig config) {
        SharedPreferences prefs = context.getSharedPreferences("mock_config", Context.MODE_PRIVATE);
        prefs.edit()
            .putString("time_of_day", config.getTimeOfDay().name())
            .putString("weather", config.getWeather().name())
            .putString("traffic", config.getTraffic().name())
            .putString("language", config.getLanguage().name())
            .apply();
    }

    private void saveToAiKey(EnvironmentConfig config) {
        try {
            JSONObject json = new JSONObject();
            json.put("time_of_day", config.getTimeOfDay().name());
            json.put("weather", config.getWeather().name());
            json.put("traffic", config.getTraffic().name());
            json.put("language", config.getLanguage().name());

            AiLitBusiness.getSettingManager().setString(
                SettingKeys.SPEECH_CINFO_CONFIG,
                json.toString()
            );
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }
}

// EnvironmentSandboxView.java - 界面刷新加载
public class EnvironmentSandboxView extends LinearLayout {
    @Override
    protected void onFinishInflate() {
        super.onFinishInflate();
        loadConfigFromSharedPreferences();
    }

    private void loadConfigFromSharedPreferences() {
        SharedPreferences prefs = getContext().getSharedPreferences("mock_config", Context.MODE_PRIVATE);
        // 读取并赋值给控件
        String timeOfDay = prefs.getString("time_of_day", "NORMAL");
        String weather = prefs.getString("weather", "SUNNY");
        String traffic = prefs.getString("traffic", "CLEAR");
        String language = prefs.getString("language", "ENGLISH");

        spinnerTimeOfDay.setSelection(getTimeOfDayIndex(timeOfDay));
        spinnerWeather.setSelection(getWeatherIndex(weather));
        spinnerTraffic.setSelection(getTrafficIndex(traffic));
        spinnerLanguage.setSelection(getLanguageIndex(language));
    }
}
``` |

---

### Phase 4: 主入口与集成

| 步骤 | 任务 | 产出文件 |
|------|------|---------|
| 4.1 | ✅ 实现 MainActivity | `MainActivity.java` |
| 4.2 | ✅ 权限检查与引导 | `PermissionHelper.java` |
| 4.3 | ✅ 样式美化 | `styles.xml`, `colors.xml` |

---

## UI 设计规范

### 颜色方案
```xml
<color name="panel_background">#E6FFFFFF</color>  <!-- 半透明白 -->
<color name="panel_accent">#FF6200EE</color>       <!-- 主题紫色 -->
<color name="text_primary">#DE000000</color>       <!-- 主文字 -->
<color name="text_secondary">#8A000000</color>     <!-- 次文字 -->
<color name="divider">#1F000000</color>            <!-- 分割线 -->
```

### 尺寸规范
```xml
<dimen name="panel_width">320dp</dimen>
<dimen name="panel_corner_radius">16dp</dimen>
<dimen name="section_padding">16dp</dimen>
```

---

## 验证方案

### 功能测试清单

| 模块 | 测试项 | 预期结果 |
|------|--------|---------|
| 主入口 | 桌面图标启动 | 正常进入主 Activity |
| 音频 | 上传 mp3 | 文件加载成功 |
| 音频 | 播放/暂停 | 状态切换正常 |
| 音频 | 进度条拖动 | Seek 功能正常 |
| 环境 | 切换时空 | 状态更新 |
| 环境 | 切换天气 | 状态更新 |
| 环境 | 切换路况 | 状态更新 |
| 环境 | 切换语种 | 状态更新 |

### 构建验证
```bash
# Debug 构建
./gradlew assembleDebug

# 安装到设备
adb install app/build/outputs/apk/debug/app-debug.apk
```

---

## 关键文件清单

| 优先级 | 文件路径 | 说明 |
|--------|---------|------|
| P0 | `app/build.gradle` | 项目配置 + SDK 依赖 |
| P0 | `AndroidManifest.xml` | 清单文件 |
| P0 | `MainActivity.java` | 主入口 Activity |
| P0 | `AiLitBusinessInitializer.java` | AiLitBusiness 初始化 |
| P0 | `AiKeyManager.java` | AiKey 写入管理 |
| P1 | `MediaControlView.java` | 音频控制 UI |
| P1 | `EnvironmentSandboxView.java` | 环境沙盒 UI (含加载逻辑) |
| P1 | `SettingKeys.java` | AiKey 常量定义 |
| P2 | `AudioPlayerService.java` | 音频播放服务 |
| P2 | `PermissionHelper.java` | 权限工具类 |
| P2 | `EnvironmentPresenter.java` | 环境切换逻辑 (双重写入) |

---

## 预估工作量

| 阶段 | 任务数 |
|------|--------|
| Phase 1: 项目初始化 (含 SDK 集成) | 6 |
| Phase 2: 音频接管区 | 4 |
| Phase 3: 环境沙盒区 (双重写入) | 7 |
| Phase 4: 主入口与集成 | 3 |
| **总计** | **20 个主要任务** |

### 新增任务说明

| 任务 | 说明 |
|------|------|
| 1.5 集成 aiLitBiz SDK | 将 aiConfigContract.jar 和 aiLitBiz.jar 添加到项目依赖 |
| 1.6 初始化 AiLitBusiness | 参考 car.aispeech.com 文档完成 SDK 初始化 |
| 3.5 SharedPreferences 读写 | 实现本地持久化存储和界面加载 |
| 3.6 AiKey 写入接口 | 通过 AiLitBusiness.getSettingManager().setString() 写入 |
| 3.7 界面刷新加载逻辑 | 从 SharedPreferences 读取并赋值给控件 |

---

## 数据接口设计

### 环境沙盒输出 (双重写入机制)

环境沙盒配置采用**双重写入机制**：SharedPreferences + AiKey

#### 1. 数据写入流程

```
用户选择环境配置
    ↓
写入 SharedPreferences (本地持久化)
    ↓
界面刷新时从 SharedPreferences 读取并赋值给控件
    ↓
同时通过 AiKey 写入 (跨进程通信)
    ↓
外部 DDS 服务通过 AiKeys.subscribeKeyChange() 监听变化
```

#### 2. SharedPreferences 写入

```java
// SharedPreferences 文件仅用于本地持久化
// 路径: /data/data/com.demo.mockdashboard/shared_prefs/mock_config.xml

// 写入示例
SharedPreferences prefs = getSharedPreferences("mock_config", MODE_PRIVATE);
Editor editor = prefs.edit();
editor.putString("time_of_day", "MORNING");      // MORNING/NORMAL/EVENING/LATE_NIGHT
editor.putString("weather", "SUNNY");             // SUNNY/HEAVY_RAIN/SNOW
editor.putString("traffic", "CLEAR");             // CLEAR/SEVERE_CONGESTION
editor.putString("language", "ENGLISH");          // ENGLISH/GERMAN/FRENCH/SPANISH
editor.apply();

// 界面刷新时读取并赋值给控件
private void loadConfigToUI() {
    SharedPreferences prefs = getSharedPreferences("mock_config", MODE_PRIVATE);
    String timeOfDay = prefs.getString("time_of_day", "NORMAL");
    String weather = prefs.getString("weather", "SUNNY");
    String traffic = prefs.getString("traffic", "CLEAR");
    String language = prefs.getString("language", "ENGLISH");

    // 赋值给对应的控件
    spinnerTimeOfDay.setSelection(getTimeOfDayIndex(timeOfDay));
    spinnerWeather.setSelection(getWeatherIndex(weather));
    spinnerTraffic.setSelection(getTrafficIndex(traffic));
    spinnerLanguage.setSelection(getLanguageIndex(language));
}
```

#### 3. AiKey 写入 (跨进程通信)

```java
// 依赖: aiConfigContract_1.0_20260317.jar, aiLitBiz_8.0_20260317.jar

// 写入示例
private void saveToAiKey(String key, String value) {
    AiLitBusiness.getSettingManager().setString(key, value);
}

// 环境配置写入 AiKey (JSON 格式)
private void updateEnvironmentConfig(EnvironmentConfig config) {
    try {
        JSONObject json = new JSONObject();
        json.put("time_of_day", config.getTimeOfDay().name());
        json.put("weather", config.getWeather().name());
        json.put("traffic", config.getTraffic().name());
        json.put("language", config.getLanguage().name());

        // 写入到 SettingKeys.SPEECH_CINFO_CONFIG
        AiLitBusiness.getSettingManager().setString(
            SettingKeys.SPEECH_CINFO_CONFIG,
            json.toString()
        );
    } catch (JSONException e) {
        e.printStackTrace();
    }
}
```

#### 4. AiKey 读取逻辑 (外部 DDS 服务)

```java
// DDS 服务端监听 AiKey 变化
private void initCinfoSubscribe() {
    AiKeys.subscribeKeyChange(new OnKeyChangedListener() {
        @Override
        public void onKeyChanged(String changedKey, String newValue) {
            AILog.d(TAG, "cinfoKeyChanged: newValue=" + newValue);
            try {
                ContextIntent intent = new ContextIntent();
                JSONObject jsonObject = new JSONObject(newValue);
                Iterator<String> iterator = jsonObject.keys();
                boolean isProductContext = false;

                while (iterator.hasNext()) {
                    String key = iterator.next();
                    String value = jsonObject.optString(key);
                    switch (key) {
                        case "skillid":
                            intent.setSkillId(value);
                            break;
                        case "option":
                            intent.setOption(value);
                            break;
                        case "isProductContext":
                            if ("true".equals(value) || "enable".equals(value)) {
                                isProductContext = true;
                            }
                            break;
                        case "aispeechLLM":
                            intent.addKeyValue(key, jsonObject.optJSONObject(key));
                            break;
                        default:
                            intent.addKeyValue(key, value);
                            break;
                    }
                }

                if (isProductContext) {
                    if(DdsDynamicSwitch.getInstance().isEnableMultiDm()){
                        MultiTopicSubscriberHelp.getInstance().updateProductContext(intent);
                    } else {
                        DDSProxy.getDds().getAgent().updateProductContext(intent);
                    }
                } else {
                    if(DdsDynamicSwitch.getInstance().isEnableMultiDm()){
                        MultiTopicSubscriberHelp.getInstance().updateSkillContext(intent);
                    } else {
                        DDSProxy.getDds().getAgent().updateSkillContext(intent);
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }, SettingKeys.SPEECH_CINFO_CONFIG);
}
```

### SettingKeys 常量定义

```java
public class SettingKeys {
    // 环境配置相关
    public static final String SPEECH_CINFO_CONFIG = "speech_cinfo_config";

    // 环境配置字段
    public static final String TIME_OF_DAY = "time_of_day";
    public static final String WEATHER = "weather";
    public static final String TRAFFIC = "traffic";
    public static final String LANGUAGE = "language";
}
```

---

## 备注

- Android 10+ 需要处理 Scoped Storage，音频文件访问需要适配
- 环境配置本地持久化使用 `MODE_PRIVATE`，跨进程通信通过 AiKey 完成
- **AiLitBusiness SDK 初始化**必须在 Application 或 MainActivity 的 onCreate 中完成，参考: http://car.aispeech.com/docs/ailitbiz/1.%20Getting%20Started/1.4%20%E5%88%9D%E5%A7%8B%E5%8C%96.html
- **AiKey 写入**使用 `AiLitBusiness.getSettingManager().setString(SettingKeys.KEY_NAME, KEY_VALUE)` 方法
- **环境配置双重写入**: SharedPreferences (本地持久化 + 界面加载) + AiKey (跨进程通信给 DDS 服务)
- **Gradle 配置**: 使用本地 Gradle 路径 `file:/C:/Users/admin/Desktop/myAI/DemoDebugUI/gradle`
- **目标 SDK**: API 30 (Android 11)
- 依赖的 jar 包位于 `libs/` 目录:
  - `aiConfigContract_1.0_20260317.jar` - AiKey 配置契约
  - `aiLitBiz_8.0_20260317.jar` - AiLitBusiness SDK
