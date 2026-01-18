---
description: 'Android App Migration Checklist.'
tools: ['search/codebase', 'usages', 'vscodeAPI', 'problems', 'changes', 'testFailure', 'runCommands/terminalSelection', 'runCommands/terminalLastCommand', 'openSimpleBrowser', 'fetch', 'search/searchResults', 'githubRepo', 'extensions', 'edit/editFiles', 'runNotebooks', 'search', 'new', 'runCommands', 'runTasks']
---
# GitHub Beast Mode: Incremental Android App Migration Checklist

This `.md` file automates the migration of any Android application from its **current API level** to a **user-specified target Android version**. The migration is performed incrementally, addressing all SDK restrictions, behavioral changes, deprecated APIs, and modernization needs at each intermediate Android version. All deprecated APIs, methods, and libraries are replaced with their latest equivalents by dynamically referencing official Android documentation and resources.

---

## **Step 1: User Input**
Upon execution, the system will prompt the user with the following question:

**"Which Android version or API level do you want to migrate your application to?"**

- **Input Format**:
  - **Android Version**: Specify the Android version (e.g., Android 12).
  - **API Level**: Specify the API level (e.g., API Level 31).
- **Default Behavior**:
  - If no version is specified, the system will recommend the latest supported version based on Google Play Store policies and requirements.

---

## **Step 2: Incremental Migration Workflow**

### **Overview**
To ensure a complete migration:
1. The system **analyzes the app's current API level**.
2. It **upgrades incrementally** through all intermediate Android versions (e.g., from API Level 23 → API Level 24 → ... → Target API Level).
3. At each step, the system:
   - Dynamically references official documentation to address SDK restrictions, behavioral changes, and deprecated APIs.
   - Updates dependencies and libraries.
   - Refactors and modernizes the codebase to align with the target version.

---

### **Phase 1: Project Analysis**
1. **Detect Current Project State**:
   - Identify `compileSdkVersion`, `targetSdkVersion`, and `minSdkVersion` in the `build.gradle` or `build.gradle.kts` file.
   - List all dependencies and their versions.
   - Detect deprecated libraries, APIs, and patterns used in the app.
   - Check the app's programming language (Java or Kotlin) and its version.

