# selenium-java-qa-framework
# selenium-java-qa-framework

Selenium + Java + TestNG automation framework using the Page Object Model, with Excel-driven login tests and multi-product cart and checkout end-to-end tests. Includes Extent Reports and Logback logging. Tested on saucedemo.com.

## Excel-driven login tests

Login scenarios are read from `src/test/resources/testdata/login-data.xlsx`, worksheet `LoginScenarios`. Add rows using the `scenario`, `username`, `password`, and `expectedError` columns. Use `valid` or `invalid` for the scenario value; valid rows are checked for successful navigation, while invalid rows must include the expected error text.

Run all tests with `mvn test`, or only the data-driven login tests with `mvn test -Dtest=LoginTest`.
