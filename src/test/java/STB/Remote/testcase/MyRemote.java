package STB.Remote.testcase;

import org.testng.annotations.Test;
import org.testng.annotations.BeforeClass;

import org.testng.annotations.AfterClass;

import STB.Remote.retry.RetryAnalyzer;
import STB.Remote.ExtentReports.AddLogsInReport;
import STB.Remote.Setup.BaseClass;
import STB.Remote.Setup.DriverFactory;

public class MyRemote extends BaseClass {

    MyRemoteMethods remote;

    @BeforeClass
    public void configureApp() throws InterruptedException {
        iOSFunction.killAppWithoutLogs();
        iOSFunction.launchAppWithoutLogs();
        remote = new MyRemoteMethods(DriverFactory.getIOSDriver());
        remote.startSTBServer();
        Thread.sleep(1000);
        remote.configureSTB();
        System.out.println("done");
        
    }

    @Test(priority = 1, enabled = true,description = "Launch JioHome App")
    public void Launch_JioHome_App() {
    	
        remote.setstb();
        remote.closeAndLaunchApp();
        AddLogsInReport.infoMessage("JioHome app launched successfully");
    }

    @Test(priority = 2, enabled = true,description = "Verify whether all the STBs within the range are being advertised on ADD REMOTE screen")
    public void advertise() {
        remote.setBluetooth("ON");
        AddLogsInReport.infoMessage("Landed on JioHome dashboard");
        remote.navigateToSTBScanPage();
        AddLogsInReport.infoMessage("At least one STB which is available within the proximity has been displayed successfully");
        remote.navigateToDashboardFromScanDevicesScreen();
    }

    @Test(priority = 3, retryAnalyzer = RetryAnalyzer.class, enabled = true,description = "To verify the STB Pairing flow" ,invocationCount=5)
    public void pairing() {
        remote.navigateToSTBScanPage();
        AddLogsInReport.infoMessage("Navigated to STB devices screen");
        remote.pairSTB();
        AddLogsInReport.infoMessage("Paired to an STB successfully");
        AddLogsInReport.infoMessage("Remote page opened successfully");
        //remote.clickBack(2);
    }

    @Test(priority = 4, dependsOnMethods = "pairing", enabled = true ,description = "To verify whether STB can be Renamed while Pairing" ,invocationCount=5)
    public void renameWhilePairing() {
        if (remote.isRenamed && STB.Remote.testcase.MyRemoteMethods.edit_stb_name != null) {
            AddLogsInReport.infoMessage("STB has been renamed to '" + STB.Remote.testcase.MyRemoteMethods.edit_stb_name + "'");
            AddLogsInReport.infoMessage("STB has been renamed successfully while pairing");
        } else if (remote.isRenamed && MyRemoteMethods.edit_stb_name == null)
            AddLogsInReport.infoMessage("STB has not been renamed as it was already found in paired state ");
        else {
            AddLogsInReport.failMessage("STB has not been renamed since pairing process could not finish");
        }
        remote.navigateToDashboardFromRemoteScreen();
    }

    @Test(priority = 5,  enabled = true  ,dependsOnMethods = "pairing",description = "Verify whether OK button and LRDU buttons are properly working on STB Dashboard" , invocationCount=5)
    public void okAndLRDU() {
        remote.navigateToSTBScanPage();
        remote.connectToSTB();
        remote.lrdu_buttons();
        remote.clickBack(2);
        AddLogsInReport.infoMessage("LRDU buttons functionality has been verified successfully");
    }

    @Test(priority = 6,  retryAnalyzer = RetryAnalyzer.class, enabled = false,description = "Verify whether Numpad keys are properly working on text field of any app in STB")
    public void numpad() {
     //   remote.navigateToSTBScanPage();
     //   remote.connectToSTB();
        remote.setAndGetHotstarSearchBoxText();
        AddLogsInReport.infoMessage("NUMPAD keys functionality has been verified successfully");
    }

    @Test(priority = 7,  dependsOnMethods = {"pairing"},  enabled = true ,description = "Verify whether soft remote Keypad is working properly on text field of any app in STB" ,invocationCount = 5)
    public void keypad() {
//		keypad_verificaion();
remote.navigateToSTBScanPage();
remote.connectToSTB();
        remote.jioSphere();
        remote.navigateToDashboardFromRemoteScreen();
        AddLogsInReport.infoMessage("KEYPAD is working properly on STB");
    }

    @Test(priority = 8,  dependsOnMethods = {"pairing"}, enabled = true, description = "Verify whether JioGames app is launchable on STB from soft remote Gamepad" ,invocationCount = 5)
    public void gamepad() {
    	remote.navigateToSTBScanPage();
    	remote.connectToSTB();
        remote.gamepad_verify();
        remote.navigateToDashboardFromRemoteScreen();
        AddLogsInReport.infoMessage("GAMEPAD connection with JioGames app has been verified");
    }

    @Test(priority = 9,  dependsOnMethods = {"pairing"},  enabled = true, description = "Verify whether volume of STB can be controlled from soft remote volume keys" ,invocationCount = 5)
    public void volume() {
    	remote.navigateToSTBScanPage();
    	remote.connectToSTB();
        remote.pressVolumeKeyandVerifyVolume("DECREASE");
        remote.pressVolumeKeyandVerifyVolume("INCREASE");
        remote.pressVolumeKeyandVerifyVolume("MUTE");
        remote.pressVolumeKeyandVerifyVolume("UNMUTE");
        remote.navigateToDashboardFromRemoteScreen();
        AddLogsInReport.infoMessage("Volume UP,Volume DOWN,Mute,Unmute are working properly");
    }

