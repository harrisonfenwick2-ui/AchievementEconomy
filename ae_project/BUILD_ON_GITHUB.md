# Build Achievement Economy without installing Gradle on your PC

This project includes a GitHub Actions workflow at `.github/workflows/build.yml`.

1. Create a GitHub repository and upload the contents of this project (including the hidden `.github` folder).
2. Open the repository's **Actions** tab.
3. Select **Build Fabric Mod**.
4. Click **Run workflow**.
5. When the run finishes, open it and download the artifact named `AchievementEconomy-Fabric-1.21.11`.
6. Open the downloaded artifact ZIP. The mod JAR will be inside.

The workflow builds using Java 21 and Gradle 8.14.3. The first build is still a compatibility test; if compilation fails, the Actions log will show the error.
