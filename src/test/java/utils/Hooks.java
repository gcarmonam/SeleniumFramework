package utils;

import io.cucumber.java.*;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

public class Hooks{

    public static WebDriver driver;

    @BeforeAll
    public static void setUp(){
        driver = DriverFactory.getDriver();
    }

    @Before
    public void beforeScenario(Scenario scenario){
        ExtentTestManager.startTest(scenario.getName(), "Escenario de pruebas");
    }

    @AfterStep
    public void afterStep(Scenario scenario){
        boolean failed = scenario.isFailed();

        try {
            byte[] png = ((TakesScreenshot) Hooks.driver).getScreenshotAs(OutputType.BYTES);
            String name = failed ? "Failed Step" : "Passed Step";
            scenario.attach(png, "image/png", name);

            if (failed) {
                ExtentTestManager.getTest().fail("Step failed").addScreenCaptureFromBase64String(
                        ((TakesScreenshot) Hooks.driver).getScreenshotAs(OutputType.BASE64), "Failed Step");
            } else {
                ExtentTestManager.getTest().pass("Step passed").addScreenCaptureFromBase64String(
                        ((TakesScreenshot) Hooks.driver).getScreenshotAs(OutputType.BASE64), "Passed Step");
            }
        } catch (Exception ignored) {}
    }


    @After
    public void afterScenario(Scenario scenario){
        if(scenario.isFailed()){
            ExtentTestManager.getTest().fail("El escenario falló: " + scenario.getName());
        } else {
            ExtentTestManager.getTest().pass("Escenario completado con éxito");
        }
        ReportManager.getInstance().flush();
    }

    @AfterAll
    public static void tearDown(){
        DriverFactory.closeDriver();
    }
}
