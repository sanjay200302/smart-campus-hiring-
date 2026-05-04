# Upgrade Plan: Smart Campus Placement (20260501065259)

- **Generated**: May 1, 2026, 6:52 AM
- **HEAD Branch**: N/A (Git not available)
- **HEAD Commit ID**: N/A (Git not available)

## Available Tools

**JDKs**
- JDK 17.0.19: C:\Program Files\Zulu\zulu-17\bin (current project JDK)
- JDK 17.0.16: C:\Users\ASUS\.jdk\jdk-17.0.16\bin (current project JDK)
- JDK 25: **<TO_BE_INSTALLED>** (required by step 5)

**Build Tools**
- Maven 3.9.6: d:\8th semester books\vtu\smart-campus-placement\apache-maven-3.9.6 (compatible with Java 25)

## Guidelines

> Note: You can add any specific guidelines or constraints for the upgrade process here if needed, bullet points are preferred.

- Target: Latest LTS version (Java 25, released September 2025)
- Minimize disruption to existing functionality
- Ensure comprehensive test coverage before and after upgrade
- Use stable intermediate versions where applicable

## Options

- Working branch: appmod/java-upgrade-20260501065259
- Run tests before and after the upgrade: true

## Upgrade Goals

- **Java**: 17 → 25 (Latest LTS)

## Technology Stack

| Technology/Dependency         | Current | Min Compatible | Why Incompatible/Rationale                                  |
| ----------------------------- | ------- | --------------- | ------------------------------------------------------------ |
| Java                          | 17      | 25              | User requested latest LTS (Java 25, Sept 2025)              |
| Spring Boot                   | 3.1.0   | 3.5.0+          | Spring Boot 3.1.0 (May 2023) predates Java 25 support       |
| Maven                         | 3.9.6   | 3.9.0+          | Maven 3.9.6 already supports Java 25                        |
| maven-compiler-plugin         | 3.8.1   | 3.11.0+         | Older versions cannot compile Java 21+ bytecode             |
| maven-surefire-plugin         | 3.0.0   | 3.1.0+          | 3.1.0+ recommended for Java 17+                             |
| MySQL Connector/J             | 8.0.33  | 8.0.33+         | Already compatible with Java 25                             |
| JJWT                          | 0.11.5  | 0.11.5+         | Compatible with Java 25                                     |
| Commons FileUpload            | 1.5     | 1.5+            | Compatible with Java 25                                     |
| Lombok                        | 1.18.x  | 1.18.x+         | Compatible with Java 25                                     |

## Derived Upgrades

| Derived Upgrade        | From  | To    | Justification                                                            |
| ---------------------- | ----- | ----- | ----------------------------------------------------------------------- |
| Spring Boot            | 3.1.0 | 3.5.x | Stable release with broad Java 17-25 support, proven track record       |
| maven-compiler-plugin  | 3.8.1 | 3.11+ | Required for Java 21+ compilation support                              |
| maven-surefire-plugin  | 3.0.0 | 3.1+  | Recommended for reliable test execution on Java 17+                     |

## Upgrade Steps

- **Step 1: Setup Environment**
  - **Rationale**: Install Java 25 JDK to enable later upgrade steps
  - **Changes to Make**:
    - Install Java 25 from trusted source (Eclipse Adoptium)
    - Verify installation success with `java -version`
  - **Verification**: Command: `java -version`; Expected: JDK 25.x installed successfully

- **Step 2: Setup Baseline**
  - **Rationale**: Establish baseline compilation and test pass rate with current Java 17 configuration before making any upgrades
  - **Changes to Make**:
    - No code changes; compilation and test execution only
  - **Verification**: Command: `mvn clean test-compile && mvn clean test`; JDK: 17; Expected: Compilation SUCCESS, tests PASS

- **Step 3: Upgrade Spring Boot 3.1.0 → 3.5.x**
  - **Rationale**: Spring Boot 3.5.x is stable LTS-track release (released June 2024) with proven support for Java 17-25. Acts as stable intermediate bridge from 3.1.0 to 4.0+.
  - **Changes to Make**:
    - Update Spring Boot version in pom.xml from 3.1.0 to 3.5.x in parent dependency
    - Update maven-compiler-plugin to 3.11.0 (required for Java 21+ support)
    - Update maven-surefire-plugin to 3.1.0+ (recommended for Java 17+)
  - **Verification**: Command: `mvn clean test-compile -q`; JDK: 17; Expected: Compilation SUCCESS

- **Step 4: Upgrade Java Property and Target to Java 25**
  - **Rationale**: Update project configuration to target Java 25, enabling compilation with latest LTS features
  - **Changes to Make**:
    - Update `<java.version>` property from 17 to 25 in pom.xml
    - Verify no deprecated APIs in use (pre-scan done, no issues found)
  - **Verification**: Command: `mvn clean test-compile -q`; JDK: 25; Expected: Compilation SUCCESS

- **Step 5: Final Validation**
  - **Rationale**: Verify all upgrade goals met and achieve Upgrade Success Criteria: 100% test pass rate with Java 25 and Spring Boot 3.5.x
  - **Changes to Make**:
    - No code changes; full test suite execution with target JDK
    - Fix any failing tests iteratively until 100% pass rate achieved
  - **Verification**: Command: `mvn clean test -q`; JDK: 25; Expected: Compilation SUCCESS, 100% test PASS rate

## Key Challenges

- **Spring Boot Major Version Migration**
  - **Challenge**: Spring Boot 3.1.0 predates Java 25 support; requires intermediate upgrade to 3.5.x for compatibility
  - **Strategy**: Use Spring Boot 3.5.x as stable intermediate; comprehensive testing after version bump to catch any breaking changes

- **Build Plugin Updates**
  - **Challenge**: maven-compiler-plugin 3.8.1 does not support Java 21+ bytecode compilation
  - **Strategy**: Upgrade to 3.11+ in Step 3 alongside Spring Boot upgrade; verify compilation immediately

- **Test Suite Compatibility**
  - **Challenge**: Test framework compatibility across Java 17 → 25 jump
  - **Strategy**: Test suite includes Spring Security Test, JUnit 5, Mockito; all support Java 25. Verify in Step 2 (baseline) before proceeding.

---

**Version Control Note**: Git is not available in this project. All changes will remain uncommitted in the working directory. Track step progress in `progress.md`.
