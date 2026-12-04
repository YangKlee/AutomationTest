package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import base.BasePage;
import utils.UserData;

/**
 * Page Object cho trang nhap thong tin tai khoan khi dang ky (/signup).
 */
public class RegisterPage extends BasePage {

    private static final By ACCOUNT_INFO_HEADING = By.xpath("//div[@class='login-form']/h2[1]");
    private static final By TITLE_MR_RADIO = By.id("id_gender1");
    private static final By TITLE_MRS_RADIO = By.id("id_gender2");
    private static final By NAME_INPUT = By.id("name");
    private static final By EMAIL_INPUT = By.id("email");
    private static final By PASSWORD_INPUT = By.id("password");
    private static final By DAYS_SELECT = By.id("days");
    private static final By MONTHS_SELECT = By.id("months");
    private static final By YEARS_SELECT = By.id("years");
    private static final By NEWSLETTER_CHECKBOX = By.id("newsletter");
    private static final By OPTIN_CHECKBOX = By.id("optin");

    private static final By FIRST_NAME_INPUT = By.id("first_name");
    private static final By LAST_NAME_INPUT = By.id("last_name");
    private static final By COMPANY_INPUT = By.id("company");
    private static final By ADDRESS1_INPUT = By.id("address1");
    private static final By ADDRESS2_INPUT = By.id("address2");
    private static final By COUNTRY_SELECT = By.id("country");
    private static final By STATE_INPUT = By.id("state");
    private static final By CITY_INPUT = By.id("city");
    private static final By ZIPCODE_INPUT = By.id("zipcode");
    private static final By MOBILE_NUMBER_INPUT = By.id("mobile_number");
    private static final By CREATE_ACCOUNT_BUTTON = By.cssSelector("button[data-qa='create-account']");

    public RegisterPage(WebDriver driver) {
        super(driver);
    }

    public boolean isAccountInfoHeadingVisible() {
        return isElementDisplayed(ACCOUNT_INFO_HEADING);
    }

    public String getAccountInfoHeading() {
        return getCleanText(ACCOUNT_INFO_HEADING);
    }

    public String getPrefilledName() {
        return getAttribute(NAME_INPUT, "value");
    }

    public String getPrefilledEmail() {
        return getAttribute(EMAIL_INPUT, "value");
    }

    public RegisterPage fillRegistrationForm(UserData user) {
        By titleLocator = "Mrs".equalsIgnoreCase(user.getTitle()) ? TITLE_MRS_RADIO : TITLE_MR_RADIO;
        setCheckboxOrRadio(titleLocator, true);

        setText(PASSWORD_INPUT, user.getPassword());
        selectDropdownOption(DAYS_SELECT, user.getDay());
        selectDropdownOption(MONTHS_SELECT, user.getMonth());
        selectDropdownOption(YEARS_SELECT, user.getYear());

        setCheckboxOrRadio(NEWSLETTER_CHECKBOX, user.isNewsletter());
        setCheckboxOrRadio(OPTIN_CHECKBOX, user.isOptin());

        setText(FIRST_NAME_INPUT, user.getFirstName());
        setText(LAST_NAME_INPUT, user.getLastName());
        setText(COMPANY_INPUT, user.getCompany());
        setText(ADDRESS1_INPUT, user.getAddress1());
        setText(ADDRESS2_INPUT, user.getAddress2());
        selectDropdownOption(COUNTRY_SELECT, user.getCountry());
        setText(STATE_INPUT, user.getState());
        setText(CITY_INPUT, user.getCity());
        setText(ZIPCODE_INPUT, user.getZipcode());
        setText(MOBILE_NUMBER_INPUT, user.getMobileNumber());
        return this;
    }

    public AccountStatusPage submitCreateAccount() {
        safeClick(CREATE_ACCOUNT_BUTTON);
        waitForPageLoaded();
        hideAds();
        return new AccountStatusPage(driver);
    }

    public AccountStatusPage registerUser(UserData user) {
        fillRegistrationForm(user);
        return submitCreateAccount();
    }
}
