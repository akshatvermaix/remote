package STB.Remote.retry;


import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

import STB.Remote.utils.iOSFeatures;

public class RetryAnalyzer implements IRetryAnalyzer {

    private int retryCount = 0;
    private static final int maxRetryCount = 2; // Retry only once

    @Override
    public boolean retry(ITestResult result) {
        if(result.isSuccess())
        {
            System.out.println("NO NEED TO RETRY");
//            return false;
        }
        else if (retryCount < maxRetryCount && !result.isSuccess()) {
            System.out.println("RETRYING AGAIN...");
            iOSFeatures.killApp();
            iOSFeatures.launchApp();
            retryCount++;
            return true; // Rerun the test
        }
        return false; // Don't rerun anymore
    }
}
