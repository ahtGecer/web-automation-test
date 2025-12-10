# Insider Careers UI Test (Java + Selenium)

This project automates the sample test scenario for Insider careers pages using:
- Java 17
- Selenium 4
- JUnit 5
- WebDriverManager
- Page Object Model (POM)

## Requirements satisfied

- ✅ Java + Selenium
- ✅ No BDD framework
- ✅ Screenshot on failure (saved under `target/screenshots`)
- ✅ Runs on Chrome and Firefox
- ✅ Browser is parametrically changeable via `-Dbrowser=chrome|firefox`
- ✅ POM pattern with separated pages, core, and utils

## How to run

### Chrome
```bash
mvn test -Dbrowser=chrome
```

### Firefox
```bash
mvn test -Dbrowser=firefox
```

If no browser parameter is provided, the default is **chrome**.
