# Selenium Java Automation Test

This project automates three checks against the public [Carbohydrate Calculator](https://www.calculator.net/carbohydrate-calculator.html). The data is synthetic, and the tests cover the default form, the Settings panel, and the unit switcher.

## Test cases

- **TC-01:** Check the default metric values and collapsed Settings panel.
- **TC-02:** Open and close Settings, then confirm its values are retained.
- **TC-03:** Switch between US, Metric, and Other Units and check the relevant fields.

## Requirements

- Java 17 or newer
- Maven 3.8 or newer
- Google Chrome

Selenium Manager downloads a compatible ChromeDriver when needed. The first run may require internet access.

## Run

From this project directory:

```bash
mvn test
```

## Screenshots and reports

Each test saves a browser screenshot before Chrome closes, including when an
assertion fails. Screenshots are written to `target/screenshots/` and named
after the test method. The HTML report links to each screenshot.

The custom JUnit extension writes a timestamped HTML report under `target/`.
Maven also writes the standard results to `target/surefire-reports/`.
