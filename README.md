# 字间 · TypeSpace

完全离线的轻量 26 键中文拼音输入法，支持雾凇拼音精选词库、英语、符号、候选联想及本地学习。

## 下载与安装

从本仓库的 [Releases](../../releases) 下载 APK。这是面向旧设备的测试构建，并非应用商店正式发布；实际兼容性可能因系统版本而异。

Android 8.0+；安装后在系统设置启用输入法。GPL-3.0，含上游字词库与构建脚本。

## 隐私与安全

发布内容不含个人云盘账号、密码、签名私钥、个人书籍或音乐。联网功能仅在你提供账户后使用你的云库。请仅访问有权访问的内容。

## 许可证

GPL-3.0；原始词库、上游许可证及可重建词库的脚本均随源码提供。

---

# 字间输入法 / TypeSpace 1.0.1

A lightweight native Android 8+ offline 26-key Chinese pinyin IME for XZ1. It includes full pinyin, abbreviation candidates, simple sentence segmentation, next-word suggestions, local learned candidate frequency, English, number/symbol pages, explicit clipboard/edit commands, key repeat, height/theme/vibration options. It has no internet or storage permission and does not collect keystrokes from other applications. Password fields are ASCII/symbol only, with no prediction, learning or clipboard reading. Users explicitly enable the Android input method and select it through the OS.

## Lexicon

Selected Simplified Chinese rows from [iDvel/rime-ice](https://github.com/iDvel/rime-ice) `cn_dicts/8105.dict.yaml` and `cn_dicts/base.dict.yaml`, retrieved from the official repository; 98,761 rows including complete selected character readings and 90,000 most frequent base entries. The original source YAMLs, upstream GPL-3.0 and credits are included. build_dict.py selects/deduplicates entries and creates the indexed read-only SQLite DB, with a handful of original app-name phrases. No bundled third-party keyboard engine, native library or proprietary dictionary. This source distribution and app are GPL-3.0; see LICENSE and bundled DICT-CREDITS.txt/DICT-LICENSE.txt. The stock system Chinese font renders candidates; there is no bundled font.

Original dictionary SHA256:
- 8105.dict.yaml: 1f9a42b91dea6982baee2551981780271aeffd78876662b9c9f324e56b37b120
- base.dict.yaml: 1de30492140ebe050d221f29af612f8ec3c1e8045487c8777c89c131c8e715cb

## Build
Run `python3 build_dict.py` before Gradle app:assembleDebug (Android SDK 35, AGP 8.7.3). Alternatively use Android SDK build-tools 34.0.0 aapt2 compile/link with asset directory, ECJ 3.38.0 Java8, d8 API26, zipalign, apksigner. Do not include a signing key in source; reuse the same private keystore for upgrades. The read-only SQLite database is generated from the included source YAML and script, not included as a duplicate binary in this archive. OfflineTest uses the dictionary exported to TSV; it verifies common real candidates, abbreviations, compound sentence generation, partial pinyin, local learning isolation and duplicate candidates. Real keyboard interaction and device-specific latency require Android-device testing.

## 1.0.1
Keep the 18dp composition strip reserved when idle, typing, choosing candidates, predicting and deleting. Its text is single-line; empty state uses INVISIBLE rather than GONE. Candidate updates no longer change ordinary Chinese keyboard height. Explicit mode changes or manual candidate expansion still may change height.
