# IRCTC Flight Search Automation – Mini Project

This project automates the **IRCTC Air Flight Search** functionality using **Selenium WebDriver**, **TestNG**, and **Java**.  
It demonstrates end‑to‑end automation, cross‑browser execution, parallel testing, validations, and automatic screenshot capture.

---

## Project Description

The automation suite performs flight search operations on:
https://www.air.irctc.co.in/

The script:
- Launches the IRCTC Air website
- Deletes all browser cookies for a clean session
- Selects origin city (HYDERABAD)
- Selects destination city (PUNE)
- Chooses departure date from calendar
- Selects Business travel class
- Searches for available flights
- Validates navigation to results page
- Displays flight names and numbers in console
- Captures screenshots after every test case

---

## Technologies Used

- Java (JDK 8+)
- Selenium WebDriver 4.43.0
- TestNG 7.12.0
- Maven
- Chrome / Edge / Firefox Browsers

---

## Project Structure

IRCTCFlightSearch_MiniProject_2485859
├── src
│   └── test
│       └── java
│           └── com.selenium.miniproject
│               └── FlightSearchTest.java
├── screenshots
│   └── *.png
├── pom.xml
├── testng.xml
└── README.md

---

##  Test Cases Implemented

| Test Case | Description |
|---------|-------------|
| TC‑01 | Launch IRCTC Air site & delete cookies |
| TC‑02 | Select From city – HYDERABAD |
| TC‑03 | Select To city – PUNE |
| TC‑04 | Select Departure Date |
| TC‑05 | Select Business Class |
| TC‑06 | Click Search button |
| TC‑07 | Validate Search Results |
| TC‑08 | Display Flight Details |

---

##  Cross‑Browser & Parallel Execution

Parallel execution across multiple browsers is configured using TestNG.

```xml
<suite name="IRCTC_Suite" parallel="tests" thread-count="3">
    <test name="Chrome_Test">
        <parameter name="browser" value="chrome" />
        <classes>
            <class name="com.selenium.miniproject.FlightSearchTest" />
        </classes>
    </test>

    <!-- Enable when required -->
    <!--
    <test name="Edge_Test">
        <parameter name="browser" value="edge" />
    </test>

    <test name="Firefox_Test">
        <parameter name="browser" value="firefox" />
    </test>
    -->
</suite>
```

Browser selection is handled dynamically using TestNG `@Parameters`.

---

## Screenshot Capture

- Screenshot taken after every test method
- Stored inside `/screenshots` directory
- Naming format:

```
TestMethodName_STATUS_yyyyMMdd_HHmmss.png
```

Example:
```
tc08_DisplayFlights_PASS_20260503_184956.png
```

---

##  How to Run the Project

### Prerequisites

- Java JDK installed
- Maven installed
- Chrome / Edge / Firefox browser
- Browser drivers configured in system PATH

### Run Using Maven

```bash
mvn test
```

### Run Using Eclipse

- Right‑click `testng.xml`
- Select **Run As → TestNG Suite**

---

## Key Features

- Dynamic city selection with auto‑suggestions
- Explicit waits for synchronization
- Soft assertions for validations
- JavaScript click handling
- Parallel browser execution support
- Automatic screenshot generation

---

##  Notes

- IRCTC website is highly dynamic
- UI changes may require locator updates
- Captcha or site restrictions can block frequent executions

---

##  Author

Harshitha Rajamuri  
Automation Testing Mini Project  
Cognizant
