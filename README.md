# Veeva QA — Selenium Java (TC-01 to TC-03)

This small project automates three test cases for the public [Carbohydrate Calculator](https://www.calculator.net/carbohydrate-calculator.html). It uses synthetic test data. Each test stays close to its manual test steps for easy explanation.

## Test cases

- **TC-01:** Verify the default metric values and collapsed Settings panel.
- **TC-02:** Expand and collapse Settings; verify the formula and Body Fat value are retained. The radio input is hidden behind a styled control, so the test waits for it to be present and checks its selected state.
- **TC-03:** Switch between US Units, Metric Units, and Other Units. The test waits for the converter frame and its content before checking it.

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
assertion fails. Screenshots are saved in `target/screenshots/` and named after
the test methods. The generated HTML report embeds a thumbnail for each test
and links to the full-size screenshot. A new run overwrites screenshots with
the same names.

Run the suite with `mvn test`. The custom JUnit extension writes a new
`target/test-report-YYYYMMDD-HHmmss-SSS.html` file with the outcome of each executed test, including failures.
The console prints the report path. Maven also writes detailed XML and text results
to `target/surefire-reports/`. Use `mvn test` to keep prior HTML reports.
`mvn clean test` clears the previous contents of `target/`.
