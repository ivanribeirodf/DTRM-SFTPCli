# DTRM-SFTPCli - AI Coding Agent Instructions

## Project Overview
Maven-based Java 17 CLI application for bidirectional SFTP file transfers with DATAPREV's B2B server. Supports scheduled downloads, manual uploads, progress monitoring, and configurable retry logic.

## Architecture

### Core Components
- **Application.java**: Entry point with dual-mode execution (`DOWNLOAD`, `UPLOAD`, `BOTH`). Handles config file resolution via CLI args, env vars (`SFTP_CONFIG_FILE`), or system properties before falling back to classpath `application.properties`.
- **SftpService**: JSch-based SFTP operations with automatic retry, progress tracking via `myProgressMonitor`, and remote directory creation.
- **FileService**: Local filesystem operations with date-stamped directory structure (`data-YYYY-MM-DD/arquivos/`).
- **AppConfig**: Apache Commons Configuration wrapper for properties loading from filesystem or classpath.

### Package Structure
```
DatoferumCli/
├── Application.java           # CLI entry point
├── config/AppConfig.java      # Properties loader
├── model/SftpConfig.java      # Config POJO
├── service/
│   ├── SftpService.java       # SFTP operations (JSch)
│   └── FileService.java       # Local file management
├── util/
│   ├── myProgressMonitor.java # JSch progress callback
│   └── ProgressBar.java       # Console progress display
└── test/ConfigTest.java       # Manual config validator
```

## Key Workflows

### Build & Run
```bash
# Compile and package with dependencies
mvn clean package

# Run with default config (application.properties in classpath)
java -jar target/sftp-downloader-1.0.0.jar

# Run with custom config
java -jar target/sftp-downloader-1.0.0.jar path/to/config.properties

# Test configuration loading
mvn exec:java -Dexec.mainClass="DatoferumCli.test.ConfigTest"
```

### Configuration Priority
1. CLI argument: `java -jar app.jar config.properties`
2. Environment variable: `SFTP_CONFIG_FILE`
3. System property: `-Dsftp.config.file`
4. Classpath default: `application.properties`

## Project-Specific Conventions

### Directory Patterns
- **Download**: `{local.baseDirectory}/data-YYYY-MM-DD/arquivos/` (auto-created daily)
- **Upload**: `{local.uploadSourceDirectory}` or `{local.baseDirectory}/upload/`
- **Backup**: `{upload.backupDirectory}` (created when `upload.backupBeforeUpload=true`)

### Configuration Properties
- All SFTP settings prefixed with `sftp.*` (host, port, credentials, timeouts)
- Upload-specific settings under `upload.*` (filePattern, deleteAfterUpload, backupDirectory)
- Application behavior under `app.*` (mode, dailyExecution, executionTime)
- Retry logic: `local.maxRetries` and `local.retryDelay` (milliseconds)

### Error Handling Patterns
- Services return `boolean` for success/failure (never throw from main flows)
- Retry logic embedded in `SftpService.downloadFiles()` and `uploadFiles()` with exponential backoff
- Exit code 1 on any operation failure (checked in `Application.main()`)
- All exceptions logged via SLF4J/Logback before graceful degradation

### SFTP Operation Details
- **Progress Monitoring**: Custom `myProgressMonitor` updates `ProgressBar` during transfers
- **Remote Directory Creation**: `createRemoteDirectory()` builds paths recursively if missing
- **File Patterns**: Upload supports glob patterns (`*.zip`) converted to regex for matching
- **Connection Management**: Sessions/channels always closed in `finally` blocks

## Dependencies
- **JSch 0.1.55**: SFTP client (no StrictHostKeyChecking by default)
- **Commons Configuration 1.10**: Properties file parsing
- **Logback 1.2.11**: SLF4J logging implementation
- **Maven Shade Plugin**: Uber JAR with `com.sftpdownloader.SftpDownloaderApplication` main class (note: manifest mismatch with actual package `DatoferumCli`)

## Testing & Debugging
- **ConfigTest.java**: Standalone utility to validate property loading without SFTP connection
- **Javadoc Generation**: `mvn javadoc:javadoc` outputs to `target/site/apidocs/` (copied to `src/main/resources/reports/apidocs/`)
- **Backup Folder**: Contains legacy `DatoferumCli-v0/` implementation for reference

## Common Pitfalls
- **Package Naming Mismatch**: POM specifies `com.sftpdownloader` but code uses `DatoferumCli` - maintain current structure
- **Windows Path Escaping**: Config uses double backslashes (`d:\\temp\\DATAPREV`) - preserve when editing properties
- **Portuguese Logging**: All logger messages in Portuguese - maintain language consistency
- **Date Formatting**: Uses `yyyy-MM-dd` format for directory names (not `yyyyMMdd`)
- **Progress Monitor**: Set file size before transfer via `myProgressMonitor.setTotalSize()` or init callback fails

## Extending the Codebase
- **New Config Properties**: Add to `application.properties`, update `AppConfig` getter, and add `SftpConfig` field if SFTP-related
- **Additional Operations**: Extend `SftpService` with new methods following retry pattern (see `uploadFiles()`)
- **New Modes**: Update `AppConfig.getAppMode()` validation and `Application.main()` execution branching
