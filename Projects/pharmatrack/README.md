# PharmaTrack

Pharmaceutical Quality & Compliance Operations Portal with an end-to-end automated testing suite.

## Modules

- `pharmatrack-app/` — Web application & REST API (Products, Batches, Quality Inspections, Expiry Monitor, Complaints, Reports, Audit Trail, Users).
- `pharmatrack-automation/` — Automated testing framework (Selenium WebDriver + POM, TestNG Smoke/Regression, REST Assured API tests, Cucumber BDD, CSV data-driven tests, failure screenshots, HTML reports).
- `database/pharmatrack_mysql.sql` — MySQL 8.0 schema script.
- `Jenkinsfile` — CI/CD pipeline definition.

## Quick Start

### 1. Run the Application
```powershell
.\mvnw.cmd -pl pharmatrack-app spring-boot:run
```
Open http://localhost:8085 in your browser.

Default demo accounts:
- **Administrator**: `admin` / `admin123`
- **Quality Inspector**: `inspector` / `inspector123`

### 2. Run with MySQL 8.0 (Optional)
Create the schema using `database/pharmatrack_mysql.sql`, then run:
```powershell
.\mvnw.cmd -pl pharmatrack-app spring-boot:run -Dspring-boot.run.profiles=mysql -DDB_USER=root -DDB_PASS=yourpassword
```

### 3. Run All Builds & Automated Tests (One Command)
```powershell
.\mvnw.cmd test
```
Or run specific automation suites:
```powershell
.\mvnw.cmd -pl pharmatrack-automation test -DsuiteXmlFile=testng-smoke.xml
.\mvnw.cmd -pl pharmatrack-automation test -DsuiteXmlFile=testng-regression.xml
```

### Generated Reports & Artifacts
- TestNG / Automation Summary: `pharmatrack-automation/target/reports/automation-summary.html`
- Cucumber BDD Report: `pharmatrack-automation/target/cucumber-reports/cucumber.html`
- Failure Screenshots: `pharmatrack-automation/target/screenshots/`
