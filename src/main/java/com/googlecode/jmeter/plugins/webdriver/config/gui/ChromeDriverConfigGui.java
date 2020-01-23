package com.googlecode.jmeter.plugins.webdriver.config.gui;

import com.googlecode.jmeter.plugins.webdriver.config.ChromeDriverConfig;
import kg.apc.jmeter.JMeterPluginsUtils;
import org.apache.jmeter.gui.util.HorizontalPanel;
import org.apache.jmeter.gui.util.VerticalPanel;
import org.apache.jmeter.testelement.TestElement;
import javax.swing.*;

public class ChromeDriverConfigGui extends WebDriverConfigGui {

    private static final long serialVersionUID = 100L;
    JTextField chromeServicePath;
    JCheckBox androidEnabled;
    private JCheckBox headlessEnabled;
    private JCheckBox insecureCertsEnabled;
    private JTextArea windowSize;
    private JCheckBox isAllowRunningInsecureContentEnabled;
    private JCheckBox isIgnoreUrlfetcherCertRequestsEnabled;
    private JCheckBox isIgnoreCertificateErrorsEnabled;
    private JCheckBox isDisableDevShmUsageEnabled;
    private JCheckBox isNoSandboxEnabled;
    private JCheckBox isAllowInsecureLocalhostEnabled;
    private JCheckBox isDisableWebSecurityEnabled;

    @Override
    public String getStaticLabel() {
        return JMeterPluginsUtils.prefixLabel("Chrome Driver Config");
    }

    @Override
    public String getLabelResource() {
        return getClass().getCanonicalName();
    }

    @Override
    public void configure(TestElement element) {
        super.configure(element);
        if(element instanceof ChromeDriverConfig) {
            ChromeDriverConfig config = (ChromeDriverConfig)element;
            chromeServicePath.setText(config.getChromeDriverPath());
            androidEnabled.setSelected(config.isAndroidEnabled());
            getHeadlessEnabled().setSelected(config.isHeadlessEnabled());
            getInsecureCertsEnabled().setSelected(config.isInsecureCertsEnabled());
            windowSize.setText(config.getWindowSizeChromeOptions());
            isAllowRunningInsecureContentEnabled.setSelected(config.isAllowRunningInSecureContentEnabled());
            isIgnoreUrlfetcherCertRequestsEnabled.setSelected(config.isIgnoreUrlfetcherCertRequestsEnabled());
            isIgnoreCertificateErrorsEnabled.setSelected(config.isIgnoreCertificateErrorsEnabled());
            isDisableDevShmUsageEnabled.setSelected(config.isDisableDevShmUsageEnabled());
            isNoSandboxEnabled.setSelected(config.isNoSandboxEnabled());
            isAllowInsecureLocalhostEnabled.setSelected(config.isAllowInsecureLocalhostEnabled());
            isDisableWebSecurityEnabled.setSelected(config.isDisableWebSecurityEnabled());
        }
    }

    @Override
    public TestElement createTestElement() {
        ChromeDriverConfig element = new ChromeDriverConfig();
        modifyTestElement(element);
        return element;
    }

    @Override
    public void modifyTestElement(TestElement element) {
        super.modifyTestElement(element);
        if(element instanceof ChromeDriverConfig) {
            ChromeDriverConfig config = (ChromeDriverConfig)element;
            config.setChromeDriverPath(chromeServicePath.getText());
            config.setAndroidEnabled(androidEnabled.isSelected());
            config.setHeadlessEnabled(getHeadlessEnabled().isSelected());
            config.setInsecureCertsEnabled(getInsecureCertsEnabled().isSelected());
            config.setWindowSizeChromeOptions(windowSize.getText());
            config.setAllowRunningInSecureContentEnabled(isAllowRunningInsecureContentEnabled.isSelected());
            config.setIgnoreUrlfetcherCertRequestsEnabled(isIgnoreUrlfetcherCertRequestsEnabled.isSelected());
            config.setIgnoreCertificateErrorsEnabled(isIgnoreCertificateErrorsEnabled.isSelected());
            config.setDisableDevShmUsageEnabled(isDisableDevShmUsageEnabled.isSelected());
            config.setNoSandboxEnabled(isNoSandboxEnabled.isSelected());
            config.setAllowInsecureLocalhostEnabled(isAllowInsecureLocalhostEnabled.isSelected());
            config.setDisableWebSecurityEnabled(isDisableWebSecurityEnabled.isSelected());
        }
    }

