package utils;

/**
 * Mo hinh du lieu cho kich ban dang nhap va dang xuat.
 */
public class LoginData {

    private final String testCase;
    private final String email;
    private final String password;
    private final String expectedName;
    private final String expectedResult;
    private final String expectedErrorMessage;

    public LoginData(String testCase, String email, String password,
                     String expectedName, String expectedResult, String expectedErrorMessage) {
        this.testCase = testCase;
        this.email = email;
        this.password = password;
        this.expectedName = expectedName;
        this.expectedResult = expectedResult;
        this.expectedErrorMessage = expectedErrorMessage;
    }

    public String getTestCase() { return testCase; }
    public String getEmail() { return email; }
    public String getPassword() { return password; }
    public String getExpectedName() { return expectedName; }
    public String getExpectedResult() { return expectedResult; }
    public String getExpectedErrorMessage() { return expectedErrorMessage; }

    public boolean isSuccessExpected() {
        return "SUCCESS".equalsIgnoreCase(expectedResult);
    }

    @Override
    public String toString() {
        return testCase + " [" + email + " -> " + expectedResult + "]";
    }
}
