package com.BTH3.tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import com.BTH3.base.BaseTest;
import com.BTH3.pages.GoogleSearchPage;
import com.BTH3.utils.TestDataReader;

/**
 * Lab04: Kiểm thử chức năng tìm kiếm Google theo mô hình POM.
 */
@Tag("e2e")
class Lab04GoogleSearchTest extends BaseTest {

    private static final String TEST_DATA = "googlesearch.properties";

    @Test
    @DisplayName("GS_01: Tìm kiếm với từ khóa hợp lệ")
    void testSearchValidKeyword() {
        String keyword = TestDataReader.getString(TEST_DATA, "search.valid.keyword");

        GoogleSearchPage searchPage = new GoogleSearchPage(driver)
                .open()
                .searchByEnter(keyword);

        assertEquals(keyword, searchPage.getSearchInputValue());
        assertTrue(searchPage.isOnSearchResultsUrl());
        assertTrue(searchPage.isResultDisplayed());
    }

    @Test
    @DisplayName("GS_02: Tìm kiếm với từ khóa tiếng Việt")
    void testSearchVietnameseKeyword() {
        String keyword = TestDataReader.getString(TEST_DATA, "search.vietnamese.keyword");

        GoogleSearchPage searchPage = new GoogleSearchPage(driver)
                .open()
                .searchByEnter(keyword);

        assertEquals(keyword, searchPage.getSearchInputValue());
        assertTrue(searchPage.isResultDisplayed());
    }

    @Test
    @DisplayName("GS_03: Tìm kiếm bằng nút Google Search")
    void testSearchByButton() {
        String keyword = TestDataReader.getString(TEST_DATA, "search.button.keyword");

        GoogleSearchPage searchPage = new GoogleSearchPage(driver)
                .open()
                .searchByButton(keyword);

        assertEquals(keyword, searchPage.getSearchInputValue());
        assertTrue(searchPage.isResultDisplayed());
    }

    @Test
    @DisplayName("GS_04: Tìm kiếm với chuỗi rỗng")
    void testSearchEmptyKeyword() {
        GoogleSearchPage searchPage = new GoogleSearchPage(driver)
                .open()
                .submitEmptySearch();

        assertFalse(searchPage.hasSearchQueryInUrl());
    }

    @Test
    @DisplayName("GS_05: Tìm kiếm với ký tự đặc biệt")
    void testSearchSpecialCharacters() {
        String keyword = TestDataReader.getString(TEST_DATA, "search.special.keyword");

        GoogleSearchPage searchPage = new GoogleSearchPage(driver)
                .open()
                .searchByEnter(keyword);

        assertTrue(searchPage.isOnSearchResultsUrl());
        assertEquals(keyword, searchPage.getSearchInputValue());
    }

    @Test
    @DisplayName("GS_06: Kiểm tra nội dung kết quả tìm kiếm")
    void testSearchResultContent() {
        String keyword = TestDataReader.getString(TEST_DATA, "search.valid.keyword");
        String expectedContent = TestDataReader.getString(TEST_DATA, "search.valid.expectedContent");

        GoogleSearchPage searchPage = new GoogleSearchPage(driver)
                .open()
                .searchByEnter(keyword);

        String content = searchPage.getSearchResultsText().toLowerCase();
        assertTrue(content.contains(expectedContent.toLowerCase()),
                "Kết quả tìm kiếm không chứa từ khóa mong đợi: " + expectedContent);
    }

    @Test
    @DisplayName("GS_07: Thay đổi từ khóa tìm kiếm")
    void testChangeSearchKeyword() {
        String initialKeyword = TestDataReader.getString(TEST_DATA, "search.change.initialKeyword");
        String updatedKeyword = TestDataReader.getString(TEST_DATA, "search.change.updatedKeyword");

        GoogleSearchPage searchPage = new GoogleSearchPage(driver)
                .open()
                .searchByEnter(initialKeyword)
                .replaceSearchKeywordAndSubmit(updatedKeyword);

        assertEquals(updatedKeyword, searchPage.getSearchInputValue());
        assertTrue(searchPage.isResultDisplayed());
    }
}
