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
    private static final String CHROMEOPTIONS_WINDOWSIZE = "ChromeDriverConfig.windowsize";
    private static final String CHROMEOPTIONS_NO_ALLOW_RUNNING_INSECURE = "ChromeDriverConfig.no_allow_running_insecure_content";
    private static final String CHROMEOPTIONS_IGNORE_URLFETCHER_CERT = "ChromeDriverConfig.ignore_urlfetcher_cert_requests";
    private static final String CHROMEOPTIONS_IGNORE_CERTIFICATE_ERRORS = "ChromeDriverConfig.ignore_certificate_errors";
    private static final String CHROMEOPTIONS_DISABLE_DEV_SHM_USAGE = "ChromeDriverConfig.disable_dev_shm_usage";
    private static final String CHROMEOPTIONS_NO_SANDBOX = "ChromeDriverConfig.no_sandbox";
    private static final String CHROMEOPTIONS_ALLOW_INSECURE_LOCALHOST = "ChromeDriverConfig.allow_insecure_localhost";
    private static final Map<String, ChromeDriverService> services = new ConcurrentHashMap<String, ChromeDriverService>();

    private static final String ALLOW_RUNNING_INSECURE_CONTENT = "--allow-running-insecure-content";
    private static final String IGNORE_URLFETCHER_CERT_REQUESTS = "--ignore-urlfetcher-cert-requests";
    private static final String IGNORE_CERTIFICATE_ERRORS = "--ignore-certificate-errors";
    private static final String DISABLE_DEV_SHM_USAGE = "--disable-dev-shm-usage";
    private static final String NO_SANDBOX = "--no-sandbox";
    private static final String ALLOW_INSECURE_LOCALHOST = "--allow-insecure-localhost";
    private static final String DISABLE_WEB_SECURITY = "--disable-web-security";
    private static final String WINDOW_SIZE = "--window-size=";

    public void setChromeDriverPath(String path) {
        setProperty(CHROME_SERVICE_PATH, path);
    }

    public String getChromeDriverPath() {
        return getPropertyAsString(CHROME_SERVICE_PATH);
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
        String windowSizeChromeOptions = getWindowSizeChromeOptions();
        if (!windowSizeChromeOptions.equals("")) {
            chromeOptions.addArguments(WINDOW_SIZE + windowSizeChromeOptions.split(WINDOW_SIZE)[1]);
        }
        if (isAllowRunningInSecureContentEnabled()) {
            chromeOptions.addArguments(ALLOW_RUNNING_INSECURE_CONTENT);
        }
        if (isIgnoreUrlfetcherCertRequestsEnabled()) {
            chromeOptions.addArguments(IGNORE_URLFETCHER_CERT_REQUESTS);
        }
        if (isIgnoreCertificateErrorsEnabled()) {
            chromeOptions.addArguments(IGNORE_CERTIFICATE_ERRORS);
        }
        if (isDisableDevShmUsageEnabled()) {
            chromeOptions.addArguments(DISABLE_DEV_SHM_USAGE);
        }
        if (isNoSandboxEnabled()) {
            chromeOptions.addArguments(NO_SANDBOX);
        }
        if (isAllowInsecureLocalhostEnabled()) {
            chromeOptions.addArguments(ALLOW_INSECURE_LOCALHOST);
        }
        if (isDisableWebSecurityEnabled()) {
            chromeOptions.addArguments(DISABLE_WEB_SECURITY);
        }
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

    public void setWindowSizeChromeOptions(String options) {
        setProperty(CHROMEOPTIONS_WINDOWSIZE, options);
    }

    public String getWindowSizeChromeOptions() {
        return getPropertyAsString(CHROMEOPTIONS_WINDOWSIZE);
    }

    public boolean isAllowRunningInSecureContentEnabled() {
        return getPropertyAsBoolean(CHROMEOPTIONS_NO_ALLOW_RUNNING_INSECURE);
    }

    public void setAllowRunningInSecureContentEnabled(boolean enabled) {
        setProperty(CHROMEOPTIONS_NO_ALLOW_RUNNING_INSECURE, enabled);
    }

    public boolean isIgnoreUrlfetcherCertRequestsEnabled() {
        return getPropertyAsBoolean(CHROMEOPTIONS_IGNORE_URLFETCHER_CERT);
    }

    public void setIgnoreUrlfetcherCertRequestsEnabled(boolean enabled) {
        setProperty(CHROMEOPTIONS_IGNORE_URLFETCHER_CERT, enabled);
    }

    public boolean isIgnoreCertificateErrorsEnabled() {
        return getPropertyAsBoolean(CHROMEOPTIONS_IGNORE_CERTIFICATE_ERRORS);
    }

    public void setIgnoreCertificateErrorsEnabled(boolean enabled) {
        setProperty(CHROMEOPTIONS_IGNORE_CERTIFICATE_ERRORS, enabled);
    }

    public boolean isDisableDevShmUsageEnabled() {
        return getPropertyAsBoolean(CHROMEOPTIONS_DISABLE_DEV_SHM_USAGE);
    }

    public void setDisableDevShmUsageEnabled(boolean enabled) {
        setProperty(CHROMEOPTIONS_DISABLE_DEV_SHM_USAGE, enabled);
    }

    public boolean isNoSandboxEnabled() {
        return getPropertyAsBoolean(CHROMEOPTIONS_NO_SANDBOX);
    }

    public void setNoSandboxEnabled(boolean enabled) {
        setProperty(CHROMEOPTIONS_NO_SANDBOX, enabled);
    }

    public boolean isAllowInsecureLocalhostEnabled() {
        return getPropertyAsBoolean(CHROMEOPTIONS_ALLOW_INSECURE_LOCALHOST);
    }

    public void setAllowInsecureLocalhostEnabled(boolean enabled) {
        setProperty(CHROMEOPTIONS_ALLOW_INSECURE_LOCALHOST, enabled);
    }

    public boolean isDisableWebSecurityEnabled() {
        return getPropertyAsBoolean(CHROMEOPTIONS_ALLOW_INSECURE_LOCALHOST);
    }

    public void setDisableWebSecurityEnabled(boolean enabled) {
        setProperty(CHROMEOPTIONS_ALLOW_INSECURE_LOCALHOST, enabled);
    }
}
