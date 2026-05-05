# Gradle Usage

This project includes a Gradle build (`build.gradle`) alongside the existing Maven files.

Recommended steps to build with Gradle:

1. Generate the Gradle wrapper (one-time):

```bash
gradle wrapper
```

2. Build the project using the wrapper:

```bash
./gradlew build    # Unix/macOS
gradlew.bat build  # Windows
```

Notes:
- `build.gradle` imports the same BOMs and dependencies defined in `pom.xml`.
- If you want to remove Maven support, you can delete `pom.xml`, `mvnw`, and `.mvn/` after verifying Gradle works for your workflows.
