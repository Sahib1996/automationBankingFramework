package com.inetbanking.testCases;

import java.io.IOException;

import org.apache.commons.lang3.RandomStringUtils;
import org.testng.Assert;
import org.testng.annotations.Test;

import com.inetbanking.pageObjects.AddCustomerPage;
import com.inetbanking.pageObjects.LoginPage;

public class AddCustomerTest extends BaseClass {
	
	@Test
	public void addNewCustomer() throws InterruptedException, IOException {
		LoginPage lp = new LoginPage(driver);
		
		
		lp.setUserName(username);
		
		
		lp.setPassword(password);
		
		
		lp.clickSubmit();
		
		Thread.sleep(2000);
		
		AddCustomerPage addcust = new AddCustomerPage(driver);
		
		
		addcust.clickAddNewCustomer();
		
		
		addcust.custName("John");
		logger.info("user name is entered");
		
		addcust.custgender("male");
		logger.info("gender is entered");
		
		addcust.custdob("10", "07", "1996");
		logger.info("DOB is entered");
		
		Thread.sleep(2000);
		addcust.custaddress("Canada");
		
		
		addcust.custcity("Oshawa");
		
		
		addcust.custstate("Ontario");
		
		
		addcust.custpinno("1212121");
		logger.info("address is entered");
		
		addcust.custtelephoneno("8372837232");
		
		
		String email = randomeString() + "@gmail.com";
		addcust.custemailid(email);
		
		//addcust.custpassword("absjhsj");
		Thread.sleep(2000);
		addcust.custsubmit();
		logger.info("Submit");
		
		
		boolean res = driver.getPageSource().contains("Customer Registered Successfully!!!");
		
		if(res=true) {
			Assert.assertTrue(true);
			logger.info("Passed");
		} else {
			captureScreen(driver, "addNewCustomer");
			Assert.assertTrue(false);
			logger.info("Failed");
		}
		
		
		
	}
	
	public String randomeString() {
		@SuppressWarnings("deprecation")
		String generatedString = RandomStringUtils.randomAlphabetic(8);
		return(generatedString);
	}

}
