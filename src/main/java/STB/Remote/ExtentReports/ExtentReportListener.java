package STB.Remote.ExtentReports;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;
import org.testng.xml.XmlClass;

import java.util.*;

public class ExtentReportListener extends ConfigureExtentReport implements ITestListener {

    //STYLE-2
    public static ExtentTest testCase;
    public static ExtentTest node;
    String curr_test_name;
    String curr_class_name;
    int iteration_no;
    int testCase_count;
    Set<String> testCases_Names_Set=new HashSet<>();
    Map<String,ExtentTest> extentTests_Map=new HashMap<>();
    Map<String,Integer> iteration_numbers_map=new HashMap<>();

    //STYLE-1
    public static ExtentTest module;
    public static ExtentTest testCasesNode;
    Map<String,ExtentTest> modulesMap=new HashMap<>();
    Set<String> modules_Names_Set=new HashSet<>();

    @Override
    public void onTestStart(ITestResult result) {
        //STYLE-1
        curr_class_name=result.getTestClass().getName();
        String simplifiedClassName=curr_class_name.substring(curr_class_name.lastIndexOf('.')+1);
        curr_test_name=result.getMethod().getDescription();
        if(!testCases_Names_Set.contains(curr_test_name)){
            testCasesNode= modulesMap.get(simplifiedClassName).createNode("TestCase "+(testCase_count+1)+": "+result.getMethod().getDescription());
            testCase_count++;
            testCases_Names_Set.add(curr_test_name);
            iteration_no=1;
            iteration_numbers_map.put(curr_test_name, iteration_no);
            extentTests_Map.put((curr_test_name),testCasesNode);
            testCasesNode.assignCategory(simplifiedClassName);
        }
        node=extentTests_Map.get(curr_test_name).createNode("Iteration-"+iteration_numbers_map.get(curr_test_name));
        iteration_numbers_map.put(curr_test_name, iteration_numbers_map.get(curr_test_name)+1);

        //STYLE-2
        /*
        curr_class_name=result.getMethod().getRealClass().getName().substring(17); 	 //Classname is = Jiohome.BTRemote.Iphone12Tests
        curr_test_name=result.getMethod().getDescription();
        if(!testCases_Names_Set.contains(curr_test_name) && ( curr_class_name.contains("MyNetwork") || curr_class_name.contains("ParentalControl") ) )
        {
            testCase = extent.createTest("TestCase "+(testCase_count+1)+" : "+curr_test_name);
            iteration_no=1;
            testCase_count++;
            testCases_Names_Set.add(curr_test_name);
            extentTests_Map.put((curr_test_name), testCase);
            iteration_numbers_map.put(curr_test_name, iteration_no);
//			extentTests_Map.get(curr_test_name).createNode("STEPS OF THE TESTCASE: ").info(prop.getProperty(curr_test_name));
            testCase.assignCategory("Functionality Testcases");
        }
        else if(!testCases_Names_Set.contains(curr_test_name))
        {
            testCase = extent.createTest("TestCase "+(testCase_count+1)+" : "+curr_test_name).assignCategory("UI Testcases");
            iteration_no=1;
            testCase_count++;
            testCases_Names_Set.add(curr_test_name);
            extentTests_Map.put((curr_test_name), testCase);
            iteration_numbers_map.put(curr_test_name, iteration_no);
        }
        node=extentTests_Map.get(curr_test_name).createNode("Iteration No: "+iteration_numbers_map.get(curr_test_name));
        iteration_numbers_map.put(curr_test_name, iteration_numbers_map.get(curr_test_name)+1);
         */
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        node.log(Status.INFO,"Testcase Execution Ended");
    }

    @Override
    public void onTestFailure(ITestResult result) {
        node.log(Status.FAIL,"Testcase Execution failed");
        AddLogsInReport.attachScreenshot();
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        node.log(Status.INFO,"Testcase skipped !!");
    }

    @Override
    public void onTestFailedButWithinSuccessPercentage(ITestResult result) {
    }

    @Override
    public void onTestFailedWithTimeout(ITestResult result) {
    }

    @Override
    public void onStart(ITestContext context) {
        //STYLE-1
        List<XmlClass> l=context.getCurrentXmlTest().getClasses();
        String[] sa=l.toString().split("\\.");
        String currentModuleName=sa[sa.length-1].replaceAll("]","");

        ConfigureExtentReport.configExtent();
        if(!currentModuleName.contains("BaseClass")){
            if(!modules_Names_Set.contains(currentModuleName)){
            module=extent.createTest( "\""+currentModuleName.toUpperCase() +"\""+" Module Test Cases");
            modules_Names_Set.add(currentModuleName);
            modulesMap.put(currentModuleName,module) ;
            testCase_count=0;}}
    }

    @Override
    public void onFinish(ITestContext context) {
//        ConfigureExtentReport.extent.flush();
    }
}
