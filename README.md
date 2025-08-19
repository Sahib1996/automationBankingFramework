# Banking Automation – Hybrid Test Framework

A **Hybrid Test Automation Framework** for a demo banking app using **Java 11, Selenium WebDriver 4, TestNG, Maven, ExtentReports, Apache POI, and Log4j**.  
Implements **Page Object Model (POM)** + **Data-Driven (Excel)** with shared utilities and a **BaseClass** for driver, logging, and reporting. Ready for **CLI** and **Jenkins**.

## Highlights
- POM-based page abstractions + reusable utilities
- Data-driven tests via Apache POI (Excel)
- ExtentReports HTML reporting with screenshots on failures
- Log4j logging to file
- **CI-ready:** trigger via Jenkins to build with Maven, run tests, and publish reports automatically

## Tech Stack
- **Language:** Java 11  
- **Build:** Maven  
- **Tests:** TestNG (suites via `TestNG.xml`)  
- **UI Automation:** Selenium WebDriver 4  
- **Reporting:** ExtentReports (config via `exten-config.xml`)  
- **Data:** Apache POI Excel (e.g., `LoginData.xlsx`)  
- **Logging:** Log4j (`log4j.properties`)  

## Project Structure
automationBankingFramework/
├─ pom.xml
├─ TestNG.xml
├─ exten-config.xml
├─ log4j.properties
├─ Configuration/
│ └─ config.properties # baseUrl, browser, creds, waits, etc.
├─ Drivers/ # (optional) driver binaries if not using Selenium Manager
├─ Screenshots/ # failure screenshots
├─ logs/ # log files
├─ src/
│ └─ test/java/
│ ├─ com.inetbanking.pageObjects/
│ │ ├─ AddCustomerPage.java
│ │ └─ LoginPage.java
│ ├─ com.inetbanking.testCases/
│ │ ├─ AddCustomerTest.java
│ │ ├─ BaseClass.java
│ │ ├─ LoginDDT.java
│ │ └─ LoginTest.java
│ ├─ com.inetbanking.testData/
│ │ └─ LoginData.xlsx
│ └─ com.inetbanking.utilities/
│ ├─ ReadConfig.java
│ ├─ Reporting.java
│ └─ XLUtils.java
└─ test-output/


## Tests & Pages
- **Page Objects** (`com.inetbanking.pageObjects`)  
  `LoginPage`, `AddCustomerPage` encapsulate locators + actions.
- **Test Cases** (`com.inetbanking.testCases`)  
  `BaseClass` initializes WebDriver, logging, properties, reporting; handles teardown & screenshots on failure.  
  `LoginTest` positive login flow using POM.  
  `LoginDDT` data-driven login using `LoginData.xlsx` via `XLUtils`.  
  `AddCustomerTest` validates customer creation flow.
- **Utilities** (`com.inetbanking.utilities`)  
  `ReadConfig` → loads `Configuration/config.properties`.  
  `XLUtils` → read/write Excel using Apache POI.  
  `Reporting` → ExtentReports initialization and lifecycle.

## Continuous Integration — Jenkins (Maven Project)
This repo is wired to **Jenkins** and runs as a **Maven project** (not a Pipeline). Typical job setup:

**Tools**
- **JDK:** 11 (configured in *Manage Jenkins → Tools*, e.g., name `JDK11`)
- **Maven:** 3.x (configured in *Manage Jenkins → Tools*, e.g., name `M3`)

**Job type**  
- *New Item → Maven project* (requires **Maven Integration** plugin)

**SCM**
- Git → Repository: `https://github.com/Sahib1996/automationBankingFramework.git`  
- Branches to build: `*/main` (adjust if different)

**Build Triggers**
- **GitHub hook trigger for GITScm polling** (webhook), or  
- **Poll SCM** (e.g., `H/5 * * * *` for every 5 minutes)

**Build**
- **Root POM:** `pom.xml`  
- **Goals:** `clean test -Dsurefire.suiteXmlFiles=TestNG.xml`

**Post-build (recommended)**
- Archive: `test-output/**, target/surefire-reports/**, Screenshots/**`  
- (Optional) Publish HTML report via **HTML Publisher** pointing to your Extent output

## Author
**Sahib** — QA/Automation Engineer (Wealth domain). Open to feedback and collaboration.
