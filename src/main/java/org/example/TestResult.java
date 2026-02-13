package org.example;

import java.time.LocalDate;

public class TestResult {
    private int resultId;
    private String testType;
    private String result;
    private LocalDate date;

    public TestResult(int resultId, String testType, String result) {
        this(resultId, testType, result, LocalDate.now());
    }

    public TestResult(int resultId, String testType, String result, LocalDate date) {
        this.resultId = resultId;
        this.testType = testType;
        this.result = result;
        this.date = date;
    }
    public String getTestType() {
        return testType;
    }
    public String getResult() {
    return result;
    }

    public LocalDate getLocalDate() {
    return date;
    }

}
