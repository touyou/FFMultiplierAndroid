pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "FFMultiplier"
include(":app")

// CodeQL は Gradle の依存キャッシュごとビルドキャッシュを戻すため、コンパイルが FROM-CACHE になると
// 抽出器がソースを 1 行も見られず解析が失敗する。CodeQL のビルド中だけローカルのビルドキャッシュを切る。
buildCache {
    local {
        isEnabled = System.getenv("CODEQL_EXTRACTOR_JAVA_ROOT") == null
    }
}
