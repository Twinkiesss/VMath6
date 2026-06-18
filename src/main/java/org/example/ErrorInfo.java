package org.example;

public class ErrorInfo {
    private final String method;
    private final String errorStr;
    private final String criteria;

    public ErrorInfo(String method, String errorStr, String criteria) {
        this.method = method;
        this.errorStr = errorStr;
        this.criteria = criteria;
    }

    public String getMethod() { return method; }
    public String getErrorStr() { return errorStr; }
    public String getCriteria() { return criteria; }
}