    @Override
    public void clearGui() {
        super.clearGui();
        chromeServicePath.setText("");
        androidEnabled.setSelected(false);
        getHeadlessEnabled().setSelected(false);
        getInsecureCertsEnabled().setSelected(false);
        windowSize.setText("");
        isAllowRunningInsecureContentEnabled.setSelected(true);
        isIgnoreUrlfetcherCertRequestsEnabled.setSelected(true);
        isIgnoreCertificateErrorsEnabled.setSelected(true);
        isDisableDevShmUsageEnabled.setSelected(true);
        isNoSandboxEnabled.setSelected(true);
        isAllowInsecureLocalhostEnabled.setSelected(true);
        isDisableWebSecurityEnabled.setSelected(true);
    }

    @Override
    protected JPanel createBrowserPanel() {
        return createServicePanel();
    }

    @Override
    protected String browserName() {
        return "Chrome";
    }

    @Override
    protected String getWikiPage() {
        return "ChromeDriverConfig";
    }

    private JPanel createServicePanel() {
        final JPanel browserPanel = new VerticalPanel();
        final JPanel chromeServicePanel = new HorizontalPanel();
        final JLabel chromeDriverServiceLabel = new JLabel("Path to Chrome Driver");
        chromeServicePanel.add(chromeDriverServiceLabel);

        chromeServicePath = new JTextField();
        chromeServicePanel.add(chromeServicePath);
        browserPanel.add(chromeServicePanel);

        androidEnabled = new JCheckBox("Use Chrome on Android");
        browserPanel.add(androidEnabled);

        headlessEnabled = new JCheckBox("Use Chrome headless mode");
        browserPanel.add(getHeadlessEnabled());

        insecureCertsEnabled = new JCheckBox("Allow Insecure Certs");
        browserPanel.add(getInsecureCertsEnabled());

        JLabel label = new JLabel("Chrome options");
        browserPanel.add(label);
        isAllowRunningInsecureContentEnabled = new JCheckBox("--allow-running-insecure-content");
        browserPanel.add(isAllowRunningInsecureContentEnabled);

        isIgnoreUrlfetcherCertRequestsEnabled = new JCheckBox("--ignore-urlfetcher-cert-requests");
        browserPanel.add(isIgnoreUrlfetcherCertRequestsEnabled);

        isIgnoreCertificateErrorsEnabled = new JCheckBox("--ignore-certificate-errors");
        browserPanel.add(isIgnoreCertificateErrorsEnabled);

        isDisableDevShmUsageEnabled = new JCheckBox("--disable-dev-shm-usage");
        browserPanel.add(isDisableDevShmUsageEnabled);

        isNoSandboxEnabled = new JCheckBox("--no-sandbox");
        browserPanel.add(isNoSandboxEnabled);

        isAllowInsecureLocalhostEnabled = new JCheckBox("--allow-insecure-localhost");
        browserPanel.add(isAllowInsecureLocalhostEnabled);

        isDisableWebSecurityEnabled = new JCheckBox("--disable-web-security");
        browserPanel.add(isDisableWebSecurityEnabled);

        final JPanel windowSizePanel = new HorizontalPanel();
        final JLabel windowSizeLabel = new JLabel("window size:");
        windowSizePanel.add(windowSizeLabel);
        windowSize = new JTextArea();
        windowSize.setText("");
        windowSizePanel.add(windowSize);
        browserPanel.add(windowSizePanel);

        return browserPanel;
    }

	@Override
	protected boolean isProxyEnabled() {
		return true;
	}

	@Override
	protected boolean isExperimentalEnabled() {
		return true;
	}

    public JCheckBox getHeadlessEnabled() {
        return headlessEnabled;
    }
    
    public JCheckBox getInsecureCertsEnabled() {
        return insecureCertsEnabled;
    }
}