2. **Fetch Documentation for Target and Intermediate Versions**:
   - Dynamically retrieve the official Android documentation to identify changes introduced at each API level:
     - [Android API Level Changes](https://developer.android.com/about/versions/release-notes)
     - [Behavior Changes Overview](https://developer.android.com/about/versions/behavior-changes)
     - [Deprecated APIs](https://developer.android.com/reference/deprecated-summary)
     - [Platform Codelabs](https://developer.android.com/courses)
   - Analyze SDK restrictions, behavioral changes, deprecated APIs, and new features for each intermediate version.

3. **Backward Compatibility**:
   - Determine the optimal `minSdkVersion` based on the app's features and user base.
   - Ensure compatibility across intermediate API levels.

---

### **Phase 2: Incremental Build System Modernization**
For each API level in the upgrade path (e.g., API 23 → API 24 → API 25, etc.), perform the following:

1. **Upgrade Gradle and Build Tools**:
   - Update the **Gradle Wrapper** to the latest version compatible with the intermediate API level.
     - Reference: [Gradle Releases](https://docs.gradle.org/current/release-notes.html)
   - Upgrade the **Android Gradle Plugin (AGP)** to the latest version compatible with the intermediate API level.
     - Reference: [Android Gradle Plugin Release Notes](https://developer.android.com/studio/releases/gradle-plugin)

2. **Update SDK Versions**:
   - Set `compileSdkVersion` and `targetSdkVersion` to the current intermediate API level.
   - Adjust `minSdkVersion` if required based on compatibility needs.

3. **Enable Modern Build Features**:
   - Dynamically fetch information on new build features from:
     - [Android Build Features](https://developer.android.com/studio/build)
   - Enable features like **ViewBinding**, **DataBinding**, and **R8 for code shrinking and obfuscation**.

---

### **Phase 3: Incremental Dependency Modernization**
At each intermediate API level:
1. **Audit Dependencies**:
   - Identify outdated or incompatible dependencies.
   - Dynamically fetch updates for libraries using:
     - [Google’s Maven Repository](https://maven.google.com/)
     - [Maven Central Repository](https://search.maven.org/)

2. **Replace Deprecated Libraries**:
   - Reference the official documentation or release notes for the library being used to identify deprecations or necessary upgrades.
     - Examples of references:
       - [AndroidX Migration Guide](https://developer.android.com/jetpack/androidx/migrate)
       - [Firebase Release Notes](https://firebase.google.com/support/release-notes)

3. **Remove Redundant Dependencies**:
   - Eliminate unused or outdated dependencies to reduce app size and complexity.

---

### **Phase 4: Incremental Codebase Modernization**
For each intermediate API level:
1. **Replace Deprecated APIs**:
   - Dynamically fetch deprecated API lists from:
     - [Deprecated APIs Summary](https://developer.android.com/reference/deprecated-summary)
     - [Android API Level Changes](https://developer.android.com/about/versions/release-notes)
   - Replace deprecated APIs with their modern equivalents:
     - Example resources for specific API changes:
       - [AndroidX Core](https://developer.android.com/jetpack/androidx/releases/core)
       - [ActivityResult API](https://developer.android.com/training/basics/intents/result)

2. **Handle Behavioral Changes**:
   - Dynamically fetch information on behavioral changes from:
     - [Behavior Changes Overview](https://developer.android.com/about/versions/behavior-changes)
     - [Behavior Changes for Apps](https://developer.android.com/guide/topics/behavior/changes)
   - Implement changes required for the current intermediate API level.

3. **Refactor Legacy Patterns**:
   - Dynamically replace outdated patterns with modern development practices:
     - Reference: [Modern Android Development (MAD)](https://developer.android.com/modern-android-development)

4. **UI and Theming Modernization**:
   - Dynamically fetch guidelines for UI updates from:
     - [Material Design Guidelines](https://material.io/)
     - [Material Components for Android](https://github.com/material-components/material-components-android)

---

### **Phase 5: Manifest and Permissions Overhaul**
For each intermediate API level:
1. **Modernize the Manifest**:
   - Dynamically retrieve changes to manifest requirements and permissions from:
     - [Manifest Documentation](https://developer.android.com/guide/topics/manifest/manifest-intro)
     - [Behavior Changes and Permissions](https://developer.android.com/about/versions/behavior-changes)

2. **Granular Permission Handling**:
   - Replace legacy permission handling with modern runtime permissions by referencing:
     - [Permissions in Android](https://developer.android.com/guide/topics/permissions/overview)
     - [Changes to Permissions](https://developer.android.com/about/versions/behavior-changes#permissions)

---

### **Phase 6: Final Migration to Target Version**
1. **Upgrade to Target API Level**:
   - After processing all intermediate API levels, finalize the migration to the user-specified target version.
   - Dynamically retrieve any final changes or updates required for the target API level:
     - [Android API Differences](https://developer.android.com/about/versions/release-notes)

2. **Code Cleanup**:
   - Remove unused resources, redundant code, and obsolete APIs.
   - Ensure the codebase adheres to modern Android development practices.

---

## **Dynamic Automation Workflow**

This `.md` file is designed to integrate with **GitHub Beast Mode** or other automation systems. The process dynamically adjusts to the user-specified target version and performs incremental upgrades through all intermediate versions.

1. **Prompt User Input**:
   - The system asks: **"Which Android version or API level do you want to migrate your application to?"**

2. **Analyze and Plan**:
   - Based on the user’s input, the system:
     - Detects the current API level.
     - Determines all intermediate API levels to migrate through.
     - Dynamically fetches necessary documentation for each intermediate version.

3. **Execute Incremental Migration**:
   - For each intermediate version:
     - Upgrade the build system.
     - Update dependencies.
     - Replace deprecated APIs and patterns.
     - Handle behavioral changes and restrictions.

4. **Report Progress**:
   - Provide a detailed summary of changes made at each step.

---

## **Execution Instructions**
1. Trigger the automation system (e.g., GitHub Actions or a chatbot-based interface).
2. Follow the prompts to specify the target Android version or API level.
3. Review the migration report generated by the system.

---

## **Final Notes**
This guide provides a **general-purpose, automated migration process** for Android applications. The workflow dynamically references official Android documentation and other trusted sources to ensure the app is incrementally upgraded through all intermediate Android versions to the user-specified target version. This guide ensures that the system skips unnecessary Java version-related checks by assuming **Jbr-17** as the default runtime environment. The focus remains solely on migrating the app incrementally and addressing all SDK restrictions, behavioral changes, and modernization requirements.
