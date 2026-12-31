package org.elide.events.ui;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.logging.Logger;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

/*
 * Selenium functional test of the whole flow. The application must be running:
 *   mvn test -Dbase.url=http://localhost:8088   (ADMIN_EMAIL / ADMIN_PASSWORD = the administrator of the application)
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class Test1_TicketPurchaseUITest {
	private static Logger logger = Logger.getLogger(Test1_TicketPurchaseUITest.class.getName());

	private static final String BASE = System.getProperty("base.url", "http://localhost:5173");
	private static final String PASSWORD = "Parola#123";
	private static final long RUN = System.currentTimeMillis();
	private static final String ORGANIZER = "org" + RUN + "@elide.test";
	private static final String PARTICIPANT = "part" + RUN + "@elide.test";
	private static final String VENUE = "Cinema " + RUN;
	private static final String TITLE = "Film " + RUN;

	private static WebDriver driver;
	private static WebDriverWait wait;

	@BeforeAll
	public static void openBrowser() {
		ChromeOptions options = new ChromeOptions();
		options.addArguments("--headless=new", "--window-size=1400,1000");
		driver = new ChromeDriver(options);
		wait = new WebDriverWait(driver, Duration.ofSeconds(20));
	}

	@AfterAll
	public static void closeBrowser() {
		if (driver != null)
			driver.quit();
	}

	@Test
	@Order(1)
	public void weakPasswordIsRejected() {
		fillSignUp("/auth/participant/sign-up", PARTICIPANT, "abc");
		seeText("Use at least 8 characters");
	}

	@Test
	@Order(2)
	public void twoParticipantsRegisterAndOneRequestsOrganizerAccess() throws Exception {
		fillSignUp("/auth/participant/sign-up", PARTICIPANT, PASSWORD);
		seeText("Account created");
		fillSignUp("/auth/participant/sign-up", ORGANIZER, PASSWORD);
		seeText("Account created");
		login("/auth/participant", ORGANIZER, PASSWORD);
		click(By.cssSelector("[data-testid='nav-profile']"));
		click(By.xpath("//button[contains(.,'Become an organizer')]"));
		String form = "[data-testid='request-form'] ";
		find("[data-testid='request-form']");
		for (WebElement field : driver.findElements(By.cssSelector(form + "input:not([type='file']), " + form + "textarea")))
			field.sendKeys("Selenium SRL");
		Path document = Files.createTempFile("company", ".pdf");
		Files.writeString(document, "%PDF-1.4");
		driver.findElement(By.cssSelector(form + "input[name='document']")).sendKeys(document.toString());
		click(By.cssSelector(form + "button[type='submit']"));
		seeText("PENDING");
		logout();
	}

	@Test
	@Order(3)
	public void administratorApprovesTheRequest() {
		login("/auth/admin", System.getenv("ADMIN_EMAIL"), System.getenv("ADMIN_PASSWORD"));
		click(By.cssSelector("[data-testid='nav-administration']"));
		click(By.xpath("//button[@role='tab'][.='Requests']"));
		By approve = By.cssSelector("[data-testid='approve-request-" + ORGANIZER + "']");
		click(approve);
		wait.until(ExpectedConditions.invisibilityOfElementLocated(approve));
		logout();
	}

	@Test
	@Order(4)
	public void organizerCreatesHallAndPublishesShow() {
		login("/auth/organizer", ORGANIZER, PASSWORD);
		click(By.cssSelector("[data-testid='nav-my-shows']"));
		click(By.cssSelector("[data-testid='nav-halls']"));
		type("[data-testid='hall-form'] input[name='venueName']", VENUE);
		type("[data-testid='hall-form'] input[name='city']", "Iasi");
		type("[data-testid='hall-form'] input[name='hallName']", "Sala 1");
		new Select(find("[data-testid='hall-form'] select[name='model']")).selectByValue("SMALL");
		click(By.cssSelector("[data-testid='hall-form'] button[type='submit']"));
		seeText(VENUE);

		click(By.cssSelector("[data-testid='nav-add-show']"));
		String hallOption = VENUE + " · Sala 1 (60)";
		wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//option[.='" + hallOption + "']")));
		new Select(find("[data-testid='show-form'] select[name='hallId']")).selectByVisibleText(hallOption);
		type("[data-testid='show-form'] input[name='title']", TITLE);
		setDateTime("[data-testid='show-form'] input[name='startAt']",
				LocalDateTime.now().plusDays(3).truncatedTo(ChronoUnit.MINUTES).toString());
		new Select(find("[data-testid='show-form'] select[name='category']")).selectByValue("FILM");
		type("[data-testid='show-form'] textarea[name='about']", "Selenium description");
		click(By.cssSelector("[data-testid='show-form'] button[type='submit']"));

		String card = "//article[@data-testid='my-show'][contains(.,'" + TITLE + "')]";
		click(By.xpath(card + "//button[.='Publish']")); // on the drafts page
		wait.until(ExpectedConditions.invisibilityOfElementLocated(By.xpath(card)));
		click(By.cssSelector("[data-testid='nav-published']"));
		wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath(card + "[contains(.,'PUBLISHED')]")));
		logout();
	}

	@Test
	@Order(5)
	public void participantChoosesSeatAndBuysTicket() {
		login("/auth/participant", PARTICIPANT, PASSWORD);
		type("[data-testid='search-title']", TITLE);
		wait.until(ExpectedConditions.textToBePresentInElementLocated(By.tagName("main"), TITLE));
		click(By.cssSelector("[data-testid='showtime']"));
		wait.until(ExpectedConditions.textToBePresentInElementLocated(By.cssSelector("[data-testid='about']"), "Selenium description"));
		click(By.cssSelector("[data-testid='seat-C5']"));
		assertTrue(find("[data-testid='selection']").getText().contains("C5"));
		click(By.cssSelector("[data-testid='reserve']"));
		click(By.cssSelector("[data-testid='pay']"));
		WebElement ticket = wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[data-testid='ticket']")));
		assertTrue(ticket.getText().contains(TITLE));
		logger.info(">>> ticket bought: " + ticket.getText());
	}

	@Test
	@Order(6)
	public void profileShowsTheVisitedCategory() {
		click(By.cssSelector("[data-testid='nav-profile']"));
		seeText("Visited by category");
		seeText("Film");
	}

	/* ------------------------- helpers ------------------------- */

	private void fillSignUp(String path, String email, String password) {
		driver.get(BASE + path);
		type("input[name='firstName']", "Ana");
		type("input[name='lastName']", "Pop");
		type("input[name='email']", email);
		type("input[name='password']", password);
		type("input[name='confirmPassword']", password);
		click(By.cssSelector("form button[type='submit']"));
	}

	private void login(String path, String email, String password) {
		driver.get(BASE + path);
		type("input[name='email']", email);
		type("input[name='password']", password);
		click(By.cssSelector("form button[type='submit']"));
		wait.until(d -> !d.getCurrentUrl().contains("/auth"));
	}

	private void logout() {
		click(By.xpath("//button[contains(.,'Log out')]"));
		wait.until(ExpectedConditions.urlContains("/auth"));
	}

	private WebElement find(String css) {
		return wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(css)));
	}

	private void type(String css, String text) {
		WebElement element = find(css);
		element.clear();
		element.sendKeys(text);
	}

	private void click(By by) {
		wait.until(ExpectedConditions.elementToBeClickable(by)).click();
	}

	private void seeText(String text) {
		wait.until(ExpectedConditions.textToBePresentInElementLocated(By.tagName("body"), text));
	}

	/* the keyboard format of datetime-local depends on the browser locale, so the value is set as React expects it */
	private void setDateTime(String css, String value) {
		((JavascriptExecutor) driver).executeScript(
				"const set = Object.getOwnPropertyDescriptor(HTMLInputElement.prototype, 'value').set;"
						+ "set.call(arguments[0], arguments[1]);"
						+ "arguments[0].dispatchEvent(new Event('input', { bubbles: true }));", find(css), value);
	}
}
