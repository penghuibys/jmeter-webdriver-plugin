package com.googlecode.jmeter.plugins.webdriver.config;

import org.apache.jorphan.logging.LoggingManager;
import org.apache.log.Logger;
import org.openqa.selenium.Capabilities;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeDriverService;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.remote.CapabilityType;
import org.openqa.selenium.remote.DesiredCapabilities;
import org.openqa.selenium.logging.LoggingPreferences;
import org.openqa.selenium.logging.LogType;

import java.io.File;
import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;

public class ChromeDriverConfig extends WebDriverConfig<ChromeDriver> {

    private static final long serialVersionUID = 100L;
    private static final Logger LOGGER = LoggingManager.getLoggerForClass();
    private static final String CHROME_SERVICE_PATH = "ChromeDriverConfig.chromedriver_path";
    private static final String ANDROID_ENABLED = "ChromeDriverConfig.android_enabled";
    private static final String HEADLESS_ENABLED = "ChromeDriverConfig.headless_enabled";
    private static final String INSECURECERTS_ENABLED = "ChromeDriverConfig.insecurecerts_enabled";
    private static final String ADDITIONAL_CHROMEOPTIONS = "ChromeDriverConfig.additional_chromeOptions";
    private static final Map<String, ChromeDriverService> services = new ConcurrentHashMap<String, ChromeDriverService>();


    private static final String ALLOW_RUNNING_INSECURE_CONTENT = "--allow-running-insecure-content";
    private static final String IGNORE_URLFETCHER_CERT_REQUESTS = "--ignore-urlfetcher-cert-requests";
    private static final String IGNORE_CERTIFICATE_ERRORS = "--ignore-certificate-errors";
    private static final String DISABLE_DEV_SHM_USAGE = "--disable-dev-shm-usage";
    private static final String NO_SANDBOX = "--no-sandbox";
    private static final String DISABLE_SETUID_SANDBOX ="--disable-setuid-sandbox";
    private static final String ALLOW_INSECURE_LOCALHOST = "--allow-insecure-localhost";
    private static final String DISABLE_WEB_SECURITY = "--disable-web-security";
    private static final String WINDOW_SIZE = "--window-size=";

    public void setChromeDriverPath(String path) {
        setProperty(CHROME_SERVICE_PATH, path);
    }

    public String getChromeDriverPath() {
        return getPropertyAsString(CHROME_SERVICE_PATH);
    }

    public void setAdditionalChromeOptions(String options) {
        setProperty(ADDITIONAL_CHROMEOPTIONS, options);
    }

    public String getAdditionalChromeOptions() {
        return getPropertyAsString(ADDITIONAL_CHROMEOPTIONS);
    }

    Capabilities createCapabilities() {
        DesiredCapabilities capabilities = new DesiredCapabilities();
        capabilities.setCapability(CapabilityType.PROXY, createProxy());
        LoggingPreferences logPrefs = new LoggingPreferences();
		logPrefs.enable(LogType.BROWSER, Level.ALL);
		capabilities.setCapability(CapabilityType.LOGGING_PREFS, logPrefs);

        ChromeOptions chromeOptions = new ChromeOptions();
        if(isAndroidEnabled() || isHeadlessEnabled()) {
            //Map<String, String> chromeOptions = new HashMap<String, String>();
            //chromeOptions.put("androidPackage", "com.android.chrome");

            if (isAndroidEnabled()) {
                chromeOptions.setExperimentalOption("androidPackage", "com.android.chrome");
            }
            if (isHeadlessEnabled()) {
                chromeOptions.addArguments("--headless");

            }
        }
        String options = getAdditionalChromeOptions();
        if (options.contains(ALLOW_RUNNING_INSECURE_CONTENT)) {
            chromeOptions.addArguments(ALLOW_RUNNING_INSECURE_CONTENT);
        } else if (options.contains(IGNORE_URLFETCHER_CERT_REQUESTS)) {
            chromeOptions.addArguments(IGNORE_URLFETCHER_CERT_REQUESTS);
        } else if (options.contains(IGNORE_CERTIFICATE_ERRORS)) {
            chromeOptions.addArguments(IGNORE_CERTIFICATE_ERRORS);
        } else if (options.contains(DISABLE_DEV_SHM_USAGE)) {
            chromeOptions.addArguments(DISABLE_DEV_SHM_USAGE);
        } else if (options.contains(NO_SANDBOX)) {
            chromeOptions.addArguments(NO_SANDBOX);
        } else if (options.contains(DISABLE_SETUID_SANDBOX)) {
            chromeOptions.addArguments(DISABLE_SETUID_SANDBOX);
        }  else if (options.contains(ALLOW_INSECURE_LOCALHOST)) {
            chromeOptions.addArguments(ALLOW_INSECURE_LOCALHOST);
        } else if (options.contains(DISABLE_WEB_SECURITY)) {
            chromeOptions.addArguments(DISABLE_WEB_SECURITY);
        } else if (options.contains(WINDOW_SIZE)) {
            chromeOptions.addArguments(WINDOW_SIZE + options.split(WINDOW_SIZE)[1]);
        }
        chromeOptions.addArguments(WINDOW_SIZE); // default to set size 1920,1080
        capabilities.setCapability(ChromeOptions.CAPABILITY, chromeOptions);
	if(isInsecureCertsEnabled()) {
	        capabilities.setCapability("acceptInsecureCerts", true);
	}

        return capabilities;
    }

    Map<String, ChromeDriverService> getServices() {
        return services;
    }

    @Override
    protected ChromeDriver createBrowser() {
        final ChromeDriverService service = getThreadService();
        return service != null ? new ChromeDriver(service, createCapabilities()) : null;
    }

    @Override
    public void quitBrowser(final ChromeDriver browser) {
        super.quitBrowser(browser);
        final ChromeDriverService service = services.remove(currentThreadName());
        if (service != null && service.isRunning()) {
            service.stop();
        }
    }

    private ChromeDriverService getThreadService() {
        ChromeDriverService service = services.get(currentThreadName());
        if (service != null) {
            return service;
        }
        try {
            service = new ChromeDriverService.Builder().usingDriverExecutable(new File(getChromeDriverPath())).build();
            service.start();
            services.put(currentThreadName(), service);
        } catch (IOException e) {
            LOGGER.error("Failed to start chrome service");
            service = null;
        }
        return service;
    }

    public boolean isAndroidEnabled() {
        return getPropertyAsBoolean(ANDROID_ENABLED);
    }

    public void setAndroidEnabled(boolean enabled) {
        setProperty(ANDROID_ENABLED, enabled);
    }

    public boolean isHeadlessEnabled() {
        return getPropertyAsBoolean(HEADLESS_ENABLED);
    }

    public void setHeadlessEnabled(boolean enabled) {
        setProperty(HEADLESS_ENABLED, enabled);
    }

    public boolean isInsecureCertsEnabled() {
        return getPropertyAsBoolean(INSECURECERTS_ENABLED);
    }

    public void setInsecureCertsEnabled(boolean enabled) {
        setProperty(INSECURECERTS_ENABLED, enabled);
    }
}