    @Test(priority = 10,  dependsOnMethods = {"pairing"},  enabled = true ,description = "Verify whether Apps selected from APPS section of soft remote are rendering on STB properly or not" ,invocationCount = 5)
    public void appsSection() {
    	remote.navigateToDashboardFromRemoteScreen();
    	remote.connectToSTB();
        remote.Apps();
        remote.navigateToDashboardFromRemoteScreen();
        AddLogsInReport.infoMessage("APPS rendering functionality has been verified");
    }

    @Test(priority = 11,  dependsOnMethods = {"pairing"},  enabled = true,description = "To verify the functionality of Power button" ,invocationCount = 5)
    public void power() {
    	remote.navigateToDashboardFromRemoteScreen();
    	remote.connectToSTB();
        remote.powerButn();
       // remote.navigateToDashboardFromRemoteScreen();
        AddLogsInReport.infoMessage("Power Button functionality has been verified");
    }

    @Test(priority = 12,  dependsOnMethods = {"pairing"},  enabled = true,description = "Connect and Disconnect to a Paired STB" ,invocationCount = 5)
    public void Connect_and_Disconnect() {
        remote.navigateToDashboardFromRemoteScreen();
    }

    @Test(priority = 13,  dependsOnMethods = {"pairing"}, retryAnalyzer = RetryAnalyzer.class,  enabled = true,description = "Verify whether a Paired STB can be Renamed" ,invocationCount = 5)
    public void renamePairedStb() {
        remote.navigateToSTBScanPage();
        remote.rename();
        remote.navigateToDashboardFromScanDevicesScreen();
        AddLogsInReport.infoMessage("A paired STB has been renamed successfully");
    }

    @Test(priority = 14,  enabled =true,  dependsOnMethods = {"pairing"},retryAnalyzer = RetryAnalyzer.class,description = "To verify the STB Unpair flow" ,invocationCount = 1)
    public void unpair() {
		remote.navigateToSTBScanPage();
        remote.unpairSTB();       
        AddLogsInReport.infoMessage("STB has been unpaired successfully");
    }

    @Test(priority = 15, enabled = true, retryAnalyzer = RetryAnalyzer.class,description = "Verify whether STB can be Renamed while Pairing" ,invocationCount = 5)
    public void Verify_whether_STB_can_be_Renamed_while_Pairing() {
        remote.closeAndLaunchApp();
        remote.navigateToSTBScanPage();
        remote.pairSTB();
        remote.navigateToDashboardFromRemoteScreen();
    }

    @Test(description = "Launch JioHome App2", priority = 16, enabled = true ,invocationCount = 5)
    public void Launch_JioHome_App2() throws InterruptedException {
        remote.setstb();
        remote.closeAndLaunchApp();
        AddLogsInReport.infoMessage("JioHome app launched successfully");
    }

    @Test(priority = 17, enabled = true,description = "Verify whether STB remote tile is displaying as per UI when Bluetooth of Mobile is OFF")
    public void stbTile_btOff() {
        remote.setBluetooth("OFF");
        AddLogsInReport.infoMessage("Landed on JioHome dashboard");
        remote.compareTwoElements(remote.captureSTBRemoteTile(), "BTOFFcase", "STBTile_BTOff");
        AddLogsInReport.infoMessage("Verified the STB Remote tile successfully in Bluetooth OFF case");
    }

    @Test(priority = 18, enabled = true,description = "Verify whether STB remote tile is displaying as per UI when Bluetooth of Mobile is ON and STB not paired")
    public void stbTile_btOn_unpairedState() {
        remote.setBluetooth("ON");
        AddLogsInReport.infoMessage("Landed on JioHome dashboard");
        remote.compareTwoElements(remote.captureSTBRemoteTile(), "BTONcase", "STBTile_BTOnSTBNotPaired");
        AddLogsInReport.infoMessage("Verified the STB Remote tile successfully in Bluetooth ON and STB not paired case");
    }

    @Test(priority = 19, enabled = true,description = "Verify whether app displays prompt screen to turn ON bluetooth if Bluetooth of Device is set in OFF state")
    public void promptScreen() {
        remote.setBluetooth("OFF");
        AddLogsInReport.infoMessage("Landed on JioHome dashboard");
        remote.verifyBTOFFwarning();
        AddLogsInReport.infoMessage("App has displayed the prompt screen properly when BT Remote is clicked while Bluetooth of mobile is OFF");
        remote.setBluetooth("ON");
        remote.navigateToDashboardFromScanDevicesScreen();
    }

    @Test(priority = 20, enabled = true,description = "Connect to STB and check Soft Remote Dashboard UI")
    public void Connect_to_STB_and_check_Soft_Remote_Dashboard_UI() {
        remote.navigateToSTBScanPage();
        remote.pairSTB();
        AddLogsInReport.infoMessage("Remote page opened successfully");
        remote.HomeUIElementsUITest();
        remote.navigateToDashboardFromRemoteScreen();
        AddLogsInReport.infoMessage("Landed on JioHome dashboard");
    }

    @Test(priority = 21, enabled = true, dependsOnMethods = {"Connect_to_STB_and_check_Soft_Remote_Dashboard_UI"}, description = "Verify whether STB remote tile is displaying as per UI when Bluetooth of Mobile is ON and STB is paired")
    public void stbTile_btOn_pairedState() {
        remote.setBluetooth("ON");
        remote.compareTwoElements(remote.captureSTBRemoteTile(), "BTONSTBPairedcase", "STBTile_BTOnSTBPaired");
        AddLogsInReport.infoMessage("Verified the STB Remote tile successfully in Bluetooth ON and STB Paired case");
//        navigateToSTBScanPage();
//        unpairSTB();
//        AddLogsInReport.infoMessage( "STB has been unpaired successfully");
    }

   
	
	@AfterClass
    public void tearDown(){
        remote.stopSTBServer();
    }
}