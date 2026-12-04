package utils;

/**
 * Mo hinh du lieu cho kich ban tim kiem san pham.
 */
public class SearchData {

    private final String testCase;
    private final String keyword;
    private final boolean expectResults;
    private final String expectedMatchText;

    public SearchData(String testCase, String keyword, boolean expectResults, String expectedMatchText) {
        this.testCase = testCase;
        this.keyword = keyword;
        this.expectResults = expectResults;
        this.expectedMatchText = expectedMatchText;
    }

    public String getTestCase() { return testCase; }
    public String getKeyword() { return keyword; }
    public boolean isExpectResults() { return expectResults; }
    public String getExpectedMatchText() { return expectedMatchText; }

    @Override
    public String toString() {
        return testCase + " [keyword='" + keyword + "', expectResults=" + expectResults + "]";
    }
}
