package com.webapp.calendarioCondiviso;


import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;

@Suite
@SelectClasses({ 
	ControllerTestSuite.class,
	ServiceTestSuite.class,
	RepositoryTestSuite.class })
class CalendarioCondivisoApplicationTests {

}
